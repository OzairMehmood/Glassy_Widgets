package com.lumina.glasswidgets.app.ui

import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.startup.StartDestination
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.DetailsNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.InstallNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SaveNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.StudioNavKey
import com.lumina.glasswidgets.app.feature.home.navigation.HomeNavKey
import com.lumina.glasswidgets.app.feature.mystudio.navigation.MyStudioNavKey
import com.lumina.glasswidgets.app.feature.onboarding.navigation.OnboardingNavKey
import com.lumina.glasswidgets.app.feature.saved.navigation.SavedNavKey
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsNavKey
import com.lumina.glasswidgets.app.feature.settings.navigation.destination
import com.lumina.glasswidgets.app.feature.splash.navigation.SplashNavKey
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppNavigationTest {
    private fun stack(vararg keys: NavKey) = keys.toMutableList()

    @Test fun `splash is replaced once by onboarding or home`() {
        for ((destination, key) in listOf(StartDestination.Onboarding to OnboardingNavKey, StartDestination.Home to HomeNavKey)) {
            val stack = stack(SplashNavKey)
            stack.finishSplash(destination)
            stack.finishSplash(destination)
            assertEquals(listOf<NavKey>(key), stack)
        }
    }

    @Test fun `finishing onboarding lands on home exactly once`() {
        val stack = stack(OnboardingNavKey)
        assertTrue(stack.finishOnboarding())
        assertFalse(stack.finishOnboarding())
        assertEquals(listOf<NavKey>(HomeNavKey), stack)
    }

    @Test fun `tabs sit on home without piling up, and back returns home`() {
        val stack = stack(HomeNavKey)
        stack.openTab(SavedNavKey)
        stack.pushOnce(DetailsNavKey("a"))
        stack.openTab(MyStudioNavKey)
        assertEquals(listOf(HomeNavKey, MyStudioNavKey), stack)
        stack.pop()
        stack.pop()
        assertEquals(listOf<NavKey>(HomeNavKey), stack)
        stack.openTab(CreateNavKey)
        stack.openTab(HomeNavKey)
        assertEquals(listOf<NavKey>(HomeNavKey), stack)
    }

    @Test fun `settings and appearance return to the screen that opened them`() {
        for (origin in listOf<NavKey>(HomeNavKey, MyStudioNavKey)) {
            val stack = stack(HomeNavKey)
            stack.openTab(origin)
            val before = stack.toList()
            stack.pushOnce(SettingsNavKey)
            stack.pushOnce(SettingsNavKey)
            stack.pushOnce(SettingsEntry.Language.destination())
            stack.pop()
            stack.pop()
            assertEquals(before, stack)
        }
    }

    @Test fun `leaving a create flow returns to where it started`() {
        val stack = stack(HomeNavKey, DetailsNavKey("a"))
        stack.pushOnce(StudioNavKey("d"))
        stack.pushOnce(SaveNavKey("d"))
        stack.replaceTop(InstallNavKey("d"))
        stack.finishCreate()
        assertEquals(listOf(HomeNavKey, DetailsNavKey("a")), stack)
    }
}
