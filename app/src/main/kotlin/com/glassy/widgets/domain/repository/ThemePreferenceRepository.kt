package com.glassy.widgets.domain.repository

import com.glassy.widgets.core.model.appearance.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Source of truth for the user's appearance preference. */
interface ThemePreferenceRepository {
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(themeMode: ThemeMode)
}
