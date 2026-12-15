package com.glassy.widgets.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * Root theme for every Glassy screen.
 *
 * Takes plain flags rather than a preference model so the design system stays
 * independent of domain types; the app maps ThemeMode to these flags.
 * Material You dynamic colour is intentionally not used (it would override
 * the brand palette); revisit when the design system is approved.
 *
 * @param darkTheme render the dark palette.
 * @param amoled when [darkTheme] is true, use true-black surfaces.
 */
@Composable
fun GlassyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    amoled: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        darkTheme && amoled -> GlassyAmoledColorScheme
        darkTheme -> GlassyDarkColorScheme
        else -> GlassyLightColorScheme
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = GlassyTypography,
        shapes = GlassyShapes,
        content = content,
    )
}
