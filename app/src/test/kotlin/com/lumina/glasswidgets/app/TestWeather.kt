package com.lumina.glasswidgets.app

import com.lumina.glasswidgets.app.core.model.weather.CachedForecast
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.weather.DeviceLocator
import com.lumina.glasswidgets.app.domain.weather.LocationResult
import com.lumina.glasswidgets.app.domain.weather.WeatherException
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow

/** Records what was asked for; never has a forecast. */
class RecordingWeather : WeatherRepository {
    val asked = mutableListOf<WeatherPlace>()
    override val updates = MutableStateFlow(0)
    override fun cached(place: WeatherPlace): CachedForecast? = null
    override suspend fun refresh(place: WeatherPlace, minAgeMillis: Long): Result<CachedForecast> {
        asked += place
        return Result.failure(WeatherException(WeatherFailure.Offline))
    }
    override suspend fun search(query: String): Result<List<WeatherPlace>> = Result.success(emptyList())
}

class FixedLocator(private val result: LocationResult) : DeviceLocator {
    override suspend fun locate() = result
}
