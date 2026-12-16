package com.lumina.glasswidgets.app.feature.mystudio.presentation

import android.content.res.Configuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.domain.design.InstalledSummary
import com.lumina.glasswidgets.app.domain.design.reconcileInstalled
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab

private val summaryWithUnbound = reconcileInstalled(
    mapOf(11 to "p1", 12 to "p1", 13 to "p2", 14 to "gone", 90 to "p3"), setOf(11, 12, 13, 14, 15), sampleDesigns,
)

private fun installedState(studio: MyStudioUiState = populated().copy(installed = summaryWithUnbound), text: String = "") = InstalledUiState(studio, text)
private fun libraryState(tab: LibraryTab = LibraryTab.Creations, studio: MyStudioUiState = populated(), selecting: Boolean = false, picked: Set<String> = emptySet(), text: String = "") =
    LibraryUiState(studio, tab, TabQuery(text = text), TabQuery(text = text), selecting, picked)

@Composable
private fun Installed(state: InstalledUiState, dark: Boolean = true) = GlassyTheme(darkTheme = dark) {
    InstalledScreen(state, {}, {}, reduceMotion = true, snackbarHostState = remember { SnackbarHostState() }, links = InstalledLinks({}, {}, {}, {}, {}))
}

@Composable
private fun Library(state: LibraryUiState, dark: Boolean = true) = GlassyTheme(darkTheme = dark) {
    LibraryScreen(state, {}, {}, {}, reduceMotion = true, snackbarHostState = remember { SnackbarHostState() }, links = LibraryLinks({}, {}, {}, {}, {}))
}

// ---- Screen 22 ----
@Preview(name = "Installed populated", widthDp = 393, heightDp = 852) @Composable private fun InstalledPopulated() = Installed(installedState())
@Preview(name = "Installed empty", widthDp = 393, heightDp = 852) @Composable private fun InstalledEmpty() = Installed(installedState(empty()))
@Preview(name = "Installed inventory error", widthDp = 393, heightDp = 852) @Composable private fun InstalledInventoryError() = Installed(installedState(populated().copy(installed = null, inventoryFailed = true)))
@Preview(name = "Installed load error", widthDp = 393, heightDp = 852) @Composable private fun InstalledLoadError() = Installed(installedState(MyStudioUiState(loading = false, loadFailed = true)))
@Preview(name = "Installed no match", widthDp = 393, heightDp = 852) @Composable private fun InstalledNoMatch() = Installed(installedState(text = "zzz"))
@Preview(name = "Installed compact 320x568", widthDp = 320, heightDp = 568) @Composable private fun InstalledCompact() = Installed(installedState())
@Preview(name = "Installed tablet", widthDp = 1280, heightDp = 800) @Composable private fun InstalledTablet() = Installed(installedState())
@Preview(name = "Installed light", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_NO) @Composable private fun InstalledLight() = Installed(installedState(), dark = false)
@Preview(name = "Installed font 2.0", widthDp = 393, heightDp = 852, fontScale = 2f) @Composable private fun InstalledBigText() = Installed(installedState())
@Preview(name = "Installed choose design", widthDp = 393, heightDp = 852) @Composable private fun InstalledChoose() =
    Installed(installedState(populated().copy(installed = summaryWithUnbound, dialog = StudioDialog.ChooseDesign(15))))

// ---- Screen 23 ----
@Preview(name = "Library creations", widthDp = 393, heightDp = 852) @Composable private fun LibraryCreations() = Library(libraryState())
@Preview(name = "Library drafts", widthDp = 393, heightDp = 852) @Composable private fun LibraryDrafts() = Library(libraryState(LibraryTab.Drafts))
@Preview(name = "Library creations empty", widthDp = 393, heightDp = 852) @Composable private fun LibraryEmpty() = Library(libraryState(studio = empty()))
@Preview(name = "Library drafts empty", widthDp = 393, heightDp = 852) @Composable private fun LibraryDraftsEmpty() = Library(libraryState(LibraryTab.Drafts, empty()))
@Preview(name = "Library no match", widthDp = 393, heightDp = 852) @Composable private fun LibraryNoMatch() = Library(libraryState(text = "zzz"))
@Preview(name = "Library load error", widthDp = 393, heightDp = 852) @Composable private fun LibraryLoadError() = Library(libraryState(studio = MyStudioUiState(loading = false, loadFailed = true)))
@Preview(name = "Library selecting", widthDp = 393, heightDp = 852) @Composable private fun LibrarySelecting() = Library(libraryState(selecting = true, picked = setOf("p1", "p3")))
@Preview(name = "Library compact 320x568", widthDp = 320, heightDp = 568) @Composable private fun LibraryCompact() = Library(libraryState())
@Preview(name = "Library tablet", widthDp = 1280, heightDp = 800) @Composable private fun LibraryTablet() = Library(libraryState())
@Preview(name = "Library landscape", widthDp = 852, heightDp = 393) @Composable private fun LibraryLandscape() = Library(libraryState())
@Preview(name = "Library light", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_NO) @Composable private fun LibraryLight() = Library(libraryState(), dark = false)
@Preview(name = "Library font 2.0", widthDp = 393, heightDp = 852, fontScale = 2f) @Composable private fun LibraryBigText() = Library(libraryState())
@Preview(name = "Library delete many", widthDp = 393, heightDp = 852) @Composable private fun LibraryDeleteMany() =
    Library(libraryState(studio = populated().copy(dialog = StudioDialog.DeleteMany(listOf("p1", "p2"), drafts = false, linkedWidgets = 3)), selecting = true, picked = setOf("p1", "p2")))
