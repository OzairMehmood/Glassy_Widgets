package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.AnalogPreset
import com.lumina.glasswidgets.app.core.model.design.BatteryLayout
import com.lumina.glasswidgets.app.core.model.design.CalendarLayout
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.HandTone
import com.lumina.glasswidgets.app.core.model.design.MarkerStyle
import com.lumina.glasswidgets.app.core.model.design.NotePreset
import com.lumina.glasswidgets.app.core.model.design.PhotoFit
import com.lumina.glasswidgets.app.core.model.design.ShortcutLayout
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.calendar
import com.lumina.glasswidgets.app.core.model.design.countdown
import com.lumina.glasswidgets.app.core.model.design.fitLayoutToSize
import com.lumina.glasswidgets.app.core.model.design.notes
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.design.shortcuts
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.data.design.DesignCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategorySpecsTest {
    private fun blank(k: DesignKind, s: DesignSize = k.sizes.first()) = DesignDefaults.blank(k, s, 1L, "id-$k")

    @Test fun `capabilities - only categories with a renderer are available`() {
        val on = DesignKind.entries.filter { it.supported }
        assertEquals(
            setOf(DesignKind.DIGITAL_CLOCK, DesignKind.ANALOG_CLOCK, DesignKind.BATTERY, DesignKind.CALENDAR, DesignKind.PHOTO, DesignKind.NOTES, DesignKind.COUNTDOWN, DesignKind.APP_SHORTCUTS, DesignKind.WEATHER, DesignKind.MUSIC, DesignKind.FUSION),
            on.toSet(),
        )
        on.forEach { assertTrue("$it needs sizes", it.sizes.isNotEmpty()) }
        listOf(DesignKind.DEVICE_INFO).forEach { assertFalse(it.supported); assertTrue(it.sizes.isEmpty()) }
    }

    @Test fun `every size of every category has a valid default design`() {
        DesignKind.entries.filter { it.supported }.forEach { k ->
            k.sizes.forEach { s -> assertEquals("$k $s", emptyList<String>(), DesignRules.validate(blank(k, s))) }
        }
    }

    @Test fun `layouts are coerced to something the size can show`() {
        val cal = blank(DesignKind.CALENDAR, DesignSize.W2H2).with(blank(DesignKind.CALENDAR).calendar.copy(layout = CalendarLayout.WEEK_STRIP))
        assertTrue(DesignSize.W2H2 !in CalendarLayout.WEEK_STRIP.sizes)
        assertTrue(DesignSize.W2H2 in cal.fitLayoutToSize().calendar.layout.sizes)
        val bat = blank(DesignKind.BATTERY, DesignSize.W2H1).with(blank(DesignKind.BATTERY).battery.copy(layout = BatteryLayout.RING)).fitLayoutToSize()
        assertTrue(DesignSize.W2H1 in bat.battery.layout.sizes)
    }

    @Test fun `every category round-trips through the file format`() {
        val designs = listOf(
            CategoryPresets.analog(blank(DesignKind.ANALOG_CLOCK), AnalogPreset.LUXURY_ROMAN),
            blank(DesignKind.BATTERY).let { it.with(it.battery.copy(thicknessDp = 11, showIcon = false, useThresholds = false)) },
            blank(DesignKind.CALENDAR).let { it.with(it.calendar.copy(firstDay = 3, showMonth = false)) },
            blank(DesignKind.PHOTO).let { it.with(it.photo.copy(file = "photo-1.jpg", fit = PhotoFit.FIT, focusX = 0.2f, caption = "Hi")) },
            blank(DesignKind.NOTES).let { it.with(it.notes.copy(title = "T", body = "line 1\nline 2 = x # y")) },
            blank(DesignKind.COUNTDOWN).let { it.with(it.countdown.copy(event = "Trip", date = "2027-02-03", time = "18:30", zoneId = "Asia/Tokyo", completion = "Go!")) },
            blank(DesignKind.APP_SHORTCUTS, DesignSize.W4H1).let { it.with(it.shortcuts.copy(packages = listOf("a.b", "c.d"), showLabels = false)) },
        )
        designs.forEach { d ->
            val back = DesignCodec.decode(DesignCodec.encode(d))
            assertNotNull(d.kind.name, back)
            assertEquals(d.kind.name, d.extras, back!!.extras)
        }
    }

    @Test fun `saved Digital Clock designs and old files without extras still load`() {
        val clock = blank(DesignKind.DIGITAL_CLOCK)
        val text = DesignCodec.encode(clock)
        assertTrue(text.lines().none { it.startsWith("x.") })
        val back = DesignCodec.decode(text)!!
        assertEquals(clock.copy(updatedAt = back.updatedAt), back)
        // A photo design saved without any extras decodes to defaults (nothing chosen) instead of failing.
        val bare = DesignCodec.decode(DesignCodec.encode(blank(DesignKind.PHOTO).copy(extras = emptyMap())))!!
        assertNull(bare.photo.file)
    }

    @Test fun `corrupt extras fall back to defaults and cannot escape the photo folder`() {
        val d = blank(DesignKind.PHOTO).copy(extras = mapOf("p.file" to "../../secret", "p.fit" to "NOPE", "p.fx" to "NaN", "p.frame" to "999", "a.hour" to "??"))
        assertNull(d.photo.file)
        assertEquals(PhotoFit.CROP, d.photo.fit)
        assertEquals(0.5f, d.photo.focusX, 0f)
        assertEquals(16, d.photo.frameDp)
        assertEquals(HandTone.WHITE, d.analog.hourHand)
        assertNull(d.copy(extras = mapOf("p.file" to "a/b.jpg")).photo.file)
    }

    @Test fun `presets are distinct and keep user content`() {
        val analog = AnalogPreset.entries.map { CategoryPresets.analog(blank(DesignKind.ANALOG_CLOCK), it) }
        assertEquals(AnalogPreset.entries.size, analog.map { it.glass.material }.distinct().size)
        assertEquals(MarkerStyle.ROMAN, analog.last().analog.markers)
        val note = blank(DesignKind.NOTES).let { it.with(it.notes.copy(title = "Keep", body = "me")) }
        NotePreset.entries.forEach { p -> assertEquals("Keep", CategoryPresets.note(note, p).notes.title) }
    }

    @Test fun `shortcut apps are trimmed to what the layout can hold`() {
        val many = blank(DesignKind.APP_SHORTCUTS, DesignSize.W4H1).let { it.with(it.shortcuts.copy(packages = listOf("a", "b", "c", "d"), layout = ShortcutLayout.ROW)) }
        val single = many.copy(size = DesignSize.W1H1).fitLayoutToSize()
        assertEquals(ShortcutLayout.SINGLE, single.shortcuts.layout)
        assertEquals(listOf("a"), single.shortcuts.packages)
    }

    @Test fun `each design keeps its own settings - instances do not share state`() {
        val a = blank(DesignKind.NOTES).let { it.with(it.notes.copy(body = "A")) }
        val b = a.copy(id = "other").let { it.with(it.notes.copy(body = "B")) }
        assertEquals("A", a.notes.body); assertEquals("B", b.notes.body)
    }
}
