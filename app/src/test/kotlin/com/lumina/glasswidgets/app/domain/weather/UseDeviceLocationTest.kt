package com.lumina.glasswidgets.app.domain.weather

import com.lumina.glasswidgets.app.FixedLocator
import com.lumina.glasswidgets.app.RecordingWeather
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.FusionRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UseDeviceLocationTest {
    private val here = WeatherPlace("My location", 31.5, 74.3, "", "", true)

    @Test
    fun `a new weather widget gets the place and a chosen city is kept`() {
        val blank = DesignDefaults.blank(DesignKind.WEATHER, DesignSize.W2H2, 1L, "w")
        assertTrue(blank.needsPlace())
        val filled = blank.withPlace(here)
        assertEquals(here, filled.weather.place)
        assertFalse(filled.needsPlace())
        assertEquals(here, filled.withPlace(here.copy(name = "Elsewhere")).weather.place)
    }

    @Test
    fun `weather inside a fusion is filled and other widgets are untouched`() {
        val fusion = FusionRules.compose(DesignDefaults.blank(DesignKind.FUSION, DesignSize.W4H2, 1L, "f"), DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER)
        assertTrue(fusion.needsPlace())
        val filled = fusion.withPlace(here)
        assertFalse(filled.needsPlace())
        assertEquals(fusion.fusion.components.map { it.kind }, filled.fusion.components.map { it.kind })
        assertEquals(here, filled.parts().first { it.kind == DesignKind.WEATHER }.weather.place)
        val clock = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, 1L, "c")
        assertFalse(clock.needsPlace())
        assertEquals(clock, clock.withPlace(here))
    }

    @Test
    fun `the fakes behave as a phone without permission and no network`() {
        assertTrue(RecordingWeather().asked.isEmpty())
        assertEquals(LocationResult.PermissionDenied, kotlinx.coroutines.runBlocking { FixedLocator(LocationResult.PermissionDenied).locate() })
    }
}
