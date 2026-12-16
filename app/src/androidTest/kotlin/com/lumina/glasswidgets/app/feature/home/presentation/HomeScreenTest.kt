package com.lumina.glasswidgets.app.feature.home.presentation

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun dashboardShowsWelcomeAndSearch() {
        composeRule.setContent {
            GlassyTheme { HomeScreen(HomeUiState(), {}, reduceMotion = true, snackbarHostState = SnackbarHostState()) }
        }

        composeRule.onNodeWithText("Make it yours.").assertIsDisplayed()
        composeRule.onNodeWithText("Find your perfect widget").assertIsDisplayed()
    }
}
