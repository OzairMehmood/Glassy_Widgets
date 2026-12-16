package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.photo

/** A widget instance that is really on the home screen and bound to a saved design. [sharedWith] counts every such instance of that design. */
data class InstalledInstance(val appWidgetId: Int, val design: WidgetDesign, val sharedWith: Int)

/** A live widget the dashboard cannot show as installed: never given a design, or its design was deleted ([missingDesignId]). */
data class UnboundInstance(val appWidgetId: Int, val missingDesignId: String?)

/**
 * [instances] are ordered by appWidgetId, highest first (the system hands ids out in increasing order; no install
 * time is stored, so this is not a date). [unbound] are live instances with no usable design. [stale] are bindings
 * whose widget the system no longer hosts.
 */
data class InstalledSummary(
    val instances: List<InstalledInstance>,
    val unbound: List<UnboundInstance> = emptyList(),
    val stale: List<Int> = emptyList(),
) {
    val withoutDesign: Int get() = unbound.size
}

/**
 * Installed = alive in AppWidgetManager AND bound to an existing design. Stale bindings (widget removed in the
 * launcher without a callback) and pending pin requests (never in [liveIds] until the launcher confirms) are not counted.
 */
fun reconcileInstalled(bindings: Map<Int, String>, liveIds: Set<Int>, designs: List<WidgetDesign>): InstalledSummary {
    val byId = designs.associateBy { it.id }
    val valid = liveIds.mapNotNull { id -> bindings[id]?.let { d -> byId[d]?.let { id to it } } }
    val perDesign = valid.groupingBy { it.second.id }.eachCount()
    val validIds = valid.map { it.first }.toSet()
    return InstalledSummary(
        instances = valid.sortedByDescending { it.first }.map { (id, d) -> InstalledInstance(id, d, perDesign.getValue(d.id)) },
        unbound = liveIds.filter { it !in validIds }.sortedDescending().map { UnboundInstance(it, bindings[it]) },
        stale = bindings.keys.filter { it !in liveIds }.sorted(),
    )
}

/** Sort orders offered by the management screens; each screen offers the subset that makes sense for it. */
enum class DesignSort(val comparator: Comparator<WidgetDesign>) {
    NAME_ASC(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name }),
    NAME_DESC(compareByDescending(String.CASE_INSENSITIVE_ORDER) { it.name }),
    /** Category in catalogue order, then name. */
    CATEGORY(compareBy<WidgetDesign> { it.kind.ordinal }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.name }),
    RECENT(compareByDescending { it.updatedAt }),
    OLDEST(compareBy { it.updatedAt }),
}

/** What a search matches: the user's name plus the category, glass material and size metadata. */
fun searchText(d: WidgetDesign): String =
    listOf(d.name, d.kind.name.replace('_', ' '), d.glass.material.name.replace('_', ' '), d.size.label, d.size.name).joinToString(" ").lowercase()

/** Categories that actually occur, in catalogue order: the filter chips never offer an empty result. */
fun categoriesOf(designs: List<WidgetDesign>): List<DesignKind> = designs.map { it.kind }.distinct().sortedBy { it.ordinal }

/** Search, category filter and sort in one pass. The sort is stable, so equal keys keep their incoming order. */
fun <T> List<T>.queried(design: (T) -> WidgetDesign, text: String, category: DesignKind?, sort: DesignSort): List<T> {
    val needle = text.trim().lowercase()
    return filter { category == null || design(it).kind == category }
        .filter { needle.isEmpty() || searchText(design(it)).contains(needle) }
        .sortedWith { a, b -> sort.comparator.compare(design(a), design(b)) }
}

/** Most recently modified first; equal times fall back to the id so the order never flickers. */
fun recentFirst(designs: List<WidgetDesign>): List<WidgetDesign> =
    designs.sortedWith(compareByDescending<WidgetDesign> { it.updatedAt }.thenBy { it.id })

private const val COPY_SUFFIX = " copy"

/** Independent copy: new id and times, same configuration. Photo files stay referenced by name (see [referencedPhotos]). */
fun duplicateDesign(source: WidgetDesign, newId: String, now: Long): WidgetDesign =
    source.copy(
        id = newId,
        name = source.name.take(MAX_NAME_LENGTH - COPY_SUFFIX.length) + COPY_SUFFIX,
        createdAt = now,
        updatedAt = now,
    )

/** Photo files that any design or draft still points at; everything else in the photo directory may be deleted. */
fun referencedPhotos(designsAndDrafts: List<WidgetDesign>): Set<String> =
    designsAndDrafts.flatMap { it.parts() }.filter { it.kind == DesignKind.PHOTO }.mapNotNull { it.photo.file }.toSet()
