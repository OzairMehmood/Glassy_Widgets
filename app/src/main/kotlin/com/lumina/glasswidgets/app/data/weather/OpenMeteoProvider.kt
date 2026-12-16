package com.lumina.glasswidgets.app.data.weather

import com.lumina.glasswidgets.app.core.model.weather.CurrentWeather
import com.lumina.glasswidgets.app.core.model.weather.DayForecast
import com.lumina.glasswidgets.app.core.model.weather.Forecast
import com.lumina.glasswidgets.app.core.model.weather.HourForecast
import com.lumina.glasswidgets.app.core.model.weather.WeatherCondition
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.weather.WeatherException
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.time.ZoneId
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/** The provider seam: swap this to change weather vendors (for example to a paid, commercially licensed plan). */
interface WeatherProvider {
    val id: String

    /** Raw response body, so the cache stores exactly what was validated. Blocking. */
    fun forecastBody(place: WeatherPlace): String
    fun parseForecast(body: String): Forecast
    fun search(query: String): List<WeatherPlace>
}

/**
 * Open-Meteo (https://open-meteo.com/en/terms, checked 2026-12-16): no key; free for NON-COMMERCIAL use only
 * (no ads, subscriptions or promotion), under 10,000 calls/day; data CC BY 4.0 with a visible credit.
 */
class OpenMeteoProvider(private val get: (String) -> String = ::httpGet) : WeatherProvider {
    override val id = "open-meteo"

    override fun forecastBody(place: WeatherPlace): String = get(
        "https://api.open-meteo.com/v1/forecast?latitude=${place.lat}&longitude=${place.lon}" +
            "&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m" +
            "&hourly=temperature_2m,weather_code,is_day,precipitation_probability" +
            "&daily=weather_code,temperature_2m_max,temperature_2m_min" +
            "&timezone=auto&timeformat=unixtime&forecast_days=7&forecast_hours=24",
    )

    /** Anything missing that would have to be invented makes the whole response invalid; partial rows are dropped. */
    override fun parseForecast(body: String): Forecast = valid {
        val root = Json.parseToJsonElement(body).jsonObject
        val zone = root.getValue("timezone").jsonPrimitive.content.also { ZoneId.of(it) }
        val c = root.getValue("current").jsonObject
        val current = CurrentWeather(
            time = c.num("time")!!.roundToLong(), tempC = c.num("temperature_2m")!!, feelsC = c.num("apparent_temperature"),
            humidity = c.num("relative_humidity_2m")?.roundToInt(), windKmh = c.num("wind_speed_10m"),
            condition = WeatherCondition.fromCode(c.num("weather_code")!!.roundToInt()), isDay = c.num("is_day") != 0.0,
        )
        val h = root.getValue("hourly").jsonObject
        val hourly = h.getValue("time").jsonArray.indices.mapNotNull { i ->
            val t = h.at("time", i) ?: return@mapNotNull null
            val temp = h.at("temperature_2m", i) ?: return@mapNotNull null
            val code = h.at("weather_code", i) ?: return@mapNotNull null
            HourForecast(t.roundToLong(), temp, WeatherCondition.fromCode(code.roundToInt()), h.at("is_day", i) != 0.0, h.at("precipitation_probability", i)?.roundToInt())
        }
        val d = root.getValue("daily").jsonObject
        val daily = d.getValue("time").jsonArray.indices.mapNotNull { i ->
            val t = d.at("time", i) ?: return@mapNotNull null
            val hi = d.at("temperature_2m_max", i) ?: return@mapNotNull null
            val lo = d.at("temperature_2m_min", i) ?: return@mapNotNull null
            val code = d.at("weather_code", i) ?: return@mapNotNull null
            DayForecast(t.roundToLong(), WeatherCondition.fromCode(code.roundToInt()), hi, lo)
        }
        Forecast(zone, current, hourly, daily)
    }

    override fun search(query: String): List<WeatherPlace> {
        val body = get("https://geocoding-api.open-meteo.com/v1/search?count=10&language=en&format=json&name=" + URLEncoder.encode(query, "UTF-8"))
        return valid {
            val results = Json.parseToJsonElement(body).jsonObject["results"] as? JsonArray
            results.orEmpty().map { it.jsonObject }.mapNotNull { r ->
                fun text(k: String) = r[k]?.jsonPrimitive?.content.orEmpty()
                val lat = r.num("latitude") ?: return@mapNotNull null
                val lon = r.num("longitude") ?: return@mapNotNull null
                WeatherPlace(text("name"), coarse(lat), coarse(lon), text("admin1"), text("country"))
            }.distinct()
        }
    }

    private fun JsonObject.num(k: String): Double? = this[k]?.jsonPrimitive?.doubleOrNull
    private fun JsonObject.at(k: String, i: Int): Double? = (this[k] as? JsonArray)?.getOrNull(i)?.jsonPrimitive?.doubleOrNull
    private inline fun <T> valid(block: () -> T): T = try { block() } catch (e: Exception) { throw WeatherException(WeatherFailure.InvalidResponse, e) }
}

/** Two decimals, about 1 km. */
fun coarse(v: Double): Double = (v * 100).roundToInt() / 100.0

private const val TIMEOUT_MILLIS = 4_000
private const val MAX_BODY_CHARS = 512 * 1024

/** HTTPS only (cleartext is disabled in the manifest). URLs carry coordinates, so they are never logged. */
fun httpGet(url: String): String {
    var connection: HttpURLConnection? = null
    try {
        val c = (URL(url).openConnection() as HttpURLConnection).also { connection = it }
        c.connectTimeout = TIMEOUT_MILLIS
        c.readTimeout = TIMEOUT_MILLIS
        val code = c.responseCode
        if (code != 200) throw WeatherException(if (code == 429) WeatherFailure.RateLimited else WeatherFailure.Server)
        return c.inputStream.bufferedReader().use { r ->
            val out = StringBuilder()
            val buf = CharArray(8192)
            while (true) {
                val n = r.read(buf)
                if (n < 0) break
                out.append(buf, 0, n)
                if (out.length > MAX_BODY_CHARS) throw WeatherException(WeatherFailure.InvalidResponse)
            }
            out.toString()
        }
    } catch (e: IOException) {
        throw WeatherException(WeatherFailure.Offline, e)
    } finally {
        connection?.disconnect()
    }
}
