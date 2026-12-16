package com.lumina.glasswidgets.app.data.repository

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class DataStoreOnboardingStateRepositoryTest {

    @get:Rule
    val folder = TemporaryFolder()

    /** A fresh store over [file], as after a process restart. */
    private fun open(file: File, job: Job) = DataStoreOnboardingStateRepository(
        PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file },
    )

    @Test
    fun `first launch reads not completed`() = runBlocking {
        val job = Job()
        assertFalse(open(folder.newFolder().resolve("a.preferences_pb"), job).isOnboardingCompleted.first())
        job.cancelAndJoin()
    }

    @Test
    fun `completion survives a restart`() = runBlocking {
        val file = folder.newFolder().resolve("b.preferences_pb")
        val first = Job()
        open(file, first).markOnboardingCompleted()
        first.cancelAndJoin()

        val second = Job()
        assertTrue(open(file, second).isOnboardingCompleted.first())
        second.cancelAndJoin()
    }

    @Test
    fun `corrupt storage reads as not completed instead of crashing`() = runBlocking {
        val file = folder.newFolder().resolve("c.preferences_pb").apply { writeBytes(ByteArray(64) { 0x7F }) }
        val job = Job()
        assertFalse(open(file, job).isOnboardingCompleted.first())
        job.cancelAndJoin()
    }
}
