package com.lumina.glasswidgets.app.feature.settings

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.core.model.weather.CachedForecast
import com.lumina.glasswidgets.app.core.model.weather.CurrentWeather
import com.lumina.glasswidgets.app.core.model.weather.Forecast
import com.lumina.glasswidgets.app.core.model.weather.WeatherCondition
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import com.lumina.glasswidgets.app.domain.weather.WeatherException
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import com.lumina.glasswidgets.app.feature.create.navigation.FusionNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.WeatherNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.configKey
import com.lumina.glasswidgets.app.feature.settings.presentation.BatteryState
import com.lumina.glasswidgets.app.feature.settings.presentation.Diagnostics
import com.lumina.glasswidgets.app.feature.settings.presentation.LocationAccess
import com.lumina.glasswidgets.app.feature.settings.presentation.PermissionsViewModel
import com.lumina.glasswidgets.app.feature.settings.presentation.RefreshOutcome
import com.lumina.glasswidgets.app.feature.settings.presentation.Report
import com.lumina.glasswidgets.app.feature.settings.presentation.WeatherProblem
import com.lumina.glasswidgets.app.feature.settings.presentation.batteryState
import com.lumina.glasswidgets.app.feature.settings.presentation.locationAccess
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PermissionsTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val designs = FakeDesigns()
    private val bindings = FakeBindings()
    private val widgets = FakeWidgets()
    private val weather = FakeWeather()
    private val music = FakeMusic()
    private val london = WeatherPlace("London", 51.51, -0.13)

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() = PermissionsViewModel(designs, bindings, widgets, weather, music, dispatcher)

    private fun weatherDesign(id: String, place: WeatherPlace?) =
        DesignDefaults.blank(DesignKind.WEATHER, DesignSize.W2H2, 0, id).let { it.with(it.weather.copy(place = place)) }

    private fun PermissionsViewModel.data(): Diagnostics = (uiState.value.report as Report.Ready).data

    @Test fun `location and battery states`() {
        assertEquals(LocationAccess.UNAVAILABLE, locationAccess(available = false, fine = false, coarse = true))
        assertEquals(LocationAccess.GRANTED, locationAccess(available = true, fine = true, coarse = true))
        assertEquals(LocationAccess.APPROXIMATE, locationAccess(available = true, fine = false, coarse = true))
        assertEquals(LocationAccess.DENIED, locationAccess(available = true, fine = false, coarse = false))
        assertEquals(BatteryState.RESTRICTED, batteryState(true, true))
        assertEquals(BatteryState.UNRESTRICTED, batteryState(false, true))
        assertEquals(BatteryState.OPTIMIZED, batteryState(false, false))
        assertEquals(null, batteryState(false, null))
    }

    @Test fun `states are re-read on each return and follow the listener`() = runTest(dispatcher) {
        val vm = viewModel()
        vm.reload(LocationAccess.DENIED, BatteryState.OPTIMIZED)
        assertEquals(MusicAccess.DENIED, vm.uiState.value.music)
        music.access = MusicAccess.DISCONNECTED
        vm.reload(LocationAccess.APPROXIMATE, BatteryState.OPTIMIZED)
        assertEquals(LocationAccess.APPROXIMATE, vm.uiState.value.location)
        assertEquals(MusicAccess.DISCONNECTED, vm.uiState.value.music)
        music.state.value = MusicState(MusicAccess.GRANTED)
        assertEquals(MusicAccess.GRANTED, vm.uiState.value.music)
    }

    @Test fun `diagnostics count only what really exists`() = runTest(dispatcher) {
        designs.designs.value = listOf(weatherDesign("a", london), weatherDesign("b", null))
        bindings.bindings.value = mapOf(1 to "a", 2 to "a", 3 to "b", 5 to "gone", 9 to "a")
        widgets.live = setOf(1, 2, 3, 4, 5) // 9 is stale
        weather.cache = 1234L
        val vm = viewModel()
        vm.reload(null, null)
        val data = vm.data()
        assertEquals(3, data.installed)
        assertEquals(1, data.unconfigured)
        assertEquals(1, data.missingDesign)
        assertEquals(listOf("London" to 1234L), data.places.map { it.name to it.fetchedAt })
        assertEquals(1, data.weatherWithoutPlace)
        assertEquals(listOf("a" to 2, "b" to 1), data.weatherDesigns.map { it.designId to it.installed })
    }

    @Test fun `an unreadable inventory is a failure, not zero widgets, and retry recovers`() = runTest(dispatcher) {
        widgets.live = null
        val vm = viewModel()
        vm.reload(null, null)
        assertEquals(Report.Failed, vm.uiState.value.report)
        widgets.live = emptySet()
        vm.retry()
        assertEquals(0, vm.data().installed)
    }

    @Test fun `refresh asks once per place and reports failures`() = runTest(dispatcher) {
        designs.designs.value = listOf(weatherDesign("a", london), weatherDesign("b", london))
        bindings.bindings.value = mapOf(1 to "a", 2 to "b")
        widgets.live = setOf(1, 2)
        weather.failure = WeatherFailure.Offline
        val vm = viewModel()
        vm.refreshWidgets()
        assertEquals(listOf(london to WeatherRepository.MANUAL_MIN_AGE_MILLIS), weather.requests)
        assertEquals(1, widgets.redraws)
        assertEquals(
            RefreshOutcome.Requested(2, listOf(WeatherProblem("London", WeatherFailure.Offline))),
            vm.uiState.value.outcome,
        )
    }

    @Test fun `weather and fusion rows open their own settings screens`() {
        assertEquals(WeatherNavKey("a"), configKey(DesignKind.WEATHER, "a"))
        assertEquals(FusionNavKey("a"), configKey(DesignKind.FUSION, "a"))
    }

    private class FakeDesigns : DesignRepository {
        override val designs = MutableStateFlow(emptyList<WidgetDesign>())
        override val drafts = MutableStateFlow(emptyList<WidgetDesign>())
        override suspend fun get(id: String) = designs.value.firstOrNull { it.id == id }
        override suspend fun getDraft(id: String): WidgetDesign? = null
        override suspend fun save(design: WidgetDesign) = Result.success(Unit)
        override suspend fun saveDraft(design: WidgetDesign) = Result.success(Unit)
        override suspend fun discardDraft(id: String) = Unit
        override suspend fun delete(id: String) = Unit
    }

    private class FakeBindings : WidgetBindingRepository {
        override val bindings = MutableStateFlow(emptyMap<Int, String>())
        override suspend fun designIdFor(appWidgetId: Int) = bindings.value[appWidgetId]
        override suspend fun widgetIdsFor(designId: String) = bindings.value.filterValues { it == designId }.keys.toList()
        override suspend fun bind(appWidgetId: Int, designId: String) = Unit
        override suspend fun unbind(appWidgetId: Int) = Unit
        override suspend fun remap(oldId: Int, newId: Int) = Unit
        override suspend fun setPending(designId: String, now: Long) = false
        override suspend fun claimPending(now: Long): String? = null
        override suspend fun clearPending() = Unit
    }

    private class FakeWidgets : InstalledWidgets {
        var live: Set<Int>? = emptySet()
        var redraws = 0
        override suspend fun liveIds() = live ?: error("unavailable")
        override suspend fun refreshAll() { redraws++ }
        override val isPinSupported = false
        override suspend fun requestPin(designId: String): PinOutcome = PinOutcome.Unsupported
        override suspend fun refresh(designId: String) = Unit
        override suspend fun refreshInstance(appWidgetId: Int) = Unit
    }

    private class FakeWeather : WeatherRepository {
        var cache: Long? = null
        var failure: WeatherFailure? = null
        val requests = mutableListOf<Pair<WeatherPlace, Long>>()
        override val updates = MutableStateFlow(0)
        override fun cached(place: WeatherPlace): CachedForecast? = cache?.let { CachedForecast(EMPTY, it) }
        override suspend fun refresh(place: WeatherPlace, minAgeMillis: Long): Result<CachedForecast> {
            requests += place to minAgeMillis
            return failure?.let { Result.failure(WeatherException(it)) } ?: Result.success(CachedForecast(EMPTY, 1))
        }
        override suspend fun search(query: String) = Result.success(emptyList<WeatherPlace>())
    }

    private class FakeMusic : MusicRepository {
        var access = MusicAccess.DENIED
        override val state = MutableStateFlow(MusicState())
        override fun refresh() = MusicState(access)
        override fun setListenerConnected(connected: Boolean) = Unit
        override fun send(packageName: String, command: MusicCommand) = false
    }

    private companion object {
        val EMPTY = Forecast(
            "UTC", CurrentWeather(0, 0.0, null, null, null, WeatherCondition.CLEAR, true), emptyList(), emptyList(),
        )
    }
}
