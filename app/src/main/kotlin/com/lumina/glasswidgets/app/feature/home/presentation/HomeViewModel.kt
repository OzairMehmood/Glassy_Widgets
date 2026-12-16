package com.lumina.glasswidgets.app.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.domain.catalog.CatalogQuery
import com.lumina.glasswidgets.app.domain.catalog.CatalogScope
import com.lumina.glasswidgets.app.domain.catalog.filterCatalog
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

/** State holder of the Home dashboard. The catalogue is static; only filters and favourites change. */
@HiltViewModel
internal class HomeViewModel @Inject constructor(
    catalog: WidgetCatalogRepository,
    private val favourites: FavouriteTemplatesRepository,
) : ViewModel() {

    private val templates = catalog.templates
    private val popular = catalog.popularIds.mapNotNull { id -> templates.firstOrNull { it.id == id } }

    private val query = MutableStateFlow(CatalogQuery())
    private val notice = MutableStateFlow<HomeDestination?>(null)

    val uiState: StateFlow<HomeUiState> = combine(query, favourites.favouriteIds, notice) { q, favs, n ->
        HomeUiState(
            query = q,
            templates = templates,
            popular = popular,
            results = if (q.isActive) filterCatalog(templates, catalog.popularIds, q) else emptyList(),
            favouriteIds = favs,
            notice = n,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState(templates = templates, popular = popular))

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.QueryChanged -> query.update { it.copy(text = action.text) }
            is HomeAction.CategorySelected -> query.update {
                val target = action.category.category
                when {
                    target == null -> it.copy(category = null, scope = CatalogScope.ALL) // "More"
                    it.category == target -> it.copy(category = null)
                    else -> it.copy(category = target)
                }
            }
            is HomeAction.MaterialSelected -> query.update {
                it.copy(material = if (it.material == action.material) null else action.material)
            }
            is HomeAction.ViewAll -> query.update { it.copy(scope = action.scope) }
            HomeAction.ExploreFeatured -> query.update { it.copy(material = FeaturedMaterial) }
            HomeAction.ClearFilters -> query.value = CatalogQuery()
            is HomeAction.ToggleFavourite -> viewModelScope.launch {
                try {
                    favourites.toggle(action.id)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // shortcut: a failed write leaves the heart unchanged; add error reporting with crash reporting.
                }
            }
            is HomeAction.Navigate -> notice.value = action.destination
            HomeAction.NoticeShown -> notice.value = null
        }
    }
}
