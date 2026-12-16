package com.lumina.glasswidgets.app.feature.create.presentation.details

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.QuickTint
import com.lumina.glasswidgets.app.domain.catalog.TemplateBlueprints

private fun t(id: String, name: String, c: WidgetCategory, s: WidgetSize, m: GlassMaterial) = CatalogTemplate(WidgetTemplateId(id), name, c, s, m)

/** Sample copy of the catalogue; previews must not reach into `data`. */
private val catalog = listOf(
    t("clock.aurora", "Aurora Clock", WidgetCategory.CLOCK, WidgetSize.MEDIUM, GlassMaterial.LIQUID),
    t("weather.crystal", "Crystal Weather", WidgetCategory.WEATHER, WidgetSize.SMALL, GlassMaterial.CRYSTAL),
    t("battery.mint", "Mint Battery", WidgetCategory.BATTERY, WidgetSize.SMALL, GlassMaterial.SMOKED),
    t("calendar.frost", "Frost Calendar", WidgetCategory.CALENDAR, WidgetSize.MEDIUM, GlassMaterial.FROSTED),
    t("clock.midnight", "Midnight Clock", WidgetCategory.CLOCK, WidgetSize.SMALL, GlassMaterial.SMOKED),
)

private fun stateOf(id: String, tint: QuickTint? = null): DetailsUiState {
    val t = catalog.first { it.id.value == id }
    val size = TemplateBlueprints.defaultSize(t)
    val kind = TemplateBlueprints.kindOf(t)
    return DetailsUiState(
        loading = false, template = t, availability = TemplateBlueprints.availability(t), sizes = TemplateBlueprints.sizesOf(t), size = size, tint = tint,
        tintable = kind != null && TemplateBlueprints.supportsTint(kind), favourite = id == "clock.aurora",
        design = size?.let { TemplateBlueprints.build(t, it, tint, "preview", 0L) }, related = TemplateBlueprints.related(catalog, t),
    )
}

@Composable
private fun Shown(id: String, dark: Boolean = true, tint: QuickTint? = null) =
    GlassyTheme(darkTheme = dark) { DetailsScreen(stateOf(id, tint), reduceMotion = true, actions = DetailsActions()) }

@Preview(name = "Digital clock", widthDp = 393, heightDp = 852) @Composable private fun DigitalClock() = Shown("clock.aurora", tint = QuickTint.ICE_MINT)
@Preview(name = "Analog clock", widthDp = 393, heightDp = 852) @Composable private fun AnalogClock() = Shown("clock.midnight")
@Preview(name = "Battery", widthDp = 393, heightDp = 852) @Composable private fun Battery() = Shown("battery.mint")
@Preview(name = "Calendar", widthDp = 393, heightDp = 852) @Composable private fun Calendar() = Shown("calendar.frost")
@Preview(name = "Unsupported weather", widthDp = 393, heightDp = 852) @Composable private fun Weather() = Shown("weather.crystal")
@Preview(name = "Compact 320x568", widthDp = 320, heightDp = 568) @Composable private fun Compact() = Shown("clock.aurora")
@Preview(name = "Large 430x932", widthDp = 430, heightDp = 932) @Composable private fun Large() = Shown("battery.mint")
@Preview(name = "Tablet", widthDp = 1280, heightDp = 800) @Composable private fun Tablet() = Shown("calendar.frost")
@Preview(name = "Light", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_NO) @Composable private fun Light() = Shown("clock.aurora", dark = false)
@Preview(name = "Font scale 2.0", widthDp = 393, heightDp = 852, fontScale = 2f) @Composable private fun BigText() = Shown("battery.mint")
