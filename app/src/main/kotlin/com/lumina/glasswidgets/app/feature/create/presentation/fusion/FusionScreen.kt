@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.lumina.glasswidgets.app.feature.create.presentation.fusion

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.FusionComponent
import com.lumina.glasswidgets.app.core.model.design.FusionLayout
import com.lumina.glasswidgets.app.core.model.design.FusionSpec
import com.lumina.glasswidgets.app.core.model.design.FusionTap
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.domain.design.CellRect
import com.lumina.glasswidgets.app.domain.design.FusionProblem
import com.lumina.glasswidgets.app.domain.design.FusionRules
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.presentation.ConfigRoute
import com.lumina.glasswidgets.app.feature.create.presentation.components.ChoicePill
import com.lumina.glasswidgets.app.feature.create.presentation.components.GlassCard
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.SecondaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SectionLabel
import com.lumina.glasswidgets.app.feature.create.presentation.studio.CategoryDataPanel
import com.lumina.glasswidgets.app.feature.create.presentation.studio.ColourRow
import com.lumina.glasswidgets.app.feature.create.presentation.studio.DataPanel
import com.lumina.glasswidgets.app.feature.create.presentation.studio.Edit
import com.lumina.glasswidgets.app.feature.create.presentation.studio.SliderRow
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioHost
import com.lumina.glasswidgets.app.feature.create.presentation.studio.ToggleRow
import com.lumina.glasswidgets.app.feature.create.presentation.studio.pct
import com.lumina.glasswidgets.app.widget.render.titleRes
import kotlin.math.roundToInt

/** Screen 28. */
@Composable
internal fun FusionConfigRoute(designId: String, reduceMotion: Boolean, nav: CreateNavigator) =
    ConfigRoute(designId, R.string.fusion_header, R.string.fusion_heading, R.string.fusion_intro, R.string.fusion_continue, reduceMotion, nav) { d, edit, endGroup, host ->
        FusionSection(d, edit, endGroup, host)
    }

/** Shared by Fusion Studio and the Glass Studio Data tab. */
@Composable
internal fun FusionSection(d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    val f = d.fusion
    fun set(group: String?, change: (FusionSpec) -> FusionSpec) = edit(group) { it.with(change(it.fusion)) }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Problems(d)
        SectionLabel(stringResource(R.string.fusion_section_layout))
        Pills {
            FusionLayout.entries.filter { FusionRules.capacity(d.size, it) > 0 }.forEach { l ->
                ChoicePill(stringResource(l.titleRes), f.layout == l, { set(null) { it.copy(layout = l) } }, enabled = FusionRules.capacity(d.size, l) >= f.components.size)
            }
        }
        // Says why a layout is greyed out; the user decides what to remove.
        FusionLayout.entries.filter { FusionRules.capacity(d.size, it) in 1 until f.components.size }.forEach {
            Note(stringResource(R.string.fusion_layout_capacity, stringResource(it.titleRes), FusionRules.capacity(d.size, it)))
        }

        SectionLabel(stringResource(R.string.fusion_section_components))
        Components(d, edit, endGroup, host)

        SectionLabel(stringResource(R.string.fusion_section_style))
        SliderRow(R.string.fusion_spacing, f.spacingDp.toFloat(), 0f..16f, "${f.spacingDp} dp", endGroup) { v -> set("fspace") { it.copy(spacingDp = v.roundToInt()) } }
        SliderRow(R.string.fusion_padding, f.paddingDp.toFloat(), 0f..16f, "${f.paddingDp} dp", endGroup) { v -> set("fpad") { it.copy(paddingDp = v.roundToInt()) } }
        Dividers(f, endGroup, ::set)
        ToggleRow(R.string.fusion_accent, f.accentArgb != null) { on -> set(null) { it.copy(accentArgb = if (on) 0xFF9BEBD9.toInt() else null) } }
        f.accentArgb?.let { c -> ColourRow(R.string.fusion_accent, c, "facc") { v -> set("facc") { it.copy(accentArgb = v) } } }
        Note(stringResource(R.string.fusion_accent_note))
        Note(stringResource(R.string.fusion_glass_note))
    }
}

@Composable
private fun Problems(d: WidgetDesign) = FusionRules.problems(d).forEach {
    val text = when (it) {
        FusionProblem.TOO_FEW -> R.string.fusion_problem_few
        FusionProblem.TOO_MANY -> R.string.fusion_problem_many
        FusionProblem.LAYOUT_UNAVAILABLE -> R.string.fusion_problem_layout
        FusionProblem.UNSUPPORTED -> R.string.fusion_problem_unsupported
    }
    Note(stringResource(text), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
}

@Composable
private fun Dividers(f: FusionSpec, endGroup: () -> Unit, set: (String?, (FusionSpec) -> FusionSpec) -> Unit) {
    ToggleRow(R.string.fusion_dividers, f.dividers) { v -> set(null) { it.copy(dividers = v) } }
    if (f.dividers) {
        ColourRow(R.string.fusion_divider_colour, f.dividerArgb, "fdiv") { c -> set("fdivc") { it.copy(dividerArgb = c) } }
        SliderRow(R.string.fusion_divider_opacity, f.dividerOpacity, 0f..1f, pct(f.dividerOpacity), endGroup) { v -> set("fdivo") { it.copy(dividerOpacity = v) } }
    }
}

/** Ordered list with reorder, remove and per-component settings; then "add". */
@Composable
private fun Components(d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    val f = d.fusion
    val cells = FusionRules.cells(f, d.size, d.size.widthDp, d.size.heightDp)
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    var adding by rememberSaveable { mutableStateOf(false) }
    f.components.forEachIndexed { i, c ->
        key(c.id) {
            val name = stringResource(c.kind.nameRes)
            GlassCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(name, color = homeColors().textPrimary, fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.fusion_position, i + 1, f.components.size), color = homeColors().textSecondary)
                    Pills {
                        Action(R.string.fusion_configure, name, selected = open == c.id) { open = if (open == c.id) null else c.id }
                        Action(R.string.fusion_up, name, enabled = i > 0) { edit(null) { FusionRules.move(it, c.id, -1) } }
                        Action(R.string.fusion_down, name, enabled = i < f.components.lastIndex) { edit(null) { FusionRules.move(it, c.id, 1) } }
                        Action(R.string.fusion_remove, name) { edit(null) { FusionRules.remove(it, c.id) } }
                    }
                    if (open == c.id) Settings(d, c, cells.getOrNull(i), edit, endGroup, host)
                }
            }
        }
    }
    val max = FusionRules.maxComponents(d.size)
    if (f.components.size >= max) {
        Note(stringResource(R.string.fusion_size_holds, max))
    } else {
        SecondaryButton(stringResource(R.string.fusion_add), { adding = !adding })
        if (adding) Kinds(null) { k -> edit(null) { FusionRules.add(it, k) }; adding = false }
    }
}

@Composable
private fun Settings(d: WidgetDesign, c: FusionComponent, cell: CellRect?, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    val child = FusionRules.editable(d, c, cell)
    val childEdit: Edit = { group, change -> edit(group?.let { "${c.id}-$it" }) { FusionRules.edit(it, c.id, change) } }
    fun update(group: String?, change: (FusionComponent) -> FusionComponent) = edit(group) { FusionRules.update(it, c.id, change) }
    if (c.kind == DesignKind.DIGITAL_CLOCK) {
        DataPanel(child, childEdit)
    } else {
        CategoryDataPanel(child, childEdit, endGroup, host.copy(pickPhoto = { host.pickPhotoFor(c.id) }, embedded = true))
    }
    // Shortcut labels use the text colour too, so it applies to every kind.
    ToggleRow(R.string.fusion_own_colour, c.colorArgb != null) { on -> update(null) { it.copy(colorArgb = if (on) d.text.colorArgb else null) } }
    c.colorArgb?.let { colour -> ColourRow(R.string.fusion_colour, colour, "fc") { v -> update("${c.id}-colour") { it.copy(colorArgb = v) } } }
    SectionLabel(stringResource(R.string.fusion_replace))
    Note(stringResource(R.string.fusion_replace_note))
    Kinds(c.kind) { k -> edit(null) { FusionRules.replace(it, c.id, k) } }
}

/** Layers tab: what is stacked on the card, and in which order. */
@Composable
internal fun FusionLayers(d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    Problems(d)
    Components(d, edit, endGroup, host)
    Dividers(d.fusion, endGroup) { group, change -> edit(group) { it.with(change(it.fusion)) } }
}

/** Action tab: each component has its own tap target. */
@Composable
internal fun FusionActions(d: WidgetDesign, edit: Edit) {
    Note(stringResource(R.string.studio_action_note))
    d.fusion.components.forEach { c ->
        val name = stringResource(c.kind.nameRes)
        SectionLabel(name)
        if (c.kind == DesignKind.APP_SHORTCUTS) {
            Note(stringResource(R.string.studio_shortcuts_note))
            return@forEach
        }
        val own = when (c.kind) {
            DesignKind.CALENDAR -> R.string.fusion_tap_default_calendar
            DesignKind.BATTERY -> R.string.fusion_tap_default_battery
            DesignKind.MUSIC -> R.string.fusion_tap_default_music
            else -> null
        }
        // Without a destination of its own, "default" and "open Glassy" are the same thing and are shown once.
        val shown = if (own == null && c.tap == FusionTap.DEFAULT) FusionTap.OPEN_GLASSY else c.tap
        Pills {
            listOfNotNull(own?.let { FusionTap.DEFAULT to it }, FusionTap.OPEN_GLASSY to R.string.studio_tap_open, FusionTap.NONE to R.string.studio_tap_none).forEach { (tap, label) ->
                Action(label, name, selected = shown == tap) { edit(null) { FusionRules.update(it, c.id) { x -> x.copy(tap = tap) } } }
            }
        }
    }
}

@Composable
private fun Kinds(current: DesignKind?, onPick: (DesignKind) -> Unit) = Pills {
    FusionRules.componentKinds.forEach { k -> ChoicePill(stringResource(k.nameRes), k == current, { onPick(k) }) }
}

/** A pill that TalkBack reads with the component it belongs to. */
@Composable
private fun Action(label: Int, component: String, enabled: Boolean = true, selected: Boolean = false, onClick: () -> Unit) {
    val text = stringResource(label)
    val spoken = stringResource(R.string.fusion_action_for, component, text)
    ChoicePill(text, selected, onClick, Modifier.semantics { contentDescription = spoken }, enabled)
}

@Composable
private fun Pills(content: @Composable () -> Unit) =
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
