package com.glassy.widgets.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.glassy.widgets.core.designsystem.tokens.GlassyPalette

// Provisional role mapping of the proposed palette. Contrast must be re-audited
// when the design system is approved (audit.md AUD-004). Light-mode error uses the
// Material default because Soft Coral lacks text contrast on Pearl White.

internal val GlassyLightColorScheme: ColorScheme = lightColorScheme(
    primary = GlassyPalette.MidnightNavy,
    onPrimary = GlassyPalette.PearlWhite,
    secondary = GlassyPalette.LiquidLavender,
    onSecondary = GlassyPalette.ObsidianBlack,
    tertiary = GlassyPalette.GlacierCyan,
    onTertiary = GlassyPalette.ObsidianBlack,
    background = GlassyPalette.PearlWhite,
    onBackground = GlassyPalette.ObsidianBlack,
    surface = GlassyPalette.PearlWhite,
    onSurface = GlassyPalette.ObsidianBlack,
    onSurfaceVariant = GlassyPalette.MidnightNavy,
)

internal val GlassyDarkColorScheme: ColorScheme = darkColorScheme(
    primary = GlassyPalette.LiquidLavender,
    onPrimary = GlassyPalette.ObsidianBlack,
    secondary = GlassyPalette.GlacierCyan,
    onSecondary = GlassyPalette.ObsidianBlack,
    tertiary = GlassyPalette.ChampagneGold,
    onTertiary = GlassyPalette.ObsidianBlack,
    background = GlassyPalette.ObsidianBlack,
    onBackground = GlassyPalette.PearlWhite,
    surface = GlassyPalette.MidnightNavy,
    onSurface = GlassyPalette.PearlWhite,
    onSurfaceVariant = GlassyPalette.SilverMist,
    error = GlassyPalette.SoftCoral,
    onError = GlassyPalette.ObsidianBlack,
)

internal val GlassyAmoledColorScheme: ColorScheme = GlassyDarkColorScheme.copy(
    background = GlassyPalette.AmoledBlack,
    surface = GlassyPalette.AmoledBlack,
    surfaceContainerLowest = GlassyPalette.AmoledBlack,
)
