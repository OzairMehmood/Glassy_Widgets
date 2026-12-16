package com.lumina.glasswidgets.app.feature.saved.presentation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId

/**
 * Stateful Saved route. Activity-scoped ViewModel (same convention as Home and Explore), which is what
 * keeps search, category, sort and scroll across tab switches and a round trip to Widget Details.
 */
@Composable
internal fun SavedRoute(
    reduceMotion: Boolean,
    onOpenHome: () -> Unit,
    onOpenExplore: () -> Unit,
    onCreate: () -> Unit,
    onOpenDetails: (WidgetTemplateId) -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    val viewModel = remember(activity) { ViewModelProvider(activity)[SavedViewModel::class.java] }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val grid = rememberLazyGridState(viewModel.scrollIndex, viewModel.scrollOffset)
    DisposableEffect(grid) {
        onDispose {
            viewModel.scrollIndex = grid.firstVisibleItemIndex
            viewModel.scrollOffset = grid.firstVisibleItemScrollOffset
        }
    }

    val removed = stringResource(R.string.saved_removed)
    val undo = stringResource(R.string.saved_undo)
    val token = state.pendingUndo?.token
    LaunchedEffect(token) {
        if (token != null) {
            val result = snackbar.showSnackbar(removed, undo, duration = SnackbarDuration.Long)
            viewModel.onAction(if (result == SnackbarResult.ActionPerformed) SavedAction.Undo(token) else SavedAction.UndoExpired(token))
        }
    }
    // Leaving the screen dismisses its snackbar, so the Undo it offered must not outlive it.
    val currentToken by rememberUpdatedState(token)
    DisposableEffect(Unit) { onDispose { currentToken?.let { viewModel.onAction(SavedAction.UndoExpired(it)) } } }

    val updateError = stringResource(R.string.saved_error_update)
    LaunchedEffect(state.updateFailed) {
        if (state.updateFailed) {
            viewModel.onAction(SavedAction.ErrorShown)
            snackbar.showSnackbar(updateError)
        }
    }

    SavedScreen(state, viewModel::onAction, reduceMotion, snackbar, onOpenHome, onOpenExplore, onCreate, onOpenDetails, onOpenStudio, modifier, grid)
}
