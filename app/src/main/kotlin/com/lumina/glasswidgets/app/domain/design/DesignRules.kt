package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.ClockSpec
import com.lumina.glasswidgets.app.core.model.design.DateStyle
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.GlassSpec
import com.lumina.glasswidgets.app.core.model.design.fitLayoutToSize
import com.lumina.glasswidgets.app.core.model.design.TapAction
import com.lumina.glasswidgets.app.core.model.design.TextSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import java.util.UUID

const val MAX_NAME_LENGTH = 40

/** Distinct, validated parameter sets per material (not renamed copies of one preset). */
object GlassPresets {
    fun of(m: GlassMaterial, radiusDp: Int = 24): GlassSpec = when (m) {
        GlassMaterial.LIQUID -> g(m, 0xFF83B9FF, 0xFF9BEBD9, 0xFFFFFFFF, 0.34f, radiusDp, 1.0f, 0.55f, 0.55f, 0.45f)
        GlassMaterial.FROSTED -> g(m, 0xFFDCE6F5, 0xFFB8C7DE, 0xFFFFFFFF, 0.55f, radiusDp, 0.5f, 0.35f, 0.25f, 0.10f)
        GlassMaterial.SMOKED -> g(m, 0xFF1B2230, 0xFF0A0E16, 0xFF83B9FF, 0.72f, radiusDp, 0.5f, 0.25f, 0.12f, 0.08f)
        GlassMaterial.CRYSTAL -> g(m, 0xFFFFFFFF, 0xFFB5E0FF, 0xFFFFFFFF, 0.14f, radiusDp, 1.5f, 0.85f, 0.70f, 0.60f)
        GlassMaterial.HOLOGRAPHIC -> g(m, 0xFFB5A7F5, 0xFF9BEBD9, 0xFFF5D68D, 0.40f, radiusDp, 1.0f, 0.60f, 0.45f, 0.70f)
        GlassMaterial.NEON -> g(m, 0xFF0B1220, 0xFF1A0F3A, 0xFF9BEBD9, 0.82f, radiusDp, 2.0f, 0.95f, 0.15f, 0.20f)
        GlassMaterial.PASTEL -> g(m, 0xFFFFD6E8, 0xFFD6E8FF, 0xFFFFFFFF, 0.60f, radiusDp, 0.75f, 0.50f, 0.30f, 0.20f)
        GlassMaterial.LUXURY -> g(m, 0xFF2A2214, 0xFF0F0C06, 0xFFF5D68D, 0.78f, radiusDp, 1.0f, 0.80f, 0.25f, 0.35f)
    }

    private fun g(
        m: GlassMaterial, tint: Long, end: Long, border: Long, bg: Float, r: Int,
        bw: Float, bo: Float, hi: Float, re: Float,
    ) = GlassSpec(m, tint.toInt(), end.toInt(), border.toInt(), bg, r, bw, bo, hi, re)

    /** Applies a preset but keeps the user's corner radius; content/typography are untouched. */
    fun apply(current: GlassSpec, m: GlassMaterial): GlassSpec = of(m, current.cornerRadiusDp)
}

object DesignDefaults {
    private fun nameOf(kind: DesignKind) = when (kind) {
        DesignKind.DIGITAL_CLOCK -> "My clock"
        DesignKind.ANALOG_CLOCK -> "My analog clock"
        DesignKind.BATTERY -> "My battery"
        DesignKind.CALENDAR -> "My calendar"
        DesignKind.PHOTO -> "My photo"
        DesignKind.NOTES -> "My note"
        DesignKind.COUNTDOWN -> "My countdown"
        DesignKind.APP_SHORTCUTS -> "My shortcuts"
        DesignKind.WEATHER -> "My weather"
        DesignKind.MUSIC -> "My music"
        DesignKind.FUSION -> "My fusion"
        else -> "My widget"
    }

    fun blank(kind: DesignKind, size: DesignSize, now: Long, id: String = UUID.randomUUID().toString()) =
        WidgetDesign(
            id = id,
            name = nameOf(kind),
            kind = kind,
            size = size,
            glass = GlassPresets.of(GlassMaterial.LIQUID),
            text = TextSpec(sizeSp = if (size.rows == 1) 28 else 44, colorArgb = 0xFFF4F7FC.toInt(), opacity = 1f),
            clock = ClockSpec(true, false, false, true, DateStyle.WEEKDAY_DAY_MONTH, null),
            tap = TapAction.OPEN_GLASSY,
            createdAt = now,
            updatedAt = now,
        ).fitLayoutToSize()
            // Never empty: a new Fusion starts with two components that need no setup.
            .let { if (kind == DesignKind.FUSION) FusionRules.compose(it, DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY) else it }
}

object DesignRules {
    val OPACITY = 0f..1f
    val RADIUS_DP = 0..40
    val BORDER_DP = 0f..4f
    val TEXT_SP = 12..72
    val TEXT_OPACITY = 0.3f..1f

    /** Empty list = valid. Messages are developer-facing; UI maps them to resources later. */
    fun validate(d: WidgetDesign): List<String> = buildList {
        if (d.id.isBlank()) add("id blank")
        if (d.name.isBlank() || d.name.length > MAX_NAME_LENGTH) add("name must be 1..$MAX_NAME_LENGTH chars")
        if (!d.kind.supported) add("kind ${d.kind} is not supported yet")
        if (d.size !in d.kind.sizes) add("size ${d.size} unsupported for ${d.kind}")
        val g = d.glass
        if (g.backgroundOpacity !in OPACITY) add("backgroundOpacity")
        if (g.borderOpacity !in OPACITY) add("borderOpacity")
        if (g.highlight !in OPACITY) add("highlight")
        if (g.reflection !in OPACITY) add("reflection")
        if (g.cornerRadiusDp !in RADIUS_DP) add("cornerRadius")
        if (g.borderWidthDp !in BORDER_DP) add("borderWidth")
        if (d.text.sizeSp !in TEXT_SP) add("text size")
        if (d.text.opacity !in TEXT_OPACITY) add("text opacity")
        if (d.kind == DesignKind.FUSION) FusionRules.problems(d).forEach { add("fusion ${it.name}") }
    }

    fun nameError(name: String): Boolean = name.isBlank() || name.trim().length > MAX_NAME_LENGTH

    /** Coerces out-of-range numbers so a corrupt/edited file still renders. NaN falls to the range start. */
    fun sanitize(d: WidgetDesign): WidgetDesign = d.copy(
        glass = d.glass.copy(
            backgroundOpacity = d.glass.backgroundOpacity.fit(OPACITY),
            borderOpacity = d.glass.borderOpacity.fit(OPACITY),
            highlight = d.glass.highlight.fit(OPACITY),
            reflection = d.glass.reflection.fit(OPACITY),
            cornerRadiusDp = d.glass.cornerRadiusDp.coerceIn(RADIUS_DP),
            borderWidthDp = d.glass.borderWidthDp.fit(BORDER_DP),
        ),
        text = d.text.copy(sizeSp = d.text.sizeSp.coerceIn(TEXT_SP), opacity = d.text.opacity.fit(TEXT_OPACITY)),
    ).fitLayoutToSize()

    private fun Float.fit(r: ClosedFloatingPointRange<Float>) =
        if (isNaN()) r.start else coerceIn(r.start, r.endInclusive)
}
