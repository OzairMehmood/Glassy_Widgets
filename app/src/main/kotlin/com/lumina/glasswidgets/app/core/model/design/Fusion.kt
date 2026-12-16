package com.lumina.glasswidgets.app.core.model.design

/*
 * Fusion configuration. Like every category it lives in WidgetDesign.extras ("f.*"), so the codec, drafts, undo and
 * duplication need no change. Bounded and flat by construction: a component cannot itself be a Fusion widget.
 */

/** Bump when an "f.*" key changes meaning; a newer version is shown as unsupported instead of guessed. */
const val FUSION_VERSION = 1
private const val MAX_STORED = 8

enum class FusionLayout { SPLIT, STACK, GRID, FOCUS }

/** DEFAULT = the category's own destination (calendar app, battery usage, player); Glassy where it has none. */
enum class FusionTap { DEFAULT, OPEN_GLASSY, NONE }

data class FusionComponent(
    val id: String,
    val kind: DesignKind,
    val clock: ClockSpec = ClockSpec(true, false, false, true, DateStyle.WEEKDAY_DAY_MONTH, null),
    val tap: FusionTap = FusionTap.DEFAULT,
    /** null = the shared text colour. */
    val colorArgb: Int? = null,
    /** The category's own settings, same keys as a standalone design. */
    val extras: Map<String, String> = emptyMap(),
)

data class FusionSpec(
    val layout: FusionLayout = FusionLayout.SPLIT,
    val components: List<FusionComponent> = emptyList(),
    val spacingDp: Int = 6,
    val paddingDp: Int = 8,
    val dividers: Boolean = false,
    val dividerArgb: Int = 0xFFFFFFFF.toInt(),
    val dividerOpacity: Float = 0.3f,
    /** null = each component keeps its own accent. */
    val accentArgb: Int? = null,
    val version: Int = FUSION_VERSION,
)

private val COMPONENT_ID = Regex("[A-Za-z0-9]{1,16}")

private fun Int.hex() = toUInt().toString(16)
private fun String?.argb(): Int? = this?.toLongOrNull(16)?.toInt()
private inline fun <reified E : Enum<E>> String?.enum(): E? = this?.let { runCatching { enumValueOf<E>(it) }.getOrNull() }

private fun Map<String, String>.component(id: String): FusionComponent? {
    val p = "f.$id."
    val kind = this["${p}kind"].enum<DesignKind>() ?: return null
    val d = FusionComponent(id, kind)
    val c = d.clock
    fun bool(k: String, or: Boolean) = this[p + k]?.toBooleanStrictOrNull() ?: or
    return FusionComponent(
        id, kind,
        ClockSpec(bool("k.follow", c.followSystemFormat), bool("k.h24", c.use24h), bool("k.ampm", c.showAmPm), bool("k.date", c.showDate),
            this["${p}k.style"].enum<DateStyle>() ?: c.dateStyle, this["${p}k.tz"]),
        this["${p}tap"].enum<FusionTap>() ?: FusionTap.DEFAULT,
        this["${p}color"].argb(),
        entries.filter { it.key.startsWith("${p}x.") }.associate { it.key.removePrefix("${p}x.") to it.value },
    )
}

val WidgetDesign.fusion: FusionSpec get() {
    val e = extras
    val d = FusionSpec()
    val version = e["f.v"]?.toIntOrNull() ?: FUSION_VERSION
    if (version > FUSION_VERSION) return FusionSpec(version = version)
    val ids = e["f.ids"].orEmpty().split(',').filter { COMPONENT_ID.matches(it) }.distinct().take(MAX_STORED)
    return FusionSpec(
        e["f.layout"].enum<FusionLayout>() ?: d.layout,
        ids.mapNotNull { e.component(it) },
        (e["f.space"]?.toIntOrNull() ?: d.spacingDp).coerceIn(0, 16),
        (e["f.pad"]?.toIntOrNull() ?: d.paddingDp).coerceIn(0, 16),
        e["f.div"]?.toBooleanStrictOrNull() ?: d.dividers,
        e["f.divc"].argb() ?: d.dividerArgb,
        (e["f.divo"]?.toFloatOrNull()?.takeIf { it.isFinite() } ?: d.dividerOpacity).coerceIn(0f, 1f),
        e["f.accent"].argb(),
        version,
    )
}

fun WidgetDesign.with(f: FusionSpec): WidgetDesign {
    val out = extras.filterKeys { !it.startsWith("f.") }.toMutableMap()
    out["f.v"] = FUSION_VERSION.toString()
    out["f.layout"] = f.layout.name
    out["f.ids"] = f.components.joinToString(",") { it.id }
    out["f.space"] = f.spacingDp.toString()
    out["f.pad"] = f.paddingDp.toString()
    out["f.div"] = f.dividers.toString()
    out["f.divc"] = f.dividerArgb.hex()
    out["f.divo"] = f.dividerOpacity.toString()
    f.accentArgb?.let { out["f.accent"] = it.hex() }
    f.components.forEach { c ->
        val p = "f.${c.id}."
        out["${p}kind"] = c.kind.name
        out["${p}tap"] = c.tap.name
        c.colorArgb?.let { out["${p}color"] = it.hex() }
        out["${p}k.follow"] = c.clock.followSystemFormat.toString()
        out["${p}k.h24"] = c.clock.use24h.toString()
        out["${p}k.ampm"] = c.clock.showAmPm.toString()
        out["${p}k.date"] = c.clock.showDate.toString()
        out["${p}k.style"] = c.clock.dateStyle.name
        c.clock.timeZoneId?.let { out["${p}k.tz"] = it }
        c.extras.forEach { (k, v) -> out["${p}x.$k"] = v }
    }
    return copy(extras = out)
}

/** The accent keys a component receives from the shared accent; the built-in values when none is set. */
fun accentDefaults(kind: DesignKind, accentArgb: Int?): Map<String, String> {
    val pair = when (kind) {
        DesignKind.BATTERY -> "b.progress" to BatterySpec().progressArgb
        DesignKind.CALENDAR -> "c.today" to CalendarSpec().todayArgb
        DesignKind.COUNTDOWN -> "d.accent" to CountdownSpec().accentArgb
        DesignKind.ANALOG_CLOCK -> "a.pin" to AnalogSpec().pinArgb
        else -> return emptyMap()
    }
    return mapOf(pair.first to (accentArgb ?: pair.second).hex())
}

/** One component as an ordinary design, so every existing accessor, panel and painter works on it unchanged. */
fun WidgetDesign.asComponent(c: FusionComponent, spec: FusionSpec = fusion): WidgetDesign = copy(
    kind = c.kind,
    size = c.kind.sizes.firstOrNull() ?: size,
    clock = c.clock,
    tap = TapAction.NONE,
    text = text.copy(colorArgb = c.colorArgb ?: text.colorArgb),
    extras = accentDefaults(c.kind, spec.accentArgb) + c.extras,
)

/** The designs whose data a widget needs: itself, or for Fusion one per component. Used by scheduling and assets. */
fun WidgetDesign.parts(): List<WidgetDesign> = if (kind != DesignKind.FUSION) listOf(this) else fusion.let { f -> f.components.map { asComponent(it, f) } }
