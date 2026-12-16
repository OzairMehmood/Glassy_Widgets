@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.lumina.glasswidgets.app.feature.create.presentation.weather

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.model.design.TempUnit
import com.lumina.glasswidgets.app.core.model.design.WeatherIconStyle
import com.lumina.glasswidgets.app.core.model.design.WeatherLayout
import com.lumina.glasswidgets.app.core.model.design.WeatherRefreshChoices
import com.lumina.glasswidgets.app.core.model.design.WeatherSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.WindUnit
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.weather.LocationResult
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.feature.create.presentation.components.ChoicePill
import com.lumina.glasswidgets.app.feature.create.presentation.components.GlassCard
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.SecondaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SectionLabel
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel
import com.lumina.glasswidgets.app.feature.create.presentation.studio.Edit
import com.lumina.glasswidgets.app.feature.create.presentation.studio.ToggleRow

internal data class WeatherActions(
    val onQuery: (String) -> Unit = {},
    val onRetrySearch: () -> Unit = {},
    val onPick: (WeatherPlace) -> Unit = {},
    val onUseDevice: () -> Unit = {},
    val onRefresh: (WeatherPlace) -> Unit = {},
)

/** Shared by Weather Studio and the Glass Studio Data tab. */
@Composable
internal fun WeatherSection(d: WidgetDesign, edit: Edit) {
    val vm: WeatherViewModel = activityViewModel()
    val state by vm.uiState.collectAsStateWithLifecycle()
    val myLocation = stringResource(R.string.weather_my_location)
    fun setPlace(p: WeatherPlace) = edit(null) { it.with(it.weather.copy(place = p)) }
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) vm.useDevice(myLocation, ::setPlace) else vm.permissionDenied()
    }
    val place = d.weather.place
    LaunchedEffect(place?.key) { if (place != null) vm.fetch(place) }
    WeatherControls(
        d, edit, state,
        WeatherActions(
            onQuery = vm::onQuery,
            onRetrySearch = vm::retrySearch,
            onPick = { vm.chosen(); setPlace(it) },
            // Already-granted permission returns at once without a dialog.
            onUseDevice = { permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
            onRefresh = { vm.fetch(it, manual = true) },
        ),
    )
}

@Composable
internal fun WeatherControls(d: WidgetDesign, edit: Edit, state: WeatherUiState, actions: WeatherActions) {
    val w = d.weather
    val colors = homeColors()
    fun set(change: (WeatherSpec) -> WeatherSpec) = edit(null) { it.with(change(it.weather)) }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(R.string.weather_location))
        w.place?.let { p ->
            Text(listOf(p.name, p.region).filter { it.isNotBlank() }.joinToString(", "), color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        }
        OutlinedTextField(state.query, actions.onQuery, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.weather_search)) }, singleLine = true)
        when {
            state.searching -> Status(stringResource(R.string.weather_searching))
            state.searchError != null -> {
                Status(stringResource(state.searchError.messageRes))
                SecondaryButton(stringResource(R.string.weather_retry), actions.onRetrySearch)
            }
            state.results?.isEmpty() == true -> Status(stringResource(R.string.weather_no_results))
        }
        state.results?.forEach { p ->
            GlassCard(Modifier.fillMaxWidth(), onClick = { actions.onPick(p) }) {
                Column(Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(12.dp)) {
                    Text(p.name, color = colors.textPrimary, fontWeight = FontWeight.Medium)
                    Text(p.region, color = colors.textSecondary, fontSize = 13.sp)
                }
            }
        }
        SecondaryButton(stringResource(if (state.locating) R.string.weather_locating else R.string.weather_use_device), actions.onUseDevice, enabled = !state.locating)
        when (state.locationError) {
            LocationResult.PermissionDenied -> Status(stringResource(R.string.weather_denied))
            LocationResult.Disabled -> Status(stringResource(R.string.weather_disabled))
            LocationResult.Unavailable -> Status(stringResource(R.string.weather_no_fix))
            is LocationResult.Found, null -> Unit
        }
        Note(stringResource(R.string.weather_privacy))
        w.place?.let { p ->
            if (state.loading) Status(stringResource(R.string.weather_loading))
            state.forecastError?.let { Status(stringResource(it.messageRes)) }
            SecondaryButton(stringResource(R.string.weather_refresh_now), { actions.onRefresh(p) }, enabled = !state.loading)
        }

        SectionLabel(stringResource(R.string.weather_temp_unit))
        Pills {
            TempUnit.entries.forEach { u -> ChoicePill(if (u == TempUnit.CELSIUS) "°C" else "°F", w.tempUnit == u, { set { it.copy(tempUnit = u) } }) }
        }
        SectionLabel(stringResource(R.string.weather_layout))
        Pills {
            WeatherLayout.entries.filter { d.size in it.sizes }.forEach { l -> ChoicePill(stringResource(l.labelRes), w.layout == l, { set { it.copy(layout = l) } }) }
        }

        SectionLabel(stringResource(R.string.weather_info))
        // Only what the chosen layout and size actually draw.
        if (w.layout == WeatherLayout.DETAILED) {
            SectionLabel(stringResource(R.string.weather_wind_unit))
            Pills {
                WindUnit.entries.forEach { u -> ChoicePill(if (u == WindUnit.KMH) "km/h" else "mph", w.windUnit == u, { set { it.copy(windUnit = u) } }) }
            }
            ToggleRow(R.string.weather_show_feels, w.showFeels) { v -> set { it.copy(showFeels = v) } }
            ToggleRow(R.string.weather_show_humidity, w.showHumidity) { v -> set { it.copy(showHumidity = v) } }
            ToggleRow(R.string.weather_show_wind, w.showWind) { v -> set { it.copy(showWind = v) } }
            ToggleRow(R.string.weather_show_rain, w.showRain) { v -> set { it.copy(showRain = v) } }
        }
        val rows = d.size.rows
        if (w.layout == WeatherLayout.DETAILED || (w.layout == WeatherLayout.CURRENT && rows > 1)) {
            ToggleRow(R.string.weather_show_hilo, w.showHighLow) { v -> set { it.copy(showHighLow = v) } }
        }
        if (rows > 1) ToggleRow(R.string.weather_show_updated, w.showUpdated) { v -> set { it.copy(showUpdated = v) } }
        SectionLabel(stringResource(R.string.weather_icon))
        Pills {
            WeatherIconStyle.entries.forEach { s ->
                ChoicePill(stringResource(if (s == WeatherIconStyle.COLOUR) R.string.weather_icon_colour else R.string.weather_icon_mono), w.icon == s, { set { it.copy(icon = s) } })
            }
        }

        SectionLabel(stringResource(R.string.weather_refresh_every))
        Pills {
            WeatherRefreshChoices.forEach { m ->
                val label = when (m) { 30 -> R.string.weather_every_30; 60 -> R.string.weather_every_60; else -> R.string.weather_every_180 }
                ChoicePill(stringResource(label), w.refreshMinutes == m, { set { it.copy(refreshMinutes = m) } })
            }
        }
        Note(stringResource(R.string.weather_refresh_note))
    }
}

@Composable
private fun Pills(content: @Composable () -> Unit) =
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }

/** Announced by TalkBack when it changes. */
@Composable
private fun Status(text: String) = Note(text, Modifier.semantics { liveRegion = LiveRegionMode.Polite })

private val WeatherFailure.messageRes: Int
    get() = when (this) {
        WeatherFailure.Offline -> R.string.weather_error_offline
        WeatherFailure.RateLimited -> R.string.weather_error_rate
        WeatherFailure.Server -> R.string.weather_error_server
        WeatherFailure.InvalidResponse -> R.string.weather_error_invalid
    }

private val WeatherLayout.labelRes: Int
    get() = when (this) {
        WeatherLayout.CURRENT -> R.string.weather_layout_current
        WeatherLayout.HOURLY -> R.string.weather_layout_hourly
        WeatherLayout.DAILY -> R.string.weather_layout_daily
        WeatherLayout.DETAILED -> R.string.weather_layout_detailed
    }
