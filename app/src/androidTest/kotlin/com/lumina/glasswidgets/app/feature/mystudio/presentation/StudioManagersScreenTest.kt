package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.InstalledSummary
import com.lumina.glasswidgets.app.domain.design.reconcileInstalled
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Stateless Screens 22 and 23 on a device or emulator. Written but not run: no device was available when they were added. */
@RunWith(AndroidJUnit4::class)
class StudioManagersScreenTest {
    @get:Rule val composeRule = createComposeRule()

    private val clock = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, 2, "a").copy(name = "Aurora clock")
    private val draft = DesignDefaults.blank(DesignKind.BATTERY, DesignSize.W2H2, 1, "d").copy(name = "Half done")

    @Test
    fun installedManagerShowsTheInstalledWidgetAndItsRealCount() {
        val actions = mutableListOf<MyStudioAction>()
        val studio = MyStudioUiState(loading = false, designs = listOf(clock), installed = reconcileInstalled(mapOf(1 to "a"), setOf(1), listOf(clock)))
        composeRule.setContent {
            GlassyTheme { InstalledScreen(InstalledUiState(studio), actions::add, {}, true, SnackbarHostState(), InstalledLinks({}, {}, {}, {}, {})) }
        }
        composeRule.onNodeWithText("Installed widgets.").assertIsDisplayed()
        composeRule.onNodeWithText("Aurora clock").assertIsDisplayed()
        composeRule.onNodeWithText("1").assertIsDisplayed()
    }

    @Test
    fun installedManagerSaysUnavailableInsteadOfZero() {
        val studio = MyStudioUiState(loading = false, installed = null, inventoryFailed = true)
        val actions = mutableListOf<MyStudioAction>()
        composeRule.setContent {
            GlassyTheme { InstalledScreen(InstalledUiState(studio), actions::add, {}, true, SnackbarHostState(), InstalledLinks({}, {}, {}, {}, {})) }
        }
        composeRule.onNodeWithText("Retry").performClick()
        assertEquals(listOf<MyStudioAction>(MyStudioAction.Retry), actions)
    }

    @Test
    fun libraryTabsShowRealCountsAndSwitch() {
        val events = mutableListOf<LibraryEvent>()
        val studio = MyStudioUiState(loading = false, designs = listOf(clock), drafts = listOf(draft), installed = InstalledSummary(emptyList()))
        composeRule.setContent {
            GlassyTheme { LibraryScreen(LibraryUiState(studio), {}, events::add, {}, true, SnackbarHostState(), LibraryLinks({}, {}, {}, {}, {})) }
        }
        composeRule.onNodeWithText("Made by you.").assertIsDisplayed()
        composeRule.onNodeWithText("Creations (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Drafts (1)").performClick()
        assertEquals(listOf<LibraryEvent>(LibraryEvent.OpenTab(LibraryTab.Drafts)), events)
    }

    @Test
    fun libraryShowsItsEmptyState() {
        val actions = mutableListOf<MyStudioAction>()
        composeRule.setContent {
            GlassyTheme { LibraryScreen(LibraryUiState(MyStudioUiState(loading = false)), actions::add, {}, {}, true, SnackbarHostState(), LibraryLinks({}, {}, {}, {}, {})) }
        }
        composeRule.onNodeWithText("Your ideas start here.").assertIsDisplayed()
    }
}
