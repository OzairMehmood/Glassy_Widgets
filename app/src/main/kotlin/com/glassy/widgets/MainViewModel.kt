package com.glassy.widgets

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.glassy.widgets.core.model.appearance.ThemeMode
import com.glassy.widgets.domain.repository.ThemePreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Application-level state for [MainActivity]: currently the appearance preference. */
@HiltViewModel
class MainViewModel @Inject constructor(
    themePreferenceRepository: ThemePreferenceRepository,
) : ViewModel() {

    /** Starts as [ThemeMode.SYSTEM] so the first frame follows the device setting. */
    val themeMode: StateFlow<ThemeMode> = themePreferenceRepository.themeMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ThemeMode.SYSTEM,
    )

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
