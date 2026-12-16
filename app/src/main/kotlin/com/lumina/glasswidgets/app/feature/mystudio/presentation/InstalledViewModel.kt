package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.DesignSort
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private data class Query(val text: String = "", val category: DesignKind? = null, val sort: DesignSort = DesignSort.RECENT)

/** Screen 22. Shared operations come from [StudioWorkspace]; this adds only the search, filter and sort of the list. */
@HiltViewModel
internal class InstalledViewModel @Inject constructor(
    repo: DesignRepository,
    bindings: WidgetBindingRepository,
    widgets: InstalledWidgets,
    photos: PhotoAssets,
) : ViewModel() {
    private val workspace = StudioWorkspace(repo, bindings, widgets, photos, viewModelScope).also { it.start() }
    private val query = MutableStateFlow(Query())

    val uiState: StateFlow<InstalledUiState> = combine(workspace.state, query) { s, q -> InstalledUiState(s, q.text, q.category, q.sort) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InstalledUiState())

    fun onAction(action: MyStudioAction) = workspace.onAction(action)

    fun onEvent(event: InstalledEvent) = when (event) {
        is InstalledEvent.Text -> query.update { it.copy(text = event.value.take(MAX_QUERY)) }
        is InstalledEvent.Category -> query.update { it.copy(category = event.kind) }
        is InstalledEvent.Sort -> query.update { it.copy(sort = event.sort) }
        InstalledEvent.ClearFilters -> query.update { it.copy(text = "", category = null) }
    }

    private companion object { const val MAX_QUERY = 60 }
}
