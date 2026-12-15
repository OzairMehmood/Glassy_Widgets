package com.glassy.widgets.feature.home.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.glassy.widgets.feature.home.presentation.HomeRoute
import kotlinx.serialization.Serializable

/** Navigation key for the Home destination. Carries no arguments. */
@Serializable
data object HomeNavKey : NavKey

/** Registers the Home destination with the app's Navigation 3 entry provider. */
fun EntryProviderScope<NavKey>.homeEntry() {
    entry<HomeNavKey> {
        HomeRoute()
    }
}
