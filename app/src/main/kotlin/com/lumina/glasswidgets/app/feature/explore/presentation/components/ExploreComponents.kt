package com.lumina.glasswidgets.app.feature.explore.presentation.components

import com.lumina.glasswidgets.app.core.designsystem.glass.GlassChip
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.FavouriteButton
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.art.TemplatePreview
import com.lumina.glasswidgets.app.core.designsystem.glass.categoryName
import com.lumina.glasswidgets.app.core.designsystem.glass.glassPanel
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.glass.sizeLabel
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.domain.catalog.SortOrder

@Composable
internal fun sortLabel(sort: SortOrder): String = stringResource(
    when (sort) {
        SortOrder.RECOMMENDED -> R.string.explore_sort_recommended
        SortOrder.NAME_ASC -> R.string.explore_sort_name_asc
        SortOrder.NAME_DESC -> R.string.explore_sort_name_desc
    },
)

@Composable
internal fun ExploreHeader(modifier: Modifier = Modifier) {
    val colors = homeColors()
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.explore_eyebrow), color = colors.accent, fontSize = 11.sp,
                fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp,
            )
            Text(
                stringResource(R.string.explore_title), Modifier.semantics { heading() },
                color = colors.textPrimary, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold,
            )
            Text(stringResource(R.string.explore_subtitle), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
        }
        // Decorative layered glass grid; no action is assigned to it.
        Box(Modifier.size(46.dp).glassPanel(14.dp, GlassyPalette.AuroraBlue, 0.14f), contentAlignment = Alignment.Center) {
            GlyphIcon(Glyph.Explore, colors.blue, size = 24.dp)
        }
    }
}

/** Removable chips for applied advanced filters, followed by "Clear all". */
@Composable
internal fun ActiveFilterChips(
    labels: List<Pair<String, () -> Unit>>,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = homeColors()
    LazyRow(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        items(labels, key = { it.first }) { (label, remove) ->
            GlassChip(label, true, remove, trailingClose = true, description = stringResource(R.string.explore_remove_filter_cd, label))
        }
        item(key = "clear") {
            Box(Modifier.heightIn(min = GlassySize.MinTouchTarget).pressable(onClick = onClearAll).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.explore_clear_all), color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
internal fun ResultsHeader(count: Int, sort: SortOrder, onSort: (SortOrder) -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    var open by rememberSaveable { mutableStateOf(false) }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            pluralStringResource(R.plurals.home_results_count, count, count), Modifier.weight(1f),
            color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold,
        )
        Box {
            Row(
                Modifier.heightIn(min = GlassySize.MinTouchTarget).pressable(onClick = { open = true }).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(R.string.explore_sort_label, sortLabel(sort)), color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("▾", color = colors.accent, fontSize = 14.sp)
            }
            DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
                SortOrder.entries.forEach { option ->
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
internal fun ExploreEmpty(onClear: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    Column(
        modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
            val tile = RoundedCornerShape(16.dp)
            Box(Modifier.align(Alignment.TopStart).offset(6.dp, 8.dp).size(56.dp).glassPanel(16.dp, GlassyPalette.AuroraBlue, 0.12f))
            Box(Modifier.align(Alignment.BottomEnd).offset((-6).dp, (-8).dp).size(56.dp).clip(tile)
                .background(Brush.linearGradient(listOf(colors.blue.copy(alpha = 0.22f), colors.card))).border(1.dp, colors.cardBorder, tile))
            GlyphIcon(Glyph.Search, colors.blue, size = 36.dp)
        }
        Text(stringResource(R.string.home_empty_title), Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(stringResource(R.string.explore_empty_message), color = colors.textSecondary, fontSize = 14.sp, textAlign = TextAlign.Center)
        val shape = RoundedCornerShape(14.dp)
        Text(
            stringResource(R.string.home_empty_clear),
            Modifier.padding(top = 8.dp).heightIn(min = GlassySize.MinTouchTarget).clip(shape).background(colors.accent.copy(alpha = 0.16f)).border(1.dp, colors.accent, shape)
                .pressable(onClick = onClear).padding(horizontal = 22.dp, vertical = 12.dp),
            color = colors.accent, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
        )
    }
}
