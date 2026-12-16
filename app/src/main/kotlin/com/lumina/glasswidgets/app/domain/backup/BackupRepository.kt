package com.lumina.glasswidgets.app.domain.backup

import kotlinx.coroutines.flow.Flow

/** What a backup may carry. Installed widget bindings, permissions and caches are never part of one. */
enum class BackupContent { CREATIONS, DRAFTS, FAVOURITES, PHOTOS, PREFERENCES }

enum class BackupFailure { NOT_A_BACKUP, CORRUPT, UNSAFE, NEWER_VERSION, TOO_LARGE, NO_SPACE, READ, WRITE, LOCAL_DATA, RESTORE_ROLLED_BACK }

class BackupException(val failure: BackupFailure, cause: Throwable? = null) : Exception(failure.name, cause)

/** What is on this device now. Photo sets are the files the designs refer to, Fusion components included. */
data class BackupInventory(
    val creations: Int = 0,
    val drafts: Int = 0,
    val favourites: Int = 0,
    val creationPhotos: Set<String> = emptySet(),
    val draftPhotos: Set<String> = emptySet(),
    val creationsWithPhotos: Int = 0,
    val draftsWithPhotos: Int = 0,
)

data class BackupCounts(
    val creations: Int = 0,
    val drafts: Int = 0,
    val favourites: Int = 0,
    val photos: Int = 0,
    val preferences: Boolean = false,
)

data class LastBackup(val at: Long, val counts: BackupCounts)

data class ExportReport(val counts: BackupCounts, val missingPhotos: Int)

/** A validated, staged backup awaiting confirmation. */
data class RestorePreview(
    val createdAt: Long,
    val counts: BackupCounts,
    /** Creations and drafts that are identical to ones on this device and will be skipped. */
    val alreadyHere: Int,
    /** Creations and drafts that clash with a different local one and will be added as copies. */
    val copies: Int,
    val missingPhotos: Int,
)

data class RestoreReport(val added: BackupCounts, val skipped: Int)

/** Documents are Storage Access Framework URIs. Every failure is a [BackupException]. */
interface BackupRepository {
    val lastBackup: Flow<LastBackup?>

    suspend fun inventory(): BackupInventory
    suspend fun export(uri: String, contents: Set<BackupContent>, progress: (done: Int, total: Int) -> Unit = { _, _ -> }): ExportReport

    /** Validates and stages the whole archive; nothing on the device changes. */
    suspend fun inspect(uri: String): RestorePreview

    /** Merges the staged archive. Adds only, except preferences when [applyPreferences]; all or nothing. */
    suspend fun restore(applyPreferences: Boolean): RestoreReport
    suspend fun discard()

    /** Undoes a restore the process did not survive. Called once at app start. */
    suspend fun recover()
}
