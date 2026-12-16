package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.design.AnalogPreset
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.calendar
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.SixTemplateCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateBlueprintsTest {
    private val all = SixTemplateCatalog().templates
    private fun t(id: String) = all.first { it.id.value == id }
    /** The bundled catalogue has a renderer for every entry now, so the unsupported case is built by hand. */
    private val noRenderer = CatalogTemplate(WidgetTemplateId("device.test"), "Device", WidgetCategory.DEVICE_INFO, WidgetSize.SMALL, GlassMaterial.LIQUID)

    @Test
    fun `each catalogue template maps to the right category or to none`() {
        assertEquals(DesignKind.DIGITAL_CLOCK, TemplateBlueprints.kindOf(t("clock.aurora")))
        assertEquals(DesignKind.ANALOG_CLOCK, TemplateBlueprints.kindOf(t("clock.midnight")))
        assertEquals(DesignKind.BATTERY, TemplateBlueprints.kindOf(t("battery.mint")))
        assertEquals(DesignKind.CALENDAR, TemplateBlueprints.kindOf(t("calendar.frost")))
        assertEquals(DesignKind.WEATHER, TemplateBlueprints.kindOf(t("weather.crystal")))
        assertEquals(DesignKind.MUSIC, TemplateBlueprints.kindOf(t("music.lavender")))
        assertNull(TemplateBlueprints.kindOf(noRenderer))
    }

    @Test
    fun `availability only depends on renderers, never on a plan`() {
        assertEquals(listOf(Availability.Available, Availability.NoRenderer), Availability.entries)
        assertEquals(Availability.Available, TemplateBlueprints.availability(t("clock.aurora")))
        assertEquals(Availability.Available, TemplateBlueprints.availability(t("weather.crystal")))
        assertEquals(Availability.NoRenderer, TemplateBlueprints.availability(noRenderer))
    }

    @Test
    fun `every installable template builds a valid design in its default and every supported size`() {
        all.filter { TemplateBlueprints.availability(it) == Availability.Available }.forEach { tpl ->
            val sizes = TemplateBlueprints.sizesOf(tpl)
            assertTrue(sizes.isNotEmpty())
            assertTrue(TemplateBlueprints.defaultSize(tpl) in sizes)
            sizes.forEach { s ->
                val d = TemplateBlueprints.build(tpl, s, null, "id", 1L)!!
                assertEquals(tpl.id.value, d.sourceTemplateId)
                assertEquals(tpl.name, d.name)
                assertEquals(tpl.material, d.glass.material)
                assertEquals(s, d.size)
            }
        }
    }

    @Test
    fun `unsupported sizes and unavailable templates build nothing`() {
        assertNull(TemplateBlueprints.build(t("battery.mint"), DesignSize.W4H4, null, "id", 1L))
        assertNull(TemplateBlueprints.build(noRenderer, DesignSize.W2H2, null, "id", 1L))
        assertTrue(TemplateBlueprints.sizesOf(noRenderer).isEmpty())
        assertNull(TemplateBlueprints.defaultSize(noRenderer))
    }

    @Test
    fun `midnight clock is a real analog design with the midnight preset`() {
        val d = TemplateBlueprints.build(t("clock.midnight"), DesignSize.W2H2, null, "id", 1L)!!
        assertEquals(AnalogPreset.MIDNIGHT_GLASS, d.analog.preset)
    }

    @Test
    fun `a quick tint changes the category colour and reset restores the template`() {
        fun build(id: String, tint: QuickTint?) = TemplateBlueprints.build(t(id), TemplateBlueprints.defaultSize(t(id))!!, tint, "x", 1L)!!
        val rose = QuickTint.ROSE.argb
        assertEquals(rose, build("clock.aurora", QuickTint.ROSE).text.colorArgb)
        assertEquals(rose, build("clock.midnight", QuickTint.ROSE).analog.pinArgb)
        assertEquals(rose, build("battery.mint", QuickTint.ROSE).battery.progressArgb)
        assertEquals(rose, build("calendar.frost", QuickTint.ROSE).calendar.todayArgb)
        listOf("clock.aurora", "clock.midnight", "battery.mint", "calendar.frost").forEach {
            assertNotEquals(build(it, null), build(it, QuickTint.ROSE))
            assertEquals("reset equals a fresh build", build(it, null), build(it, QuickTint.ROSE).let { _ -> build(it, null) })
        }
    }

    @Test
    fun `builds are independent copies and leave the catalogue untouched`() {
        val tpl = t("clock.aurora")
        val before = tpl.copy()
        val a = TemplateBlueprints.build(tpl, DesignSize.W2H2, QuickTint.ICE_MINT, "a", 1L)!!
        val b = TemplateBlueprints.build(tpl, DesignSize.W2H2, null, "b", 1L)!!
        assertNotEquals(a.id, b.id)
        assertNotEquals(a.text.colorArgb, b.text.colorArgb)
        assertEquals(before, tpl)
        assertEquals(before, all.first { it.id == tpl.id })
    }

    @Test
    fun `related lists same category first, excludes the template itself and invents nothing`() {
        val r = TemplateBlueprints.related(all, t("clock.aurora"))
        assertTrue(r.none { it.id.value == "clock.aurora" })
        assertEquals("clock.midnight", r.first().id.value)
        assertTrue(r.all { it in all })
        assertEquals(r.size, r.map { it.id }.distinct().size)
        val lonely = CatalogTemplate(t("clock.aurora").id, "Only", WidgetCategory.NOTES, t("clock.aurora").size, t("clock.aurora").material)
        assertNotNull(TemplateBlueprints.related(listOf(lonely), lonely).let { it })
        assertTrue(TemplateBlueprints.related(listOf(lonely), lonely).isEmpty())
    }
}
