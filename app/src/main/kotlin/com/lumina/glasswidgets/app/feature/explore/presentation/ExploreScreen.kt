package com.lumina.glasswidgets.app.feature.explore.presentation

import com.lumina.glasswidgets.app.core.ads.AdNative
import androidx.compose.foundation.layout.Column
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.glass.AppBottomBar
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.sizeLabel
import com.lumina.glasswidgets.app.feature.explore.presentation.components.ActiveFilterChips
import com.lumina.glasswidgets.app.core.designsystem.glass.CategoryChips
import com.lumina.glasswidgets.app.core.designsystem.glass.ExploreCard
import com.lumina.glasswidgets.app.feature.explore.presentation.components.ExploreEmpty
import com.lumina.glasswidgets.app.feature.explore.presentation.components.ExploreHeader
import com.lumina.glasswidgets.app.core.designsystem.glass.ExploreSearchBar
import com.lumina.glasswidgets.app.feature.explore.presentation.components.FilterSheet
import com.lumina.glasswidgets.app.feature.explore.presentation.components.ResultsHeader
import kotlinx.coroutines.launch

private val MaxContentWidth = 840.dp
private val CardMin = 136.dp
private val Gap = 12.dp

/** Stateless Explore screen (Screen 06). State in, [ExploreAction]s out. */
@Composable
internal fun ExploreScreen(
    state: ExploreUiState,
    onAction: (ExploreAction) -> Unit,
    reduceMotion: Boolean,
    snackbarHostState: SnackbarHostState,
    onOpenHome: () -> Unit,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
    onCreate: () -> Unit = {},
    onOpenSaved: () -> Unit = {},
    onOpenStudio: () -> Unit = {},
    onOpenDetails: (com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId) -> Unit = {},
    /** Opens Screen 24, All Widget Categories; the chips above stay quick filters. */
    onOpenCategories: () -> Unit = {},
) {
    val scope = rememberCoroutineScope()
    val fontScale = LocalDensity.current.fontScale
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AppBottomBar(AppTab.Explore, { tab ->
                    when (tab) {
                        AppTab.Explore -> scope.launch { gridState.animateScrollToItem(0) }
                        AppTab.Home -> onOpenHome()
                        AppTab.Create -> onCreate()
                        AppTab.Saved -> onOpenSaved()
                        AppTab.Studio -> onOpenStudio()
                    }
                })
            },
        ) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val pad = if (maxWidth < 360.dp) 16.dp else 20.dp
                val contentWidth = minOf(maxWidth, MaxContentWidth) - pad * 2
                // Large text on a phone-width window falls back to one column so cards stay readable.
                val columns = if (fontScale > 1.5f && contentWidth < 480.dp) 1
                else ((contentWidth + Gap) / (CardMin + Gap)).toInt().coerceIn(1, 4)
                val f = state.filters
                val advanced = buildList<Pair<String, () -> Unit>> {
                    state.materials.filter { it in f.materials }.forEach { m ->
                        add(stringResource(materialLabel(m)) to { onAction(ExploreAction.RemoveMaterial(m)) })
                    }
                    state.sizes.filter { it in f.sizes }.forEach { s -> add(sizeLabel(s) to { onAction(ExploreAction.RemoveSize(s)) }) }
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(columns),
                    modifier = Modifier.widthIn(max = MaxContentWidth).fillMaxSize(),
                    state = gridState,
                    contentPadding = PaddingValues(start = pad, end = pad, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(Gap),
                    horizontalArrangement = Arrangement.spacedBy(Gap),
                ) {
                    val full: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
                    item(key = "header", span = full) { ExploreHeader() }
                    item(key = "search", span = full) {
                        ExploreSearchBar(f.text, f.advancedCount, { onAction(ExploreAction.QueryChanged(it)) }, { onAction(ExploreAction.OpenSheet) })
                    }
                    item(key = "categories", span = full) {
                        CategoryChips(state.categories, f.category, { onAction(ExploreAction.CategorySelected(it)) })
                    }
                    item(key = "allCategories") {
                        com.lumina.glasswidgets.app.core.designsystem.glass.GlassChip(stringResource(com.lumina.glasswidgets.app.R.string.cats_browse_all) + " ›", false, onOpenCategories)
                    }
                    if (advanced.isNotEmpty()) {
                        item(key = "active", span = full) { ActiveFilterChips(advanced, { onAction(ExploreAction.ClearFilters) }) }
                    }
                    item(key = "count", span = full) { ResultsHeader(state.results.size, f.sort, { onAction(ExploreAction.SortSelected(it)) }) }
                    if (state.results.isEmpty()) {
                        item(key = "empty", span = full) { ExploreEmpty({ onAction(ExploreAction.ClearFilters) }) }
                    } else {
                        // The native ad sits after the first two rows.
                        val head = state.results.take(columns * 2)
                        items(head, key = { it.id.value }) { t ->
                            ExploreCard(
                                t, t.id in state.favouriteIds,
                                { onAction(ExploreAction.ToggleFavourite(t.id)) },
                                { onOpenDetails(t.id) },
                                Modifier.fillMaxHeight(),
                            )
                        }
                        item(key = "ad", span = full) { AdNative(AdsConfig.EXPLORE_NATIVE) }
                        items(state.results.drop(head.size), key = { it.id.value }) { t ->
                            ExploreCard(
                                t, t.id in state.favouriteIds,
                                { onAction(ExploreAction.ToggleFavourite(t.id)) },
                                { onOpenDetails(t.id) },
                                Modifier.fillMaxHeight(),
                            )
                        }
                    }
                }
            }
        }
        state.draft?.let { FilterSheet(state, it, onAction) }
    }
}
