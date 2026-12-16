package com.lumina.glasswidgets.app.data.backup

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.core.model.design.DESIGN_SCHEMA_VERSION
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.data.design.DesignCodec
import com.lumina.glasswidgets.app.domain.backup.BackupContent
import com.lumina.glasswidgets.app.domain.backup.BackupCounts
import com.lumina.glasswidgets.app.domain.backup.BackupException
import com.lumina.glasswidgets.app.domain.backup.BackupFailure
import com.lumina.glasswidgets.app.domain.backup.BackupInventory
import com.lumina.glasswidgets.app.domain.backup.BackupRepository
import com.lumina.glasswidgets.app.domain.backup.ExportReport
import com.lumina.glasswidgets.app.domain.backup.LastBackup
import com.lumina.glasswidgets.app.domain.backup.RestorePreview
import com.lumina.glasswidgets.app.domain.backup.RestoreReport
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.MAX_NAME_LENGTH
import com.lumina.glasswidgets.app.domain.design.referencedPhotos
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.Properties
import java.util.UUID

/** The user-picked documents. Android's is a ContentResolver; tests use memory. */
interface BackupDocuments {
    fun input(uri: String): InputStream?
    fun output(uri: String): OutputStream?
    fun delete(uri: String)
}

private const val RESTORED_SUFFIX = " (restored)"
private const val MAX_FAVOURITES = 1000
private val FAVOURITE_ID = Regex("[A-Za-z0-9._-]{1,80}")

class FileBackupRepository(
    private val designs: DesignRepository,
    private val favourites: FavouriteTemplatesRepository,
    private val themes: ThemePreferenceRepository,
    private val log: DataStore<Preferences>,
    private val documents: BackupDocuments,
    private val photoDir: File,
    /** Scratch space for a staged archive. */
    private val stage: File,
    /** Records what an unfinished restore is adding. */
    private val journal: File,
    private val io: CoroutineDispatcher,
    private val clock: () -> Long = System::currentTimeMillis,
) : BackupRepository {

    private val lock = Mutex()
    private var staged: Staged? = null

    private class Staged(
        val createdAt: Long,
        val creations: List<WidgetDesign>,
        val drafts: List<WidgetDesign>,
        val favourites: Map<String, Long>,
        val appearance: Appearance?,
        val photos: Map<String, File>,
    )

    /** What a merge would add: nothing here touches an existing design, photo or favourite. */
    private class Plan(
        val creations: List<WidgetDesign>,
        val drafts: List<WidgetDesign>,
        val photos: Map<String, File>,
        val favourites: Map<String, Long>,
        val alreadyHere: Int,
        val copies: Int,
    )

    override val lastBackup: Flow<LastBackup?> = log.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            val at = p[KEY_AT] ?: return@map null
            val n = p[KEY_COUNTS]?.split(',')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 5 } ?: return@map null
            LastBackup(at, BackupCounts(n[0], n[1], n[2], n[3], n[4] == 1))
        }

    override suspend fun inventory(): BackupInventory = guarded(BackupFailure.LOCAL_DATA) {
        val (creations, drafts) = local()
        BackupInventory(
            creations.size, drafts.size, favourites.saved.first().size,
            referencedPhotos(creations), referencedPhotos(drafts),
            creations.count { referencedPhotos(listOf(it)).isNotEmpty() },
            drafts.count { referencedPhotos(listOf(it)).isNotEmpty() },
        )
    }

    override suspend fun export(uri: String, contents: Set<BackupContent>, progress: (Int, Int) -> Unit): ExportReport =
        guarded(BackupFailure.WRITE) {
            var opened = false
            try {
                val (allCreations, allDrafts) = local()
                val creations = if (BackupContent.CREATIONS in contents) allCreations else emptyList()
                val drafts = if (BackupContent.DRAFTS in contents) allDrafts else emptyList()
                val wanted = if (BackupContent.PHOTOS in contents) referencedPhotos(creations + drafts) else emptySet()
                val photos = wanted.filter { BackupArchive.isPhotoName(it) && File(photoDir, it).isFile }
                val saved = if (BackupContent.FAVOURITES in contents) favourites.saved.first() else emptyMap()
                val preferences = BackupContent.PREFERENCES in contents
                val appearance = if (preferences) themes.appearance.first() else null
                val entries = buildList<Pair<String, () -> ByteArray>> {
                    creations.forEach { add("designs/${it.id}.properties" to { DesignCodec.encode(it).toByteArray() }) }
                    drafts.forEach { add("drafts/${it.id}.properties" to { DesignCodec.encode(it).toByteArray() }) }
                    photos.forEach { add("photos/$it" to { File(photoDir, it).readBytes() }) }
                    if (BackupContent.FAVOURITES in contents) {
                        add(BackupArchive.FAVOURITES to { properties(saved.entries.associate { it.key.value to it.value.toString() }) })
                    }
                    appearance?.let { a ->
                        add(BackupArchive.PREFERENCES to {
                            properties(mapOf("theme" to a.themeMode.name, "accent" to a.accent.name, "animations" to a.animations.toString()))
                        })
                    }
                }
                val now = clock()
                val out = documents.output(uri) ?: throw BackupException(BackupFailure.WRITE)
                opened = true
                out.use { BackupArchive.write(it, now, entries, progress) }
                val counts = BackupCounts(creations.size, drafts.size, saved.size, photos.size, preferences)
                // The file is complete; failing to remember it must not report the backup as failed.
                runCatching {
                    log.edit {
                        it[KEY_AT] = now
                        it[KEY_COUNTS] = listOf(counts.creations, counts.drafts, counts.favourites, counts.photos, if (preferences) 1 else 0).joinToString(",")
                    }
                }
                ExportReport(counts, wanted.size - photos.size)
            } catch (e: Throwable) {
                // An empty or half-written file must not pass for a backup. One that was never opened and already
                // has content is an older file the user picked to overwrite: that one stays.
                runCatching { if (opened || documents.input(uri)?.use { it.read() } == -1) documents.delete(uri) }
                throw e
            }
        }

    override suspend fun inspect(uri: String): RestorePreview = guarded(BackupFailure.READ) {
        clearStage()
        try {
            val input = documents.input(uri) ?: throw BackupException(BackupFailure.READ)
            val parsed = parse(input.use { BackupArchive.read(it, stage) })
            val plan = plan(parsed)
            staged = parsed
            val referenced = referencedPhotos(parsed.creations + parsed.drafts)
            RestorePreview(
                parsed.createdAt,
                BackupCounts(parsed.creations.size, parsed.drafts.size, parsed.favourites.size, parsed.photos.size, parsed.appearance != null),
                plan.alreadyHere, plan.copies,
                referenced.count { it !in parsed.photos && !File(photoDir, it).isFile },
            )
        } catch (e: Throwable) {
            clearStage()
            throw e
        }
    }

    override suspend fun restore(applyPreferences: Boolean): RestoreReport = guarded(BackupFailure.LOCAL_DATA) {
        val source = staged ?: throw BackupException(BackupFailure.READ)
        // A rollback that could not finish earlier goes first: its journal must not be overwritten.
        if (journal.isFile) {
            rollBack()
            check(!journal.exists()) { "journal" }
        }
        // Planned again: the device may have changed since the preview.
        val plan = plan(source)
        val before = themes.appearance.first()
        val appearance = source.appearance?.takeIf { applyPreferences }
        withContext(NonCancellable) {
            writeJournal(plan)
            try {
                photoDir.mkdirs()
                plan.photos.forEach { (name, file) -> file.copyTo(File(photoDir, name)) }
                plan.creations.forEach { designs.save(it).getOrThrow() }
                // After the creations: saving a design clears the draft that shares its id.
                plan.drafts.forEach { designs.saveDraft(it).getOrThrow() }
                plan.favourites.forEach { (id, at) -> favourites.restore(WidgetTemplateId(id), at) }
                appearance?.let { apply(it) }
                check(journal.delete()) { "journal" }
            } catch (e: Throwable) {
                runCatching { if (appearance != null) apply(before) }
                runCatching { rollBack() }
                val failure = if (e is IOException) BackupArchive.failureFor(e, BackupFailure.RESTORE_ROLLED_BACK) else BackupFailure.RESTORE_ROLLED_BACK
                throw BackupException(failure, e)
            }
        }
        clearStage()
        RestoreReport(
            BackupCounts(plan.creations.size, plan.drafts.size, plan.favourites.size, plan.photos.size, appearance != null),
            plan.alreadyHere,
        )
    }

    override suspend fun discard() = lock.withLock { withContext(io) { clearStage() } }

    override suspend fun recover() = lock.withLock {
        withContext(io) {
            runCatching { if (journal.isFile) rollBack() }
            clearStage()
        }
    }

    // ---- internals (under the lock, on io) ----

    private suspend fun <T> guarded(otherwise: BackupFailure, block: suspend () -> T): T = lock.withLock {
        withContext(io) {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (e: BackupException) {
                throw e
            } catch (e: IOException) {
                throw BackupException(BackupArchive.failureFor(e, otherwise), e)
            } catch (e: Exception) {
                throw BackupException(otherwise, e)
            }
        }
    }

    /** Re-reads storage so an unreadable store fails here instead of looking empty. */
    private suspend fun local(): Pair<List<WidgetDesign>, List<WidgetDesign>> {
        designs.reload().getOrElse { throw BackupException(BackupFailure.LOCAL_DATA, it) }
        return designs.designs.first() to designs.drafts.first()
    }

    private fun clearStage() {
        staged = null
        stage.deleteRecursively()
    }

    private fun parse(c: BackupArchive.Contents): Staged {
        fun read(folder: String) = c.texts.filterKeys { it.startsWith("$folder/") }.map { (name, bytes) ->
            val design = DesignCodec.decode(bytes.toString(Charsets.UTF_8)) ?: run {
                val schema = load(bytes).getProperty("schema")?.toIntOrNull()
                throw BackupException(if (schema != null && schema > DESIGN_SCHEMA_VERSION) BackupFailure.NEWER_VERSION else BackupFailure.CORRUPT)
            }
            if (name != "$folder/${design.id}.properties") throw BackupException(BackupFailure.CORRUPT)
            design
        }
        val creations = read("designs")
        if (creations.any { DesignRules.validate(it).isNotEmpty() }) throw BackupException(BackupFailure.CORRUPT)
        val saved = c.texts[BackupArchive.FAVOURITES]?.let { bytes ->
            val p = load(bytes)
            p.stringPropertyNames().associateWith { p.getProperty(it).toLongOrNull() ?: 0L }
        }.orEmpty()
        if (saved.size > MAX_FAVOURITES || saved.keys.any { !FAVOURITE_ID.matches(it) }) throw BackupException(BackupFailure.CORRUPT)
        val appearance = c.texts[BackupArchive.PREFERENCES]?.let { bytes ->
            val p = load(bytes)
            val d = Appearance()
            Appearance(
                ThemeMode.entries.firstOrNull { it.name == p.getProperty("theme") } ?: d.themeMode,
                AccentColor.entries.firstOrNull { it.name == p.getProperty("accent") } ?: d.accent,
                p.getProperty("animations")?.toBooleanStrictOrNull() ?: d.animations,
            )
        }
        return Staged(c.createdAt, creations, read("drafts"), saved, appearance, c.photos)
    }

    private suspend fun plan(source: Staged): Plan {
        val (localCreations, localDrafts) = local()
        val here = localCreations.associateBy { it.id }
        val hereDrafts = localDrafts.associateBy { it.id }

        // Photos first: a clashing name is renamed and every reference follows before designs are compared.
        val photos = LinkedHashMap<String, File>()
        val renamed = HashMap<String, String>()
        source.photos.forEach { (name, file) ->
            val bytes = file.readBytes()
            var target = name
            while (File(photoDir, target).isFile && !File(photoDir, target).readBytes().contentEquals(bytes)) {
                target = "photo-${UUID.nameUUIDFromBytes(target.toByteArray() + bytes)}.jpg"
            }
            if (target != name) renamed[name] = target
            if (!File(photoDir, target).isFile) photos[target] = file
        }

        val creations = ArrayList<WidgetDesign>()
        val drafts = ArrayList<WidgetDesign>()
        var alreadyHere = 0
        var copies = 0
        val incomingCreations = source.creations.associate { it.id to it.withPhotos(renamed) }
        val incomingDrafts = source.drafts.associate { it.id to it.withPhotos(renamed) }
        (incomingCreations.keys + incomingDrafts.keys).forEach { id ->
            val creation = incomingCreations[id]
            val draft = incomingDrafts[id]
            val count = listOfNotNull(creation, draft).size
            // A creation and its draft share an id, so they move together. The copy id is derived from the content,
            // which makes restoring the same file twice skip rather than duplicate.
            val seed = listOfNotNull(creation, draft).joinToString { DesignCodec.encode(it.copy(updatedAt = 0)) }
            var targetId = id
            var attempt = 0
            while (true) {
                val copy = attempt > 0
                val wantCreation = creation?.let { if (copy) it.asCopy(targetId) else it }
                val wantDraft = draft?.let { if (copy) it.asCopy(targetId) else it }
                val oldCreation = here[targetId]
                val oldDraft = hereDrafts[targetId]
                if (oldCreation == null && oldDraft == null) {
                    wantCreation?.let(creations::add)
                    wantDraft?.let(drafts::add)
                    if (copy) copies += count
                    break
                }
                if ((wantCreation == null || wantCreation == oldCreation) && (wantDraft == null || wantDraft == oldDraft)) {
                    alreadyHere += count
                    break
                }
                targetId = UUID.nameUUIDFromBytes("$id|${attempt++}|$seed".toByteArray()).toString()
            }
        }
        val have = favourites.saved.first().keys.mapTo(HashSet()) { it.value }
        return Plan(creations, drafts, photos, source.favourites.filterKeys { it !in have }, alreadyHere, copies)
    }

    private fun WidgetDesign.asCopy(newId: String) =
        copy(id = newId, name = name.take(MAX_NAME_LENGTH - RESTORED_SUFFIX.length) + RESTORED_SUFFIX)

    /** `p.file` for a Photo design, `f.<component>.x.p.file` inside Fusion. */
    private fun WidgetDesign.withPhotos(renamed: Map<String, String>): WidgetDesign =
        if (renamed.isEmpty()) this
        else copy(extras = extras.mapValues { (k, v) -> if (k == "p.file" || k.endsWith(".x.p.file")) renamed[v] ?: v else v })

    private suspend fun apply(a: Appearance) {
        themes.setThemeMode(a.themeMode)
        themes.setAccent(a.accent)
        themes.setAnimations(a.animations)
    }

    private fun writeJournal(plan: Plan) {
        journal.parentFile?.mkdirs()
        val tmp = File(journal.path + ".tmp")
        tmp.writeBytes(
            properties(
                mapOf(
                    "designs" to (plan.creations + plan.drafts).map { it.id }.distinct().joinToString(","),
                    "photos" to plan.photos.keys.joinToString(","),
                    "favourites" to plan.favourites.keys.joinToString(","),
                ),
            ),
        )
        journal.delete()
        check(tmp.renameTo(journal)) { "journal" }
    }

    /** Everything journalled was absent before the restore, so removing it cannot touch older data. */
    private suspend fun rollBack() {
        val p = load(journal.readBytes())
        fun list(key: String) = p.getProperty(key).orEmpty().split(',').filter { it.isNotBlank() }
        val ids = list("designs")
        ids.forEach { designs.delete(it) }
        list("photos").filter(BackupArchive::isPhotoName).forEach { File(photoDir, it).delete() }
        list("favourites").forEach { favourites.remove(WidgetTemplateId(it)) }
        // Kept for the next start if a design could not be removed.
        if (ids.all { designs.get(it) == null && designs.getDraft(it) == null }) journal.delete()
    }

    private fun properties(values: Map<String, String>): ByteArray = ByteArrayOutputStream()
        .also { out -> Properties().apply { values.forEach { (k, v) -> setProperty(k, v) } }.store(out, null) }
        .toByteArray()

    private fun load(bytes: ByteArray) = Properties().apply { load(bytes.inputStream()) }

    private companion object {
        val KEY_AT = longPreferencesKey("backup_last_at")
        val KEY_COUNTS = stringPreferencesKey("backup_last_counts")
    }
}
