package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import javax.inject.Inject

private data class LibraryLocal(
    val tab: LibraryTab = LibraryTab.Creations,
    val creations: TabQuery = TabQuery(),
    val drafts: TabQuery = TabQuery(),
    val selecting: Boolean = false,
    val picked: Set<String> = emptySet(),
)

/** Screen 23. Shared operations come from [StudioWorkspace]; this adds the two tabs, their queries and the selection. */
@HiltViewModel
internal class LibraryViewModel @Inject constructor(
    repo: DesignRepository,
    bindings: WidgetBindingRepository,
    widgets: InstalledWidgets,
    photos: PhotoAssets,
) : ViewModel() {
    private val workspace = StudioWorkspace(repo, bindings, widgets, photos, viewModelScope).also { it.start() }
    private val local = MutableStateFlow(LibraryLocal())

    val uiState: StateFlow<LibraryUiState> = combine(workspace.state, local) { s, l ->
        LibraryUiState(s, l.tab, l.creations, l.drafts, l.selecting, l.picked)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibraryUiState())

    fun onAction(action: MyStudioAction) = workspace.onAction(action)

    /** Bulk delete of exactly what the screen shows as selected. */
    fun deleteSelected() {
        val s = uiState.value
        if (s.selected.isNotEmpty()) workspace.onAction(MyStudioAction.AskDeleteMany(s.selected, s.isDrafts))
    }

    fun onEvent(event: LibraryEvent) = local.update { l ->
        fun tabQuery(f: (TabQuery) -> TabQuery) = if (l.tab == LibraryTab.Creations) l.copy(creations = f(l.creations)) else l.copy(drafts = f(l.drafts))
        when (event) {
            // A different tab is a different collection: selection never travels with the user.
            is LibraryEvent.OpenTab -> if (event.tab == l.tab) l else l.copy(tab = event.tab, selecting = false, picked = emptySet())
            is LibraryEvent.Text -> tabQuery { it.copy(text = event.value.take(MAX_QUERY)) }
            is LibraryEvent.Category -> tabQuery { it.copy(category = event.kind) }
            is LibraryEvent.Sort -> tabQuery { it.copy(sort = event.sort) }
            LibraryEvent.ClearFilters -> tabQuery { it.copy(text = "", category = null) }
            is LibraryEvent.StartSelecting -> l.copy(selecting = true, picked = l.picked + listOfNotNull(event.id))
            is LibraryEvent.Toggle -> l.copy(picked = if (event.id in l.picked) l.picked - event.id else l.picked + event.id)
            LibraryEvent.SelectAllVisible -> l.copy(picked = l.picked + uiState.value.visible.map { it.id })
            LibraryEvent.ClearSelection -> l.copy(picked = emptySet())
            LibraryEvent.StopSelecting -> l.copy(selecting = false, picked = emptySet())
        }
    }

    private companion object { const val MAX_QUERY = 60 }
}
