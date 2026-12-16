package com.lumina.glasswidgets.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.lumina.glasswidgets.app.domain.repository.OnboardingStateRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Preferences DataStore-backed onboarding flag. Unreadable/corrupt storage reads as "not completed". */
@Singleton
class DataStoreOnboardingStateRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : OnboardingStateRepository {

    override val isOnboardingCompleted: Flow<Boolean> = dataStore.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { it[KEY_COMPLETED] ?: false }

    override suspend fun markOnboardingCompleted() {
        dataStore.edit { it[KEY_COMPLETED] = true }
    }

    private companion object {
        val KEY_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }
}
