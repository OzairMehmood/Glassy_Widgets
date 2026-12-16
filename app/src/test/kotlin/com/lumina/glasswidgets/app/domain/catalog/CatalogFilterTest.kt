package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.SixTemplateCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogFilterTest {
    private val catalog = SixTemplateCatalog()
    private fun names(q: CatalogQuery) = filterCatalog(catalog.templates, catalog.popularIds, q).map { it.name }

    @Test
    fun `catalogue ids are unique and the six curated templates exist`() {
        assertEquals(6, catalog.templates.size)
        assertEquals(6, catalog.templates.map { it.id }.toSet().size)
        assertEquals(catalog.templates.map { it.id }, catalog.popularIds)
    }

    @Test
    fun `no criteria returns everything`() {
        assertFalse(CatalogQuery().isActive)
        assertEquals(6, names(CatalogQuery()).size)
    }

    @Test
    fun `search matches template names case-insensitively`() {
        assertEquals(listOf("Crystal Weather"), names(CatalogQuery(text = "  crystal ")))
    }

    @Test
    fun `search matches category names`() {
        assertEquals(listOf("Aurora Clock", "Midnight Clock"), names(CatalogQuery(text = "clock")))
    }

    @Test
    fun `category filter combines with search`() {
        assertEquals(listOf("Midnight Clock"), names(CatalogQuery(text = "midnight", category = WidgetCategory.CLOCK)))
        assertTrue(names(CatalogQuery(text = "weather", category = WidgetCategory.CLOCK)).isEmpty())
    }

    @Test
    fun `material filter uses template material`() {
        assertEquals(listOf("Mint Battery", "Midnight Clock"), names(CatalogQuery(material = GlassMaterial.SMOKED)))
        assertTrue(names(CatalogQuery(material = GlassMaterial.LUXURY)).isEmpty())
    }

    @Test
    fun `categories without templates and unmatched text give no results`() {
        assertTrue(names(CatalogQuery(category = WidgetCategory.PHOTO)).isEmpty())
        assertTrue(names(CatalogQuery(text = "zzz")).isEmpty())
    }
}
