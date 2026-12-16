package com.lumina.glasswidgets.app.feature.create.presentation.components

import androidx.compose.foundation.layout.consumeWindowInsets
import com.lumina.glasswidgets.app.core.ads.BottomBanner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.glassPanel
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySpacing

val ContentMaxWidth = 840.dp

/** Shared frame of the create screens: back button, title, optional trailing action, optional bottom bar. */
@Composable
internal fun CreateScaffold(
    title: String,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    trailing: @Composable () -> Unit = {},
    bottomBar: (@Composable () -> Unit)? = null,
    /** Ad switch of this screen's banner; null when the screen places its own (above bottom navigation). */
    banner: String?,
    snackbar: SnackbarHostState? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = homeColors()
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { snackbar?.let { SnackbarHost(it) } },
            topBar = {
                Row(
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                        .fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onBack != null) {
                        val label = stringResource(R.string.create_back)
                        Box(
                            Modifier.size(GlassySize.MinTouchTarget).pressable(onClick = onBack).semantics { contentDescription = label },
                            contentAlignment = Alignment.Center,
                        ) { GlyphIcon(Glyph.Arrow, colors.textPrimary, Modifier.rotate(180f)) }
                    } else {
                        Box(Modifier.size(12.dp))
                    }
                    Text(
                        title, Modifier.weight(1f).padding(horizontal = 4.dp), color = colors.textPrimary,
                        fontSize = 20.sp, fontWeight = FontWeight.SemiBold, maxLines = 2,
                    )
                    trailing()
                }
            },
            bottomBar = {
                when {
                    banner == null -> bottomBar?.invoke()
                    bottomBar == null -> BottomBanner(banner)
                    // The banner is last and owns the bottom inset; the screen's action sits above it.
                    else -> Column {
                        Box(Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))) { bottomBar() }
                        BottomBanner(banner)
                    }
                }
            },
            content = content,
        )
    }
}

/** Centres [content] in a column no wider than [ContentMaxWidth] so tablets and landscape stay readable. */
@Composable
internal fun CenteredContent(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = ContentMaxWidth).fillMaxSize()) { content() }
    }
}

@Composable
internal fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Box(
        modifier.fillMaxWidth().heightIn(min = GlassySize.PrimaryButtonHeight).alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint)))
            .then(if (enabled) Modifier.pressable(onClick = onClick) else Modifier.semantics { disabled() })
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = GlassyPalette.Background, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, textAlign = TextAlign.Center) }
}

@Composable
internal fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = homeColors()
    Box(
        modifier.fillMaxWidth().heightIn(min = GlassySize.PrimaryButtonHeight).alpha(if (enabled) 1f else 0.4f)
            .clip(RoundedCornerShape(16.dp)).border(1.dp, colors.cardBorder, RoundedCornerShape(16.dp))
            .then(if (enabled) Modifier.pressable(onClick = onClick) else Modifier.semantics { disabled() })
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 16.sp, textAlign = TextAlign.Center) }
}

/** A text-only action for top bars; keeps the 48dp touch target. */
@Composable
internal fun TopBarAction(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    val colors = homeColors()
    Box(
        Modifier.heightIn(min = GlassySize.MinTouchTarget).widthIn(min = GlassySize.MinTouchTarget).alpha(if (enabled) 1f else 0.4f)
            .then(if (enabled) Modifier.pressable(role = Role.Button, onClick = onClick) else Modifier.semantics { disabled() })
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = colors.accent, fontWeight = FontWeight.SemiBold, fontSize = 15.sp) }
}

/** A glass surface; clickable when [onClick] is given. */
@Composable
internal fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    corner: Dp = 20.dp,
    selected: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colors = homeColors()
    Box(
        modifier.clip(RoundedCornerShape(corner))
            .glassPanel(corner, colors.card, if (colors.dark) 0.9f else 1f, if (selected) 1f else 0.4f, if (selected) colors.accent else GlassyPalette.IceMint)
            .then(if (onClick != null) Modifier.pressable(onClick = onClick) else Modifier)
            .then(if (selected) Modifier.semantics { this.selected = true } else Modifier),
    ) { content() }
}

/** A selectable pill used for every choice row (font, alignment, tap action, ...). */
@Composable
internal fun ChoicePill(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val colors = homeColors()
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier.heightIn(min = GlassySize.MinTouchTarget).clip(shape).alpha(if (enabled) 1f else 0.4f)
            .background(if (selected) colors.accent.copy(alpha = 0.22f) else colors.card)
            .border(1.dp, if (selected) colors.accent else colors.cardBorder, shape)
            .then(if (enabled) Modifier.pressable(role = Role.RadioButton, onClick = onClick) else Modifier.semantics { disabled() })
            .semantics { this.selected = selected }
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(label, color = if (selected) colors.accent else colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center) }
}

@Composable
internal fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = homeColors().textSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
}

/** Body copy used for explanations and honest limitations. */
@Composable
internal fun Note(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = homeColors().textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
}

internal val ScreenPad = PaddingValues(horizontal = GlassySpacing.ScreenPadding, vertical = GlassySpacing.Small)
internal val ColumnGap: Arrangement.Vertical = Arrangement.spacedBy(GlassySpacing.Medium)

/** Activity-scoped Hilt ViewModel (same convention as Home/Explore); [key] gives each editing session its own instance. */
@Composable
internal inline fun <reified T : androidx.lifecycle.ViewModel> activityViewModel(key: String? = null): T {
    val activity = checkNotNull(androidx.activity.compose.LocalActivity.current as? androidx.activity.ComponentActivity)
    return androidx.compose.runtime.remember(activity, key) {
        val provider = androidx.lifecycle.ViewModelProvider(activity)
        if (key == null) provider[T::class.java] else provider[key, T::class.java]
    }
}
