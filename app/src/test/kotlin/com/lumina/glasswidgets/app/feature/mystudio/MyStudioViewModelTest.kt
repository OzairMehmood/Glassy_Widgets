package com.lumina.glasswidgets.app.feature.mystudio

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.data.design.FileDesignStore
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.feature.mystudio.presentation.MessageKind
import com.lumina.glasswidgets.app.feature.mystudio.presentation.MyStudioAction
import com.lumina.glasswidgets.app.feature.mystudio.presentation.MyStudioViewModel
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
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

@OptIn(ExperimentalCoroutinesApi::class)
class MyStudioViewModelTest {
    @get:Rule val tmp = TemporaryFolder()
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private class FakeWidgets(var live: Set<Int>? = emptySet()) : InstalledWidgets {
        val refreshed = mutableListOf<String>()
        val instancesRefreshed = mutableListOf<Int>()
        var refreshAllCalls = 0
        var failRefresh = false
        override val isPinSupported = true
        override suspend fun requestPin(designId: String) = PinOutcome.Requested
        override suspend fun refresh(designId: String) { if (failRefresh) error("boom"); refreshed += designId }
        override suspend fun refreshInstance(appWidgetId: Int) { if (failRefresh) error("boom"); instancesRefreshed += appWidgetId }
        override suspend fun liveIds(): Set<Int> = live ?: error("system unavailable")
        override suspend fun refreshAll() { refreshAllCalls++ }
    }

    private class FakePhotos : PhotoAssets {
        var cleanups = 0
        override suspend fun import(uri: String): String? = null
        override suspend fun cleanup() { cleanups++ }
    }

    /** Wraps the real store so writes can be made to fail like a full disk. */
    private class Flaky(private val real: DesignRepository) : DesignRepository by real {
        var failSave = false
        override suspend fun save(design: WidgetDesign) = if (failSave) Result.failure(java.io.IOException("full")) else real.save(design)
        override suspend fun saveDraft(design: WidgetDesign) = if (failSave) Result.failure(java.io.IOException("full")) else real.saveDraft(design)
    }

    private val store by lazy { FileDesignStore(tmp.root, dispatcher) }
    private val flaky by lazy { Flaky(store) }
    private val widgets = FakeWidgets()
    private val photos = FakePhotos()

    private fun design(id: String, at: Long, kind: DesignKind = DesignKind.DIGITAL_CLOCK) =
        DesignDefaults.blank(kind, DesignSize.W2H2, at, id).copy(name = "Design $id")

    private fun vm(): MyStudioViewModel = MyStudioViewModel(flaky, store, widgets, photos).also {
        it.uiState.launchIn(CoroutineScope(dispatcher)); idle()
    }

    private fun idle() = dispatcher.scheduler.advanceUntilIdle()
    private fun MyStudioViewModel.act(a: MyStudioAction) { onAction(a); idle() }
    private val MyStudioViewModel.s get() = uiState.value

    private fun seed(vararg d: WidgetDesign) = runTest(dispatcher) { d.forEach { store.save(it).getOrThrow() }; idle() }

    @Test
    fun `counts come from the repositories and installed only counts live bound widgets`() = runTest(dispatcher) {
        store.save(design("a", 3)).getOrThrow(); store.save(design("b", 2)).getOrThrow()
        store.saveDraft(design("c", 5)).getOrThrow()
        store.bind(1, "a"); store.bind(2, "a"); store.bind(50, "b") // 50 is not alive any more
        widgets.live = setOf(1, 2, 9) // 9 was added from the picker and not configured
        val v = vm()
        assertEquals(2, v.s.designs.size); assertEquals(1, v.s.drafts.size)
        assertEquals(2, v.s.installedCount)
        assertEquals(1, v.s.installed!!.withoutDesign)
        assertEquals(listOf("a", "b"), v.s.designs.map { it.id })
        assertEquals(2, v.s.recentInstalled.first().sharedWith)
        assertEquals(setOf("c"), store.drafts.first().map { it.id }.toSet()) // opening the dashboard created no draft
    }

    @Test
    fun `empty collections show zero counts and no recent items`() {
        widgets.live = emptySet()
        val v = vm()
        assertFalse(v.s.loading)
        assertEquals(0, v.s.installedCount); assertTrue(v.s.recentCreations.isEmpty()); assertTrue(v.s.recentDrafts.isEmpty())
    }

    @Test
    fun `installed is unavailable, not zero, when the system cannot be asked`() {
        widgets.live = null
        val v = vm()
        assertNull(v.s.installedCount)
        widgets.live = setOf(1); v.act(MyStudioAction.Resumed) // coming back asks again
        assertEquals(0, v.s.installedCount) // alive but unbound: not installed
    }

    @Test
    fun `recent lists are capped and newest first`() {
        seed(*(1..6).map { design("s$it", it.toLong()) }.toTypedArray())
        val v = vm()
        assertEquals(listOf("s6", "s5", "s4", "s3"), v.s.recentCreations.map { it.id })
        assertEquals(6, v.s.designs.size)
    }

    @Test
    fun `rename validates and persists`() {
        seed(design("a", 1)); val v = vm()
        v.act(MyStudioAction.AskRename("a", draft = false))
        assertTrue(v.s.dialog is StudioDialog.Rename)
        v.act(MyStudioAction.Rename("   ")) // invalid: nothing happens, dialog stays
        assertTrue(v.s.dialog is StudioDialog.Rename)
        v.act(MyStudioAction.Rename("  Calm clock  "))
        assertNull(v.s.dialog)
        assertEquals("Calm clock", v.s.designs.first().name)
        assertEquals(MessageKind.Renamed, v.s.message!!.kind)
    }

    @Test
    fun `renaming a saved design keeps its unsaved draft edits`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow()
        store.saveDraft(design("a", 2).copy(text = design("a", 2).text.copy(sizeSp = 30))).getOrThrow()
        val v = vm()
        v.act(MyStudioAction.AskRename("a", draft = false)); v.act(MyStudioAction.Rename("Renamed"))
        val draft = store.getDraft("a")!!
        assertEquals(30, draft.text.sizeSp); assertEquals("Renamed", draft.name)
        assertEquals("Renamed", store.get("a")!!.name)
    }

    @Test
    fun `a failed write is reported and changes nothing`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow()
        val v = vm(); flaky.failSave = true
        v.act(MyStudioAction.AskRename("a", draft = false)); v.act(MyStudioAction.Rename("New"))
        assertEquals(MessageKind.RenameFailed, v.s.message!!.kind)
        assertEquals("Design a", store.get("a")!!.name)
        v.act(MyStudioAction.Duplicate("a", draft = false))
        assertEquals(MessageKind.DuplicateFailed, v.s.message!!.kind)
        assertEquals(1, store.designs.first().size)
        assertFalse(v.s.busy)
    }

    @Test
    fun `duplicating creates an independent design and leaves the original alone`() = runTest(dispatcher) {
        val a = design("a", 1)
        store.save(a).getOrThrow(); val v = vm()
        v.act(MyStudioAction.Duplicate("a", draft = false))
        val all = store.designs.first()
        assertEquals(2, all.size)
        val copy = all.first { it.id != "a" }
        assertEquals("Design a copy", copy.name); assertEquals(a.glass, copy.glass)
        assertEquals(a, store.get("a")) // untouched
        assertEquals(MessageKind.Duplicated, v.s.message!!.kind)
    }

    @Test
    fun `duplicating a draft stays a draft and keeps the original draft`() = runTest(dispatcher) {
        store.saveDraft(design("d", 1)).getOrThrow(); val v = vm()
        v.act(MyStudioAction.Duplicate("d", draft = true))
        val drafts = store.drafts.first()
        assertEquals(2, drafts.size); assertTrue(store.designs.first().isEmpty())
        assertNotEquals(drafts[0].id, drafts[1].id)
    }

    @Test
    fun `repeated taps run the action once`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow(); val v = vm()
        v.onAction(MyStudioAction.Duplicate("a", draft = false))
        v.onAction(MyStudioAction.Duplicate("a", draft = false)) // still busy with the first
        idle()
        assertEquals(2, store.designs.first().size)
    }

    @Test
    fun `deleting a linked design warns first, then unlinks, refreshes and cleans photos`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow(); store.save(design("b", 2)).getOrThrow()
        store.bind(1, "a"); store.bind(2, "a"); store.bind(3, "b"); widgets.live = setOf(1, 2, 3)
        val v = vm()
        v.act(MyStudioAction.AskDeleteDesign("a"))
        assertEquals(StudioDialog.DeleteDesign("a", "Design a", 2), v.s.dialog)
        assertNotNull(store.get("a")) // asking deletes nothing
        v.act(MyStudioAction.ConfirmDelete)
        assertNull(store.get("a")); assertNotNull(store.get("b"))
        assertEquals(mapOf(3 to "b"), store.bindings.first())
        assertEquals(1, widgets.refreshAllCalls); assertEquals(1, photos.cleanups)
        assertEquals(MessageKind.DesignDeleted, v.s.message!!.kind)
    }

    @Test
    fun `deleting a draft keeps the saved design`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow(); store.saveDraft(design("a", 2)).getOrThrow()
        val v = vm()
        v.act(MyStudioAction.AskDeleteDraft("a"))
        assertEquals(StudioDialog.DeleteDraft("a", "Design a", keepsSavedDesign = true), v.s.dialog)
        v.act(MyStudioAction.ConfirmDelete)
        assertNull(store.getDraft("a")); assertNotNull(store.get("a"))
        assertEquals(1, photos.cleanups)
    }

    @Test
    fun `editing a design used by several widgets asks first, one widget edits directly`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow(); store.save(design("b", 2)).getOrThrow()
        store.bind(1, "a"); store.bind(2, "a"); store.bind(3, "b"); widgets.live = setOf(1, 2, 3)
        val v = vm()
        v.act(MyStudioAction.EditInstalled(3))
        assertEquals(StudioNav.Edit("b"), v.s.navigation)
        v.act(MyStudioAction.NavigationHandled); assertNull(v.s.navigation)
        v.act(MyStudioAction.EditInstalled(1))
        assertEquals(StudioDialog.SharedEdit(1, "a", 2), v.s.dialog); assertNull(v.s.navigation)
        v.act(MyStudioAction.EditShared)
        assertEquals(StudioNav.Edit("a"), v.s.navigation)
    }

    @Test
    fun `an independent copy rebinds only that widget`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow()
        store.bind(1, "a"); store.bind(2, "a"); widgets.live = setOf(1, 2)
        val v = vm()
        v.act(MyStudioAction.EditInstalled(1)); v.act(MyStudioAction.EditIndependentCopy)
        val newId = (v.s.navigation as StudioNav.Edit).designId
        assertNotEquals("a", newId)
        assertEquals(mapOf(1 to newId, 2 to "a"), store.bindings.first())
        assertEquals(listOf(1), widgets.instancesRefreshed) // only the rebound instance is redrawn
        assertEquals(2, v.s.designs.size)
    }

    @Test
    fun `refresh goes through the widget bridge and failure is not hidden`() = runTest(dispatcher) {
        store.save(design("a", 1)).getOrThrow(); store.bind(1, "a"); widgets.live = setOf(1)
        val v = vm()
        v.act(MyStudioAction.Refresh(1))
        assertEquals(listOf(1), widgets.instancesRefreshed); assertTrue(widgets.refreshed.isEmpty()) // that instance only, not every widget of the design
        assertEquals(MessageKind.UpdateRequested, v.s.message!!.kind)
        widgets.failRefresh = true
        v.act(MyStudioAction.Refresh(1))
        assertEquals(MessageKind.RefreshFailed, v.s.message!!.kind)
    }

    @Test
    fun `dialogs open and close`() {
        val v = vm()
        v.act(MyStudioAction.ShowRemoveGuide); assertEquals(StudioDialog.RemoveGuide, v.s.dialog)
        v.act(MyStudioAction.DismissDialog); assertNull(v.s.dialog)
    }
}
