package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

/** My Studio dashboard: the shared [StudioWorkspace] and nothing else, because the dashboard has no query state. */
@HiltViewModel
internal class MyStudioViewModel @Inject constructor(
    repo: DesignRepository,
    bindings: WidgetBindingRepository,
    widgets: InstalledWidgets,
    photos: PhotoAssets,
) : ViewModel() {
    private val workspace = StudioWorkspace(repo, bindings, widgets, photos, viewModelScope).also { it.start() }
    val uiState: StateFlow<MyStudioUiState> = workspace.state
    fun onAction(action: MyStudioAction) = workspace.onAction(action)
}
