package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.MAX_NAME_LENGTH

/** Every My Studio dialog. All use the platform AlertDialog, which scrolls its body and fits compact windows. */
@Composable
internal fun StudioDialogs(state: MyStudioUiState, onAction: (MyStudioAction) -> Unit) {
    val dialog = state.dialog
    val busy = state.busy
    val dismiss = { onAction(MyStudioAction.DismissDialog) }
    when (dialog) {
        null -> Unit
        is StudioDialog.Rename -> RenameDialog(dialog, busy, { onAction(MyStudioAction.Rename(it)) }, dismiss)
        is StudioDialog.DeleteDesign -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.mystudio_delete_title, dialog.name)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (dialog.linkedWidgets > 0) {
                        Text(pluralStringResource(R.plurals.mystudio_delete_linked, dialog.linkedWidgets, dialog.linkedWidgets), color = GlassyPalette.Error)
                    }
                    Text(stringResource(R.string.mystudio_delete_body))
                }
            },
            confirmButton = { DestructiveButton(R.string.mystudio_action_delete, busy) { onAction(MyStudioAction.ConfirmDelete) } },
            dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.mystudio_cancel)) } },
        )
        is StudioDialog.DeleteDraft -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.mystudio_delete_draft_title)) },
            text = { Text(stringResource(if (dialog.keepsSavedDesign) R.string.mystudio_delete_draft_saved else R.string.mystudio_delete_draft_new)) },
            confirmButton = { DestructiveButton(R.string.mystudio_action_delete_draft, busy) { onAction(MyStudioAction.ConfirmDelete) } },
            dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.mystudio_cancel)) } },
        )
        is StudioDialog.SharedEdit -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.mystudio_shared_title)) },
            text = { Text(pluralStringResource(R.plurals.mystudio_shared_body, dialog.count, dialog.count)) },
            confirmButton = {
                Column(horizontalAlignment = androidx.compose.ui.Alignment.End) {
                    TextButton({ onAction(MyStudioAction.EditIndependentCopy) }, enabled = !busy) { Text(stringResource(R.string.mystudio_edit_copy)) }
                    TextButton({ onAction(MyStudioAction.EditShared) }) { Text(stringResource(R.string.mystudio_edit_shared)) }
                }
            },
            dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.mystudio_cancel)) } },
        )
        is StudioDialog.DeleteMany -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(pluralStringResource(R.plurals.mystudio_delete_many_title, dialog.ids.size, dialog.ids.size)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (dialog.linkedWidgets > 0) {
                        Text(pluralStringResource(R.plurals.mystudio_delete_linked, dialog.linkedWidgets, dialog.linkedWidgets), color = GlassyPalette.Error)
                    }
                    Text(stringResource(if (dialog.drafts) R.string.mystudio_delete_many_drafts_body else R.string.mystudio_delete_body))
                }
            },
            confirmButton = { DestructiveButton(R.string.mystudio_action_delete, busy) { onAction(MyStudioAction.ConfirmDelete) } },
            dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.mystudio_cancel)) } },
        )
        is StudioDialog.ChooseDesign -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.mystudio_choose_title)) },
            text = {
                val options = state.designs.filter { it.kind.supported }
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.mystudio_choose_body, dialog.appWidgetId), color = homeColors().textSecondary)
                    if (options.isEmpty()) Text(stringResource(R.string.mystudio_choose_empty))
                    options.forEach { d ->
                        val use = stringResource(R.string.mystudio_choose_use_cd, d.name)
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).pressable { onAction(MyStudioAction.ApplyDesign(d.id)) }.semantics(mergeDescendants = true) { contentDescription = use },
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            DesignThumb(d, width = 72.dp, height = 56.dp)
                            Column(Modifier.weight(1f)) {
                                Text(d.name, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                                Text(categoryAndSize(d), color = homeColors().textSecondary, fontSize = 12.sp)
                            }
                            Text(stringResource(R.string.mystudio_choose_use), color = homeColors().accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(dismiss) { Text(stringResource(R.string.mystudio_cancel)) } },
        )
        is StudioDialog.Info -> {
            val d = dialog.instance.design
            AlertDialog(
                onDismissRequest = dismiss,
                title = { Text(stringResource(R.string.mystudio_info_title)) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(stringResource(R.string.mystudio_info_design, d.name))
                        Text(stringResource(R.string.mystudio_info_category, stringResource(d.kind.nameRes)))
                        Text(stringResource(R.string.mystudio_info_size, d.size.label))
                        Text(stringResource(R.string.mystudio_info_id, dialog.instance.appWidgetId))
                        Text(stringResource(R.string.mystudio_installed_status), color = homeColors().accent)
                        Text(
                            if (dialog.instance.sharedWith > 1) pluralStringResource(R.plurals.mystudio_shared_by, dialog.instance.sharedWith, dialog.instance.sharedWith)
                            else stringResource(R.string.mystudio_info_not_shared),
                        )
                        Text(stringResource(R.string.mystudio_info_note), color = homeColors().textSecondary)
                    }
                },
                confirmButton = { TextButton(dismiss) { Text(stringResource(R.string.mystudio_close)) } },
            )
        }
        StudioDialog.RemoveGuide -> AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(stringResource(R.string.mystudio_remove_title)) },
            text = { Text(stringResource(R.string.mystudio_remove_body)) },
            confirmButton = { TextButton(dismiss) { Text(stringResource(R.string.mystudio_close)) } },
        )
    }
}

@Composable
private fun DestructiveButton(label: Int, busy: Boolean, onClick: () -> Unit) {
    TextButton(onClick, enabled = !busy) { Text(stringResource(label), color = if (busy) androidx.compose.ui.graphics.Color.Unspecified else GlassyPalette.Error) }
}

@Composable
private fun RenameDialog(d: StudioDialog.Rename, busy: Boolean, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable(d.id) { mutableStateOf(d.current) }
    val invalid = DesignRules.nameError(text)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.mystudio_rename_title)) },
        text = {
            OutlinedTextField(
                text, { text = it.take(MAX_NAME_LENGTH + 1) }, singleLine = true,
                label = { Text(stringResource(R.string.mystudio_rename_label)) },
                isError = invalid, supportingText = { if (invalid) Text(stringResource(R.string.mystudio_rename_error)) },
            )
        },
        confirmButton = { TextButton({ onSave(text) }, enabled = !invalid && !busy) { Text(stringResource(R.string.mystudio_save)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.mystudio_cancel)) } },
    )
}
