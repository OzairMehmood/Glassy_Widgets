package com.lumina.glasswidgets.app.feature.create.presentation

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.weather.UseDeviceLocation
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
internal data class PublishUiState(
    val loading: Boolean = true,
    val design: WidgetDesign? = null,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
)

/** Loads the working copy (draft first, then saved) for the simulator and save screens, and saves it. */
@HiltViewModel
internal class PublishViewModel @Inject constructor(
    private val repo: DesignRepository,
    private val widgets: InstalledWidgets,
) : ViewModel() {
    private val _state = MutableStateFlow(PublishUiState())
    val uiState: StateFlow<PublishUiState> = _state.asStateFlow()
    private var loadedId: String? = null

    fun load(id: String) {
        if (loadedId == id) return
        loadedId = id
        viewModelScope.launch { _state.value = PublishUiState(loading = false, design = repo.getDraft(id) ?: repo.get(id)) }
    }

    /** Drops the temporary draft a template preview made; fresh ids mean a saved design is never touched. */
    fun discardTemplateDraft(id: String) { viewModelScope.launch { repo.discardDraft(id) } }

    /** Saves under [name]; installed instances of this design are re-rendered. [onSaved] runs only on success. */
    fun save(name: String, onSaved: (String) -> Unit) {
        val d = _state.value.design ?: return
        val clean = name.trim()
        if (_state.value.saving || DesignRules.nameError(clean)) return
        _state.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val next = d.copy(name = clean, updatedAt = System.currentTimeMillis())
            val ok = repo.save(next).isSuccess
            if (ok) runCatching { widgets.refresh(next.id) }
            _state.update { it.copy(saving = false, saveFailed = !ok, design = if (ok) next else it.design) }
            if (ok) onSaved(next.id)
        }
    }
}

internal sealed interface InstallPhase {
    data object Ready : InstallPhase
    data object Waiting : InstallPhase
    /** No confirmation arrived in time. A late confirmation still flips this to [Confirmed]. */
    data object NotConfirmed : InstallPhase
    data object Unsupported : InstallPhase
    data object Busy : InstallPhase
    data class Confirmed(val added: Int) : InstallPhase
}

@Immutable
internal data class InstallUiState(
    val loading: Boolean = true,
    val design: WidgetDesign? = null,
    val pinSupported: Boolean = false,
    /** Instances of this design on the home screen right now (from confirmed bindings only). */
    val installed: Int = 0,
    val phase: InstallPhase = InstallPhase.Ready,
)

@HiltViewModel
internal class InstallViewModel @Inject constructor(
    private val repo: DesignRepository,
    private val bindings: WidgetBindingRepository,
    private val widgets: InstalledWidgets,
    private val useDeviceLocation: UseDeviceLocation,
) : ViewModel() {
    private val _state = MutableStateFlow(InstallUiState())
    val uiState: StateFlow<InstallUiState> = _state.asStateFlow()
    private var loadedId: String? = null
    private var watch: Job? = null
    private var timeout: Job? = null

    fun load(id: String) {
        if (loadedId == id) return
        loadedId = id
        viewModelScope.launch {
            _state.value = InstallUiState(loading = false, design = repo.get(id), pinSupported = widgets.isPinSupported)
            bindings.bindings.map { b -> b.filterValues { it == id }.size }.collect { n -> _state.update { it.copy(installed = n) } }
        }
    }

    /** Asks the launcher. Success is declared only when a new binding appears, never from the request result. */
    fun request(placeName: String = "") {
        val id = loadedId ?: return
        if (_state.value.phase == InstallPhase.Waiting) return
        viewModelScope.launch {
            useDeviceLocation(id, placeName)
            repo.get(id)?.let { saved -> _state.update { it.copy(design = saved) } }
            val before = bindings.widgetIdsFor(id).toSet()
            when (widgets.requestPin(id)) {
                PinOutcome.Unsupported -> _state.update { it.copy(phase = InstallPhase.Unsupported) }
                PinOutcome.AlreadyInProgress -> _state.update { it.copy(phase = InstallPhase.Busy) }
                PinOutcome.Requested -> {
                    _state.update { it.copy(phase = InstallPhase.Waiting) }
                    watch?.cancel(); timeout?.cancel()
                    watch = launch {
                        bindings.bindings.map { b -> b.filterValues { it == id }.keys - before }.first { it.isNotEmpty() }.let { added ->
                            timeout?.cancel()
                            _state.update { it.copy(phase = InstallPhase.Confirmed(added.size)) }
                        }
                    }
                    timeout = launch {
                        delay(CONFIRM_TIMEOUT_MS)
                        _state.update { if (it.phase == InstallPhase.Waiting) it.copy(phase = InstallPhase.NotConfirmed) else it }
                    }
                }
            }
        }
    }

    /** Stops waiting. The launcher may still deliver a late confirmation; it is then picked up if this screen is open. */
    fun cancel() {
        viewModelScope.launch {
            timeout?.cancel()
            bindings.clearPending()
            _state.update { it.copy(phase = InstallPhase.NotConfirmed) }
        }
    }

    fun reset() { watch?.cancel(); timeout?.cancel(); _state.update { it.copy(phase = InstallPhase.Ready) } }

    companion object { const val CONFIRM_TIMEOUT_MS = 60_000L }
}
