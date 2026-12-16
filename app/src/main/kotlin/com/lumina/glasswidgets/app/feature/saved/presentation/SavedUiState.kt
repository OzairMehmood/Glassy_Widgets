package com.lumina.glasswidgets.app.feature.saved.presentation

import androidx.compose.runtime.Immutable
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.SavedFilters
import com.lumina.glasswidgets.app.domain.catalog.SavedSort

/** The one removal that Undo can still reverse; [token] makes an older snackbar's Undo stale. */
@Immutable
internal data class PendingUndo(val token: Long, val id: WidgetTemplateId, val savedAt: Long)

@Immutable
internal data class SavedUiState(
    val loading: Boolean = true,
    val loadFailed: Boolean = false,
    /** Favourites that exist in the catalogue, before search and category. */
    val favouriteCount: Int = 0,
    val filters: SavedFilters = SavedFilters(),
    /** Categories that actually have a favourite. */
    val categories: List<WidgetCategory> = emptyList(),
    val results: List<CatalogTemplate> = emptyList(),
    val pendingUndo: PendingUndo? = null,
    /** A failed remove / undo write; shown once, then cleared by [SavedAction.ErrorShown]. */
    val updateFailed: Boolean = false,
) {
    val isEmpty: Boolean get() = !loading && !loadFailed && favouriteCount == 0
    val noMatches: Boolean get() = !loading && !loadFailed && favouriteCount > 0 && results.isEmpty()
}

internal sealed interface SavedAction {
    data class QueryChanged(val text: String) : SavedAction
    data class CategorySelected(val category: WidgetCategory?) : SavedAction
    data class SortSelected(val sort: SavedSort) : SavedAction
    data object ClearFilters : SavedAction
    data class Remove(val id: WidgetTemplateId) : SavedAction
    data class Undo(val token: Long) : SavedAction
    /** The snackbar for [token] went away without Undo. */
    data class UndoExpired(val token: Long) : SavedAction
    data object ErrorShown : SavedAction
    data object Retry : SavedAction
}
