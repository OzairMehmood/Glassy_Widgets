package com.lumina.glasswidgets.app.feature.onboarding.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme

@Composable
private fun OnboardingPreview(page: Int) {
    val pager = rememberPagerState(initialPage = page) { OnboardingPage.entries.size }
    val entrances = remember { List(OnboardingPage.entries.size) { Animatable(1f) } }
    GlassyTheme(darkTheme = true) {
        OnboardingScreen(pager, entrances, CustomizeDemoState(), true, {}, {}, false, {}, {})
    }
}

private const val COMPACT = "spec:width=320dp,height=568dp"
private const val STANDARD = "spec:width=360dp,height=800dp"
private const val STANDARD_TALL = "spec:width=393dp,height=852dp"
private const val LARGE = "spec:width=430dp,height=932dp"
private const val EXPANDED = "spec:width=900dp,height=600dp"
private const val LANDSCAPE = "spec:width=800dp,height=360dp"

@Preview(name = "Discover compact", device = COMPACT) @Composable private fun DiscoverCompact() = OnboardingPreview(0)
@Preview(name = "Discover 360x800", device = STANDARD) @Composable private fun DiscoverStandard() = OnboardingPreview(0)
@Preview(name = "Discover 393x852", device = STANDARD_TALL) @Composable private fun DiscoverStandardTall() = OnboardingPreview(0)
@Preview(name = "Discover large", device = LARGE) @Composable private fun DiscoverLarge() = OnboardingPreview(0)
@Preview(name = "Discover expanded", device = EXPANDED) @Composable private fun DiscoverExpanded() = OnboardingPreview(0)
@Preview(name = "Customize compact", device = COMPACT) @Composable private fun CustomizeCompact() = OnboardingPreview(1)
@Preview(name = "Customize 360x800", device = STANDARD) @Composable private fun CustomizeStandard() = OnboardingPreview(1)
@Preview(name = "Customize large", device = LARGE) @Composable private fun CustomizeLarge() = OnboardingPreview(1)
@Preview(name = "Customize expanded", device = EXPANDED) @Composable private fun CustomizeExpanded() = OnboardingPreview(1)
@Preview(name = "Transform compact", device = COMPACT) @Composable private fun TransformCompact() = OnboardingPreview(2)
@Preview(name = "Transform 360x800", device = STANDARD) @Composable private fun TransformStandard() = OnboardingPreview(2)
@Preview(name = "Transform large", device = LARGE) @Composable private fun TransformLarge() = OnboardingPreview(2)
@Preview(name = "Transform expanded", device = EXPANDED) @Composable private fun TransformExpanded() = OnboardingPreview(2)
@Preview(name = "Transform landscape", device = LANDSCAPE) @Composable private fun TransformLandscape() = OnboardingPreview(2)
@Preview(name = "Font 2.0 compact", device = COMPACT, fontScale = 2f) @Composable private fun FontScale2() = OnboardingPreview(0)
@Preview(name = "Font 1.3 standard", device = STANDARD, fontScale = 1.3f) @Composable private fun FontScale13() = OnboardingPreview(1)
