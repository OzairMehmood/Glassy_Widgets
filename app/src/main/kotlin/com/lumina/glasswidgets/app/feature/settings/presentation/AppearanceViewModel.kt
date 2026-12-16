package com.lumina.glasswidgets.app.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Screen 30. Every choice is saved as it is made; the app theme follows the same repository. */
@HiltViewModel
internal class AppearanceViewModel @Inject constructor(
    private val repository: ThemePreferenceRepository,
) : ViewModel() {

    val appearance = repository.appearance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Appearance())

    private val _saveFailed = MutableStateFlow(false)
    val saveFailed = _saveFailed.asStateFlow()

    fun setTheme(mode: ThemeMode) = save { repository.setThemeMode(mode) }
    fun setAccent(accent: AccentColor) = save { repository.setAccent(accent) }
    fun setAnimations(enabled: Boolean) = save { repository.setAnimations(enabled) }
    fun errorShown() {
        _saveFailed.value = false
    }

    private fun save(write: suspend () -> Unit) {
        viewModelScope.launch {
            try {
                write()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _saveFailed.value = true
            }
        }
    }
}
