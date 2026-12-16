package com.lumina.glasswidgets.app.feature.create.presentation.weather

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.weather.DeviceLocator
import com.lumina.glasswidgets.app.domain.weather.LocationResult
import com.lumina.glasswidgets.app.domain.weather.WeatherException
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
internal data class WeatherUiState(
    val query: String = "",
    val searching: Boolean = false,
    /** Null = no finished search for [query]. */
    val results: List<WeatherPlace>? = null,
    val searchError: WeatherFailure? = null,
    val locating: Boolean = false,
    val locationError: LocationResult? = null,
    val loading: Boolean = false,
    val forecastError: WeatherFailure? = null,
)

/** City search, device location and on-demand fetches. The chosen place itself lives in the design being edited. */
@HiltViewModel
internal class WeatherViewModel @Inject constructor(
    private val repo: WeatherRepository,
    private val locator: DeviceLocator,
) : ViewModel() {
    private val _state = MutableStateFlow(WeatherUiState())
    val uiState: StateFlow<WeatherUiState> = _state.asStateFlow()
    private var searchJob: Job? = null
    private var fetchJob: Job? = null

    fun onQuery(text: String) {
        val query = text.take(80)
        searchJob?.cancel()
        _state.update { it.copy(query = query, searching = false, results = null, searchError = null) }
        if (query.trim().length >= 2) search(query, DEBOUNCE_MILLIS)
    }

    fun retrySearch() { searchJob?.cancel(); search(_state.value.query, 0) }

    private fun search(query: String, wait: Long) {
        searchJob = viewModelScope.launch {
            delay(wait)
            _state.update { it.copy(searching = true, searchError = null) }
            val result = repo.search(query)
            _state.update { it.copy(searching = false, results = result.getOrNull(), searchError = result.failure()) }
        }
    }

    /** The user picked a search result. */
    fun chosen() { searchJob?.cancel(); _state.update { it.copy(query = "", searching = false, results = null, searchError = null, locationError = null) } }

    fun fetch(place: WeatherPlace, manual: Boolean = false) {
        fetchJob?.cancel()
        _state.update { it.copy(loading = true, forecastError = null) }
        fetchJob = viewModelScope.launch {
            val result = repo.refresh(place, if (manual) WeatherRepository.MANUAL_MIN_AGE_MILLIS else WeatherRepository.DEFAULT_MIN_AGE_MILLIS)
            _state.update { it.copy(loading = false, forecastError = result.failure()) }
        }
    }

    fun permissionDenied() = _state.update { it.copy(locationError = LocationResult.PermissionDenied) }

    /** Call once permission is granted. [name] labels the place (there is no reverse geocoding). */
    fun useDevice(name: String, onFound: (WeatherPlace) -> Unit) {
        if (_state.value.locating) return
        _state.update { it.copy(locating = true, locationError = null) }
        viewModelScope.launch {
            val result = locator.locate()
            _state.update { it.copy(locating = false, locationError = result.takeIf { r -> r !is LocationResult.Found }) }
            if (result is LocationResult.Found) {
                val place = WeatherPlace(name, result.lat, result.lon, fromDevice = true)
                onFound(place)
                fetch(place)
            }
        }
    }

    private fun Result<*>.failure(): WeatherFailure? = exceptionOrNull()?.let { (it as? WeatherException)?.failure ?: WeatherFailure.Server }

    companion object { const val DEBOUNCE_MILLIS = 400L }
}
