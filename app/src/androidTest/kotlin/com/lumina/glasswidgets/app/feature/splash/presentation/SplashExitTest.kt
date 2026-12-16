package com.lumina.glasswidgets.app.feature.splash.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.lumina.glasswidgets.app.core.model.startup.StartDestination
import com.lumina.glasswidgets.app.feature.splash.navigation.SplashNavKey
import com.lumina.glasswidgets.app.feature.splash.navigation.splashEntry
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/** Regression: Navigation 3 caches an entry per back stack, so the splash must read the destination lazily. */
class SplashExitTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun destinationResolvedAfterFirstFrameStillLeavesTheSplash() {
        var destination by mutableStateOf<StartDestination?>(null)
        val finished = mutableListOf<StartDestination>()
        compose.setContent {
            val latest by rememberUpdatedState(destination)
            NavDisplay(
                backStack = rememberNavBackStack(SplashNavKey),
                entryProvider = entryProvider { splashEntry({ latest }, { true }) { finished += it } },
            )
        }
        compose.waitForIdle()

        destination = StartDestination.Home
        compose.waitForIdle()

        assertEquals(listOf(StartDestination.Home), finished)
    }
}
