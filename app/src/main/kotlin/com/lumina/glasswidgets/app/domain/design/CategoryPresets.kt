package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.AnalogPreset
import com.lumina.glasswidgets.app.core.model.design.AnalogSpec
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.HandTone
import com.lumina.glasswidgets.app.core.model.design.MarkerStyle
import com.lumina.glasswidgets.app.core.model.design.NotePreset
import com.lumina.glasswidgets.app.core.model.design.NoteIcon
import com.lumina.glasswidgets.app.core.model.design.NotesSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.notes
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial

/** A named starting configuration. Brand preset names are proper nouns and are not translated. */
data class PresetOption(val id: String, val name: String, val apply: (WidgetDesign) -> WidgetDesign)

object CategoryPresets {
    private fun WidgetDesign.styled(m: GlassMaterial, text: Long) =
        copy(glass = GlassPresets.of(m, glass.cornerRadiusDp), text = this.text.copy(colorArgb = text.toInt()))

    fun of(kind: DesignKind): List<PresetOption> = when (kind) {
        DesignKind.ANALOG_CLOCK -> AnalogPreset.entries.map { p -> PresetOption(p.name, analogName(p)) { analog(it, p) } }
        DesignKind.NOTES -> NotePreset.entries.map { p -> PresetOption(p.name, noteName(p)) { note(it, p) } }
        DesignKind.FUSION -> FusionRules.presets
        else -> emptyList()
    }

    fun analog(d: WidgetDesign, p: AnalogPreset): WidgetDesign = when (p) {
        AnalogPreset.CRYSTAL_CLASSIC -> d.styled(GlassMaterial.CRYSTAL, 0xFFF4F7FC)
            .with(AnalogSpec(p, 0xFFFFFFFF.toInt(), HandTone.WHITE, HandTone.AQUA, 0xFFF5D68D.toInt(), MarkerStyle.ARABIC))
        AnalogPreset.MINIMAL_DIAL -> d.styled(GlassMaterial.FROSTED, 0xFF1B2230)
            .with(AnalogSpec(p, 0xFFFFFFFF.toInt(), HandTone.DARK, HandTone.DARK, 0xFF1B2230.toInt(), MarkerStyle.MINIMAL))
        AnalogPreset.MIDNIGHT_GLASS -> d.styled(GlassMaterial.NEON, 0xFF9BEBD9)
            .with(AnalogSpec(p, 0xFF0B1220.toInt(), HandTone.AQUA, HandTone.WHITE, 0xFF9BEBD9.toInt(), MarkerStyle.MINIMAL))
        AnalogPreset.LUXURY_ROMAN -> d.styled(GlassMaterial.LUXURY, 0xFFF5D68D)
            .with(AnalogSpec(p, 0xFF2A2214.toInt(), HandTone.GOLD, HandTone.GOLD, 0xFFF5D68D.toInt(), MarkerStyle.ROMAN))
    }

    fun note(d: WidgetDesign, p: NotePreset): WidgetDesign {
        val keep = d.notes
        val base = when (p) {
            NotePreset.FROSTED_NOTE -> d.styled(GlassMaterial.FROSTED, 0xFF1B2230)
            NotePreset.MINIMAL_MEMO -> d.styled(GlassMaterial.CRYSTAL, 0xFFF4F7FC)
            NotePreset.PASTEL_NOTE -> d.styled(GlassMaterial.PASTEL, 0xFF2A2214)
            NotePreset.MIDNIGHT_NOTE -> d.styled(GlassMaterial.SMOKED, 0xFFDCE6F5)
        }
        val icon = if (p == NotePreset.PASTEL_NOTE && keep.icon == NoteIcon.NONE) NoteIcon.HEART else keep.icon
        return base.with(NotesSpec(keep.title, keep.body, keep.paddingDp, icon))
    }

    private fun analogName(p: AnalogPreset) = when (p) {
        AnalogPreset.CRYSTAL_CLASSIC -> "Crystal Classic"; AnalogPreset.MINIMAL_DIAL -> "Minimal Dial"
        AnalogPreset.MIDNIGHT_GLASS -> "Midnight Glass"; AnalogPreset.LUXURY_ROMAN -> "Luxury Roman"
    }
    private fun noteName(p: NotePreset) = when (p) {
        NotePreset.FROSTED_NOTE -> "Frosted Note"; NotePreset.MINIMAL_MEMO -> "Minimal Memo"
        NotePreset.PASTEL_NOTE -> "Pastel Note"; NotePreset.MIDNIGHT_NOTE -> "Midnight Note"
    }
}
