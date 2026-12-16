package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.runtime.Immutable
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignSort
import com.lumina.glasswidgets.app.domain.design.categoriesOf
import com.lumina.glasswidgets.app.domain.design.queried
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab

internal val LibrarySorts = listOf(DesignSort.RECENT, DesignSort.OLDEST, DesignSort.NAME_ASC, DesignSort.NAME_DESC)

/** Search, category and sort of one tab. Each tab keeps its own, so switching tabs never loses them. */
internal data class TabQuery(val text: String = "", val category: DesignKind? = null, val sort: DesignSort = DesignSort.RECENT)

@Immutable
internal data class LibraryUiState(
    val studio: MyStudioUiState = MyStudioUiState(),
    val tab: LibraryTab = LibraryTab.Creations,
    val creationsQuery: TabQuery = TabQuery(),
    val draftsQuery: TabQuery = TabQuery(),
    val selecting: Boolean = false,
    private val picked: Set<String> = emptySet(),
) {
    val source: List<WidgetDesign> = if (tab == LibraryTab.Creations) studio.designs else studio.drafts
    private val rawQuery = if (tab == LibraryTab.Creations) creationsQuery else draftsQuery
    val categories: List<DesignKind> = categoriesOf(source)
    val query: TabQuery = rawQuery.copy(category = rawQuery.category?.takeIf { it in categories })
    val visible: List<WidgetDesign> = source.queried({ it }, query.text, query.category, query.sort)
    val filtering: Boolean = query.text.isNotBlank() || query.category != null
    /** Only what is visible and still stored counts as selected, so a bulk action never touches an item the user cannot see. */
    val selected: Set<String> = if (selecting) visible.mapTo(HashSet()) { it.id }.also { it.retainAll(picked) } else emptySet()
    val isDrafts: Boolean get() = tab == LibraryTab.Drafts
}

internal sealed interface LibraryEvent {
    data class OpenTab(val tab: LibraryTab) : LibraryEvent
    data class Text(val value: String) : LibraryEvent
    data class Category(val kind: DesignKind?) : LibraryEvent
    data class Sort(val sort: DesignSort) : LibraryEvent
    data object ClearFilters : LibraryEvent
    /** Long press or the explicit Select action; [id] is selected right away when given. */
    data class StartSelecting(val id: String? = null) : LibraryEvent
    data class Toggle(val id: String) : LibraryEvent
    data object SelectAllVisible : LibraryEvent
    data object ClearSelection : LibraryEvent
    data object StopSelecting : LibraryEvent
}
