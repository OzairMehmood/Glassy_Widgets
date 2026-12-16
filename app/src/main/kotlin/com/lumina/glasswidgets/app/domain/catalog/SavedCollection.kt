package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId

enum class SavedSort { RECENT, OLDEST, NAME_ASC, NAME_DESC }

data class SavedFilters(
    val text: String = "",
    val category: WidgetCategory? = null,
    val sort: SavedSort = SavedSort.RECENT,
) {
    val isActive: Boolean get() = text.isNotBlank() || category != null
}

/** Favourites that still exist in the catalogue. Ids missing from it are kept in storage, only hidden here. */
fun resolveSaved(templates: List<CatalogTemplate>, saved: Map<WidgetTemplateId, Long>): List<CatalogTemplate> =
    templates.filter { it.id in saved }

/**
 * Search (shared [matchesText] rule) + category + sort. A favourite without a stored time (saved before
 * timestamps existed) counts as 0, so it sorts as the oldest; ties fall back to name then id, so the
 * order is deterministic.
 */
fun filterSaved(resolved: List<CatalogTemplate>, saved: Map<WidgetTemplateId, Long>, f: SavedFilters): List<CatalogTemplate> {
    val byName = compareBy<CatalogTemplate>({ it.name.lowercase() }, { it.id.value })
    val at = { t: CatalogTemplate -> saved[t.id] ?: 0L }
    val order = when (f.sort) {
        SavedSort.RECENT -> compareByDescending(at).then(byName)
        SavedSort.OLDEST -> compareBy(at).then(byName)
        SavedSort.NAME_ASC -> byName
        SavedSort.NAME_DESC -> byName.reversed()
    }
    return resolved.filter { (f.category == null || it.category == f.category) && it.matchesText(f.text) }.sortedWith(order)
}
