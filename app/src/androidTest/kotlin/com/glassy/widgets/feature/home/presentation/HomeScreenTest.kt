package com.glassy.widgets.feature.home.presentation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.glassy.widgets.core.designsystem.theme.GlassyTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HomeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun smokeScreenShowsProductNameAndStatus() {
        composeRule.setContent {
            GlassyTheme { HomeScreen() }
        }

        composeRule.onNodeWithText("Glassy Widgets").assertIsDisplayed()
        composeRule.onNodeWithText("Architecture foundation ready.").assertIsDisplayed()
    }
}
