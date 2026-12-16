package com.lumina.glasswidgets.app.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import androidx.datastore.core.okio.OkioStorage
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.FusionComponent
import com.lumina.glasswidgets.app.core.model.design.FusionLayout
import com.lumina.glasswidgets.app.core.model.design.FusionSpec
import com.lumina.glasswidgets.app.core.model.design.PhotoSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.data.design.DesignCodec
import com.lumina.glasswidgets.app.data.design.FileDesignStore
import com.lumina.glasswidgets.app.data.repository.DataStoreFavouriteTemplatesRepository
import com.lumina.glasswidgets.app.data.repository.DataStoreThemePreferenceRepository
import com.lumina.glasswidgets.app.domain.backup.BackupContent
import com.lumina.glasswidgets.app.domain.backup.BackupException
import com.lumina.glasswidgets.app.domain.backup.BackupFailure
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.referencedPhotos
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okio.FileSystem
import okio.Path.Companion.toPath
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

private val ALL = BackupContent.entries.toSet()

class BackupTest {
    @get:Rule val tmp = TemporaryFolder()

    private class Memory : BackupDocuments {
        val files = HashMap<String, ByteArray>()
        var failWrites = false
        override fun input(uri: String) = files[uri]?.inputStream()
        override fun output(uri: String) = object : ByteArrayOutputStream() {
            override fun write(b: ByteArray, off: Int, len: Int) {
                if (failWrites) throw java.io.IOException("write failed: ENOSPC")
                super.write(b, off, len)
            }
            override fun close() { files[uri] = toByteArray() }
        }
        override fun delete(uri: String) { files.remove(uri) }
    }

    /** A design store that can be told to fail, to exercise rollback. */
    private class Flaky(private val real: DesignRepository) : DesignRepository by real {
        var failDraft = false
        override suspend fun saveDraft(design: WidgetDesign) =
            if (failDraft) Result.failure(java.io.IOException("boom")) else real.saveDraft(design)
        override suspend fun reload() = real.reload()
    }

    /** One installation: its own storage, sharing the picked documents. */
    private inner class Device(name: String, val documents: Memory = Memory()) {
        val root = tmp.newFolder(name)
        val store = FileDesignStore(File(root, "designs"), Dispatchers.IO)
        val designs = Flaky(store)
        val preferences: DataStore<Preferences> = PreferenceDataStoreFactory.create(
            storage = OkioStorage(FileSystem.SYSTEM, PreferencesSerializer) { File(root, "s.preferences_pb").absolutePath.toPath() },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
        )
        val favourites = DataStoreFavouriteTemplatesRepository(preferences)
        val themes = DataStoreThemePreferenceRepository(preferences)
        val photos = File(root, "photos").apply { mkdirs() }
        val journal = File(root, "restore.journal")
        val backups = FileBackupRepository(designs, favourites, themes, preferences, documents, photos, File(root, "stage"), journal, Dispatchers.IO) { 1_000L }

        fun photo(name: String, content: Byte = 1) = File(photos, name).apply { writeBytes(byteArrayOf(0xFF.toByte(), 0xD8.toByte(), content)) }
        suspend fun creations() = store.apply { reload() }.designs.first()
        suspend fun drafts() = store.apply { reload() }.drafts.first()
    }

    private fun design(id: String, kind: DesignKind = DesignKind.DIGITAL_CLOCK, name: String = "Mine") =
        DesignDefaults.blank(kind, kind.sizes.first(), 5L, id).copy(name = name)

    private fun photoDesign(id: String, file: String) = design(id, DesignKind.PHOTO).with(PhotoSpec(file = file))

    private fun fusionDesign(id: String, file: String): WidgetDesign {
        val component = FusionComponent("a", DesignKind.PHOTO, extras = mapOf("p.file" to file))
        return design(id, DesignKind.FUSION).with(FusionSpec(FusionLayout.STACK, listOf(component, FusionComponent("b", DesignKind.BATTERY))))
    }

    private suspend fun failure(block: suspend () -> Unit): BackupFailure? = try {
        block()
        null
    } catch (e: BackupException) {
        e.failure
    }

    private fun rezip(bytes: ByteArray, change: (MutableList<Pair<String, ByteArray>>) -> Unit): ByteArray {
        val entries = ArrayList<Pair<String, ByteArray>>()
        ZipInputStream(bytes.inputStream()).use { zip ->
            while (true) {
                val e = zip.nextEntry ?: break
                entries += e.name to zip.readBytes()
            }
        }
        change(entries)
        return ByteArrayOutputStream().also { out ->
            ZipOutputStream(out).use { zip -> entries.forEach { (n, b) -> zip.putNextEntry(ZipEntry(n)); zip.write(b); zip.closeEntry() } }
        }.toByteArray()
    }

    private suspend fun source(): Device = Device("source").apply {
        photo("photo-one.jpg", 1)
        photo("photo-two.jpg", 2)
        store.save(photoDesign("p1", "photo-one.jpg")).getOrThrow()
        store.save(fusionDesign("f1", "photo-two.jpg")).getOrThrow()
        store.saveDraft(design("d1", name = "Sketch")).getOrThrow()
        favourites.restore(WidgetTemplateId("clock.aurora"), 7L)
        themes.setThemeMode(ThemeMode.LIGHT)
        themes.setAccent(AccentColor.entries.last())
        store.bind(42, "p1")
    }

    @Test fun roundTripRestoresDesignsFusionPhotosFavouritesAndPreferences() = runBlocking<Unit> {
        val from = source()
        val report = from.backups.export("doc", ALL)
        assertEquals(2, report.counts.photos)
        assertEquals(1_000L, from.backups.lastBackup.first()?.at)

        val to = Device("target", from.documents)
        val preview = to.backups.inspect("doc")
        assertEquals(2, preview.counts.creations)
        assertEquals(0, preview.missingPhotos)
        assertTrue(to.creations().isEmpty())

        val restored = to.backups.restore(applyPreferences = true)
        assertEquals(2, restored.added.creations)
        assertEquals(from.creations().toSet(), to.creations().toSet())
        assertEquals(from.drafts(), to.drafts())
        assertEquals(listOf("b"), to.creations().first { it.id == "f1" }.fusion.components.drop(1).map { it.id })
        assertArrayEquals(File(from.photos, "photo-two.jpg").readBytes(), File(to.photos, "photo-two.jpg").readBytes())
        assertEquals(mapOf(WidgetTemplateId("clock.aurora") to 7L), to.favourites.saved.first())
        assertEquals(ThemeMode.LIGHT, to.themes.appearance.first().themeMode)
        assertTrue(to.store.bindings.first().isEmpty())
        assertFalse(to.journal.exists())
    }

    @Test fun preferencesStayUnlessAskedAndUnselectedContentIsLeftOut() = runBlocking<Unit> {
        val from = source()
        from.backups.export("doc", ALL - BackupContent.PHOTOS - BackupContent.DRAFTS)
        val to = Device("target", from.documents)
        val preview = to.backups.inspect("doc")
        assertEquals(0, preview.counts.drafts)
        assertEquals(2, preview.missingPhotos)
        to.backups.restore(applyPreferences = false)
        assertEquals(ThemeMode.SYSTEM, to.themes.appearance.first().themeMode)
    }

    @Test fun restoringAgainSkipsAndConflictsBecomeCopiesWithoutTouchingLocalData() = runBlocking<Unit> {
        val from = source()
        from.backups.export("doc", ALL)
        val to = Device("target", from.documents)
        to.photo("photo-one.jpg", 9)
        val mine = design("p1", name = "Local").also { to.store.save(it).getOrThrow() }

        to.backups.inspect("doc")
        to.backups.restore(false)
        val after = to.creations()
        assertEquals(3, after.size)
        assertEquals(mine, after.first { it.id == "p1" })
        val copy = after.first { it.name.endsWith("(restored)") }
        // The clashing photo was renamed, the local one kept, and the copy points at the imported bytes.
        assertEquals(9.toByte(), File(to.photos, "photo-one.jpg").readBytes()[2])
        assertEquals(1.toByte(), File(to.photos, copy.photo.file!!).readBytes()[2])

        val again = to.backups.inspect("doc")
        assertEquals(3, again.alreadyHere)
        assertEquals(0, again.copies)
        assertEquals(0, to.backups.restore(false).added.creations)
        assertEquals(3, to.creations().size)
    }

    @Test fun aRenamedPhotoIsRemappedInsideFusion() = runBlocking<Unit> {
        val from = source()
        from.backups.export("doc", ALL)
        val to = Device("target", from.documents)
        to.photo("photo-two.jpg", 9)
        to.backups.inspect("doc")
        to.backups.restore(false)
        val names = referencedPhotos(listOf(to.creations().first { it.id == "f1" }))
        assertFalse("photo-two.jpg" in names)
        assertEquals(2.toByte(), File(to.photos, names.single()).readBytes()[2])
    }

    @Test fun rejectsForeignDamagedNewerAndUnsafeArchivesWithoutChanges() = runBlocking<Unit> {
        val from = source()
        from.backups.export("good", ALL)
        val good = from.documents.files.getValue("good")
        val to = Device("target", from.documents)
        suspend fun check(expected: BackupFailure, bytes: ByteArray) {
            from.documents.files["bad"] = bytes
            assertEquals(expected, failure { to.backups.inspect("bad") })
        }
        check(BackupFailure.NOT_A_BACKUP, "hello".toByteArray())
        check(BackupFailure.NOT_A_BACKUP, rezip(good) { e -> e.removeAll { it.first == "manifest.properties" } })
        check(BackupFailure.CORRUPT, good.copyOf(good.size / 2).let { it })
        check(BackupFailure.CORRUPT, rezip(good) { e -> e.removeAll { it.first.startsWith("photos/") } })
        check(BackupFailure.CORRUPT, rezip(good) { e ->
            val i = e.indexOfFirst { it.first == "designs/p1.properties" }
            e[i] = e[i].first to DesignCodec.encode(design("p1", name = "Tampered")).toByteArray()
        })
        check(BackupFailure.NEWER_VERSION, rezip(good) { e ->
            val i = e.indexOfFirst { it.first == "manifest.properties" }
            e[i] = e[i].first to String(e[i].second).replace("version=1", "version=2").toByteArray()
        })
        for (path in listOf("../evil.properties", "designs/../../evil.properties", "/etc/passwd", "bindings.properties")) {
            check(BackupFailure.UNSAFE, rezip(good) { it.add(0, path to byteArrayOf(1)) })
        }
        check(BackupFailure.TOO_LARGE, rezip(good) { it.add(0, "drafts/big.properties" to ByteArray(BackupArchive.MAX_TEXT_BYTES + 1)) })
        assertTrue(to.creations().isEmpty())
        assertFalse(File(to.root, "evil.properties").exists())
        assertFalse(File(to.root, "stage").exists())
    }

    @Test fun aFailedRestoreRemovesOnlyWhatItAdded() = runBlocking<Unit> {
        val from = source()
        from.backups.export("doc", ALL)
        val to = Device("target", from.documents)
        val mine = design("mine", name = "Keep").also { to.store.save(it).getOrThrow() }
        to.photo("photo-mine.jpg")
        to.backups.inspect("doc")
        to.designs.failDraft = true

        assertEquals(BackupFailure.RESTORE_ROLLED_BACK, failure { to.backups.restore(true) })
        assertEquals(listOf(mine), to.creations())
        assertEquals(listOf("photo-mine.jpg"), to.photos.list()!!.toList())
        assertTrue(to.favourites.saved.first().isEmpty())
        assertEquals(ThemeMode.SYSTEM, to.themes.appearance.first().themeMode)
        assertFalse(to.journal.exists())
    }

    @Test fun anInterruptedRestoreIsUndoneAtNextStart() = runBlocking<Unit> {
        val device = Device("target")
        val mine = design("mine").also { device.store.save(it).getOrThrow() }
        device.store.save(design("half")).getOrThrow()
        device.photo("photo-half.jpg")
        device.journal.writeText("designs=half\nphotos=photo-half.jpg\nfavourites=\n")
        device.backups.recover()
        assertEquals(listOf(mine), device.creations())
        assertNull(device.photos.list()!!.firstOrNull())
        assertFalse(device.journal.exists())
    }

    @Test fun aFailedExportLeavesNoFileAndNoSuccessRecord() = runBlocking<Unit> {
        val from = source()
        from.documents.failWrites = true
        assertEquals(BackupFailure.NO_SPACE, failure { from.backups.export("doc", ALL) })
        assertNull(from.documents.files["doc"])
        assertNull(from.backups.lastBackup.first())
    }
}
