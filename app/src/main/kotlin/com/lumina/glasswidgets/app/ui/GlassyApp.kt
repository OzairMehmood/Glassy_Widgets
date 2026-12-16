package com.lumina.glasswidgets.app.ui

import kotlinx.coroutines.launch
import com.lumina.glasswidgets.app.feature.create.navigation.SaveNavKey
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import com.lumina.glasswidgets.app.core.ads.Ads
import com.lumina.glasswidgets.app.core.ads.AdLoadingDialog
import androidx.compose.runtime.rememberCoroutineScope
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.CreateSizeNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorPurpose
import com.lumina.glasswidgets.app.feature.create.navigation.configKey
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.domain.catalog.CategoryDiscovery
import com.lumina.glasswidgets.app.feature.categories.navigation.AllCategoriesNavKey
import com.lumina.glasswidgets.app.feature.categories.navigation.CategoryDestinations
import com.lumina.glasswidgets.app.feature.categories.navigation.CategoryDetailsNavKey
import com.lumina.glasswidgets.app.feature.categories.navigation.categoryEntries
import com.lumina.glasswidgets.app.feature.create.navigation.DetailsNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.navigation.createEntries
import com.lumina.glasswidgets.app.feature.explore.navigation.ExploreNavKey
import com.lumina.glasswidgets.app.feature.explore.navigation.exploreEntry
import com.lumina.glasswidgets.app.feature.home.navigation.HomeNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.SimulatorNavKey
import com.lumina.glasswidgets.app.feature.mystudio.navigation.InstalledManagerNavKey
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryNavKey
import com.lumina.glasswidgets.app.feature.mystudio.navigation.MyStudioDestinations
import com.lumina.glasswidgets.app.feature.mystudio.navigation.MyStudioNavKey
import com.lumina.glasswidgets.app.feature.mystudio.navigation.myStudioEntry
import com.lumina.glasswidgets.app.feature.create.navigation.CreateCategoryNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.InstallNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.StudioNavKey
import com.lumina.glasswidgets.app.feature.saved.navigation.SavedNavKey
import com.lumina.glasswidgets.app.feature.saved.navigation.savedEntry
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsNavKey
import com.lumina.glasswidgets.app.feature.settings.navigation.settingsEntry
import com.lumina.glasswidgets.app.core.model.startup.StartDestination
import com.lumina.glasswidgets.app.feature.home.navigation.homeEntry
import com.lumina.glasswidgets.app.feature.onboarding.navigation.onboardingEntry
import com.lumina.glasswidgets.app.feature.splash.navigation.SplashNavKey
import com.lumina.glasswidgets.app.feature.splash.navigation.splashEntry

/**
 * Root composable and Navigation 3 host. Only implemented destinations are
 * registered; the five primary tabs are added as their features are built.
 */
@Composable
fun GlassyApp(
    startDestination: StartDestination?,
    reduceMotion: Boolean,
    onOnboardingFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(SplashNavKey)
    val scope = rememberCoroutineScope()
    // Navigation 3 caches entries until the stack changes, so startup state is read through State objects.
    val latestDestination by rememberUpdatedState(startDestination)
    val latestReduceMotion by rememberUpdatedState(reduceMotion)
    val activity = LocalActivity.current
    fun afterAd(placement: String, everyClick: Boolean = true, then: () -> Unit) =
        Ads.showInterstitial(activity, placement, everyClick, then)
    fun openTab(key: NavKey) = afterAd(AdsConfig.CLICK_INTER) { backStack.openTab(key) }
    fun pushOnce(key: NavKey) {
        if (backStack.lastOrNull() != key) afterAd(AdsConfig.CLICK_INTER) { backStack.pushOnce(key) }
    }
    // Home's category tiles: a known category opens its page, "More" and "See all" open the list.
    fun openCategory(category: WidgetCategory?) {
        val kind = category?.let(CategoryDiscovery::kindFor)
        when {
            category == null -> pushOnce(AllCategoriesNavKey)
            kind != null -> pushOnce(CategoryDetailsNavKey(CategoryDiscovery.idOf(kind)))
            else -> openTab(ExploreNavKey(category = category))
        }
    }
    fun openDetails(id: WidgetTemplateId) {
        // The switch depends on where the template was tapped.
        val placement = when (backStack.lastOrNull()) {
            is HomeNavKey -> AdsConfig.HOME_ITEM_INTER
            is ExploreNavKey -> AdsConfig.EXPLORE_ITEM_INTER
            is CategoryDetailsNavKey -> AdsConfig.CATEGORY_ITEM_INTER
            is SavedNavKey -> AdsConfig.SAVED_ITEM_INTER
            else -> null
        }
        val key = DetailsNavKey(id.value)
        if (placement == null) pushOnce(key) else afterAd(placement) { backStack.pushOnce(key) }
    }
    // A returning user sees one interstitial between the splash and Home.
    fun leaveSplash(destination: StartDestination) {
        if (destination != StartDestination.Home) {
            backStack.finishSplash(destination)
            return
        }
        scope.launch {
            Ads.awaitReady()
            afterAd(AdsConfig.SPLASH_INTER, everyClick = false) { backStack.finishSplash(destination) }
        }
    }
    val createNav = object : CreateNavigator {
        override fun openTab(tab: AppTab) {
            when (tab) {
                AppTab.Home -> openTab(HomeNavKey)
                AppTab.Explore -> openTab(ExploreNavKey())
                AppTab.Saved -> openTab(SavedNavKey)
                AppTab.Studio -> openTab(MyStudioNavKey)
                AppTab.Create -> Unit
            }
        }
        override fun push(key: NavKey) = pushOnce(key)
        override fun back() = backStack.pop()
        override fun replaceTop(key: NavKey) {
            // Save succeeded and the flow moves on to installing.
            if (key is InstallNavKey && backStack.lastOrNull() is SaveNavKey) {
                afterAd(AdsConfig.SAVE_INTER, everyClick = false) { backStack.replaceTop(key) }
            } else {
                backStack.replaceTop(key)
            }
        }
        override fun finish() {
            if (backStack.lastOrNull() is InstallNavKey) {
                afterAd(AdsConfig.INSTALL_DONE_INTER) { backStack.finishCreate() }
            } else {
                backStack.finishCreate()
            }
        }
        override fun finishThen(key: NavKey) { backStack.finishCreate(); backStack.add(key) }
    }

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.pop() },
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator()),
        transitionSpec = {
            val millis = if (latestReduceMotion) 0 else FADE_MILLIS
            fadeIn(tween(millis)) togetherWith fadeOut(tween(millis))
        },
        entryProvider = entryProvider {
            splashEntry({ latestDestination }, { latestReduceMotion }, ::leaveSplash)
            // Skip and Get Started: persist completion once, then go straight to Home.
            onboardingEntry(reduceMotion) {
                afterAd(AdsConfig.ONBOARDING_INTER, everyClick = false) { if (backStack.finishOnboarding()) onOnboardingFinished() }
            }
            homeEntry(reduceMotion, { seed -> openTab(ExploreNavKey(seed.query, seed.category, seed.material)) }, { openTab(CreateNavKey) }, ::openDetails, { openTab(SavedNavKey) }, { openTab(MyStudioNavKey) }, ::openCategory, { pushOnce(SettingsNavKey) })
            exploreEntry(reduceMotion, { openTab(HomeNavKey) }, { openTab(CreateNavKey) }, ::openDetails, { openTab(SavedNavKey) }, { openTab(MyStudioNavKey) }, { pushOnce(AllCategoriesNavKey) })
            savedEntry(reduceMotion, { openTab(HomeNavKey) }, { openTab(ExploreNavKey()) }, { openTab(CreateNavKey) }, ::openDetails, { openTab(MyStudioNavKey) })
            myStudioEntry(
                reduceMotion,
                MyStudioDestinations(
                    onHome = { openTab(HomeNavKey) },
                    onExplore = { openTab(ExploreNavKey()) },
                    onSaved = { openTab(SavedNavKey) },
                    onCreateTab = { openTab(CreateNavKey) },
                    // The create flow sits on top of Studio and `finish()` drops it again, so Studio is where the user returns.
                    onNewWidget = { pushOnce(CreateCategoryNavKey) },
                    onEdit = { pushOnce(StudioNavKey(it)) },
                    onInstall = { pushOnce(InstallNavKey(it)) },
                    onSimulate = { pushOnce(SimulatorNavKey(it, SimulatorPurpose.Saved)) },
                    onManageInstalled = { pushOnce(InstalledManagerNavKey) },
                    onOpenLibrary = { pushOnce(LibraryNavKey(it)) },
                    // The manager screens sit on top of Studio, so popping returns to it with its state intact.
                    onBack = { backStack.pop() },
                    onSettings = { pushOnce(SettingsNavKey) },
                ),
            )
            categoryEntries(
                reduceMotion,
                CategoryDestinations(
                    onBack = { backStack.pop() },
                    onOpenCategory = { pushOnce(CategoryDetailsNavKey(it)) },
                    onOpenDetails = ::openDetails,
                    // The create flow stacks on this page, so back (and Studio's back) lands on the same category.
                    onCreate = { pushOnce(CreateSizeNavKey(it)) },
                ),
            )
            createEntries(reduceMotion, createNav)
            // Pushed over its origin, so popping returns there.
            settingsEntry(
                reduceMotion,
                { backStack.pop() },
                ::pushOnce,
                { pushOnce(InstalledManagerNavKey) },
                // Weather and Fusion settings are the create flow's own data screens.
                { kind, id -> configKey(kind, id)?.let(::pushOnce) },
            )
        },
    )
    AdLoadingDialog()
}

private const val FADE_MILLIS = 300
