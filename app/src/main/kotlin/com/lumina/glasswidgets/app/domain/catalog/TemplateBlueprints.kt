package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.design.AnalogPreset
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.calendar
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.design.withExtras
import com.lumina.glasswidgets.app.core.model.design.notes
import com.lumina.glasswidgets.app.core.model.design.fitLayoutToSize
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.domain.design.CategoryPresets
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.GlassPresets

/** The six quick tints of Widget Details. Colour names are localised in the UI layer. */
enum class QuickTint(val argb: Int) {
    AURORA_BLUE(0xFF83B9FF.toInt()), ICE_MINT(0xFF9BEBD9.toInt()), SOFT_LAVENDER(0xFFB5A7F5.toInt()),
    ROSE(0xFFF5A3BE.toInt()), CHAMPAGNE(0xFFF5D68D.toInt()), PEARL_WHITE(0xFFF4F7FC.toInt()),
}

/** Why a template can or cannot be installed today. */
enum class Availability {
    Available,
    /** Catalogue artwork exists but no installed renderer does. */
    NoRenderer,
}

/**
 * Catalogue metadata -> installable [WidgetDesign]. The catalogue entry is only ever read; every call
 * to [build] returns an independent design.
 */
object TemplateBlueprints {
    /** The design category a template installs as, or null when no renderer exists. */
    fun kindOf(t: CatalogTemplate): DesignKind? = TemplateLibrary.kindOf(t.id.value) ?: when {
        t.category == WidgetCategory.CLOCK -> DesignKind.DIGITAL_CLOCK
        t.category == WidgetCategory.BATTERY -> DesignKind.BATTERY
        t.category == WidgetCategory.CALENDAR -> DesignKind.CALENDAR
        t.category == WidgetCategory.PHOTO -> DesignKind.PHOTO
        t.category == WidgetCategory.NOTES -> DesignKind.NOTES
        t.category == WidgetCategory.COUNTDOWN -> DesignKind.COUNTDOWN
        t.category == WidgetCategory.WEATHER -> DesignKind.WEATHER
        t.category == WidgetCategory.MUSIC -> DesignKind.MUSIC
        else -> null
    }?.takeIf { it.supported }

    fun availability(t: CatalogTemplate): Availability = when {
        kindOf(t) == null -> Availability.NoRenderer
        else -> Availability.Available
    }

    /** Sizes the renderer supports; empty when there is none. */
    fun sizesOf(t: CatalogTemplate): List<DesignSize> = kindOf(t)?.sizes.orEmpty()

    fun defaultSize(t: CatalogTemplate): DesignSize? {
        val sizes = sizesOf(t)
        val wanted = when (t.size) {
            WidgetSize.SMALL -> DesignSize.W2H2
            WidgetSize.WIDE -> DesignSize.W4H1
            WidgetSize.MEDIUM -> DesignSize.W4H2
            WidgetSize.LARGE -> DesignSize.W4H4
        }
        return sizes.firstOrNull { it == wanted } ?: sizes.firstOrNull()
    }

    fun supportsTint(kind: DesignKind) = kind in TINTABLE

    /** Null for an unavailable template or a size the renderer does not offer. */
    fun build(t: CatalogTemplate, size: DesignSize, tint: QuickTint?, id: String, now: Long): WidgetDesign? {
        val kind = kindOf(t) ?: return null
        if (size !in kind.sizes) return null
        var d = DesignDefaults.blank(kind, size, now, id).copy(name = t.name, sourceTemplateId = t.id.value)
        if (kind == DesignKind.ANALOG_CLOCK) d = CategoryPresets.analog(d, AnalogPreset.MIDNIGHT_GLASS)
        d = d.copy(glass = GlassPresets.of(t.material, d.glass.cornerRadiusDp))
        d = TemplateLibrary.style(t.id.value, d, now).fitLayoutToSize()
        return if (tint != null && supportsTint(kind)) tinted(d, tint) else d
    }

    private fun tinted(d: WidgetDesign, tint: QuickTint): WidgetDesign = when (d.kind) {
        DesignKind.DIGITAL_CLOCK -> d.copy(text = d.text.copy(colorArgb = tint.argb))
        DesignKind.ANALOG_CLOCK -> d.with(d.analog.copy(pinArgb = tint.argb))
        DesignKind.BATTERY -> d.with(d.battery.copy(progressArgb = tint.argb))
        DesignKind.CALENDAR -> d.with(d.calendar.copy(todayArgb = tint.argb))
        else -> d
    }

    /** What a thumbnail shows: the default size, with sample content where a real widget would ask the user for it. */
    fun sample(t: CatalogTemplate, now: Long): WidgetDesign? {
        val d = build(t, defaultSize(t) ?: return null, null, "preview-${t.id.value}", now) ?: return null
        return when (d.kind) {
            DesignKind.NOTES -> d.with(d.notes.copy(body = "Water the plants\nCall mom\nRead 10 pages"))
            DesignKind.PHOTO -> d.withExtras("p.sample" to "true")
            else -> d
        }
    }

    /** Same category first, then same material; the template itself is never included. */
    fun related(all: List<CatalogTemplate>, current: CatalogTemplate, limit: Int = 6): List<CatalogTemplate> =
        all.filter { it.id != current.id && (it.category == current.category || it.material == current.material) }
            .sortedByDescending { (if (it.category == current.category) 2 else 0) + (if (it.material == current.material) 1 else 0) }
            .take(limit)

    private val TINTABLE = setOf(DesignKind.DIGITAL_CLOCK, DesignKind.ANALOG_CLOCK, DesignKind.BATTERY, DesignKind.CALENDAR)
}
