package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.design.AnalogPreset
import com.lumina.glasswidgets.app.core.model.design.ArtCorner
import com.lumina.glasswidgets.app.core.model.design.BatteryLayout
import com.lumina.glasswidgets.app.core.model.design.CalendarLayout
import com.lumina.glasswidgets.app.core.model.design.CountdownLayout
import com.lumina.glasswidgets.app.core.model.design.DateStyle
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.HandTone
import com.lumina.glasswidgets.app.core.model.design.IconShape
import com.lumina.glasswidgets.app.core.model.design.MarkerStyle
import com.lumina.glasswidgets.app.core.model.design.MusicLayout
import com.lumina.glasswidgets.app.core.model.design.NoteIcon
import com.lumina.glasswidgets.app.core.model.design.ShortcutLayout
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.TextFont
import com.lumina.glasswidgets.app.core.model.design.WeatherIconStyle
import com.lumina.glasswidgets.app.core.model.design.WeatherLayout
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.calendar
import com.lumina.glasswidgets.app.core.model.design.countdown
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.design.notes
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.design.shortcuts
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.design.FusionRules
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/**
 * The built-in designs: ten looks for every category that has a renderer. A look fixes colours, material and
 * typography; each category then varies its own layout across the looks. Template ids are permanent (favourites).
 */
object TemplateLibrary {
    private class Look(
        val key: String, val label: String, val material: GlassMaterial, val tint: Long, val end: Long, val opacity: Float,
        val text: Long, val accent: Long, val font: TextFont, val align: TextAlignment = TextAlignment.CENTER,
    ) {
        val darkText get() = key == "pearl" || key == "dream"
    }

    private val LOOKS = listOf(
        Look("aurora", "Aurora", GlassMaterial.LIQUID, 0xFF1E4E8C, 0xFF1F8273, 0.88f, 0xFFF4F7FC, 0xFF9BEBD9, TextFont.REGULAR),
        Look("pearl", "Pearl", GlassMaterial.FROSTED, 0xFFF4F7FC, 0xFFC5D3EA, 0.90f, 0xFF1B2230, 0xFF2F6FE0, TextFont.LIGHT),
        Look("midnight", "Midnight", GlassMaterial.SMOKED, 0xFF1B2230, 0xFF070A11, 0.92f, 0xFFF4F7FC, 0xFF83B9FF, TextFont.BOLD, TextAlignment.START),
        Look("crystal", "Crystal", GlassMaterial.CRYSTAL, 0xFF35517E, 0xFF6C93C4, 0.62f, 0xFFFFFFFF, 0xFFF5D68D, TextFont.LIGHT),
        Look("prism", "Prism", GlassMaterial.HOLOGRAPHIC, 0xFF5B3FA8, 0xFF177F86, 0.88f, 0xFFFFFFFF, 0xFFFFD1F0, TextFont.BOLD),
        Look("neon", "Neon", GlassMaterial.NEON, 0xFF0B1220, 0xFF1F0F45, 0.94f, 0xFF9BEBD9, 0xFFFF5FD2, TextFont.BOLD),
        Look("dream", "Dream", GlassMaterial.PASTEL, 0xFFFFD6E8, 0xFFD6E8FF, 0.92f, 0xFF45264F, 0xFFD2436F, TextFont.REGULAR),
        Look("gold", "Gold", GlassMaterial.LUXURY, 0xFF33280F, 0xFF0F0C06, 0.93f, 0xFFF5D68D, 0xFFFFE9B0, TextFont.SERIF),
        Look("ocean", "Ocean", GlassMaterial.LIQUID, 0xFF053452, 0xFF0A7583, 0.90f, 0xFFE6FBFF, 0xFF5FE3FF, TextFont.REGULAR, TextAlignment.START),
        Look("rose", "Rose", GlassMaterial.FROSTED, 0xFF7E2449, 0xFFC4526F, 0.90f, 0xFFFFFFFF, 0xFFFFE08A, TextFont.SERIF),
    )

    private class Family(val category: WidgetCategory, val kind: DesignKind, val idPrefix: String, val noun: String, val sizes: List<WidgetSize>)

    private val S = WidgetSize.SMALL
    private val W = WidgetSize.WIDE
    private val M = WidgetSize.MEDIUM
    private val L = WidgetSize.LARGE

    private val FAMILIES = listOf(
        Family(WidgetCategory.CLOCK, DesignKind.DIGITAL_CLOCK, "digital", "Clock", listOf(M, S, W, M, S, M, W, S, M, S)),
        Family(WidgetCategory.WEATHER, DesignKind.WEATHER, "weather", "Weather", listOf(M, S, W, S, L, M, W, M, L, S)),
        Family(WidgetCategory.BATTERY, DesignKind.BATTERY, "battery", "Battery", listOf(S, M, S, W, S, M, S, W, M, S)),
        Family(WidgetCategory.CALENDAR, DesignKind.CALENDAR, "calendar", "Calendar", listOf(M, M, S, L, S, M, W, S, L, M)),
        Family(WidgetCategory.CLOCK, DesignKind.ANALOG_CLOCK, "analog", "Dial", listOf(S, S, S, L, S, M, S, S, L, S)),
        Family(WidgetCategory.MUSIC, DesignKind.MUSIC, "music", "Music", listOf(S, M, W, L, M, W, S, M, L, M)),
        Family(WidgetCategory.PHOTO, DesignKind.PHOTO, "photo", "Photo", listOf(S, M, L, S, M, S, L, M, S, L)),
        Family(WidgetCategory.NOTES, DesignKind.NOTES, "notes", "Note", listOf(S, M, S, L, M, S, S, M, L, S)),
        Family(WidgetCategory.COUNTDOWN, DesignKind.COUNTDOWN, "countdown", "Countdown", listOf(S, M, W, S, M, S, W, M, S, M)),
        Family(WidgetCategory.APP_LAUNCHER, DesignKind.APP_SHORTCUTS, "apps", "Apps", listOf(S, W, S, W, S, W, S, W, S, W)),
        Family(WidgetCategory.WIDGET_FUSION, DesignKind.FUSION, "fusion", "Fusion", listOf(M, S, M, L, M, W, M, L, S, M)),
    )

    /** The six ids that shipped first keep their names; each takes the place of its look in its family. */
    private val SHIPPED = mapOf(
        "digital.aurora" to ("clock.aurora" to "Aurora Clock"),
        "weather.crystal" to ("weather.crystal" to "Crystal Weather"),
        "battery.midnight" to ("battery.mint" to "Mint Battery"),
        "calendar.pearl" to ("calendar.frost" to "Frost Calendar"),
        "analog.midnight" to ("clock.midnight" to "Midnight Clock"),
        "music.prism" to ("music.lavender" to "Lavender Music"),
    )

    private class Entry(val template: CatalogTemplate, val kind: DesignKind, val look: Look, val index: Int)

    private val entries: List<Entry> = FAMILIES.flatMap { f ->
        LOOKS.mapIndexed { i, look ->
            val key = "${f.idPrefix}.${look.key}"
            val (id, name) = SHIPPED[key] ?: (key to "${look.label} ${f.noun}")
            Entry(CatalogTemplate(WidgetTemplateId(id), name, f.category, f.sizes[i], look.material), f.kind, look, i)
        }
    }

    private val byId = entries.associateBy { it.template.id.value }

    val templates: List<CatalogTemplate> = entries.map { it.template }

    /** A short mixed row for Home: the shipped six, then one from each remaining category. */
    val popularIds: List<WidgetTemplateId> =
        SHIPPED.values.map { WidgetTemplateId(it.first) } +
            listOf("photo.aurora", "notes.pearl", "countdown.neon", "apps.ocean", "fusion.prism").map(::WidgetTemplateId)

    /** The renderer a bundled template installs as; null for an id that is not bundled. */
    fun kindOf(id: String): DesignKind? = byId[id]?.kind

    /** Applies the template's look and layout. An unknown id is returned unchanged. */
    fun style(id: String, base: WidgetDesign, now: Long): WidgetDesign {
        val e = byId[id] ?: return base
        val look = e.look
        val i = e.index
        val accent = look.accent.toInt()
        val d = base.copy(
            glass = base.glass.copy(tintArgb = look.tint.toInt(), gradientEndArgb = look.end.toInt(), backgroundOpacity = look.opacity),
            text = base.text.copy(colorArgb = look.text.toInt(), font = look.font, align = look.align),
        )
        return when (e.kind) {
            DesignKind.DIGITAL_CLOCK -> d.copy(
                clock = d.clock.copy(showDate = i % 4 != 3, dateStyle = DateStyle.entries[i % DateStyle.entries.size], showAmPm = i % 3 == 1),
            )
            DesignKind.ANALOG_CLOCK -> d.with(analogSpec(d, look, i))
            DesignKind.BATTERY -> d.with(
                d.battery.copy(
                    layout = pick(BatteryLayout.entries.filter { d.size in it.sizes }, i), progressArgb = accent,
                    trackArgb = if (look.darkText) 0x33000000 else 0x40FFFFFF, thicknessDp = listOf(8, 6, 10, 5, 12, 8, 9, 7, 11, 8)[i],
                    useThresholds = i % 2 == 0, chargingArgb = accent,
                ),
            )
            DesignKind.CALENDAR -> d.with(
                d.calendar.copy(
                    layout = pick(CalendarLayout.entries.filter { d.size in it.sizes }, i),
                    // A big date is coloured text on the card; the other layouts draw white digits on a disc.
                    todayArgb = if (pick(CalendarLayout.entries.filter { d.size in it.sizes }, i) == CalendarLayout.LARGE_DATE) accent else todayColour(look),
                    weekendArgb = accent, dateStyle = DateStyle.entries[i % DateStyle.entries.size],
                ),
            )
            DesignKind.WEATHER -> d.with(
                d.weather.copy(
                    layout = pick(WeatherLayout.entries.filter { d.size in it.sizes }, i),
                    icon = if (look.darkText || look.key == "gold") WeatherIconStyle.MONO else WeatherIconStyle.COLOUR,
                ),
            )
            DesignKind.MUSIC -> d.with(
                d.music.copy(layout = pick(MusicLayout.entries.filter { d.size in it.sizes }, i), artCorner = ArtCorner.entries[i % ArtCorner.entries.size]),
            )
            DesignKind.PHOTO -> d.with(
                d.photo.copy(frameDp = listOf(4, 10, 0, 6, 8, 3, 12, 5, 0, 7)[i], tintArgb = accent, tintOpacity = if (i % 3 == 2) 0.14f else 0f),
            )
            DesignKind.NOTES -> d.copy(text = d.text.copy(sizeSp = 16, align = if (i % 3 == 1) TextAlignment.CENTER else TextAlignment.START))
                .with(d.notes.copy(title = NOTE_TITLES[i], icon = NoteIcon.entries[i % NoteIcon.entries.size], paddingDp = listOf(12, 14, 12, 16)[i % 4]))
            DesignKind.COUNTDOWN -> {
                val (event, date) = event(i, Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate())
                d.with(
                    d.countdown.copy(
                        layout = pick(CountdownLayout.entries.filter { d.size in it.sizes }, i), event = event, date = date.toString(), time = "09:00",
                        accentArgb = accent, icon = NoteIcon.entries[(i + 1) % NoteIcon.entries.size],
                    ),
                )
            }
            DesignKind.APP_SHORTCUTS -> d.with(
                d.shortcuts.copy(
                    // 1 x 1 has only the single layout; everywhere else several apps are more useful.
                    layout = ShortcutLayout.entries.filter { d.size in it.sizes }.let { all -> pick(all.filter { it != ShortcutLayout.SINGLE }.ifEmpty { all }, i) },
                    shape = IconShape.entries[i % IconShape.entries.size], showLabels = i % 4 != 1,
                ),
            )
            DesignKind.FUSION -> {
                val max = FusionRules.maxComponents(d.size)
                if (max < FusionRules.MIN_COMPONENTS) d
                else FusionRules.compose(d, *FUSION_PARTS[i].take(max).toTypedArray()).let { c ->
                    // A single row needs the whole height for its two cells.
                    if (c.size == DesignSize.W4H1) c.with(c.fusion.copy(paddingDp = 2, spacingDp = 4)) else c
                }
            }
            DesignKind.DEVICE_INFO -> d
        }
    }

    private fun <T> pick(options: List<T>, i: Int): T = options[i % options.size]

    private fun analogSpec(d: WidgetDesign, look: Look, i: Int) = d.analog.copy(
        preset = if (look.key == "midnight") AnalogPreset.MIDNIGHT_GLASS else pick(AnalogPreset.entries, i),
        faceArgb = if (look.darkText) 0xFFFFFFFF.toInt() else look.end.toInt(),
        hourHand = when { look.darkText -> HandTone.DARK; look.key == "gold" -> HandTone.GOLD; else -> HandTone.WHITE },
        minuteHand = when { look.darkText -> HandTone.DARK; look.key == "gold" || look.key == "rose" -> HandTone.GOLD; else -> HandTone.AQUA },
        pinArgb = look.accent.toInt(),
        markers = listOf(MarkerStyle.ARABIC, MarkerStyle.MINIMAL, MarkerStyle.MINIMAL, MarkerStyle.ARABIC, MarkerStyle.NONE,
            MarkerStyle.MINIMAL, MarkerStyle.ARABIC, MarkerStyle.ROMAN, MarkerStyle.ARABIC, MarkerStyle.ROMAN)[i],
        showDate = i % 4 == 3,
    )

    /** "Today" is a filled disc with white digits, so its colour has to be dark enough to carry them. */
    private fun todayColour(look: Look): Int = when {
        look.darkText -> look.accent.toInt()
        look.key == "rose" -> 0xFF3D0F22.toInt()
        look.key == "gold" -> 0xFF8A6A1F.toInt()
        look.key == "neon" -> 0xFFB0208A.toInt()
        else -> 0xFF2F6FE0.toInt()
    }

    private val NOTE_TITLES = listOf("To do", "Shopping", "Ideas", "Today", "Goals", "Don't forget", "Little joys", "Priorities", "Plans", "Reminder")

    private fun event(i: Int, today: LocalDate): Pair<String, LocalDate> {
        fun next(month: Int, day: Int) = LocalDate.of(today.year, month, day).let { if (it.isAfter(today)) it else it.plusYears(1) }
        return when (i) {
            0 -> "New Year" to next(1, 1)
            1 -> "Weekend" to today.with(TemporalAdjusters.next(DayOfWeek.SATURDAY))
            2 -> "Vacation" to today.plusDays(30)
            3 -> "Exam" to today.plusDays(45)
            4 -> "Birthday" to today.plusDays(90)
            5 -> "Launch day" to today.plusDays(14)
            6 -> "Anniversary" to today.plusDays(120)
            7 -> "Big goal" to today.plusDays(365)
            8 -> "Summer" to next(6, 1)
            else -> "Next month" to today.with(TemporalAdjusters.firstDayOfNextMonth())
        }
    }

    private val FUSION_PARTS: List<List<DesignKind>> = listOf(
        listOf(DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER, DesignKind.BATTERY, DesignKind.CALENDAR),
        listOf(DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY),
        listOf(DesignKind.CALENDAR, DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY),
        listOf(DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER, DesignKind.CALENDAR, DesignKind.MUSIC),
        listOf(DesignKind.WEATHER, DesignKind.BATTERY),
        listOf(DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER),
        listOf(DesignKind.ANALOG_CLOCK, DesignKind.CALENDAR),
        listOf(DesignKind.ANALOG_CLOCK, DesignKind.BATTERY, DesignKind.WEATHER, DesignKind.CALENDAR),
        listOf(DesignKind.DIGITAL_CLOCK, DesignKind.CALENDAR),
        listOf(DesignKind.MUSIC, DesignKind.DIGITAL_CLOCK),
    )
}
