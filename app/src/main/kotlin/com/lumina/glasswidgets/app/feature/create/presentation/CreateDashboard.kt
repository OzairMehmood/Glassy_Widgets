package com.lumina.glasswidgets.app.feature.create.presentation

import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.AppBottomBar
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySpacing
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import com.lumina.glasswidgets.app.feature.create.navigation.CreateCategoryNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.navigation.StudioNavKey
import com.lumina.glasswidgets.app.feature.create.presentation.components.CenteredContent
import com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold
import com.lumina.glasswidgets.app.feature.create.presentation.components.GlassCard
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.PrimaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SectionLabel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
internal data class DashboardUiState(
    val loading: Boolean = true,
    /** Designs with unsaved edits, or new designs never saved. */
    val drafts: List<WidgetDesign> = emptyList(),
    val designs: List<WidgetDesign> = emptyList(),
    /** Installed instance count per design id, from confirmed bindings only. */
    val installed: Map<String, Int> = emptyMap(),
    /** The first read failed: shown with Retry instead of an endless spinner or a false "nothing saved". */
    val loadFailed: Boolean = false,
) {
    fun isSaved(id: String) = designs.any { it.id == id }
}

@HiltViewModel
internal class CreateDashboardViewModel @Inject constructor(
    private val repo: DesignRepository,
    bindings: WidgetBindingRepository,
) : ViewModel() {
    private class Stored(val designs: List<WidgetDesign>, val drafts: List<WidgetDesign>, val bindings: Map<Int, String>)

    private val failed = MutableStateFlow(false)

    // The repository flows stay silent when the first read fails, so `null` stands for "nothing loaded yet".
    val uiState: StateFlow<DashboardUiState> = combine(
        combine(repo.designs, repo.drafts, bindings.bindings) { d, dr, b -> Stored(d, dr, b) as Stored? }.onStart { emit(null) },
        failed,
    ) { stored, failedRead ->
        if (stored == null) DashboardUiState(loading = !failedRead, loadFailed = failedRead) else DashboardUiState(
            loading = false,
            drafts = stored.drafts.sortedByDescending { it.updatedAt },
            designs = stored.designs.sortedByDescending { it.updatedAt },
            installed = stored.bindings.values.groupingBy { it }.eachCount(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    init { load() }

    fun retry() = load()

    private fun load() {
        viewModelScope.launch {
            failed.value = false
            if (repo.reload().isFailure) failed.value = true
        }
    }

    fun delete(id: String) { viewModelScope.launch { repo.delete(id) } }
    fun discardDraft(id: String) { viewModelScope.launch { repo.discardDraft(id) } }
}

/** Screen 07. Stateful route. */
@Composable
internal fun CreateDashboardRoute(reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val vm: CreateDashboardViewModel = activityViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    CreateDashboardScreen(
        state, reduceMotion, modifier,
        onStart = { nav.push(CreateCategoryNavKey) },
        onOpen = { nav.push(StudioNavKey(it)) },
        onDelete = vm::delete,
        onDiscard = vm::discardDraft,
        onRetry = vm::retry,
        onTab = nav::openTab,
    )
}

@Composable
internal fun CreateDashboardScreen(
    state: DashboardUiState,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    onStart: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    onDiscard: (String) -> Unit,
    onRetry: () -> Unit = {},
    onTab: (AppTab) -> Unit,
) {
    val colors = homeColors()
    var confirmDelete by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmDiscard by rememberSaveable { mutableStateOf<String?>(null) }
    val hero = remember { DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W4H2, 0L, "hero") }

    CreateScaffold(
        stringResource(R.string.create_title), reduceMotion, modifier,
        bottomBar = {
            AppBottomBar(AppTab.Create, onTab)
        },
        banner = null,
    ) { inner ->
        CenteredContent(Modifier.padding(inner)) {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = GlassySpacing.ScreenPadding, vertical = GlassySpacing.Small),
                verticalArrangement = Arrangement.spacedBy(GlassySpacing.Medium),
            ) {
                item(key = "hero") {
                    GlassCard(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(GlassySpacing.Medium), verticalArrangement = Arrangement.spacedBy(GlassySpacing.Small)) {
                            Text(stringResource(R.string.create_hero_title), color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            Note(stringResource(R.string.create_hero_body))
                            FitWidgetPreview(hero, Modifier.fillMaxWidth().height(150.dp), maxScale = 1.2f)
                            PrimaryButton(stringResource(R.string.create_start), onStart)
                        }
                    }
                }
                item(key = "ad") { AdNative(AdsConfig.CREATE_NATIVE) }
                if (state.loadFailed) {
                    item(key = "failed") {
                        GlassCard(Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(GlassySpacing.Medium), verticalArrangement = Arrangement.spacedBy(GlassySpacing.XSmall)) {
                                Text(stringResource(R.string.mystudio_load_failed_title), color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                                Note(stringResource(R.string.mystudio_load_failed_body))
                                PrimaryButton(stringResource(R.string.mystudio_retry), onRetry)
                            }
                        }
                    }
                } else if (state.loading) {
                    item(key = "loading") {
                        Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = colors.accent) }
                    }
                } else {
                    if (state.drafts.isNotEmpty()) {
                        item(key = "draftsHeader") { SectionLabel(stringResource(R.string.create_drafts)) }
                        items(state.drafts, key = { "d" + it.id }) { d ->
                            DesignRow(d, stringResource(if (state.isSaved(d.id)) R.string.create_unsaved_edits else R.string.create_new_draft), 0,
                                { onOpen(d.id) }, stringResource(R.string.create_discard_draft)) { confirmDiscard = d.id }
                        }
                    }
                    item(key = "savedHeader") { SectionLabel(stringResource(R.string.create_saved)) }
                    if (state.designs.isEmpty()) {
                        item(key = "empty") { Note(stringResource(R.string.create_saved_empty)) }
                    } else {
                        items(state.designs, key = { "s" + it.id }) { d ->
                            DesignRow(d, null, state.installed[d.id] ?: 0, { onOpen(d.id) }, stringResource(R.string.create_delete)) { confirmDelete = d.id }
                        }
                    }
                    item(key = "honest") { Note(stringResource(R.string.create_scope_note)) }
                }
            }
        }
    }

    confirmDelete?.let { id ->
        ConfirmDialog(R.string.create_delete_title, R.string.create_delete_body, R.string.create_delete, { confirmDelete = null }) {
            onDelete(id); confirmDelete = null
        }
    }
    confirmDiscard?.let { id ->
        ConfirmDialog(R.string.create_discard_title, R.string.create_discard_body, R.string.create_discard_draft, { confirmDiscard = null }) {
            onDiscard(id); confirmDiscard = null
        }
    }
}

@Composable
private fun DesignRow(design: WidgetDesign, tag: String?, installed: Int, onOpen: () -> Unit, removeLabel: String, onRemove: () -> Unit) {
    val colors = homeColors()
    GlassCard(Modifier.fillMaxWidth(), onClick = onOpen) {
        Row(Modifier.padding(start = GlassySpacing.Small).padding(vertical = GlassySpacing.XSmall), verticalAlignment = Alignment.CenterVertically) {
            FitWidgetPreview(design, Modifier.width(112.dp).height(72.dp), maxScale = 1f)
            Column(Modifier.weight(1f).padding(horizontal = GlassySpacing.Small), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(design.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(
                    "${design.size.label} · ${stringResource(materialLabel(design.glass.material))}",
                    color = colors.textSecondary, fontSize = 13.sp,
                )
                tag?.let { Text(it, color = colors.gold, fontSize = 12.sp) }
                if (installed > 0) Text(pluralStringResource(R.plurals.create_installed, installed, installed), color = colors.accent, fontSize = 12.sp)
            }
            Box(
                Modifier.size(48.dp).pressable(onClick = onRemove).semantics { contentDescription = removeLabel },
                contentAlignment = Alignment.Center,
            ) { GlyphIcon(Glyph.Close, colors.textSecondary, size = 20.dp) }
        }
    }
}

@Composable
internal fun ConfirmDialog(title: Int, body: Int, confirm: Int, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(title)) },
        text = { Text(stringResource(body)) },
        confirmButton = { TextButton(onConfirm) { Text(stringResource(confirm)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.create_cancel)) } },
    )
}
