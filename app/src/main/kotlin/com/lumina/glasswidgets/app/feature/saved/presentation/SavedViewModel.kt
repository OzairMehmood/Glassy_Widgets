package com.lumina.glasswidgets.app.feature.saved.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.SavedFilters
import com.lumina.glasswidgets.app.domain.catalog.filterSaved
import com.lumina.glasswidgets.app.domain.catalog.resolveSaved
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** State holder of Saved (Screen 20). Uses the same favourites repository as Home, Explore and Details. */
@HiltViewModel
internal class SavedViewModel @Inject constructor(
    private val catalog: WidgetCatalogRepository,
    private val favourites: FavouriteTemplatesRepository,
) : ViewModel() {

    private sealed interface Load {
        data class Ok(val saved: Map<WidgetTemplateId, Long>) : Load
        data object Failed : Load
    }

    private val filters = MutableStateFlow(SavedFilters())
    private val retry = MutableStateFlow(0)
    private val pending = MutableStateFlow<PendingUndo?>(null)
    private val updateFailed = MutableStateFlow(false)
    private var latest: Map<WidgetTemplateId, Long> = emptyMap()
    private var nextToken = 0L

    /** List scroll position, kept so switching tabs or returning from Details restores it. */
    var scrollIndex = 0
    var scrollOffset = 0

    @OptIn(ExperimentalCoroutinesApi::class)
    private val load: Flow<Load> = retry.flatMapLatest {
        favourites.saved.onEach { latest = it }.map<_, Load> { Load.Ok(it) }.catch { if (it is CancellationException) throw it else emit(Load.Failed) }
    }

    val uiState: StateFlow<SavedUiState> = combine(filters, load, pending, updateFailed) { f, l, p, failed ->
        when (l) {
            Load.Failed -> SavedUiState(loading = false, loadFailed = true, filters = f)
            is Load.Ok -> {
                val resolved = resolveSaved(catalog.templates, l.saved)
                val categories = resolved.map { it.category }.distinct()
                // A category whose last favourite was removed falls back to All; it comes back if Undo restores it.
                val effective = f.copy(category = f.category.takeIf { it in categories })
                SavedUiState(
                    loading = false, favouriteCount = resolved.size, filters = effective, categories = categories,
                    results = filterSaved(resolved, l.saved, effective), pendingUndo = p, updateFailed = failed,
                )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedUiState())

    fun onAction(action: SavedAction) {
        when (action) {
            is SavedAction.QueryChanged -> filters.update { it.copy(text = action.text) }
            is SavedAction.CategorySelected -> filters.update { it.copy(category = action.category) }
            is SavedAction.SortSelected -> filters.update { it.copy(sort = action.sort) }
            SavedAction.ClearFilters -> filters.update { SavedFilters(sort = it.sort) }
            is SavedAction.Remove -> remove(action.id)
            is SavedAction.Undo -> undo(action.token)
            is SavedAction.UndoExpired -> pending.update { if (it?.token == action.token) null else it }
            SavedAction.ErrorShown -> updateFailed.value = false
            SavedAction.Retry -> retry.update { it + 1 }
        }
    }

    private fun remove(id: WidgetTemplateId) {
        val at = latest[id] ?: return // already gone: a second tap during the exit animation
        viewModelScope.launch {
            write {
                favourites.remove(id)
                // A newer removal replaces the older one, so an older snackbar's Undo can no longer fire.
                pending.value = PendingUndo(++nextToken, id, at)
            }
        }
    }

    private fun undo(token: Long) {
        val p = pending.value?.takeIf { it.token == token } ?: return // stale Undo
        pending.value = null
        // restore() is a no-op when the template was favourited again elsewhere, so nothing is overwritten.
        viewModelScope.launch { write { favourites.restore(p.id, p.savedAt) } }
    }

    private suspend fun write(block: suspend () -> Unit) {
        try {
            block()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            updateFailed.value = true
        }
    }
}
