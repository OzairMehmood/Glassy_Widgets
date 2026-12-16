package com.lumina.glasswidgets.app.feature.onboarding.presentation

import androidx.annotation.StringRes
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.ui.graphics.Color
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** The three introduction pages, in display order. */
internal enum class OnboardingPage(
    @StringRes val eyebrow: Int,
    @StringRes val heading: Int,
    @StringRes val description: Int,
    @StringRes val action: Int,
) {
    Discover(
        R.string.onboarding_discover_eyebrow,
        R.string.onboarding_discover_heading,
        R.string.onboarding_discover_description,
        R.string.onboarding_next,
    ),
    Customize(
        R.string.onboarding_customize_eyebrow,
        R.string.onboarding_customize_heading,
        R.string.onboarding_customize_description,
        R.string.onboarding_next,
    ),
    Transform(
        R.string.onboarding_transform_eyebrow,
        R.string.onboarding_transform_heading,
        R.string.onboarding_transform_description,
        R.string.onboarding_get_started,
    ),
    ;

    val isLast: Boolean get() = ordinal == entries.lastIndex
}

/** Colour choices of the Customize demonstration. */
internal enum class DemoSwatch(val color: Color, @StringRes val label: Int) {
    AuroraBlue(GlassyPalette.AuroraBlue, R.string.art_swatch_aurora_blue),
    IceMint(GlassyPalette.IceMint, R.string.art_swatch_ice_mint),
    SoftLavender(GlassyPalette.CrystalLavender, R.string.art_swatch_soft_lavender),
    SoftRose(GlassyPalette.SoftRose, R.string.art_swatch_soft_rose),
}

/** Local, non-persistent state of the Customize demonstration (not a widget configuration). */
internal data class CustomizeDemoState(
    val swatch: DemoSwatch = DemoSwatch.AuroraBlue,
    val opacity: Float = 0.7f,
) {
    fun select(swatch: DemoSwatch) = copy(swatch = swatch)
    fun withOpacity(value: Float) = copy(opacity = value.coerceIn(0f, 1f))

    companion object {
        val Saver = listSaver<CustomizeDemoState, Any>(
            save = { listOf(it.swatch.ordinal, it.opacity) },
            restore = { CustomizeDemoState(DemoSwatch.entries[it[0] as Int], it[1] as Float) },
        )
    }
}
