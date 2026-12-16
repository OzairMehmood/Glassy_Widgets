package com.lumina.glasswidgets.app.domain.repository

import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import kotlinx.coroutines.flow.Flow

/** Source of truth for the user's appearance preferences. */
interface ThemePreferenceRepository {
    val appearance: Flow<Appearance>

    suspend fun setThemeMode(themeMode: ThemeMode)
    suspend fun setAccent(accent: AccentColor)
    suspend fun setAnimations(enabled: Boolean)
}
