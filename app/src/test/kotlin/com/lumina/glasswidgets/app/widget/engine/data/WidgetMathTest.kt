package com.lumina.glasswidgets.app.widget.engine.data

import com.lumina.glasswidgets.app.core.model.design.CountdownLayout
import com.lumina.glasswidgets.app.core.model.design.CountdownSpec
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalTime
import java.time.YearMonth
import java.time.ZoneId
import java.util.Locale

class WidgetMathTest {
    private val ny = ZoneId.of("America/New_York")
    private fun at(s: String, z: ZoneId = ny) = java.time.LocalDateTime.parse(s).atZone(z).toInstant()

    @Test fun `month needing six rows keeps every day`() {
        // May 2021 starts on a Saturday: with Sunday first that is 6 leading blanks + 31 days = 6 rows.
        val g = CalendarMath.monthGrid(YearMonth.of(2021, 5), DayOfWeek.SUNDAY)
        assertEquals(6, g.size)
        assertEquals(31, g.flatten().filterNotNull().size)
        assertTrue(g.all { it.size == 7 })
    }

    @Test fun `grid honours first day and leap years`() {
        val feb24 = CalendarMath.monthGrid(YearMonth.of(2024, 2), DayOfWeek.MONDAY)
        assertEquals(29, feb24.flatten().filterNotNull().size)
        assertEquals(28, CalendarMath.monthGrid(YearMonth.of(2023, 2), DayOfWeek.MONDAY).flatten().filterNotNull().size)
        // Feb 2021 starts on Monday: Monday-first gives exactly 4 full rows, Sunday-first gives 5.
        assertEquals(4, CalendarMath.monthGrid(YearMonth.of(2021, 2), DayOfWeek.MONDAY).size)
        assertEquals(5, CalendarMath.monthGrid(YearMonth.of(2021, 2), DayOfWeek.SUNDAY).size)
        assertEquals(DayOfWeek.MONDAY, CalendarMath.weekdays(DayOfWeek.MONDAY).first())
    }

    @Test fun `first day follows locale unless overridden`() {
        assertEquals(DayOfWeek.SUNDAY, CalendarMath.firstDay(0, Locale.US))
        assertEquals(DayOfWeek.MONDAY, CalendarMath.firstDay(0, Locale.UK))
        assertEquals(DayOfWeek.SATURDAY, CalendarMath.firstDay(6, Locale.US))
    }

    @Test fun `week strip contains today and starts on the first day`() {
        val today = java.time.LocalDate.of(2026, 12, 15) // Tuesday
        val strip = CalendarMath.weekStrip(today, DayOfWeek.MONDAY)
        assertEquals(java.time.LocalDate.of(2026, 12, 14), strip.first())
        assertTrue(today in strip)
        assertEquals(java.time.LocalDate.of(2026, 12, 13), CalendarMath.weekStrip(today, DayOfWeek.SUNDAY).first())
    }

    @Test fun `battery mapping handles unknown and charging`() {
        assertEquals(BatteryReading(null, false), BatteryReading.from(-1, 100, 2, 1))
        assertEquals(BatteryReading(null, false), BatteryReading.from(50, 0, 2, 1))
        assertEquals(BatteryReading(73, true), BatteryReading.from(73, 100, 2, 1))
        assertEquals(BatteryReading(100, true), BatteryReading.from(100, 100, 5, 2))
        assertEquals(BatteryReading(100, false), BatteryReading.from(100, 100, 5, 0))
        assertEquals(BatteryReading(50, false), BatteryReading.from(25, 50, 3, 0))
    }

    private fun spec(date: String, time: String = "09:00", zone: String? = null) = CountdownSpec(date = date, time = time, zoneId = zone)

    @Test fun `countdown running completed and unset`() {
        assertEquals(CountdownState.NotSet, CountdownMath.state(spec(""), Instant.now(), ny))
        assertEquals(CountdownState.NotSet, CountdownMath.state(spec("not-a-date"), Instant.now(), ny))
        val s = spec("2027-01-01", "09:00", "America/New_York")
        assertEquals(CountdownState.Running(1, 0), CountdownMath.state(s, at("2026-12-31T09:00:00"), ny))
        assertEquals(CountdownState.Running(0, 7), CountdownMath.state(s, at("2027-01-01T01:30:00"), ny))
        assertEquals(CountdownState.Completed, CountdownMath.state(s, at("2027-01-01T09:00:00"), ny))
        assertEquals(CountdownState.Completed, CountdownMath.state(s, at("2030-01-01T00:00:00"), ny))
    }

    @Test fun `countdown day count survives a daylight saving change`() {
        // US clocks jump forward on 2026-03-08; two calendar days from noon to noon is still 2 days, 0 hours.
        val s = spec("2026-03-09", "12:00", "America/New_York")
        assertEquals(CountdownState.Running(2, 0), CountdownMath.state(s, at("2026-03-07T12:00:00"), ny))
    }

    @Test fun `countdown uses its own zone not the device zone`() {
        val s = spec("2027-01-01", "00:00", "Asia/Tokyo")
        val now = at("2026-12-31T00:00:00", ZoneId.of("Asia/Tokyo"))
        assertEquals(CountdownState.Running(1, 0), CountdownMath.state(s, now, ny))
    }

    @Test fun `analog angles`() {
        assertEquals(0f, AnalogMath.hourAngle(LocalTime.of(0, 0)), 0.01f)
        assertEquals(90f, AnalogMath.hourAngle(LocalTime.of(3, 0)), 0.01f)
        assertEquals(105f, AnalogMath.hourAngle(LocalTime.of(15, 30)), 0.01f)
        assertEquals(180f, AnalogMath.minuteAngle(LocalTime.of(1, 30)), 0.01f)
    }

    @Test fun `refresh planner schedules only date based widgets`() {
        val now = at("2026-12-15T10:20:00")
        val clock = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, 0)
        val analog = DesignDefaults.blank(DesignKind.ANALOG_CLOCK, DesignSize.W2H2, 0)
        val battery = DesignDefaults.blank(DesignKind.BATTERY, DesignSize.W2H2, 0)
        assertNull(RefreshPlanner.nextRefresh(listOf(clock, analog, battery), now, ny))
        val cal = DesignDefaults.blank(DesignKind.CALENDAR, DesignSize.W2H2, 0)
        assertEquals(at("2026-12-16T00:00:00"), RefreshPlanner.nextRefresh(listOf(clock, cal), now, ny))
    }

    @Test fun `refresh planner wakes countdowns at the target time of day and never after completion`() {
        val now = at("2026-12-15T10:20:00")
        val base = DesignDefaults.blank(DesignKind.COUNTDOWN, DesignSize.W2H2, 0)
        val days = base.with(CountdownSpec(CountdownLayout.BIG_DAYS, "x", "2027-01-01", "09:00", "America/New_York"))
        assertEquals(at("2026-12-16T09:00:00"), RefreshPlanner.nextRefresh(listOf(days), now, ny))
        val hours = base.with(CountdownSpec(CountdownLayout.DAYS_HOURS, "x", "2027-01-01", "09:00", "America/New_York"))
        assertEquals(at("2026-12-15T11:00:00"), RefreshPlanner.nextRefresh(listOf(hours), now, ny))
        val past = base.with(CountdownSpec(CountdownLayout.BIG_DAYS, "x", "2020-01-01", "09:00", "America/New_York"))
        assertNull(RefreshPlanner.nextRefresh(listOf(past), now, ny))
        val tomorrow = base.with(CountdownSpec(CountdownLayout.BIG_DAYS, "x", "2026-12-16", "09:00", "America/New_York"))
        assertEquals(at("2026-12-16T09:00:00"), RefreshPlanner.nextRefresh(listOf(tomorrow), now, ny))
    }
}
