package com.lumina.glasswidgets.app.core.designsystem.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor

// Aurora Crystal is dark-first. The light scheme is provisional (inverted roles) until a
// light design is approved. Contrast must be re-audited (audit.md AUD-011).

internal val GlassyLightColorScheme: ColorScheme = lightColorScheme(
    primary = GlassyPalette.Background,
    onPrimary = GlassyPalette.TextPrimary,
    secondary = GlassyPalette.CrystalLavender,
    onSecondary = GlassyPalette.Background,
    tertiary = GlassyPalette.AuroraBlue,
    onTertiary = GlassyPalette.Background,
    background = GlassyPalette.TextPrimary,
    onBackground = GlassyPalette.Background,
    surface = GlassyPalette.TextPrimary,
    onSurface = GlassyPalette.Background,
    onSurfaceVariant = GlassyPalette.Surface,
)

internal val GlassyDarkColorScheme: ColorScheme = darkColorScheme(
    primary = GlassyPalette.AuroraBlue,
    onPrimary = GlassyPalette.Background,
    secondary = GlassyPalette.IceMint,
    onSecondary = GlassyPalette.Background,
    tertiary = GlassyPalette.CrystalLavender,
    onTertiary = GlassyPalette.Background,
    background = GlassyPalette.Background,
    onBackground = GlassyPalette.TextPrimary,
    surface = GlassyPalette.Surface,
    onSurface = GlassyPalette.TextPrimary,
    surfaceVariant = GlassyPalette.ElevatedSurface,
    onSurfaceVariant = GlassyPalette.TextSecondary,
    outline = GlassyPalette.TextMuted,
    error = GlassyPalette.Error,
    onError = GlassyPalette.Background,
)

internal val GlassyAmoledColorScheme: ColorScheme = GlassyDarkColorScheme.copy(
    background = GlassyPalette.AmoledBlack,
    surface = GlassyPalette.AmoledBlack,
    surfaceContainerLowest = GlassyPalette.AmoledBlack,
)

/** The accent as it reads on a dark or a light background; each pair is contrast-checked in unit tests. */
internal fun AccentColor.tone(dark: Boolean): Color = when (this) {
    AccentColor.AURORA_BLUE -> if (dark) GlassyPalette.AuroraBlue else Color(0xFF2460C4)
    AccentColor.ICE_MINT -> if (dark) GlassyPalette.IceMint else Color(0xFF0B7A66)
    AccentColor.SOFT_LAVENDER -> if (dark) GlassyPalette.CrystalLavender else Color(0xFF6450C4)
    AccentColor.ROSE_CRYSTAL -> if (dark) GlassyPalette.SoftRose else Color(0xFFA82E5B)
    AccentColor.CHAMPAGNE -> if (dark) GlassyPalette.Champagne else Color(0xFF7A6030)
}
