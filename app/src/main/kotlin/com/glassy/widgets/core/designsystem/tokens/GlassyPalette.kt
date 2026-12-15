package com.glassy.widgets.core.designsystem.tokens

import androidx.compose.ui.graphics.Color

/**
 * Raw brand palette (memory.md §8 — PROPOSED, pending design approval).
 * UI code must use MaterialTheme.colorScheme roles, not these values directly.
 */
object GlassyPalette {
    val ObsidianBlack = Color(0xFF0B0D17)
    val MidnightNavy = Color(0xFF1B2035)
    val LiquidLavender = Color(0xFFA995FF)
    val GlacierCyan = Color(0xFF8FE9FF)
    val PearlWhite = Color(0xFFF7F8FF)
    val SilverMist = Color(0xFFB4BCD0)
    val ChampagneGold = Color(0xFFF5D68D)
    val MintGreen = Color(0xFF66E8B5)
    val SoftCoral = Color(0xFFFF7B8B)

    /** True black for the AMOLED appearance mode. */
    val AmoledBlack = Color(0xFF000000)
}
