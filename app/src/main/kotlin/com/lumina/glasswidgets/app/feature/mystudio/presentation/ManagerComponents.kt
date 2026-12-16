package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.domain.design.DesignSort

/** Back on the left, the screen name in the middle, 48dp actions on the right. Not shown with the bottom bar: these are nested screens. */
@Composable
internal fun ManagerTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier, actions: @Composable RowScope.() -> Unit) {
    val colors = homeColors()
    val back = stringResource(R.string.mystudio_back_cd)
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(48.dp).pressable(onClick = onBack).semantics { contentDescription = back }, contentAlignment = Alignment.Center) {
            GlyphIcon(Glyph.Arrow, colors.textPrimary, Modifier.rotate(180f))
        }
        Text(title, Modifier.weight(1f).padding(horizontal = 4.dp), color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
        actions()
    }
}

@Composable
internal fun BarAction(glyph: Glyph, description: String, enabled: Boolean = true, onClick: () -> Unit) {
    val colors = homeColors()
    Box(
        Modifier.size(48.dp).let { if (enabled) it.pressable(onClick = onClick) else it }.semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) { GlyphIcon(glyph, if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.5f)) }
}

/** Heading block shared by both manager screens. */
@Composable
internal fun ManagerHeading(eyebrow: Int, heading: Int, description: Int) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(eyebrow), color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
        Text(stringResource(heading), Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 30.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(description), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
internal fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, primary: Boolean = true, enabled: Boolean = true) {
    val colors = homeColors()
    val shape = RoundedCornerShape(50)
    val base = modifier.heightIn(min = 48.dp).clip(shape)
    val look = if (primary) base.background(Brush.horizontalGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint)), alpha = if (enabled) 1f else 0.4f)
    else base.border(1.dp, colors.cardBorder, shape)
    Box(
        (if (enabled) look.pressable(onClick = onClick) else look).padding(horizontal = 20.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center,
    ) { Text(text, color = if (primary) GlassyPalette.Background else colors.accent, fontWeight = FontWeight.Bold, fontSize = 14.sp) }
}

@Composable
internal fun SearchField(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val focus = LocalFocusManager.current
    val clear = stringResource(R.string.mystudio_search_clear_cd)
    OutlinedTextField(
        value, onValueChange, modifier.fillMaxWidth(), singleLine = true,
        label = { Text(label) },
        leadingIcon = { GlyphIcon(Glyph.Search, colors.textSecondary) },
        trailingIcon = if (value.isEmpty()) null else {
            { Box(Modifier.size(48.dp).pressable { onValueChange("") }.semantics { contentDescription = clear }, contentAlignment = Alignment.Center) { GlyphIcon(Glyph.Close, colors.textSecondary, size = 20.dp) } }
        },
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focus.clearFocus() }),
    )
}

/** "All" plus one chip per category that really occurs. Chips keep Material's 48dp touch target. */
@Composable
internal fun CategoryChips(categories: List<DesignKind>, selected: DesignKind?, onSelect: (DesignKind?) -> Unit) {
    if (categories.size < 2 && selected == null) return // a single category cannot narrow anything
    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected == null, { onSelect(null) }, { Text(stringResource(R.string.mystudio_filter_all)) })
        categories.forEach { k -> FilterChip(selected == k, { onSelect(k) }, { Text(stringResource(k.nameRes)) }) }
    }
}

private val DesignSort.labelRes: Int
    get() = when (this) {
        DesignSort.RECENT -> R.string.mystudio_sort_recent
        DesignSort.OLDEST -> R.string.mystudio_sort_oldest
        DesignSort.NAME_ASC -> R.string.mystudio_sort_name_asc
        DesignSort.NAME_DESC -> R.string.mystudio_sort_name_desc
        DesignSort.CATEGORY -> R.string.mystudio_sort_category
    }

@Composable
internal fun SortMenu(current: DesignSort, options: List<DesignSort>, onSelect: (DesignSort) -> Unit) {
    val colors = homeColors()
    var open by remember { mutableStateOf(false) }
    Box {
        Box(Modifier.heightIn(min = 48.dp).pressable { open = true }.padding(horizontal = 4.dp), contentAlignment = Alignment.CenterStart) {
            Text(stringResource(R.string.mystudio_sort_label, stringResource(current.labelRes)), color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        DropdownMenu(open, { open = false }) {
            options.forEach { o ->
                DropdownMenuItem(
                    text = { Text((if (o == current) "✓ " else "") + stringResource(o.labelRes), color = colors.textPrimary) },
                    onClick = { open = false; onSelect(o) },
                )
            }
        }
    }
}

/** The first read failed. Says so and offers Retry; never shown for an empty collection. */
@Composable
internal fun LoadFailed(onRetry: () -> Unit, title: Int = R.string.mystudio_load_failed_title, body: Int = R.string.mystudio_load_failed_body) {
    val colors = homeColors()
    StudioCard(Modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(title), color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(stringResource(body), color = colors.textSecondary, fontSize = 14.sp)
            PillButton(stringResource(R.string.mystudio_retry), onRetry, primary = false)
        }
    }
}

/** Empty or no-match state: restrained Canvas art, a title, one line of explanation and up to two actions. */
@Composable
internal fun EmptyState(title: Int, body: Int?, art: @Composable () -> Unit, modifier: Modifier = Modifier, actions: @Composable () -> Unit) {
    val colors = homeColors()
    StudioCard(modifier.fillMaxWidth()) {
        Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            art()
            Text(stringResource(title), Modifier.semantics { heading() }, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
            if (body != null) Text(stringResource(body), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
            Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) { actions() }
        }
    }
}
