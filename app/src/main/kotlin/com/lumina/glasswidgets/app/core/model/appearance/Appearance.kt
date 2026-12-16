package com.lumina.glasswidgets.app.core.model.appearance

/** App accent choices. They tint the app interface only, never saved widget designs. */
enum class AccentColor { AURORA_BLUE, ICE_MINT, SOFT_LAVENDER, ROSE_CRYSTAL, CHAMPAGNE }

/** The user's saved app appearance. [animations] false turns decorative motion off. */
data class Appearance(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accent: AccentColor = AccentColor.ICE_MINT,
    val animations: Boolean = true,
)
