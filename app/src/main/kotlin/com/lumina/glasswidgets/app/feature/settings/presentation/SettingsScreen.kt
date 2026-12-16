package com.lumina.glasswidgets.app.feature.settings.presentation

import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdBanner
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.brand.GlassyBrandLogo
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry

@Composable
internal fun SettingsRoute(reduceMotion: Boolean, onBack: () -> Unit, onOpen: (SettingsEntry) -> Unit) {
    // Activity-scoped, like the other screens (no entry-scoped ViewModels in this project yet).
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    val viewModel = remember(activity) { ViewModelProvider(activity)[SettingsViewModel::class.java] }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val version = remember(context) { context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty() }

    LifecycleResumeEffect(viewModel) {
        viewModel.refresh(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED,
        )
        onPauseOrDispose {}
    }

    SettingsScreen(state, version, reduceMotion, onBack, onOpen)
}

private class SettingsRow(val entry: SettingsEntry, val glyph: Glyph, val title: Int, val summary: String)

private class SettingsGroup(val title: Int, val rows: List<SettingsRow>)

@Composable
private fun groups(state: SettingsUiState): List<SettingsGroup> {
    val system = state.system
    val on = stringResource(R.string.settings_on)
    val off = stringResource(R.string.settings_off)
    val permissions = if (system.locationGranted == null || system.musicAccess == null) {
        stringResource(R.string.settings_permissions_body)
    } else {
        stringResource(R.string.settings_permissions_status, if (system.locationGranted) on else off, if (system.musicAccess) on else off)
    }
    val performance = system.widgetCount?.let { pluralStringResource(R.plurals.settings_widget_count, it, it) }
        ?: stringResource(R.string.settings_performance_body)
    return listOf(
        SettingsGroup(
            R.string.settings_group_personalization,
            listOf(
                SettingsRow(SettingsEntry.Appearance, Glyph.Palette, R.string.settings_appearance, stringResource(R.string.settings_appearance_status, stringResource(state.theme.labelRes), stringResource(state.accent.labelRes))),
                SettingsRow(SettingsEntry.Language, Glyph.Globe, R.string.settings_language, stringResource(R.string.settings_language_current)),
            ),
        ),
        SettingsGroup(
            R.string.settings_group_widgets,
            listOf(
                SettingsRow(SettingsEntry.Permissions, Glyph.Shield, R.string.settings_permissions, permissions),
                SettingsRow(SettingsEntry.Performance, Glyph.Refresh, R.string.settings_performance, performance),
            ),
        ),
        SettingsGroup(
            R.string.settings_group_data,
            listOf(SettingsRow(SettingsEntry.Backup, Glyph.Saved, R.string.settings_backup, stringResource(R.string.settings_backup_body))),
        ),
        SettingsGroup(
            R.string.settings_group_support,
            listOf(
                SettingsRow(SettingsEntry.Help, Glyph.Help, R.string.settings_help, stringResource(R.string.settings_help_body)),
                SettingsRow(SettingsEntry.Privacy, Glyph.Lock, R.string.settings_privacy, stringResource(R.string.settings_privacy_body)),
                SettingsRow(SettingsEntry.About, Glyph.Info, R.string.settings_about, stringResource(R.string.settings_about_body)),
            ),
        ),
    )
}

private val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.settings_theme_system
        ThemeMode.LIGHT -> R.string.settings_theme_light
        ThemeMode.DARK -> R.string.settings_theme_dark
        ThemeMode.AMOLED -> R.string.settings_theme_amoled
    }

/** Stateless Settings dashboard (Screen 29). */
@Composable
internal fun SettingsScreen(state: SettingsUiState, version: String, reduceMotion: Boolean, onBack: () -> Unit, onOpen: (SettingsEntry) -> Unit = {}) {
    val groups = groups(state)

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = { AdBanner(AdsConfig.SETTINGS_BANNER, Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) },
        ) { inner ->
            Box(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    Modifier.widthIn(max = 640.dp).fillMaxSize(),
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    item { Header(onBack) }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                            Brand(version)
                            AdNative(AdsConfig.SETTINGS_NATIVE)
                        }
                    }
                    items(groups, key = { it.title }) { group ->
                        Group(group) { onOpen(it.entry) }
                    }
                }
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
        Text(stringResource(R.string.settings_eyebrow), color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
        Text(
            stringResource(R.string.settings_title), Modifier.semantics { heading() },
            color = colors.textPrimary, fontSize = 31.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold,
        )
        Text(stringResource(R.string.settings_subtitle), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun Modifier.card(): Modifier {
    val colors = homeColors()
    val shape = RoundedCornerShape(22.dp)
    return fillMaxWidth().clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
}

@Composable
private fun Brand(version: String) {
    val colors = homeColors()
    Row(Modifier.card().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        GlassyBrandLogo(size = 56.dp)
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.app_name), color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.splash_tagline), color = colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
            Text(stringResource(R.string.settings_version, version), color = colors.accent, fontSize = 12.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun Group(group: SettingsGroup, onClick: (SettingsRow) -> Unit) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            stringResource(group.title), Modifier.semantics { heading() },
            color = colors.textSecondary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
        )
        Column(Modifier.card()) {
            group.rows.forEachIndexed { index, row ->
                if (index > 0) HorizontalDivider(color = colors.cardBorder)
                Item(row, tint(row.entry), onClick)
            }
        }
    }
}

@Composable
private fun tint(entry: SettingsEntry): Color {
    val colors = homeColors()
    return listOf(colors.blue, colors.lavender, colors.accent)[entry.ordinal % 3]
}

@Composable
private fun Item(row: SettingsRow, tint: Color, onClick: (SettingsRow) -> Unit) {
    val colors = homeColors()
    Row(
        // Title and summary are read as one button.
        Modifier.fillMaxWidth().heightIn(min = 64.dp).pressable { onClick(row) }.padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(tint.copy(alpha = 0.16f)), contentAlignment = Alignment.Center) {
            GlyphIcon(row.glyph, tint, size = 22.dp)
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(row.title), color = colors.textPrimary, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium)
            Text(row.summary, color = colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        }
        GlyphIcon(Glyph.Arrow, colors.textSecondary, size = 18.dp)
    }
}
