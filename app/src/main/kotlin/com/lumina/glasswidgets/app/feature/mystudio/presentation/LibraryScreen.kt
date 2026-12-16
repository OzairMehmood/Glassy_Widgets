package com.lumina.glasswidgets.app.feature.mystudio.presentation

import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab

private val MaxContentWidth = 1100.dp
private val Full = GridItemSpan(Int.MAX_VALUE)

/** Where the library can send the user; the host maps these onto the back stack. */
internal data class LibraryLinks(
    val onBack: () -> Unit,
    val onNewWidget: () -> Unit,
    val onEdit: (String) -> Unit,
    val onSimulate: (String) -> Unit,
    val onInstall: (String) -> Unit,
)

/** Screen 23, stateless. [gridState] belongs to the current tab, so each tab keeps its own scroll position. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LibraryScreen(
    state: LibraryUiState,
    onAction: (MyStudioAction) -> Unit,
    onEvent: (LibraryEvent) -> Unit,
    onDeleteSelected: () -> Unit,
    reduceMotion: Boolean,
    snackbarHostState: SnackbarHostState,
    links: LibraryLinks,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val studio = state.studio
    val fontScale = LocalDensity.current.fontScale
    val newWidget = stringResource(R.string.mystudio_new_widget)
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(modifier, containerColor = MaterialTheme.colorScheme.background, snackbarHost = { SnackbarHost(snackbarHostState) }, bottomBar = { BottomBanner(AdsConfig.LIBRARY_BANNER) }) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
                val pad = if (maxWidth < 360.dp) 16.dp else 20.dp
                val content = minOf(maxWidth, MaxContentWidth) - pad * 2
                val columns = when { content >= 900.dp -> 4; content >= 600.dp -> 3; content >= 300.dp && fontScale <= 1.5f -> 2; else -> 1 }
                Column(Modifier.widthIn(max = MaxContentWidth).fillMaxSize()) {
                    ManagerTopBar(stringResource(R.string.mystudio_library_bar), links.onBack, Modifier.padding(horizontal = pad - 12.dp)) {
                        BarAction(Glyph.Plus, newWidget, onClick = links.onNewWidget)
                    }
                    if (state.selecting) SelectionBar(state, onEvent, onDeleteSelected, Modifier.padding(horizontal = pad))
                    LazyVerticalGrid(
                        GridCells.Fixed(columns), Modifier.weight(1f).fillMaxWidth(), state = gridState,
                        contentPadding = PaddingValues(start = pad, end = pad, top = 8.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "heading", span = { Full }) { ManagerHeading(R.string.mystudio_library_eyebrow, R.string.mystudio_library_heading, R.string.mystudio_library_desc) }
                        when {
                            studio.loadFailed -> item(key = "failed", span = { Full }) { LoadFailed({ onAction(MyStudioAction.Retry) }) }
                            studio.loading -> item(key = "loading", span = { Full }) {
                                val label = stringResource(R.string.mystudio_loading)
                                Box(Modifier.fillMaxWidth().padding(24.dp).semantics { contentDescription = label }, contentAlignment = Alignment.Center) { CircularProgressIndicator(color = homeColors().accent) }
                            }
                            else -> {
                                item(key = "tabs", span = { Full }) { Tabs(state, onEvent) }
                                if (state.source.isNotEmpty()) {
                                    item(key = "search", span = { Full }) {
                                        SearchField(
                                            state.query.text, { onEvent(LibraryEvent.Text(it)) },
                                            stringResource(if (state.isDrafts) R.string.mystudio_search_drafts else R.string.mystudio_search_creations),
                                        )
                                    }
                                    item(key = "filters", span = { Full }) {
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            CategoryChips(state.categories, state.query.category) { onEvent(LibraryEvent.Category(it)) }
                                            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.Center) {
                                                SortMenu(state.query.sort, LibrarySorts) { onEvent(LibraryEvent.Sort(it)) }
                                                if (!state.selecting && state.visible.isNotEmpty()) TextAction(stringResource(R.string.mystudio_select)) { onEvent(LibraryEvent.StartSelecting()) }
                                            }
                                            Text(stringResource(R.string.mystudio_showing, state.visible.size, state.source.size), color = homeColors().textSecondary, fontSize = 13.sp)
                                        }
                                    }
                                }
                                when {
                                    state.source.isEmpty() -> item(key = "empty", span = { Full }) { EmptyLibrary(state.isDrafts, links.onNewWidget) }
                                    state.visible.isEmpty() -> item(key = "nomatch", span = { Full }) {
                                        EmptyState(R.string.mystudio_library_nomatch, null, { IdeaArt(72.dp) }) {
                                            PillButton(stringResource(R.string.mystudio_clear_filters), { onEvent(LibraryEvent.ClearFilters) })
                                        }
                                    }
                                    else -> {
                                        // The native ad sits after the first two rows.
                                        val head = state.visible.take(columns * 2)
                                        items(head, key = { (if (state.isDrafts) "d" else "c") + it.id }) { d ->
                                            LibraryCard(d, state, onAction, onEvent, links, gridAnim())
                                        }
                                        item(key = "ad", span = { Full }) { AdNative(AdsConfig.LIBRARY_NATIVE) }
                                        items(state.visible.drop(head.size), key = { (if (state.isDrafts) "d" else "c") + it.id }) { d ->
                                            LibraryCard(d, state, onAction, onEvent, links, gridAnim())
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        StudioDialogs(studio, onAction)
    }
}

@Composable
private fun LazyGridItemScope.gridAnim(): Modifier = if (LocalReduceMotion.current) Modifier else Modifier.animateItem()

@Composable
private fun EmptyLibrary(drafts: Boolean, onNew: () -> Unit) {
    EmptyState(
        if (drafts) R.string.mystudio_drafts_none_title else R.string.mystudio_creations_none_title,
        if (drafts) R.string.mystudio_drafts_none_body else R.string.mystudio_creations_none_body,
        { IdeaArt() },
    ) { PillButton(stringResource(if (drafts) R.string.mystudio_start_creating else R.string.mystudio_create_widget), onNew) }
}

/** Creations | Drafts with the real counts. A tab is announced as selected, not just coloured. */
@Composable
private fun Tabs(state: LibraryUiState, onEvent: (LibraryEvent) -> Unit) {
    val colors = homeColors()
    val shape = RoundedCornerShape(16.dp)
    Row(Modifier.fillMaxWidth().clip(shape).border(1.dp, colors.cardBorder, shape).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        listOf(
            Triple(LibraryTab.Creations, R.string.mystudio_tab_creations, state.studio.designs.size),
            Triple(LibraryTab.Drafts, R.string.mystudio_tab_drafts, state.studio.drafts.size),
        ).forEach { (tab, label, count) ->
            val on = state.tab == tab
            val text = stringResource(R.string.mystudio_tab_label, stringResource(label), count)
            Box(
                Modifier.weight(1f).heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp))
                    .background(if (on) colors.accent.copy(alpha = 0.18f) else androidx.compose.ui.graphics.Color.Transparent)
                    .pressable(role = Role.Tab) { onEvent(LibraryEvent.OpenTab(tab)) }
                    .semantics { selected = on; contentDescription = text },
                contentAlignment = Alignment.Center,
            ) { Text(text, color = if (on) colors.accent else colors.textSecondary, fontWeight = if (on) FontWeight.Bold else FontWeight.Medium, fontSize = 14.sp) }
        }
    }
}

@Composable
private fun TextAction(label: String, enabled: Boolean = true, destructive: Boolean = false, onClick: () -> Unit) {
    val colors = homeColors()
    Box(
        Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).let { if (enabled) it.pressable(onClick = onClick) else it }.padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp,
            color = when { !enabled -> colors.textSecondary.copy(alpha = 0.5f); destructive -> GlassyPalette.Error; else -> colors.accent },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SelectionBar(state: LibraryUiState, onEvent: (LibraryEvent) -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val n = state.selected.size
    FlowRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.Center) {
        Box(Modifier.heightIn(min = 48.dp).padding(end = 8.dp), contentAlignment = Alignment.CenterStart) {
            Text(pluralStringResource(R.plurals.mystudio_selected_count, n, n), color = colors.textPrimary, fontWeight = FontWeight.Bold)
        }
        TextAction(stringResource(R.string.mystudio_select_all)) { onEvent(LibraryEvent.SelectAllVisible) }
        TextAction(stringResource(R.string.mystudio_clear_selection), enabled = n > 0) { onEvent(LibraryEvent.ClearSelection) }
        TextAction(stringResource(R.string.mystudio_delete_selected), enabled = n > 0 && !state.studio.busy, destructive = true, onClick = onDelete)
        TextAction(stringResource(R.string.mystudio_done)) { onEvent(LibraryEvent.StopSelecting) }
    }
}

@Composable
private fun LibraryCard(
    design: WidgetDesign,
    state: LibraryUiState,
    onAction: (MyStudioAction) -> Unit,
    onEvent: (LibraryEvent) -> Unit,
    links: LibraryLinks,
    modifier: Modifier = Modifier,
) {
    val colors = homeColors()
    val drafts = state.isDrafts
    val picked = design.id in state.selected
    val name = design.name.ifBlank { stringResource(R.string.mystudio_untitled_draft) }
    val meta = categoryAndSize(design)
    val edited = remember(design.updatedAt) {
        if (design.updatedAt > 0) DateUtils.getRelativeTimeSpanString(design.updatedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS).toString() else null
    }?.let { stringResource(R.string.mystudio_edited, it) }
    val onHome = !drafts && state.studio.installedCountOf(design.id) > 0
    val statusText = if (state.selecting) stringResource(if (picked) R.string.mystudio_selected_state else R.string.mystudio_not_selected_state) else null
    val open = stringResource(if (drafts) R.string.mystudio_continue else R.string.mystudio_action_edit)
    val cd = listOfNotNull(name, meta, edited, if (onHome) stringResource(R.string.mystudio_installed_status) else null, open).joinToString(". ")
    val selectLabel = stringResource(R.string.mystudio_select_cd, name)
    val shape = RoundedCornerShape(20.dp)
    StudioCard(modifier.then(if (picked) Modifier.border(2.dp, colors.accent, shape) else Modifier)) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .pressable(
                        onLongClick = if (state.selecting) null else ({ onEvent(LibraryEvent.StartSelecting(design.id)) }),
                        onClick = { if (state.selecting) onEvent(LibraryEvent.Toggle(design.id)) else links.onEdit(design.id) },
                    )
                    .semantics(mergeDescendants = true) {
                        contentDescription = cd
                        if (statusText != null) { stateDescription = statusText; selected = picked }
                        if (!state.selecting) customActions = listOf(CustomAccessibilityAction(selectLabel) { onEvent(LibraryEvent.StartSelecting(design.id)); true })
                    },
            ) {
                DesignThumb(design, Modifier.fillMaxWidth(), width = androidx.compose.ui.unit.Dp.Unspecified, height = 92.dp)
                if (state.selecting) {
                    Box(
                        Modifier.padding(6.dp).size(24.dp).clip(CircleShape)
                            .background(if (picked) colors.accent else androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.35f))
                            .border(1.5.dp, androidx.compose.ui.graphics.Color.White, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { if (picked) GlyphIcon(Glyph.Check, GlassyPalette.Background, size = 16.dp) }
                }
            }
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f).padding(start = 2.dp, top = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(meta, color = colors.textSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (edited != null) Text(edited, color = colors.textSecondary, fontSize = 12.sp)
                    if (drafts) Text(stringResource(if (state.studio.isSaved(design.id)) R.string.mystudio_draft_unsaved else R.string.mystudio_draft_new), color = colors.lavender, fontSize = 12.sp)
                    if (onHome) Text("✓ " + stringResource(R.string.mystudio_installed_status), color = colors.accent, fontSize = 11.sp)
                }
                if (!state.selecting) OverflowMenu(stringResource(R.string.mystudio_more_cd, name), menu(design, drafts, onAction, onEvent, links))
            }
        }
    }
}

@Composable
private fun menu(d: WidgetDesign, drafts: Boolean, onAction: (MyStudioAction) -> Unit, onEvent: (LibraryEvent) -> Unit, links: LibraryLinks): List<MenuEntry> =
    if (drafts) listOf(
        MenuEntry(stringResource(R.string.mystudio_continue)) { links.onEdit(d.id) },
        MenuEntry(stringResource(R.string.mystudio_action_rename)) { onAction(MyStudioAction.AskRename(d.id, draft = true)) },
        MenuEntry(stringResource(R.string.mystudio_action_duplicate_draft)) { onAction(MyStudioAction.Duplicate(d.id, draft = true)) },
        MenuEntry(stringResource(R.string.mystudio_select)) { onEvent(LibraryEvent.StartSelecting(d.id)) },
        MenuEntry(stringResource(R.string.mystudio_action_delete_draft), destructive = true) { onAction(MyStudioAction.AskDeleteDraft(d.id)) },
    ) else listOf(
        MenuEntry(stringResource(R.string.mystudio_action_edit)) { links.onEdit(d.id) },
        MenuEntry(stringResource(R.string.mystudio_action_preview)) { onAction(MyStudioAction.Preview(d.id)) },
        MenuEntry(stringResource(R.string.mystudio_action_rename)) { onAction(MyStudioAction.AskRename(d.id, draft = false)) },
        MenuEntry(stringResource(R.string.mystudio_action_duplicate)) { onAction(MyStudioAction.Duplicate(d.id, draft = false)) },
        MenuEntry(stringResource(R.string.mystudio_action_add_home)) { links.onInstall(d.id) },
        MenuEntry(stringResource(R.string.mystudio_select)) { onEvent(LibraryEvent.StartSelecting(d.id)) },
        MenuEntry(stringResource(R.string.mystudio_action_delete), destructive = true) { onAction(MyStudioAction.AskDeleteDesign(d.id)) },
    )
