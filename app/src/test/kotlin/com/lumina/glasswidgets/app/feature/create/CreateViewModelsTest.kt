package com.lumina.glasswidgets.app.feature.create

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.TextFont
import com.lumina.glasswidgets.app.data.design.DesignCodec
import com.lumina.glasswidgets.app.data.design.FileDesignStore
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.feature.create.presentation.InstallPhase
import com.lumina.glasswidgets.app.feature.create.presentation.InstallViewModel
import com.lumina.glasswidgets.app.feature.create.presentation.PublishViewModel
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.advanceUntilIdle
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

@OptIn(ExperimentalCoroutinesApi::class)
class CreateViewModelsTest {
    @get:Rule val tmp = TemporaryFolder()
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private fun store() = FileDesignStore(tmp.root, dispatcher)
    private fun design(id: String = "d1") = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, 1L, id)

    private class FakeWidgets(var outcome: PinOutcome = PinOutcome.Requested, val supported: Boolean = true) : InstalledWidgets {
        val refreshed = mutableListOf<String>()
        override val isPinSupported get() = supported
        override suspend fun requestPin(designId: String) = outcome
        override suspend fun refresh(designId: String) { refreshed += designId }
        override suspend fun refreshInstance(appWidgetId: Int) = Unit
        override suspend fun liveIds(): Set<Int> = emptySet()
        override suspend fun refreshAll() = Unit
    }

    @Test
    fun codecKeepsFontAndAlignmentAndOldFilesStillLoad() {
        val d = design().let { it.copy(text = it.text.copy(font = TextFont.SERIF, align = TextAlignment.END)) }
        assertEquals(d, DesignCodec.decode(DesignCodec.encode(d)))
        val legacy = DesignCodec.encode(design()).lines().filterNot { it.startsWith("t.font") || it.startsWith("t.align") }.joinToString("\n")
        val back = DesignCodec.decode(legacy)
        assertNotNull(back)
        assertEquals(TextFont.REGULAR, back!!.text.font)
        assertEquals(TextAlignment.CENTER, back.text.align)
    }

    @Test
    fun studioPrefersTheDraftAndTracksUnsavedChanges() = runTest(dispatcher) {
        val s = store(); s.save(design()).getOrThrow()
        s.saveDraft(design().copy(name = "Draft name")).getOrThrow()
        val vm = StudioViewModel(s, NoPhotos, NoApps, FakeWidgets())
        vm.load("d1"); runCurrent()
        assertEquals("Draft name", vm.uiState.value.design?.name)
        assertTrue(vm.uiState.value.unsaved)
        vm.edit { it.copy(name = "My clock") }
        assertFalse("back to the saved content is not unsaved", vm.uiState.value.unsaved)
    }

    @Test
    fun studioSavesOnlyOnApplyAndSupportsUndo() = runTest(dispatcher) {
        val s = store()
        s.saveDraft(design()).getOrThrow()
        val widgets = FakeWidgets()
        val vm = StudioViewModel(s, NoPhotos, NoApps, widgets)
        vm.load("d1"); runCurrent()
        vm.edit("radius") { it.copy(name = "A") }
        vm.edit("radius") { it.copy(name = "B") }
        advanceUntilIdle()
        assertEquals("nothing written without Apply", "My clock", s.getDraft("d1")?.name)
        vm.undo()
        assertEquals("My clock", vm.uiState.value.design?.name)
        vm.redo()
        vm.apply(); advanceUntilIdle()
        assertEquals("B", s.get("d1")?.name)
        assertNull(s.getDraft("d1"))
        assertEquals(listOf("d1"), widgets.refreshed)
        assertFalse(vm.uiState.value.unsaved)
    }

    @Test
    fun studioReportsMissingDesign() = runTest(dispatcher) {
        val vm = StudioViewModel(store(), NoPhotos, NoApps, FakeWidgets())
        vm.load("nope"); runCurrent()
        assertTrue(vm.uiState.value.missing)
    }

    @Test
    fun saveWritesTheDesignRefreshesWidgetsAndClearsTheDraft() = runTest(dispatcher) {
        val s = store(); s.saveDraft(design()).getOrThrow()
        val widgets = FakeWidgets()
        val vm = PublishViewModel(s, widgets)
        vm.load("d1"); runCurrent()
        var savedId: String? = null
        vm.save("  Night clock  ") { savedId = it }; runCurrent()
        assertEquals("d1", savedId)
        assertEquals("Night clock", s.get("d1")?.name)
        assertNull(s.getDraft("d1"))
        assertEquals(listOf("d1"), widgets.refreshed)
    }

    @Test
    fun invalidNameIsNeverSaved() = runTest(dispatcher) {
        val s = store(); s.saveDraft(design()).getOrThrow()
        val vm = PublishViewModel(s, FakeWidgets())
        vm.load("d1"); runCurrent()
        var called = false
        vm.save("   ") { called = true }; runCurrent()
        vm.save("x".repeat(41)) { called = true }; runCurrent()
        assertFalse(called)
        assertNull(s.get("d1"))
    }

    private fun TestScope.installVm(s: FileDesignStore, w: FakeWidgets): InstallViewModel {
        val vm = InstallViewModel(s, s, w, com.lumina.glasswidgets.app.domain.weather.UseDeviceLocation(
            s, com.lumina.glasswidgets.app.FixedLocator(com.lumina.glasswidgets.app.domain.weather.LocationResult.Unavailable), com.lumina.glasswidgets.app.RecordingWeather(),
        ))
        vm.load("d1"); runCurrent()
        return vm
    }

    @Test
    fun requestingIsNotConfirmationOnlyANewBindingIs() = runTest(dispatcher) {
        val s = store(); s.save(design()).getOrThrow(); s.bind(7, "d1")
        val vm = installVm(s, FakeWidgets())
        assertEquals(1, vm.uiState.value.installed)
        vm.request(); runCurrent()
        assertEquals(InstallPhase.Waiting, vm.uiState.value.phase)
        s.bind(7, "d1"); runCurrent() // the same instance again is not a new placement
        assertEquals(InstallPhase.Waiting, vm.uiState.value.phase)
        s.bind(9, "d1"); runCurrent()
        assertEquals(InstallPhase.Confirmed(1), vm.uiState.value.phase)
        assertEquals(2, vm.uiState.value.installed)
    }

    @Test
    fun noConfirmationEndsAsNotConfirmedAndALateOneStillCounts() = runTest(dispatcher) {
        val s = store(); s.save(design()).getOrThrow()
        val vm = installVm(s, FakeWidgets())
        vm.request(); runCurrent()
        advanceTimeBy(InstallViewModel.CONFIRM_TIMEOUT_MS + 1); runCurrent()
        assertEquals(InstallPhase.NotConfirmed, vm.uiState.value.phase)
        s.bind(3, "d1"); runCurrent()
        assertEquals(InstallPhase.Confirmed(1), vm.uiState.value.phase)
    }

    @Test
    fun unsupportedAndBusyOutcomesAreReportedHonestly() = runTest(dispatcher) {
        val s = store(); s.save(design()).getOrThrow()
        val w = FakeWidgets(PinOutcome.Unsupported)
        val vm = installVm(s, w)
        vm.request(); runCurrent()
        assertEquals(InstallPhase.Unsupported, vm.uiState.value.phase)
        w.outcome = PinOutcome.AlreadyInProgress
        vm.request(); runCurrent()
        assertEquals(InstallPhase.Busy, vm.uiState.value.phase)
    }

    @Test
    fun cancelStopsWaitingAndFreesThePendingSlot() = runTest(dispatcher) {
        val s = store(); s.save(design()).getOrThrow()
        s.setPending("d1", 0L)
        val vm = installVm(s, FakeWidgets())
        vm.request(); runCurrent()
        vm.cancel(); runCurrent()
        assertEquals(InstallPhase.NotConfirmed, vm.uiState.value.phase)
        assertNull(s.claimPending(1L))
    }
}

internal object NoPhotos : com.lumina.glasswidgets.app.domain.design.PhotoAssets {
    override suspend fun import(uri: String): String? = null
    override suspend fun cleanup() = Unit
}

internal object NoApps : com.lumina.glasswidgets.app.domain.design.InstalledApps {
    override suspend fun launchable(): List<com.lumina.glasswidgets.app.domain.design.AppEntry> = emptyList()
}
