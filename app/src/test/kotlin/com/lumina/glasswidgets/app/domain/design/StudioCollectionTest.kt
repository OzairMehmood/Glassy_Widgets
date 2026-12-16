package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.PhotoSpec
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.design.with
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StudioCollectionTest {
    private fun d(id: String, at: Long = 1L, kind: DesignKind = DesignKind.DIGITAL_CLOCK, size: DesignSize = DesignSize.W2H2) =
        DesignDefaults.blank(kind, size, at, id)

    @Test
    fun `installed means live in the system and bound to an existing design`() {
        val designs = listOf(d("a"), d("b"))
        val r = reconcileInstalled(
            bindings = mapOf(1 to "a", 2 to "b", 3 to "a", 4 to "gone", 99 to "a"), // 99: widget removed in the launcher
            liveIds = setOf(1, 2, 3, 4, 5), // 4: its design is missing, 5: never configured
            designs = designs,
        )
        assertEquals(listOf(3, 2, 1), r.instances.map { it.appWidgetId }) // newest id first
        assertEquals(2, r.withoutDesign)
        assertEquals(listOf(2, 1, 2), r.instances.map { it.sharedWith })
    }

    @Test
    fun `a pending pin request is not installed until the system lists the widget`() {
        val r = reconcileInstalled(mapOf(7 to "a"), liveIds = emptySet(), designs = listOf(d("a")))
        assertTrue(r.instances.isEmpty()); assertEquals(0, r.withoutDesign)
    }

    @Test
    fun `most recent first with a stable tie break`() {
        val list = listOf(d("b", 5), d("a", 5), d("c", 9), d("z", 1))
        assertEquals(listOf("c", "a", "b", "z"), recentFirst(list).map { it.id })
        assertTrue(recentFirst(emptyList()).isEmpty())
    }

    @Test
    fun `a duplicate is independent and keeps the configuration`() {
        val src = d("a", 1, DesignKind.PHOTO, DesignSize.W2H2).let { it.with(PhotoSpec(file = "photo-1.jpg", caption = "hi")).copy(name = "Holiday") }
        val copy = duplicateDesign(src, "new", now = 50)
        assertEquals("new", copy.id); assertNotEquals(src.id, copy.id)
        assertEquals("Holiday copy", copy.name)
        assertEquals(50, copy.createdAt); assertEquals(50, copy.updatedAt)
        assertEquals(src.extras, copy.extras); assertEquals("photo-1.jpg", copy.photo.file)
        assertEquals(src.glass, copy.glass); assertEquals(src.size, copy.size)
    }

    @Test
    fun `a duplicate name never exceeds the name limit`() {
        val long = d("a").copy(name = "x".repeat(MAX_NAME_LENGTH))
        val copy = duplicateDesign(long, "n", 1)
        assertEquals(MAX_NAME_LENGTH, copy.name.length)
        assertTrue(copy.name.endsWith(" copy"))
        assertTrue(DesignRules.validate(copy).isEmpty())
    }

    @Test
    fun `a photo shared by a duplicate stays referenced after the original goes`() {
        val a = d("a", kind = DesignKind.PHOTO).let { it.with(PhotoSpec(file = "p.jpg")) }
        val b = duplicateDesign(a, "b", 2)
        val draft = d("c", kind = DesignKind.PHOTO).let { it.with(PhotoSpec(file = "q.jpg")) }
        assertEquals(setOf("p.jpg", "q.jpg"), referencedPhotos(listOf(a, b, draft)))
        assertEquals(setOf("p.jpg", "q.jpg"), referencedPhotos(listOf(b, draft))) // original deleted
        assertEquals(setOf("q.jpg"), referencedPhotos(listOf(draft))) // only now p.jpg is orphaned
    }

    @Test
    fun `unbound, missing-design and stale ids are told apart`() {
        val r = reconcileInstalled(mapOf(1 to "a", 4 to "gone", 99 to "a"), liveIds = setOf(1, 4, 5), designs = listOf(d("a")))
        assertEquals(listOf(5, 4), r.unbound.map { it.appWidgetId })
        assertEquals(listOf(null, "gone"), r.unbound.map { it.missingDesignId })
        assertEquals(listOf(99), r.stale)
        assertEquals(listOf(1), r.instances.map { it.appWidgetId })
    }

    private fun named(id: String, name: String, kind: DesignKind, size: DesignSize, at: Long) = d(id, at, kind, size).copy(name = name)
    private val set = listOf(
        named("1", "Zen clock", DesignKind.DIGITAL_CLOCK, DesignSize.W4H2, 10),
        named("2", "alpha battery", DesignKind.BATTERY, DesignSize.W2H2, 30),
        named("3", "Beta notes", DesignKind.NOTES, DesignSize.W4H4, 20),
        named("4", "Mid clock", DesignKind.DIGITAL_CLOCK, DesignSize.W2H1, 20),
    )
    private fun ids(sort: DesignSort, text: String = "", cat: DesignKind? = null) = set.queried({ it }, text, cat, sort).map { it.id }

    @Test
    fun `sort orders use real timestamps and names`() {
        assertEquals(listOf("2", "3", "4", "1"), ids(DesignSort.RECENT)) // 20 vs 20 keeps incoming order
        assertEquals(listOf("1", "3", "4", "2"), ids(DesignSort.OLDEST))
        assertEquals(listOf("2", "3", "4", "1"), ids(DesignSort.NAME_ASC)) // case-insensitive
        assertEquals(listOf("1", "4", "3", "2"), ids(DesignSort.NAME_DESC))
        assertEquals(listOf("4", "1", "2", "3"), ids(DesignSort.CATEGORY)) // catalogue order, then name
    }

    @Test
    fun `search matches name, category, material and size metadata`() {
        assertEquals(listOf("4", "1"), ids(DesignSort.CATEGORY, "clock"))
        assertEquals(listOf("2"), ids(DesignSort.RECENT, "BATTERY")) // category name
        assertEquals(listOf("3"), ids(DesignSort.RECENT, "4 × 4")) // size label
        assertEquals(listOf("3"), ids(DesignSort.RECENT, "w4h4"))
        assertEquals(set.size, ids(DesignSort.RECENT, "  ").size) // blank search is no search
        assertTrue(ids(DesignSort.RECENT, "no such thing").isEmpty())
        assertEquals(listOf("4"), ids(DesignSort.RECENT, "mid", DesignKind.DIGITAL_CLOCK))
        assertTrue(ids(DesignSort.RECENT, "mid", DesignKind.BATTERY).isEmpty())
        val material = set.first().glass.material.name.replace('_', ' ')
        assertEquals(set.size, ids(DesignSort.RECENT, material).size) // every blank design shares the default material
    }

    @Test
    fun `category filters list only categories that exist, in catalogue order`() {
        assertEquals(listOf(DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY, DesignKind.NOTES), categoriesOf(set))
        assertTrue(categoriesOf(emptyList()).isEmpty())
    }

    @Test
    fun `deleting the original keeps a duplicate's photo referenced`() {
        val src = d("a", 1, DesignKind.PHOTO).with(PhotoSpec(file = "photo-1.jpg", caption = ""))
        val copy = duplicateDesign(src, "b", 2)
        assertEquals(setOf("photo-1.jpg"), referencedPhotos(listOf(copy))) // original gone, file still used
        assertTrue(referencedPhotos(emptyList()).isEmpty())
    }
}
