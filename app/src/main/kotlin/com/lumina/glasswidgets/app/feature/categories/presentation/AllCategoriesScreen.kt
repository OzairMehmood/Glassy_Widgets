package com.lumina.glasswidgets.app.feature.categories.presentation

import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.ExploreSearchBar
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.domain.catalog.CategoryDiscovery

private val MaxContentWidth = 840.dp
private val CardMin = 136.dp
private val Gap = 12.dp

/** Stateful Screen 24. */
@Composable
internal fun AllCategoriesRoute(reduceMotion: Boolean, onBack: () -> Unit, onOpenCategory: (String) -> Unit, modifier: Modifier = Modifier) {
    val vm: AllCategoriesViewModel = categoryViewModel("all-categories")
    val query by vm.query.collectAsStateWithLifecycle()
    AllCategoriesScreen(query, vm.counts, vm::setQuery, onBack, { onOpenCategory(CategoryDiscovery.idOf(it)) }, reduceMotion, modifier)
}

/** Stateless Screen 24: search, the available categories, then the ones that are not built yet. */
@Composable
internal fun AllCategoriesScreen(
    query: String,
    counts: Map<DesignKind, Int>,
    onQuery: (String) -> Unit,
    onBack: () -> Unit,
    onOpen: (DesignKind) -> Unit,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = homeColors()
    val fontScale = LocalDensity.current.fontScale
    val names = DesignKind.entries.associateWith { stringResource(it.nameRes) }
    val descriptions = DesignKind.entries.associateWith { stringResource(it.descRes) }
    val available = remember(query, names, descriptions) {
        CategoryDiscovery.search(CategoryDiscovery.available, query, { names.getValue(it) }, { descriptions.getValue(it) })
    }
    val later = remember(query, names, descriptions) {
        CategoryDiscovery.search(CategoryDiscovery.unavailable, query, { names.getValue(it) }, { descriptions.getValue(it) })
    }
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(modifier = modifier, containerColor = MaterialTheme.colorScheme.background, bottomBar = { BottomBanner(AdsConfig.ALL_CATEGORIES_BANNER) }) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val pad = if (maxWidth < 360.dp) 16.dp else 20.dp
                val content = minOf(maxWidth, MaxContentWidth) - pad * 2
                // Large text on a phone-width window falls back to one column so names and descriptions stay readable.
                val columns = if (fontScale > 1.5f && content < 480.dp) 1 else ((content + Gap) / (CardMin + Gap)).toInt().coerceIn(1, 4)
                val full: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
                LazyVerticalGrid(
                    GridCells.Fixed(columns), Modifier.widthIn(max = MaxContentWidth).fillMaxSize(),
                    contentPadding = PaddingValues(start = pad, end = pad, top = 4.dp, bottom = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(Gap), verticalArrangement = Arrangement.spacedBy(Gap),
                ) {
                    item(key = "bar", span = full) { CategoryTopBar(stringResource(R.string.cats_screen_title), onBack) }
                    item(key = "header", span = full) {
                        Column(Modifier.padding(top = 4.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(stringResource(R.string.cats_eyebrow), color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.4.sp)
                            Text(stringResource(R.string.cats_title), Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.cats_subtitle), color = colors.textSecondary, fontSize = 15.sp, lineHeight = 21.sp)
                        }
                    }
                    item(key = "search", span = full) {
                        ExploreSearchBar(query, 0, onQuery, null, hint = stringResource(R.string.cats_search_hint), description = stringResource(R.string.cats_search_cd))
                    }
                    if (available.isEmpty() && later.isEmpty()) {
                        item(key = "none", span = full) {
                            StateCard(stringResource(R.string.cats_no_match_title), stringResource(R.string.cats_no_match_body)) {
                                CtaButton(stringResource(R.string.cats_clear_search), true, { onQuery("") })
                            }
                        }
                    }
                    if (available.isNotEmpty()) {
                        item(key = "availableTitle", span = full) { SectionTitle(stringResource(R.string.cats_available_title)) }
                        items(available, key = { it.name }) { k -> CategoryCard(k, names.getValue(k), descriptions.getValue(k), counts[k], true, { onOpen(k) }, if (reduceMotion) Modifier else Modifier.animateItem()) }
                    }
                    item(key = "ad", span = full) { AdNative(AdsConfig.ALL_CATEGORIES_NATIVE) }
                    if (later.isNotEmpty()) {
                        item(key = "laterTitle", span = full) {
                            Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                SectionTitle(stringResource(R.string.cats_later_title))
                                Text(stringResource(R.string.cats_later_body), color = colors.textSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                            }
                        }
                        items(later, key = { it.name }) { k -> CategoryCard(k, names.getValue(k), descriptions.getValue(k), counts[k], false, { onOpen(k) }, if (reduceMotion) Modifier else Modifier.animateItem()) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, Modifier.semantics { heading() }, color = homeColors().textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
}

/** One category: artwork, name, description and an honest status. Both groups open the details page. */
@Composable
internal fun CategoryCard(kind: DesignKind, name: String, description: String, templates: Int?, available: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val shape = RoundedCornerShape(20.dp)
    val status = stringResource(if (available) R.string.cats_status_available else R.string.cats_status_later)
    val count = templates?.takeIf { it > 0 }?.let { pluralStringResource(R.plurals.cats_templates, it, it) }
    val cd = stringResource(R.string.cats_card_cd, name, status, description) + (count?.let { ", $it" } ?: "")
    Column(
        modifier.fillMaxWidth().clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
            .pressable(role = Role.Button, onClick = onClick).semantics { contentDescription = cd }.padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        CategoryArt(kind, Modifier.fillMaxWidth().alpha(if (available) 1f else 0.7f), simplified = true)
        Column(Modifier.padding(horizontal = 3.dp).clearAndSetSemantics {}, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(name, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(description, color = colors.textSecondary, fontSize = 12.sp, lineHeight = 16.sp)
            Row(Modifier.fillMaxWidth().padding(top = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(count ?: status, Modifier.weight(1f), color = if (available) colors.accent else colors.gold, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                GlyphIcon(Glyph.Arrow, colors.textSecondary, size = 18.dp)
            }
        }
    }
}
