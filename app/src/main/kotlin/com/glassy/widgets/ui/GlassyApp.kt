package com.glassy.widgets.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.glassy.widgets.feature.home.navigation.HomeNavKey
import com.glassy.widgets.feature.home.navigation.homeEntry

/**
 * Root composable and Navigation 3 host. Only implemented destinations are
 * registered; the five primary tabs are added as their features are built.
 */
@Composable
fun GlassyApp(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(HomeNavKey)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
        entryProvider = entryProvider {
            homeEntry()
        },
    )
}
