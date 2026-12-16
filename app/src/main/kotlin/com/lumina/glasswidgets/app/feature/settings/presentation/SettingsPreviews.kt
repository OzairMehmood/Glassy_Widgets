package com.lumina.glasswidgets.app.feature.settings.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode

private val Sample = SettingsUiState(ThemeMode.SYSTEM, SystemStatus(locationGranted = false, musicAccess = true, widgetCount = 3))

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SettingsDarkPreview() = GlassyTheme(darkTheme = true) { SettingsScreen(Sample, "0.1.0", true, {}) }

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SettingsLightPreview() = GlassyTheme(darkTheme = false) { SettingsScreen(SettingsUiState(), "0.1.0", true, {}) }

@Preview(widthDp = 320, heightDp = 568, fontScale = 2f)
@Composable
private fun SettingsLargeFontPreview() = GlassyTheme(darkTheme = true) { SettingsScreen(Sample, "0.1.0", true, {}) }

@Preview(widthDp = 1280, heightDp = 800)
@Composable
private fun SettingsWidePreview() = GlassyTheme(darkTheme = true) { SettingsScreen(Sample, "0.1.0", true, {}) }
