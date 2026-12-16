package com.lumina.glasswidgets.app.feature.explore.presentation

import com.lumina.glasswidgets.app.testing.FakeFavourites
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.SixTemplateCatalog
import com.lumina.glasswidgets.app.domain.catalog.ExploreSeed
import com.lumina.glasswidgets.app.domain.catalog.SortOrder
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.feature.home.presentation.HomeAction
import com.lumina.glasswidgets.app.feature.home.presentation.HomeViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {
    private val favourites = FakeFavourites()
    private lateinit var viewModel: ExploreViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = ExploreViewModel(SixTemplateCatalog(), favourites)
        viewModel.uiState.launchIn(CoroutineScope(UnconfinedTestDispatcher()))
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private val state get() = viewModel.uiState.value
    private fun act(a: ExploreAction) = viewModel.onAction(a)

    @Test
    fun `options are derived from the catalogue and results start complete`() {
        assertEquals(6, state.results.size)
        assertEquals(
            listOf(WidgetCategory.CLOCK, WidgetCategory.WEATHER, WidgetCategory.BATTERY, WidgetCategory.CALENDAR, WidgetCategory.MUSIC),
            state.categories,
        )
        assertEquals(setOf(WidgetSize.MEDIUM, WidgetSize.SMALL), state.sizes.toSet())
        assertFalse(GlassMaterial.NEON in state.materials)
    }

    @Test
    fun `search and category combine and category survives other changes`() {
        act(ExploreAction.CategorySelected(WidgetCategory.CLOCK))
        act(ExploreAction.QueryChanged("mid"))
        assertEquals(listOf("Midnight Clock"), state.results.map { it.name })
        act(ExploreAction.SortSelected(SortOrder.NAME_DESC))
        assertEquals(WidgetCategory.CLOCK, state.filters.category)
        assertEquals("mid", state.filters.text)
    }

    @Test
    fun `no match gives an empty list and clear filters restores everything but sort`() {
        act(ExploreAction.SortSelected(SortOrder.NAME_ASC))
        act(ExploreAction.QueryChanged("zzz"))
        assertTrue(state.results.isEmpty())
        act(ExploreAction.ClearFilters)
        assertEquals(6, state.results.size)
        assertEquals(SortOrder.NAME_ASC, state.filters.sort)
    }

    @Test
    fun `draft changes are not applied until confirmed and dismiss discards them`() {
        act(ExploreAction.OpenSheet)
        act(ExploreAction.DraftMaterial(GlassMaterial.SMOKED))
        assertEquals(6, state.results.size)
        assertEquals(2, state.draftCount)
        act(ExploreAction.DismissSheet)
        assertNull(state.draft)
        assertTrue(state.filters.materials.isEmpty())

        act(ExploreAction.OpenSheet)
        assertTrue(state.draft!!.materials.isEmpty())
    }

    @Test
    fun `apply commits the draft and reopening starts from the applied filters`() {
        act(ExploreAction.OpenSheet)
        act(ExploreAction.DraftMaterial(GlassMaterial.SMOKED))
        act(ExploreAction.DraftSize(WidgetSize.SMALL))
        act(ExploreAction.ApplyDraft)
        assertNull(state.draft)
        assertEquals(listOf("Mint Battery", "Midnight Clock"), state.results.map { it.name })
        assertEquals(2, state.filters.advancedCount)

        act(ExploreAction.OpenSheet)
        assertEquals(setOf(GlassMaterial.SMOKED), state.draft!!.materials)
        act(ExploreAction.DraftReset)
        assertEquals(ExploreDraft(), state.draft)
        assertEquals(2, state.results.size) // applied filters untouched until confirm
        act(ExploreAction.ApplyDraft)
        assertEquals(6, state.results.size)
    }

    @Test
    fun `removing a chip drops only that filter`() {
        act(ExploreAction.OpenSheet)
        act(ExploreAction.DraftMaterial(GlassMaterial.SMOKED))
        act(ExploreAction.DraftMaterial(GlassMaterial.LIQUID))
        act(ExploreAction.ApplyDraft)
        act(ExploreAction.RemoveMaterial(GlassMaterial.SMOKED))
        assertEquals(setOf(GlassMaterial.LIQUID), state.filters.materials)
    }

    @Test
    fun `seed replaces filters, an empty seed keeps them`() {
        act(ExploreAction.QueryChanged("weather"))
        act(ExploreAction.ApplySeed(ExploreSeed()))
        assertEquals("weather", state.filters.text)

        act(ExploreAction.ApplySeed(ExploreSeed(category = WidgetCategory.MUSIC, material = GlassMaterial.HOLOGRAPHIC)))
        assertEquals("", state.filters.text)
        assertEquals(listOf("Lavender Music"), state.results.map { it.name })

        act(ExploreAction.ApplySeed(ExploreSeed(query = "clock")))
        assertEquals(listOf("Aurora Clock", "Midnight Clock"), state.results.map { it.name })
    }

    @Test
    fun `favourites are shared with Home in both directions`() {
        val home = HomeViewModel(SixTemplateCatalog(), favourites)
        home.uiState.launchIn(CoroutineScope(UnconfinedTestDispatcher()))
        val id = WidgetTemplateId("clock.aurora")

        act(ExploreAction.ToggleFavourite(id))
        assertTrue(id in home.uiState.value.favouriteIds)

        home.onAction(HomeAction.ToggleFavourite(WidgetTemplateId("music.lavender")))
        assertEquals(setOf(id, WidgetTemplateId("music.lavender")), state.favouriteIds)

        act(ExploreAction.ToggleFavourite(id))
        assertFalse(id in home.uiState.value.favouriteIds)
    }

    @Test
    fun `an unbuilt tab shows its notice until the notice is consumed`() {
        act(ExploreAction.Navigate(ExploreNotice.Create))
        assertNotNull(state.notice)
        act(ExploreAction.NoticeShown)
        assertNull(state.notice)
    }
}
