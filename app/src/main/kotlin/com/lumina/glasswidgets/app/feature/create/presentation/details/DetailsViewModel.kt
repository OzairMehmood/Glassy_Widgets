package com.lumina.glasswidgets.app.feature.create.presentation.details

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.domain.catalog.Availability
import com.lumina.glasswidgets.app.domain.catalog.QuickTint
import com.lumina.glasswidgets.app.domain.catalog.TemplateBlueprints
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@Immutable
internal data class DetailsUiState(
    val loading: Boolean = true,
    /** Null once loading is done means the id is not in the catalogue. */
    val template: CatalogTemplate? = null,
    val availability: Availability = Availability.NoRenderer,
    val sizes: List<DesignSize> = emptyList(),
    val size: DesignSize? = null,
    val tint: QuickTint? = null,
    val tintable: Boolean = false,
    /** The temporary configuration; null when the template cannot be installed. */
    val design: WidgetDesign? = null,
    val favourite: Boolean = false,
    val related: List<CatalogTemplate> = emptyList(),
    val busy: Boolean = false,
    val failed: Boolean = false,
)

/**
 * Widget Details: holds a temporary design built from a catalogue template. Nothing is persisted until
 * the user customizes, previews on the simulator or installs; the catalogue is never modified.
 */
@HiltViewModel
internal class DetailsViewModel @Inject constructor(
    private val catalog: WidgetCatalogRepository,
    private val favourites: FavouriteTemplatesRepository,
    private val repo: DesignRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(DetailsUiState())
    val uiState: StateFlow<DetailsUiState> = _state.asStateFlow()
    private var loadedId: String? = null
    private var favouriteJob: Job? = null

    /** Each saved or drafted configuration consumes this id, so a later tap makes a new, independent design. */
    private var nextId = UUID.randomUUID().toString()
    private var working = false

    /** [fresh] starts a new visit (selections reset); a return from the studio keeps them. */
    fun load(templateId: String, fresh: Boolean = false) {
        if (loadedId == templateId && !fresh) return
        loadedId = templateId
        val t = catalog.templates.firstOrNull { it.id.value == templateId }
        favouriteJob?.cancel()
        if (t == null) { _state.value = DetailsUiState(loading = false); return }
        val size = TemplateBlueprints.defaultSize(t)
        val kind = TemplateBlueprints.kindOf(t)
        _state.value = rebuild(DetailsUiState(
            loading = false, template = t, availability = TemplateBlueprints.availability(t), sizes = TemplateBlueprints.sizesOf(t), size = size,
            tintable = kind != null && TemplateBlueprints.supportsTint(kind), related = TemplateBlueprints.related(catalog.templates, t),
        ))
        favouriteJob = viewModelScope.launch {
            favourites.favouriteIds.collect { ids -> _state.update { it.copy(favourite = it.template?.let { t -> t.id in ids } == true) } }
        }
    }

    fun selectSize(size: DesignSize) = edit { if (it.availability == Availability.Available && size in it.sizes) it.copy(size = size) else it }

    fun selectTint(tint: QuickTint) = edit { if (it.tintable && it.availability == Availability.Available) it.copy(tint = tint) else it }

    fun resetTint() = edit { it.copy(tint = null) }

    fun toggleFavourite() { _state.value.template?.let { t -> viewModelScope.launch { favourites.toggle(t.id) } } }

    fun errorShown() = _state.update { it.copy(failed = false) }

    /** Saves the configuration as a draft (the studio and the simulator both read drafts) and returns its id. */
    fun saveDraft(onReady: (String) -> Unit) = persist(draft = true, onReady)

    /** Saves the configuration as a design, ready for the existing Add to Home Screen flow. */
    fun saveForInstall(onReady: (String) -> Unit) = persist(draft = false, onReady)

    private fun persist(draft: Boolean, onReady: (String) -> Unit) {
        val s = _state.value
        val design = s.design
        // `working` is set synchronously, so a rapid second tap cannot create a second design.
        if (working || design == null || s.availability != Availability.Available) return
        working = true
        _state.update { it.copy(busy = true, failed = false) }
        viewModelScope.launch {
            val ok = (if (draft) repo.saveDraft(design) else repo.save(design)).isSuccess
            working = false
            if (ok) nextId = UUID.randomUUID().toString()
            _state.update { rebuild(it.copy(busy = false, failed = !ok)) }
            if (ok) onReady(design.id)
        }
    }

    private fun edit(change: (DetailsUiState) -> DetailsUiState) = _state.update { rebuild(change(it)) }

    private fun rebuild(s: DetailsUiState): DetailsUiState {
        val t = s.template ?: return s
        val size = s.size ?: return s.copy(design = null)
        return s.copy(design = TemplateBlueprints.build(t, size, s.tint, nextId, System.currentTimeMillis()))
    }
}
