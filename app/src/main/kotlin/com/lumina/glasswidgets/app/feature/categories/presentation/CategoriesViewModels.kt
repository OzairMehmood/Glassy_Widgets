package com.lumina.glasswidgets.app.feature.categories.presentation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.CategoryDiscovery
import com.lumina.glasswidgets.app.domain.catalog.CategoryTemplateView
import com.lumina.glasswidgets.app.domain.catalog.ExploreFilters
import com.lumina.glasswidgets.app.domain.catalog.SortOrder
import com.lumina.glasswidgets.app.domain.catalog.categoryTemplates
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

/** Screen 24 state. Search text lives here so it survives opening a category and coming back. */
@HiltViewModel
internal class AllCategoriesViewModel @Inject constructor(catalog: WidgetCatalogRepository) : ViewModel() {
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query

    /** Real catalogue template counts per category; a category with none is simply absent. */
    val counts: Map<DesignKind, Int> = catalog.templates.mapNotNull { CategoryDiscovery.kindOf(it) }.groupingBy { it }.eachCount()

    fun setQuery(text: String) { _query.value = text }
}

@Immutable
internal data class CategoryDetailsUiState(
    /** True until [CategoryDetailsViewModel.load] has run. */
    val loading: Boolean = true,
    /** Null once loaded means the category id is unknown. */
    val kind: DesignKind? = null,
    val filters: ExploreFilters = ExploreFilters(),
    val view: CategoryTemplateView = CategoryTemplateView(emptyList(), emptyList(), emptyList(), emptyList()),
    val favouriteIds: Set<WidgetTemplateId> = emptySet(),
) {
    val hasTemplates: Boolean get() = view.all.isNotEmpty()
    val filtering: Boolean get() = filters.isActive
}

internal sealed interface CategoryAction {
    data class Query(val text: String) : CategoryAction
    data class ToggleMaterial(val material: GlassMaterial) : CategoryAction
    data class ToggleSize(val size: WidgetSize) : CategoryAction
    data class Sort(val order: SortOrder) : CategoryAction
    data object Clear : CategoryAction
    data class ToggleFavourite(val id: WidgetTemplateId) : CategoryAction
}

/** One class for every category: the id picks the data, nothing is category-specific. */
@HiltViewModel
internal class CategoryDetailsViewModel @Inject constructor(
    private val catalog: WidgetCatalogRepository,
    private val favourites: FavouriteTemplatesRepository,
) : ViewModel() {
    private val categoryId = MutableStateFlow<String?>(null)
    private val filters = MutableStateFlow(ExploreFilters())

    val uiState: StateFlow<CategoryDetailsUiState> = combine(categoryId, filters, favourites.favouriteIds) { id, f, favs ->
        if (id == null) return@combine CategoryDetailsUiState()
        val kind = CategoryDiscovery.parse(id)
        CategoryDetailsUiState(
            loading = false, kind = kind, filters = f, favouriteIds = favs,
            view = if (kind == null) CategoryDetailsUiState().view else categoryTemplates(kind, catalog.templates, f),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CategoryDetailsUiState())

    fun load(id: String) { if (categoryId.value != id) categoryId.value = id }

    fun onAction(action: CategoryAction) {
        when (action) {
            is CategoryAction.Query -> filters.update { it.copy(text = action.text) }
            is CategoryAction.ToggleMaterial -> filters.update { it.copy(materials = it.materials.toggled(action.material)) }
            is CategoryAction.ToggleSize -> filters.update { it.copy(sizes = it.sizes.toggled(action.size)) }
            is CategoryAction.Sort -> filters.update { it.copy(sort = action.order) }
            CategoryAction.Clear -> filters.update { ExploreFilters(sort = it.sort) }
            is CategoryAction.ToggleFavourite -> viewModelScope.launch {
                try {
                    favourites.toggle(action.id)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // shortcut: a failed write leaves the heart unchanged, as on Explore; report it with crash reporting.
                }
            }
        }
    }
}

private fun <T> Set<T>.toggled(item: T): Set<T> = if (item in this) this - item else this + item

/** Activity-scoped, like every other screen here; [key] keeps one instance (and its filters) per category. */
@Composable
internal inline fun <reified VM : ViewModel> categoryViewModel(key: String): VM {
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    return remember(activity, key) { ViewModelProvider(activity)[key, VM::class.java] }
}
