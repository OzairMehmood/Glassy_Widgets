package com.lumina.glasswidgets.app.feature.settings.presentation

import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import android.content.ActivityNotFoundException
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.domain.backup.BackupContent
import com.lumina.glasswidgets.app.domain.backup.BackupCounts
import com.lumina.glasswidgets.app.domain.backup.BackupFailure
import com.lumina.glasswidgets.app.domain.backup.RestorePreview
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun BackupRoute(reduceMotion: Boolean, onBack: () -> Unit) {
    val activity = checkNotNull(LocalActivity.current as? ComponentActivity)
    val viewModel = remember(activity) { ViewModelProvider(activity)[BackupViewModel::class.java] }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val noPicker = stringResource(R.string.permissions_settings_unavailable)
    // Saveable so the choice survives the process being killed while the system file picker is open.
    var chosen by rememberSaveable { mutableStateOf(BackupContent.entries.joinToString(",") { it.name }) }
    val contents = BackupContent.entries.filter { it.name in chosen.split(',') }.toSet()

    // A cancelled picker returns null: nothing to do.
    val create = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) viewModel.export(uri.toString(), contents)
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) viewModel.inspect(uri.toString())
    }
    fun launch(block: () -> Unit) {
        try {
            block()
        } catch (_: ActivityNotFoundException) {
            scope.launch { snackbar.showSnackbar(noPicker) }
        }
    }

    LifecycleResumeEffect(viewModel) {
        viewModel.load()
        onPauseOrDispose {}
    }

    BackupScreen(
        state, contents, reduceMotion, snackbar,
        onBack = onBack,
        onToggle = { item -> chosen = (if (item in contents) contents - item else contents + item).joinToString(",") { it.name } },
        onCreate = { launch { create.launch("glassy-backup-${SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())}.zip") } },
        // Providers label ZIP files inconsistently, so anything can be picked; the content is what is validated.
        onChoose = { launch { open.launch(arrayOf("*/*")) } },
        onRetry = viewModel::load,
        onRestore = viewModel::restore,
        onCancelRestore = viewModel::cancelRestore,
    )
}

/** Stateless Backup and restore screen (Screen 32). */
@Composable
internal fun BackupScreen(
    state: BackupUiState,
    contents: Set<BackupContent>,
    reduceMotion: Boolean,
    snackbar: SnackbarHostState,
    onBack: () -> Unit,
    onToggle: (BackupContent) -> Unit,
    onCreate: () -> Unit,
    onChoose: () -> Unit,
    onRetry: () -> Unit,
    onRestore: (Boolean) -> Unit,
    onCancelRestore: () -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background, snackbarHost = { SnackbarHost(snackbar) }, bottomBar = { BottomBanner(AdsConfig.BACKUP_BANNER) }) { inner ->
        Box(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                Modifier.widthIn(max = 640.dp).fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item { Header(onBack, R.string.backup_eyebrow, R.string.backup_title, R.string.backup_subtitle) }
                item {
                    Panel(stringResource(R.string.backup_privacy)) {
                        Body(stringResource(R.string.backup_privacy_body))
                        Body(stringResource(R.string.backup_auto_body))
                    }
                }
                item { BackupPanel(state, contents, onToggle, onCreate, onRetry) }
                item { AdNative(AdsConfig.BACKUP_NATIVE) }
                item { RestorePanel(state, reduceMotion, onChoose) }
            }
        }
    }
    val preview = state.preview
    if (preview != null && state.task == BackupTask.Idle) ConfirmRestore(preview, onRestore, onCancelRestore)
}

@Composable
private fun BackupPanel(
    state: BackupUiState,
    contents: Set<BackupContent>,
    onToggle: (BackupContent) -> Unit,
    onCreate: () -> Unit,
    onRetry: () -> Unit,
) {
    Panel(stringResource(R.string.backup_section)) {
        val inventory = state.inventory
        val idle = state.task == BackupTask.Idle
        when {
            state.loadFailed -> {
                Status(stringResource(R.string.backup_load_failed))
                Primary(R.string.backup_retry, onRetry)
            }
            inventory == null -> Status(stringResource(R.string.backup_loading))
            else -> {
                val selection = inventory.selection(contents)
                @Composable
                fun choice(item: BackupContent, label: String) = Check(label, item in contents, idle) { onToggle(item) }
                choice(BackupContent.CREATIONS, stringResource(R.string.backup_creations, inventory.creations))
                choice(BackupContent.DRAFTS, stringResource(R.string.backup_drafts, inventory.drafts))
                choice(BackupContent.FAVOURITES, stringResource(R.string.backup_favourites, inventory.favourites))
                choice(BackupContent.PHOTOS, stringResource(R.string.backup_photos, selection.photos))
                choice(BackupContent.PREFERENCES, stringResource(R.string.backup_preferences))
                Body(stringResource(R.string.backup_photos_note))
                if (BackupContent.PHOTOS !in contents && selection.designsUsingPhotos > 0) {
                    Status(stringResource(R.string.backup_photos_omitted, selection.designsUsingPhotos))
                }
                if (selection.empty) Body(stringResource(R.string.backup_nothing))
                Primary(R.string.backup_create, onCreate, enabled = idle && !selection.empty)
            }
        }
        (state.task as? BackupTask.Exporting)?.let { task ->
            if (task.total == 0) {
                Status(stringResource(R.string.backup_preparing))
            } else {
                Status(stringResource(R.string.backup_creating, task.done, task.total))
                LinearProgressIndicator({ task.done.toFloat() / task.total }, Modifier.fillMaxWidth())
            }
        }
        when (val outcome = state.outcome) {
            is BackupOutcome.Exported -> {
                Status(stringResource(R.string.backup_done))
                if (outcome.report.missingPhotos > 0) Body(stringResource(R.string.backup_missing_export, outcome.report.missingPhotos))
            }
            is BackupOutcome.ExportFailed -> Status(stringResource(outcome.failure.messageRes))
            else -> Unit
        }
        val last = state.last
        if (last == null) {
            Body(stringResource(R.string.backup_never))
        } else {
            Body(stringResource(R.string.backup_last, date(last.at)))
            Counts(last.counts)
        }
    }
}

@Composable
private fun RestorePanel(state: BackupUiState, reduceMotion: Boolean, onChoose: () -> Unit) {
    Panel(stringResource(R.string.backup_restore_section)) {
        Body(stringResource(R.string.backup_restore_body))
        Primary(R.string.backup_choose, onChoose, enabled = state.task == BackupTask.Idle)
        val busy = when (state.task) {
            BackupTask.Checking -> R.string.backup_checking
            BackupTask.Restoring -> R.string.backup_restoring
            else -> null
        }
        if (busy != null) {
            Status(stringResource(busy))
            if (!reduceMotion) CircularProgressIndicator()
        }
        when (val outcome = state.outcome) {
            is BackupOutcome.Restored -> {
                Status(stringResource(R.string.backup_restored))
                Counts(outcome.report.added)
                if (outcome.report.skipped > 0) Body(stringResource(R.string.backup_restored_skipped, outcome.report.skipped))
                if (outcome.report.added.preferences) Body(stringResource(R.string.backup_restored_preferences))
                Body(stringResource(R.string.backup_confirm_home))
            }
            is BackupOutcome.RestoreFailed -> Status(stringResource(outcome.failure.messageRes))
            else -> Unit
        }
    }
}

@Composable
private fun ConfirmRestore(preview: RestorePreview, onRestore: (Boolean) -> Unit, onCancel: () -> Unit) {
    // Off by default: replacing preferences is the one change that is not additive.
    var preferences by rememberSaveable(preview) { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onCancel,
        title = { Text(stringResource(R.string.backup_confirm_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Body(stringResource(R.string.backup_confirm_created, date(preview.createdAt)))
                Counts(preview.counts)
                if (preview.alreadyHere > 0) Body(stringResource(R.string.backup_confirm_already, preview.alreadyHere))
                if (preview.copies > 0) Body(stringResource(R.string.backup_confirm_copies, preview.copies))
                if (preview.missingPhotos > 0) Body(stringResource(R.string.backup_confirm_missing, preview.missingPhotos))
                Body(stringResource(R.string.backup_confirm_home))
                if (preview.counts.preferences) {
                    Check(stringResource(R.string.backup_confirm_preferences), preferences, true) { preferences = !preferences }
                }
            }
        },
        confirmButton = { TextButton({ onRestore(preferences) }) { Text(stringResource(R.string.backup_restore_button)) } },
        dismissButton = { TextButton(onCancel) { Text(stringResource(R.string.backup_cancel)) } },
    )
}

@Composable
private fun Check(label: String, checked: Boolean, enabled: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = GlassySize.MinTouchTarget)
            .toggleable(checked, enabled = enabled, role = Role.Checkbox) { onToggle() },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked, onCheckedChange = null, enabled = enabled)
        Text(label, color = homeColors().textPrimary)
    }
}

@Composable
private fun Counts(counts: BackupCounts) {
    Body(stringResource(R.string.backup_counts, counts.creations, counts.drafts, counts.favourites, counts.photos))
    if (counts.preferences) Body(stringResource(R.string.backup_counts_preferences))
}

private fun date(at: Long): String = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(at))

private val BackupFailure.messageRes: Int
    get() = when (this) {
        BackupFailure.NOT_A_BACKUP -> R.string.backup_error_not_backup
        BackupFailure.CORRUPT -> R.string.backup_error_corrupt
        BackupFailure.UNSAFE -> R.string.backup_error_unsafe
        BackupFailure.NEWER_VERSION -> R.string.backup_error_newer
        BackupFailure.TOO_LARGE -> R.string.backup_error_large
        BackupFailure.NO_SPACE -> R.string.backup_error_space
        BackupFailure.READ -> R.string.backup_error_read
        BackupFailure.WRITE -> R.string.backup_error_write
        BackupFailure.LOCAL_DATA -> R.string.backup_error_local
        BackupFailure.RESTORE_ROLLED_BACK -> R.string.backup_error_rolled_back
    }
