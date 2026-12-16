package com.lumina.glasswidgets.app.feature.saved.presentation

import android.content.res.Configuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.SavedFilters

private fun t(id: String, name: String, c: WidgetCategory, s: WidgetSize, m: GlassMaterial) =
    CatalogTemplate(WidgetTemplateId(id), name, c, s, m)

// Local sample data: composables must not reach into `data`.
private val sample = listOf(
    t("clock.aurora", "Aurora Clock", WidgetCategory.CLOCK, WidgetSize.SMALL, GlassMaterial.LIQUID),
    t("battery.mint", "Mint Battery", WidgetCategory.BATTERY, WidgetSize.WIDE, GlassMaterial.FROSTED),
    t("calendar.frost", "Frost Calendar", WidgetCategory.CALENDAR, WidgetSize.MEDIUM, GlassMaterial.CRYSTAL),
    t("weather.crystal", "Crystal Weather", WidgetCategory.WEATHER, WidgetSize.MEDIUM, GlassMaterial.CRYSTAL),
)

private fun populated() = SavedUiState(
    loading = false, favouriteCount = sample.size, categories = sample.map { it.category }.distinct(), results = sample,
)

@Composable
private fun Shown(state: SavedUiState, dark: Boolean = true) {
    GlassyTheme(darkTheme = dark) {
        SavedScreen(state, {}, reduceMotion = true, snackbarHostState = remember { SnackbarHostState() }, onOpenHome = {}, onOpenExplore = {}, onCreate = {}, onOpenDetails = {}, onOpenStudio = {})
    }
}

@Preview(name = "Populated", widthDp = 393, heightDp = 852) @Composable private fun Populated() = Shown(populated())
@Preview(name = "Empty collection", widthDp = 393, heightDp = 852) @Composable private fun Empty() = Shown(SavedUiState(loading = false))
@Preview(name = "Empty search", widthDp = 393, heightDp = 852) @Composable
private fun NoMatch() = Shown(populated().copy(filters = SavedFilters(text = "zzz"), results = emptyList()))
@Preview(name = "Load error", widthDp = 393, heightDp = 852) @Composable private fun Failed() = Shown(SavedUiState(loading = false, loadFailed = true))
@Preview(name = "Compact 320x568", widthDp = 320, heightDp = 568) @Composable private fun Compact() = Shown(populated())
@Preview(name = "Standard 360x800", widthDp = 360, heightDp = 800) @Composable private fun Standard() = Shown(populated())
@Preview(name = "Large 430x932", widthDp = 430, heightDp = 932) @Composable private fun Large() = Shown(populated())
@Preview(name = "Tablet", widthDp = 1280, heightDp = 800) @Composable private fun Tablet() = Shown(populated())
@Preview(name = "Landscape", widthDp = 852, heightDp = 393) @Composable private fun Landscape() = Shown(populated())
@Preview(name = "Light", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_NO) @Composable private fun Light() = Shown(populated(), dark = false)
@Preview(name = "Font scale 2.0", widthDp = 393, heightDp = 852, fontScale = 2f) @Composable private fun BigText() = Shown(populated())
