package com.lumina.glasswidgets.app.feature.home.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.domain.catalog.CatalogQuery
import com.lumina.glasswidgets.app.domain.catalog.CatalogScope
import com.lumina.glasswidgets.app.domain.catalog.filterCatalog

private fun t(id: String, name: String, c: WidgetCategory, size: WidgetSize, m: GlassMaterial) =
    CatalogTemplate(WidgetTemplateId(id), name, c, size, m)

/** Sample catalogue for previews only (mirrors the real catalogue; previews must not touch :data). */
private val previewTemplates = listOf(
    t("clock.aurora", "Aurora Clock", WidgetCategory.CLOCK, WidgetSize.MEDIUM, GlassMaterial.LIQUID),
    t("weather.crystal", "Crystal Weather", WidgetCategory.WEATHER, WidgetSize.SMALL, GlassMaterial.CRYSTAL),
    t("battery.mint", "Mint Battery", WidgetCategory.BATTERY, WidgetSize.SMALL, GlassMaterial.SMOKED),
    t("calendar.frost", "Frost Calendar", WidgetCategory.CALENDAR, WidgetSize.MEDIUM, GlassMaterial.FROSTED),
    t("clock.midnight", "Midnight Clock", WidgetCategory.CLOCK, WidgetSize.SMALL, GlassMaterial.SMOKED),
    t("music.lavender", "Lavender Music", WidgetCategory.MUSIC, WidgetSize.MEDIUM, GlassMaterial.HOLOGRAPHIC),
)

private fun sampleState(query: CatalogQuery = CatalogQuery()) = HomeUiState(
    query = query,
    templates = previewTemplates,
    popular = previewTemplates,
    results = if (query.isActive) filterCatalog(previewTemplates, previewTemplates.map { it.id }, query) else emptyList(),
    favouriteIds = setOf(WidgetTemplateId("clock.aurora")),
)

@Composable
private fun HomePreview(state: HomeUiState = sampleState(), dark: Boolean = true) {
    GlassyTheme(darkTheme = dark) {
        HomeScreen(state, {}, reduceMotion = true, snackbarHostState = remember { SnackbarHostState() })
    }
}

private const val COMPACT = "spec:width=320dp,height=568dp"
private const val STANDARD = "spec:width=360dp,height=800dp"
private const val MODERN = "spec:width=393dp,height=852dp"
private const val LARGE = "spec:width=430dp,height=932dp"
private const val TABLET = "spec:width=900dp,height=1280dp"
private const val LANDSCAPE = "spec:width=800dp,height=360dp"

@Preview(name = "Home compact", device = COMPACT) @Composable private fun HomeCompact() = HomePreview()
@Preview(name = "Home 360x800", device = STANDARD) @Composable private fun HomeStandard() = HomePreview()
@Preview(name = "Home 393x852", device = MODERN) @Composable private fun HomeModern() = HomePreview()
@Preview(name = "Home large", device = LARGE) @Composable private fun HomeLarge() = HomePreview()
@Preview(name = "Home tablet", device = TABLET) @Composable private fun HomeTablet() = HomePreview()
@Preview(name = "Home landscape", device = LANDSCAPE) @Composable private fun HomeLandscape() = HomePreview()
@Preview(name = "Home font 2.0", device = COMPACT, fontScale = 2f) @Composable private fun HomeFont2() = HomePreview()
@Preview(name = "Home light", device = STANDARD) @Composable private fun HomeLight() = HomePreview(dark = false)
@Preview(name = "Home search results", device = STANDARD)
@Composable private fun HomeResults() = HomePreview(sampleState(CatalogQuery(text = "clock")))
@Preview(name = "Home empty search", device = STANDARD)
@Composable private fun HomeEmpty() = HomePreview(sampleState(CatalogQuery(text = "zzz")))
