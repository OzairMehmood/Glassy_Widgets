package com.lumina.glasswidgets.app.data.weather

import com.lumina.glasswidgets.app.core.model.weather.CachedForecast
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.weather.WeatherException
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * One file per rounded location (shared by every widget there): provider id, fetch time, then the validated response.
 * A corrupt or foreign file reads as "no data" and is replaced by the next good fetch.
 */
class CachedWeatherRepository(
    private val dir: File,
    private val provider: WeatherProvider,
    private val io: CoroutineDispatcher,
    private val clock: () -> Long = System::currentTimeMillis,
) : WeatherRepository {
    private val locks = ConcurrentHashMap<String, Mutex>()
    private val failures = ConcurrentHashMap<String, Pair<Long, WeatherException>>()

    @Volatile private var blockedUntil = 0L

    private val _updates = MutableStateFlow(0)
    override val updates: StateFlow<Int> = _updates.asStateFlow()

    private fun file(place: WeatherPlace) = File(dir, "v1_${place.key}")

    override fun cached(place: WeatherPlace): CachedForecast? = runCatching {
        val (id, time, body) = file(place).readText().split('\n', limit = 3)
        if (id != provider.id) null else CachedForecast(provider.parseForecast(body), time.toLong())
    }.getOrNull()

    override suspend fun refresh(place: WeatherPlace, minAgeMillis: Long): Result<CachedForecast> = withContext(io) {
        locks.getOrPut(place.key) { Mutex() }.withLock {
            val now = clock()
            val old = cached(place)
            if (old != null && now - old.fetchedAt in 0 until minAgeMillis) return@withLock Result.success(old)
            if (now < blockedUntil) return@withLock Result.failure(WeatherException(WeatherFailure.RateLimited))
            failures[place.key]?.let { (at, e) -> if (now - at in 0 until RETRY_FLOOR_MILLIS) return@withLock Result.failure(e) }
            try {
                val body = provider.forecastBody(place)
                val fresh = CachedForecast(provider.parseForecast(body), now)
                write(place, "${provider.id}\n$now\n$body")
                failures.remove(place.key)
                _updates.update { it + 1 }
                Result.success(fresh)
            } catch (e: WeatherException) {
                if (e.failure == WeatherFailure.RateLimited) blockedUntil = now + RATE_LIMIT_PAUSE_MILLIS
                failures[place.key] = now to e
                Result.failure(e)
            }
        }
    }

    override suspend fun search(query: String): Result<List<WeatherPlace>> = withContext(io) {
        try { Result.success(provider.search(query.trim())) } catch (e: WeatherException) { Result.failure(e) }
    }

    /** A full disk only costs the cache: the fetched forecast is still returned. */
    private fun write(place: WeatherPlace, text: String) {
        runCatching {
            dir.mkdirs()
            val tmp = File(dir, "v1_${place.key}.tmp")
            tmp.writeText(text)
            if (!tmp.renameTo(file(place))) { file(place).writeText(text); tmp.delete() }
        }
    }

    private companion object {
        const val RETRY_FLOOR_MILLIS = 30_000L
        const val RATE_LIMIT_PAUSE_MILLIS = 15 * 60_000L
    }
}
