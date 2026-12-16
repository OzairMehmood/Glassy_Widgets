package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.domain.design.DesignRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TemplateLibraryTest {
    private val all = TemplateLibrary.templates

    @Test
    fun `every category with a renderer has ten distinct looks`() {
        val byKind = all.groupBy { TemplateBlueprints.kindOf(it)!! }
        assertEquals(DesignKind.entries.filter { it.supported }.toSet(), byKind.keys)
        byKind.forEach { (kind, list) ->
            assertEquals(kind.name, 10, list.size)
            val built = list.map { TemplateBlueprints.sample(it, 1L)!! }
            assertEquals(kind.name, 10, built.map { it.glass to it.text to it.extras }.distinct().size)
        }
    }

    @Test
    fun `ids are unique and popular ids exist`() {
        assertEquals(all.size, all.map { it.id }.distinct().size)
        assertTrue(TemplateLibrary.popularIds.all { id -> all.any { it.id == id } })
    }

    @Test
    fun `every template is valid at every size it offers`() {
        all.forEach { t ->
            TemplateBlueprints.sizesOf(t).forEach { size ->
                val d = TemplateBlueprints.build(t, size, null, "id", 1L)!!
                assertEquals("${t.id.value} $size", emptyList<String>(), DesignRules.validate(d))
            }
        }
    }
}
