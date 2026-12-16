package com.lumina.glasswidgets.app.feature.mystudio

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.data.design.FileDesignStore
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.DesignSort
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab
import com.lumina.glasswidgets.app.feature.mystudio.presentation.InstalledEvent
import com.lumina.glasswidgets.app.feature.mystudio.presentation.InstalledViewModel
import com.lumina.glasswidgets.app.feature.mystudio.presentation.LibraryEvent
import com.lumina.glasswidgets.app.feature.mystudio.presentation.LibraryViewModel
import com.lumina.glasswidgets.app.feature.mystudio.presentation.MessageKind
import com.lumina.glasswidgets.app.feature.mystudio.presentation.MyStudioAction
import com.lumina.glasswidgets.app.feature.mystudio.presentation.StudioDialog
import com.lumina.glasswidgets.app.feature.mystudio.presentation.StudioNav
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Screens 22 and 23: the shared workspace operations, inventory reconciliation, queries, tabs and selection. */
@OptIn(ExperimentalCoroutinesApi::class)
class StudioManagersTest {
    @get:Rule val tmp = TemporaryFolder()
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private class Widgets(var live: Set<Int>? = emptySet()) : InstalledWidgets {
        val instances = mutableListOf<Int>()
        var refreshAllCalls = 0
        override val isPinSupported = true
        override suspend fun requestPin(designId: String) = PinOutcome.Requested
        override suspend fun refresh(designId: String) = Unit
        override suspend fun refreshInstance(appWidgetId: Int) { instances += appWidgetId }
        override suspend fun liveIds(): Set<Int> = live ?: error("system unavailable")
        override suspend fun refreshAll() { refreshAllCalls++ }
    }

    private class Photos : PhotoAssets {
        var cleanups = 0
        override suspend fun import(uri: String): String? = null
        override suspend fun cleanup() { cleanups++ }
    }

    /** Pretends deleting [stuck] works while leaving it on disk, like a store that swallowed an IO error. */
    private class Sticky(private val real: DesignRepository, val stuck: Set<String>) : DesignRepository by real {
        override suspend fun delete(id: String) { if (id !in stuck) real.delete(id) }
    }

    private val store by lazy { FileDesignStore(tmp.root, dispatcher) }
    private val widgets = Widgets()
    private val photos = Photos()

    private fun design(id: String, at: Long, kind: DesignKind = DesignKind.DIGITAL_CLOCK, name: String = "Design $id"): WidgetDesign =
        DesignDefaults.blank(kind, DesignSize.W2H2, at, id).copy(name = name)

    private fun idle() = dispatcher.scheduler.advanceUntilIdle()
    private fun seed(vararg d: WidgetDesign) = runTest(dispatcher) { d.forEach { store.save(it).getOrThrow() }; idle() }

    private fun installedVm(repo: DesignRepository = store) = InstalledViewModel(repo, store, widgets, photos).also { it.uiState.launchIn(CoroutineScope(dispatcher)); idle() }
    private fun libraryVm(repo: DesignRepository = store) = LibraryViewModel(repo, store, widgets, photos).also { it.uiState.launchIn(CoroutineScope(dispatcher)); idle() }
    private fun InstalledViewModel.act(a: MyStudioAction) { onAction(a); idle() }
    private fun LibraryViewModel.act(a: MyStudioAction) { onAction(a); idle() }
    private fun LibraryViewModel.ev(e: LibraryEvent) { onEvent(e); idle() }
    private val InstalledViewModel.s get() = uiState.value
    private val LibraryViewModel.s get() = uiState.value

    // ---- loading failure ----

    @Test
    fun `a failed first read is reported and retry recovers instead of spinning forever`() = runTest(dispatcher) {
        File(tmp.root, "designs").writeText("not a directory") // an unreadable designs location
        val v = libraryVm()
        assertFalse(v.s.studio.loading); assertTrue(v.s.studio.loadFailed)
        assertTrue(v.s.studio.designs.isEmpty()) // failure is not an empty collection
        File(tmp.root, "designs").delete()
        v.act(MyStudioAction.Retry)
        assertFalse(v.s.studio.loadFailed); assertFalse(v.s.studio.loading)
        store.save(design("a", 1)).getOrThrow(); idle()
        assertEquals(1, v.s.studio.designs.size)
    }

    @Test
    fun `an empty store loads as empty, not as failed`() {
        val v = libraryVm()
        assertFalse(v.s.studio.loading); assertFalse(v.s.studio.loadFailed)
    }

    // ---- inventory ----

    @Test
    fun `refresh drops bindings of widgets the system no longer hosts and keeps the rest`() = runTest(dispatcher) {
        seed(design("a", 1))
        store.bind(1, "a"); store.bind(50, "a"); widgets.live = setOf(1)
        val v = installedVm()
        assertEquals(listOf(50), v.s.stale)
        v.act(MyStudioAction.ReconcileInventory)
        assertEquals(mapOf(1 to "a"), store.bindings.first())
        assertEquals(MessageKind.StalePruned, v.s.studio.message!!.kind); assertEquals("1", v.s.studio.message!!.arg)
        v.act(MyStudioAction.ReconcileInventory)
        assertEquals(MessageKind.InventoryRefreshed, v.s.studio.message!!.kind)
    }

    @Test
    fun `a failed inventory query removes nothing and says so`() = runTest(dispatcher) {
        seed(design("a", 1)); store.bind(1, "a"); store.bind(2, "a")
        widgets.live = null
        val v = installedVm()
        assertTrue(v.s.studio.inventoryFailed); assertNull(v.s.studio.installedCount) // not "0"
        v.act(MyStudioAction.ReconcileInventory)
        assertEquals(MessageKind.InventoryFailed, v.s.studio.message!!.kind)
        assertEquals(mapOf(1 to "a", 2 to "a"), store.bindings.first())
        widgets.live = setOf(1, 2); v.act(MyStudioAction.Retry)
        assertFalse(v.s.studio.inventoryFailed); assertEquals(2, v.s.studio.installedCount)
    }

    @Test
    fun `hosted widgets without a usable design are listed apart from installed ones`() = runTest(dispatcher) {
        seed(design("a", 1)); store.bind(1, "a"); store.bind(3, "gone"); widgets.live = setOf(1, 2, 3)
        val v = installedVm()
        assertEquals(1, v.s.studio.installedCount)
        assertEquals(listOf(3, 2), v.s.unbound.map { it.appWidgetId })
        assertEquals("gone", v.s.unbound.first().missingDesignId); assertNull(v.s.unbound.last().missingDesignId)
    }

    @Test
    fun `choosing a design binds exactly that widget, and never guesses one`() = runTest(dispatcher) {
        seed(design("a", 1), design("b", 2)); store.bind(1, "a"); widgets.live = setOf(1, 2)
        val v = installedVm()
        assertNull(store.designIdFor(2)) // nothing was assigned on its own
        v.act(MyStudioAction.AskChooseDesign(2)); assertEquals(StudioDialog.ChooseDesign(2), v.s.studio.dialog)
        v.act(MyStudioAction.DismissDialog)
        assertNull(store.designIdFor(2)) // cancelling leaves it untouched
        v.act(MyStudioAction.AskChooseDesign(2)); v.act(MyStudioAction.ApplyDesign("b"))
        assertEquals(mapOf(1 to "a", 2 to "b"), store.bindings.first())
        assertEquals(listOf(2), widgets.instances)
        assertEquals(MessageKind.DesignApplied, v.s.studio.message!!.kind)
        assertEquals(2, v.s.studio.installedCount); assertTrue(v.s.unbound.isEmpty())
    }

    @Test
    fun `choosing a design for a widget that is gone fails without binding`() = runTest(dispatcher) {
        seed(design("a", 1)); widgets.live = setOf(2)
        val v = installedVm()
        widgets.live = emptySet()
        v.act(MyStudioAction.AskChooseDesign(2)); v.act(MyStudioAction.ApplyDesign("a"))
        assertEquals(MessageKind.ApplyFailed, v.s.studio.message!!.kind)
        assertNull(store.designIdFor(2))
    }

    @Test
    fun `repair opens the configuration for exactly that widget and preview opens the simulator`() = runTest(dispatcher) {
        seed(design("a", 1)); store.bind(1, "a"); widgets.live = setOf(1, 7)
        val v = installedVm()
        v.act(MyStudioAction.Repair(7)); assertEquals(StudioNav.Repair(7), v.s.studio.navigation)
        v.act(MyStudioAction.NavigationHandled)
        v.act(MyStudioAction.Preview("a")); assertEquals(StudioNav.Simulate("a"), v.s.studio.navigation)
    }

    // ---- Installed query ----

    @Test
    fun `installed list searches, filters by category, sorts and counts what is shown`() = runTest(dispatcher) {
        seed(design("a", 3, DesignKind.DIGITAL_CLOCK, "Zen"), design("b", 2, DesignKind.BATTERY, "Alpha"), design("c", 1, DesignKind.NOTES, "Mid"))
        listOf(1 to "a", 2 to "b", 3 to "c").forEach { (w, d) -> store.bind(w, d) }; widgets.live = setOf(1, 2, 3)
        val v = installedVm()
        assertEquals(listOf("a", "b", "c"), v.s.visible.map { it.design.id }) // recently edited first
        assertEquals(listOf(DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY, DesignKind.NOTES), v.s.categories)
        v.onEvent(InstalledEvent.Sort(DesignSort.NAME_ASC)); idle()
        assertEquals(listOf("b", "c", "a"), v.s.visible.map { it.design.id })
        v.onEvent(InstalledEvent.Category(DesignKind.BATTERY)); idle()
        assertEquals(listOf("b"), v.s.visible.map { it.design.id }); assertEquals(3, v.s.all.size); assertTrue(v.s.filtering)
        v.onEvent(InstalledEvent.Text("zzz")); idle()
        assertTrue(v.s.visible.isEmpty())
        v.onEvent(InstalledEvent.ClearFilters); idle()
        assertEquals(3, v.s.visible.size); assertFalse(v.s.filtering)
    }

    @Test
    fun `a chosen category that no installed widget has any more is ignored`() = runTest(dispatcher) {
        seed(design("a", 1), design("b", 2, DesignKind.BATTERY)); store.bind(1, "a"); store.bind(2, "b"); widgets.live = setOf(1, 2)
        val v = installedVm()
        v.onEvent(InstalledEvent.Category(DesignKind.BATTERY)); idle()
        assertEquals(1, v.s.visible.size)
        widgets.live = setOf(1); v.act(MyStudioAction.Resumed) // the battery widget was removed in the launcher
        assertNull(v.s.category); assertEquals(1, v.s.visible.size)
    }

    // ---- Library ----

    @Test
    fun `tabs keep separate counts, queries and never mix designs with drafts`() = runTest(dispatcher) {
        seed(design("a", 1, name = "Calm"), design("b", 2, DesignKind.BATTERY, "Mint"))
        store.saveDraft(design("d", 3, name = "Unfinished")).getOrThrow(); idle()
        val v = libraryVm()
        assertEquals(LibraryTab.Creations, v.s.tab)
        assertEquals(listOf("b", "a"), v.s.visible.map { it.id }); assertEquals(1, v.s.studio.drafts.size)
        v.ev(LibraryEvent.Text("calm")); assertEquals(listOf("a"), v.s.visible.map { it.id })
        v.ev(LibraryEvent.OpenTab(LibraryTab.Drafts))
        assertEquals(listOf("d"), v.s.visible.map { it.id }); assertEquals("", v.s.query.text) // the drafts tab has its own query
        v.ev(LibraryEvent.Sort(DesignSort.OLDEST))
        v.ev(LibraryEvent.OpenTab(LibraryTab.Creations))
        assertEquals("calm", v.s.query.text); assertEquals(DesignSort.RECENT, v.s.query.sort)
        v.ev(LibraryEvent.OpenTab(LibraryTab.Drafts)); assertEquals(DesignSort.OLDEST, v.s.query.sort)
    }

    @Test
    fun `selection counts only visible items and does not follow the user to another tab`() = runTest(dispatcher) {
        seed(design("a", 1, name = "Calm"), design("b", 2, DesignKind.BATTERY, "Mint"), design("c", 3, name = "Calm two"))
        val v = libraryVm()
        v.ev(LibraryEvent.StartSelecting("a")); assertEquals(setOf("a"), v.s.selected)
        v.ev(LibraryEvent.Toggle("b")); v.ev(LibraryEvent.Toggle("b")); assertEquals(setOf("a"), v.s.selected)
        v.ev(LibraryEvent.Text("calm")); v.ev(LibraryEvent.SelectAllVisible)
        assertEquals(setOf("a", "c"), v.s.selected) // "b" is hidden by the search, so it is not selected
        v.ev(LibraryEvent.ClearSelection); assertTrue(v.s.selected.isEmpty()); assertTrue(v.s.selecting)
        v.ev(LibraryEvent.StartSelecting("a")); v.ev(LibraryEvent.OpenTab(LibraryTab.Drafts))
        assertTrue(v.s.selected.isEmpty()); assertFalse(v.s.selecting)
        v.ev(LibraryEvent.OpenTab(LibraryTab.Creations)); assertTrue(v.s.selected.isEmpty())
    }

    @Test
    fun `bulk delete asks first, names the linked widgets, deletes only the selection and cleans photos`() = runTest(dispatcher) {
        seed(design("a", 1), design("b", 2), design("c", 3))
        store.bind(1, "a"); store.bind(2, "a"); store.bind(3, "b"); store.bind(4, "c"); widgets.live = setOf(1, 2, 3, 4)
        val v = libraryVm()
        v.ev(LibraryEvent.StartSelecting("a")); v.ev(LibraryEvent.Toggle("b"))
        v.deleteSelected(); idle()
        val dialog = v.s.studio.dialog as StudioDialog.DeleteMany
        assertEquals(setOf("a", "b"), dialog.ids.toSet()); assertEquals(3, dialog.linkedWidgets)
        assertNotNull(store.get("a")) // asking deletes nothing
        v.act(MyStudioAction.ConfirmDelete)
        assertNull(store.get("a")); assertNull(store.get("b")); assertNotNull(store.get("c"))
        assertEquals(mapOf(4 to "c"), store.bindings.first())
        assertEquals(MessageKind.BulkDeleted, v.s.studio.message!!.kind); assertEquals("2", v.s.studio.message!!.arg)
        assertEquals(1, widgets.refreshAllCalls); assertEquals(1, photos.cleanups)
    }

    @Test
    fun `a partial bulk delete reports what really happened`() = runTest(dispatcher) {
        seed(design("a", 1), design("b", 2))
        val v = libraryVm(Sticky(store, stuck = setOf("b")))
        v.ev(LibraryEvent.StartSelecting("a")); v.ev(LibraryEvent.Toggle("b"))
        v.deleteSelected(); idle(); v.act(MyStudioAction.ConfirmDelete)
        assertNull(store.get("a")); assertNotNull(store.get("b"))
        assertEquals(MessageKind.BulkPartial, v.s.studio.message!!.kind); assertEquals("1 of 2", v.s.studio.message!!.arg)
        assertFalse(v.s.studio.busy)
    }

    @Test
    fun `a bulk delete where nothing is removed is a failure`() = runTest(dispatcher) {
        seed(design("a", 1))
        val v = libraryVm(Sticky(store, stuck = setOf("a")))
        v.ev(LibraryEvent.StartSelecting("a")); v.deleteSelected(); idle(); v.act(MyStudioAction.ConfirmDelete)
        assertEquals(MessageKind.DeleteFailed, v.s.studio.message!!.kind); assertNotNull(store.get("a"))
    }

    @Test
    fun `bulk deleting drafts keeps their saved designs`() = runTest(dispatcher) {
        seed(design("a", 1)); store.saveDraft(design("a", 5)).getOrThrow(); store.saveDraft(design("n", 6)).getOrThrow(); idle()
        val v = libraryVm()
        v.ev(LibraryEvent.OpenTab(LibraryTab.Drafts)); v.ev(LibraryEvent.StartSelecting()); v.ev(LibraryEvent.SelectAllVisible)
        v.deleteSelected(); idle()
        assertEquals(0, (v.s.studio.dialog as StudioDialog.DeleteMany).linkedWidgets) // drafts unlink nothing
        v.act(MyStudioAction.ConfirmDelete)
        assertTrue(store.drafts.first().isEmpty()); assertNotNull(store.get("a"))
        assertEquals(0, widgets.refreshAllCalls) // no widget could have changed
    }

    @Test
    fun `deleting with nothing selected opens no dialog`() {
        seed(design("a", 1)); val v = libraryVm()
        v.ev(LibraryEvent.StartSelecting()); v.deleteSelected(); idle()
        assertNull(v.s.studio.dialog)
    }

    @Test
    fun `rename and duplicate are the shared operations on both tabs`() = runTest(dispatcher) {
        seed(design("a", 1)); store.saveDraft(design("d", 2)).getOrThrow(); idle()
        val v = libraryVm()
        v.act(MyStudioAction.AskRename("d", draft = true)); v.act(MyStudioAction.Rename("Better"))
        assertEquals("Better", store.getDraft("d")!!.name)
        v.act(MyStudioAction.Duplicate("a", draft = false))
        assertEquals(2, store.designs.first().size)
        v.act(MyStudioAction.Duplicate("d", draft = true))
        assertEquals(2, store.drafts.first().size); assertEquals(2, store.designs.first().size) // a draft copy is not a saved design
    }

    @Test
    fun `refresh requests one instance and returning from the editor re-reads the inventory`() = runTest(dispatcher) {
        seed(design("a", 1)); store.bind(1, "a"); store.bind(2, "a"); widgets.live = setOf(1, 2)
        val v = installedVm()
        v.act(MyStudioAction.Refresh(2))
        assertEquals(listOf(2), widgets.instances); assertEquals(MessageKind.UpdateRequested, v.s.studio.message!!.kind)
        widgets.live = setOf(1); v.act(MyStudioAction.Resumed) // the user removed widget 2 in the launcher meanwhile
        assertEquals(1, v.s.studio.installedCount)
    }
}
