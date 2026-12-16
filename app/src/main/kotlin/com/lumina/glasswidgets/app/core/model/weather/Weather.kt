package com.lumina.glasswidgets.app.core.model.weather

import java.util.Locale

/** A forecast location. Coordinates are kept to 2 decimals (about 1 km): all weather needs, and less to disclose. */
data class WeatherPlace(
    val name: String,
    val lat: Double,
    val lon: Double,
    val admin: String = "",
    val country: String = "",
    /** Taken from the device once; it does not follow the user afterwards. */
    val fromDevice: Boolean = false,
) {
    val key: String get() = String.format(Locale.ROOT, "%.2f_%.2f", lat, lon)
    val region: String get() = listOf(admin, country).filter { it.isNotBlank() }.joinToString(", ")
}

/** WMO weather interpretation codes, as documented by Open-Meteo. */
enum class WeatherCondition {
    CLEAR, MAINLY_CLEAR, PARTLY_CLOUDY, OVERCAST, FOG, DRIZZLE, FREEZING_DRIZZLE, RAIN, FREEZING_RAIN, SNOW,
    RAIN_SHOWERS, SNOW_SHOWERS, THUNDERSTORM, THUNDERSTORM_HAIL, UNKNOWN;

    companion object {
        fun fromCode(code: Int): WeatherCondition = when (code) {
            0 -> CLEAR
            1 -> MAINLY_CLEAR
            2 -> PARTLY_CLOUDY
            3 -> OVERCAST
            45, 48 -> FOG
            51, 53, 55 -> DRIZZLE
            56, 57 -> FREEZING_DRIZZLE
            61, 63, 65 -> RAIN
            66, 67 -> FREEZING_RAIN
            71, 73, 75, 77 -> SNOW
            80, 81, 82 -> RAIN_SHOWERS
            85, 86 -> SNOW_SHOWERS
            95, 97 -> THUNDERSTORM
            96, 99 -> THUNDERSTORM_HAIL
            else -> UNKNOWN
        }
    }
}

// Internal units are always Celsius and km/h; conversion happens at presentation. Null means "not reported", never zero.
data class CurrentWeather(
    val time: Long, val tempC: Double, val feelsC: Double?, val humidity: Int?, val windKmh: Double?,
    val condition: WeatherCondition, val isDay: Boolean,
)
data class HourForecast(val time: Long, val tempC: Double, val condition: WeatherCondition, val isDay: Boolean, val rainChance: Int?)
data class DayForecast(val time: Long, val condition: WeatherCondition, val highC: Double, val lowC: Double)

/** Times are epoch seconds; [zoneId] is the location's time zone. */
data class Forecast(val zoneId: String, val current: CurrentWeather, val hourly: List<HourForecast>, val daily: List<DayForecast>)

data class CachedForecast(val forecast: Forecast, /** epoch millis */ val fetchedAt: Long)

/** What a renderer is allowed to show. [Sample] is always labelled as such. */
sealed interface WeatherContent {
    data object Sample : WeatherContent
    data object NoLocation : WeatherContent
    data object Unavailable : WeatherContent
    data class Ready(val data: CachedForecast, val stale: Boolean) : WeatherContent
}
