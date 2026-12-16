package com.lumina.glasswidgets.app.feature.mystudio.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.feature.mystudio.presentation.InstalledLinks
import com.lumina.glasswidgets.app.feature.mystudio.presentation.InstalledRoute
import com.lumina.glasswidgets.app.feature.mystudio.presentation.LibraryLinks
import com.lumina.glasswidgets.app.feature.mystudio.presentation.LibraryRoute
import com.lumina.glasswidgets.app.feature.mystudio.presentation.MyStudioLinks
import com.lumina.glasswidgets.app.feature.mystudio.presentation.MyStudioRoute
import kotlinx.serialization.Serializable

/** Navigation key for the Studio tab (Screen 21). No arguments; the dashboard reads the repositories. */
@Serializable
data object MyStudioNavKey : NavKey

/** Screen 22. A nested destination of Studio: no bottom bar, back returns to the Studio tab. */
@Serializable
data object InstalledManagerNavKey : NavKey

enum class LibraryTab { Creations, Drafts }

/** Screen 23. [tab] is only the tab to open on; the user's later tab choice lives in the screen state. */
@Serializable
data class LibraryNavKey(val tab: LibraryTab) : NavKey

/** True for the nested Studio destinations, so a tab switch can drop them. */
fun NavKey.isStudioManager(): Boolean = this is InstalledManagerNavKey || this is LibraryNavKey

/** The host decides what each destination means on the back stack; the screen only reports intent. */
class MyStudioDestinations(
    val onHome: () -> Unit,
    val onExplore: () -> Unit,
    val onSaved: () -> Unit,
    val onCreateTab: () -> Unit,
    val onNewWidget: () -> Unit,
    val onEdit: (String) -> Unit,
    val onInstall: (String) -> Unit,
    val onSimulate: (String) -> Unit,
    val onManageInstalled: () -> Unit,
    val onOpenLibrary: (LibraryTab) -> Unit,
    val onBack: () -> Unit,
    val onSettings: () -> Unit,
)

fun EntryProviderScope<NavKey>.myStudioEntry(reduceMotion: Boolean, to: MyStudioDestinations) {
    entry<MyStudioNavKey> {
        MyStudioRoute(
            reduceMotion,
            MyStudioLinks(to.onHome, to.onExplore, to.onSaved, to.onCreateTab, to.onNewWidget, to.onEdit, to.onSimulate, to.onInstall, to.onManageInstalled, to.onOpenLibrary, to.onSettings),
        )
    }
    entry<InstalledManagerNavKey> {
        InstalledRoute(reduceMotion, InstalledLinks(to.onBack, to.onExplore, to.onNewWidget, to.onEdit, to.onSimulate))
    }
    entry<LibraryNavKey> { key ->
        LibraryRoute(key.tab, reduceMotion, LibraryLinks(to.onBack, to.onNewWidget, to.onEdit, to.onSimulate, to.onInstall))
    }
}
