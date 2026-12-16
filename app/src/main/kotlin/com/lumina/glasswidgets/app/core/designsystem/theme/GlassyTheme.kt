package com.lumina.glasswidgets.app.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor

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
    accent: AccentColor = AccentColor.ICE_MINT,
    content: @Composable () -> Unit,
) {
    val colorScheme = remember(darkTheme, amoled, accent) {
        val base = when {
            darkTheme && amoled -> GlassyAmoledColorScheme
            darkTheme -> GlassyDarkColorScheme
            else -> GlassyLightColorScheme
        }
        // `primary` is the accent token: Material components and homeColors().accent both read it.
        base.copy(primary = accent.tone(darkTheme), onPrimary = if (darkTheme) GlassyPalette.Background else Color.White)
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = GlassyTypography,
        shapes = GlassyShapes,
        content = content,
    )
}
