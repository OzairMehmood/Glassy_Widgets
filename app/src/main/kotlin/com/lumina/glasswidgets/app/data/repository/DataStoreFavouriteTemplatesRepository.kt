package com.lumina.glasswidgets.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Preferences DataStore-backed favourites. The id set stays the source of truth (existing installs keep
 * every favourite); the saved time lives in a per-id `favourite_at.<id>` key, absent for old favourites.
 */
@Singleton
class DataStoreFavouriteTemplatesRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : FavouriteTemplatesRepository {

    override val favouriteIds: Flow<Set<WidgetTemplateId>> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { prefs -> prefs.ids().mapTo(LinkedHashSet(), ::WidgetTemplateId) }

    override val saved: Flow<Map<WidgetTemplateId, Long>> = dataStore.data.map { prefs ->
        prefs.ids().associate { WidgetTemplateId(it) to (prefs[atKey(it)] ?: 0L) }
    }

    override suspend fun toggle(id: WidgetTemplateId) {
        dataStore.edit { prefs -> if (id.value in prefs.ids()) prefs.drop(id) else prefs.add(id, System.currentTimeMillis()) }
    }

    override suspend fun remove(id: WidgetTemplateId) {
        dataStore.edit { it.drop(id) }
    }

    override suspend fun restore(id: WidgetTemplateId, savedAt: Long) {
        dataStore.edit { prefs -> if (id.value !in prefs.ids()) prefs.add(id, savedAt) }
    }

    private fun Preferences.ids(): Set<String> = this[KEY].orEmpty().filter { it.isNotBlank() }.toSet()

    private fun androidx.datastore.preferences.core.MutablePreferences.add(id: WidgetTemplateId, at: Long) {
        this[KEY] = ids() + id.value
        if (at > 0) this[atKey(id.value)] = at
    }

    private fun androidx.datastore.preferences.core.MutablePreferences.drop(id: WidgetTemplateId) {
        this[KEY] = ids() - id.value
        remove(atKey(id.value))
    }

    private companion object {
        val KEY = stringSetPreferencesKey("favourite_template_ids")
        fun atKey(id: String) = longPreferencesKey("favourite_at.$id")
    }
}
