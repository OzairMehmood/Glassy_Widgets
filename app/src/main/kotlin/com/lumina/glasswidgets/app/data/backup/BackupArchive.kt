package com.lumina.glasswidgets.app.data.backup

import com.lumina.glasswidgets.app.domain.backup.BackupException
import com.lumina.glasswidgets.app.domain.backup.BackupFailure
import java.io.ByteArrayOutputStream
import java.io.EOFException
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.MessageDigest
import java.util.Properties
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Backup format 1: a ZIP holding `designs/<id>.properties`, `drafts/<id>.properties`, `photos/<name>.jpg`,
 * `favourites.properties`, `preferences.properties` and, last, `manifest.properties` with the format, version,
 * creation time and the size and SHA-256 of every other entry. Not encrypted and not signed: the checksums
 * detect damage, not tampering.
 */
internal object BackupArchive {
    const val MANIFEST = "manifest.properties"
    const val FAVOURITES = "favourites.properties"
    const val PREFERENCES = "preferences.properties"
    const val FORMAT = "glassy-backup"
    const val VERSION = 1

    const val MAX_ENTRIES = 4000
    const val MAX_TEXT_BYTES = 256 * 1024
    const val MAX_PHOTO_BYTES = 5 * 1024 * 1024
    const val MAX_TOTAL_BYTES = 250L * 1024 * 1024
    private const val MAX_MANIFEST_BYTES = 1024 * 1024
    private const val MAX_TEXT_TOTAL_BYTES = 16 * 1024 * 1024

    private val TEXT = Regex("(designs|drafts)/[A-Za-z0-9-]{1,64}\\.properties|favourites\\.properties|preferences\\.properties")
    private val PHOTO = Regex("photos/[A-Za-z0-9-]{1,80}\\.jpg")

    private fun sha(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

    private fun limit(name: String) = if (PHOTO.matches(name)) MAX_PHOTO_BYTES else MAX_TEXT_BYTES

    fun isPhotoName(file: String) = PHOTO.matches("photos/$file")

    /** [entries] are read one at a time, so memory holds one file. */
    fun write(out: OutputStream, createdAt: Long, entries: List<Pair<String, () -> ByteArray>>, progress: (Int, Int) -> Unit) {
        if (entries.size >= MAX_ENTRIES) throw BackupException(BackupFailure.TOO_LARGE)
        val manifest = Properties().apply {
            setProperty("format", FORMAT)
            setProperty("version", VERSION.toString())
            setProperty("created", createdAt.toString())
        }
        var total = 0L
        ZipOutputStream(out).use { zip ->
            entries.forEachIndexed { i, (name, read) ->
                val bytes = read()
                total += bytes.size
                if (bytes.size > limit(name) || total > MAX_TOTAL_BYTES) throw BackupException(BackupFailure.TOO_LARGE)
                zip.put(name, bytes)
                manifest.setProperty("entry.$name", "${bytes.size}:${sha(bytes)}")
                progress(i + 1, entries.size)
            }
            zip.put(MANIFEST, ByteArrayOutputStream().also { manifest.store(it, null) }.toByteArray())
        }
    }

    private fun ZipOutputStream.put(name: String, bytes: ByteArray) {
        putNextEntry(ZipEntry(name))
        write(bytes)
        closeEntry()
    }

    class Contents(val createdAt: Long, val texts: Map<String, ByteArray>, val photos: Map<String, File>)

    /**
     * Reads and verifies the whole archive. Entry names must match the fixed layout (so no traversal is possible),
     * sizes are counted from the bytes actually inflated, and the entries must be exactly those the manifest lists.
     * Photos are staged in [stage]; nothing else is written.
     */
    fun read(input: InputStream, stage: File): Contents {
        val texts = HashMap<String, ByteArray>()
        val photos = HashMap<String, File>()
        val found = HashMap<String, String>()
        var manifest: Properties? = null
        var total = 0L
        var textTotal = 0
        try {
            val zip = ZipInputStream(input)
            var entry = zip.nextEntry ?: throw BackupException(BackupFailure.NOT_A_BACKUP)
            while (true) {
                val name = entry.name
                val isManifest = name == MANIFEST
                val isPhoto = PHOTO.matches(name)
                if (!isManifest && !isPhoto && !TEXT.matches(name)) throw BackupException(BackupFailure.UNSAFE)
                if (name in found || (isManifest && manifest != null)) throw BackupException(BackupFailure.CORRUPT)
                if (found.size >= MAX_ENTRIES) throw BackupException(BackupFailure.TOO_LARGE)
                val bytes = zip.readCapped(if (isManifest) MAX_MANIFEST_BYTES else limit(name))
                total += bytes.size
                if (!isPhoto) textTotal += bytes.size
                if (total > MAX_TOTAL_BYTES || textTotal > MAX_TEXT_TOTAL_BYTES) throw BackupException(BackupFailure.TOO_LARGE)
                if (isManifest) {
                    manifest = Properties().apply { load(bytes.inputStream()) }
                } else {
                    found[name] = "${bytes.size}:${sha(bytes)}"
                    if (isPhoto) {
                        if (bytes.size < 2 || bytes[0] != 0xFF.toByte() || bytes[1] != 0xD8.toByte()) throw BackupException(BackupFailure.CORRUPT)
                        val file = name.removePrefix("photos/")
                        stage.mkdirs()
                        photos[file] = File(stage, file).apply { writeBytes(bytes) }
                    } else {
                        texts[name] = bytes
                    }
                }
                entry = zip.nextEntry ?: break
            }
        } catch (e: ZipException) {
            throw BackupException(BackupFailure.CORRUPT, e)
        } catch (e: EOFException) {
            throw BackupException(BackupFailure.CORRUPT, e)
        } catch (e: IllegalArgumentException) {
            throw BackupException(BackupFailure.CORRUPT, e)
        }
        val m = manifest ?: throw BackupException(BackupFailure.NOT_A_BACKUP)
        if (m.getProperty("format") != FORMAT) throw BackupException(BackupFailure.NOT_A_BACKUP)
        val version = m.getProperty("version")?.toIntOrNull() ?: throw BackupException(BackupFailure.CORRUPT)
        if (version > VERSION) throw BackupException(BackupFailure.NEWER_VERSION)
        val listed = m.stringPropertyNames().filter { it.startsWith("entry.") }.associate { it.removePrefix("entry.") to m.getProperty(it) }
        if (version < 1 || listed != found) throw BackupException(BackupFailure.CORRUPT)
        return Contents(m.getProperty("created")?.toLongOrNull() ?: 0L, texts, photos)
    }

    private fun InputStream.readCapped(max: Int): ByteArray {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(16 * 1024)
        while (true) {
            val n = read(buffer)
            if (n < 0) return out.toByteArray()
            if (out.size() + n > max) throw BackupException(BackupFailure.TOO_LARGE)
            out.write(buffer, 0, n)
        }
    }

    fun failureFor(e: IOException, otherwise: BackupFailure) =
        if (e.message?.contains("ENOSPC") == true || e.message?.contains("No space") == true) BackupFailure.NO_SPACE else otherwise
}
