package com.lumina.glasswidgets.app.feature.create.presentation.details

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.feature.create.navigation.configKey
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.navigation.DetailsNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.InstallNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorPurpose
import com.lumina.glasswidgets.app.feature.create.navigation.StudioNavKey
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel

@Composable
internal fun DetailsRoute(templateId: String, reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val vm: DetailsViewModel = activityViewModel()
    // Saved with the entry: true only for the first composition of a visit, not after returning from the studio.
    val fresh = rememberSaveable { mutableStateOf(true) }
    remember(templateId) { vm.load(templateId, fresh.value); fresh.value = false; true }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val failed = stringResource(R.string.details_failed)
    LaunchedEffect(state.failed) {
        if (state.failed) { snackbar.showSnackbar(failed); vm.errorShown() }
    }
    // Weather needs a location and Music needs access first, so every action goes through their data screen.
    val kind = state.design?.kind
    val configured = configKey(kind, "") != null
    fun configure() = vm.saveDraft { id -> configKey(kind, id)?.let(nav::push) }
    val actions = remember(vm, nav, kind) {
        DetailsActions(
            onBack = nav::back,
            onFavourite = vm::toggleFavourite,
            onSize = vm::selectSize,
            onTint = vm::selectTint,
            onResetTint = vm::resetTint,
            onSimulate = { if (configured) configure() else vm.saveDraft { nav.push(SimulatorNavKey(it, SimulatorPurpose.Template)) } },
            onCustomize = { if (configured) configure() else vm.saveDraft { nav.push(StudioNavKey(it)) } },
            onAdd = { if (configured) configure() else vm.saveForInstall { nav.push(InstallNavKey(it)) } },
            // Replacing keeps the back stack one Details deep however many related widgets are opened.
            onRelated = { nav.replaceTop(DetailsNavKey(it.id.value)) },
        )
    }
    DetailsScreen(state.takeIf { it.template == null || it.template?.id?.value == templateId } ?: DetailsUiState(), reduceMotion, actions, modifier, snackbar)
}
