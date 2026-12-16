package com.lumina.glasswidgets.app.feature.saved.presentation

import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.AppBottomBar
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.core.designsystem.glass.CategoryChips
import com.lumina.glasswidgets.app.core.designsystem.glass.ExploreCard
import com.lumina.glasswidgets.app.core.designsystem.glass.ExploreSearchBar
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.Availability
import com.lumina.glasswidgets.app.domain.catalog.SavedSort
import com.lumina.glasswidgets.app.domain.catalog.TemplateBlueprints
import kotlinx.coroutines.launch

private val MaxContentWidth = 840.dp
private val CardMin = 136.dp
private val Gap = 12.dp

/** Stateless Saved screen (Screen 20). State in, [SavedAction]s out. */
@Composable
internal fun SavedScreen(
    state: SavedUiState,
    onAction: (SavedAction) -> Unit,
    reduceMotion: Boolean,
    snackbarHostState: SnackbarHostState,
    onOpenHome: () -> Unit,
    onOpenExplore: () -> Unit,
    onCreate: () -> Unit,
    onOpenDetails: (WidgetTemplateId) -> Unit,
    onOpenStudio: () -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val scope = rememberCoroutineScope()
    val fontScale = LocalDensity.current.fontScale
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AppBottomBar(AppTab.Saved, { tab ->
                    when (tab) {
                        AppTab.Saved -> scope.launch { gridState.animateScrollToItem(0) }
                        AppTab.Home -> onOpenHome()
                        AppTab.Explore -> onOpenExplore()
                        AppTab.Create -> onCreate()
                        AppTab.Studio -> onOpenStudio()
                    }
                })
            },
        ) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val compact = maxWidth < 360.dp
                val pad = if (compact) 16.dp else 20.dp
                val contentWidth = minOf(maxWidth, MaxContentWidth) - pad * 2
                val showArt = !compact && fontScale <= 1.3f
                // Large text on a phone-width window falls back to one column so cards stay readable.
                val columns = if (fontScale > 1.5f && contentWidth < 480.dp) 1
                else ((contentWidth + Gap) / (CardMin + Gap)).toInt().coerceIn(1, 4)
                val f = state.filters
                val move = if (reduceMotion) null else tween<androidx.compose.ui.unit.IntOffset>(220)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxSize(),
                    state = gridState,
                    contentPadding = PaddingValues(start = pad, end = pad, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(Gap),
                    horizontalArrangement = Arrangement.spacedBy(Gap),
                ) {
                    val full: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
                    item(key = "header", span = full) { SavedHeader(showArt) }
                    when {
                        state.loading -> item(key = "loading", span = full) { Loading() }
                        state.loadFailed -> item(key = "error", span = full) { LoadError { onAction(SavedAction.Retry) } }
                        state.isEmpty -> item(key = "empty", span = full) { EmptyCollection(onOpenExplore) }
                        else -> {
                            item(key = "summary", span = full) { SummaryCard(state.favouriteCount, showArt) }
                            item(key = "search", span = full) {
                                ExploreSearchBar(
                                    f.text, 0, { onAction(SavedAction.QueryChanged(it)) }, null,
                                    hint = stringResource(R.string.saved_search_hint), description = stringResource(R.string.saved_search_cd),
                                )
                            }
                            item(key = "categories", span = full) {
                                CategoryChips(state.categories, f.category, { onAction(SavedAction.CategorySelected(it)) })
                            }
                            item(key = "count", span = full) { ResultsRow(state.results.size, f.sort) { onAction(SavedAction.SortSelected(it)) } }
                            if (state.noMatches) {
                                item(key = "nomatch", span = full) { NoMatches { onAction(SavedAction.ClearFilters) } }
                            } else {
                                // The native ad sits after the first two rows.
                                val head = state.results.take(columns * 2)
                                items(head, key = { it.id.value }) { t ->
                                    val unsupported = TemplateBlueprints.availability(t) == Availability.NoRenderer
                                    ExploreCard(
                                        t, true,
                                        { onAction(SavedAction.Remove(t.id)) },
                                        { onOpenDetails(t.id) },
                                        Modifier.fillMaxHeight().animateItem(fadeInSpec = null, placementSpec = move, fadeOutSpec = if (reduceMotion) null else tween(180)),
                                        note = if (unsupported) stringResource(R.string.saved_card_note) else null,
                                    )
                                }
                                item(key = "ad", span = full) { AdNative(AdsConfig.SAVED_NATIVE) }
                                items(state.results.drop(head.size), key = { it.id.value }) { t ->
                                    val unsupported = TemplateBlueprints.availability(t) == Availability.NoRenderer
                                    ExploreCard(
                                        t, true,
                                        { onAction(SavedAction.Remove(t.id)) },
                                        { onOpenDetails(t.id) },
                                        Modifier.fillMaxHeight().animateItem(fadeInSpec = null, placementSpec = move, fadeOutSpec = if (reduceMotion) null else tween(180)),
                                        note = if (unsupported) stringResource(R.string.saved_card_note) else null,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedHeader(showArt: Boolean) {
    val colors = homeColors()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.saved_eyebrow), color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
            Text(
                stringResource(R.string.saved_title), Modifier.semantics { heading() },
                color = colors.textPrimary, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
            )
            Text(stringResource(R.string.saved_subtitle), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
        }
        if (showArt) Box(Modifier.clearAndSetSemantics { }) { CollectionArt(true, 56.dp) }
    }
}

/** Count, label and tagline over a restrained blue-to-teal glass gradient; art only when there is room. */
@Composable
private fun SummaryCard(count: Int, showArt: Boolean) {
    val colors = homeColors()
    val shape = RoundedCornerShape(24.dp)
    val cd = pluralStringResource(R.plurals.saved_summary_cd, count, count)
    Row(
        Modifier.fillMaxWidth().heightIn(min = 110.dp).clip(shape).background(colors.card)
            .background(Brush.linearGradient(listOf(colors.blue.copy(alpha = 0.20f), colors.accent.copy(alpha = 0.14f))))
            .border(1.dp, colors.blue.copy(alpha = 0.35f), shape).padding(horizontal = 20.dp, vertical = 16.dp)
            .semantics(mergeDescendants = true) { contentDescription = cd },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(count.toString(), color = colors.accent, fontSize = 44.sp, lineHeight = 48.sp, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.saved_summary_label), color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.saved_summary_tagline), color = colors.textSecondary, fontSize = 13.sp)
        }
        if (showArt) Box(Modifier.clearAndSetSemantics { }) { CollectionArt(true, 104.dp) }
    }
}

@Composable
private fun ResultsRow(count: Int, sort: SavedSort, onSort: (SavedSort) -> Unit) {
    val colors = homeColors()
    var open by rememberSaveable { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            pluralStringResource(R.plurals.home_results_count, count, count), Modifier.weight(1f),
            color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
        )
        Box {
            val cd = stringResource(R.string.saved_sort_cd, sortLabel(sort))
            Row(
                Modifier.heightIn(min = GlassySize.MinTouchTarget).pressable(onClick = { open = true }).semantics { contentDescription = cd }.padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(R.string.saved_sort_label, sortLabel(sort)), color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End)
                Text("▾", color = colors.accent, fontSize = 14.sp)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                SavedSort.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(sortLabel(option), fontWeight = if (option == sort) FontWeight.SemiBold else FontWeight.Normal) },
                        onClick = { open = false; onSort(option) },
                        modifier = Modifier.semantics { this.selected = option == sort },
                    )
                }
            }
        }
    }
}

@Composable
private fun sortLabel(sort: SavedSort): String = stringResource(
    when (sort) {
        SavedSort.RECENT -> R.string.saved_sort_recent
        SavedSort.OLDEST -> R.string.saved_sort_oldest
        SavedSort.NAME_ASC -> R.string.saved_sort_name_asc
        SavedSort.NAME_DESC -> R.string.saved_sort_name_desc
    },
)

@Composable
private fun Loading() {
    Box(Modifier.fillMaxWidth().padding(vertical = 48.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = homeColors().accent) }
}

@Composable
private fun StateBlock(title: String, message: String, action: String, onAction: () -> Unit, art: @Composable () -> Unit) {
    val colors = homeColors()
    Column(
        Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.clearAndSetSemantics { }) { art() }
        Text(title, Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        if (message.isNotEmpty()) Text(message, color = colors.textSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
        val shape = RoundedCornerShape(14.dp)
        Text(
            action,
            Modifier.padding(top = 8.dp).heightIn(min = GlassySize.MinTouchTarget).clip(shape).background(colors.accent.copy(alpha = 0.16f)).border(1.dp, colors.accent, shape)
                .pressable(onClick = onAction).padding(horizontal = 22.dp, vertical = 12.dp),
            color = colors.accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun EmptyCollection(onExplore: () -> Unit) = StateBlock(
    stringResource(R.string.saved_empty_title), stringResource(R.string.saved_empty_message), stringResource(R.string.saved_empty_cta), onExplore,
) { CollectionArt(false, 128.dp) }

@Composable
private fun NoMatches(onClear: () -> Unit) = StateBlock(
    stringResource(R.string.saved_nomatch_title), stringResource(R.string.saved_nomatch_message), stringResource(R.string.saved_nomatch_clear), onClear,
) { CollectionArt(false, 96.dp) }

@Composable
private fun LoadError(onRetry: () -> Unit) = StateBlock(
    stringResource(R.string.saved_error_load), "", stringResource(R.string.saved_retry), onRetry,
) { CollectionArt(false, 96.dp) }
