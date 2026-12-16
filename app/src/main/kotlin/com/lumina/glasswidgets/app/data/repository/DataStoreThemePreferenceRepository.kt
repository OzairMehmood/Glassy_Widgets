package com.lumina.glasswidgets.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Preferences DataStore-backed appearance. Unreadable storage or unknown values read as the defaults. */
@Singleton
class DataStoreThemePreferenceRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : ThemePreferenceRepository {

    override val appearance: Flow<Appearance> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            val default = Appearance()
            Appearance(
                themeMode = ThemeMode.entries.firstOrNull { it.name == p[KEY_THEME] } ?: default.themeMode,
                accent = AccentColor.entries.firstOrNull { it.name == p[KEY_ACCENT] } ?: default.accent,
                animations = p[KEY_ANIMATIONS] ?: default.animations,
            )
        }
        .distinctUntilChanged()

    override suspend fun setThemeMode(themeMode: ThemeMode) {
        dataStore.edit { it[KEY_THEME] = themeMode.name }
    }

    override suspend fun setAccent(accent: AccentColor) {
        dataStore.edit { it[KEY_ACCENT] = accent.name }
    }

    override suspend fun setAnimations(enabled: Boolean) {
        dataStore.edit { it[KEY_ANIMATIONS] = enabled }
    }

    private companion object {
        val KEY_THEME = stringPreferencesKey("theme_mode")
        val KEY_ACCENT = stringPreferencesKey("accent_color")
        val KEY_ANIMATIONS = booleanPreferencesKey("animations_enabled")
    }
}
