package com.lumina.glasswidgets.app.feature.mystudio.presentation

import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import com.lumina.glasswidgets.app.domain.design.duplicateDesign
import com.lumina.glasswidgets.app.domain.design.reconcileInstalled
import com.lumina.glasswidgets.app.domain.design.recentFirst
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

private sealed interface Inventory {
    data object Pending : Inventory
    data object Failed : Inventory
    data class Ready(val ids: Set<Int>) : Inventory
}

private data class Stored(val designs: List<WidgetDesign>, val drafts: List<WidgetDesign>, val bindings: Map<Int, String>)

private data class Local(
    val dialog: StudioDialog? = null,
    val busy: Boolean = false,
    val message: StudioMessage? = null,
    val navigation: StudioNav? = null,
    val inventory: Inventory = Inventory.Pending,
    val loadFailed: Boolean = false,
)

/**
 * The one place that reads and changes a user's own work (designs, drafts, widget bindings, the live widget
 * inventory). My Studio and both management screens use it, each through its own ViewModel, so no operation exists
 * twice. It owns no persistence: every write goes to the repositories and is verified by reading back, because the
 * store's delete/discard/bind swallow IO errors. Writes are serialised: a second one while one runs is ignored.
 */
internal class StudioWorkspace(
    private val repo: DesignRepository,
    private val bindings: WidgetBindingRepository,
    private val widgets: InstalledWidgets,
    private val photos: PhotoAssets,
    private val scope: CoroutineScope,
) {
    private val local = MutableStateFlow(Local())
    private var token = 0L

    val state: StateFlow<MyStudioUiState> = combine(
        combine(repo.designs, repo.drafts, bindings.bindings) { d, dr, b -> Stored(d, dr, b) as Stored? }.onStart { emit(null) },
        local,
    ) { stored, l ->
        val ids = (l.inventory as? Inventory.Ready)?.ids
        MyStudioUiState(
            loading = stored == null && !l.loadFailed,
            loadFailed = stored == null && l.loadFailed,
            designs = stored?.let { recentFirst(it.designs) }.orEmpty(),
            drafts = stored?.let { recentFirst(it.drafts) }.orEmpty(),
            installed = if (stored != null && ids != null) reconcileInstalled(stored.bindings, ids, stored.designs) else null,
            inventoryFailed = l.inventory is Inventory.Failed,
            boundCounts = stored?.bindings?.values?.groupingBy { it }?.eachCount().orEmpty(),
            dialog = l.dialog, busy = l.busy, message = l.message, navigation = l.navigation,
        )
    }.stateIn(scope, SharingStarted.WhileSubscribed(5_000), MyStudioUiState())

    /** First load. A read that fails is reported ([MyStudioUiState.loadFailed]) instead of leaving the spinner up forever. */
    fun start() = load()

    private fun load() {
        scope.launch {
            local.update { it.copy(loadFailed = false) }
            repo.reload().onFailure { local.update { l -> l.copy(loadFailed = true) } }
            readInventory()
        }
    }

    private suspend fun readInventory(): Boolean {
        val next = try { Inventory.Ready(widgets.liveIds()) } catch (e: CancellationException) { throw e } catch (e: Exception) { Inventory.Failed }
        local.update { it.copy(inventory = next) }
        return next is Inventory.Ready
    }

    fun onAction(action: MyStudioAction) {
        val s = state.value
        when (action) {
            MyStudioAction.Resumed -> scope.launch { readInventory() }
            MyStudioAction.Retry -> load()
            MyStudioAction.ReconcileInventory -> reconcile()
            MyStudioAction.DismissDialog -> local.update { it.copy(dialog = null) }
            MyStudioAction.MessageShown -> local.update { it.copy(message = null) }
            MyStudioAction.NavigationHandled -> local.update { it.copy(navigation = null) }

            is MyStudioAction.AskRename -> source(s, action.id, action.draft)?.let { d ->
                local.update { it.copy(dialog = StudioDialog.Rename(d.id, action.draft, d.name)) }
            }
            is MyStudioAction.Rename -> (s.dialog as? StudioDialog.Rename)?.let { rename(it, action.name) }
            is MyStudioAction.Duplicate -> duplicate(s, action.id, action.draft)
            is MyStudioAction.AskDeleteDesign -> s.designs.firstOrNull { it.id == action.id }?.let { d ->
                local.update { it.copy(dialog = StudioDialog.DeleteDesign(d.id, d.name, s.boundCounts[d.id] ?: 0)) }
            }
            is MyStudioAction.AskDeleteDraft -> s.drafts.firstOrNull { it.id == action.id }?.let { d ->
                local.update { it.copy(dialog = StudioDialog.DeleteDraft(d.id, d.name, s.isSaved(d.id))) }
            }
            is MyStudioAction.AskDeleteMany -> {
                val pool = (if (action.drafts) s.drafts else s.designs).map { it.id }.filter { it in action.ids }
                if (pool.isNotEmpty()) {
                    val linked = if (action.drafts) 0 else pool.sumOf { s.boundCounts[it] ?: 0 }
                    local.update { it.copy(dialog = StudioDialog.DeleteMany(pool, action.drafts, linked)) }
                }
            }
            MyStudioAction.ConfirmDelete -> confirmDelete(s.dialog)

            is MyStudioAction.EditInstalled -> s.installed?.instances?.firstOrNull { it.appWidgetId == action.appWidgetId }?.let { i ->
                if (i.sharedWith > 1) local.update { it.copy(dialog = StudioDialog.SharedEdit(i.appWidgetId, i.design.id, i.sharedWith)) }
                else local.update { it.copy(navigation = StudioNav.Edit(i.design.id)) }
            }
            MyStudioAction.EditShared -> (s.dialog as? StudioDialog.SharedEdit)?.let { d ->
                local.update { it.copy(dialog = null, navigation = StudioNav.Edit(d.designId)) }
            }
            MyStudioAction.EditIndependentCopy -> (s.dialog as? StudioDialog.SharedEdit)?.let { independentCopy(it, s) }
            is MyStudioAction.Refresh -> s.installed?.instances?.firstOrNull { it.appWidgetId == action.appWidgetId }?.let { requestUpdate(it.appWidgetId, it.design.name) }
            is MyStudioAction.Preview -> if (s.designs.any { it.id == action.designId }) local.update { it.copy(navigation = StudioNav.Simulate(action.designId)) }
            is MyStudioAction.Info -> s.installed?.instances?.firstOrNull { it.appWidgetId == action.appWidgetId }
                ?.let { i -> local.update { it.copy(dialog = StudioDialog.Info(i)) } }
            MyStudioAction.ShowRemoveGuide -> local.update { it.copy(dialog = StudioDialog.RemoveGuide) }

            is MyStudioAction.AskChooseDesign -> local.update { it.copy(dialog = StudioDialog.ChooseDesign(action.appWidgetId)) }
            is MyStudioAction.ApplyDesign -> (s.dialog as? StudioDialog.ChooseDesign)?.let { applyDesign(it.appWidgetId, action.designId) }
            is MyStudioAction.Repair -> local.update { it.copy(navigation = StudioNav.Repair(action.appWidgetId)) }
        }
    }

    private fun source(s: MyStudioUiState, id: String, draft: Boolean) =
        (if (draft) s.drafts else s.designs).firstOrNull { it.id == id }

    private fun message(kind: MessageKind, arg: String = "") = StudioMessage(kind, arg, ++token)

    /** One write at a time. [block] returns the success message; any exception shows [failed]. Nothing is assumed to have worked. */
    private fun run(failed: MessageKind, failedArg: String = "", block: suspend () -> Pair<MessageKind, String>) {
        if (local.value.busy) return
        local.update { it.copy(busy = true, dialog = null) }
        scope.launch {
            val msg = try { block().let { (k, a) -> message(k, a) } } catch (e: CancellationException) { throw e } catch (e: Exception) { message(failed, failedArg) }
            local.update { it.copy(busy = false, message = msg) }
        }
    }

    private fun rename(d: StudioDialog.Rename, raw: String) {
        val name = raw.trim()
        if (DesignRules.nameError(name)) return // the dialog keeps itself open and shows the rule
        run(MessageKind.RenameFailed, name) {
            val now = System.currentTimeMillis()
            if (d.draft) {
                val draft = repo.getDraft(d.id) ?: error("draft gone")
                repo.saveDraft(draft.copy(name = name, updatedAt = now)).getOrThrow()
            } else {
                val saved = repo.get(d.id) ?: error("design gone")
                val pending = repo.getDraft(d.id) // save() clears the draft, so unsaved edits are put back under the new name
                repo.save(saved.copy(name = name, updatedAt = now)).getOrThrow()
                pending?.let { repo.saveDraft(it.copy(name = name)).getOrThrow() }
            }
            MessageKind.Renamed to name
        }
    }

    private fun duplicate(s: MyStudioUiState, id: String, draft: Boolean) {
        val src = source(s, id, draft) ?: return
        run(MessageKind.DuplicateFailed, src.name) {
            val copy = duplicateDesign(src, UUID.randomUUID().toString(), System.currentTimeMillis())
            if (draft) repo.saveDraft(copy).getOrThrow() else repo.save(copy).getOrThrow()
            MessageKind.Duplicated to src.name
        }
    }

    private suspend fun deleteDesign(id: String): Boolean { repo.delete(id); return repo.get(id) == null } // delete() reports nothing, so look
    private suspend fun deleteDraft(id: String): Boolean { repo.discardDraft(id); return repo.getDraft(id) == null }

    private fun confirmDelete(d: StudioDialog?) {
        when (d) {
            is StudioDialog.DeleteDesign -> run(MessageKind.DeleteFailed, d.name) {
                check(deleteDesign(d.id)) { "design still stored" }
                afterDelete(designs = true)
                MessageKind.DesignDeleted to d.name
            }
            is StudioDialog.DeleteDraft -> run(MessageKind.DeleteFailed, d.name) {
                check(deleteDraft(d.id)) { "draft still stored" }
                afterDelete(designs = false)
                MessageKind.DraftDeleted to d.name
            }
            is StudioDialog.DeleteMany -> run(MessageKind.DeleteFailed) {
                var done = 0
                // Every item is tried and checked on its own, so one failure never hides what did get deleted.
                d.ids.forEach { id -> if (runCatching { if (d.drafts) deleteDraft(id) else deleteDesign(id) }.getOrDefault(false)) done++ }
                check(done > 0) { "nothing deleted" }
                afterDelete(designs = !d.drafts)
                if (done == d.ids.size) MessageKind.BulkDeleted to "$done" else MessageKind.BulkPartial to "$done of ${d.ids.size}"
            }
            else -> Unit
        }
    }

    /** Unlinked instances show their placeholder instead of a stale render; photo files stay while any design or draft uses them. */
    private suspend fun afterDelete(designs: Boolean) {
        if (designs) runCatching { widgets.refreshAll() }
        runCatching { photos.cleanup() }
    }

    private fun requestUpdate(appWidgetId: Int, name: String) {
        run(MessageKind.RefreshFailed, name) { widgets.refreshInstance(appWidgetId); MessageKind.UpdateRequested to name }
    }

    /** Gives one instance its own copy of the shared design, so editing it no longer changes the others. */
    private fun independentCopy(d: StudioDialog.SharedEdit, s: MyStudioUiState) {
        val src = s.designs.firstOrNull { it.id == d.designId } ?: return
        run(MessageKind.CopyFailed) {
            val copy = duplicateDesign(src, UUID.randomUUID().toString(), System.currentTimeMillis())
            try {
                repo.save(copy).getOrThrow()
                bindings.bind(d.appWidgetId, copy.id)
                check(bindings.designIdFor(d.appWidgetId) == copy.id) { "binding not stored" }
            } catch (e: Exception) {
                runCatching { repo.delete(copy.id) } // do not leave an orphan copy behind
                throw e
            }
            runCatching { widgets.refreshInstance(d.appWidgetId) }
            local.update { it.copy(navigation = StudioNav.Edit(copy.id)) }
            MessageKind.IndependentCopy to copy.name
        }
    }

    /** Gives a hosted widget without a design exactly the design the user picked. Never guesses one. */
    private fun applyDesign(appWidgetId: Int, designId: String) {
        run(MessageKind.ApplyFailed) {
            val design = repo.get(designId)?.takeIf { it.kind.supported } ?: error("design unavailable")
            check(appWidgetId in widgets.liveIds()) { "widget no longer on the home screen" }
            bindings.bind(appWidgetId, designId)
            check(bindings.designIdFor(appWidgetId) == designId) { "binding not stored" }
            runCatching { widgets.refreshInstance(appWidgetId) }
            readInventory()
            MessageKind.DesignApplied to design.name
        }
    }

    /**
     * Manager Refresh. Reads storage and the system inventory; only when the system answered are bindings of widgets
     * it no longer hosts removed. A failed query changes nothing, so an outage can never unbind a valid widget.
     */
    private fun reconcile() {
        run(MessageKind.InventoryFailed) {
            repo.reload().getOrThrow()
            val ids = widgets.liveIds()
            local.update { it.copy(inventory = Inventory.Ready(ids)) }
            val stale = bindings.bindings.first().keys.filter { it !in ids }
            stale.forEach { bindings.unbind(it) }
            val left = bindings.bindings.first().keys.count { it in stale }
            check(left == 0) { "stale bindings remain" }
            if (stale.isEmpty()) MessageKind.InventoryRefreshed to "" else MessageKind.StalePruned to "${stale.size}"
        }
    }
}
