package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.SixTemplateCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryDiscoveryTest {
    private val catalog = SixTemplateCatalog().templates
    private val names = DesignKind.entries.associateWith { it.name.lowercase().replace('_', ' ') }
    private fun search(q: String, kinds: List<DesignKind> = DesignKind.entries) =
        CategoryDiscovery.search(kinds, q, { names.getValue(it) }, { "desc of ${names.getValue(it)}" })

    private fun t(id: String, c: WidgetCategory, s: WidgetSize, m: GlassMaterial, name: String = id) = CatalogTemplate(WidgetTemplateId(id), name, c, s, m)

    @Test
    fun `availability comes from the renderer flag so a new renderer needs no change here`() {
        assertEquals(11, CategoryDiscovery.available.size)
        assertEquals(listOf(DesignKind.DEVICE_INFO), CategoryDiscovery.unavailable)
        assertEquals(DesignKind.entries.toSet(), (CategoryDiscovery.available + CategoryDiscovery.unavailable).toSet())
    }

    @Test
    fun `ids are the stable enum names and invalid ids are rejected safely`() {
        DesignKind.entries.forEach { assertEquals(it, CategoryDiscovery.parse(CategoryDiscovery.idOf(it))) }
        assertNull(CategoryDiscovery.parse("NOPE"))
        assertNull(CategoryDiscovery.parse(""))
        assertNull(CategoryDiscovery.parse(null))
        assertNull(CategoryDiscovery.parse("battery")) // ids are exact, not fuzzy
    }

    @Test
    fun `catalogue templates are grouped by the kind that would install them`() {
        fun kindOf(id: String) = CategoryDiscovery.kindOf(catalog.first { it.id.value == id })
        assertEquals(DesignKind.DIGITAL_CLOCK, kindOf("clock.aurora"))
        assertEquals(DesignKind.ANALOG_CLOCK, kindOf("clock.midnight")) // its artwork is a dial
        assertEquals(DesignKind.BATTERY, kindOf("battery.mint"))
        assertEquals(DesignKind.CALENDAR, kindOf("calendar.frost"))
        assertEquals(DesignKind.WEATHER, kindOf("weather.crystal"))
        assertEquals(DesignKind.MUSIC, kindOf("music.lavender"))
    }

    @Test
    fun `every catalogue template lands in exactly one category and counts are real`() {
        val all = DesignKind.entries.flatMap { CategoryDiscovery.templatesOf(it, catalog) }
        assertEquals(catalog.size, all.size)
        assertEquals(catalog.map { it.id }.toSet(), all.map { it.id }.toSet())
        assertTrue(CategoryDiscovery.templatesOf(DesignKind.PHOTO, catalog).isEmpty()) // working renderer, no designs: no fakes
        assertTrue(CategoryDiscovery.templatesOf(DesignKind.FUSION, catalog).isEmpty())
    }

    @Test
    fun `home categories map to a page and unknown ones fall back`() {
        assertEquals(DesignKind.DIGITAL_CLOCK, CategoryDiscovery.kindFor(WidgetCategory.CLOCK))
        assertEquals(DesignKind.MUSIC, CategoryDiscovery.kindFor(WidgetCategory.MUSIC))
        assertNull(CategoryDiscovery.kindFor(WidgetCategory.ISLAMIC))
    }

    @Test
    fun `search is case insensitive trimmed and covers names descriptions and aliases`() {
        assertEquals(DesignKind.entries, search("   "))
        assertEquals(listOf(DesignKind.BATTERY), search("  BATTERY "))
        assertTrue(DesignKind.PHOTO in search("gallery")) // alias
        assertTrue(DesignKind.MUSIC in search("player")) // alias of an unavailable category
        assertTrue(DesignKind.NOTES in search("desc of notes")) // description
        assertTrue(search("zzzz").isEmpty())
    }

    @Test
    fun `search keeps available and unavailable categories apart for the two sections`() {
        val hit = search("clock", CategoryDiscovery.available)
        assertEquals(listOf(DesignKind.DIGITAL_CLOCK, DesignKind.ANALOG_CLOCK), hit)
        assertTrue(search("clock", CategoryDiscovery.unavailable).isEmpty())
        assertEquals(listOf(DesignKind.DEVICE_INFO), search("storage", CategoryDiscovery.unavailable))
    }

    @Test
    fun `category templates are filtered sorted and only offer chips that can discriminate`() {
        val list = listOf(
            t("a", WidgetCategory.CLOCK, WidgetSize.SMALL, GlassMaterial.LIQUID, "Zed"),
            t("b", WidgetCategory.CLOCK, WidgetSize.MEDIUM, GlassMaterial.FROSTED, "Alpha"),
            t("c", WidgetCategory.CLOCK, WidgetSize.MEDIUM, GlassMaterial.LIQUID, "Mid"),
            t("d", WidgetCategory.BATTERY, WidgetSize.SMALL, GlassMaterial.NEON, "Other category"),
        )
        val all = categoryTemplates(DesignKind.DIGITAL_CLOCK, list, ExploreFilters())
        assertEquals(listOf("a", "b", "c"), all.shown.map { it.id.value }) // catalogue order, nothing from Battery
        assertEquals(listOf(GlassMaterial.LIQUID, GlassMaterial.FROSTED), all.materials)
        assertEquals(listOf(WidgetSize.SMALL, WidgetSize.MEDIUM), all.sizes)
        assertEquals(listOf("b", "c", "a"), categoryTemplates(DesignKind.DIGITAL_CLOCK, list, ExploreFilters(sort = SortOrder.NAME_ASC)).shown.map { it.id.value })
        assertEquals(listOf("a", "c", "b"), categoryTemplates(DesignKind.DIGITAL_CLOCK, list, ExploreFilters(sort = SortOrder.NAME_DESC)).shown.map { it.id.value })
        assertEquals(listOf("a", "c"), categoryTemplates(DesignKind.DIGITAL_CLOCK, list, ExploreFilters(materials = setOf(GlassMaterial.LIQUID))).shown.map { it.id.value })
        assertEquals(listOf("b", "c"), categoryTemplates(DesignKind.DIGITAL_CLOCK, list, ExploreFilters(sizes = setOf(WidgetSize.MEDIUM))).shown.map { it.id.value })
        assertEquals(listOf("c"), categoryTemplates(DesignKind.DIGITAL_CLOCK, list, ExploreFilters(text = "mid")).shown.map { it.id.value })
        assertTrue(categoryTemplates(DesignKind.DIGITAL_CLOCK, list, ExploreFilters(text = "other category")).shown.isEmpty()) // never searches other categories
        // one template: no chip could change anything, so none are offered
        val single = categoryTemplates(DesignKind.BATTERY, list, ExploreFilters())
        assertTrue(single.materials.isEmpty() && single.sizes.isEmpty())
    }
}
