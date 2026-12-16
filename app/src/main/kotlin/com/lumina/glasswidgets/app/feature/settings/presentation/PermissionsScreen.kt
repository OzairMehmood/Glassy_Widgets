package com.lumina.glasswidgets.app.feature.settings.presentation

import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import android.Manifest
import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import android.text.format.DateUtils
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry
import com.lumina.glasswidgets.app.widget.music.openMusicAccessSettings
import kotlinx.coroutines.launch

/** What the screen's buttons do; every one is a user tap. */
internal class PermissionsActions(
    val onBack: () -> Unit = {},
    val onAllowLocation: () -> Unit = {},
    val onAppSettings: () -> Unit = {},
    val onLocationSettings: () -> Unit = {},
    val onMusicSettings: () -> Unit = {},
    val onBatterySettings: () -> Unit = {},
    val onRefresh: () -> Unit = {},
    val onRetry: () -> Unit = {},
    val onManage: () -> Unit = {},
    val onConfigure: (DesignKind, String) -> Unit = { _, _ -> },
)

@Composable
internal fun PermissionsRoute(
    section: SettingsEntry,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onManage: () -> Unit,
    onConfigure: (DesignKind, String) -> Unit,
) {
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    val viewModel = remember(activity) { ViewModelProvider(activity)[PermissionsViewModel::class.java] }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val unavailable = stringResource(R.string.permissions_settings_unavailable)

    fun reload() = viewModel.reload(context.locationAccess(), context.batteryState())
    fun report(opened: Boolean) {
        if (!opened) scope.launch { snackbar.showSnackbar(unavailable) }
    }
    val appSettings = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
    // The same runtime request as the weather screen's "Use my location", only on a tap.
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { reload() }

    LifecycleResumeEffect(viewModel) {
        reload()
        onPauseOrDispose {}
    }

    PermissionsScreen(
        state, section, reduceMotion, snackbar,
        PermissionsActions(
            onBack = onBack,
            onAllowLocation = { permission.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
            onAppSettings = { report(context.open(appSettings)) },
            onLocationSettings = { report(context.open(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))) },
            onMusicSettings = { report(openMusicAccessSettings(context)) },
            // The settings list only: asking for an exemption is never done.
            onBatterySettings = { report(context.open(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS), appSettings)) },
            onRefresh = viewModel::refreshWidgets,
            onRetry = viewModel::retry,
            onManage = onManage,
            onConfigure = onConfigure,
        ),
    )
}

private fun Context.open(vararg intents: Intent): Boolean = intents.any { runCatching { startActivity(it) }.isSuccess }

private fun Context.granted(permission: String) = ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED

private fun Context.locationAccess(): LocationAccess? = runCatching {
    val manager = getSystemService(LocationManager::class.java)
    val available = packageManager.hasSystemFeature(PackageManager.FEATURE_LOCATION) && manager != null &&
        LocationManagerCompat.isLocationEnabled(manager)
    locationAccess(available, granted(Manifest.permission.ACCESS_FINE_LOCATION), granted(Manifest.permission.ACCESS_COARSE_LOCATION))
}.getOrNull()

private fun Context.batteryState(): BatteryState? {
    val restricted = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
        runCatching { getSystemService(ActivityManager::class.java).isBackgroundRestricted }.getOrDefault(false)
    val ignoring = runCatching { getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName) }.getOrNull()
    return batteryState(restricted, ignoring)
}

/** Index of the Performance block in the list below. */
private const val PERFORMANCE_ITEM = 2

/** Stateless Permissions and Widget performance screen (Screen 31). */
@Composable
internal fun PermissionsScreen(
    state: PermissionsUiState,
    section: SettingsEntry,
    reduceMotion: Boolean,
    snackbar: SnackbarHostState,
    actions: PermissionsActions,
) {
    val list = rememberLazyListState(if (section == SettingsEntry.Performance) PERFORMANCE_ITEM else 0)
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background, snackbarHost = { SnackbarHost(snackbar) }, bottomBar = { BottomBanner(AdsConfig.PERMISSIONS_BANNER) }) { inner ->
            Box(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    Modifier.widthIn(max = 640.dp).fillMaxSize(),
                    state = list,
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    item { Header(actions.onBack, R.string.permissions_eyebrow, R.string.permissions_title, R.string.permissions_subtitle) }
                    item { Permissions(state, actions) }
                    item { Performance(state, reduceMotion, actions) }
                    item { AdNative(AdsConfig.PERMISSIONS_NATIVE) }
                }
            }
        }
    }
}

@Composable
internal fun Header(onBack: () -> Unit, eyebrow: Int, title: Int, subtitle: Int) {
    val colors = homeColors()
    val back = stringResource(R.string.settings_back_cd)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Box(
            Modifier.size(GlassySize.MinTouchTarget).pressable(onClick = onBack).semantics { contentDescription = back },
            contentAlignment = Alignment.CenterStart,
        ) { GlyphIcon(Glyph.Arrow, colors.textPrimary, Modifier.rotate(180f)) }
        Text(stringResource(eyebrow), color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
        Text(
            stringResource(title), Modifier.semantics { heading() },
            color = colors.textPrimary, fontSize = 31.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold,
        )
        Text(stringResource(subtitle), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

@Composable
private fun SectionTitle(title: Int) = Text(
    stringResource(title), Modifier.semantics { heading() },
    color = homeColors().textPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
)

@Composable
internal fun Panel(title: String?, content: @Composable () -> Unit) {
    val colors = homeColors()
    val shape = RoundedCornerShape(22.dp)
    Column(
        Modifier.fillMaxWidth().clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (title != null) Text(title, Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}

@Composable
internal fun Body(text: String) = Text(text, color = homeColors().textSecondary, fontSize = 13.sp, lineHeight = 18.sp)

/** A state in words (never colour alone), announced when it changes. */
@Composable
internal fun Status(text: String) = Text(
    text, Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    color = homeColors().textPrimary, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
)

@Composable
internal fun Primary(label: Int, onClick: () -> Unit, enabled: Boolean = true) =
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = GlassySize.MinTouchTarget), enabled = enabled) { Text(stringResource(label)) }

@Composable
internal fun Secondary(label: String, onClick: () -> Unit) =
    OutlinedButton(onClick, Modifier.fillMaxWidth().heightIn(min = GlassySize.MinTouchTarget)) { Text(label) }

@Composable
private fun Permissions(state: PermissionsUiState, actions: PermissionsActions) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(R.string.settings_permissions)
        Panel(stringResource(R.string.permissions_location)) {
            Status(
                stringResource(
                    when (state.location) {
                        LocationAccess.GRANTED -> R.string.permissions_location_granted
                        LocationAccess.APPROXIMATE -> R.string.permissions_location_approximate
                        LocationAccess.DENIED -> R.string.permissions_location_denied
                        LocationAccess.UNAVAILABLE -> R.string.permissions_location_unavailable
                        null -> R.string.permissions_unknown
                    },
                ),
            )
            Body(stringResource(R.string.permissions_location_body))
            if (state.location == LocationAccess.DENIED) Primary(R.string.permissions_location_allow, actions.onAllowLocation)
            if (state.location == LocationAccess.UNAVAILABLE) {
                Secondary(stringResource(R.string.permissions_location_settings), actions.onLocationSettings)
            }
            Secondary(stringResource(R.string.permissions_app_settings), actions.onAppSettings)
        }
        Panel(stringResource(R.string.permissions_music)) {
            val access = state.music
            if (access == null) {
                Status(stringResource(R.string.permissions_unknown))
            } else {
                Status(stringResource(if (access == MusicAccess.DENIED) R.string.permissions_music_access_off else R.string.permissions_music_access_on))
                Status(stringResource(if (access == MusicAccess.GRANTED) R.string.permissions_listener_connected else R.string.permissions_listener_disconnected))
            }
            Body(stringResource(R.string.permissions_music_body))
            if (access == MusicAccess.DISCONNECTED) Body(stringResource(R.string.permissions_listener_hint))
            Secondary(stringResource(R.string.permissions_music_settings), actions.onMusicSettings)
        }
        Panel(stringResource(R.string.permissions_photos)) {
            Body(stringResource(R.string.permissions_photos_body))
        }
    }
}

@Composable
private fun Performance(state: PermissionsUiState, reduceMotion: Boolean, actions: PermissionsActions) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(R.string.settings_performance)
        Body(stringResource(R.string.performance_limits))
        Panel(stringResource(R.string.performance_battery)) {
            Status(
                stringResource(
                    when (state.battery) {
                        BatteryState.RESTRICTED -> R.string.performance_battery_restricted
                        BatteryState.OPTIMIZED -> R.string.performance_battery_optimized
                        BatteryState.UNRESTRICTED -> R.string.performance_battery_unrestricted
                        null -> R.string.permissions_unknown
                    },
                ),
            )
            Body(stringResource(R.string.performance_battery_body))
            Secondary(stringResource(R.string.performance_battery_settings), actions.onBatterySettings)
        }
        when (val report = state.report) {
            Report.Loading ->
                if (reduceMotion) Status(stringResource(R.string.performance_loading))
                else Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            Report.Failed -> Panel(stringResource(R.string.performance_diagnostics)) {
                Status(stringResource(R.string.performance_load_failed))
                Primary(R.string.performance_retry, actions.onRetry)
            }
            is Report.Ready -> {
                WeatherRefresh(report.data, actions)
                Refresh(report.data, state, actions)
                DiagnosticsPanel(report.data, state.music, actions)
            }
        }
    }
}

@Composable
private fun WeatherRefresh(data: Diagnostics, actions: PermissionsActions) {
    Panel(stringResource(R.string.performance_weather)) {
        Body(stringResource(if (data.weatherDesigns.isEmpty()) R.string.performance_weather_none else R.string.performance_weather_body))
        data.weatherDesigns.forEach { row ->
            Status(row.name)
            Body(
                listOf(
                    pluralStringResource(R.plurals.performance_every_minutes, row.minutes, row.minutes),
                    row.places.joinToString().ifEmpty { stringResource(R.string.performance_no_place) },
                    pluralStringResource(R.plurals.settings_widget_count, row.installed, row.installed),
                ).joinToString(" · "),
            )
            val label = if (row.kind == DesignKind.FUSION) R.string.performance_edit_fusion else R.string.performance_edit_weather
            Secondary(stringResource(label, row.name)) { actions.onConfigure(row.kind, row.designId) }
        }
    }
}

@Composable
private fun Refresh(data: Diagnostics, state: PermissionsUiState, actions: PermissionsActions) {
    Panel(stringResource(R.string.performance_refresh)) {
        Body(stringResource(R.string.performance_refresh_body))
        val label = if (state.refreshing) R.string.performance_refreshing else R.string.performance_refresh_button
        Primary(label, actions.onRefresh, enabled = !state.refreshing && data.installed > 0)
        when (val outcome = state.outcome) {
            null -> Unit
            RefreshOutcome.Failed -> Status(stringResource(R.string.performance_refresh_failed))
            is RefreshOutcome.Requested -> {
                Status(pluralStringResource(R.plurals.performance_requested, outcome.widgets, outcome.widgets))
                outcome.problems.forEach {
                    Body(stringResource(R.string.performance_weather_failed, it.place, stringResource(it.failure.labelRes)))
                }
            }
        }
    }
}

private val WeatherFailure.labelRes: Int
    get() = when (this) {
        WeatherFailure.Offline -> R.string.performance_failure_offline
        WeatherFailure.RateLimited -> R.string.performance_failure_limited
        WeatherFailure.Server, WeatherFailure.InvalidResponse -> R.string.performance_failure_server
    }

@Composable
private fun DiagnosticsPanel(data: Diagnostics, music: MusicAccess?, actions: PermissionsActions) {
    Panel(stringResource(R.string.performance_diagnostics)) {
        Status(pluralStringResource(R.plurals.settings_widget_count, data.installed, data.installed))
        Body(stringResource(R.string.performance_unconfigured, data.unconfigured))
        Body(stringResource(R.string.performance_missing_design, data.missingDesign))
        data.places.forEach { place ->
            val at = place.fetchedAt
            Body(
                if (at == null) stringResource(R.string.performance_no_forecast, place.name)
                else stringResource(R.string.performance_fetched, place.name, DateUtils.getRelativeTimeSpanString(at).toString()),
            )
        }
        if (data.weatherWithoutPlace > 0) Body(stringResource(R.string.performance_without_place, data.weatherWithoutPlace))
        if (data.musicWidgets > 0 && music != null && music != MusicAccess.GRANTED) {
            Body(stringResource(R.string.performance_music_blocked, data.musicWidgets))
        }
        Body(stringResource(R.string.performance_diagnostics_note))
        Secondary(stringResource(R.string.performance_manage), actions.onManage)
    }
}
