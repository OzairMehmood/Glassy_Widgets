package com.lumina.glasswidgets.app

import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.core.model.startup.StartDestination
import com.lumina.glasswidgets.app.domain.repository.OnboardingStateRepository
import com.lumina.glasswidgets.app.testing.FakeThemePreferenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runCurrent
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
import org.junit.Assert.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    private val onboarding = FakeOnboardingStateRepository()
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
    fun `appearance is the default until the stored one is collected`() {
        val viewModel = MainViewModel(repository, onboarding)

        assertEquals(Appearance(), viewModel.appearance.value)
    }

    @Test
    fun `appearance reflects the stored preference and its updates`() = runTest {
        val viewModel = MainViewModel(repository, onboarding)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.appearance.collect {}
        }

        assertEquals(ThemeMode.DARK, viewModel.appearance.value.themeMode)

        repository.setThemeMode(ThemeMode.LIGHT)
        repository.setAccent(AccentColor.ROSE_CRYSTAL)
        repository.setAnimations(false)

        assertEquals(Appearance(ThemeMode.LIGHT, AccentColor.ROSE_CRYSTAL, false), viewModel.appearance.value)
    }

    @Test
    fun `fast init still shows branding for the minimum duration`() = runTest {
        val viewModel = MainViewModel(repository, onboarding)
        viewModel.beginStartup(reduceMotion = false)

        advanceTimeBy(1_499); runCurrent()
        assertNull(viewModel.startDestination.value)

        advanceTimeBy(1); runCurrent()
        assertEquals(StartDestination.Onboarding, viewModel.startDestination.value)
        assertEquals(1_500L, currentTime)
    }

    @Test
    fun `slow init adds no delay after it completes`() = runTest {
        val gate = CompletableDeferred<Boolean>()
        onboarding.source = flow { emit(gate.await()) }
        val viewModel = MainViewModel(repository, onboarding)
        viewModel.beginStartup(reduceMotion = false)

        advanceTimeBy(2_000); runCurrent()
        assertNull(viewModel.startDestination.value)

        gate.complete(true); runCurrent()
        assertEquals(StartDestination.Home, viewModel.startDestination.value)
        assertEquals(2_000L, currentTime)
    }

    @Test
    fun `reduced motion skips the minimum duration`() = runTest {
        val viewModel = MainViewModel(repository, onboarding)
        viewModel.beginStartup(reduceMotion = true)
        runCurrent()

        assertEquals(StartDestination.Onboarding, viewModel.startDestination.value)
        assertEquals(0L, currentTime)
    }

    @Test
    fun `destination is emitted once and repeated starts do not restart the timer`() = runTest {
        val viewModel = MainViewModel(repository, onboarding)
        val seen = mutableListOf<StartDestination?>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.startDestination.collect { seen += it } }

        viewModel.beginStartup(false)
        advanceTimeBy(500)
        viewModel.beginStartup(false) // e.g. Activity recreated mid-splash
        advanceTimeBy(1_000); runCurrent()
        assertEquals(1_500L, currentTime)
        onboarding.completed.value = true // later changes must not re-emit
        advanceUntilIdle()

        assertEquals(listOf(null, StartDestination.Onboarding), seen)
    }

    @Test
    fun `completing onboarding persists the flag`() = runTest {
        val viewModel = MainViewModel(repository, onboarding)
        viewModel.completeOnboarding()
        runCurrent()

        assertEquals(true, onboarding.completed.value)
    }

    @Test
    fun `a failing read falls back to onboarding`() = runTest {
        onboarding.source = flow { throw IllegalStateException("boom") }
        val viewModel = MainViewModel(repository, onboarding)
        viewModel.beginStartup(reduceMotion = true)
        runCurrent()

        assertEquals(StartDestination.Onboarding, viewModel.startDestination.value)
    }

    @Test
    fun `a read that never completes times out to onboarding`() = runTest {
        onboarding.source = flow { awaitCancellation() }
        val viewModel = MainViewModel(repository, onboarding)
        viewModel.beginStartup(reduceMotion = false)

        advanceTimeBy(2_501); runCurrent()
        assertEquals(StartDestination.Onboarding, viewModel.startDestination.value)
    }

    @Test
    fun `completed onboarding resolves to home`() = runTest {
        onboarding.completed.value = true
        val viewModel = MainViewModel(repository, onboarding)
        viewModel.beginStartup(reduceMotion = true)
        runCurrent()

        assertEquals(StartDestination.Home, viewModel.startDestination.value)
    }
}

private class FakeOnboardingStateRepository : OnboardingStateRepository {
    val completed = MutableStateFlow(false)
    var source: Flow<Boolean> = completed
    override val isOnboardingCompleted: Flow<Boolean> get() = source
    override suspend fun markOnboardingCompleted() {
        completed.value = true
    }
}
