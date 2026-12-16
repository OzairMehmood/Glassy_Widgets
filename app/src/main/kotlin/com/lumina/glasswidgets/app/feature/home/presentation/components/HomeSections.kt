package com.lumina.glasswidgets.app.feature.home.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.feature.home.presentation.HomeCategory
import com.lumina.glasswidgets.app.feature.home.presentation.HomeMaterials
import com.lumina.glasswidgets.app.feature.home.presentation.art.CreateArt
import com.lumina.glasswidgets.app.feature.home.presentation.art.LiquidGlassArt
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable

/** Text beside art when there is room (and the font is not huge); otherwise text above art. */
@Composable
private fun SplitLayout(
    modifier: Modifier,
    artAspect: Float,
    text: @Composable (Modifier) -> Unit,
    art: @Composable (Modifier) -> Unit,
) {
    BoxWithConstraints(modifier) {
        val sideBySide = maxWidth >= 270.dp && LocalDensity.current.fontScale <= 1.3f
        if (sideBySide) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                text(Modifier.weight(1.15f))
                art(Modifier.weight(0.9f).aspectRatio(artAspect))
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                text(Modifier.fillMaxWidth())
                art(Modifier.fillMaxWidth(0.7f).aspectRatio(artAspect))
            }
        }
    }
}

/** Featured Liquid Glass hero. [progress] drives the one-time artwork entrance. */
@Composable
internal fun FeaturedHero(progress: () -> Float, onExplore: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.fillMaxWidth().clip(shape)
            .drawBehind {
                drawRect(Brush.linearGradient(listOf(Color(0xFF16336F), Color(0xFF0B1431)), Offset.Zero, Offset(size.width, size.height)))
                drawRect(Brush.radialGradient(listOf(GlassyPalette.CrystalLavender.copy(alpha = 0.30f), Color.Transparent), Offset(size.width * 0.85f, size.height * 0.15f), size.width * 0.55f))
                drawRect(Brush.radialGradient(listOf(GlassyPalette.IceMint.copy(alpha = 0.14f), Color.Transparent), Offset(size.width * 0.1f, size.height * 1.0f), size.width * 0.45f))
            }
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
            .padding(18.dp),
    ) {
        SplitLayout(
            Modifier.fillMaxWidth(), artAspect = 160f / 170f,
            text = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.home_featured_eyebrow), color = GlassyPalette.IceMint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.2.sp)
                    Text(stringResource(R.string.home_featured_title), Modifier.semantics { heading() }, color = GlassyPalette.TextPrimary, fontSize = 27.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.home_featured_description), color = GlassyPalette.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    Spacer(Modifier.width(1.dp).heightIn(min = 6.dp))
                    GlassButton(stringResource(R.string.home_featured_cta), onExplore)
                }
            },
            art = { m -> LiquidGlassArt(progress, m) },
        )
    }
}

/** Outlined glass CTA used on dark artwork cards. */
@Composable
private fun GlassButton(label: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.heightIn(min = GlassySize.MinTouchTarget).clip(shape).background(Color.White.copy(alpha = 0.10f))
            .border(1.dp, Color.White.copy(alpha = 0.28f), shape).pressable(onClick = onClick).padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, color = GlassyPalette.TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        GlyphIcon(Glyph.Arrow, GlassyPalette.IceMint, size = 16.dp)
    }
}

/** Category grid: 4 columns on phones, 8 (one row) on wide windows. */
@Composable
internal fun CategoryGrid(selected: HomeCategory?, columns: Int, onSelect: (HomeCategory) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        HomeCategory.entries.chunked(columns).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowItems.forEach { c ->
                    CategoryTile(c, selected == c, { onSelect(c) }, Modifier.weight(1f))
                }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

/** Horizontally scrolling card collection; stable keys keep scroll position across filtering. */
@Composable
internal fun TemplateRow(
    templates: List<CatalogTemplate>,
    favouriteIds: Set<WidgetTemplateId>,
    cardWidth: Dp,
    onFavourite: (WidgetTemplateId) -> Unit,
    onOpen: (WidgetTemplateId) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(modifier, contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(templates, key = { it.id.value }) { t ->
            WidgetCard(t, t.id in favouriteIds, { onFavourite(t.id) }, { onOpen(t.id) }, Modifier.width(cardWidth))
        }
    }
}

@Composable
internal fun MaterialRow(selected: GlassMaterial?, onSelect: (GlassMaterial) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(modifier, contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(HomeMaterials, key = { it.name }) { m -> MaterialTile(m, selected == m, { onSelect(m) }) }
    }
}

/** Search/filter results as a wrapped grid of the same cards. */
@Composable
internal fun ResultsGrid(
    templates: List<CatalogTemplate>,
    columns: Int,
    favouriteIds: Set<WidgetTemplateId>,
    onFavourite: (WidgetTemplateId) -> Unit,
    onOpen: (WidgetTemplateId) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        templates.chunked(columns).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                rowItems.forEach { t -> WidgetCard(t, t.id in favouriteIds, { onFavourite(t.id) }, { onOpen(t.id) }, Modifier.weight(1f)) }
                repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
internal fun EmptyResults(onClear: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier.fillMaxWidth().clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GlyphIcon(Glyph.Search, colors.textSecondary, size = 32.dp)
        Text(stringResource(R.string.home_empty_title), color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(stringResource(R.string.home_empty_message), color = colors.textSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
        Text(
            stringResource(R.string.home_empty_clear),
            Modifier.heightIn(min = GlassySize.MinTouchTarget).pressable(onClick = onClear).padding(horizontal = 16.dp, vertical = 12.dp),
            color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
        )
    }
}

/** "Your imagination. Your widget." call to action. */
@Composable
internal fun CreateCard(onCreate: () -> Unit, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier.fillMaxWidth().clip(shape)
            .drawBehind {
                drawRect(Brush.linearGradient(listOf(Color(0xFF131C33), Color(0xFF0B1020)), Offset.Zero, Offset(size.width, size.height)))
                drawRect(Brush.radialGradient(listOf(GlassyPalette.IceMint.copy(alpha = 0.16f), Color.Transparent), Offset(size.width * 0.9f, size.height * 0.9f), size.width * 0.5f))
                drawRect(Brush.radialGradient(listOf(GlassyPalette.CrystalLavender.copy(alpha = 0.18f), Color.Transparent), Offset(size.width * 0.75f, size.height * 0.1f), size.width * 0.45f))
            }
            .border(1.dp, Color.White.copy(alpha = 0.14f), shape)
            .padding(18.dp),
    ) {
        SplitLayout(
            Modifier.fillMaxWidth(), artAspect = 150f / 130f,
            text = { m ->
                Column(m, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.home_create_title), Modifier.semantics { heading() }, color = GlassyPalette.TextPrimary, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.home_create_description), color = GlassyPalette.TextSecondary, fontSize = 13.sp, lineHeight = 18.sp)
                    Spacer(Modifier.heightIn(min = 4.dp))
                    PrimaryCta(stringResource(R.string.home_create_cta), onCreate)
                }
            },
            art = { m -> CreateArt(m) },
        )
    }
}

@Composable
private fun PrimaryCta(label: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        Modifier.heightIn(min = GlassySize.MinTouchTarget).clip(shape)
            .background(Brush.horizontalGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint)))
            .pressable(onClick = onClick).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(label, color = GlassyPalette.Background, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        GlyphIcon(Glyph.Arrow, GlassyPalette.Background, size = 16.dp)
    }
}
