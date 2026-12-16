package com.lumina.glasswidgets.app.feature.settings.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.common.dispatcher.Dispatcher
import com.lumina.glasswidgets.app.core.common.dispatcher.GlassyDispatchers
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the system says right now; null means not known (yet), and the row then shows a plain description. */
internal data class SystemStatus(
    val locationGranted: Boolean? = null,
    val musicAccess: Boolean? = null,
    val widgetCount: Int? = null,
)

@Immutable
internal data class SettingsUiState(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val system: SystemStatus = SystemStatus(),
    val accent: AccentColor = Appearance().accent,
)

@HiltViewModel
internal class SettingsViewModel @Inject constructor(
    themes: ThemePreferenceRepository,
    private val music: MusicRepository,
    private val widgets: InstalledWidgets,
    @Dispatcher(GlassyDispatchers.IO) private val io: CoroutineDispatcher,
) : ViewModel() {

    private val system = MutableStateFlow(SystemStatus())

    val uiState = combine(themes.appearance, system) { look, status -> SettingsUiState(look.themeMode, status, look.accent) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    /** Called on every resume: access and widgets can change in system screens. */
    fun refresh(locationGranted: Boolean) {
        viewModelScope.launch {
            val access = attempt { withContext(io) { music.refresh().access != MusicAccess.DENIED } }
            val count = attempt { widgets.liveIds().size }
            system.value = SystemStatus(locationGranted, access, count)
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
