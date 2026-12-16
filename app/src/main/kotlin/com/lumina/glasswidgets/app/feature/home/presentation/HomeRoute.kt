package com.lumina.glasswidgets.app.feature.home.presentation

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.ExploreSeed

/** Stateful Home route: owns the [HomeViewModel] and turns "not available yet" notices into snackbars. */
@Composable
internal fun HomeRoute(reduceMotion: Boolean, onExplore: (ExploreSeed) -> Unit, onCreate: () -> Unit, onOpenDetails: (WidgetTemplateId) -> Unit, onOpenSaved: () -> Unit, onOpenStudio: () -> Unit, onOpenCategory: (com.lumina.glasswidgets.app.core.model.widget.WidgetCategory?) -> Unit, onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    // Activity-scoped Hilt factory; Navigation 3 entry-scoped ViewModels are not wired in this project yet.
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    val viewModel = remember(activity) { ViewModelProvider(activity)[HomeViewModel::class.java] }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    val notice = state.notice
    val message = notice?.let { stringResource(R.string.home_notice, stringResource(it.labelRes)) }
    LaunchedEffect(notice) {
        if (message != null) {
            snackbar.showSnackbar(message)
            viewModel.onAction(HomeAction.NoticeShown)
        }
    }

    HomeScreen(state, viewModel::onAction, reduceMotion, snackbar, modifier, onExplore, onCreate, onOpenDetails, onOpenSaved, onOpenStudio, onOpenCategory, onOpenSettings)
}

private val HomeDestination.labelRes: Int
    get() = when (this) {
        HomeDestination.Explore -> R.string.home_nav_explore
        HomeDestination.Create -> R.string.home_nav_create
    }
