package com.lumina.glasswidgets.app.feature.home.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.feature.home.presentation.HomeDestination
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable

/** Wordmark on the leading side, settings on the trailing side (48dp target). */
@Composable
internal fun HomeHeader(onSettings: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(vertical = 8.dp)) {
            Text(
                buildAnnotatedString {
                    append(stringResource(R.string.brand_wordmark))
                    withStyle(SpanStyle(color = colors.accent)) { append(".") }
                },
                color = colors.textPrimary,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(stringResource(R.string.brand_subtitle), color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        }
        val settingsLabel = stringResource(R.string.home_settings_cd)
        Box(
            Modifier.size(GlassySize.MinTouchTarget).pressable(onClick = onSettings).semantics { contentDescription = settingsLabel },
            contentAlignment = Alignment.Center,
        ) { GlyphIcon(Glyph.Settings, colors.textPrimary) }
    }
}

@Composable
internal fun HomeWelcome(modifier: Modifier = Modifier) {
    val colors = homeColors()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            stringResource(R.string.home_welcome_title),
            Modifier.semantics { heading() },
            color = colors.textPrimary, fontSize = 31.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold,
        )
        Text(stringResource(R.string.home_welcome_subtitle), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

/**
 * Local search field. The text lives in a [rememberTextFieldState] (saved across rotation) and is
 * reported upward; [query] only pushes back when it is cleared from outside.
 */
@Composable
internal fun HomeSearchField(
    query: String,
    filtering: Boolean,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = homeColors()
    val state = rememberTextFieldState(query)
    LaunchedEffect(Unit) { snapshotFlow { state.text.toString() }.collect(onQueryChange) }
    LaunchedEffect(query) { if (query.isEmpty() && state.text.isNotEmpty()) state.setTextAndPlaceCursorAtEnd("") }
    val focus: FocusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.fillMaxWidth().heightIn(min = 52.dp).clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
            .padding(start = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GlyphIcon(Glyph.Search, colors.textSecondary, size = 22.dp)
        BasicTextField(
            state = state,
            modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 12.dp),
            textStyle = TextStyle(color = colors.textPrimary, fontSize = 15.sp),
            cursorBrush = SolidColor(colors.accent),
            lineLimits = TextFieldLineLimits.SingleLine,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = KeyboardActionHandler { focus.clearFocus() },
            decorator = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (state.text.isEmpty()) {
                        Text(stringResource(R.string.home_search_hint), color = colors.textSecondary, fontSize = 15.sp, maxLines = 1)
                    }
                    inner()
                }
            },
        )
        val cd = stringResource(if (filtering) R.string.home_clear_filters_cd else R.string.home_browse_all_cd)
        Box(
            Modifier.size(GlassySize.MinTouchTarget).pressable(onClick = onFilterClick).semantics { contentDescription = cd },
            contentAlignment = Alignment.Center,
        ) { GlyphIcon(if (filtering) Glyph.Close else Glyph.Filter, if (filtering) colors.accent else colors.textSecondary, size = 22.dp) }
    }
}

@Composable
internal fun SectionHeader(title: String, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: () -> Unit = {}) {
    val colors = homeColors()
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            title,
            Modifier.weight(1f).semantics { heading() },
            color = colors.textPrimary, fontSize = 19.sp, fontWeight = FontWeight.SemiBold,
        )
        if (actionLabel != null) {
            Box(
                Modifier.heightIn(min = GlassySize.MinTouchTarget).widthIn(min = GlassySize.MinTouchTarget).pressable(onClick = onAction),
                contentAlignment = Alignment.CenterEnd,
            ) { Text(actionLabel, color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.Medium) }
        }
    }
}
