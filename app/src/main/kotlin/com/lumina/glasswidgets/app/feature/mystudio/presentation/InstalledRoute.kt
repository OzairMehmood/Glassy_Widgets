package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Screen 22. Returning from the editor or the launcher asks the system again which widgets exist. */
@Composable
internal fun InstalledRoute(reduceMotion: Boolean, links: InstalledLinks, modifier: Modifier = Modifier) {
    val viewModel = studioViewModel<InstalledViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(MyStudioAction.Resumed)
        onPauseOrDispose { }
    }
    StudioEffects(state.studio, viewModel::onAction, snackbar, links.onEdit, links.onSimulate)
    InstalledScreen(state, viewModel::onAction, viewModel::onEvent, reduceMotion, snackbar, links, modifier)
}
