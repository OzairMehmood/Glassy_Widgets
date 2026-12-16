package com.lumina.glasswidgets.app.feature.home.presentation

import androidx.compose.runtime.Immutable
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.CatalogQuery
import com.lumina.glasswidgets.app.domain.catalog.CatalogScope

/** The eight category tiles. [category] null is "More": browse the whole catalogue. */
internal enum class HomeCategory(val category: WidgetCategory?) {
    Clock(WidgetCategory.CLOCK),
    Weather(WidgetCategory.WEATHER),
    Battery(WidgetCategory.BATTERY),
    Calendar(WidgetCategory.CALENDAR),
    Music(WidgetCategory.MUSIC),
    Photo(WidgetCategory.PHOTO),
    Notes(WidgetCategory.NOTES),
    More(null),
}

/** The materials shown in "Explore glass styles", in display order. */
internal val HomeMaterials = listOf(
    GlassMaterial.LIQUID, GlassMaterial.FROSTED, GlassMaterial.SMOKED,
    GlassMaterial.CRYSTAL, GlassMaterial.HOLOGRAPHIC, GlassMaterial.LUXURY,
)

/** Destinations reachable from Home that do not exist yet; they show an honest notice instead. */
internal enum class HomeDestination { Explore, Create }

/** The featured hero collection: a material shown as a curated set. */
internal val FeaturedMaterial = GlassMaterial.LIQUID

@Immutable
internal data class HomeUiState(
    val query: CatalogQuery = CatalogQuery(),
    val templates: List<CatalogTemplate> = emptyList(),
    val popular: List<CatalogTemplate> = emptyList(),
    /** Templates matching [query]; only meaningful while [isFiltering]. */
    val results: List<CatalogTemplate> = emptyList(),
    val favouriteIds: Set<WidgetTemplateId> = emptySet(),
    /** One-shot notice for a destination that is not implemented yet; cleared by [HomeAction.NoticeShown]. */
    val notice: HomeDestination? = null,
) {
    val isFiltering: Boolean get() = query.isActive
    val selectedCategory: HomeCategory?
        get() = query.category?.let { c -> HomeCategory.entries.firstOrNull { it.category == c } }
    val selectedMaterial: GlassMaterial? get() = query.material
}

internal sealed interface HomeAction {
    data class QueryChanged(val text: String) : HomeAction
    data class CategorySelected(val category: HomeCategory) : HomeAction
    data class MaterialSelected(val material: GlassMaterial) : HomeAction
    data class ViewAll(val scope: CatalogScope) : HomeAction
    data object ExploreFeatured : HomeAction
    data object ClearFilters : HomeAction
    data class ToggleFavourite(val id: WidgetTemplateId) : HomeAction
    data class Navigate(val destination: HomeDestination) : HomeAction
    data object NoticeShown : HomeAction
}
