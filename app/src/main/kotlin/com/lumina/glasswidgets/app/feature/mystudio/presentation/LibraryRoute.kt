package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab

/**
 * Screen 23. [initialTab] is applied once per visit (a flag saved with the entry), so coming back from the editor keeps
 * whichever tab the user had switched to meanwhile. Each tab keeps its own scroll position.
 */
@Composable
internal fun LibraryRoute(initialTab: LibraryTab, reduceMotion: Boolean, links: LibraryLinks, modifier: Modifier = Modifier) {
    val viewModel = studioViewModel<LibraryViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var applied by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(applied) {
        if (!applied) { viewModel.onEvent(LibraryEvent.OpenTab(initialTab)); applied = true }
    }
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(MyStudioAction.Resumed)
        onPauseOrDispose { }
    }
    val grids = LibraryTab.entries.associateWith { rememberLazyGridState() }
    StudioEffects(state.studio, viewModel::onAction, snackbar, links.onEdit, links.onSimulate)
    LibraryScreen(state, viewModel::onAction, viewModel::onEvent, viewModel::deleteSelected, reduceMotion, snackbar, links, modifier, grids.getValue(state.tab))
}
