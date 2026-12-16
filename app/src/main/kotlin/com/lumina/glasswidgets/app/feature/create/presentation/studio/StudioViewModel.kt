package com.lumina.glasswidgets.app.feature.create.presentation.studio

import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.AppEntry
import com.lumina.glasswidgets.app.domain.design.EditHistory
import com.lumina.glasswidgets.app.domain.design.FusionRules
import com.lumina.glasswidgets.app.domain.design.InstalledApps
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.design.with
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@Immutable
internal data class StudioUiState(
    val loading: Boolean = true,
    val missing: Boolean = false,
    val history: EditHistory? = null,
    /** The last saved version (null for a design that was never saved). */
    val baseline: WidgetDesign? = null,
    val saveFailed: Boolean = false,
) {
    val design: WidgetDesign? get() = history?.present

    /** True when leaving would lose something that is not saved yet. updatedAt is bookkeeping, not an edit. */
    val unsaved: Boolean
        get() = design?.let { d -> baseline == null || d.copy(updatedAt = 0) != baseline.copy(updatedAt = 0) } ?: false
}

/** Editing session of one design: pure edit history; nothing is stored until Apply, Next or "Keep draft". */
@HiltViewModel
internal class StudioViewModel @Inject constructor(
    private val repo: DesignRepository,
    private val photos: PhotoAssets,
    private val installedApps: InstalledApps,
    private val widgets: InstalledWidgets,
) : ViewModel() {
    private val _apps = MutableStateFlow<List<AppEntry>?>(null)
    val apps: StateFlow<List<AppEntry>?> = _apps.asStateFlow()

    /** Loads once, on demand: listing apps is only needed when the user opens the App Shortcuts picker. */
    fun loadApps() {
        if (_apps.value == null) viewModelScope.launch { _apps.value = installedApps.launchable() }
    }

    /** Copies the picked image into app storage and points the design at it. A failed import changes nothing. */
    fun importPhoto(uri: String, component: String? = null, onFailed: () -> Unit) {
        viewModelScope.launch {
            val name = photos.import(uri)
            val set = { d: WidgetDesign -> d.with(d.photo.copy(file = name)) }
            if (name == null) onFailed() else edit { if (component == null) set(it) else FusionRules.edit(it, component, set) }
        }
    }

    private val _state = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _state.asStateFlow()
    private var loadedId: String? = null

    fun load(id: String) {
        if (loadedId == id) return
        loadedId = id
        viewModelScope.launch {
            val saved = repo.get(id)
            val start = repo.getDraft(id) ?: saved
            _state.value = if (start == null) StudioUiState(loading = false, missing = true)
            else StudioUiState(loading = false, history = EditHistory(start), baseline = saved)
        }
    }

    /** [group] collapses a continuous gesture (slider drag) into one undo step. */
    fun edit(group: String? = null, transform: (WidgetDesign) -> WidgetDesign) =
        _state.update { s -> s.history?.let { h -> s.copy(history = h.edit(transform(h.present), group)) } ?: s }

    fun endGroup() = _state.update { s -> s.copy(history = s.history?.endGroup()) }
    fun undo() = _state.update { s -> s.copy(history = s.history?.undo()) }
    fun redo() = _state.update { s -> s.copy(history = s.history?.redo()) }

    /** Writes the draft now (before leaving the editor). False when the write failed. */
    suspend fun flush(): Boolean {
        val d = _state.value.design ?: return true
        val ok = repo.saveDraft(d.copy(updatedAt = System.currentTimeMillis())).isSuccess
        _state.update { it.copy(saveFailed = !ok) }
        return ok
    }

    /** Saves the design and re-renders its widgets on the home screen. */
    fun apply() {
        val d = _state.value.design ?: return
        viewModelScope.launch {
            val next = d.copy(updatedAt = System.currentTimeMillis())
            val ok = repo.save(next).isSuccess
            if (ok) runCatching { widgets.refresh(next.id) }
            _state.update { it.copy(saveFailed = !ok, baseline = if (ok) next else it.baseline) }
        }
    }

    suspend fun discard() {
        loadedId?.let { repo.discardDraft(it) }
    }
}
