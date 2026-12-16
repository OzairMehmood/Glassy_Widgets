package com.lumina.glasswidgets.app.core.designsystem.glass

import com.lumina.glasswidgets.app.core.ads.AdTag
import com.lumina.glasswidgets.app.core.ads.rememberMaterialGate
import androidx.compose.ui.semantics.clearAndSetSemantics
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
import com.lumina.glasswidgets.app.core.designsystem.glass.art.TemplatePreview
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.domain.catalog.SortOrder

/**
 * Search field plus the advanced-filter button. The field owns its text state; the query is pushed back
 * only while the field is not focused, so typing is never overwritten by a lagging state update.
 */
@Composable
internal fun ExploreSearchBar(
    query: String,
    activeFilters: Int,
    onQueryChange: (String) -> Unit,
    onFilterClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    hint: String = stringResource(R.string.explore_search_hint),
    description: String = stringResource(R.string.explore_search_cd),
) {
    val colors = homeColors()
    val state: TextFieldState = rememberTextFieldState(query)
    var focused by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { snapshotFlow { state.text.toString() }.collect(onQueryChange) }
    LaunchedEffect(query) { if (!focused && state.text.toString() != query) state.setTextAndPlaceCursorAtEnd(query) }
    val focus: FocusManager = LocalFocusManager.current
    val shape = RoundedCornerShape(16.dp)
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(
            Modifier.weight(1f).heightIn(min = 52.dp).clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape).padding(start = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlyphIcon(Glyph.Search, colors.textSecondary, size = 22.dp)
            val searchCd = description
            BasicTextField(
                state = state,
                modifier = Modifier.weight(1f).padding(horizontal = 10.dp, vertical = 12.dp)
                    .onFocusChanged { focused = it.isFocused }.semantics { contentDescription = searchCd },
                textStyle = TextStyle(color = colors.textPrimary, fontSize = 15.sp),
                cursorBrush = SolidColor(colors.accent),
                lineLimits = TextFieldLineLimits.SingleLine,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = KeyboardActionHandler { focus.clearFocus() },
                decorator = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (state.text.isEmpty()) Text(hint, color = colors.textSecondary, fontSize = 15.sp, maxLines = 1)
                        inner()
                    }
                },
            )
            if (query.isNotEmpty() || state.text.isNotEmpty()) {
                val clearCd = stringResource(R.string.explore_clear_search_cd)
                Box(
                    Modifier.size(GlassySize.MinTouchTarget).pressable(onClick = { state.setTextAndPlaceCursorAtEnd("") }).semantics { contentDescription = clearCd },
                    contentAlignment = Alignment.Center,
                ) { GlyphIcon(Glyph.Close, colors.textSecondary, size = 20.dp) }
            }
        }
        if (onFilterClick != null) {
            val filterCd = if (activeFilters > 0) stringResource(R.string.explore_filter_active_cd, activeFilters) else stringResource(R.string.explore_filter_cd)
            Box(
                Modifier.size(52.dp).clip(shape).background(colors.accent.copy(alpha = 0.14f)).border(1.dp, colors.accent.copy(alpha = 0.5f), shape)
                    .pressable(onClick = onFilterClick).semantics { contentDescription = filterCd },
                contentAlignment = Alignment.Center,
            ) {
                GlyphIcon(Glyph.Filter, colors.accent, size = 24.dp)
                if (activeFilters > 0) {
                    Box(
                        Modifier.align(Alignment.TopEnd).offset(4.dp, (-4).dp).size(20.dp).clip(CircleShape).background(colors.accent),
                        contentAlignment = Alignment.Center,
                    ) { Text(activeFilters.toString(), color = GlassyPalette.Background, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

/** Pill with a 48dp touch target around a 40dp visual; selected = mint tint, thin mint border. */
@Composable
internal fun GlassChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, trailingClose: Boolean = false, description: String? = null) {
    val colors = homeColors()
    val reduce = LocalReduceMotion.current
    val spec = if (reduce) snap<Color>() else tween(180)
    val fill by animateColorAsState(if (selected) colors.accent.copy(alpha = 0.16f) else colors.card, spec, label = "chipFill")
    val line by animateColorAsState(if (selected) colors.accent else colors.cardBorder, spec, label = "chipLine")
    val shape = RoundedCornerShape(50)
    Box(
        modifier.heightIn(min = GlassySize.MinTouchTarget).pressable(onClick = onClick)
            .semantics { this.selected = selected; if (description != null) contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Row(
            Modifier.heightIn(min = 40.dp).clip(shape).background(fill).border(1.dp, line, shape).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                label, color = if (selected) colors.accent else colors.textSecondary, fontSize = 14.sp,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, maxLines = 1,
            )
            if (trailingClose) GlyphIcon(Glyph.Close, colors.accent, size = 14.dp)
        }
    }
}

@Composable
internal fun CategoryChips(categories: List<WidgetCategory>, selected: WidgetCategory?, onSelect: (WidgetCategory?) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item(key = "all") { GlassChip(stringResource(R.string.explore_category_all), selected == null, { onSelect(null) }) }
        items(categories, key = { it.name }) { c -> GlassChip(categoryName(c), selected == c, { onSelect(c) }) }
    }
}

/** Gallery card: preview with heart, then name, category · size and material. */
@Composable
internal fun ExploreCard(
    template: CatalogTemplate,
    favourite: Boolean,
    onFavourite: () -> Unit,
    onOpen: () -> Unit,
    modifier: Modifier = Modifier,
    note: String? = null,
) {
    val colors = homeColors()
    val shape = RoundedCornerShape(20.dp)
    val meta = categoryName(template.category) + " · " + sizeLabel(template.size)
    val material = stringResource(materialLabel(template.material))
    val cd = stringResource(R.string.explore_card_cd, template.name, meta, material).let { if (note != null) "$it, $note" else it }
    val gate = rememberMaterialGate()
    Column(
        modifier.clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
            .pressable(onClick = { gate(template.material, onOpen) }).semantics { contentDescription = cd }.padding(9.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            TemplatePreview(template, Modifier.fillMaxWidth())
            AdTag(template.material, Modifier.align(Alignment.TopStart))
            FavouriteButton(template.name, favourite, onFavourite, Modifier.align(Alignment.TopEnd))
        }
        Column(Modifier.padding(horizontal = 3.dp).clearAndSetSemantics { }, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(template.name, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Text(meta, color = colors.textSecondary, fontSize = 12.sp)
            Text(material, color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            if (note != null) Text(note, color = colors.textSecondary, fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)
        }
    }
}
