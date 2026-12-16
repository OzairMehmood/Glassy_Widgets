package com.lumina.glasswidgets.app.feature.saved

import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.SixTemplateCatalog
import com.lumina.glasswidgets.app.domain.catalog.SavedSort
import com.lumina.glasswidgets.app.feature.saved.presentation.SavedAction
import com.lumina.glasswidgets.app.feature.saved.presentation.SavedViewModel
import com.lumina.glasswidgets.app.testing.FakeFavourites
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class SavedViewModelTest {
    private fun id(s: String) = WidgetTemplateId(s)
    private val aurora = id("clock.aurora")
    private val midnight = id("clock.midnight")
    private val mint = id("battery.mint")
    private val ghost = id("ghost.template")

    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())
    @After fun tearDown() = Dispatchers.resetMain()

    private fun vm(favs: FakeFavourites) = SavedViewModel(SixTemplateCatalog(), favs).also {
        it.uiState.launchIn(CoroutineScope(UnconfinedTestDispatcher()))
    }

    private fun seeded() = FakeFavourites(mapOf(aurora to 300L, midnight to 400L, mint to 200L))

    @Test
    fun `no favourites is the empty collection, not an empty search`() {
        val s = vm(FakeFavourites()).uiState.value
        assertTrue(s.isEmpty); assertFalse(s.noMatches); assertEquals(0, s.favouriteCount)
    }

    @Test
    fun `favourites resolve to templates and unknown ids are hidden but kept`() {
        val favs = seeded().also { it.state.value += ghost to 1L }
        val s = vm(favs).uiState.value
        assertEquals(3, s.favouriteCount)
        assertEquals(listOf(midnight, aurora, mint), s.results.map { it.id })
        assertTrue(ghost in favs.state.value)
        assertEquals(listOf(WidgetCategory.CLOCK, WidgetCategory.BATTERY), s.categories.sortedBy { it.ordinal })
    }

    @Test
    fun `search, category and sort act on the favourites and clear keeps the sort`() {
        val v = vm(seeded())
        v.onAction(SavedAction.SortSelected(SavedSort.NAME_ASC))
        v.onAction(SavedAction.QueryChanged("clock"))
        assertEquals(listOf(aurora, midnight), v.uiState.value.results.map { it.id })
        v.onAction(SavedAction.CategorySelected(WidgetCategory.BATTERY))
        assertTrue(v.uiState.value.noMatches)
        v.onAction(SavedAction.ClearFilters)
        assertEquals(3, v.uiState.value.results.size)
        assertEquals(SavedSort.NAME_ASC, v.uiState.value.filters.sort)
    }

    @Test
    fun `remove then Undo restores the template with its original saved time`() {
        val favs = seeded(); val v = vm(favs)
        v.onAction(SavedAction.Remove(aurora))
        assertFalse(aurora in favs.state.value)
        val p = assertNotNull(v.uiState.value.pendingUndo).let { v.uiState.value.pendingUndo!! }
        v.onAction(SavedAction.Undo(p.token))
        assertEquals(300L, favs.state.value[aurora])
        assertNull(v.uiState.value.pendingUndo)
    }

    @Test
    fun `removing the last favourite of a category falls back to All and Undo brings the filter back`() {
        val v = vm(seeded())
        v.onAction(SavedAction.CategorySelected(WidgetCategory.BATTERY))
        v.onAction(SavedAction.Remove(mint))
        assertNull(v.uiState.value.filters.category)
        assertEquals(2, v.uiState.value.results.size)
        v.onAction(SavedAction.Undo(v.uiState.value.pendingUndo!!.token))
        assertEquals(WidgetCategory.BATTERY, v.uiState.value.filters.category)
    }

    @Test
    fun `repeated removals keep only the newest Undo and a stale Undo does nothing`() {
        val favs = seeded(); val v = vm(favs)
        v.onAction(SavedAction.Remove(aurora)); val first = v.uiState.value.pendingUndo!!.token
        v.onAction(SavedAction.Remove(mint)); val second = v.uiState.value.pendingUndo!!.token
        assertTrue(second > first)
        v.onAction(SavedAction.Undo(first))
        assertEquals(setOf(midnight), favs.state.value.keys)
        v.onAction(SavedAction.Undo(second))
        assertEquals(setOf(midnight, mint), favs.state.value.keys)
    }

    @Test
    fun `a double tap removes once`() {
        val v = vm(seeded())
        v.onAction(SavedAction.Remove(aurora)); val token = v.uiState.value.pendingUndo!!.token
        v.onAction(SavedAction.Remove(aurora))
        assertEquals(token, v.uiState.value.pendingUndo!!.token)
    }

    @Test
    fun `Undo does not overwrite a favourite that was re-added elsewhere`() {
        val favs = seeded(); val v = vm(favs)
        v.onAction(SavedAction.Remove(aurora)); val token = v.uiState.value.pendingUndo!!.token
        favs.now = 9_000L
        kotlinx.coroutines.runBlocking { favs.toggle(aurora) } // e.g. hearted again on Explore
        v.onAction(SavedAction.Undo(token))
        assertEquals(9_000L, favs.state.value[aurora])
    }

    @Test
    fun `an expired snackbar drops its Undo`() {
        val v = vm(seeded())
        v.onAction(SavedAction.Remove(aurora)); val token = v.uiState.value.pendingUndo!!.token
        v.onAction(SavedAction.UndoExpired(token))
        assertNull(v.uiState.value.pendingUndo)
        v.onAction(SavedAction.Undo(token))
        assertFalse(aurora in v.let { seededCheck(it) })
    }
    private fun seededCheck(v: SavedViewModel) = v.uiState.value.results.map { it.id }

    @Test
    fun `changes made on another screen show up immediately`() {
        val favs = FakeFavourites(); val v = vm(favs)
        kotlinx.coroutines.runBlocking { favs.toggle(mint) }
        assertEquals(listOf(mint), v.uiState.value.results.map { it.id })
        kotlinx.coroutines.runBlocking { favs.toggle(mint) }
        assertTrue(v.uiState.value.isEmpty)
    }

    @Test
    fun `a failed write is reported once and leaves no Undo`() {
        val favs = seeded().also { it.failWrites = true }; val v = vm(favs)
        v.onAction(SavedAction.Remove(aurora))
        assertTrue(v.uiState.value.updateFailed)
        assertNull(v.uiState.value.pendingUndo)
        assertTrue(aurora in favs.state.value)
        v.onAction(SavedAction.ErrorShown)
        assertFalse(v.uiState.value.updateFailed)
    }

    @Test
    fun `a failed load shows an error and Retry recovers`() {
        val favs = seeded().also { it.failReads = true }; val v = vm(favs)
        assertTrue(v.uiState.value.loadFailed)
        favs.failReads = false
        v.onAction(SavedAction.Retry)
        assertFalse(v.uiState.value.loadFailed)
        assertEquals(3, v.uiState.value.favouriteCount)
    }
}
