package com.lumina.glasswidgets.app.core

import com.lumina.glasswidgets.app.core.model.design.ClockFit
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ClockFitTest {
    @Test
    fun `text always fits inside the widget`() {
        for (w in 40..400 step 10) for (h in 40..400 step 10) for (amPm in listOf(false, true)) {
            val f = ClockFit.of(72f, w, h, showDate = true, amPm = amPm)
            val used = f.timeDp * 1.2f + if (f.showDate) f.dateDp * 1.35f else 0f
            assertTrue("$w x $h: $used", used <= h - 2 * f.paddingDp + 0.01f)
        }
    }

    @Test
    fun `one row widget drops the date`() {
        assertFalse(ClockFit.of(44f, 110, 40, showDate = true, amPm = false).showDate)
    }
}
