package com.lumina.glasswidgets.app.feature.mystudio.presentation

import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.domain.design.InstalledInstance
import com.lumina.glasswidgets.app.domain.design.UnboundInstance

private val MaxContentWidth = 840.dp

/** Where the Installed manager can send the user; the host maps these onto the back stack. */
internal data class InstalledLinks(
    val onBack: () -> Unit,
    val onExplore: () -> Unit,
    val onNewWidget: () -> Unit,
    val onEdit: (String) -> Unit,
    val onSimulate: (String) -> Unit,
)

/** Screen 22, stateless. Everything it shows comes from [InstalledUiState]; everything it does is an action. */
@Composable
internal fun InstalledScreen(
    state: InstalledUiState,
    onAction: (MyStudioAction) -> Unit,
    onEvent: (InstalledEvent) -> Unit,
    reduceMotion: Boolean,
    snackbarHostState: SnackbarHostState,
    links: InstalledLinks,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val studio = state.studio
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(modifier, containerColor = MaterialTheme.colorScheme.background, snackbarHost = { SnackbarHost(snackbarHostState) }, bottomBar = { BottomBanner(AdsConfig.INSTALLED_BANNER) }) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize().imePadding(), contentAlignment = Alignment.TopCenter) {
                val pad = if (maxWidth < 360.dp) 16.dp else 20.dp
                Column(Modifier.widthIn(max = MaxContentWidth).fillMaxSize()) {
                    ManagerTopBar(stringResource(R.string.mystudio_installed_bar), links.onBack, Modifier.padding(horizontal = pad - 12.dp)) {
                        BarAction(Glyph.Refresh, stringResource(R.string.mystudio_inventory_refresh_cd), enabled = !studio.busy) { onAction(MyStudioAction.ReconcileInventory) }
                    }
                    LazyColumn(
                        Modifier.weight(1f).fillMaxWidth(), state = listState,
                        contentPadding = PaddingValues(start = pad, end = pad, top = 8.dp, bottom = 32.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        item(key = "heading") { ManagerHeading(R.string.mystudio_installed_eyebrow, R.string.mystudio_installed_heading, R.string.mystudio_installed_desc) }
                        when {
                            studio.loadFailed -> item(key = "failed") { LoadFailed({ onAction(MyStudioAction.Retry) }) }
                            studio.loading -> item(key = "loading") { Spinner() }
                            else -> {
                                item(key = "summary") { SummaryCard(state) }
                                item(key = "ad") { AdNative(AdsConfig.INSTALLED_NATIVE) }
                                body(state, onAction, onEvent, links)
                                item(key = "guidance") { Guidance() }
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
private fun Spinner() {
    val label = stringResource(R.string.mystudio_loading)
    Box(Modifier.fillMaxWidth().padding(24.dp).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = homeColors().accent)
    }
}

@Composable
private fun LazyItemScope.itemAnim(): Modifier = if (LocalReduceMotion.current) Modifier else Modifier.animateItem()

private fun androidx.compose.foundation.lazy.LazyListScope.body(
    state: InstalledUiState,
    onAction: (MyStudioAction) -> Unit,
    onEvent: (InstalledEvent) -> Unit,
    links: InstalledLinks,
) {
    val studio = state.studio
    when {
        // The system could not be asked. This is an error, never an empty list.
        studio.inventoryFailed -> item(key = "inventory-failed") {
            LoadFailed({ onAction(MyStudioAction.Retry) }, R.string.mystudio_inventory_failed_title, R.string.mystudio_inventory_failed_body)
        }
        studio.installed == null -> Unit // still asking; the summary says so
        state.all.isEmpty() && state.unbound.isEmpty() -> item(key = "empty") {
            EmptyState(R.string.mystudio_installed_none_title, R.string.mystudio_installed_none_body, { HomeScreenArt() }) {
                PillButton(stringResource(R.string.mystudio_explore_widgets), links.onExplore)
                PillButton(stringResource(R.string.mystudio_create_widget), links.onNewWidget, primary = false)
            }
        }
        else -> {
            if (state.all.isNotEmpty()) {
                item(key = "search") { SearchField(state.text, { onEvent(InstalledEvent.Text(it)) }, stringResource(R.string.mystudio_installed_search)) }
                item(key = "filters") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CategoryChips(state.categories, state.category) { onEvent(InstalledEvent.Category(it)) }
                        SortMenu(state.sort, InstalledSorts) { onEvent(InstalledEvent.Sort(it)) }
                        Text(
                            stringResource(R.string.mystudio_showing, state.visible.size, state.all.size),
                            color = homeColors().textSecondary, fontSize = 13.sp,
                        )
                    }
                }
                if (state.visible.isEmpty()) item(key = "nomatch") {
                    EmptyState(R.string.mystudio_installed_nomatch, null, { HomeScreenArt(size = 72.dp) }) {
                        PillButton(stringResource(R.string.mystudio_clear_filters), { onEvent(InstalledEvent.ClearFilters) })
                    }
                }
                items(state.visible, key = { it.appWidgetId }) { InstalledCard(it, studio.busy, onAction, itemAnim()) }
            }
            if (state.unbound.isNotEmpty()) {
                item(key = "unbound-title") {
                    Text(stringResource(R.string.mystudio_unbound_title), Modifier.semantics { heading() }, color = homeColors().textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                items(state.unbound, key = { "u" + it.appWidgetId }) { UnboundCard(it, studio.busy, onAction) }
            }
            if (state.stale.isNotEmpty()) item(key = "stale") {
                Text(pluralStringResource(R.plurals.mystudio_stale_note, state.stale.size, state.stale.size), color = homeColors().textSecondary, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun SummaryCard(state: InstalledUiState) {
    val colors = homeColors()
    val count = state.studio.installedCount
    val value = count?.toString() ?: stringResource(R.string.mystudio_stat_unavailable)
    val cd = if (count != null) stringResource(R.string.mystudio_summary_cd, value) else stringResource(R.string.mystudio_installed_unavailable)
    StudioCard(Modifier.fillMaxWidth().semantics(mergeDescendants = true) { contentDescription = cd }) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(value, color = colors.accent, fontSize = 40.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.mystudio_summary_active), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                Text(
                    stringResource(
                        when {
                            count != null -> R.string.mystudio_summary_on_home
                            state.studio.inventoryFailed -> R.string.mystudio_inventory_failed_title
                            else -> R.string.mystudio_summary_checking
                        },
                    ),
                    color = colors.textSecondary, fontSize = 13.sp,
                )
            }
            HomeScreenArt()
        }
    }
}

@Composable
private fun Guidance() {
    val colors = homeColors()
    StudioCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.mystudio_guidance_title), color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.mystudio_remove_body), color = colors.textSecondary, fontSize = 13.sp, lineHeight = 19.sp)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InstalledCard(instance: InstalledInstance, busy: Boolean, onAction: (MyStudioAction) -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val d = instance.design
    val meta = categoryAndSize(d)
    val status = stringResource(R.string.mystudio_installed_status)
    val shared = if (instance.sharedWith > 1) pluralStringResource(R.plurals.mystudio_shared_by, instance.sharedWith, instance.sharedWith) else null
    val cd = listOfNotNull(d.name, meta, status, shared).joinToString(". ")
    val edit = stringResource(R.string.mystudio_quick_edit)
    val preview = stringResource(R.string.mystudio_quick_preview)
    val refresh = stringResource(R.string.mystudio_quick_refresh)
    StudioCard(modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f).heightIn(min = 72.dp).pressable { onAction(MyStudioAction.EditInstalled(instance.appWidgetId)) }.semantics(mergeDescendants = true) { contentDescription = cd },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DesignThumb(d, width = 104.dp, height = 76.dp)
                    Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(d.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(meta, color = colors.textSecondary, fontSize = 13.sp)
                        // Words as well as a mark: the status never relies on colour alone.
                        Text("✓ $status", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        if (shared != null) Text(shared, color = colors.textSecondary, fontSize = 12.sp)
                    }
                }
                OverflowMenu(
                    stringResource(R.string.mystudio_more_cd, d.name),
                    listOf(
                        MenuEntry(stringResource(R.string.mystudio_action_edit)) { onAction(MyStudioAction.EditInstalled(instance.appWidgetId)) },
                        MenuEntry(stringResource(R.string.mystudio_action_preview)) { onAction(MyStudioAction.Preview(d.id)) },
                        MenuEntry(stringResource(R.string.mystudio_action_refresh)) { onAction(MyStudioAction.Refresh(instance.appWidgetId)) },
                        MenuEntry(stringResource(R.string.mystudio_action_info)) { onAction(MyStudioAction.Info(instance.appWidgetId)) },
                        MenuEntry(stringResource(R.string.mystudio_action_remove_help)) { onAction(MyStudioAction.ShowRemoveGuide) },
                    ),
                )
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                QuickAction(edit, d.name) { onAction(MyStudioAction.EditInstalled(instance.appWidgetId)) }
                QuickAction(preview, d.name) { onAction(MyStudioAction.Preview(d.id)) }
                QuickAction(refresh, d.name, enabled = !busy) { onAction(MyStudioAction.Refresh(instance.appWidgetId)) }
            }
        }
    }
}

/** A text button with a 48dp target whose spoken name includes the design it acts on. */
@Composable
private fun QuickAction(label: String, designName: String, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = homeColors()
    val cd = stringResource(R.string.mystudio_quick_cd, label, designName)
    Box(
        Modifier.heightIn(min = 48.dp).widthIn(min = 48.dp).let { if (enabled) it.pressable(onClick = onClick) else it }.padding(horizontal = 12.dp).semantics { contentDescription = cd },
        contentAlignment = Alignment.Center,
    ) { Text(label, color = if (enabled) colors.accent else colors.textSecondary, fontWeight = FontWeight.SemiBold, fontSize = 14.sp) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UnboundCard(item: UnboundInstance, busy: Boolean, onAction: (MyStudioAction) -> Unit) {
    val colors = homeColors()
    val why = stringResource(if (item.missingDesignId == null) R.string.mystudio_unbound_none else R.string.mystudio_unbound_missing)
    val id = stringResource(R.string.mystudio_info_id, item.appWidgetId)
    StudioCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(id, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
            Text(why, color = colors.textSecondary, fontSize = 14.sp)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                PillButton(stringResource(R.string.mystudio_unbound_choose), { onAction(MyStudioAction.AskChooseDesign(item.appWidgetId)) }, enabled = !busy)
                PillButton(stringResource(R.string.mystudio_unbound_repair), { onAction(MyStudioAction.Repair(item.appWidgetId)) }, primary = false)
                PillButton(stringResource(R.string.mystudio_action_remove_help), { onAction(MyStudioAction.ShowRemoveGuide) }, primary = false)
            }
        }
    }
}
