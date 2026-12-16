package com.lumina.glasswidgets.app.feature.categories.presentation

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.ExploreFilters
import com.lumina.glasswidgets.app.domain.catalog.categoryTemplates

private fun t(id: String, name: String, c: WidgetCategory, s: WidgetSize, m: GlassMaterial) = CatalogTemplate(WidgetTemplateId(id), name, c, s, m)

private val sample = listOf(
    t("clock.aurora", "Aurora Clock", WidgetCategory.CLOCK, WidgetSize.MEDIUM, GlassMaterial.LIQUID),
    t("clock.dusk", "Dusk Clock", WidgetCategory.CLOCK, WidgetSize.SMALL, GlassMaterial.FROSTED),
    t("battery.mint", "Mint Battery", WidgetCategory.BATTERY, WidgetSize.SMALL, GlassMaterial.SMOKED),
    t("weather.crystal", "Crystal Weather", WidgetCategory.WEATHER, WidgetSize.SMALL, GlassMaterial.CRYSTAL),
)
private val counts = mapOf(DesignKind.DIGITAL_CLOCK to 2, DesignKind.BATTERY to 1, DesignKind.WEATHER to 1)

private fun details(kind: DesignKind?, f: ExploreFilters = ExploreFilters(), loading: Boolean = false) = CategoryDetailsUiState(
    loading = loading, kind = kind, filters = f,
    view = if (kind == null) CategoryDetailsUiState().view else categoryTemplates(kind, sample, f),
    favouriteIds = setOf(WidgetTemplateId("clock.aurora")),
)

@Composable
private fun All(query: String = "", dark: Boolean = true) = GlassyTheme(darkTheme = dark) {
    AllCategoriesScreen(query, counts, {}, {}, {}, reduceMotion = true)
}

@Composable
private fun Details(state: CategoryDetailsUiState, dark: Boolean = true) = GlassyTheme(darkTheme = dark) {
    CategoryDetailsScreen(state, {}, {}, {}, {}, reduceMotion = true)
}

// ---- Screen 24 ----
@Preview(name = "Categories", widthDp = 393, heightDp = 852) @Composable private fun CategoriesAll() = All()
@Preview(name = "Categories no match", widthDp = 393, heightDp = 852) @Composable private fun CategoriesNoMatch() = All("zzz")
@Preview(name = "Categories search clock", widthDp = 393, heightDp = 852) @Composable private fun CategoriesSearch() = All("clock")
@Preview(name = "Categories compact 320x568", widthDp = 320, heightDp = 568) @Composable private fun CategoriesCompact() = All()
@Preview(name = "Categories tablet", widthDp = 1280, heightDp = 800) @Composable private fun CategoriesTablet() = All()
@Preview(name = "Categories light", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_NO) @Composable private fun CategoriesLight() = All(dark = false)
@Preview(name = "Categories font 2.0", widthDp = 393, heightDp = 852, fontScale = 2f) @Composable private fun CategoriesBigText() = All()

// ---- Screen 25 ----
@Preview(name = "Details digital clock", widthDp = 393, heightDp = 852) @Composable private fun DetailsDigital() = Details(details(DesignKind.DIGITAL_CLOCK))
@Preview(name = "Details battery", widthDp = 393, heightDp = 852) @Composable private fun DetailsBattery() = Details(details(DesignKind.BATTERY))
@Preview(name = "Details photo, no templates", widthDp = 393, heightDp = 852) @Composable private fun DetailsPhotoEmpty() = Details(details(DesignKind.PHOTO))
@Preview(name = "Details weather, unavailable", widthDp = 393, heightDp = 852) @Composable private fun DetailsWeather() = Details(details(DesignKind.WEATHER))
@Preview(name = "Details music, no designs", widthDp = 393, heightDp = 852) @Composable private fun DetailsMusic() = Details(details(DesignKind.MUSIC))
@Preview(name = "Details no match", widthDp = 393, heightDp = 852) @Composable private fun DetailsNoMatch() = Details(details(DesignKind.DIGITAL_CLOCK, ExploreFilters(text = "zzz")))
@Preview(name = "Details invalid id", widthDp = 393, heightDp = 852) @Composable private fun DetailsInvalid() = Details(details(null))
@Preview(name = "Details loading", widthDp = 393, heightDp = 852) @Composable private fun DetailsLoading() = Details(details(null, loading = true))
@Preview(name = "Details compact 320x568", widthDp = 320, heightDp = 568) @Composable private fun DetailsCompact() = Details(details(DesignKind.DIGITAL_CLOCK))
@Preview(name = "Details tablet", widthDp = 1280, heightDp = 800) @Composable private fun DetailsTablet() = Details(details(DesignKind.DIGITAL_CLOCK))
@Preview(name = "Details light", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_NO) @Composable private fun DetailsLight() = Details(details(DesignKind.DIGITAL_CLOCK), dark = false)
@Preview(name = "Details font 2.0", widthDp = 393, heightDp = 852, fontScale = 2f) @Composable private fun DetailsBigText() = Details(details(DesignKind.DIGITAL_CLOCK))
