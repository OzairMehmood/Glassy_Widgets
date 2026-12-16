package com.lumina.glasswidgets.app.feature.create.presentation.studio

import androidx.activity.compose.LocalActivity
import com.lumina.glasswidgets.app.core.ads.Ads
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import com.lumina.glasswidgets.app.feature.create.presentation.BottomAction
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorNavKey
import com.lumina.glasswidgets.app.feature.create.presentation.components.ChoicePill
import com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.PrimaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SecondaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.TopBarAction
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel
import kotlinx.coroutines.launch
import java.util.UUID

private val WideBreakpoint = 720.dp

/** Glass Studio route (Screens 11-15). Each visit gets its own session so a reopened design starts clean. */
@Composable
internal fun StudioRoute(designId: String, reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val session = rememberSaveable { UUID.randomUUID().toString() }
    val vm: StudioViewModel = activityViewModel("studio-$designId-$session")
    LaunchedEffect(designId) { vm.load(designId) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var askLeave by rememberSaveable { mutableStateOf(false) }

    fun leave() {
        if (state.unsaved) askLeave = true else scope.launch { vm.discard(); nav.back() }
    }
    BackHandler(onBack = ::leave)
    val host = rememberStudioHost(vm)
    val activity = LocalActivity.current

    CreateScaffold(
        stringResource(R.string.studio_title), reduceMotion, modifier, onBack = ::leave,
        banner = AdsConfig.GLASS_STUDIO_BANNER,
        trailing = {
            TopBarAction(
                stringResource(R.string.studio_next),
                onClick = { scope.launch { if (vm.flush()) nav.push(SimulatorNavKey(designId)) } },
                enabled = state.design?.let { DesignRules.validate(it).isEmpty() } == true,
            )
        },
        bottomBar = {
            BottomAction(
                stringResource(R.string.studio_apply),
                enabled = state.unsaved && state.design?.let { DesignRules.validate(it).isEmpty() } == true,
            ) { Ads.showInterstitial(activity, AdsConfig.APPLY_INTER) { vm.apply() } }
        },
    ) { inner ->
        Box(Modifier.padding(inner).fillMaxSize()) {
            val design = state.design
            when {
                state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = homeColors().accent)
                design == null || state.history == null -> Column(Modifier.align(Alignment.Center).padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Note(stringResource(R.string.studio_missing))
                    SecondaryButton(stringResource(R.string.create_back), nav::back)
                }
                else -> StudioEditor(state, vm::edit, vm::endGroup, vm::undo, vm::redo, host = host)
            }
        }
    }

    if (askLeave) {
        AlertDialog(
            onDismissRequest = { askLeave = false },
            title = { Text(stringResource(R.string.studio_leave_title)) },
            text = { Text(stringResource(R.string.studio_leave_body)) },
            confirmButton = {
                TextButton({ askLeave = false; scope.launch { if (vm.flush()) nav.back() } }) { Text(stringResource(R.string.studio_keep_draft)) }
            },
            dismissButton = {
                Row {
                    TextButton({ askLeave = false }) { Text(stringResource(R.string.create_cancel)) }
                    TextButton({ askLeave = false; scope.launch { vm.discard(); nav.back() } }) { Text(stringResource(R.string.studio_discard)) }
                }
            },
        )
    }
}

/** The platform services the editor panels need, bound to [vm]. */
@Composable
internal fun rememberStudioHost(vm: StudioViewModel): StudioHost {
    val apps by vm.apps.collectAsStateWithLifecycle()
    val photoFailed = stringResource(R.string.studio_photo_failed)
    val context = androidx.compose.ui.platform.LocalContext.current
    // The Fusion component waiting for the picker; saved because the picker is another activity.
    var target by rememberSaveable { mutableStateOf<String?>(null) }
    // Photo Picker needs no permission; on devices without it AndroidX falls back to the system document picker.
    val picker = androidx.activity.compose.rememberLauncherForActivityResult(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.importPhoto(uri.toString(), target) { android.widget.Toast.makeText(context, photoFailed, android.widget.Toast.LENGTH_SHORT).show() }
    }
    fun pick(component: String?) {
        target = component
        picker.launch(androidx.activity.result.PickVisualMediaRequest(androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia.ImageOnly))
    }
    return StudioHost(pickPhoto = { pick(null) }, apps = apps, loadApps = vm::loadApps, pickPhotoFor = { pick(it) })
}

/** Stateless editor body: live preview + controls, side by side when wide, stacked otherwise. */
@Composable
internal fun StudioEditor(
    state: StudioUiState,
    edit: Edit,
    endGroup: () -> Unit,
    undo: () -> Unit,
    redo: () -> Unit,
    modifier: Modifier = Modifier,
    host: StudioHost = StudioHost.None,
) {
    val design = checkNotNull(state.design)
    val history = checkNotNull(state.history)
    var tab by rememberSaveable { mutableStateOf(StudioTab.Glass) }

    val preview: @Composable (Dp) -> Unit = { height ->
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FitWidgetPreview(design, Modifier.fillMaxWidth().height(height), maxScale = 1.6f)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ChoicePill(stringResource(R.string.studio_undo), false, undo, enabled = history.canUndo)
                ChoicePill(stringResource(R.string.studio_redo), false, redo, enabled = history.canRedo)
            }
            Note(
                stringResource(
                    when {
                        state.saveFailed -> R.string.studio_save_failed
                        state.unsaved -> R.string.studio_unapplied
                        else -> R.string.studio_applied
                    },
                ),
            )
        }
    }
    val controls: @Composable () -> Unit = {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)) {
            items(StudioTab.of(design.kind)) { t -> ChoicePill(stringResource(t.labelRes), tab == t, { tab = t }) }
        }
        StudioPanel(if (tab in StudioTab.of(design.kind)) tab else StudioTab.Glass, design, edit, endGroup, host)
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        if (maxWidth >= WideBreakpoint) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) { preview(this@BoxWithConstraints.maxHeight * 0.5f) }
                Column(Modifier.weight(1f).widthIn(max = 480.dp).fillMaxSize().verticalScroll(rememberScrollState())) { controls() }
            }
        } else {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.padding(horizontal = 16.dp)) { preview((this@BoxWithConstraints.maxHeight * 0.26f).coerceIn(96.dp, 220.dp)) }
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) { controls() }
            }
        }
    }
}
