package com.lumina.glasswidgets.app.data.weather

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.TempUnit
import com.lumina.glasswidgets.app.core.model.design.WeatherLayout
import com.lumina.glasswidgets.app.core.model.design.WeatherSpec
import com.lumina.glasswidgets.app.core.model.design.WindUnit
import com.lumina.glasswidgets.app.core.model.design.fitLayoutToSize
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.weather.WeatherCondition
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.data.design.DesignCodec
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.weather.WeatherException
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.widget.engine.data.WeatherMath
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Everything runs against a fake transport; no test touches the network. */
class WeatherTest {
    @get:Rule val folder = TemporaryFolder()

    private val lahore = WeatherPlace("Lahore", 31.55, 74.34, "Punjab", "Pakistan")
    private val body = """{"timezone":"Asia/Karachi",
        "current":{"time":1000,"temperature_2m":0.0,"relative_humidity_2m":40,"apparent_temperature":null,"is_day":0,"weather_code":61,"wind_speed_10m":16.09344},
        "hourly":{"time":[2000,3000],"temperature_2m":[5.0,null],"weather_code":[0,1],"is_day":[1,1],"precipitation_probability":[30,null]},
        "daily":{"time":[0],"weather_code":[95],"temperature_2m_max":[10.0],"temperature_2m_min":[2.0]}}"""

    private var now = 1_000_000L
    private var calls = 0
    private var fail: WeatherFailure? = null
    private var response = body
    private val provider = OpenMeteoProvider { calls++; fail?.let { throw WeatherException(it) }; response }
    private fun repo(dir: File = folder.root) = CachedWeatherRepository(dir, provider, Dispatchers.Unconfined) { now }

    private fun failureOf(r: Result<*>) = (r.exceptionOrNull() as WeatherException).failure

    @Test fun parsingKeepsMissingValuesMissingAndDropsPartialRows() {
        val f = provider.parseForecast(body)
        assertEquals("Asia/Karachi", f.zoneId)
        assertEquals(0.0, f.current.tempC, 0.0)
        assertNull(f.current.feelsC)
        assertEquals(false, f.current.isDay)
        assertEquals(WeatherCondition.RAIN, f.current.condition)
        assertEquals(1, f.hourly.size)
        assertEquals(30, f.hourly.single().rainChance)
        assertEquals(WeatherCondition.THUNDERSTORM, f.daily.single().condition)
    }

    @Test fun invalidResponsesAreRejected() {
        listOf("", "<html>", "{}", body.replace("\"temperature_2m\":0.0,", ""), body.replace("Asia/Karachi", "Nowhere/City")).forEach {
            val r = runCatching { provider.parseForecast(it) }
            assertEquals(it, WeatherFailure.InvalidResponse, (r.exceptionOrNull() as WeatherException).failure)
        }
    }

    @Test fun conditionCodes() {
        assertEquals(WeatherCondition.CLEAR, WeatherCondition.fromCode(0))
        assertEquals(WeatherCondition.FOG, WeatherCondition.fromCode(48))
        assertEquals(WeatherCondition.SNOW_SHOWERS, WeatherCondition.fromCode(86))
        assertEquals(WeatherCondition.THUNDERSTORM_HAIL, WeatherCondition.fromCode(99))
        assertEquals(WeatherCondition.UNKNOWN, WeatherCondition.fromCode(1234))
    }

    @Test fun unitConversion() {
        assertEquals(32, WeatherMath.temp(0.0, TempUnit.FAHRENHEIT))
        assertEquals(-40, WeatherMath.temp(-40.0, TempUnit.FAHRENHEIT))
        assertEquals(21, WeatherMath.temp(21.4, TempUnit.CELSIUS))
        assertEquals(10, WeatherMath.wind(16.09344, WindUnit.MPH))
        assertEquals(16, WeatherMath.wind(16.09344, WindUnit.KMH))
    }

    @Test fun citySearchKeepsSameNamedCitiesApartAndAllowsNoResults() {
        val p = OpenMeteoProvider {
            """{"results":[{"name":"Paris","latitude":48.85341,"longitude":2.3488,"admin1":"Île-de-France","country":"France"},
               {"name":"Paris","latitude":33.66094,"longitude":-95.55551,"admin1":"Texas","country":"United States"}]}"""
        }
        val found = p.search("Paris")
        assertEquals(2, found.size)
        assertEquals(48.85, found[0].lat, 0.0)
        assertEquals("Texas, United States", found[1].region)
        assertTrue(OpenMeteoProvider { "{\"generationtime_ms\":1}" }.search("zz").isEmpty())
    }

    @Test fun cacheSurvivesRestartSharesByLocationAndRespectsMinimumAge() = runBlocking {
        assertTrue(repo().refresh(lahore).isSuccess)
        val again = repo()
        assertNotNull(again.cached(lahore))
        again.refresh(lahore.copy(name = "Another widget", lat = 31.5501))
        assertEquals(1, calls)
        now += 11 * 60_000
        again.refresh(lahore)
        assertEquals(2, calls)
    }

    @Test fun concurrentCallersShareOneRequest() = runBlocking {
        val repo = CachedWeatherRepository(folder.root, provider, Dispatchers.IO) { now }
        List(8) { async(Dispatchers.Default) { repo.refresh(lahore) } }.awaitAll().forEach { assertTrue(it.isSuccess) }
        assertEquals(1, calls)
    }

    @Test fun failuresAndBadDataNeverReplaceTheLastGoodForecast() = runBlocking {
        val repo = repo()
        repo.refresh(lahore)
        val saved = repo.cached(lahore)!!
        now += 3_600_000
        fail = WeatherFailure.Offline
        assertEquals(WeatherFailure.Offline, failureOf(repo.refresh(lahore)))
        assertEquals(saved, repo.cached(lahore))
        now += 60_000
        fail = null
        response = "{}"
        assertEquals(WeatherFailure.InvalidResponse, failureOf(repo.refresh(lahore)))
        assertEquals(saved, repo.cached(lahore))
    }

    @Test fun failedRequestsAreNotHammeredAndRateLimitsPauseEverything() = runBlocking {
        val repo = repo()
        fail = WeatherFailure.RateLimited
        repo.refresh(lahore)
        fail = null
        now += 60_000
        assertEquals(WeatherFailure.RateLimited, failureOf(repo.refresh(lahore.copy(lat = 10.0))))
        assertEquals(1, calls)
        now += 15 * 60_000
        fail = WeatherFailure.Server
        repo.refresh(lahore)
        repo.refresh(lahore)
        assertEquals(2, calls)
    }

    @Test fun corruptCacheReadsAsNoDataAndIsReplaced() = runBlocking {
        File(folder.root, "v1_${lahore.key}").writeText("garbage")
        val repo = repo()
        assertNull(repo.cached(lahore))
        assertTrue(repo.refresh(lahore).isSuccess)
        assertNotNull(repo.cached(lahore))
    }

    @Test fun staleAfterTwoMissedRefreshesAndNeverBeforeTwoHours() {
        val hour = 3_600_000L
        assertEquals(false, WeatherMath.isStale(0, 2 * hour, 30))
        assertTrue(WeatherMath.isStale(0, 2 * hour + 1, 30))
        assertEquals(false, WeatherMath.isStale(0, 6 * hour, 180))
    }

    private fun design(size: DesignSize = DesignSize.W4H2) = DesignDefaults.blank(DesignKind.WEATHER, size, 1L, "w")

    @Test fun configurationRoundTripsAndOldOrBadValuesFallBackToDefaults() {
        val spec = WeatherSpec(lahore, TempUnit.FAHRENHEIT, WindUnit.MPH, WeatherLayout.DAILY, showUpdated = true, refreshMinutes = 180)
        val d = design().with(spec)
        assertTrue(DesignRules.validate(d).isEmpty())
        assertEquals(spec, DesignCodec.decode(DesignCodec.encode(d))!!.weather)
        assertEquals(WeatherSpec(), design().copy(extras = emptyMap()).weather)
        assertNull(d.copy(extras = d.extras + ("w.lat" to "500")).weather.place)
        assertEquals(30, d.copy(extras = d.extras + ("w.refresh" to "1")).weather.refreshMinutes)
    }

    @Test fun independentWidgetsKeepTheirOwnUnits() {
        val a = design().with(WeatherSpec(lahore))
        val b = design().with(WeatherSpec(lahore, TempUnit.FAHRENHEIT))
        assertEquals(TempUnit.CELSIUS, a.weather.tempUnit)
        assertEquals(TempUnit.FAHRENHEIT, b.weather.tempUnit)
        assertEquals(a.weather.place!!.key, b.weather.place!!.key)
    }

    @Test fun layoutsFollowTheSize() {
        DesignKind.WEATHER.sizes.forEach { s -> assertTrue("$s", s in design(s).weather.layout.sizes) }
        val small = design().with(WeatherSpec(lahore, layout = WeatherLayout.DAILY)).copy(size = DesignSize.W2H1).fitLayoutToSize()
        assertEquals(WeatherLayout.CURRENT, small.weather.layout)
    }

    @Test fun schedulingUsesTheShortestIntervalAndNothingWithoutALocatedWidget() {
        assertNull(WeatherMath.intervalMinutes(listOf(design(), DesignDefaults.blank(DesignKind.BATTERY, DesignSize.W2H2, 1L))))
        val hourly = design().with(WeatherSpec(lahore))
        val half = design().with(WeatherSpec(lahore, refreshMinutes = 30))
        assertEquals(30, WeatherMath.intervalMinutes(listOf(hourly, half)))
    }
}
