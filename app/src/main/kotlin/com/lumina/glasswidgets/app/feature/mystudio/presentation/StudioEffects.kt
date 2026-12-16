package com.lumina.glasswidgets.app.feature.mystudio.presentation

import android.appwidget.AppWidgetManager
import android.content.Intent
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.lumina.glasswidgets.app.widget.config.WidgetConfigActivity
import com.lumina.glasswidgets.app.R

/**
 * Shared by all three Studio routes: shows each one-shot message once and performs each one-shot navigation once.
 * The snackbar text is resolved during composition so a configuration change cannot leave stale text behind.
 */
@Composable
internal fun StudioEffects(
    state: MyStudioUiState,
    onAction: (MyStudioAction) -> Unit,
    snackbar: SnackbarHostState,
    onEdit: (String) -> Unit,
    onSimulate: (String) -> Unit,
) {
    val context = LocalContext.current
    val message = state.message
    val text = message?.let { stringResource(it.kind.res, it.arg) }
    LaunchedEffect(message?.token) {
        if (text != null) {
            onAction(MyStudioAction.MessageShown)
            snackbar.showSnackbar(text)
        }
    }

    val nav = state.navigation
    LaunchedEffect(nav) {
        if (nav == null) return@LaunchedEffect
        onAction(MyStudioAction.NavigationHandled)
        when (nav) {
            is StudioNav.Edit -> onEdit(nav.designId)
            is StudioNav.Simulate -> onSimulate(nav.designId)
            // The widget's own configuration screen (WidgetConfigActivity) for exactly this instance; cancelling leaves it untouched.
            is StudioNav.Repair -> runCatching {
                context.startActivity(
                    // Explicit: an implicit startActivity needs a DEFAULT category the filter does not have.
                    Intent(context, WidgetConfigActivity::class.java).setAction(AppWidgetManager.ACTION_APPWIDGET_CONFIGURE)
                        .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, nav.appWidgetId),
                )
            }
        }
    }
}

private val MessageKind.res: Int
    get() = when (this) {
        MessageKind.Renamed -> R.string.mystudio_msg_renamed
        MessageKind.Duplicated -> R.string.mystudio_msg_duplicated
        MessageKind.DesignDeleted -> R.string.mystudio_msg_design_deleted
        MessageKind.DraftDeleted -> R.string.mystudio_msg_draft_deleted
        MessageKind.UpdateRequested -> R.string.mystudio_msg_refreshed
        MessageKind.IndependentCopy -> R.string.mystudio_msg_copy
        MessageKind.DesignApplied -> R.string.mystudio_msg_applied
        MessageKind.BulkDeleted -> R.string.mystudio_msg_bulk_deleted
        MessageKind.BulkPartial -> R.string.mystudio_msg_bulk_partial
        MessageKind.InventoryRefreshed -> R.string.mystudio_msg_inventory_ok
        MessageKind.StalePruned -> R.string.mystudio_msg_stale_pruned
        MessageKind.RenameFailed -> R.string.mystudio_msg_rename_failed
        MessageKind.DuplicateFailed -> R.string.mystudio_msg_duplicate_failed
        MessageKind.DeleteFailed -> R.string.mystudio_msg_delete_failed
        MessageKind.RefreshFailed -> R.string.mystudio_msg_refresh_failed
        MessageKind.CopyFailed -> R.string.mystudio_msg_copy_failed
        MessageKind.ApplyFailed -> R.string.mystudio_msg_apply_failed
        MessageKind.InventoryFailed -> R.string.mystudio_msg_inventory_failed
    }

/** Activity-scoped ViewModel, like the other tabs, so a screen keeps its state while the editor is open above it. */
@Composable
internal inline fun <reified VM : androidx.lifecycle.ViewModel> studioViewModel(): VM {
    val activity = checkNotNull(androidx.activity.compose.LocalActivity.current as? androidx.activity.ComponentActivity)
    return androidx.compose.runtime.remember(activity) { androidx.lifecycle.ViewModelProvider(activity)[VM::class.java] }
}
