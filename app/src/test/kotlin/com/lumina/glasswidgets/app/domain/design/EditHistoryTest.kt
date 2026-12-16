package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue

class EditHistoryTest {
    private val base = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, 0L, "a")
    private fun named(h: EditHistory, n: String, g: String? = null) = h.edit(h.present.copy(name = n), g)

    @Test
    fun undoRedoRoundTrip() {
        var h = EditHistory(base)
        h = named(h, "one"); h = named(h, "two")
        assertEquals("two", h.present.name)
        h = h.undo(); assertEquals("one", h.present.name)
        h = h.undo(); assertEquals(base.name, h.present.name); assertFalse(h.canUndo)
        h = h.redo().redo(); assertEquals("two", h.present.name); assertFalse(h.canRedo)
    }

    @Test
    fun newEditClearsRedo() {
        var h = named(EditHistory(base), "one").undo()
        assertTrue(h.canRedo)
        h = named(h, "other"); assertFalse(h.canRedo)
    }

    @Test
    fun sliderDragIsOneStepUntilGroupEnds() {
        var h = EditHistory(base)
        repeat(5) { h = named(h, "drag$it", "radius") }
        assertEquals(1, h.past.size)
        h = named(h.endGroup(), "second", "radius")
        assertEquals(2, h.past.size)
        assertEquals("drag4", h.undo().present.name)
    }

    @Test
    fun identicalEditIsIgnoredAndHistoryIsBounded() {
        val h = EditHistory(base)
        assertEquals(h, h.edit(base))
        var x = h
        repeat(EditHistory.LIMIT + 20) { x = named(x, "n$it") }
        assertEquals(EditHistory.LIMIT, x.past.size)
    }

    @Test
    fun hexParsing() {
        assertEquals(0xFF112233.toInt(), parseHex("#112233"))
        assertEquals(0xFF112233.toInt(), parseHex("112233"))
        assertEquals(0x80112233.toInt(), parseHex("#80112233"))
        assertNull(parseHex("#12")); assertNull(parseHex("zzzzzz")); assertNull(parseHex(""))
        assertEquals("#112233", toHex(0xFF112233.toInt()))
    }
}
