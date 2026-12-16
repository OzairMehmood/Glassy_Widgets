package com.lumina.glasswidgets.app.feature.saved.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.feature.saved.presentation.SavedRoute
import kotlinx.serialization.Serializable

/** Navigation key for the Saved tab. Carries no arguments; its filters live in the ViewModel. */
@Serializable
data object SavedNavKey : NavKey

fun EntryProviderScope<NavKey>.savedEntry(
    reduceMotion: Boolean,
    onOpenHome: () -> Unit,
    onOpenExplore: () -> Unit,
    onCreate: () -> Unit,
    onOpenDetails: (WidgetTemplateId) -> Unit,
    onOpenStudio: () -> Unit,
) {
    entry<SavedNavKey> { SavedRoute(reduceMotion, onOpenHome, onOpenExplore, onCreate, onOpenDetails, onOpenStudio) }
}
