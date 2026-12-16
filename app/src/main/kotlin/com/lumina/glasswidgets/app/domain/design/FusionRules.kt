package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.BatteryLayout
import com.lumina.glasswidgets.app.core.model.design.CalendarLayout
import com.lumina.glasswidgets.app.core.model.design.CountdownLayout
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.FUSION_VERSION
import com.lumina.glasswidgets.app.core.model.design.FusionComponent
import com.lumina.glasswidgets.app.core.model.design.FusionLayout
import com.lumina.glasswidgets.app.core.model.design.FusionSpec
import com.lumina.glasswidgets.app.core.model.design.MusicLayout
import com.lumina.glasswidgets.app.core.model.design.ShortcutLayout
import com.lumina.glasswidgets.app.core.model.design.WeatherLayout
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.accentDefaults
import com.lumina.glasswidgets.app.core.model.design.asComponent
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.calendar
import com.lumina.glasswidgets.app.core.model.design.countdown
import com.lumina.glasswidgets.app.core.model.design.fitLayoutToSize
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.design.shortcuts
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import java.util.UUID
import kotlin.math.min

/** A rectangle in dp inside the widget. */
data class CellRect(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    val width get() = right - left
    val height get() = bottom - top
}

enum class FusionProblem { TOO_FEW, TOO_MANY, LAYOUT_UNAVAILABLE, UNSUPPORTED }

object FusionRules {
    const val MIN_COMPONENTS = 2
    /** Cells lower than this get one-row variants of a component. */
    const val COMPACT_BELOW_DP = 90

    val componentKinds: List<DesignKind> get() = DesignKind.entries.filter { it.supported && it != DesignKind.FUSION }

    /** 0 = the layout is not offered at this size (cells would be too narrow or too low to read). */
    fun capacity(size: DesignSize, layout: FusionLayout): Int = when (size) {
        DesignSize.W2H2 -> if (layout == FusionLayout.STACK) 2 else 0
        DesignSize.W4H1 -> if (layout == FusionLayout.SPLIT) 2 else 0
        DesignSize.W4H2 -> when (layout) { FusionLayout.SPLIT, FusionLayout.STACK -> 2; FusionLayout.GRID -> 4; FusionLayout.FOCUS -> 3 }
        DesignSize.W4H4 -> when (layout) { FusionLayout.SPLIT -> 2; FusionLayout.STACK -> 3; FusionLayout.GRID, FusionLayout.FOCUS -> 4 }
        else -> 0
    }

    fun maxComponents(size: DesignSize): Int = FusionLayout.entries.maxOf { capacity(size, it) }

    fun bestLayout(size: DesignSize, count: Int): FusionLayout? = FusionLayout.entries.firstOrNull { capacity(size, it) >= count }

    fun problems(d: WidgetDesign): List<FusionProblem> {
        val f = d.fusion
        if (f.version > FUSION_VERSION || f.components.any { it.kind !in componentKinds }) return listOf(FusionProblem.UNSUPPORTED)
        return buildList {
            val cap = capacity(d.size, f.layout)
            if (f.components.size < MIN_COMPONENTS) add(FusionProblem.TOO_FEW)
            if (cap == 0) add(FusionProblem.LAYOUT_UNAVAILABLE) else if (f.components.size > cap) add(FusionProblem.TOO_MANY)
        }
    }

    // ---- geometry: mirrors the weights of widget_fusion_rows.xml and widget_fusion_focus.xml ----

    /** One rectangle per component in order, or empty when the configuration does not fit [layout]. */
    fun cells(f: FusionSpec, size: DesignSize, widthDp: Int, heightDp: Int): List<CellRect> {
        val n = f.components.size
        if (n == 0 || n > capacity(size, f.layout)) return emptyList()
        val x = f.paddingDp.toFloat()
        val w = widthDp - 2 * x
        val h = heightDp - 2 * x
        val raw: List<CellRect> = when (f.layout) {
            FusionLayout.SPLIT -> List(n) { CellRect(x + w * it / n, x, x + w * (it + 1) / n, x + h) }
            FusionLayout.STACK -> List(n) { CellRect(x, x + h * it / n, x + w, x + h * (it + 1) / n) }
            FusionLayout.GRID -> {
                val rows = (n + 1) / 2
                List(n) {
                    val alone = it == n - 1 && n % 2 == 1
                    val left = x + (it % 2) * w / 2
                    CellRect(left, x + h * (it / 2) / rows, if (alone) x + w else left + w / 2, x + h * (it / 2 + 1) / rows)
                }
            }
            FusionLayout.FOCUS -> List(n) {
                if (n == 1) CellRect(x, x, x + w, x + h)
                else if (it == 0) CellRect(x, x, x + w * 3 / 5, x + h)
                else CellRect(x + w * 3 / 5, x + h * (it - 1) / (n - 1), x + w, x + h * it / (n - 1))
            }
        }
        val s = f.spacingDp / 2f
        return raw.map { CellRect(it.left + s, it.top + s, it.right - s, it.bottom - s) }
    }

    // ---- component designs ----

    /** The design a component's settings panel edits: its own settings, sized for its cell. */
    fun editable(parent: WidgetDesign, c: FusionComponent, cell: CellRect?): WidgetDesign {
        val base = parent.asComponent(c)
        if (cell == null) return base
        val fitting = c.kind.sizes.filter { it.widthDp <= cell.width + 20 && it.heightDp <= cell.height + 20 }
        val size = fitting.maxByOrNull { it.columns * it.rows } ?: c.kind.sizes.minByOrNull { it.columns * it.rows } ?: base.size
        val cap = base.text.sizeSp.coerceAtLeast(12)
        val sp = min(cell.height * 0.45f, cell.width * 0.26f).toInt().coerceIn(12, cap)
        return base.copy(
            size = size,
            text = base.text.copy(sizeSp = sp),
            // The card is the shared glass; a component draws only its content.
            glass = parent.glass.copy(backgroundOpacity = 0f, borderOpacity = 0f, borderWidthDp = 0f, highlight = 0f, reflection = 0f,
                cornerRadiusDp = parent.glass.cornerRadiusDp / 2),
        )
    }

    /** What is drawn: [editable] with one-row variants for low cells. The stored settings are never changed by this. */
    fun rendered(parent: WidgetDesign, c: FusionComponent, cell: CellRect): WidgetDesign {
        var d = editable(parent, c, cell)
        if (cell.height < COMPACT_BELOW_DP) {
            d = d.copy(clock = d.clock.copy(showDate = false))
            d = when (d.kind) {
                DesignKind.BATTERY -> d.with(d.battery.copy(layout = if (d.battery.layout == BatteryLayout.BAR) BatteryLayout.BAR else BatteryLayout.MINIMAL))
                DesignKind.CALENDAR -> d.with(d.calendar.copy(layout = CalendarLayout.COMPACT))
                DesignKind.COUNTDOWN -> d.with(d.countdown.copy(layout = CountdownLayout.COMPACT))
                DesignKind.WEATHER -> d.with(d.weather.copy(layout = WeatherLayout.CURRENT, showUpdated = false))
                DesignKind.MUSIC -> d.with(d.music.copy(layout = MusicLayout.MINIMAL))
                DesignKind.APP_SHORTCUTS -> d.copy(size = DesignSize.W2H1).with(d.shortcuts.copy(layout = ShortcutLayout.ROW, showLabels = false))
                else -> d
            }
        }
        // A grid cannot fit a low or narrow cell; a row still shows every chosen app, where "single" would hide some.
        if (d.kind == DesignKind.APP_SHORTCUTS && d.size !in d.shortcuts.layout.sizes) d = d.with(d.shortcuts.copy(layout = ShortcutLayout.ROW))
        return if (d.kind == DesignKind.APP_SHORTCUTS) d else d.fitLayoutToSize()
    }

    /** The component design of [componentId] with data-relevant settings, or null. */
    fun part(d: WidgetDesign, componentId: String): WidgetDesign? =
        d.fusion.components.firstOrNull { it.id == componentId }?.let { d.asComponent(it) }

    // ---- editing; every operation returns a new design and leaves other components untouched ----

    fun newId(): String = UUID.randomUUID().toString().take(8)

    private fun WidgetDesign.components(change: (List<FusionComponent>) -> List<FusionComponent>) =
        fusion.let { with(it.copy(components = change(it.components))) }

    /** Ignored when no layout of this size could show one more. */
    fun add(d: WidgetDesign, kind: DesignKind, id: String = newId()): WidgetDesign {
        val f = d.fusion
        val count = f.components.size + 1
        if (kind !in componentKinds || count > maxComponents(d.size)) return d
        val layout = if (capacity(d.size, f.layout) >= count) f.layout else bestLayout(d.size, count) ?: f.layout
        return d.with(f.copy(layout = layout, components = f.components + FusionComponent(id, kind)))
    }

    fun remove(d: WidgetDesign, id: String) = d.components { all -> all.filterNot { it.id == id } }

    /** Same place and id; the old category's settings do not carry over. */
    fun replace(d: WidgetDesign, id: String, kind: DesignKind) =
        if (kind !in componentKinds) d else d.components { all -> all.map { if (it.id == id && it.kind != kind) FusionComponent(id, kind) else it } }

    fun move(d: WidgetDesign, id: String, by: Int) = d.components { all ->
        val from = all.indexOfFirst { it.id == id }
        val to = from + by
        if (from < 0 || to !in all.indices) all else all.toMutableList().also { it.add(to, it.removeAt(from)) }
    }

    fun update(d: WidgetDesign, id: String, change: (FusionComponent) -> FusionComponent) =
        d.components { all -> all.map { if (it.id == id) change(it) else it } }

    /** Applies a standalone-category edit to one component. Only its own settings and clock are taken back. */
    fun edit(d: WidgetDesign, id: String, change: (WidgetDesign) -> WidgetDesign): WidgetDesign {
        val f = d.fusion
        val index = f.components.indexOfFirst { it.id == id }
        if (index < 0) return d
        val c = f.components[index]
        val cell = cells(f, d.size, d.size.widthDp, d.size.heightDp).getOrNull(index)
        val next = change(editable(d, c, cell))
        val defaults = accentDefaults(c.kind, f.accentArgb)
        return update(d, id) { it.copy(clock = next.clock, extras = next.extras.filterNot { (k, v) -> defaults[k] == v }) }
    }

    // ---- starting compositions ----

    fun compose(d: WidgetDesign, vararg kinds: DesignKind): WidgetDesign {
        val f = d.fusion
        return d.with(f.copy(layout = bestLayout(d.size, kinds.size) ?: f.layout, components = kinds.mapIndexed { i, k -> FusionComponent("c${i + 1}", k) }))
    }

    /** Proper names, like the other category presets. */
    val presets: List<PresetOption> = listOf(
        preset("essentials", "Daily Essentials", DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER),
        preset("power", "Power Time", DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY),
        preset("planner", "Daily Planner", DesignKind.CALENDAR, DesignKind.NOTES),
        preset("moments", "Personal Moments", DesignKind.PHOTO, DesignKind.DIGITAL_CLOCK),
        preset("dashboard", "Everyday Dashboard", DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER, DesignKind.BATTERY),
    )

    private fun preset(id: String, name: String, vararg kinds: DesignKind) = PresetOption(id, name) { compose(it, *kinds) }
}
