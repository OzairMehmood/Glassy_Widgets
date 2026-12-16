package com.lumina.glasswidgets.app.ui

import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.startup.StartDestination
import com.lumina.glasswidgets.app.feature.create.navigation.isCreateStep
import com.lumina.glasswidgets.app.feature.home.navigation.HomeNavKey
import com.lumina.glasswidgets.app.feature.onboarding.navigation.OnboardingNavKey
import com.lumina.glasswidgets.app.feature.splash.navigation.SplashNavKey

// Every back stack rule of the app, kept free of Compose so it is unit-tested.

/** Replaces the splash exactly once. */
internal fun MutableList<NavKey>.finishSplash(destination: StartDestination) {
    if (SplashNavKey !in this) return
    add(if (destination == StartDestination.Home) HomeNavKey else OnboardingNavKey)
    remove(SplashNavKey)
}

/** Replaces onboarding with Home; false when it was already left, so completion is handled once. */
internal fun MutableList<NavKey>.finishOnboarding(): Boolean {
    if (OnboardingNavKey !in this) return false
    add(HomeNavKey)
    remove(OnboardingNavKey)
    return true
}

/** Home stays at the root and at most one other tab sits on it, so Back from any tab returns Home. */
internal fun MutableList<NavKey>.openTab(key: NavKey) {
    removeAll { it != HomeNavKey }
    if (isEmpty()) add(HomeNavKey)
    if (key != HomeNavKey) add(key)
}

/** Ignores a repeated tap so the same destination is never stacked twice. */
internal fun MutableList<NavKey>.pushOnce(key: NavKey) {
    if (lastOrNull() != key) add(key)
}

/** Never empties the stack: NavDisplay cannot show nothing. */
internal fun MutableList<NavKey>.pop() {
    if (size > 1) removeAt(lastIndex)
}

internal fun MutableList<NavKey>.replaceTop(key: NavKey) {
    removeAt(lastIndex)
    add(key)
}

/** Drops every create step, leaving whatever the flow was opened over. */
internal fun MutableList<NavKey>.finishCreate() {
    removeAll { it.isCreateStep() }
}
