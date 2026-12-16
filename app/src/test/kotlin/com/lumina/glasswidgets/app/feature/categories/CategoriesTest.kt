package com.lumina.glasswidgets.app.feature.categories

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.SixTemplateCatalog
import com.lumina.glasswidgets.app.data.design.FileDesignStore
import com.lumina.glasswidgets.app.domain.catalog.CategoryDiscovery
import com.lumina.glasswidgets.app.domain.catalog.SortOrder
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.feature.categories.navigation.AllCategoriesNavKey
import com.lumina.glasswidgets.app.feature.categories.navigation.CategoryDetailsNavKey
import com.lumina.glasswidgets.app.feature.categories.navigation.isCategoryDiscovery
import com.lumina.glasswidgets.app.feature.categories.presentation.AllCategoriesViewModel
import com.lumina.glasswidgets.app.feature.categories.presentation.CategoryAction
import com.lumina.glasswidgets.app.feature.categories.presentation.CategoryDetailsUiState
import com.lumina.glasswidgets.app.feature.categories.presentation.CategoryDetailsViewModel
import com.lumina.glasswidgets.app.feature.categories.presentation.ctaRes
import com.lumina.glasswidgets.app.feature.categories.presentation.featureRes
import com.lumina.glasswidgets.app.feature.create.navigation.CreateSizeNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorPurpose
import com.lumina.glasswidgets.app.feature.create.navigation.isCreateStep
import com.lumina.glasswidgets.app.feature.create.presentation.CreateDashboardViewModel
import com.lumina.glasswidgets.app.feature.create.presentation.PublishViewModel
import com.lumina.glasswidgets.app.feature.explore.presentation.ExploreViewModel
import com.lumina.glasswidgets.app.feature.home.presentation.HomeViewModel
import com.lumina.glasswidgets.app.testing.FakeFavourites
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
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

/** Screens 24 and 25 plus the simulator-purpose and first-read-failure fixes shipped with them. */
@OptIn(ExperimentalCoroutinesApi::class)
class CategoriesTest {
    @get:Rule val tmp = TemporaryFolder()
    private val dispatcher = StandardTestDispatcher()
    private val catalog = SixTemplateCatalog()
    private val favourites = FakeFavourites()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.details(id: String): CategoryDetailsViewModel {
        val vm = CategoryDetailsViewModel(catalog, favourites)
        vm.uiState.launchIn(CoroutineScope(dispatcher)); vm.load(id); runCurrent()
        return vm
    }
    private val CategoryDetailsViewModel.s: CategoryDetailsUiState get() = uiState.value

    // ---- Screen 24 ----

    @Test
    fun `all categories counts are the real catalogue counts`() {
        val vm = AllCategoriesViewModel(catalog)
        assertEquals(1, vm.counts[DesignKind.DIGITAL_CLOCK])
        assertEquals(1, vm.counts[DesignKind.ANALOG_CLOCK])
        assertEquals(1, vm.counts[DesignKind.WEATHER])
        assertNull(vm.counts[DesignKind.PHOTO]) // never invented
        vm.setQuery("clock"); assertEquals("clock", vm.query.value)
    }

    // ---- Screen 25 ----

    @Test
    fun `an invalid category id ends loading with a not found state`() = runTest(dispatcher) {
        val vm = CategoryDetailsViewModel(catalog, favourites)
        vm.uiState.launchIn(CoroutineScope(dispatcher)); runCurrent()
        assertTrue(vm.s.loading) // before load
        vm.load("NOPE"); runCurrent()
        assertFalse(vm.s.loading); assertNull(vm.s.kind); assertFalse(vm.s.hasTemplates)
    }

    @Test
    fun `one view model serves every category from catalogue data only`() = runTest(dispatcher) {
        assertEquals(listOf("clock.aurora"), details("DIGITAL_CLOCK").s.view.all.map { it.id.value })
        assertEquals(listOf("clock.midnight"), details("ANALOG_CLOCK").s.view.all.map { it.id.value })
        assertEquals(listOf("battery.mint"), details("BATTERY").s.view.all.map { it.id.value })
    }

    @Test
    fun `an available category without templates is empty and still creatable`() = runTest(dispatcher) {
        val s = details("PHOTO").s
        assertEquals(DesignKind.PHOTO, s.kind); assertFalse(s.hasTemplates); assertTrue(s.view.shown.isEmpty())
        assertNotNull(DesignKind.PHOTO.ctaRes)
    }

    @Test
    fun `unavailable categories offer no create entry`() = runTest(dispatcher) {
        val s = details("DEVICE_INFO").s
        assertEquals(DesignKind.DEVICE_INFO, s.kind)
        assertNull(DesignKind.DEVICE_INFO.ctaRes)
        assertNotNull(DesignKind.MUSIC.ctaRes)
        assertEquals(1, details("MUSIC").s.view.shown.size)
        assertFalse(details("FUSION").s.hasTemplates)
    }

    @Test
    fun `features and create actions exist only for categories with a renderer`() {
        DesignKind.entries.forEach {
            assertEquals("${it.name} features", it.supported, it.featureRes.isNotEmpty())
            assertEquals("${it.name} cta", it.supported, it.ctaRes != null)
        }
    }

    @Test
    fun `search material size and sort act on the selected category and clear resets them`() = runTest(dispatcher) {
        val vm = details("DIGITAL_CLOCK")
        vm.onAction(CategoryAction.Query("zzz")); runCurrent()
        assertTrue(vm.s.view.shown.isEmpty()); assertTrue(vm.s.filtering); assertTrue(vm.s.hasTemplates)
        vm.onAction(CategoryAction.Query("aurora")); runCurrent()
        assertEquals(1, vm.s.view.shown.size)
        vm.onAction(CategoryAction.ToggleMaterial(GlassMaterial.SMOKED)); runCurrent()
        assertTrue(vm.s.view.shown.isEmpty()) // Aurora is Liquid
        vm.onAction(CategoryAction.ToggleMaterial(GlassMaterial.SMOKED)); runCurrent()
        assertEquals(1, vm.s.view.shown.size)
        vm.onAction(CategoryAction.Sort(SortOrder.NAME_DESC)); vm.onAction(CategoryAction.Clear); runCurrent()
        assertFalse(vm.s.filtering)
        assertEquals(SortOrder.NAME_DESC, vm.s.filters.sort) // clearing keeps the chosen order, like Explore
    }

    @Test
    fun `favourites are the shared repository so every screen sees the same hearts`() = runTest(dispatcher) {
        val vm = details("BATTERY")
        val id = WidgetTemplateId("battery.mint")
        vm.onAction(CategoryAction.ToggleFavourite(id)); runCurrent()
        assertTrue(id in vm.s.favouriteIds)
        assertTrue(id in favourites.state.value)
        val explore = ExploreViewModel(catalog, favourites).also { it.uiState.launchIn(CoroutineScope(dispatcher)) }
        val home = HomeViewModel(catalog, favourites).also { it.uiState.launchIn(CoroutineScope(dispatcher)) }
        runCurrent()
        assertTrue(id in explore.uiState.value.favouriteIds)
        assertTrue(id in home.uiState.value.favouriteIds)
        vm.onAction(CategoryAction.ToggleFavourite(id)); runCurrent()
        assertFalse(id in explore.uiState.value.favouriteIds)
    }

    @Test
    fun `a failed favourite write leaves the heart unchanged`() = runTest(dispatcher) {
        favourites.failWrites = true
        val vm = details("BATTERY")
        vm.onAction(CategoryAction.ToggleFavourite(WidgetTemplateId("battery.mint"))); runCurrent()
        assertTrue(vm.s.favouriteIds.isEmpty())
    }

    // ---- navigation contracts ----

    @Test
    fun `category creation enters the existing size step and every available category has sizes there`() {
        CategoryDiscovery.available.forEach { kind ->
            val key = CreateSizeNavKey(kind)
            assertTrue(key.isCreateStep()) // dropped together with the rest of the create flow
            assertTrue(kind.sizes.isNotEmpty()) // the size step can validate a selection
        }
        assertFalse(AllCategoriesNavKey.isCreateStep())
        assertTrue(AllCategoriesNavKey.isCategoryDiscovery())
        assertTrue(CategoryDetailsNavKey("BATTERY").isCategoryDiscovery())
        assertFalse(CreateSizeNavKey(DesignKind.BATTERY).isCategoryDiscovery()) // a tab switch must not strand the flow
    }

    @Test
    fun `simulator purpose decides the exit contract`() {
        assertEquals(SimulatorPurpose.Create, SimulatorNavKey("d").purpose) // existing callers keep Save
        assertTrue(SimulatorPurpose.Create.continuesToSave); assertFalse(SimulatorPurpose.Create.discardsDraftOnExit)
        assertFalse(SimulatorPurpose.Saved.continuesToSave); assertFalse(SimulatorPurpose.Saved.discardsDraftOnExit)
        assertFalse(SimulatorPurpose.Template.continuesToSave); assertTrue(SimulatorPurpose.Template.discardsDraftOnExit)
        assertTrue(SimulatorNavKey("d", SimulatorPurpose.Saved).isCreateStep())
    }

    // ---- simulator draft clean-up ----

    private class NoWidgets : InstalledWidgets {
        override val isPinSupported = true
        override suspend fun requestPin(designId: String) = PinOutcome.Requested
        override suspend fun refresh(designId: String) = Unit
        override suspend fun refreshInstance(appWidgetId: Int) = Unit
        override suspend fun liveIds(): Set<Int> = emptySet()
        override suspend fun refreshAll() = Unit
    }

    @Test
    fun `leaving a template preview removes only its temporary draft`() = runTest(dispatcher) {
        val s = FileDesignStore(tmp.root, dispatcher)
        val saved = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, com.lumina.glasswidgets.app.core.model.design.DesignSize.W2H2, 1L, "keep")
        s.save(saved).getOrThrow()
        s.saveDraft(DesignDefaults.blank(DesignKind.BATTERY, com.lumina.glasswidgets.app.core.model.design.DesignSize.W2H2, 2L, "temp")).getOrThrow()
        val vm = PublishViewModel(s, NoWidgets())
        vm.discardTemplateDraft("temp"); runCurrent()
        assertNull(s.getDraft("temp")); assertNull(s.get("temp")) // never became a saved design
        assertNotNull(s.get("keep")) // unrelated saved designs are untouched
    }

    // ---- first-read failure on the Create dashboard ----

    @Test
    fun `a failed first read shows a failure with retry instead of an endless spinner`() = runTest(dispatcher) {
        File(tmp.root, "designs").writeText("not a directory")
        val s = FileDesignStore(tmp.root, dispatcher)
        val vm = CreateDashboardViewModel(s, s)
        vm.uiState.launchIn(CoroutineScope(dispatcher)); runCurrent()
        assertTrue(vm.uiState.value.loadFailed); assertFalse(vm.uiState.value.loading)
        assertTrue(vm.uiState.value.designs.isEmpty()) // unreadable is not "nothing saved"
        File(tmp.root, "designs").delete()
        vm.retry(); runCurrent()
        assertFalse(vm.uiState.value.loadFailed); assertFalse(vm.uiState.value.loading)
    }

    @Test
    fun `an empty store loads as empty not failed`() = runTest(dispatcher) {
        val s = FileDesignStore(tmp.root, dispatcher)
        val vm = CreateDashboardViewModel(s, s)
        vm.uiState.launchIn(CoroutineScope(dispatcher)); runCurrent()
        assertFalse(vm.uiState.value.loadFailed); assertFalse(vm.uiState.value.loading)
    }
}
