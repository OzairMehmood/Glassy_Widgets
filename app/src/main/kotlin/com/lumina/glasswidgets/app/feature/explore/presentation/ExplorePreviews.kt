package com.lumina.glasswidgets.app.feature.explore.presentation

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
import com.lumina.glasswidgets.app.domain.catalog.ExploreFilters
import com.lumina.glasswidgets.app.domain.catalog.exploreCatalog

private fun t(id: String, name: String, c: WidgetCategory, size: WidgetSize, m: GlassMaterial) =
    CatalogTemplate(WidgetTemplateId(id), name, c, size, m)

/** Sample catalogue for previews only (mirrors the real one; previews must not touch :data). */
private val sample = listOf(
    t("clock.aurora", "Aurora Clock", WidgetCategory.CLOCK, WidgetSize.MEDIUM, GlassMaterial.LIQUID),
    t("weather.crystal", "Crystal Weather", WidgetCategory.WEATHER, WidgetSize.SMALL, GlassMaterial.CRYSTAL),
    t("battery.mint", "Mint Battery", WidgetCategory.BATTERY, WidgetSize.SMALL, GlassMaterial.SMOKED),
    t("calendar.frost", "Frost Calendar", WidgetCategory.CALENDAR, WidgetSize.MEDIUM, GlassMaterial.FROSTED),
    t("clock.midnight", "Midnight Clock", WidgetCategory.CLOCK, WidgetSize.SMALL, GlassMaterial.SMOKED),
    t("music.lavender", "Lavender Music", WidgetCategory.MUSIC, WidgetSize.MEDIUM, GlassMaterial.HOLOGRAPHIC),
)

private fun sampleState(f: ExploreFilters = ExploreFilters(), draft: ExploreDraft? = null) = ExploreUiState(
    filters = f,
    categories = sample.map { it.category }.distinct(),
    materials = sample.map { it.material }.distinct(),
    sizes = sample.map { it.size }.distinct(),
    results = exploreCatalog(sample, f),
    favouriteIds = setOf(WidgetTemplateId("clock.aurora")),
    draft = draft,
    draftCount = draft?.let { exploreCatalog(sample, f.copy(materials = it.materials, sizes = it.sizes)).size } ?: 0,
)

@Composable
private fun ExplorePreview(state: ExploreUiState = sampleState(), dark: Boolean = true) {
    GlassyTheme(darkTheme = dark) {
        ExploreScreen(state, {}, reduceMotion = true, snackbarHostState = remember { SnackbarHostState() }, onOpenHome = {})
    }
}

private const val COMPACT = "spec:width=320dp,height=568dp"
private const val STANDARD = "spec:width=360dp,height=800dp"
private const val LARGE = "spec:width=430dp,height=932dp"
private const val TABLET = "spec:width=900dp,height=1280dp"
private const val LANDSCAPE = "spec:width=800dp,height=360dp"

@Preview(name = "Explore default", device = STANDARD) @Composable private fun ExploreDefault() = ExplorePreview()
@Preview(name = "Explore compact", device = COMPACT) @Composable private fun ExploreCompact() = ExplorePreview()
@Preview(name = "Explore large phone", device = LARGE) @Composable private fun ExploreLarge() = ExplorePreview()
@Preview(name = "Explore tablet", device = TABLET) @Composable private fun ExploreTablet() = ExplorePreview()
@Preview(name = "Explore landscape", device = LANDSCAPE) @Composable private fun ExploreLandscape() = ExplorePreview()
@Preview(name = "Explore light", device = STANDARD) @Composable private fun ExploreLight() = ExplorePreview(dark = false)
@Preview(name = "Explore font 2.0", device = COMPACT, fontScale = 2f) @Composable private fun ExploreFont2() = ExplorePreview()
@Preview(name = "Explore filtered", device = STANDARD)
@Composable private fun ExploreFiltered() = ExplorePreview(
    sampleState(ExploreFilters(category = WidgetCategory.CLOCK, materials = setOf(GlassMaterial.LIQUID))),
)
@Preview(name = "Explore empty", device = STANDARD)
@Composable private fun ExploreEmptyPreview() = ExplorePreview(sampleState(ExploreFilters(text = "zzz")))
@Preview(name = "Explore filter sheet", device = STANDARD)
@Composable private fun ExploreSheet() = ExplorePreview(sampleState(draft = ExploreDraft(materials = setOf(GlassMaterial.CRYSTAL))))
