package com.lumina.glasswidgets.app.feature.onboarding.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.feature.onboarding.presentation.OnboardingRoute
import kotlinx.serialization.Serializable

/** Navigation key for the three-page onboarding introduction. */
@Serializable
data object OnboardingNavKey : NavKey

/** [onFinished] fires once, for both Skip and Get Started. */
fun EntryProviderScope<NavKey>.onboardingEntry(reduceMotion: Boolean, onFinished: () -> Unit) {
    entry<OnboardingNavKey> { OnboardingRoute(reduceMotion = reduceMotion, onFinished = onFinished) }
}
