package com.lumina.glasswidgets.app.feature.onboarding.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import com.lumina.glasswidgets.app.core.ads.AdNative
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.launch

private const val ENTRANCE_MILLIS = 800
private val PAGE_COUNT = OnboardingPage.entries.size

/**
 * Hosts the three-page introduction. State is local: the pager position and the Customize
 * demo survive configuration change; [onFinished] (Skip or Get Started) is where completion is persisted.
 */
@Composable
internal fun OnboardingRoute(
    reduceMotion: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val pagerState = rememberPagerState { PAGE_COUNT }
    val scope = rememberCoroutineScope()
    var demo by rememberSaveable(stateSaver = CustomizeDemoState.Saver) { mutableStateOf(CustomizeDemoState()) }
    var sliderDragging by remember { mutableStateOf(false) }
    var finished by rememberSaveable { mutableStateOf(false) }
    val entrances = remember { List(PAGE_COUNT) { Animatable(if (reduceMotion) 1f else 0f) } }

    // Play each page's entrance once, the first time it becomes current.
    LaunchedEffect(pagerState.currentPage) {
        val entrance = entrances[pagerState.currentPage]
        if (entrance.value < 1f) entrance.animateTo(1f, tween(ENTRANCE_MILLIS, easing = LinearEasing))
    }

    val finish = { if (!finished) { finished = true; onFinished() } }
    val onNext = {
        // Ignore taps while a page change is animating: Next always advances exactly one page.
        if (!pagerState.isScrollInProgress) {
            if (pagerState.currentPage == PAGE_COUNT - 1) finish()
            else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
        }
    }
    BackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
    }

    // Onboarding is always dark: light bar icons regardless of the app theme; restore on exit.
    val appIsDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val activity = LocalActivity.current as? ComponentActivity
    DisposableEffect(activity) {
        activity?.enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        onDispose {
            activity?.enableEdgeToEdge(
                statusBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { appIsDark },
                navigationBarStyle = SystemBarStyle.auto(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT) { appIsDark },
            )
        }
    }

    val bottom = WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom)
    // Under 800dp the ad drops its media; under 600dp (landscape) there is no room for any ad.
    val screenHeight = LocalConfiguration.current.screenHeightDp
    Column(modifier.fillMaxSize().background(GlassyPalette.Background)) {
    OnboardingScreen(
        pagerState = pagerState,
        entrances = entrances,
        demo = demo,
        reduceMotion = reduceMotion,
        onDemoChange = { demo = it },
        onSliderDragging = { sliderDragging = it },
        sliderDragging = sliderDragging,
        onSkip = finish,
        onNext = onNext,
        // The ad slot below owns the bottom inset.
        modifier = Modifier.weight(1f).consumeWindowInsets(bottom),
    )
        Box(Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))) {
            // Onboarding is always dark, so the card must be too.
            if (screenHeight >= 600) GlassyTheme(darkTheme = true) {
                AdNative(AdsConfig.ONBOARDING_NATIVE, Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp), small = screenHeight < 800)
            }
        }
    }
}
