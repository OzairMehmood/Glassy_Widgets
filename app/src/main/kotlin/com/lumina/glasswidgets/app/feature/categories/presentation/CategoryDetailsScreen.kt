package com.lumina.glasswidgets.app.feature.categories.presentation

import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.WindowInsets
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdBanner
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.ExploreCard
import com.lumina.glasswidgets.app.core.designsystem.glass.ExploreSearchBar
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.GlassChip
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.glass.sizeLabel
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.Availability
import com.lumina.glasswidgets.app.domain.catalog.SortOrder
import com.lumina.glasswidgets.app.domain.catalog.TemplateBlueprints

private val MaxContentWidth = 840.dp
private val CardMin = 136.dp
private val Gap = 12.dp

/** Stateful Screen 25: one route for every category, driven only by the stable id. */
@Composable
internal fun CategoryDetailsRoute(
    categoryId: String,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onOpenDetails: (WidgetTemplateId) -> Unit,
    onCreate: (DesignKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: CategoryDetailsViewModel = categoryViewModel("category-$categoryId")
    LaunchedEffect(categoryId) { vm.load(categoryId) }
    val state by vm.uiState.collectAsStateWithLifecycle()
    // The grid state is saveable per back-stack entry, so returning from Widget Details keeps the scroll position.
    CategoryDetailsScreen(state, vm::onAction, onBack, onOpenDetails, onCreate, reduceMotion, modifier)
}

/** Stateless Screen 25. */
@Composable
internal fun CategoryDetailsScreen(
    state: CategoryDetailsUiState,
    onAction: (CategoryAction) -> Unit,
    onBack: () -> Unit,
    onOpenDetails: (WidgetTemplateId) -> Unit,
    onCreate: (DesignKind) -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
) {
    val colors = homeColors()
    val fontScale = LocalDensity.current.fontScale
    val kind = state.kind
    val name = if (kind != null) stringResource(kind.nameRes) else ""
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = { AdBanner(AdsConfig.CATEGORY_BANNER, Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) },
        ) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val pad = if (maxWidth < 360.dp) 16.dp else 20.dp
                val content = minOf(maxWidth, MaxContentWidth) - pad * 2
                val columns = if (fontScale > 1.5f && content < 480.dp) 1 else ((content + Gap) / (CardMin + Gap)).toInt().coerceIn(1, 4)
                val full: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
                when {
                    state.loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator(color = colors.accent) }
                    kind == null -> LazyVerticalGrid(GridCells.Fixed(1), Modifier.widthIn(max = MaxContentWidth).fillMaxSize(), contentPadding = PaddingValues(pad)) {
                        item(key = "bar") { CategoryTopBar(stringResource(R.string.cats_screen_title), onBack) }
                        item(key = "missing") { StateCard(stringResource(R.string.catd_missing_title), stringResource(R.string.catd_missing_body)) }
                    }
                    else -> LazyVerticalGrid(
                        GridCells.Fixed(columns), Modifier.widthIn(max = MaxContentWidth).fillMaxSize(), gridState,
                        contentPadding = PaddingValues(start = pad, end = pad, top = 4.dp, bottom = 32.dp),
                        horizontalArrangement = Arrangement.spacedBy(Gap), verticalArrangement = Arrangement.spacedBy(Gap),
                    ) {
                        item(key = "bar", span = full) { CategoryTopBar(name, onBack) }
                        item(key = "hero", span = full) { Hero(kind, name, state.hasTemplates, fontScale > 1.3f || maxWidth < 360.dp, onCreate) }
                        if (kind.featureRes.isNotEmpty()) {
                            item(key = "features", span = full) { Features(kind, content) }
                        }
                        item(key = "ad", span = full) { AdNative(AdsConfig.CATEGORY_NATIVE) }
                        if (state.hasTemplates) {
                            item(key = "search", span = full) {
                                ExploreSearchBar(
                                    state.filters.text, 0, { onAction(CategoryAction.Query(it)) }, null,
                                    hint = stringResource(R.string.catd_search_hint), description = stringResource(R.string.catd_search_cd, name),
                                )
                            }
                            if (state.view.materials.isNotEmpty()) {
                                item(key = "materials", span = full) {
                                    ChipRow(R.string.catd_materials) {
                                        state.view.materials.forEach { m ->
                                            GlassChip(stringResource(materialLabel(m)), m in state.filters.materials, { onAction(CategoryAction.ToggleMaterial(m)) })
                                        }
                                    }
                                }
                            }
                            if (state.view.sizes.isNotEmpty()) {
                                item(key = "sizes", span = full) {
                                    ChipRow(R.string.catd_sizes) {
                                        state.view.sizes.forEach { s -> GlassChip(sizeLabel(s), s in state.filters.sizes, { onAction(CategoryAction.ToggleSize(s)) }) }
                                    }
                                }
                            }
                            item(key = "count", span = full) { ResultsBar(state.view.shown.size, state.filters.sort) { onAction(CategoryAction.Sort(it)) } }
                            if (state.filtering) {
                                item(key = "clear", span = full) { GlassChip(stringResource(R.string.home_empty_clear), false, { onAction(CategoryAction.Clear) }, trailingClose = true) }
                            }
                        }
                        when {
                            !state.hasTemplates -> item(key = "empty", span = full) { NoTemplates(kind) { onCreate(kind) } }
                            state.view.shown.isEmpty() -> item(key = "noMatch", span = full) {
                                StateCard(stringResource(R.string.catd_no_match_title), stringResource(R.string.catd_no_match_body)) {
                                    CtaButton(stringResource(R.string.home_empty_clear), true, { onAction(CategoryAction.Clear) })
                                }
                            }
                            else -> items(state.view.shown, key = { it.id.value }) { t ->
                                val note = if (TemplateBlueprints.availability(t) == Availability.Available) null else stringResource(R.string.catd_illustrative)
                                ExploreCard(
                                    t, t.id in state.favouriteIds, { onAction(CategoryAction.ToggleFavourite(t.id)) }, { onOpenDetails(t.id) },
                                    Modifier.fillMaxHeight().then(if (reduceMotion) Modifier else Modifier.animateItem()), note,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Category hero: eyebrow, title, line, artwork and the create action (disabled with a reason when unavailable). */
@Composable
private fun Hero(kind: DesignKind, name: String, hasTemplates: Boolean, simplified: Boolean, onCreate: (DesignKind) -> Unit) {
    val colors = homeColors()
    val shape = RoundedCornerShape(24.dp)
    val line = stringResource(kind.lineRes)
    val cd = stringResource(R.string.catd_hero_cd, name, line)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(Modifier.semantics(mergeDescendants = true) { contentDescription = cd }, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(kind.eyebrowRes), color = accentText(kind), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
            Text(name, Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
            Text(line, color = colors.textSecondary, fontSize = 15.sp, lineHeight = 21.sp)
        }
        if (!simplified) CategoryArt(kind, Modifier.fillMaxWidth().heightIn(max = 220.dp), simplified = false)
        val cta = kind.ctaRes
        if (kind.supported && cta != null) {
            CtaButton(stringResource(if (hasTemplates) cta else R.string.catd_create_widget), true, { onCreate(kind) }, Modifier.fillMaxWidth())
        } else {
            CtaButton(stringResource(R.string.catd_later_cta), false, {}, Modifier.fillMaxWidth())
            Text(stringResource(R.string.catd_later_note, name), color = colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
        }
    }
}

@Composable
private fun accentText(kind: DesignKind) = if (homeColors().dark) accentOf(kind) else homeColors().blue

/** Adaptive feature grid: three across when there is room, otherwise stacked. */
@Composable
private fun Features(kind: DesignKind, contentWidth: androidx.compose.ui.unit.Dp) {
    val colors = homeColors()
    val wide = contentWidth >= 520.dp && LocalDensity.current.fontScale <= 1.3f
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.catd_features_title), Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        if (wide) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(Gap)) {
                kind.featureRes.forEach { Feature(stringResource(it), Modifier.weight(1f).fillMaxHeight()) }
            }
        } else {
            kind.featureRes.forEach { Feature(stringResource(it), Modifier.fillMaxWidth()) }
        }
    }
}

@Composable
private fun Feature(text: String, modifier: Modifier) {
    val colors = homeColors()
    val shape = RoundedCornerShape(16.dp)
    Row(
        modifier.clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape).padding(horizontal = 12.dp, vertical = 10.dp).heightIn(min = 40.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GlyphIcon(Glyph.Check, colors.accent, size = 18.dp)
        Text(text, color = colors.textPrimary, fontSize = 14.sp, lineHeight = 19.sp)
    }
}

@Composable
private fun ChipRow(title: Int, chips: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(stringResource(title), color = homeColors().textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) { chips() }
    }
}

/** Real result count and the three sorts that exist (no popularity or ratings). */
@Composable
private fun ResultsBar(count: Int, sort: SortOrder, onSort: (SortOrder) -> Unit) {
    val colors = homeColors()
    var open by rememberSaveable { mutableStateOf(false) }
    fun label(o: SortOrder) = when (o) {
        SortOrder.RECOMMENDED -> R.string.explore_sort_recommended
        SortOrder.NAME_ASC -> R.string.explore_sort_name_asc
        SortOrder.NAME_DESC -> R.string.explore_sort_name_desc
    }
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(pluralStringResource(R.plurals.home_results_count, count, count), Modifier.weight(1f), color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Box {
            Row(
                Modifier.heightIn(min = GlassySize.MinTouchTarget).pressable(onClick = { open = true }).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(R.string.explore_sort_label, stringResource(label(sort))), color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("▾", Modifier.clearAndSetSemantics {}, color = colors.accent, fontSize = 14.sp)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                SortOrder.entries.forEach { o ->
                    DropdownMenuItem(
                        text = { Text(stringResource(label(o)), fontWeight = if (o == sort) FontWeight.SemiBold else FontWeight.Normal) },
                        onClick = { open = false; onSort(o) },
                        modifier = Modifier.semantics { selected = o == sort },
                    )
                }
            }
        }
    }
}

/** A category with no catalogue designs: never show fake ones. Available ones offer creation, others explain. */
@Composable
private fun NoTemplates(kind: DesignKind, onCreate: () -> Unit) {
    if (kind.supported) {
        StateCard(stringResource(R.string.catd_empty_title), stringResource(R.string.catd_empty_body)) {
            CtaButton(stringResource(R.string.catd_create_widget), true, onCreate)
        }
    } else {
        StateCard(stringResource(R.string.catd_templates_title), stringResource(R.string.catd_later_empty_body))
    }
}
