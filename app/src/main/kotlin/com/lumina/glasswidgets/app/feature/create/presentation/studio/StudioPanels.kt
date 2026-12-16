@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.lumina.glasswidgets.app.feature.create.presentation.studio

import com.lumina.glasswidgets.app.core.ads.AdTag
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.core.ads.rememberMaterialGate
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.art.MaterialSwatch
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.design.DateStyle
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.fitLayoutToSize
import com.lumina.glasswidgets.app.core.model.design.TapAction
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.TextFont
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.GlassPresets
import com.lumina.glasswidgets.app.domain.design.parseHex
import com.lumina.glasswidgets.app.domain.design.toHex
import com.lumina.glasswidgets.app.feature.create.presentation.components.ChoicePill
import com.lumina.glasswidgets.app.feature.create.presentation.components.GlassCard
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.SectionLabel
import com.lumina.glasswidgets.app.feature.create.presentation.fusion.FusionActions
import com.lumina.glasswidgets.app.feature.create.presentation.fusion.FusionLayers
import com.lumina.glasswidgets.app.feature.create.presentation.labelRes
import kotlin.math.roundToInt

/** Applies [transform]; a non-null group collapses a drag into one undo step. */
internal typealias Edit = (group: String?, transform: (WidgetDesign) -> WidgetDesign) -> Unit

internal enum class StudioTab(val labelRes: Int) {
    Glass(R.string.studio_tab_glass), Colour(R.string.studio_tab_colour), Text(R.string.studio_tab_text),
    Shape(R.string.studio_tab_shape), Effects(R.string.studio_tab_effects), Layers(R.string.studio_tab_layers),
    Data(R.string.studio_tab_data), Action(R.string.studio_tab_action);

    companion object {
        /** Only tabs whose controls change this category's installed widget. */
        fun of(kind: DesignKind): List<StudioTab> = if (kind == DesignKind.ANALOG_CLOCK) entries - Text else entries
    }
}

@Composable
internal fun StudioPanel(tab: StudioTab, d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost = StudioHost.None) {
    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when (tab) {
            StudioTab.Glass -> GlassPanel(d, edit)
            StudioTab.Colour -> ColourPanel(d, edit)
            StudioTab.Text -> TextPanel(d, edit, endGroup)
            StudioTab.Shape -> ShapePanel(d, edit, endGroup)
            StudioTab.Effects -> EffectsPanel(d, edit, endGroup)
            StudioTab.Layers -> {
                if (d.kind == DesignKind.FUSION) FusionLayers(d, edit, endGroup, host)
                LayersPanel(d, edit)
            }
            StudioTab.Data -> if (d.kind == DesignKind.DIGITAL_CLOCK) DataPanel(d, edit) else CategoryDataPanel(d, edit, endGroup, host)
            StudioTab.Action -> if (d.kind == DesignKind.FUSION) FusionActions(d, edit) else ActionPanel(d, edit)
        }
    }
}

@Composable
private fun GlassPanel(d: WidgetDesign, edit: Edit) {
    Note(stringResource(R.string.studio_glass_note))
    val gate = rememberMaterialGate()
    FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        GlassMaterial.entries.forEach { m ->
            val label = stringResource(materialLabel(m))
            GlassCard(Modifier.width(96.dp), onClick = {
                if (d.glass.material != m) gate(m) { edit(null) { it.copy(glass = GlassPresets.apply(it.glass, m)) } }
            }, selected = d.glass.material == m, corner = 16.dp) {
                Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box {
                        MaterialSwatch(m, Modifier.size(56.dp))
                        AdTag(m)
                    }
                    Text(label, color = homeColors().textPrimary, fontSize = 12.sp, maxLines = 1)
                }
            }
        }
    }
}

private enum class ColourTarget(val labelRes: Int) {
    Tint(R.string.studio_col_tint), End(R.string.studio_col_end), Border(R.string.studio_col_border), Text(R.string.studio_col_text),
}

internal val Swatches = listOf(
    0xFF83B9FF, 0xFF9BEBD9, 0xFFB5A7F5, 0xFFF5A3BE, 0xFFF5D68D, 0xFFFFFFFF, 0xFFDCE6F5, 0xFF1B2230, 0xFF0B1220, 0xFF2A2214, 0xFFFF7B8B, 0xFF66E8B5,
).map { it.toInt() }

@Composable
private fun ColourPanel(d: WidgetDesign, edit: Edit) {
    var target by rememberSaveable { mutableStateOf(ColourTarget.Tint) }
    val current = when (target) {
        ColourTarget.Tint -> d.glass.tintArgb
        ColourTarget.End -> d.glass.gradientEndArgb
        ColourTarget.Border -> d.glass.borderArgb
        ColourTarget.Text -> d.text.colorArgb
    }
    fun set(argb: Int) = edit("colour-$target") {
        when (target) {
            ColourTarget.Tint -> it.copy(glass = it.glass.copy(tintArgb = argb))
            ColourTarget.End -> it.copy(glass = it.glass.copy(gradientEndArgb = argb))
            ColourTarget.Border -> it.copy(glass = it.glass.copy(borderArgb = argb))
            ColourTarget.Text -> it.copy(text = it.text.copy(colorArgb = argb))
        }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ColourTarget.entries.forEach { ChoicePill(stringResource(it.labelRes), target == it, { target = it }) }
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Swatches.forEach { argb ->
            val hex = toHex(argb)
            Box(
                Modifier.size(48.dp).pressable(onClick = { set(argb) }).semantics { contentDescription = hex; stateDescription = if (argb == current) "selected" else "" },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(Color(argb))
                        .border(if (argb == current) 3.dp else 1.dp, if (argb == current) homeColors().accent else homeColors().cardBorder, CircleShape),
                )
            }
        }
    }
    HexField(current, ::set)
    if (target == ColourTarget.Text) {
        val ratio = contrast(Color(d.text.colorArgb), Color(d.glass.tintArgb))
        Note(stringResource(if (ratio < 3f) R.string.studio_contrast_low else R.string.studio_contrast_ok))
    }
}

@Composable
internal fun HexField(current: Int, onValid: (Int) -> Unit) {
    var text by remember(current) { mutableStateOf(toHex(current)) }
    val parsed = parseHex(text)
    OutlinedTextField(
        value = text,
        onValueChange = { new ->
            text = new.take(9)
            parseHex(new)?.let { onValid(it or (0xFF shl 24)) }
        },
        label = { Text(stringResource(R.string.studio_hex_label)) },
        supportingText = { Text(stringResource(if (parsed == null) R.string.studio_hex_invalid else R.string.studio_hex_hint)) },
        isError = parsed == null,
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun contrast(a: Color, b: Color): Float {
    val l1 = a.luminance(); val l2 = b.luminance()
    return (maxOf(l1, l2) + 0.05f) / (minOf(l1, l2) + 0.05f)
}

@Composable
private fun TextPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit) {
    SliderRow(R.string.studio_text_size, d.text.sizeSp.toFloat(), DesignRules.TEXT_SP.first.toFloat()..DesignRules.TEXT_SP.last.toFloat(), "${d.text.sizeSp} sp", endGroup) { v ->
        edit("textSize") { it.copy(text = it.text.copy(sizeSp = v.roundToInt())) }
    }
    SliderRow(R.string.studio_text_opacity, d.text.opacity, DesignRules.TEXT_OPACITY, pct(d.text.opacity), endGroup) { v ->
        edit("textOpacity") { it.copy(text = it.text.copy(opacity = v)) }
    }
    if (d.kind == DesignKind.APP_SHORTCUTS) { Note(stringResource(R.string.studio_text_shortcuts_note)); return }
    SectionLabel(stringResource(R.string.studio_font))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextFont.entries.forEach { f -> ChoicePill(stringResource(f.labelRes), d.text.font == f, { edit(null) { it.copy(text = it.text.copy(font = f)) } }) }
    }
    SectionLabel(stringResource(R.string.studio_align))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TextAlignment.entries.forEach { a ->
            ChoicePill(stringResource(a.labelRes), d.text.align == a, { edit(null) { it.copy(text = it.text.copy(align = a)) } })
        }
    }
    Note(stringResource(R.string.studio_text_note))
}

private val TextAlignment.labelRes: Int
    get() = when (this) {
        TextAlignment.START -> R.string.studio_align_start
        TextAlignment.CENTER -> R.string.studio_align_center
        TextAlignment.END -> R.string.studio_align_end
    }

@Composable
private fun ShapePanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit) {
    SectionLabel(stringResource(R.string.studio_size))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        d.kind.sizes.forEach { s -> ChoicePill(s.label, d.size == s, { edit(null) { it.copy(size = s).fitLayoutToSize() } }) }
    }
    SliderRow(R.string.studio_radius, d.glass.cornerRadiusDp.toFloat(), 0f..40f, "${d.glass.cornerRadiusDp} dp", endGroup) { v ->
        edit("radius") { it.copy(glass = it.glass.copy(cornerRadiusDp = v.roundToInt())) }
    }
    SliderRow(R.string.studio_transparency, d.glass.backgroundOpacity, DesignRules.OPACITY, pct(d.glass.backgroundOpacity), endGroup) { v ->
        edit("bgOpacity") { it.copy(glass = it.glass.copy(backgroundOpacity = v)) }
    }
    SliderRow(R.string.studio_border_width, d.glass.borderWidthDp, DesignRules.BORDER_DP, "%.1f dp".format(d.glass.borderWidthDp), endGroup) { v ->
        edit("borderWidth") { it.copy(glass = it.glass.copy(borderWidthDp = (v * 4).roundToInt() / 4f)) }
    }
    SliderRow(R.string.studio_border_opacity, d.glass.borderOpacity, DesignRules.OPACITY, pct(d.glass.borderOpacity), endGroup) { v ->
        edit("borderOpacity") { it.copy(glass = it.glass.copy(borderOpacity = v)) }
    }
    Note(stringResource(R.string.studio_size_note))
}

@Composable
private fun EffectsPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit) {
    SliderRow(R.string.studio_highlight, d.glass.highlight, DesignRules.OPACITY, pct(d.glass.highlight), endGroup) { v ->
        edit("highlight") { it.copy(glass = it.glass.copy(highlight = v)) }
    }
    SliderRow(R.string.studio_reflection, d.glass.reflection, DesignRules.OPACITY, pct(d.glass.reflection), endGroup) { v ->
        edit("reflection") { it.copy(glass = it.glass.copy(reflection = v)) }
    }
    Note(stringResource(R.string.studio_effects_note))
}

@Composable
private fun LayersPanel(d: WidgetDesign, edit: Edit) {
    val preset = GlassPresets.of(d.glass.material, d.glass.cornerRadiusDp)
    Note(stringResource(R.string.studio_layers_note))
    if (d.kind == DesignKind.DIGITAL_CLOCK) {
        LayerRow(R.string.studio_layer_date, d.clock.showDate, true) { on -> edit(null) { it.copy(clock = it.clock.copy(showDate = on)) } }
        LayerRow(R.string.studio_layer_time, true, false) {}
    }
    LayerRow(R.string.studio_layer_highlight, d.glass.highlight > 0f, true) { on ->
        edit(null) { it.copy(glass = it.glass.copy(highlight = if (on) preset.highlight.takeIf { v -> v > 0f } ?: 0.4f else 0f)) }
    }
    LayerRow(R.string.studio_layer_reflection, d.glass.reflection > 0f, true) { on ->
        edit(null) { it.copy(glass = it.glass.copy(reflection = if (on) preset.reflection.takeIf { v -> v > 0f } ?: 0.4f else 0f)) }
    }
    LayerRow(R.string.studio_layer_border, d.glass.borderWidthDp > 0f, true) { on ->
        edit(null) { it.copy(glass = it.glass.copy(borderWidthDp = if (on) preset.borderWidthDp.takeIf { v -> v > 0f } ?: 1f else 0f)) }
    }
    LayerRow(R.string.studio_layer_background, true, false) {}
}

@Composable
private fun LayerRow(label: Int, visible: Boolean, editable: Boolean, onChange: (Boolean) -> Unit) {
    val colors = homeColors()
    val name = stringResource(label)
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(name, color = colors.textPrimary, fontWeight = FontWeight.Medium)
            if (!editable) Text(stringResource(R.string.studio_layer_locked), color = colors.textSecondary, fontSize = 12.sp)
        }
        Switch(visible, onChange, enabled = editable, modifier = Modifier.semantics { contentDescription = name })
    }
}

@Composable
internal fun DataPanel(d: WidgetDesign, edit: Edit) {
    val c = d.clock
    ToggleRow(R.string.studio_follow_system, c.followSystemFormat) { v -> edit(null) { it.copy(clock = it.clock.copy(followSystemFormat = v)) } }
    ToggleRow(R.string.studio_24h, c.use24h, enabled = !c.followSystemFormat) { v -> edit(null) { it.copy(clock = it.clock.copy(use24h = v)) } }
    ToggleRow(R.string.studio_ampm, c.showAmPm, enabled = c.followSystemFormat || !c.use24h) { v -> edit(null) { it.copy(clock = it.clock.copy(showAmPm = v)) } }
    ToggleRow(R.string.studio_layer_date, c.showDate) { v -> edit(null) { it.copy(clock = it.clock.copy(showDate = v)) } }
    SectionLabel(stringResource(R.string.studio_date_style))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        DateStyle.entries.forEach { s ->
            ChoicePill(sampleDate(s), c.dateStyle == s, { edit(null) { it.copy(clock = it.clock.copy(dateStyle = s)) } }, enabled = c.showDate)
        }
    }
    SectionLabel(stringResource(R.string.studio_timezone))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoicePill(stringResource(R.string.studio_tz_device), c.timeZoneId == null, { edit(null) { it.copy(clock = it.clock.copy(timeZoneId = null)) } })
        Zones.forEach { z ->
            ChoicePill(z.substringAfter('/').replace('_', ' '), c.timeZoneId == z, { edit(null) { it.copy(clock = it.clock.copy(timeZoneId = z)) } })
        }
    }
    Note(stringResource(R.string.studio_data_note))
}

private val Zones = listOf("UTC", "Europe/London", "America/New_York", "Asia/Dubai", "Asia/Karachi", "Asia/Tokyo", "Australia/Sydney")

private fun sampleDate(s: DateStyle): String =
    java.time.ZonedDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern(s.pattern, java.util.Locale.getDefault()))

@Composable
internal fun ToggleRow(label: Int, value: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) = LayerRow2(label, value, enabled, onChange)

@Composable
private fun LayerRow2(label: Int, value: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    val name = stringResource(label)
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f), color = homeColors().textPrimary, fontWeight = FontWeight.Medium)
        Switch(value, onChange, enabled = enabled, modifier = Modifier.semantics { contentDescription = name })
    }
}

@Composable
private fun ActionPanel(d: WidgetDesign, edit: Edit) {
    Note(stringResource(R.string.studio_action_note))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoicePill(stringResource(R.string.studio_tap_open), d.tap == TapAction.OPEN_GLASSY, { edit(null) { it.copy(tap = TapAction.OPEN_GLASSY) } })
        ChoicePill(stringResource(R.string.studio_tap_none), d.tap == TapAction.NONE, { edit(null) { it.copy(tap = TapAction.NONE) } })
    }
}

@Composable
internal fun SliderRow(label: Int, value: Float, range: ClosedFloatingPointRange<Float>, valueText: String, onFinished: () -> Unit, onChange: (Float) -> Unit) {
    val colors = homeColors()
    val name = stringResource(label)
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(name, color = colors.textPrimary, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
            Text(valueText, color = colors.textSecondary)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range,
            onValueChangeFinished = onFinished,
            modifier = Modifier.heightIn(min = 48.dp).semantics { contentDescription = name; stateDescription = valueText },
        )
    }
}

internal fun pct(v: Float) = "${(v * 100).roundToInt()}%"
