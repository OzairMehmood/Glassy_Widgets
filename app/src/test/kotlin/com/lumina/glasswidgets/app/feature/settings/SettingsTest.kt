package com.lumina.glasswidgets.app.feature.settings

import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.testing.FakeThemePreferenceRepository
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import com.lumina.glasswidgets.app.feature.settings.navigation.AppearanceLanguageNavKey
import com.lumina.glasswidgets.app.feature.settings.navigation.BackupRestoreNavKey
import com.lumina.glasswidgets.app.feature.settings.navigation.HelpAboutNavKey
import com.lumina.glasswidgets.app.feature.settings.navigation.PermissionsPerformanceNavKey
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry
import com.lumina.glasswidgets.app.feature.settings.navigation.destination
import com.lumina.glasswidgets.app.feature.settings.presentation.SettingsViewModel
import com.lumina.glasswidgets.app.feature.settings.presentation.SystemStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class SettingsTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val themes = FakeThemePreferenceRepository()
    private val music = FakeMusic()
    private val widgets = FakeWidgets()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    private fun TestScope.viewModel() = SettingsViewModel(themes, music, widgets, dispatcher)
        .also { it.uiState.launchIn(backgroundScope) }

    @Test fun `theme summary follows the preference`() = runTest(dispatcher) {
        val vm = viewModel()
        assertEquals(ThemeMode.SYSTEM, vm.uiState.value.theme)
        themes.setThemeMode(ThemeMode.AMOLED)
        assertEquals(ThemeMode.AMOLED, vm.uiState.value.theme)
    }

    @Test fun `permission and widget summaries are re-read on every resume`() = runTest(dispatcher) {
        val vm = viewModel()
        assertEquals(SystemStatus(), vm.uiState.value.system)
        vm.refresh(locationGranted = false)
        assertEquals(SystemStatus(false, false, 0), vm.uiState.value.system)
        music.access = MusicAccess.DISCONNECTED // granted, listener not bound yet
        widgets.live = setOf(4, 7)
        vm.refresh(locationGranted = true)
        assertEquals(SystemStatus(true, true, 2), vm.uiState.value.system)
    }

    @Test fun `a system query that fails is unknown, not zero or off`() = runTest(dispatcher) {
        music.fails = true
        widgets.live = null
        val vm = viewModel()
        vm.refresh(locationGranted = true)
        assertEquals(SystemStatus(true, null, null), vm.uiState.value.system)
    }

    @Test fun `every row has a navigation contract on its screen`() {
        val expected = mapOf(
            SettingsEntry.Appearance to AppearanceLanguageNavKey(SettingsEntry.Appearance),
            SettingsEntry.Language to AppearanceLanguageNavKey(SettingsEntry.Language),
            SettingsEntry.Permissions to PermissionsPerformanceNavKey(SettingsEntry.Permissions),
            SettingsEntry.Performance to PermissionsPerformanceNavKey(SettingsEntry.Performance),
            SettingsEntry.Backup to BackupRestoreNavKey,
            SettingsEntry.Help to HelpAboutNavKey(SettingsEntry.Help),
            SettingsEntry.Privacy to HelpAboutNavKey(SettingsEntry.Privacy),
            SettingsEntry.About to HelpAboutNavKey(SettingsEntry.About),
        )
        assertEquals(expected, SettingsEntry.entries.associateWith { it.destination() })
    }

    private class FakeMusic : MusicRepository {
        var access = MusicAccess.DENIED
        var fails = false
        override val state = MutableStateFlow(MusicState())
        override fun refresh(): MusicState = if (fails) error("unavailable") else MusicState(access)
        override fun setListenerConnected(connected: Boolean) = Unit
        override fun send(packageName: String, command: MusicCommand) = false
    }

    private class FakeWidgets : InstalledWidgets {
        var live: Set<Int>? = emptySet()
        override suspend fun liveIds() = live ?: error("unavailable")
        override val isPinSupported = false
        override suspend fun requestPin(designId: String): PinOutcome = PinOutcome.Unsupported
        override suspend fun refresh(designId: String) = Unit
        override suspend fun refreshInstance(appWidgetId: Int) = Unit
        override suspend fun refreshAll() = Unit
    }
}
