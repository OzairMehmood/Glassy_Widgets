package com.lumina.glasswidgets.app.data.repository

import androidx.datastore.core.okio.OkioStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.preferences.core.edit
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toOkioPath
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataStoreFavouriteTemplatesRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    // Not the default file storage: with Build.VERSION.SDK_INT = 0 on the JVM it uses File.renameTo,
    // which cannot replace an existing file on Windows, so every second write fails.
    private fun store(file: File, job: Job) = PreferenceDataStoreFactory.create(
        storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) { file.toOkioPath() },
        scope = CoroutineScope(Dispatchers.IO + job),
    )

    private fun open(file: File, job: Job) = DataStoreFavouriteTemplatesRepository(store(file, job))

    @Test
    fun `no favourites on first launch`() = runBlocking {
        val job = Job()
        assertTrue(open(folder.newFolder().resolve("a.preferences_pb"), job).favouriteIds.first().isEmpty())
        job.cancelAndJoin()
    }

    @Test
    fun `favourites survive a restart and toggle off`() = runBlocking {
        val file = folder.newFolder().resolve("b.preferences_pb")
        val first = Job()
        val repo = open(file, first)
        repo.toggle(WidgetTemplateId("clock.aurora"))
        repo.toggle(WidgetTemplateId("music.lavender"))
        repo.toggle(WidgetTemplateId("music.lavender"))
        first.cancelAndJoin()

        val second = Job()
        assertEquals(setOf(WidgetTemplateId("clock.aurora")), open(file, second).favouriteIds.first())
        second.cancelAndJoin()
    }

    @Test
    fun `corrupt storage reads as no favourites`() = runBlocking {
        val file = folder.newFolder().resolve("c.preferences_pb").apply { writeBytes(ByteArray(64) { 0x7F }) }
        val job = Job()
        assertTrue(open(file, job).favouriteIds.first().isEmpty())
        job.cancelAndJoin()
    }

    @Test
    fun `saved times are stored, survive Undo, and old favourites read as zero`() = runBlocking {
        val file = folder.newFolder().resolve("d.preferences_pb")
        val job = Job()
        val store = store(file, job)
        // A favourite saved by an older build: id only, no time.
        store.edit { it[androidx.datastore.preferences.core.stringSetPreferencesKey("favourite_template_ids")] = setOf("clock.aurora") }
        val repo = DataStoreFavouriteTemplatesRepository(store)
        val old = WidgetTemplateId("clock.aurora")
        val fresh = WidgetTemplateId("battery.mint")

        repo.toggle(fresh)
        val saved = repo.saved.first()
        assertEquals(0L, saved[old])
        assertTrue(saved.getValue(fresh) > 0L)

        repo.remove(fresh); repo.remove(fresh) // second remove is a harmless no-op
        assertEquals(setOf(old), repo.favouriteIds.first())
        repo.restore(fresh, 1234L)
        repo.restore(fresh, 9999L) // already a favourite: keeps its time
        assertEquals(1234L, repo.saved.first()[fresh])
        job.cancelAndJoin()
    }

    @Test
    fun `reading failure reaches the Saved collector but not the shared id flow`() = runBlocking {
        val file = folder.newFolder().resolve("e.preferences_pb").apply { writeBytes(ByteArray(64) { 0x7F }) }
        val job = Job()
        val repo = open(file, job)
        assertTrue(repo.favouriteIds.first().isEmpty())
        assertTrue(runCatching { repo.saved.first() }.isFailure)
        job.cancelAndJoin()
    }
}
