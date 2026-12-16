package com.lumina.glasswidgets.app.feature.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.domain.backup.BackupContent
import com.lumina.glasswidgets.app.domain.backup.BackupException
import com.lumina.glasswidgets.app.domain.backup.BackupFailure
import com.lumina.glasswidgets.app.domain.backup.BackupInventory
import com.lumina.glasswidgets.app.domain.backup.BackupRepository
import com.lumina.glasswidgets.app.domain.backup.ExportReport
import com.lumina.glasswidgets.app.domain.backup.LastBackup
import com.lumina.glasswidgets.app.domain.backup.RestorePreview
import com.lumina.glasswidgets.app.domain.backup.RestoreReport
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** What one choice of checkboxes would put in the file. Photos only travel with the designs that use them. */
data class BackupSelection(val photos: Int, val designsUsingPhotos: Int, val empty: Boolean)

fun BackupInventory.selection(contents: Set<BackupContent>): BackupSelection {
    val c = BackupContent.CREATIONS in contents
    val d = BackupContent.DRAFTS in contents
    val names = (if (c) creationPhotos else emptySet()) + (if (d) draftPhotos else emptySet())
    val items = (if (c) creations else 0) + (if (d) drafts else 0) + (if (BackupContent.FAVOURITES in contents) favourites else 0)
    return BackupSelection(
        photos = names.size,
        designsUsingPhotos = (if (c) creationsWithPhotos else 0) + (if (d) draftsWithPhotos else 0),
        empty = items == 0 && BackupContent.PREFERENCES !in contents,
    )
}

sealed interface BackupTask {
    data object Idle : BackupTask
    data class Exporting(val done: Int = 0, val total: Int = 0) : BackupTask
    data object Checking : BackupTask
    data object Restoring : BackupTask
}

sealed interface BackupOutcome {
    data class Exported(val report: ExportReport) : BackupOutcome
    data class ExportFailed(val failure: BackupFailure) : BackupOutcome
    data class Restored(val report: RestoreReport) : BackupOutcome
    data class RestoreFailed(val failure: BackupFailure) : BackupOutcome
}

data class BackupUiState(
    val inventory: BackupInventory? = null,
    val loadFailed: Boolean = false,
    val last: LastBackup? = null,
    val task: BackupTask = BackupTask.Idle,
    /** Non-null while a validated file is waiting for confirmation. */
    val preview: RestorePreview? = null,
    val outcome: BackupOutcome? = null,
)

@HiltViewModel
class BackupViewModel @Inject constructor(private val backups: BackupRepository) : ViewModel() {
    private val state = MutableStateFlow(BackupUiState())
    val uiState: StateFlow<BackupUiState> = state.asStateFlow()

    init {
        viewModelScope.launch { backups.lastBackup.catch { }.collect { last -> state.update { it.copy(last = last) } } }
    }

    fun load() {
        viewModelScope.launch {
            runCatching { backups.inventory() }.fold(
                { inventory -> state.update { it.copy(inventory = inventory, loadFailed = false) } },
                { state.update { it.copy(inventory = null, loadFailed = true) } },
            )
        }
    }

    fun export(uri: String, contents: Set<BackupContent>) = run(BackupTask.Exporting(), BackupOutcome::ExportFailed, BackupFailure.WRITE) {
        val report = backups.export(uri, contents) { done, total -> state.update { it.copy(task = BackupTask.Exporting(done, total)) } }
        state.update { it.copy(outcome = BackupOutcome.Exported(report)) }
    }

    fun inspect(uri: String) = run(BackupTask.Checking, BackupOutcome::RestoreFailed, BackupFailure.READ) {
        val preview = backups.inspect(uri)
        state.update { it.copy(preview = preview) }
    }

    fun restore(applyPreferences: Boolean) {
        if (state.value.preview == null) return
        run(BackupTask.Restoring, BackupOutcome::RestoreFailed, BackupFailure.RESTORE_ROLLED_BACK) {
            val report = backups.restore(applyPreferences)
            state.update { it.copy(outcome = BackupOutcome.Restored(report)) }
            load()
        }
    }

    fun cancelRestore() {
        if (state.value.task != BackupTask.Idle) return
        state.update { it.copy(preview = null) }
        viewModelScope.launch { runCatching { backups.discard() } }
    }

    /** One operation at a time; a repeated tap is ignored. */
    private fun run(task: BackupTask, failed: (BackupFailure) -> BackupOutcome, otherwise: BackupFailure, block: suspend () -> Unit) {
        if (state.value.task != BackupTask.Idle) return
        state.update { it.copy(task = task, outcome = null) }
        viewModelScope.launch {
            try {
                block()
                state.update { it.copy(task = BackupTask.Idle, preview = if (task == BackupTask.Restoring) null else it.preview) }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                state.update { it.copy(task = BackupTask.Idle, preview = null, outcome = failed((e as? BackupException)?.failure ?: otherwise)) }
            }
        }
    }
}
