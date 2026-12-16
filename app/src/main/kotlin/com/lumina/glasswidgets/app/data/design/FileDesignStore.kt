package com.lumina.glasswidgets.app.data.design

import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Properties

/**
 * App-private file persistence: one file per design/draft (atomic tmp+rename) and one bindings file.
 * Corrupt files are skipped on read, never crash the app or widget.
 */
class FileDesignStore(
    private val root: File,
    private val io: CoroutineDispatcher,
) : DesignRepository, WidgetBindingRepository {

    private val lock = Mutex()
    private val designDir = File(root, "designs")
    private val draftDir = File(root, "drafts")
    private val bindingFile = File(root, "bindings.properties")

    private val designState = MutableStateFlow<List<WidgetDesign>?>(null)
    private val draftState = MutableStateFlow<List<WidgetDesign>?>(null)
    private val bindingState = MutableStateFlow<Map<Int, String>?>(null)
    private var pending: Pair<String, Long>? = null

    override val designs: Flow<List<WidgetDesign>> = loaded(designState) { readAll(designDir) }
    override val drafts: Flow<List<WidgetDesign>> = loaded(draftState) { readAll(draftDir) }
    override val bindings: Flow<Map<Int, String>> = loaded(bindingState) { readBindings() }

    /** First collector triggers one disk read on [io]; afterwards writes push new values. */
    private fun <T : Any> loaded(state: MutableStateFlow<T?>, load: () -> T): Flow<T> = flow {
        if (state.value == null) {
            val first = guarded(load).getOrNull()
            if (first != null) state.compareAndSet(null, first)
        }
        emitAll(state.filterNotNull())
    }

    override suspend fun reload(): Result<Unit> = guarded {
        val designs = readAll(designDir); val drafts = readAll(draftDir); val bound = readBindings()
        designState.value = designs; draftState.value = drafts; bindingState.value = bound
    }

    override suspend fun get(id: String) = read(File(designDir, fileName(id)))
    override suspend fun getDraft(id: String) = read(File(draftDir, fileName(id)))

    override suspend fun save(design: WidgetDesign): Result<Unit> = guarded {
        val issues = DesignRules.validate(design)
        require(issues.isEmpty()) { issues.joinToString() }
        write(File(designDir, fileName(design.id)), design)
        File(draftDir, fileName(design.id)).delete()
        designState.value = readAll(designDir)
        draftState.value = readAll(draftDir)
    }

    override suspend fun saveDraft(design: WidgetDesign): Result<Unit> = guarded {
        write(File(draftDir, fileName(design.id)), design)
        draftState.value = readAll(draftDir)
    }

    override suspend fun discardDraft(id: String) {
        guarded { File(draftDir, fileName(id)).delete(); draftState.value = readAll(draftDir) }
    }

    /** Removing a design also removes its bindings so no instance points at a missing design. */
    override suspend fun delete(id: String) {
        guarded {
            File(designDir, fileName(id)).delete()
            File(draftDir, fileName(id)).delete()
            val kept = readBindings().filterValues { it != id }
            writeBindings(kept)
            designState.value = readAll(designDir)
            draftState.value = readAll(draftDir)
        }
    }

    override suspend fun designIdFor(appWidgetId: Int) = guarded { readBindings()[appWidgetId] }.getOrNull()
    override suspend fun widgetIdsFor(designId: String) =
        guarded { readBindings().filterValues { it == designId }.keys.sorted() }.getOrDefault(emptyList())

    override suspend fun bind(appWidgetId: Int, designId: String) {
        guarded { writeBindings(readBindings() + (appWidgetId to designId)) }
    }

    override suspend fun unbind(appWidgetId: Int) {
        guarded { writeBindings(readBindings() - appWidgetId) }
    }

    override suspend fun remap(oldId: Int, newId: Int) {
        guarded {
            val m = readBindings()
            m[oldId]?.let { writeBindings(m - oldId + (newId to it)) }
        }
    }

    override suspend fun setPending(designId: String, now: Long): Boolean = guarded {
        val cur = pending
        if (cur != null && now - cur.second < PENDING_TTL_MS && cur.first != designId) false
        else { pending = designId to now; true }
    }.getOrDefault(false)

    override suspend fun claimPending(now: Long): String? = guarded {
        val cur = pending
        pending = null
        cur?.takeIf { now - it.second < PENDING_TTL_MS }?.first
    }.getOrNull()

    override suspend fun clearPending() { guarded { pending = null } }

    // ---- internals (call only under the lock, on io) ----

    private suspend fun <T> guarded(block: () -> T): Result<T> = withContext(io) {
        lock.withLock { runCatching(block) }
    }

    private fun fileName(id: String): String {
        require(id.isNotBlank() && id.all { it.isLetterOrDigit() || it == '-' }) { "unsafe id" }
        return "$id.properties"
    }

    private fun write(target: File, d: WidgetDesign) = atomicWrite(target, DesignCodec.encode(d))

    private fun atomicWrite(target: File, text: String) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, target.name + ".tmp")
        tmp.writeText(text)
        check(tmp.renameTo(target) || (target.delete() && tmp.renameTo(target))) { "rename failed" }
    }

    private fun read(f: File): WidgetDesign? =
        runCatching { if (f.isFile) DesignCodec.decode(f.readText()) else null }.getOrNull()

    private fun readAll(dir: File): List<WidgetDesign> =
        // listFiles() is null for a missing directory (nothing saved yet) but also when it cannot be read: only the latter is an error.
        (dir.listFiles { f -> f.name.endsWith(".properties") } ?: if (dir.exists()) throw java.io.IOException("cannot list ${dir.name}") else emptyArray())
            .mapNotNull { read(it) }.sortedByDescending { it.updatedAt }

    /** Throws when the file exists but cannot be read: treating that as "no bindings" would let the next bind() erase them all. */
    private fun readBindings(): Map<Int, String> {
        if (!bindingFile.isFile) return emptyMap()
        val p = Properties().apply { bindingFile.reader().use { load(it) } }
        return p.stringPropertyNames().mapNotNull { k -> k.toIntOrNull()?.let { it to p.getProperty(k) } }.toMap()
    }

    private fun writeBindings(m: Map<Int, String>) {
        val p = Properties().apply { m.forEach { (k, v) -> setProperty(k.toString(), v) } }
        atomicWrite(bindingFile, java.io.StringWriter().also { p.store(it, null) }.toString())
        bindingState.value = m
    }

    private companion object {
        const val PENDING_TTL_MS = 60_000L
    }
}
