package com.lumina.glasswidgets.app.feature.create.presentation

import androidx.activity.compose.LocalActivity
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.Ads
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.activity.compose.BackHandler
import com.lumina.glasswidgets.app.domain.weather.needsPlace
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.MAX_NAME_LENGTH
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.navigation.InstallNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SaveNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorPurpose
import com.lumina.glasswidgets.app.feature.create.navigation.StudioNavKey
import com.lumina.glasswidgets.app.feature.create.presentation.components.CenteredContent
import com.lumina.glasswidgets.app.feature.create.presentation.components.ChoicePill
import com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold
import com.lumina.glasswidgets.app.feature.create.presentation.components.GlassCard
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.PrimaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SecondaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel

private enum class Wallpaper(val labelRes: Int, val colors: List<Color>, val dark: Boolean) {
    Aurora(R.string.sim_wp_aurora, listOf(Color(0xFF0B1B3A), Color(0xFF1B6B7A), Color(0xFF8B5CF6)), true),
    Dusk(R.string.sim_wp_dusk, listOf(Color(0xFF2B1B3A), Color(0xFFB5527A), Color(0xFFF5A36B)), true),
    Light(R.string.sim_wp_light, listOf(Color(0xFFE8F0FF), Color(0xFFFFFFFF), Color(0xFFD6E8FF)), false),
}

@Composable
private fun Missing(nav: CreateNavigator) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Note(stringResource(R.string.studio_missing))
        SecondaryButton(stringResource(R.string.create_back), nav::back, Modifier.padding(top = 12.dp))
    }
}

/** Screen 16. A mock launcher, clearly labelled as a simulation; the real launcher decides the final look. */
@Composable
internal fun SimulatorRoute(designId: String, purpose: SimulatorPurpose, reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val vm: PublishViewModel = activityViewModel("publish-$designId")
    LaunchedEffect(designId) { vm.load(designId) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    var wallpaper by rememberSaveable { mutableStateOf(Wallpaper.Aurora) }
    // Only the creation preview continues to Save; a read-only look closes back to where it was opened.
    val leave = { if (purpose.discardsDraftOnExit) vm.discardTemplateDraft(designId); nav.back() }
    BackHandler(enabled = purpose.discardsDraftOnExit, onBack = leave)
    CreateScaffold(stringResource(R.string.sim_title), reduceMotion, modifier, onBack = if (purpose.continuesToSave) nav::back else leave, banner = AdsConfig.SIMULATOR_BANNER) { inner ->
        val design = state.design
        when {
            state.loading -> Box(Modifier.padding(inner).fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = homeColors().accent) }
            design == null -> Missing(nav)
            else -> CenteredContent(Modifier.padding(inner)) {
                Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Wallpaper.entries.forEach { w -> ChoicePill(stringResource(w.labelRes), wallpaper == w, { wallpaper = w }) }
                    }
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { PhoneFrame(design, wallpaper) }
                    Note(stringResource(R.string.sim_note))
                    Row(Modifier.fillMaxWidth().padding(bottom = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (purpose.continuesToSave) {
                            SecondaryButton(stringResource(R.string.sim_edit), nav::back, Modifier.weight(1f))
                            PrimaryButton(stringResource(R.string.sim_continue), { nav.push(SaveNavKey(designId)) }, Modifier.weight(1f))
                        } else {
                            PrimaryButton(stringResource(R.string.sim_done), leave, Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PhoneFrame(design: WidgetDesign, wallpaper: Wallpaper) {
    BoxWithConstraints(Modifier.fillMaxHeight().aspectRatio(0.5f, matchHeightConstraintsFirst = true), contentAlignment = Alignment.TopCenter) {
        val iconColor = if (wallpaper.dark) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.12f)
        Box(
            Modifier.fillMaxSize().clip(RoundedCornerShape(28.dp)).background(Brush.verticalGradient(wallpaper.colors)).clearAndSetSemantics { },
        ) {
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.height(14.dp))
                // The widget is drawn at its real dp size, then scaled down only if the mock screen is too narrow.
                val avail = this@BoxWithConstraints.maxWidth - 28.dp
                val scale = minOf(1.2f, avail.value / design.size.widthDp)
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { com.lumina.glasswidgets.app.widget.render.WidgetPreview(design, scale = scale) }
                repeat(3) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        repeat(4) { Box(Modifier.size(this@BoxWithConstraints.maxWidth / 8).clip(RoundedCornerShape(12.dp)).background(iconColor)) }
                    }
                }
            }
            Row(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                repeat(4) { Box(Modifier.size(this@BoxWithConstraints.maxWidth / 8).clip(RoundedCornerShape(12.dp)).background(iconColor)) }
            }
        }
    }
}

/** Screen 17. */
@Composable
internal fun SaveRoute(designId: String, reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val vm: PublishViewModel = activityViewModel("publish-$designId")
    LaunchedEffect(designId) { vm.load(designId) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val colors = homeColors()
    CreateScaffold(stringResource(R.string.save_title), reduceMotion, modifier, onBack = nav::back, banner = AdsConfig.SAVE_BANNER) { inner ->
        val design = state.design
        when {
            state.loading -> Box(Modifier.padding(inner).fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = colors.accent) }
            design == null -> Missing(nav)
            else -> {
                var name by rememberSaveable(design.id) { mutableStateOf(design.name) }
                val invalid = DesignRules.nameError(name)
                CenteredContent(Modifier.padding(inner)) {
                    Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        FitWidgetPreview(design, Modifier.fillMaxWidth().height(150.dp), maxScale = 1.3f)
                        OutlinedTextField(
                            name, { name = it.take(MAX_NAME_LENGTH + 10) },
                            label = { Text(stringResource(R.string.save_name)) },
                            isError = invalid, singleLine = true, modifier = Modifier.fillMaxWidth(),
                            supportingText = { Text(stringResource(if (invalid) R.string.save_name_invalid else R.string.save_name_hint, MAX_NAME_LENGTH)) },
                        )
                        GlassCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(stringResource(design.kind.nameRes), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                Text("${design.size.label} · ${stringResource(materialLabel(design.glass.material))}", color = colors.textSecondary)
                            }
                        }
                        if (state.saveFailed) {
                            Text(
                                stringResource(R.string.save_failed), color = GlassyPalette.Error,
                                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive },
                            )
                        }
                        PrimaryButton(
                            stringResource(if (state.saving) R.string.save_saving else R.string.save_action),
                            { vm.save(name) { id -> nav.replaceTop(InstallNavKey(id)) } },
                            enabled = !invalid && !state.saving,
                        )
                    }
                }
            }
        }
    }
}

/** Screens 18 and 19: add to the home screen, then the confirmed success state. */
@Composable
internal fun InstallRoute(designId: String, reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val vm: InstallViewModel = activityViewModel("install-$designId")
    val activity = LocalActivity.current
    LaunchedEffect(designId) { vm.load(designId) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    BackHandler(onBack = nav::finish)
    val confirmed = state.phase is InstallPhase.Confirmed
    val myLocation = stringResource(R.string.weather_my_location)
    // Denied or granted, the widget is added; only the automatic city depends on the answer.
    val location = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { vm.request(myLocation) }
    fun add() = Ads.showInterstitial(activity, AdsConfig.APPLY_INTER) {
        if (state.design?.needsPlace() == true) location.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION) else vm.request()
    }
    CreateScaffold(
        stringResource(if (confirmed) R.string.install_success_title else R.string.install_title), reduceMotion, modifier, onBack = nav::finish,
        banner = AdsConfig.INSTALL_BANNER,
    ) { inner ->
        val design = state.design
        when {
            state.loading -> Box(Modifier.padding(inner).fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = homeColors().accent) }
            design == null -> Missing(nav)
            else -> CenteredContent(Modifier.padding(inner)) {
                InstallContent(state, design, ::add, vm::cancel, vm::reset, { nav.replaceTop(StudioNavKey(designId)) }, nav::finish)
            }
        }
    }
}

@Composable
internal fun InstallContent(
    state: InstallUiState,
    design: WidgetDesign,
    onAdd: () -> Unit,
    onCancel: () -> Unit,
    onReset: () -> Unit,
    onEdit: () -> Unit,
    onDone: () -> Unit,
) {
    val colors = homeColors()
    val phase = state.phase
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FitWidgetPreview(design, Modifier.fillMaxWidth().height(140.dp), maxScale = 1.3f)
        Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when (phase) {
                is InstallPhase.Confirmed -> {
                    Text(stringResource(R.string.install_success_headline), color = GlassyPalette.Success, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Note(pluralStringResource(R.plurals.install_success_body, phase.added, phase.added, design.name))
                }
                InstallPhase.Waiting -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(Modifier.size(24.dp), color = colors.accent, strokeWidth = 2.dp)
                        Text(stringResource(R.string.install_waiting), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    }
                    Note(stringResource(R.string.install_waiting_body))
                }
                InstallPhase.NotConfirmed -> {
                    Text(stringResource(R.string.install_not_confirmed), color = colors.gold, fontWeight = FontWeight.SemiBold)
                    Note(stringResource(R.string.install_not_confirmed_body))
                }
                InstallPhase.Unsupported -> {
                    Text(stringResource(R.string.install_unsupported), color = colors.gold, fontWeight = FontWeight.SemiBold)
                    Note(stringResource(R.string.install_unsupported_body))
                }
                InstallPhase.Busy -> {
                    Text(stringResource(R.string.install_busy), color = colors.gold, fontWeight = FontWeight.SemiBold)
                    Note(stringResource(R.string.install_busy_body))
                }
                InstallPhase.Ready -> {
                    Text(stringResource(R.string.install_ready), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    if (state.installed > 0) Note(pluralStringResource(R.plurals.create_installed, state.installed, state.installed))
                    if (!state.pinSupported) Note(stringResource(R.string.install_unsupported_body))
                }
            }
        }
        when (phase) {
            is InstallPhase.Confirmed -> {
                PrimaryButton(stringResource(R.string.install_done), onDone)
                SecondaryButton(stringResource(R.string.install_add_another), onReset)
                SecondaryButton(stringResource(R.string.install_edit), onEdit)
            }
            InstallPhase.Waiting -> SecondaryButton(stringResource(R.string.create_cancel), onCancel)
            else -> {
                PrimaryButton(
                    stringResource(if (phase == InstallPhase.NotConfirmed || phase == InstallPhase.Busy) R.string.install_retry else R.string.install_add),
                    onAdd, enabled = state.pinSupported && phase != InstallPhase.Unsupported,
                )
                SecondaryButton(stringResource(R.string.install_done), onDone)
            }
        }
        if (phase !is InstallPhase.Confirmed) {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.install_manual_title), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                    Note(stringResource(R.string.install_manual_steps))
                    Note(stringResource(R.string.install_manual_limit))
                }
            }
        }
        AdNative(AdsConfig.INSTALL_NATIVE)
    }
}
