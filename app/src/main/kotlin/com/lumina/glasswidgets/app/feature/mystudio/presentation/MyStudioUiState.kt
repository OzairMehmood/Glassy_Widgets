package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.runtime.Immutable
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.InstalledInstance
import com.lumina.glasswidgets.app.domain.design.InstalledSummary

internal sealed interface StudioDialog {
    data class Rename(val id: String, val draft: Boolean, val current: String) : StudioDialog
    data class DeleteDesign(val id: String, val name: String, val linkedWidgets: Int) : StudioDialog
    data class DeleteDraft(val id: String, val name: String, val keepsSavedDesign: Boolean) : StudioDialog
    /** Bulk delete of [ids]: saved designs, or drafts when [drafts]. [linkedWidgets] is how many bindings the designs would unlink. */
    data class DeleteMany(val ids: List<String>, val drafts: Boolean, val linkedWidgets: Int) : StudioDialog
    data class SharedEdit(val appWidgetId: Int, val designId: String, val count: Int) : StudioDialog
    data class Info(val instance: InstalledInstance) : StudioDialog
    /** Pick the design for a hosted widget that has none. */
    data class ChooseDesign(val appWidgetId: Int) : StudioDialog
    data object RemoveGuide : StudioDialog
}

internal enum class MessageKind {
    Renamed, Duplicated, DesignDeleted, DraftDeleted, UpdateRequested, IndependentCopy, DesignApplied,
    BulkDeleted, BulkPartial, InventoryRefreshed, StalePruned,
    RenameFailed, DuplicateFailed, DeleteFailed, RefreshFailed, CopyFailed, ApplyFailed, InventoryFailed,
}

/** One-shot snackbar text; [token] makes two identical messages in a row both show. */
internal data class StudioMessage(val kind: MessageKind, val arg: String = "", val token: Long = 0)

/** One-shot navigation the host performs; the screens never touch the back stack. */
internal sealed interface StudioNav {
    data class Edit(val designId: String) : StudioNav
    data class Simulate(val designId: String) : StudioNav
    /** Opens the widget's own configuration screen for exactly this instance. */
    data class Repair(val appWidgetId: Int) : StudioNav
}

/**
 * Everything the three Studio screens share: the persisted collections, the live widget inventory and the transient
 * dialog/busy/message state. Each management screen adds its own query and selection on top.
 */
@Immutable
internal data class MyStudioUiState(
    /** True only until the first read finished or failed. */
    val loading: Boolean = true,
    /** The first read of saved designs failed; [MyStudioAction.Retry] tries again. This is not "empty". */
    val loadFailed: Boolean = false,
    /** Saved designs, most recently modified first. */
    val designs: List<WidgetDesign> = emptyList(),
    /** Unfinished drafts, most recently modified first. A draft sharing a saved design's id holds unsaved edits to it. */
    val drafts: List<WidgetDesign> = emptyList(),
    /** Null while the system has not answered (or could not): the Installed count is then shown as unavailable. */
    val installed: InstalledSummary? = null,
    /** The system was asked and could not answer; distinct from "no widgets installed". */
    val inventoryFailed: Boolean = false,
    /** Bindings per design id exactly as stored; this is what deleting the design would unlink. */
    val boundCounts: Map<String, Int> = emptyMap(),
    val dialog: StudioDialog? = null,
    val busy: Boolean = false,
    val message: StudioMessage? = null,
    val navigation: StudioNav? = null,
) {
    val installedCount: Int? get() = installed?.instances?.size
    val recentInstalled: List<InstalledInstance> get() = installed?.instances.orEmpty().take(RECENT_INSTALLED)
    val recentCreations: List<WidgetDesign> get() = designs.take(RECENT_CREATIONS)
    val recentDrafts: List<WidgetDesign> get() = drafts.take(RECENT_DRAFTS)
    fun isSaved(id: String) = designs.any { it.id == id }

    /** Live widgets of [designId], so cards can say "On your home screen". */
    fun installedCountOf(designId: String) = installed?.instances?.count { it.design.id == designId } ?: 0

    companion object {
        const val RECENT_INSTALLED = 3
        const val RECENT_CREATIONS = 4
        const val RECENT_DRAFTS = 3
    }
}

/** Actions every Studio screen can send; the shared [StudioWorkspace] performs them. */
internal sealed interface MyStudioAction {
    /** The screen came back to the front: ask the system which widgets exist now. */
    data object Resumed : MyStudioAction
    /** Re-read storage and the inventory after a failed first load. */
    data object Retry : MyStudioAction
    /** Manager Refresh: re-read the inventory and drop bindings of widgets the system no longer hosts. */
    data object ReconcileInventory : MyStudioAction
    data object DismissDialog : MyStudioAction

    data class AskRename(val id: String, val draft: Boolean) : MyStudioAction
    data class Rename(val name: String) : MyStudioAction
    data class Duplicate(val id: String, val draft: Boolean) : MyStudioAction
    data class AskDeleteDesign(val id: String) : MyStudioAction
    data class AskDeleteDraft(val id: String) : MyStudioAction
    data class AskDeleteMany(val ids: Set<String>, val drafts: Boolean) : MyStudioAction
    data object ConfirmDelete : MyStudioAction

    data class EditInstalled(val appWidgetId: Int) : MyStudioAction
    data object EditShared : MyStudioAction
    data object EditIndependentCopy : MyStudioAction
    /** A content update for this one instance. The launcher decides when it redraws. */
    data class Refresh(val appWidgetId: Int) : MyStudioAction
    data class Preview(val designId: String) : MyStudioAction
    data class Info(val appWidgetId: Int) : MyStudioAction
    data object ShowRemoveGuide : MyStudioAction

    data class AskChooseDesign(val appWidgetId: Int) : MyStudioAction
    data class ApplyDesign(val designId: String) : MyStudioAction
    data class Repair(val appWidgetId: Int) : MyStudioAction

    data object MessageShown : MyStudioAction
    data object NavigationHandled : MyStudioAction
}
