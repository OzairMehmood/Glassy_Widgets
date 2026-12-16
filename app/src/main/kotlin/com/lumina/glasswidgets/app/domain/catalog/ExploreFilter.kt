package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize

/** Only orderings backed by real data; no popularity or rating sorts exist. */
enum class SortOrder { RECOMMENDED, NAME_ASC, NAME_DESC }

/** Explore criteria; combine with AND. Empty sets mean "any". */
data class ExploreFilters(
    val text: String = "",
    val category: WidgetCategory? = null,
    val materials: Set<GlassMaterial> = emptySet(),
    val sizes: Set<WidgetSize> = emptySet(),
    val sort: SortOrder = SortOrder.RECOMMENDED,
) {
    /** Filters that live in the advanced sheet. */
    val advancedCount: Int get() = materials.size + sizes.size
    val isActive: Boolean get() = text.isNotBlank() || category != null || advancedCount > 0
}

/** Entry criteria handed to Explore by another screen; all defaults mean "keep what Explore already has". */
data class ExploreSeed(
    val query: String = "",
    val category: WidgetCategory? = null,
    val material: GlassMaterial? = null,
) {
    val isEmpty: Boolean get() = query.isBlank() && category == null && material == null
}

/** Filters then sorts [templates]; [SortOrder.RECOMMENDED] keeps catalogue order (sorts are stable). */
fun exploreCatalog(templates: List<CatalogTemplate>, f: ExploreFilters): List<CatalogTemplate> {
    val filtered = templates.filter { t ->
        t.matchesText(f.text) &&
            (f.category == null || t.category == f.category) &&
            (f.materials.isEmpty() || t.material in f.materials) &&
            (f.sizes.isEmpty() || t.size in f.sizes)
    }
    return when (f.sort) {
        SortOrder.RECOMMENDED -> filtered
        SortOrder.NAME_ASC -> filtered.sortedBy { it.name.lowercase() }
        SortOrder.NAME_DESC -> filtered.sortedByDescending { it.name.lowercase() }
    }
}
