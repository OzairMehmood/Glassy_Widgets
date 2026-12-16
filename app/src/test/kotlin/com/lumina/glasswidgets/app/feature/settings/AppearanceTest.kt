package com.lumina.glasswidgets.app.feature.settings

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.lumina.glasswidgets.app.core.designsystem.theme.tone
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.appearance.AccentColor
import com.lumina.glasswidgets.app.core.model.appearance.Appearance
import com.lumina.glasswidgets.app.core.model.appearance.ThemeMode
import com.lumina.glasswidgets.app.feature.settings.presentation.AppearanceViewModel
import com.lumina.glasswidgets.app.testing.FakeThemePreferenceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppearanceTest {
    private val dispatcher = UnconfinedTestDispatcher()

    @Before fun setUp() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test fun `theme, accent and animation choices are saved as they are made`() = runTest(dispatcher) {
        val vm = AppearanceViewModel(FakeThemePreferenceRepository())
        vm.appearance.launchIn(backgroundScope)
        vm.setTheme(ThemeMode.DARK)
        vm.setAccent(AccentColor.SOFT_LAVENDER)
        vm.setAnimations(false)
        assertEquals(Appearance(ThemeMode.DARK, AccentColor.SOFT_LAVENDER, false), vm.appearance.value)
    }

    @Test fun `every accent is readable on both themes`() {
        fun contrast(a: Color, b: Color): Float {
            val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
            return (high + 0.05f) / (low + 0.05f)
        }
        val dark = listOf(GlassyPalette.Background, GlassyPalette.Surface, GlassyPalette.ElevatedSurface)
        val light = listOf(Color.White, GlassyPalette.TextPrimary)
        for (accent in AccentColor.entries) {
            for (background in dark) assertTrue("$accent dark", contrast(accent.tone(true), background) >= 4.5f)
            for (background in light) assertTrue("$accent light", contrast(accent.tone(false), background) >= 4.5f)
        }
    }
}
