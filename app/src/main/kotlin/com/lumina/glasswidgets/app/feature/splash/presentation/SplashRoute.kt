package com.lumina.glasswidgets.app.feature.splash.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.lumina.glasswidgets.app.core.model.startup.StartDestination

/**
 * Plays the entrance animation and leaves as soon as the start destination is resolved —
 * it never waits for the decorative animation. [destination] is null while loading.
 */
@Composable
internal fun SplashRoute(
    destination: StartDestination?,
    reduceMotion: Boolean,
    onFinished: (StartDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    val timeline = remember { SplashTimeline() }
    LaunchedEffect(timeline, reduceMotion) { if (reduceMotion) timeline.finish() else timeline.play() }
    LaunchedEffect(destination) { destination?.let(onFinished) }
    SplashScreen(timeline, modifier)
}
