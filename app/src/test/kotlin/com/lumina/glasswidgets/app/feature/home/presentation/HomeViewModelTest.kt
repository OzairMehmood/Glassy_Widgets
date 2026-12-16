package com.lumina.glasswidgets.app.feature.home.presentation

import com.lumina.glasswidgets.app.testing.FakeFavourites
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.SixTemplateCatalog
import com.lumina.glasswidgets.app.domain.catalog.CatalogScope
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val favourites = FakeFavourites()
    private lateinit var viewModel: HomeViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = HomeViewModel(SixTemplateCatalog(), favourites)
        // uiState is WhileSubscribed: keep one collector alive.
        viewModel.uiState.launchIn(CoroutineScope(UnconfinedTestDispatcher()))
    }

    @After
    fun tearDown() = Dispatchers.resetMain()

    private val state get() = viewModel.uiState.value
    private fun act(a: HomeAction) = viewModel.onAction(a)

    @Test
    fun `dashboard starts unfiltered with the catalogue sections`() {
        assertFalse(state.isFiltering)
        assertEquals(6, state.popular.size)
    }

    @Test
    fun `search filters results and clearing restores the dashboard`() {
        act(HomeAction.QueryChanged("weather"))
        assertTrue(state.isFiltering)
        assertEquals(listOf("Crystal Weather"), state.results.map { it.name })

        act(HomeAction.ClearFilters)
        assertFalse(state.isFiltering)
        assertTrue(state.results.isEmpty())
    }

    @Test
    fun `an unmatched search gives an empty result set while filtering`() {
        act(HomeAction.QueryChanged("nothing like this"))
        assertTrue(state.isFiltering)
        assertTrue(state.results.isEmpty())
    }

    @Test
    fun `selecting a category filters and selecting it again clears it`() {
        act(HomeAction.CategorySelected(HomeCategory.Clock))
        assertEquals(WidgetCategory.CLOCK, state.query.category)
        assertEquals(2, state.results.size)
        act(HomeAction.CategorySelected(HomeCategory.Clock))
        assertNull(state.query.category)
    }

    @Test
    fun `More shows the whole catalogue`() {
        act(HomeAction.CategorySelected(HomeCategory.More))
        assertEquals(6, state.results.size)
    }

    @Test
    fun `material filter toggles and the featured collection selects Liquid`() {
        act(HomeAction.MaterialSelected(GlassMaterial.SMOKED))
        assertEquals(2, state.results.size)
        act(HomeAction.MaterialSelected(GlassMaterial.SMOKED))
        assertFalse(state.isFiltering)
        act(HomeAction.ExploreFeatured)
        assertEquals(listOf("Aurora Clock"), state.results.map { it.name })
    }

    @Test
    fun `favourite toggling is reflected and persisted through the repository`() {
        val id = WidgetTemplateId("clock.aurora")
        act(HomeAction.ToggleFavourite(id))
        assertTrue(id in state.favouriteIds)
        act(HomeAction.ToggleFavourite(id))
        assertFalse(id in state.favouriteIds)
    }

    @Test
    fun `an unavailable destination raises a notice that can be dismissed`() {
        act(HomeAction.Navigate(HomeDestination.Explore))
        assertEquals(HomeDestination.Explore, state.notice)
        act(HomeAction.NoticeShown)
        assertNull(state.notice)
    }
}
