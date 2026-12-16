package com.lumina.glasswidgets.app.testing

import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeThemePreferenceRepository(initial: ThemeMode = ThemeMode.SYSTEM) : ThemePreferenceRepository {
    private val state = MutableStateFlow(Appearance(themeMode = initial))
    override val appearance: Flow<Appearance> = state
    override suspend fun setThemeMode(themeMode: ThemeMode) {
        state.value = state.value.copy(themeMode = themeMode)
    }
    override suspend fun setAccent(accent: AccentColor) {
        state.value = state.value.copy(accent = accent)
    }
    override suspend fun setAnimations(enabled: Boolean) {
        state.value = state.value.copy(animations = enabled)
    }
}
