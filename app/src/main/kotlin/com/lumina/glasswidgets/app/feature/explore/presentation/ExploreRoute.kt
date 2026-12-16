package com.lumina.glasswidgets.app.feature.explore.presentation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.ExploreSeed

/**
 * Stateful Explore route. Same Activity-scoped ViewModel convention as Home (AUD-017), which is what
 * keeps filters across tab switches. A non-empty [seed] replaces the filters once per entry.
 */
@Composable
internal fun ExploreRoute(seed: ExploreSeed, reduceMotion: Boolean, onOpenHome: () -> Unit, onCreate: () -> Unit, onOpenDetails: (WidgetTemplateId) -> Unit, onOpenSaved: () -> Unit, onOpenStudio: () -> Unit, onOpenCategories: () -> Unit, modifier: Modifier = Modifier) {
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    val viewModel = remember(activity) { ViewModelProvider(activity)[ExploreViewModel::class.java] }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    var seeded by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        if (!seeded) {
            viewModel.onAction(ExploreAction.ApplySeed(seed))
            seeded = true
        }
    }

    // Scroll position lives in the ViewModel so the grid returns to where the user left it.
    val grid = rememberLazyGridState(
        if (seed.isEmpty) viewModel.scrollIndex else 0,
        if (seed.isEmpty) viewModel.scrollOffset else 0,
    )
    DisposableEffect(grid) {
        onDispose {
            viewModel.scrollIndex = grid.firstVisibleItemIndex
            viewModel.scrollOffset = grid.firstVisibleItemScrollOffset
        }
    }

    val notice = state.notice
    val message = notice?.let { stringResource(R.string.home_notice, stringResource(it.labelRes)) }
    LaunchedEffect(notice) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.onAction(ExploreAction.NoticeShown)
        }
    }

    ExploreScreen(state, viewModel::onAction, reduceMotion, snackbar, onOpenHome, modifier, grid, onCreate, onOpenSaved, onOpenStudio, onOpenDetails, onOpenCategories)
}

private val ExploreNotice.labelRes: Int
    get() = when (this) {
        ExploreNotice.Create -> R.string.home_nav_create
    }
