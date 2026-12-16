package com.lumina.glasswidgets.app.feature.home.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.ExploreSeed
import com.lumina.glasswidgets.app.feature.home.presentation.HomeRoute
import kotlinx.serialization.Serializable

/** Navigation key for the Home destination. Carries no arguments. */
@Serializable
data object HomeNavKey : NavKey

/** Registers the Home destination with the app's Navigation 3 entry provider. */
fun EntryProviderScope<NavKey>.homeEntry(reduceMotion: Boolean, onExplore: (ExploreSeed) -> Unit, onCreate: () -> Unit, onOpenDetails: (WidgetTemplateId) -> Unit, onOpenSaved: () -> Unit, onOpenStudio: () -> Unit, onOpenCategory: (com.lumina.glasswidgets.app.core.model.widget.WidgetCategory?) -> Unit, onOpenSettings: () -> Unit) {
    entry<HomeNavKey> {
        HomeRoute(reduceMotion, onExplore, onCreate, onOpenDetails, onOpenSaved, onOpenStudio, onOpenCategory, onOpenSettings)
    }
}
