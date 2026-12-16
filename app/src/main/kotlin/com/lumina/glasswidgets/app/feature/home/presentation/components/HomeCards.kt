package com.lumina.glasswidgets.app.feature.home.presentation.components

import com.lumina.glasswidgets.app.core.ads.AdTag
import com.lumina.glasswidgets.app.core.ads.rememberMaterialGate
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.FavouriteButton
import com.lumina.glasswidgets.app.core.designsystem.glass.categoryName
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.feature.home.presentation.HomeCategory
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.art.MaterialSwatch
import com.lumina.glasswidgets.app.core.designsystem.glass.art.TemplatePreview
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable

/** A catalogue card: illustrative preview, favourite heart, title and metadata. */
@Composable
internal fun WidgetCard(
    template: CatalogTemplate,
    favourite: Boolean,
    onFavourite: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = homeColors()
    val shape = RoundedCornerShape(20.dp)
    val category = categoryName(template.category)
    val meta = stringResource(R.string.home_template_meta, category, template.size.columns, template.size.rows)
    val cardDescription = stringResource(R.string.home_card_cd, template.name, meta)
    val gate = rememberMaterialGate()
    Column(
        modifier.clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
            .pressable(onClick = { gate(template.material, onOpen) }).semantics(mergeDescendants = true) { contentDescription = cardDescription }
            .padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            TemplatePreview(template, Modifier.fillMaxWidth())
            AdTag(template.material, Modifier.align(Alignment.TopStart))
            FavouriteButton(template.name, favourite, onFavourite, Modifier.align(Alignment.TopEnd))
        }
        Column(Modifier.padding(horizontal = 3.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(template.name, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(meta, color = colors.textSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/** Category tile: rounded-square glass icon container with a centred label. */
@Composable
internal fun CategoryTile(category: HomeCategory, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val (glyph, labelRes, tone) = when (category) {
        HomeCategory.Clock -> Triple(Glyph.Clock, R.string.home_category_clock, colors.blue)
        HomeCategory.Weather -> Triple(Glyph.Cloud, R.string.home_category_weather, colors.accent)
        HomeCategory.Battery -> Triple(Glyph.Battery, R.string.home_category_battery, colors.accent)
        HomeCategory.Calendar -> Triple(Glyph.Calendar, R.string.home_category_calendar, colors.lavender)
        HomeCategory.Music -> Triple(Glyph.Music, R.string.home_category_music, colors.lavender)
        HomeCategory.Photo -> Triple(Glyph.Photo, R.string.home_category_photo, colors.blue)
        HomeCategory.Notes -> Triple(Glyph.Notes, R.string.home_category_notes, colors.accent)
        HomeCategory.More -> Triple(Glyph.More, R.string.home_category_more, colors.textSecondary)
    }
    val reduce = LocalReduceMotion.current
    val fill by animateColorAsState(tone.copy(alpha = if (selected) 0.28f else 0.13f), if (reduce) snap() else tween(180), label = "catFill")
    val shape = RoundedCornerShape(17.dp)
    Column(
        modifier.heightIn(min = GlassySize.MinTouchTarget).pressable(onClick = onClick).semantics { this.selected = selected },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            Modifier.size(56.dp).clip(shape).background(colors.card).background(fill)
                .border(if (selected) 1.5.dp else 1.dp, if (selected) tone else colors.cardBorder, shape),
            contentAlignment = Alignment.Center,
        ) { GlyphIcon(glyph, tone, size = 26.dp) }
        Text(
            stringResource(labelRes), color = if (selected) colors.textPrimary else colors.textSecondary,
            fontSize = 12.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis,
        )
    }
}

/** Material tile; every tile has the same shape and size. */
@Composable
internal fun MaterialTile(material: GlassMaterial, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val label = stringResource(materialLabel(material))
    val shape = RoundedCornerShape(18.dp)
    Column(
        modifier.width(MATERIAL_TILE_WIDTH).pressable(onClick = onClick).semantics { this.selected = selected },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(Modifier.size(MATERIAL_TILE_WIDTH, 72.dp).clip(shape)) {
            MaterialSwatch(material, Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().border(if (selected) 2.dp else 1.dp, if (selected) colors.accent else colors.cardBorder, shape))
        }
        Text(
            label, Modifier.fillMaxWidth(), color = if (selected) colors.accent else colors.textSecondary, fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, textAlign = TextAlign.Center, maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private val MATERIAL_TILE_WIDTH: Dp = 96.dp

@Composable
internal fun resultsCount(count: Int): String = pluralStringResource(R.plurals.home_results_count, count, count)
