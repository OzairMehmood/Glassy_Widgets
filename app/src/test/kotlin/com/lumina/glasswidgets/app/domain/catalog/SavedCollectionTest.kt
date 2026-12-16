package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.SixTemplateCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SavedCollectionTest {
    private val all = SixTemplateCatalog().templates
    private fun id(s: String) = WidgetTemplateId(s)

    // frost was saved before timestamps existed (0).
    private val saved = mapOf(
        id("clock.aurora") to 300L, id("weather.crystal") to 100L, id("battery.mint") to 200L,
        id("calendar.frost") to 0L, id("clock.midnight") to 400L,
    )
    private val resolved = resolveSaved(all, saved)
    private fun names(f: SavedFilters) = filterSaved(resolved, saved, f).map { it.name }

    @Test
    fun `nothing saved resolves to nothing`() {
        assertTrue(resolveSaved(all, emptyMap()).isEmpty())
    }

    @Test
    fun `ids missing from the catalogue are hidden, not an error`() {
        val r = resolveSaved(all, saved + (id("ghost.template") to 1L))
        assertEquals(5, r.size)
        assertTrue(r.none { it.id.value == "ghost.template" })
    }

    @Test
    fun `recently saved is newest first with legacy favourites last`() {
        assertEquals(listOf("Midnight Clock", "Aurora Clock", "Mint Battery", "Crystal Weather", "Frost Calendar"), names(SavedFilters()))
    }

    @Test
    fun `oldest saved is the reverse by time`() {
        assertEquals(listOf("Frost Calendar", "Crystal Weather", "Mint Battery", "Aurora Clock", "Midnight Clock"), names(SavedFilters(sort = SavedSort.OLDEST)))
    }

    @Test
    fun `name sorts are alphabetical both ways`() {
        val asc = listOf("Aurora Clock", "Crystal Weather", "Frost Calendar", "Midnight Clock", "Mint Battery")
        assertEquals(asc, names(SavedFilters(sort = SavedSort.NAME_ASC)))
        assertEquals(asc.reversed(), names(SavedFilters(sort = SavedSort.NAME_DESC)))
    }

    @Test
    fun `equal times fall back to name so the order is deterministic`() {
        val same = saved.mapValues { 5L }
        assertEquals(
            listOf("Aurora Clock", "Crystal Weather", "Frost Calendar", "Midnight Clock", "Mint Battery"),
            filterSaved(resolved, same, SavedFilters()).map { it.name },
        )
    }

    @Test
    fun `search is trimmed, case-insensitive and covers name, category, material and size`() {
        assertEquals(listOf("Aurora Clock"), names(SavedFilters(text = "  AURORA ")))
        assertEquals(setOf("Aurora Clock", "Midnight Clock"), names(SavedFilters(text = "clock")).toSet())
        assertEquals(listOf("Frost Calendar"), names(SavedFilters(text = "frosted")))
        assertEquals(setOf("Crystal Weather", "Mint Battery", "Midnight Clock"), names(SavedFilters(text = "2x2")).toSet())
    }

    @Test
    fun `category filter and search combine`() {
        assertEquals(setOf("Aurora Clock", "Midnight Clock"), names(SavedFilters(category = WidgetCategory.CLOCK)).toSet())
        assertEquals(listOf("Midnight Clock"), names(SavedFilters(text = "midnight", category = WidgetCategory.CLOCK)))
        assertTrue(names(SavedFilters(text = "battery", category = WidgetCategory.CLOCK)).isEmpty())
    }
}
