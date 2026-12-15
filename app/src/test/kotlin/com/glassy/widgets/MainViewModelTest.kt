package com.glassy.widgets

import com.glassy.widgets.core.model.appearance.ThemeMode
import com.glassy.widgets.domain.repository.ThemePreferenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val repository = FakeThemePreferenceRepository(initial = ThemeMode.DARK)

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `theme follows the system until the preference is collected`() {
        val viewModel = MainViewModel(repository)

        assertEquals(ThemeMode.SYSTEM, viewModel.themeMode.value)
    }

    @Test
    fun `theme reflects the stored preference and its updates`() = runTest {
        val viewModel = MainViewModel(repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.themeMode.collect {}
        }

        assertEquals(ThemeMode.DARK, viewModel.themeMode.value)

        repository.setThemeMode(ThemeMode.AMOLED)

        assertEquals(ThemeMode.AMOLED, viewModel.themeMode.value)
    }
}

private class FakeThemePreferenceRepository(initial: ThemeMode) : ThemePreferenceRepository {
    private val state = MutableStateFlow(initial)
    override val themeMode: Flow<ThemeMode> = state
    override suspend fun setThemeMode(themeMode: ThemeMode) {
        state.value = themeMode
    }
}
