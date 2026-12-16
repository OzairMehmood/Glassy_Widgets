package com.lumina.glasswidgets.app.feature.create.presentation

import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySpacing
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.navigation.StudioNavKey
import com.lumina.glasswidgets.app.feature.create.presentation.components.CenteredContent
import com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.feature.create.presentation.studio.Edit
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioHost
import com.lumina.glasswidgets.app.feature.create.presentation.studio.rememberStudioHost
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioViewModel
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * Data setup before Glass Studio (Weather, Music, Fusion). Edits the same draft the Studio opens next; the draft is written
 * on back and on continue, so back loses nothing.
 */
@Composable
internal fun ConfigRoute(
    designId: String,
    header: Int,
    heading: Int,
    intro: Int,
    continueLabel: Int,
    reduceMotion: Boolean,
    nav: CreateNavigator,
    section: @Composable (WidgetDesign, Edit, endGroup: () -> Unit, StudioHost) -> Unit,
) {
    val session = rememberSaveable { UUID.randomUUID().toString() }
    val vm: StudioViewModel = activityViewModel("config-$designId-$session")
    LaunchedEffect(designId) { vm.load(designId) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val host = rememberStudioHost(vm)
    fun back() { scope.launch { if (vm.flush()) nav.back() } }
    BackHandler(onBack = ::back)

    CreateScaffold(
        stringResource(header), reduceMotion, Modifier.imePadding(), onBack = ::back,
        banner = AdsConfig.CONFIG_BANNER,
        bottomBar = {
            BottomAction(stringResource(continueLabel), enabled = state.design?.let { DesignRules.validate(it).isEmpty() } == true) {
                scope.launch { if (vm.flush()) nav.replaceTop(StudioNavKey(designId)) }
            }
        },
    ) { inner ->
        CenteredContent(Modifier.padding(inner)) {
            val design = state.design
            when {
                state.loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = homeColors().accent)
                design == null -> Box(Modifier.align(Alignment.Center).padding(24.dp)) { Note(stringResource(R.string.studio_missing)) }
                else -> Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(GlassySpacing.ScreenPadding, GlassySpacing.Small),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    Text(stringResource(heading), Modifier.semantics { heading() }, color = homeColors().textPrimary, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                    Note(stringResource(intro))
                    FitWidgetPreview(design, Modifier.fillMaxWidth().height(200.dp), maxScale = 1.6f)
                    section(design, vm::edit, vm::endGroup, host)
                }
            }
        }
    }
}
