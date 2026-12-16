package com.lumina.glasswidgets.app.feature.home.presentation

import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySpacing
import com.lumina.glasswidgets.app.core.designsystem.glass.AppBottomBar
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.domain.catalog.ExploreSeed
import com.lumina.glasswidgets.app.feature.home.presentation.components.CategoryGrid
import com.lumina.glasswidgets.app.feature.home.presentation.components.CreateCard
import com.lumina.glasswidgets.app.feature.home.presentation.components.EmptyResults
import com.lumina.glasswidgets.app.feature.home.presentation.components.FeaturedHero
import com.lumina.glasswidgets.app.feature.home.presentation.components.HomeHeader
import com.lumina.glasswidgets.app.feature.home.presentation.components.HomeSearchField
import com.lumina.glasswidgets.app.feature.home.presentation.components.HomeWelcome
import com.lumina.glasswidgets.app.feature.home.presentation.components.MaterialRow
import com.lumina.glasswidgets.app.feature.home.presentation.components.resultsCount
import com.lumina.glasswidgets.app.feature.home.presentation.components.ResultsGrid
import com.lumina.glasswidgets.app.feature.home.presentation.components.SectionHeader
import com.lumina.glasswidgets.app.feature.home.presentation.components.TemplateRow
import kotlinx.coroutines.launch

private val MaxContentWidth = 840.dp
private val CardMin = 152.dp
private val CardMax = 170.dp
private val CardGap = 12.dp

/** Stateless Home dashboard (Screen 05). All state comes in; every interaction goes out as a [HomeAction]. */
@Composable
internal fun HomeScreen(
    state: HomeUiState,
    onAction: (HomeAction) -> Unit,
    reduceMotion: Boolean,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier,
    /** Opens the Explore tab, optionally pre-filtered; the caller owns navigation. */
    onExplore: (ExploreSeed) -> Unit = {},
    /** Opens the Create tab; the caller owns navigation. */
    onCreate: () -> Unit = {},
    /** Opens Widget Details for a catalogue template; the caller owns navigation. */
    onOpenDetails: (com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId) -> Unit = {},
    onOpenSaved: () -> Unit = {},
    onOpenStudio: () -> Unit = {},
    /** A category tile opens that category's page; null ("More" or "See all") opens All Widget Categories. */
    onOpenCategory: (com.lumina.glasswidgets.app.core.model.widget.WidgetCategory?) -> Unit = {},
    onOpenSettings: () -> Unit = {},
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val hero = remember { Animatable(if (reduceMotion) 1f else 0f) }
    LaunchedEffect(Unit) { if (hero.value < 1f) hero.animateTo(1f, tween(HERO_MILLIS, easing = LinearEasing)) }

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AppBottomBar(AppTab.Home, { tab ->
                    when (tab) {
                        AppTab.Home -> scope.launch { listState.animateScrollToItem(0) }
                        AppTab.Explore -> onExplore(ExploreSeed())
                        AppTab.Create -> onCreate()
                        AppTab.Saved -> onOpenSaved()
                        AppTab.Studio -> onOpenStudio()
                    }
                })
            },
        ) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val contentWidth = minOf(maxWidth, MaxContentWidth) - GlassySpacing.ScreenPadding * 2
                val cardWidth = ((contentWidth - CardGap) / 2.1f).coerceIn(CardMin, CardMax)
                val gridColumns = ((contentWidth + CardGap) / (CardMin + CardGap)).toInt().coerceIn(2, 5)
                val categoryColumns = if (contentWidth >= 520.dp) 8 else 4
                val pad = Modifier.padding(horizontal = GlassySpacing.ScreenPadding)
                val favourite = { id: com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId -> onAction(HomeAction.ToggleFavourite(id)) }
                val open = onOpenDetails

                LazyColumn(
                    Modifier.widthIn(max = MaxContentWidth).fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(top = 4.dp, bottom = GlassySpacing.XLarge),
                    verticalArrangement = Arrangement.spacedBy(GlassySpacing.XLarge),
                ) {
                    item(key = "top") {
                        Column(pad, verticalArrangement = Arrangement.spacedBy(GlassySpacing.XSmall)) {
                            HomeHeader(onOpenSettings)
                            HomeWelcome()
                        }
                    }
                    item(key = "search") {
                        HomeSearchField(
                            query = state.query.text,
                            filtering = state.isFiltering,
                            onQueryChange = { onAction(HomeAction.QueryChanged(it)) },
                            onFilterClick = { if (state.isFiltering) onAction(HomeAction.ClearFilters) else onExplore(ExploreSeed()) },
                            modifier = pad,
                        )
                    }
                    if (state.isFiltering) {
                        item(key = "results") {
                            Column(pad, verticalArrangement = Arrangement.spacedBy(GlassySpacing.Small)) {
                                SectionHeader(
                                    stringResource(R.string.home_results) + " · " + resultsCount(state.results.size),
                                    actionLabel = stringResource(R.string.home_empty_clear),
                                    onAction = { onAction(HomeAction.ClearFilters) },
                                )
                                if (state.results.isEmpty()) {
                                    EmptyResults({ onAction(HomeAction.ClearFilters) })
                                } else {
                                    ResultsGrid(state.results, gridColumns, state.favouriteIds, favourite, open)
                                }
                            }
                        }
                    } else {
                        item(key = "hero") { FeaturedHero({ hero.value }, { onExplore(ExploreSeed(material = FeaturedMaterial)) }, pad) }
                    }
                    item(key = "categories") {
                        Column(pad, verticalArrangement = Arrangement.spacedBy(GlassySpacing.Small)) {
                            SectionHeader(stringResource(R.string.home_categories), actionLabel = stringResource(R.string.home_see_all)) {
                                onOpenCategory(null)
                            }
                            CategoryGrid(state.selectedCategory, categoryColumns, onSelect = { onOpenCategory(it.category) })
                        }
                    }
                    if (!state.isFiltering) {
                        item(key = "popular") {
                            // A Column adds no spacing for an ad that has not loaded.
                            Column(verticalArrangement = Arrangement.spacedBy(GlassySpacing.XLarge)) {
                                AdNative(AdsConfig.HOME_NATIVE, pad)
                                Section(R.string.home_popular, R.string.home_view_all, { onExplore(ExploreSeed()) }) {
                                    TemplateRow(state.popular, state.favouriteIds, cardWidth, favourite, open)
                                }
                            }
                        }
                    }
                    item(key = "styles") {
                        Section(R.string.home_styles, R.string.home_see_all, { onExplore(ExploreSeed()) }) {
                            MaterialRow(state.selectedMaterial, onSelect = { onExplore(ExploreSeed(material = it)) })
                        }
                    }
                    if (!state.isFiltering) {
                        item(key = "create") { CreateCard(onCreate, pad) }
                    }
                }
            }
        }
    }
}

/** A titled section whose content may bleed to the screen edges (horizontal lists). */
@Composable
private fun Section(title: Int, action: Int?, onAction: () -> Unit, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(GlassySpacing.Small)) {
        SectionHeader(
            stringResource(title),
            Modifier.padding(horizontal = GlassySpacing.ScreenPadding),
            actionLabel = action?.let { stringResource(it) },
            onAction = onAction,
        )
        content()
    }
}

private const val HERO_MILLIS = 700
