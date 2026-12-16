package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.SixTemplateCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExploreFilterTest {
    private val all = SixTemplateCatalog().templates
    private fun names(f: ExploreFilters) = exploreCatalog(all, f).map { it.name }

    @Test
    fun `no filters keeps catalogue order`() {
        assertEquals(all.map { it.name }, names(ExploreFilters()))
    }

    @Test
    fun `search is case-insensitive, trimmed and matches name category and material`() {
        assertEquals(listOf("Crystal Weather"), names(ExploreFilters(text = "  CRYSTAL ")))
        assertEquals(listOf("Aurora Clock", "Midnight Clock"), names(ExploreFilters(text = "clock")))
        assertEquals(listOf("Lavender Music"), names(ExploreFilters(text = "holographic")))
    }

    @Test
    fun `search matches size metadata in several spellings`() {
        val medium = all.filter { it.size == WidgetSize.MEDIUM }.map { it.name }
        assertEquals(medium, names(ExploreFilters(text = "4x2")))
        assertEquals(medium, names(ExploreFilters(text = "4 × 2")))
        assertTrue(names(ExploreFilters(text = "9x9")).isEmpty())
    }

    @Test
    fun `category material and size filters`() {
        assertEquals(listOf("Aurora Clock", "Midnight Clock"), names(ExploreFilters(category = WidgetCategory.CLOCK)))
        assertEquals(listOf("Mint Battery", "Midnight Clock"), names(ExploreFilters(materials = setOf(GlassMaterial.SMOKED))))
        assertEquals(
            listOf("Aurora Clock", "Frost Calendar", "Lavender Music"),
            names(ExploreFilters(sizes = setOf(WidgetSize.MEDIUM))),
        )
    }

    @Test
    fun `multiple materials are OR within the group and AND with other filters`() {
        val f = ExploreFilters(materials = setOf(GlassMaterial.LIQUID, GlassMaterial.CRYSTAL))
        assertEquals(listOf("Aurora Clock", "Crystal Weather"), names(f))
        assertEquals(listOf("Aurora Clock"), names(f.copy(category = WidgetCategory.CLOCK)))
    }

    @Test
    fun `sorting orders results without changing which match`() {
        assertEquals(
            listOf("Aurora Clock", "Crystal Weather", "Frost Calendar", "Lavender Music", "Midnight Clock", "Mint Battery"),
            names(ExploreFilters(sort = SortOrder.NAME_ASC)),
        )
        assertEquals(names(ExploreFilters(sort = SortOrder.NAME_ASC)).reversed(), names(ExploreFilters(sort = SortOrder.NAME_DESC)))
        assertEquals(listOf("Aurora Clock"), exploreCatalog(all, ExploreFilters(text = "aurora", sort = SortOrder.NAME_DESC)).map { it.name })
    }

    @Test
    fun `advanced count covers materials and sizes`() {
        assertEquals(0, ExploreFilters(text = "x", category = WidgetCategory.CLOCK).advancedCount)
        assertEquals(2, ExploreFilters(materials = setOf(GlassMaterial.LIQUID), sizes = setOf(WidgetSize.SMALL)).advancedCount)
    }
}
