package com.lumina.glasswidgets.app.feature.settings.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.common.dispatcher.Dispatcher
import com.lumina.glasswidgets.app.core.common.dispatcher.GlassyDispatchers
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import com.lumina.glasswidgets.app.domain.design.reconcileInstalled
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import com.lumina.glasswidgets.app.domain.weather.WeatherException
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal enum class LocationAccess { GRANTED, APPROXIMATE, DENIED, UNAVAILABLE }

/** [available]: the device has location and it is switched on. */
internal fun locationAccess(available: Boolean, fine: Boolean, coarse: Boolean) = when {
    !available -> LocationAccess.UNAVAILABLE
    fine -> LocationAccess.GRANTED
    coarse -> LocationAccess.APPROXIMATE
    else -> LocationAccess.DENIED
}

internal enum class BatteryState { RESTRICTED, OPTIMIZED, UNRESTRICTED }

/** Null when Android could not be asked. */
internal fun batteryState(backgroundRestricted: Boolean, ignoringOptimizations: Boolean?) = when {
    backgroundRestricted -> BatteryState.RESTRICTED
    ignoringOptimizations == null -> null
    ignoringOptimizations -> BatteryState.UNRESTRICTED
    else -> BatteryState.OPTIMIZED
}

/** A saved design with weather in it. [minutes] is the requested interval, never a guarantee. */
internal data class WeatherDesignRow(
    val designId: String,
    val name: String,
    val kind: DesignKind,
    val minutes: Int,
    val places: List<String>,
    val installed: Int,
)

/** [fetchedAt] is the only real update time the app has; null means no forecast is stored. */
internal data class PlaceStatus(val name: String, val fetchedAt: Long?)

internal data class Diagnostics(
    val installed: Int,
    val unconfigured: Int,
    val missingDesign: Int,
    val places: List<PlaceStatus>,
    val weatherWithoutPlace: Int,
    val musicWidgets: Int,
    val weatherDesigns: List<WeatherDesignRow>,
)

internal sealed interface Report {
    data object Loading : Report
    data object Failed : Report
    data class Ready(val data: Diagnostics) : Report
}

internal data class WeatherProblem(val place: String, val failure: WeatherFailure)

/** The result of the last "Refresh installed widgets". A request, never proof that a launcher drew anything. */
internal sealed interface RefreshOutcome {
    data class Requested(val widgets: Int, val problems: List<WeatherProblem>) : RefreshOutcome
    data object Failed : RefreshOutcome
}

@Immutable
internal data class PermissionsUiState(
    val location: LocationAccess? = null,
    val music: MusicAccess? = null,
    val battery: BatteryState? = null,
    val report: Report = Report.Loading,
    val refreshing: Boolean = false,
    val outcome: RefreshOutcome? = null,
)

@HiltViewModel
internal class PermissionsViewModel @Inject constructor(
    private val designs: DesignRepository,
    private val bindings: WidgetBindingRepository,
    private val widgets: InstalledWidgets,
    private val weather: WeatherRepository,
    private val music: MusicRepository,
    @Dispatcher(GlassyDispatchers.IO) private val io: CoroutineDispatcher,
) : ViewModel() {

    private val state = MutableStateFlow(PermissionsUiState())
    val uiState = state.asStateFlow()
    private var loading: Job? = null

    init {
        // The listener can connect a moment after the user returns from Android settings.
        viewModelScope.launch { music.state.drop(1).collect { m -> state.update { it.copy(music = m.access) } } }
    }

    /** Called on every resume: access, battery and widgets all change in system screens. */
    fun reload(location: LocationAccess?, battery: BatteryState?) {
        state.update { it.copy(location = location, battery = battery) }
        load()
    }

    fun retry() {
        state.update { it.copy(report = Report.Loading) }
        load()
    }

    private fun load() {
        loading?.cancel()
        loading = viewModelScope.launch {
            val access = attempt { withContext(io) { music.refresh().access } }
            state.update { it.copy(music = access) }
            val report = attempt { withContext(io) { diagnostics() } }
            state.update { it.copy(report = report?.let(Report::Ready) ?: Report.Failed) }
        }
    }

    private suspend fun installed() =
        reconcileInstalled(bindings.bindings.first(), widgets.liveIds(), designs.designs.first())

    private fun WidgetDesign.weatherParts() = parts().filter { it.kind == DesignKind.WEATHER }

    private fun places(list: List<WidgetDesign>): List<WeatherPlace> =
        list.flatMap { it.weatherParts() }.mapNotNull { it.weather.place }.distinctBy { it.key }

    private suspend fun diagnostics(): Diagnostics {
        designs.reload().getOrThrow()
        val summary = installed()
        val hosted = summary.instances.map { it.design }
        val perDesign = hosted.groupingBy { it.id }.eachCount()
        val rows = designs.designs.first().mapNotNull { d ->
            val parts = d.weatherParts().ifEmpty { return@mapNotNull null }
            WeatherDesignRow(
                d.id, d.name, d.kind, parts.minOf { it.weather.refreshMinutes },
                parts.mapNotNull { it.weather.place?.name }.distinct(), perDesign[d.id] ?: 0,
            )
        }
        return Diagnostics(
            installed = summary.instances.size,
            unconfigured = summary.unbound.count { it.missingDesignId == null },
            missingDesign = summary.unbound.count { it.missingDesignId != null },
            places = places(hosted).map { PlaceStatus(it.name, weather.cached(it)?.fetchedAt) },
            weatherWithoutPlace = hosted.count { d -> d.weatherParts().any { it.weather.place == null } },
            musicWidgets = hosted.count { d -> d.parts().any { it.kind == DesignKind.MUSIC } },
            weatherDesigns = rows,
        )
    }

    /** One weather request per place (the repository rate-limits it), then every widget is redrawn. */
    fun refreshWidgets() {
        if (state.value.refreshing) return
        state.update { it.copy(refreshing = true, outcome = null) }
        viewModelScope.launch {
            val outcome = attempt {
                withContext(io) {
                    val hosted = installed().instances
                    val problems = places(hosted.map { it.design }).mapNotNull { place ->
                        val error = weather.refresh(place, WeatherRepository.MANUAL_MIN_AGE_MILLIS).exceptionOrNull()
                        error?.let { WeatherProblem(place.name, (it as? WeatherException)?.failure ?: WeatherFailure.Server) }
                    }
                    widgets.refreshAll()
                    RefreshOutcome.Requested(hosted.size, problems)
                }
            }
            state.update { it.copy(refreshing = false, outcome = outcome ?: RefreshOutcome.Failed) }
            load()
        }
    }

    private suspend fun <T> attempt(read: suspend () -> T): T? = try {
        read()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        null
    }
}
