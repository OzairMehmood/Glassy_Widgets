package com.lumina.glasswidgets.app.core.designsystem.tokens

import androidx.compose.ui.unit.dp

/** Spacing scale (memory.md §8): 4, 8, 12, 16, 20, 24, 32. */
object GlassySpacing {
    val XXSmall = 4.dp
    val XSmall = 8.dp
    val Small = 12.dp
    val Medium = 16.dp
    val Large = 20.dp
    val XLarge = 24.dp
    val XXLarge = 32.dp

    /** Horizontal padding for full-screen content. */
    val ScreenPadding = Large
}

/** Corner radii. */
object GlassyRadius {
    val CardCompact = 20.dp
    val Card = 24.dp
    val Button = 16.dp
}

/** Component sizes and accessibility minimums. */
object GlassySize {
    val MinTouchTarget = 48.dp
    val PrimaryButtonHeight = 52.dp
}

/** Tonal elevation levels. Glass surfaces rely on tint and borders rather than shadows. */
object GlassyElevation {
    val Flat = 0.dp
    val Raised = 2.dp
    val Overlay = 6.dp
}
