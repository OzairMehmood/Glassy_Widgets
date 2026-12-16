package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.BatteryLayout
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.FusionLayout
import com.lumina.glasswidgets.app.core.model.design.FusionTap
import com.lumina.glasswidgets.app.core.model.design.MusicSource
import com.lumina.glasswidgets.app.core.model.design.WeatherSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.design.notes
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.data.design.DesignCodec
import com.lumina.glasswidgets.app.widget.engine.data.RefreshPlanner
import com.lumina.glasswidgets.app.widget.engine.data.WeatherMath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneOffset

class FusionTest {
    private fun fusion(size: DesignSize = DesignSize.W4H4, vararg kinds: DesignKind): WidgetDesign {
        val blank = DesignDefaults.blank(DesignKind.FUSION, size, 1L, "f")
        return if (kinds.isEmpty()) blank else FusionRules.compose(blank, *kinds)
    }

    private fun WidgetDesign.kinds() = fusion.components.map { it.kind }
    private fun WidgetDesign.ids() = fusion.components.map { it.id }

    @Test fun newDesignIsValidAtEveryOfferedSize() {
        DesignKind.FUSION.sizes.forEach { assertEquals("$it", emptyList<String>(), DesignRules.validate(fusion(it))) }
    }

    @Test fun emptyAndSingleComponentDesignsCannotBeSaved() {
        var d = fusion()
        d.ids().forEach { d = FusionRules.remove(d, it) }
        assertEquals(listOf(FusionProblem.TOO_FEW), FusionRules.problems(d))
        assertTrue(DesignRules.validate(d).isNotEmpty())
    }

    @Test fun capacityDependsOnSizeAndLayout() {
        assertEquals(2, FusionRules.maxComponents(DesignSize.W2H2))
        assertEquals(2, FusionRules.maxComponents(DesignSize.W4H1))
        assertEquals(4, FusionRules.maxComponents(DesignSize.W4H2))
        assertEquals(0, FusionRules.capacity(DesignSize.W2H2, FusionLayout.SPLIT))
        assertEquals(0, FusionRules.maxComponents(DesignSize.W1H1))
    }

    @Test fun shrinkingKeepsEveryComponentAndReportsTheProblem() {
        val big = fusion(DesignSize.W4H4, DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER, DesignKind.BATTERY, DesignKind.NOTES)
        val small = DesignRules.sanitize(big.copy(size = DesignSize.W4H1))
        assertEquals(big.kinds(), small.kinds())
        assertEquals(listOf(FusionProblem.LAYOUT_UNAVAILABLE), FusionRules.problems(small))
        assertEquals(listOf(FusionProblem.TOO_MANY), FusionRules.problems(big.with(big.fusion.copy(layout = FusionLayout.SPLIT))))
        assertTrue(FusionRules.cells(small.fusion, small.size, 250, 40).isEmpty())
    }

    @Test fun addPicksALayoutThatHoldsOneMoreAndStopsAtTheSizeLimit() {
        var d = fusion(DesignSize.W4H2)
        d = FusionRules.add(d, DesignKind.NOTES, "n1")
        assertEquals(FusionLayout.GRID, d.fusion.layout)
        d = FusionRules.add(d, DesignKind.PHOTO, "p1")
        assertEquals(d, FusionRules.add(d, DesignKind.MUSIC, "m1"))
        assertEquals(d, FusionRules.add(d, DesignKind.FUSION, "x"))
        assertEquals(d, FusionRules.add(d, DesignKind.DEVICE_INFO, "y"))
    }

    @Test fun reorderReplaceAndRemoveKeepIdsAndOtherSettings() {
        var d = fusion(DesignSize.W4H4, DesignKind.NOTES, DesignKind.BATTERY, DesignKind.WEATHER)
        d = FusionRules.edit(d, "c1") { it.with(it.notes.copy(title = "Hi")) }
        val moved = FusionRules.move(d, "c1", 2)
        assertEquals(listOf("c2", "c3", "c1"), moved.ids())
        assertEquals("Hi", FusionRules.part(moved, "c1")!!.notes.title)
        assertEquals(moved, FusionRules.move(moved, "c1", 1))
        val replaced = FusionRules.replace(moved, "c2", DesignKind.PHOTO)
        assertEquals(listOf(DesignKind.PHOTO, DesignKind.WEATHER, DesignKind.NOTES), replaced.kinds())
        assertEquals(listOf("c2", "c3", "c1"), replaced.ids())
        assertEquals(listOf("c3", "c1"), FusionRules.remove(replaced, "c2").ids())
        assertNull(FusionRules.part(replaced, "nope"))
    }

    @Test fun codecRoundTripKeepsOrderSettingsStyleAndActions() {
        var d = fusion(DesignSize.W4H4, DesignKind.BATTERY, DesignKind.MUSIC)
        d = FusionRules.edit(d, "c1") { it.with(it.battery.copy(layout = BatteryLayout.BAR, showLabel = false)) }
        d = FusionRules.edit(d, "c2") { it.with(it.music.copy(source = MusicSource.SELECTED, player = "com.a.player")) }
        d = FusionRules.update(d, "c2") { it.copy(tap = FusionTap.NONE, colorArgb = 0xFF112233.toInt()) }
        d = d.with(d.fusion.copy(spacingDp = 10, paddingDp = 4, dividers = true, dividerOpacity = 0.5f, accentArgb = 0xFFABCDEF.toInt()))
        val back = DesignCodec.decode(DesignCodec.encode(d))!!
        assertEquals(d.fusion, back.fusion)
        assertEquals("com.a.player", FusionRules.part(back, "c2")!!.music.player)
    }

    @Test fun standaloneDesignsStillDecodeUnchanged() {
        val d = DesignDefaults.blank(DesignKind.BATTERY, DesignSize.W2H2, 1L, "b")
        assertEquals(d, DesignCodec.decode(DesignCodec.encode(d)))
        assertEquals(listOf(d), d.parts())
    }

    @Test fun newerFusionVersionIsKeptButNotEditedOrDrawn() {
        val d = fusion().let { it.copy(extras = it.extras + ("f.v" to "99")) }
        assertEquals(listOf(FusionProblem.UNSUPPORTED), FusionRules.problems(d))
        assertEquals(d.extras, DesignCodec.decode(DesignCodec.encode(d))!!.extras)
    }

    @Test fun sharedAccentAppliesUntilAComponentChoosesItsOwn() {
        var d = fusion(DesignSize.W4H4, DesignKind.BATTERY, DesignKind.CALENDAR)
        // An unrelated edit must not freeze the current accent into the component.
        d = FusionRules.edit(d, "c1") { it.with(it.battery.copy(showLabel = false)) }
        d = d.with(d.fusion.copy(accentArgb = 0xFF123456.toInt()))
        assertEquals(0xFF123456.toInt(), FusionRules.part(d, "c1")!!.battery.progressArgb)
        d = FusionRules.edit(d, "c1") { it.with(it.battery.copy(progressArgb = 0xFF654321.toInt())) }
        d = d.with(d.fusion.copy(accentArgb = 0xFF000001.toInt()))
        assertEquals(0xFF654321.toInt(), FusionRules.part(d, "c1")!!.battery.progressArgb)
    }

    @Test fun lowCellsUseOneRowVariantsWithoutChangingStoredSettings() {
        var d = fusion(DesignSize.W4H1, DesignKind.BATTERY, DesignKind.APP_SHORTCUTS)
        d = FusionRules.edit(d, "c2") { it.copy(extras = it.extras + ("s.apps" to "a.one,a.two") + ("s.layout" to "GRID")) }
        val cells = FusionRules.cells(d.fusion, d.size, 250, 40)
        val battery = FusionRules.rendered(d, d.fusion.components[0], cells[0])
        assertEquals(BatteryLayout.MINIMAL, battery.battery.layout)
        val apps = FusionRules.rendered(d, d.fusion.components[1], cells[1])
        assertEquals("ROW", apps.extras["s.layout"])
        assertEquals("a.one,a.two", apps.extras["s.apps"])
        assertEquals("GRID", d.fusion.components[1].extras["s.layout"])
    }

    @Test fun everyLayoutKeepsCellsInsideTheWidgetWithoutOverlap() {
        val kinds = listOf(DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY, DesignKind.NOTES, DesignKind.PHOTO)
        DesignKind.FUSION.sizes.forEach { size ->
            FusionLayout.entries.forEach { layout ->
                for (n in 2..FusionRules.capacity(size, layout)) {
                    val f = fusion(size, *kinds.take(n).toTypedArray()).fusion.copy(layout = layout)
                    val cells = FusionRules.cells(f, size, size.widthDp, size.heightDp)
                    assertEquals("$size $layout $n", n, cells.size)
                    cells.forEachIndexed { i, a ->
                        assertTrue(a.left >= 0 && a.top >= 0 && a.right <= size.widthDp && a.bottom <= size.heightDp && a.width > 0 && a.height > 0)
                        cells.drop(i + 1).forEach { b -> assertTrue("$size $layout $n", a.right <= b.left || b.right <= a.left || a.bottom <= b.top || b.bottom <= a.top) }
                    }
                }
            }
        }
    }

    @Test fun undoAndRedoRestoreTheWholeOrderedCollection() {
        val start = fusion(DesignSize.W4H4, DesignKind.NOTES, DesignKind.BATTERY)
        val h = EditHistory(start).edit(FusionRules.move(start, "c1", 1))
        assertEquals(start.fusion, h.undo().present.fusion)
        assertEquals(listOf("c2", "c1"), h.undo().redo().present.ids())
    }

    @Test fun duplicateIsIndependentAndNestedPhotosStayReferenced() {
        var d = fusion(DesignSize.W4H4, DesignKind.PHOTO, DesignKind.PHOTO)
        d = FusionRules.edit(d, "c1") { it.with(it.photo.copy(file = "a.jpg")) }
        d = FusionRules.edit(d, "c2") { it.with(it.photo.copy(file = "b.jpg")) }
        val edited = FusionRules.remove(duplicateDesign(d, "copy", 2L), "c2")
        assertEquals(2, d.kinds().size)
        assertEquals(setOf("a.jpg", "b.jpg"), referencedPhotos(listOf(d, edited)))
    }

    @Test fun nestedWeatherAndCalendarAreScheduledAndPlacesDeduplicate() {
        val place = WeatherPlace("Here", 1.0, 2.0, "", "", false)
        var d = fusion(DesignSize.W4H4, DesignKind.WEATHER, DesignKind.WEATHER)
        assertNull(WeatherMath.intervalMinutes(listOf(d)))
        d = FusionRules.edit(d, "c1") { it.with(WeatherSpec(place = place, refreshMinutes = 180)) }
        d = FusionRules.edit(d, "c2") { it.with(WeatherSpec(place = place, refreshMinutes = 30)) }
        assertEquals(30, WeatherMath.intervalMinutes(listOf(d)))
        assertEquals(1, d.parts().mapNotNull { it.weather.place }.distinctBy { it.key }.size)

        val calendar = fusion(DesignSize.W4H4, DesignKind.CALENDAR, DesignKind.BATTERY)
        assertEquals(Instant.parse("2026-01-02T00:00:00Z"), RefreshPlanner.nextRefresh(listOf(calendar), Instant.parse("2026-01-01T10:00:00Z"), ZoneOffset.UTC))
    }

    @Test fun everyStartingCompositionIsValidOnTheLargeSize() {
        FusionRules.presets.forEach { assertEquals(it.name, emptyList<String>(), DesignRules.validate(it.apply(fusion()))) }
    }
}
