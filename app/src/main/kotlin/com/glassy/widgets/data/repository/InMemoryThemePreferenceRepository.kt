package com.glassy.widgets.data.repository

import com.glassy.widgets.core.model.appearance.ThemeMode
import com.glassy.widgets.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * TEMPORARY foundation implementation — the preference is NOT persisted and
 * resets to [ThemeMode.SYSTEM] on process death. Replace with a DataStore-backed
 * implementation once DataStore is approved (audit.md AUD-009).
 */
internal class InMemoryThemePreferenceRepository @Inject constructor() : ThemePreferenceRepository {

    private val state = MutableStateFlow(ThemeMode.SYSTEM)

    override val themeMode: Flow<ThemeMode> = state.asStateFlow()

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        state.value = themeMode
    }
}
