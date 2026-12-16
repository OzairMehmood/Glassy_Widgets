package com.lumina.glasswidgets.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.startup.StartDestination
import com.lumina.glasswidgets.app.domain.repository.OnboardingStateRepository
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** Application-level state for [MainActivity]: appearance preferences and start destination. */
@HiltViewModel
class MainViewModel @Inject constructor(
    themePreferenceRepository: ThemePreferenceRepository,
    private val onboardingStateRepository: OnboardingStateRepository,
) : ViewModel() {

    /** Starts with the defaults so the first frame follows the device; startup never waits for it. */
    val appearance: StateFlow<Appearance> = themePreferenceRepository.appearance
        .catch { emit(Appearance()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = Appearance(),
        )

    private val _startDestination = MutableStateFlow<StartDestination?>(null)

    /**
     * Null while the splash must stay. Emits once, when initialization has finished AND the
     * minimum branding time (measured from [beginStartup]) has elapsed — the two run concurrently.
     */
    val startDestination: StateFlow<StartDestination?> = _startDestination.asStateFlow()

    private var startupJob: Job? = null

    /** Idempotent: safe to call on every Activity (re)creation; the timer never restarts. */
    fun beginStartup(reduceMotion: Boolean) {
        if (startupJob != null) return
        startupJob = viewModelScope.launch {
            coroutineScope {
                // delay() is driven by the monotonic uptime clock.
                val branding = async { if (!reduceMotion) delay(MIN_BRANDING_MILLIS) }
                val completed = readOnboardingCompleted()
                branding.await()
                _startDestination.value = if (completed) StartDestination.Home else StartDestination.Onboarding
            }
        }
    }

    /**
     * Persists onboarding completion (Skip and Get Started). Activity-scoped, so the write outlives
     * the onboarding screen. A failed write is swallowed: onboarding would simply show again.
     */
    fun completeOnboarding() {
        viewModelScope.launch {
            try {
                onboardingStateRepository.markOnboardingCompleted()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // shortcut: no retry or logging, a failed write only re-shows the intro; add logging with crash reporting.
            }
        }
    }

    /** Any failure or timeout reads as "not completed": showing onboarding again is harmless. */
    private suspend fun readOnboardingCompleted(): Boolean = try {
        withTimeoutOrNull(INIT_TIMEOUT_MILLIS) { onboardingStateRepository.isOnboardingCompleted.first() } ?: false
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        false
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
        const val MIN_BRANDING_MILLIS = 1_500L
        // Both run concurrently, so the splash is gone within 2.5 s even if the read never returns.
        const val INIT_TIMEOUT_MILLIS = 2_500L
    }
}
