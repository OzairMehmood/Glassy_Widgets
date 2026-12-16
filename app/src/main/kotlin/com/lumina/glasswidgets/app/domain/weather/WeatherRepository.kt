package com.lumina.glasswidgets.app.domain.weather

import com.lumina.glasswidgets.app.core.model.weather.CachedForecast
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import kotlinx.coroutines.flow.StateFlow

enum class WeatherFailure { Offline, RateLimited, Server, InvalidResponse }

class WeatherException(val failure: WeatherFailure, cause: Throwable? = null) : Exception(failure.name, cause)

/** Failures are always [WeatherException]s; a failed call never changes the cache. */
interface WeatherRepository {
    /** Bumped after every successful fetch, so previews can redraw. */
    val updates: StateFlow<Int>

    /** Last valid forecast for [place], or null. Small blocking file read. */
    fun cached(place: WeatherPlace): CachedForecast?

    /** Returns the cache while it is younger than [minAgeMillis]; otherwise fetches once, however many callers wait. */
    suspend fun refresh(place: WeatherPlace, minAgeMillis: Long = DEFAULT_MIN_AGE_MILLIS): Result<CachedForecast>

    suspend fun search(query: String): Result<List<WeatherPlace>>

    companion object {
        const val DEFAULT_MIN_AGE_MILLIS = 10 * 60_000L
        const val MANUAL_MIN_AGE_MILLIS = 15_000L
    }
}

sealed interface LocationResult {
    data class Found(val lat: Double, val lon: Double) : LocationResult
    data object Disabled : LocationResult
    data object PermissionDenied : LocationResult
    data object Unavailable : LocationResult
}

/** One-shot, approximate, foreground-only device location. */
interface DeviceLocator {
    suspend fun locate(): LocationResult
}
