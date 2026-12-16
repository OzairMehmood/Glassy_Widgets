package com.lumina.glasswidgets.app.feature.explore.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.domain.catalog.ExploreFilters
import com.lumina.glasswidgets.app.domain.catalog.exploreCatalog
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** State holder of Explore. Shares the catalogue and favourites repositories with Home. */
@HiltViewModel
internal class ExploreViewModel @Inject constructor(
    catalog: WidgetCatalogRepository,
    private val favourites: FavouriteTemplatesRepository,
) : ViewModel() {

    private val templates = catalog.templates
    private val categories = templates.map { it.category }.distinct()
    private val materials = templates.map { it.material }.distinct()
    private val sizes = templates.map { it.size }.distinct()

    private val filters = MutableStateFlow(ExploreFilters())
    private val draft = MutableStateFlow<ExploreDraft?>(null)
    private val notice = MutableStateFlow<ExploreNotice?>(null)

    /** Grid scroll position, kept so switching tabs returns the user to where they were. */
    var scrollIndex = 0
    var scrollOffset = 0

    val uiState: StateFlow<ExploreUiState> = combine(filters, draft, favourites.favouriteIds, notice) { f, d, favs, n ->
        ExploreUiState(
            filters = f,
            categories = categories,
            materials = materials,
            sizes = sizes,
            results = exploreCatalog(templates, f),
            favouriteIds = favs,
            draft = d,
            draftCount = d?.let { exploreCatalog(templates, f.copy(materials = it.materials, sizes = it.sizes)).size } ?: 0,
            notice = n,
        )
    }.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000),
        ExploreUiState(categories = categories, materials = materials, sizes = sizes, results = templates),
    )

    fun onAction(action: ExploreAction) {
        when (action) {
            is ExploreAction.QueryChanged -> filters.update { it.copy(text = action.text) }
            is ExploreAction.CategorySelected -> filters.update { it.copy(category = action.category) }
            is ExploreAction.SortSelected -> filters.update { it.copy(sort = action.sort) }
            is ExploreAction.RemoveMaterial -> filters.update { it.copy(materials = it.materials - action.material) }
            is ExploreAction.RemoveSize -> filters.update { it.copy(sizes = it.sizes - action.size) }
            ExploreAction.ClearFilters -> filters.update { ExploreFilters(sort = it.sort) }
            ExploreAction.OpenSheet -> filters.value.let { draft.value = ExploreDraft(it.materials, it.sizes) }
            ExploreAction.DismissSheet -> draft.value = null
            is ExploreAction.DraftMaterial -> draft.update { d -> d?.copy(materials = d.materials.toggled(action.material)) }
            is ExploreAction.DraftSize -> draft.update { d -> d?.copy(sizes = d.sizes.toggled(action.size)) }
            ExploreAction.DraftReset -> draft.update { d -> if (d != null) ExploreDraft() else null }
            ExploreAction.ApplyDraft -> {
                draft.value?.let { d -> filters.update { it.copy(materials = d.materials, sizes = d.sizes) } }
                draft.value = null
            }
            is ExploreAction.ToggleFavourite -> viewModelScope.launch {
                try {
                    favourites.toggle(action.id)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // shortcut: a failed write leaves the heart unchanged; add error reporting with crash reporting.
                }
            }
            is ExploreAction.Navigate -> notice.value = action.notice
            ExploreAction.NoticeShown -> notice.value = null
            is ExploreAction.ApplySeed -> if (!action.seed.isEmpty) {
                filters.update {
                    ExploreFilters(
                        text = action.seed.query,
                        category = action.seed.category,
                        materials = setOfNotNull(action.seed.material),
                        sort = it.sort,
                    )
                }
            }
        }
    }
}

private fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item
