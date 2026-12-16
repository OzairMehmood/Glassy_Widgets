package com.lumina.glasswidgets.app.data.design

import com.lumina.glasswidgets.app.core.model.design.ClockSpec
import com.lumina.glasswidgets.app.core.model.design.DESIGN_SCHEMA_VERSION
import com.lumina.glasswidgets.app.core.model.design.DateStyle
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.GlassSpec
import com.lumina.glasswidgets.app.core.model.design.TapAction
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.TextFont
import com.lumina.glasswidgets.app.core.model.design.TextSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.domain.design.DesignRules
import java.io.StringReader
import java.io.StringWriter
import java.util.Properties

/**
 * Flat key=value codec (java.util.Properties) so no serialization dependency is needed.
 * shortcut: flat keys only, upgrade to kotlinx-serialization-json when layers/lists land and a dependency is approved.
 */
object DesignCodec {
    fun encode(d: WidgetDesign): String {
        val p = Properties()
        p["schema"] = d.schemaVersion.toString()
        p["id"] = d.id
        p["name"] = d.name
        p["kind"] = d.kind.name
        p["size"] = d.size.name
        p["tap"] = d.tap.name
        p["created"] = d.createdAt.toString()
        p["updated"] = d.updatedAt.toString()
        d.sourceTemplateId?.let { p["source"] = it }
        val g = d.glass
        p["g.material"] = g.material.name
        p["g.tint"] = g.tintArgb.toString(16)
        p["g.end"] = g.gradientEndArgb.toString(16)
        p["g.border"] = g.borderArgb.toString(16)
        p["g.bg"] = g.backgroundOpacity.toString()
        p["g.radius"] = g.cornerRadiusDp.toString()
        p["g.bw"] = g.borderWidthDp.toString()
        p["g.bo"] = g.borderOpacity.toString()
        p["g.hi"] = g.highlight.toString()
        p["g.re"] = g.reflection.toString()
        p["t.size"] = d.text.sizeSp.toString()
        p["t.color"] = d.text.colorArgb.toString(16)
        p["t.opacity"] = d.text.opacity.toString()
        p["t.font"] = d.text.font.name
        p["t.align"] = d.text.align.name
        val c = d.clock
        p["c.follow"] = c.followSystemFormat.toString()
        p["c.h24"] = c.use24h.toString()
        p["c.ampm"] = c.showAmPm.toString()
        p["c.date"] = c.showDate.toString()
        p["c.dateStyle"] = c.dateStyle.name
        c.timeZoneId?.let { p["c.tz"] = it }
        d.extras.forEach { (k, v) -> p["x.$k"] = v }
        return StringWriter().also { p.store(it, null) }.toString()
    }

    /** Null when the text is corrupt, from a newer schema, or names unknown enums. Ranges are coerced. */
    fun decode(text: String): WidgetDesign? = runCatching {
        val p = Properties().apply { load(StringReader(text)) }
        fun s(k: String) = p.getProperty(k) ?: error("missing $k")
        fun argb(k: String) = s(k).toLong(16).toInt()
        val schema = s("schema").toInt()
        if (schema > DESIGN_SCHEMA_VERSION) return null
        DesignRules.sanitize(
            WidgetDesign(
                id = s("id"), name = s("name"),
                kind = DesignKind.valueOf(s("kind")), size = DesignSize.valueOf(s("size")),
                glass = GlassSpec(
                    GlassMaterial.valueOf(s("g.material")), argb("g.tint"), argb("g.end"), argb("g.border"),
                    s("g.bg").toFloat(), s("g.radius").toInt(), s("g.bw").toFloat(),
                    s("g.bo").toFloat(), s("g.hi").toFloat(), s("g.re").toFloat(),
                ),
                // font/align arrived after schema 1 shipped: absent keys keep the old look, so no migration is needed.
                text = TextSpec(
                    s("t.size").toInt(), argb("t.color"), s("t.opacity").toFloat(),
                    p.getProperty("t.font")?.let { runCatching { TextFont.valueOf(it) }.getOrNull() } ?: TextFont.REGULAR,
                    p.getProperty("t.align")?.let { runCatching { TextAlignment.valueOf(it) }.getOrNull() } ?: TextAlignment.CENTER,
                ),
                clock = ClockSpec(
                    s("c.follow").toBoolean(), s("c.h24").toBoolean(), s("c.ampm").toBoolean(),
                    s("c.date").toBoolean(), DateStyle.valueOf(s("c.dateStyle")), p.getProperty("c.tz"),
                ),
                tap = TapAction.valueOf(s("tap")),
                createdAt = s("created").toLong(), updatedAt = s("updated").toLong(),
                sourceTemplateId = p.getProperty("source"),
                extras = p.stringPropertyNames().filter { it.startsWith("x.") }.associate { it.removePrefix("x.") to p.getProperty(it) },
                schemaVersion = schema,
            ),
        )
    }.getOrNull()
}
