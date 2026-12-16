package com.lumina.glasswidgets.app.core.designsystem.tokens

import androidx.compose.ui.graphics.Color

/**
 * Raw brand palette — Aurora Crystal (memory.md §8). Replaces the earlier proposed palette.
 * UI code should prefer MaterialTheme.colorScheme roles; brand artwork (logo, splash) may use these directly.
 */
object GlassyPalette {
    val Background = Color(0xFF090D16)
    val Surface = Color(0xFF151D2C)
    val ElevatedSurface = Color(0xFF1E293B)
    val AuroraBlue = Color(0xFF83B9FF)
    val IceMint = Color(0xFF9BEBD9)
    val CrystalLavender = Color(0xFFB5A7F5)
    val SoftRose = Color(0xFFF5A3BE)

    /** Warm sun tone used only by illustrative weather artwork. */
    /** Gold accent of the Luxury material and highlights. */
    val PremiumGold = Color(0xFFF5D68D)

    /** Champagne accent choice. */
    val Champagne = Color(0xFFEBD3A7)

    val SunGlow = Color(0xFFFFD28A)
    val TextPrimary = Color(0xFFF4F7FC)
    val TextSecondary = Color(0xFFA0AEC0)
    val TextMuted = Color(0xFF718096)
    val Error = Color(0xFFFF7B8B)
    val Success = Color(0xFF66E8B5)

    /** True black for the AMOLED appearance mode. */
    val AmoledBlack = Color(0xFF000000)

    /** Signature gradient: Aurora Blue → Ice Mint → Soft Lavender. */
    val SignatureGradient = listOf(AuroraBlue, IceMint, CrystalLavender)
}
