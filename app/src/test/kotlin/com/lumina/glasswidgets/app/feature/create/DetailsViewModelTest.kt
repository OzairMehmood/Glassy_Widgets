package com.lumina.glasswidgets.app.feature.create

import com.lumina.glasswidgets.app.testing.FakeFavourites
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.SixTemplateCatalog
import com.lumina.glasswidgets.app.data.design.FileDesignStore
import com.lumina.glasswidgets.app.domain.catalog.Availability
import com.lumina.glasswidgets.app.domain.catalog.QuickTint
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository
import com.lumina.glasswidgets.app.feature.create.presentation.details.DetailsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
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
class DetailsViewModelTest {
    @get:Rule val tmp = TemporaryFolder()
    private val dispatcher = StandardTestDispatcher()
    private val catalog = SixTemplateCatalog()
    private val favourites = FakeFavourites()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private fun store() = FileDesignStore(tmp.root, dispatcher)
    private fun vm(repo: DesignRepository = store(), cat: WidgetCatalogRepository = catalog) = DetailsViewModel(cat, favourites, repo)

    @Test
    fun `an unknown template id ends loading with no template`() = runTest(dispatcher) {
        val v = vm(); v.load("nope"); runCurrent()
        assertFalse(v.uiState.value.loading)
        assertNull(v.uiState.value.template)
        assertNull(v.uiState.value.design)
    }

    @Test
    fun `loading a template builds its default configuration and lists only renderer sizes`() = runTest(dispatcher) {
        val v = vm(); v.load("battery.mint"); runCurrent()
        val s = v.uiState.value
        assertEquals(Availability.Available, s.availability)
        assertEquals(DesignKind.BATTERY.sizes, s.sizes)
        assertEquals(s.size, s.design?.size)
        assertTrue(s.related.none { it.id.value == "battery.mint" })
    }

    @Test
    fun `size changes update the design and unsupported sizes are ignored`() = runTest(dispatcher) {
        val v = vm(); v.load("battery.mint"); runCurrent()
        v.selectSize(DesignSize.W4H1)
        assertEquals(DesignSize.W4H1, v.uiState.value.design?.size)
        v.selectSize(DesignSize.W4H4)
        assertEquals(DesignSize.W4H1, v.uiState.value.size)
    }

    @Test
    fun `a quick colour changes the preview and reset returns to the template`() = runTest(dispatcher) {
        val v = vm(); v.load("battery.mint"); runCurrent()
        val original = v.uiState.value.design!!.battery.progressArgb
        v.selectTint(QuickTint.ROSE)
        assertEquals(QuickTint.ROSE.argb, v.uiState.value.design!!.battery.progressArgb)
        v.resetTint()
        assertNull(v.uiState.value.tint)
        assertEquals(original, v.uiState.value.design!!.battery.progressArgb)
    }

    @Test
    fun `returning keeps selections but a fresh visit resets them`() = runTest(dispatcher) {
        val v = vm(); v.load("battery.mint"); runCurrent()
        v.selectTint(QuickTint.ICE_MINT)
        v.load("battery.mint"); assertEquals(QuickTint.ICE_MINT, v.uiState.value.tint)
        v.load("battery.mint", fresh = true); assertNull(v.uiState.value.tint)
    }

    @Test
    fun `the favourite heart uses the shared repository and stays in sync`() = runTest(dispatcher) {
        val v = vm(); v.load("clock.aurora"); runCurrent()
        assertFalse(v.uiState.value.favourite)
        v.toggleFavourite(); runCurrent()
        assertTrue(v.uiState.value.favourite)
        favourites.toggle(WidgetTemplateId("clock.aurora")); runCurrent() // changed from Home or Explore
        assertFalse(v.uiState.value.favourite)
    }

    @Test
    fun `installing persists one saved design with the chosen size and colour`() = runTest(dispatcher) {
        val s = store(); val v = vm(s); v.load("battery.mint"); runCurrent()
        v.selectSize(DesignSize.W4H2); v.selectTint(QuickTint.CHAMPAGNE)
        var id: String? = null
        v.saveForInstall { id = it }; runCurrent()
        val saved: WidgetDesign = s.get(id!!)!!
        assertEquals(DesignSize.W4H2, saved.size)
        assertEquals(QuickTint.CHAMPAGNE.argb, saved.battery.progressArgb)
        assertEquals("battery.mint", saved.sourceTemplateId)
        assertNull("not a draft", s.getDraft(id!!))
    }

    @Test
    fun `rapid repeated taps create exactly one design, and a later tap creates a new one`() = runTest(dispatcher) {
        val s = store(); val v = vm(s); v.load("clock.aurora"); runCurrent()
        val ids = mutableListOf<String>()
        repeat(3) { v.saveForInstall { ids += it } }
        runCurrent()
        assertEquals(1, ids.size)
        assertEquals(1, s.designs.first().size)
        v.saveForInstall { ids += it }; runCurrent()
        assertEquals(2, ids.distinct().size)
    }

    @Test
    fun `customize saves an independent draft and never a saved design`() = runTest(dispatcher) {
        val s = store(); val v = vm(s); v.load("clock.aurora"); runCurrent()
        var id: String? = null
        v.saveDraft { id = it }; runCurrent()
        assertNotNull(s.getDraft(id!!))
        assertNull(s.get(id!!))
        assertEquals("the catalogue entry is unchanged", catalog.templates, SixTemplateCatalog().templates)
    }

    @Test
    fun `templates without a renderer cannot be saved or customized, but can be favourited`() = runTest(dispatcher) {
        val unsupported = object : WidgetCatalogRepository by catalog {
            override val templates = listOf(CatalogTemplate(WidgetTemplateId("device.test"), "Device", WidgetCategory.DEVICE_INFO, WidgetSize.SMALL, GlassMaterial.LIQUID))
        }
        val s = store(); val v = vm(s, unsupported); v.load("device.test"); runCurrent()
        assertEquals(Availability.NoRenderer, v.uiState.value.availability)
        assertTrue(v.uiState.value.sizes.isEmpty())
        assertNull(v.uiState.value.design)
        var called = false
        v.saveForInstall { called = true }; v.saveDraft { called = true }; runCurrent()
        assertFalse(called)
        v.toggleFavourite(); runCurrent()
        assertTrue(v.uiState.value.favourite)
    }

    @Test
    fun `a persistence failure is reported and does not navigate`() = runTest(dispatcher) {
        val failing = object : DesignRepository {
            override val designs = flowOf(emptyList<WidgetDesign>())
            override val drafts = flowOf(emptyList<WidgetDesign>())
            override suspend fun get(id: String): WidgetDesign? = null
            override suspend fun getDraft(id: String): WidgetDesign? = null
            override suspend fun save(design: WidgetDesign) = Result.failure<Unit>(java.io.IOException("disk"))
            override suspend fun saveDraft(design: WidgetDesign) = Result.failure<Unit>(java.io.IOException("disk"))
            override suspend fun discardDraft(id: String) = Unit
            override suspend fun delete(id: String) = Unit
        }
        val v = vm(failing); v.load("clock.aurora"); runCurrent()
        var called = false
        v.saveForInstall { called = true }; runCurrent()
        assertFalse(called)
        assertTrue(v.uiState.value.failed)
        assertFalse("can retry", v.uiState.value.busy)
        v.errorShown(); assertFalse(v.uiState.value.failed)
        assertNotEquals(null, v.uiState.value.design)
    }
}
