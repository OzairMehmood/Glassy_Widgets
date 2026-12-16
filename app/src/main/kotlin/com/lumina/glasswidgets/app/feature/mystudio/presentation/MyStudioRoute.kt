package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Stateful My Studio route. Coming back to the front (from the editor, a manager screen or the launcher) asks the
 * system again which widgets exist.
 */
@Composable
internal fun MyStudioRoute(reduceMotion: Boolean, links: MyStudioLinks, modifier: Modifier = Modifier) {
    val viewModel = studioViewModel<MyStudioViewModel>()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LifecycleResumeEffect(Unit) {
        viewModel.onAction(MyStudioAction.Resumed)
        onPauseOrDispose { }
    }
    StudioEffects(state, viewModel::onAction, snackbar, links.onEdit, links.onSimulate)
    MyStudioScreen(state, viewModel::onAction, reduceMotion, snackbar, links, modifier)
}
