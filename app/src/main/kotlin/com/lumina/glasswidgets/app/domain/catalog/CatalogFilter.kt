package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId

/** Which slice of the catalogue a browse request starts from. */
enum class CatalogScope { ALL, POPULAR }

/** All criteria are optional and combine with AND. */
data class CatalogQuery(
    val text: String = "",
    val category: WidgetCategory? = null,
    val material: GlassMaterial? = null,
    val scope: CatalogScope? = null,
) {
    val isActive: Boolean get() = text.isNotBlank() || category != null || material != null || scope != null
}

/** Display order of the curated list is preserved for [CatalogScope.POPULAR]. */
fun filterCatalog(
    templates: List<CatalogTemplate>,
    popularIds: List<WidgetTemplateId>,
    query: CatalogQuery,
): List<CatalogTemplate> {
    val base = when (query.scope) {
        CatalogScope.POPULAR -> popularIds.mapNotNull { id -> templates.firstOrNull { it.id == id } }
        CatalogScope.ALL, null -> templates
    }
    val needle = query.text.trim()
    return base.filter { t ->
        (query.category == null || t.category == query.category) &&
            (query.material == null || t.material == query.material) &&
            t.matchesText(needle)
    }
}

/** "CLOCK" -> "clock", "APP_LAUNCHER" -> "app launcher". */
private fun WidgetCategory.searchLabel() = name.lowercase().replace('_', ' ')

/**
 * Shared search rule: blank matches everything; otherwise a case-insensitive hit on the name, category,
 * material, or an exact grid size such as "2x2" / "2 x 2" / "2 \u00D7 2".
 */
fun CatalogTemplate.matchesText(text: String): Boolean {
    val needle = text.trim()
    if (needle.isEmpty()) return true
    val sizeKey = needle.lowercase().filterNot { it == ' ' }.replace('\u00D7', 'x')
    return name.contains(needle, ignoreCase = true) ||
        category.searchLabel().contains(needle, ignoreCase = true) ||
        material.name.lowercase().contains(needle, ignoreCase = true) ||
        (SIZE_QUERY.matches(sizeKey) && sizeKey == "${size.columns}x${size.rows}")
}

private val SIZE_QUERY = Regex("\\d+x\\d+")
