package com.lumina.glasswidgets.app.feature.onboarding.presentation

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.animation.core.Animatable
import com.lumina.glasswidgets.app.feature.onboarding.presentation.artwork.CustomizeArtwork
import com.lumina.glasswidgets.app.feature.onboarding.presentation.artwork.DiscoverArtwork
import com.lumina.glasswidgets.app.feature.onboarding.presentation.artwork.TransformArtwork
import com.lumina.glasswidgets.app.feature.onboarding.presentation.components.OnboardingScreenLayout

/** Stateless: wires each page to its artwork. [entrances] holds one 0..1 entrance progress per page. */
@Composable
internal fun OnboardingScreen(
    pagerState: PagerState,
    entrances: List<Animatable<Float, *>>,
    demo: CustomizeDemoState,
    reduceMotion: Boolean,
    onDemoChange: (CustomizeDemoState) -> Unit,
    onSliderDragging: (Boolean) -> Unit,
    sliderDragging: Boolean,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OnboardingScreenLayout(
        pagerState = pagerState,
        userScrollEnabled = !sliderDragging,
        reduceMotion = reduceMotion,
        onSkip = onSkip,
        onNext = onNext,
        modifier = modifier,
    ) { page, artModifier ->
        val entrance = { entrances[page.ordinal].value }
        when (page) {
            OnboardingPage.Discover -> DiscoverArtwork(entrance, artModifier)
            OnboardingPage.Customize -> CustomizeArtwork(demo, onDemoChange, onSliderDragging, entrance, reduceMotion, artModifier)
            OnboardingPage.Transform -> TransformArtwork(entrance, artModifier)
        }
    }
}
