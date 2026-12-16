package com.lumina.glasswidgets.app.feature.splash.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.startup.StartDestination
import com.lumina.glasswidgets.app.feature.splash.presentation.SplashRoute
import kotlinx.serialization.Serializable

/** Navigation key for the Splash destination. Carries no arguments. */
@Serializable
data object SplashNavKey : NavKey

/**
 * Registers Splash; [onFinished] is called once the start [destination] is known. Values arrive as lambdas because
 * Navigation 3 builds an entry once per back stack change: a plain parameter would stay at its first value.
 */
fun EntryProviderScope<NavKey>.splashEntry(
    destination: () -> StartDestination?,
    reduceMotion: () -> Boolean,
    onFinished: (StartDestination) -> Unit,
) {
    entry<SplashNavKey> {
        SplashRoute(destination = destination(), reduceMotion = reduceMotion(), onFinished = onFinished)
    }
}
