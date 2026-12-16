package com.lumina.glasswidgets.app.feature.settings.presentation

import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.theme.tone
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry

@Composable
internal fun AppearanceRoute(section: SettingsEntry, onBack: () -> Unit) {
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    val viewModel = remember(activity) { ViewModelProvider(activity)[AppearanceViewModel::class.java] }
    val appearance by viewModel.appearance.collectAsStateWithLifecycle()
    val saveFailed by viewModel.saveFailed.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val systemReduceMotion = remember(context) {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val snackbar = remember { SnackbarHostState() }
    val error = stringResource(R.string.appearance_save_failed)
    LaunchedEffect(saveFailed) {
        if (saveFailed) {
            snackbar.showSnackbar(error)
            viewModel.errorShown()
        }
    }
    AppearanceScreen(
        appearance, section, systemReduceMotion, snackbar, onBack,
        viewModel::setTheme, viewModel::setAccent, viewModel::setAnimations,
    )
}

/** Index of the Language block in the list below. */
private const val LANGUAGE_ITEM = 4

/** Stateless Appearance and Language screen (Screen 30). */
@Composable
internal fun AppearanceScreen(
    appearance: Appearance,
    section: SettingsEntry,
    systemReduceMotion: Boolean,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onTheme: (ThemeMode) -> Unit,
    onAccent: (AccentColor) -> Unit,
    onAnimations: (Boolean) -> Unit,
) {
    val list = rememberLazyListState(if (section == SettingsEntry.Language) LANGUAGE_ITEM else 0)
    Scaffold(containerColor = MaterialTheme.colorScheme.background, snackbarHost = { SnackbarHost(snackbar) }, bottomBar = { BottomBanner(AdsConfig.APPEARANCE_BANNER) }) { inner ->
        Box(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                Modifier.widthIn(max = 640.dp).fillMaxSize(),
                state = list,
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                item { Header(onBack) }
                item { Section(R.string.settings_appearance) { Themes(appearance, onTheme) } }
                item { Section(R.string.appearance_accent) { Accents(appearance.accent, onAccent) } }
                item { Section(R.string.appearance_animations) { Animations(appearance.animations, systemReduceMotion, onAnimations) } }
                item { Section(R.string.settings_language) { Language() } }
                item { AdNative(AdsConfig.APPEARANCE_NATIVE) }
            }
        }
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    val colors = homeColors()
    val back = stringResource(R.string.settings_back_cd)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            Modifier.size(GlassySize.MinTouchTarget).pressable(onClick = onBack).semantics { contentDescription = back },
            contentAlignment = Alignment.CenterStart,
        ) { GlyphIcon(Glyph.Arrow, colors.textPrimary, Modifier.rotate(180f)) }
        Text(stringResource(R.string.appearance_eyebrow), color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
        Text(
            stringResource(R.string.appearance_title), Modifier.semantics { heading() },
            color = colors.textPrimary, fontSize = 31.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold,
        )
        Text(stringResource(R.string.appearance_subtitle), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun Section(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            stringResource(title), Modifier.semantics { heading() },
            color = homeColors().textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

@Composable
private fun Modifier.panel(): Modifier {
    val colors = homeColors()
    val shape = RoundedCornerShape(22.dp)
    return fillMaxWidth().clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
}

@Composable
private fun Themes(appearance: Appearance, onTheme: (ThemeMode) -> Unit) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        for ((mode, label) in listOf(
            ThemeMode.SYSTEM to R.string.settings_theme_system,
            ThemeMode.LIGHT to R.string.settings_theme_light,
            ThemeMode.DARK to R.string.settings_theme_dark,
        )) {
            ThemeCard(mode, stringResource(label), appearance, Modifier.weight(1f)) { onTheme(mode) }
        }
    }
}

@Composable
private fun ThemeCard(mode: ThemeMode, label: String, appearance: Appearance, modifier: Modifier, onClick: () -> Unit) {
    val colors = homeColors()
    val selected = appearance.themeMode == mode
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier.clip(shape).background(colors.card)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.accent else colors.cardBorder, shape)
            .selectable(selected, role = Role.RadioButton, onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // A miniature screen; "System default" shows one half of each.
        Row(Modifier.fillMaxWidth().height(96.dp).clip(RoundedCornerShape(12.dp))) {
            if (mode != ThemeMode.DARK) MiniScreen(false, appearance.accent, Modifier.weight(1f))
            if (mode != ThemeMode.LIGHT) MiniScreen(true, appearance.accent, Modifier.weight(1f))
        }
        Text(label, color = colors.textPrimary, fontSize = 13.sp, lineHeight = 18.sp, textAlign = TextAlign.Center)
    }
}

@Composable
private fun MiniScreen(dark: Boolean, accent: AccentColor, modifier: Modifier) {
    val line = if (dark) GlassyPalette.ElevatedSurface else Color(0xFFCBD5E1)
    val pill = RoundedCornerShape(50)
    Column(
        modifier.fillMaxHeight().background(if (dark) GlassyPalette.Background else GlassyPalette.TextPrimary).padding(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.fillMaxWidth(0.7f).height(6.dp).background(line, pill))
        Box(Modifier.fillMaxWidth().height(36.dp).background(if (dark) GlassyPalette.Surface else Color.White, RoundedCornerShape(8.dp)))
        Box(Modifier.fillMaxWidth(0.5f).height(10.dp).background(accent.tone(dark), pill))
    }
}

internal val AccentColor.labelRes: Int
    get() = when (this) {
        AccentColor.AURORA_BLUE -> R.string.accent_aurora_blue
        AccentColor.ICE_MINT -> R.string.accent_ice_mint
        AccentColor.SOFT_LAVENDER -> R.string.accent_soft_lavender
        AccentColor.ROSE_CRYSTAL -> R.string.accent_rose_crystal
        AccentColor.CHAMPAGNE -> R.string.accent_champagne
    }

@Composable
private fun Accents(selected: AccentColor, onAccent: (AccentColor) -> Unit) {
    val colors = homeColors()
    FlowRow(
        Modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (accent in AccentColor.entries) {
            val on = accent == selected
            val shape = RoundedCornerShape(50)
            Row(
                Modifier.heightIn(min = GlassySize.MinTouchTarget).clip(shape).background(colors.card)
                    .border(if (on) 2.dp else 1.dp, if (on) colors.accent else colors.cardBorder, shape)
                    .selectable(on, role = Role.RadioButton) { onAccent(accent) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(Modifier.size(20.dp).background(accent.tone(colors.dark), CircleShape))
                Text(stringResource(accent.labelRes), color = colors.textPrimary, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun Animations(enabled: Boolean, systemReduceMotion: Boolean, onChange: (Boolean) -> Unit) {
    val colors = homeColors()
    Row(
        Modifier.panel().toggleable(enabled, role = Role.Switch, onValueChange = onChange).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.appearance_animations_title), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text(
                stringResource(if (systemReduceMotion) R.string.appearance_animations_system_off else R.string.appearance_animations_body),
                color = colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp,
            )
        }
        // The row handles the click, so it is announced once.
        Switch(checked = enabled, onCheckedChange = null)
    }
}

/** English is the only translation, so this states it rather than offering a choice. */
@Composable
private fun Language() {
    val colors = homeColors()
    Column(Modifier.panel().padding(16.dp).semantics(mergeDescendants = true) {}) {
        Text(stringResource(R.string.settings_language_current), color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(stringResource(R.string.appearance_language_body), color = colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
    }
}
