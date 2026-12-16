package com.lumina.glasswidgets.app.widget.engine.data

import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.CountdownLayout
import com.lumina.glasswidgets.app.core.model.design.CountdownSpec
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.countdown
import com.lumina.glasswidgets.app.core.model.design.TempUnit
import com.lumina.glasswidgets.app.core.model.design.WindUnit
import com.lumina.glasswidgets.app.core.model.design.weather
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.math.roundToInt

/** Battery reading mapped from the sticky ACTION_BATTERY_CHANGED extras. [percent] null = unavailable. */
data class BatteryReading(val percent: Int?, val charging: Boolean) {
    companion object {
        /** BatteryManager constants are passed in so this stays platform-free: status 2 = charging, 5 = full. */
        fun from(level: Int, scale: Int, status: Int, plugged: Int): BatteryReading {
            val pct = if (level < 0 || scale <= 0) null else (level * 100f / scale).roundToInt().coerceIn(0, 100)
            return BatteryReading(pct, pct != null && (status == 2 || (status == 5 && plugged != 0)))
        }
    }
}

object CalendarMath {
    fun firstDay(code: Int, locale: Locale): DayOfWeek = if (code in 1..7) DayOfWeek.of(code) else WeekFields.of(locale).firstDayOfWeek

    /** Weekday headers starting at [first]. */
    fun weekdays(first: DayOfWeek): List<DayOfWeek> = List(7) { first.plus(it.toLong()) }

    /** Rows of 7 (null = outside the month). 4 to 6 rows depending on the month; never truncates a month. */
    fun monthGrid(month: YearMonth, first: DayOfWeek): List<List<LocalDate?>> {
        val lead = (month.atDay(1).dayOfWeek.value - first.value + 7) % 7
        val cells = List(lead) { null } + (1..month.lengthOfMonth()).map { month.atDay(it) }
        return cells.plus(List((7 - cells.size % 7) % 7) { null }).chunked(7)
    }

    /** The 7 days of the week that contains [today]. */
    fun weekStrip(today: LocalDate, first: DayOfWeek): List<LocalDate> {
        val start = today.minusDays(((today.dayOfWeek.value - first.value + 7) % 7).toLong())
        return List(7) { start.plusDays(it.toLong()) }
    }

    fun isWeekend(d: LocalDate) = d.dayOfWeek == DayOfWeek.SATURDAY || d.dayOfWeek == DayOfWeek.SUNDAY
}

sealed interface CountdownState {
    /** No usable target date yet. */
    data object NotSet : CountdownState
    data class Running(val days: Long, val hours: Long) : CountdownState
    data object Completed : CountdownState
}

object CountdownMath {
    fun target(spec: CountdownSpec, deviceZone: ZoneId): ZonedDateTime? = runCatching {
        val zone = spec.zoneId?.let { ZoneId.of(it) } ?: deviceZone
        LocalDateTime.of(LocalDate.parse(spec.date), LocalTime.parse(spec.time)).atZone(zone)
    }.getOrNull()

    /** Zone-aware calendar math, so a DST change between now and the target does not shift the day count. Never negative. */
    fun state(spec: CountdownSpec, now: Instant, deviceZone: ZoneId): CountdownState {
        val t = target(spec, deviceZone) ?: return CountdownState.NotSet
        if (!now.isBefore(t.toInstant())) return CountdownState.Completed
        val n = now.atZone(t.zone)
        val days = ChronoUnit.DAYS.between(n, t)
        return CountdownState.Running(days, ChronoUnit.HOURS.between(n.plusDays(days), t))
    }
}

object WeatherMath {
    fun temp(celsius: Double, unit: TempUnit): Int = (if (unit == TempUnit.FAHRENHEIT) celsius * 9 / 5 + 32 else celsius).roundToInt()
    fun wind(kmh: Double, unit: WindUnit): Int = (if (unit == WindUnit.MPH) kmh / 1.609344 else kmh).roundToInt()

    /** Stale after two missed refreshes, and never sooner than two hours. */
    fun isStale(fetchedAt: Long, now: Long, refreshMinutes: Int) = now - fetchedAt > maxOf(2 * refreshMinutes, 120) * 60_000L

    /** Background interval for the installed widgets: the shortest requested one; null = schedule nothing. */
    fun intervalMinutes(designs: Collection<WidgetDesign>): Int? =
        designs.flatMap { it.parts() }.filter { it.kind == DesignKind.WEATHER && it.weather.place != null }.minOfOrNull { it.weather.refreshMinutes }
}

/** Analog hand angles in degrees clockwise from 12 o'clock. Used by the editor preview. */
object AnalogMath {
    fun hourAngle(t: LocalTime) = ((t.hour % 12) + t.minute / 60f) * 30f
    fun minuteAngle(t: LocalTime) = (t.minute + t.second / 60f) * 6f
}

/**
 * When must the app wake any installed widget again? Time-of-day widgets (digital/analog clock) tick in the host,
 * the battery relies on the system update, so only date-based content needs an (inexact) alarm. Null = nothing to schedule.
 */
object RefreshPlanner {
    fun nextRefresh(designs: Collection<WidgetDesign>, now: Instant, deviceZone: ZoneId): Instant? =
        designs.flatMap { it.parts() }.mapNotNull { next(it, now, deviceZone) }.minOrNull()

    private fun next(d: WidgetDesign, now: Instant, zone: ZoneId): Instant? = when (d.kind) {
        DesignKind.CALENDAR -> now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
        DesignKind.COUNTDOWN -> {
            val c = d.countdown
            val t = CountdownMath.target(c, zone)
            when {
                t == null || !now.isBefore(t.toInstant()) -> null
                c.layout == CountdownLayout.DAYS_HOURS -> now.atZone(zone).truncatedTo(ChronoUnit.HOURS).plusHours(1).toInstant().coerceAtMost(t.toInstant())
                else -> {
                    // The day count changes at the target's time of day, so wake exactly then (or at the end).
                    val n = now.atZone(t.zone)
                    var cand = n.with(t.toLocalTime())
                    if (!cand.toInstant().isAfter(now)) cand = cand.plusDays(1)
                    cand.toInstant().coerceAtMost(t.toInstant())
                }
            }
        }
        else -> null
    }

    private fun Instant.coerceAtMost(o: Instant) = if (isAfter(o)) o else this
}

