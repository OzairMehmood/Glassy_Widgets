package com.lumina.glasswidgets.app.widget.config

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.consumeWindowInsets
import com.lumina.glasswidgets.app.core.ads.Ads
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.domain.weather.UseDeviceLocation
import com.lumina.glasswidgets.app.domain.weather.needsPlace
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.rememberLauncherForActivityResult
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import com.lumina.glasswidgets.app.isDark
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WidgetConfigViewModel @Inject constructor(
    repo: DesignRepository,
    private val bindings: WidgetBindingRepository,
    themes: ThemePreferenceRepository,
    private val useDeviceLocation: UseDeviceLocation,
    @ApplicationContext private val context: Context,
) : ViewModel() {
    /** null = still loading. Only saved designs of supported categories can be placed. */
    val designs = repo.designs.map<List<WidgetDesign>, List<WidgetDesign>?> { l -> l.filter { it.kind.supported }.sortedByDescending { it.updatedAt } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val appearance = themes.appearance.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Appearance())

    /** A pin request already named a design: bind it without asking again. */
    fun claimPinned(widgetId: Int, onBound: () -> Unit) {
        viewModelScope.launch { bindings.claimPending(System.currentTimeMillis())?.let { bind(widgetId, it); onBound() } }
    }

    fun choose(widgetId: Int, designId: String, placeName: String, onDone: () -> Unit) {
        viewModelScope.launch { useDeviceLocation(designId, placeName); bind(widgetId, designId); onDone() }
    }

    private suspend fun bind(widgetId: Int, designId: String) {
        bindings.bind(widgetId, designId)
        ClockWidgetProvider.refresh(context, AppWidgetManager.getInstance(context), widgetId)
        com.lumina.glasswidgets.app.widget.schedule.RefreshScheduler.reschedule(context)
    }
}

/**
 * Launched by the launcher when Glassy is added from the widget picker. Receives the real appWidgetId, lets the user pick a
 * saved design, binds exactly that instance and returns RESULT_OK. Back or cancel returns RESULT_CANCELED, so the launcher
 * drops the instance and nothing stays bound.
 */
@AndroidEntryPoint
class WidgetConfigActivity : ComponentActivity() {
    private val vm: WidgetConfigViewModel by viewModels()
    private var widgetId = AppWidgetManager.INVALID_APPWIDGET_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        widgetId = intent?.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID) ?: AppWidgetManager.INVALID_APPWIDGET_ID
        setResult(RESULT_CANCELED, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        // Only instances of our own provider may be bound; anything else is a malformed or hostile launch.
        val info = AppWidgetManager.getInstance(this).getAppWidgetInfo(widgetId)
        if (widgetId == AppWidgetManager.INVALID_APPWIDGET_ID || info?.provider != ClockWidgetProvider.component(this)) { finish(); return }
        if (savedInstanceState == null) vm.claimPinned(widgetId, ::finishOk)
        Ads.initialize(this) // the launcher can open this screen without MainActivity
        setContent {
            val look by vm.appearance.collectAsState()
            GlassyTheme(look.themeMode.isDark(), look.themeMode == ThemeMode.AMOLED, look.accent) {
                val designs by vm.designs.collectAsState()
                var picked by rememberSaveable { mutableStateOf<String?>(null) }
                val myLocation = stringResource(R.string.weather_my_location)
                val location = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
                    picked?.let { vm.choose(widgetId, it, myLocation, ::finishOk) }
                }
                Surface(Modifier.fillMaxSize()) {
                    Column {
                        Box(Modifier.weight(1f).consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom))) {
                            ConfigContent(designs, onPick = { id ->
                                picked = id
                                if (designs?.firstOrNull { it.id == id }?.needsPlace() == true) location.launch(android.Manifest.permission.ACCESS_COARSE_LOCATION)
                                else vm.choose(widgetId, id, myLocation, ::finishOk)
                            }, onCancel = ::finish)
                        }
                        BottomBanner(AdsConfig.WIDGET_CONFIG_BANNER)
                    }
                }
            }
        }
    }

    private fun finishOk() {
        setResult(RESULT_OK, Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId))
        finish()
    }
}

@Composable
private fun ConfigContent(designs: List<WidgetDesign>?, onPick: (String) -> Unit, onCancel: () -> Unit) {
    Column(Modifier.safeDrawingPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.config_title))
        when {
            designs == null -> Text(stringResource(R.string.config_loading))
            designs.isEmpty() -> Text(stringResource(R.string.config_empty))
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(designs, key = { it.id }) { d ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        FitWidgetPreview(d, Modifier.width(120.dp).height(80.dp), maxScale = 1f)
                        Text(d.name, Modifier.weight(1f))
                        Button(onClick = { onPick(d.id) }) { Text(stringResource(R.string.config_use)) }
                    }
                }
            }
        }
        TextButton(onClick = onCancel, Modifier.fillMaxWidth()) { Text(stringResource(R.string.config_cancel)) }
    }
}
