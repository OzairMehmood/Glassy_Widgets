package com.lumina.glasswidgets.app.data.repository

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataStoreThemePreferenceRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    // Okio storage: the File storage cannot overwrite on Windows JVM tests (audit.md RISK-019).
    private fun open(file: File, job: Job) = DataStoreThemePreferenceRepository(
        PreferenceDataStoreFactory.create(
            storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) { file.toOkioPath() },
            scope = CoroutineScope(Dispatchers.IO + job),
        ),
    )

    @Test
    fun `nothing stored reads as the defaults`() = runBlocking {
        val job = Job()
        assertEquals(Appearance(), open(folder.newFolder().resolve("a.preferences_pb"), job).appearance.first())
        job.cancelAndJoin()
    }

    @Test
    fun `theme, accent and animations survive a restart`() = runBlocking {
        val file = folder.newFolder().resolve("b.preferences_pb")
        val first = Job()
        open(file, first).apply {
            setThemeMode(ThemeMode.LIGHT)
            setAccent(AccentColor.CHAMPAGNE)
            setAnimations(false)
        }
        first.cancelAndJoin()

        val second = Job()
        assertEquals(Appearance(ThemeMode.LIGHT, AccentColor.CHAMPAGNE, false), open(file, second).appearance.first())
        second.cancelAndJoin()
    }
}
