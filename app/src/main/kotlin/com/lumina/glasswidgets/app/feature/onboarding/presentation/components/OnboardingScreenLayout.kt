package com.lumina.glasswidgets.app.feature.onboarding.presentation.components

import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.feature.onboarding.presentation.OnboardingPage

private val WideBreakpoint = 560.dp
private val MaxArtWidth = 360.dp
private val MaxTextWidth = 420.dp
private val ArtDesignHeight = 240.dp

/**
 * Shared chrome for all pages: dark background, header, pager, indicator and primary action.
 * Compact windows put art and text in each pager page; wide windows put art on the left
 * and text, indicator and button on the right. Overflowing content scrolls.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun OnboardingScreenLayout(
    pagerState: PagerState,
    userScrollEnabled: Boolean,
    reduceMotion: Boolean,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
    art: @Composable (page: OnboardingPage, modifier: Modifier) -> Unit,
) {
    Box(
        modifier
            .fillMaxSize()
            .background(GlassyPalette.Background)
            .drawBehind {
                // Soft illumination behind the artwork; text and controls stay on clean dark.
                fun glow(color: Color, centre: Offset, radius: Float, alpha: Float) = drawRect(
                    Brush.radialGradient(listOf(color.copy(alpha = alpha), Color.Transparent), centre, radius),
                )
                glow(GlassyPalette.AuroraBlue, Offset(size.width * 0.5f, size.height * 0.3f), size.maxDimension * 0.5f, 0.16f)
                glow(GlassyPalette.CrystalLavender, Offset(size.width, size.height * 0.2f), size.maxDimension * 0.3f, 0.09f)
                glow(GlassyPalette.IceMint, Offset(0f, size.height * 0.4f), size.maxDimension * 0.28f, 0.06f)
            },
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            val wide = maxWidth >= WideBreakpoint
            val hPad = if (maxWidth < 360.dp) 16.dp else 24.dp
            val page = OnboardingPage.entries[pagerState.currentPage]
            val controls: @Composable (Modifier) -> Unit = { m ->
                Column(m, horizontalAlignment = Alignment.CenterHorizontally) {
                    OnboardingPageIndicator(pagerState.currentPage, OnboardingPage.entries.size, reduceMotion)
                    Spacer(Modifier.height(20.dp))
                    OnboardingPrimaryButton(stringResource(page.action), onNext, Modifier.widthIn(max = MaxTextWidth))
                }
            }
            Column(Modifier.fillMaxSize()) {
                OnboardingHeader(onSkip, Modifier.padding(horizontal = hPad))
                if (wide) {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        HorizontalPager(
                            pagerState,
                            Modifier.weight(1f).fillMaxHeight(),
                            userScrollEnabled = userScrollEnabled,
                        ) { index ->
                            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                                art(OnboardingPage.entries[index], Modifier.widthIn(max = MaxArtWidth).fillMaxSize())
                            }
                        }
                        Column(
                            Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Crossfade(page, label = "pageText") { OnboardingPageText(it, Modifier.widthIn(max = MaxTextWidth)) }
                            Spacer(Modifier.height(28.dp))
                            controls(Modifier.fillMaxWidth())
                        }
                    }
                } else {
                    HorizontalPager(
                        pagerState,
                        Modifier.weight(1f).fillMaxWidth(),
                        userScrollEnabled = userScrollEnabled,
                    ) { index -> CompactPage(OnboardingPage.entries[index], hPad, art) }
                    controls(Modifier.fillMaxWidth().padding(horizontal = hPad).padding(top = 8.dp, bottom = 16.dp))
                }
            }
        }
    }
}

/** Artwork gets a share of the height (less when the font is large); the rest scrolls. */
@Composable
private fun CompactPage(
    page: OnboardingPage,
    hPad: androidx.compose.ui.unit.Dp,
    art: @Composable (OnboardingPage, Modifier) -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val fraction = if (LocalDensity.current.fontScale > 1.3f) 0.32f else 0.48f
        // An ad can leave little height: the art gives way first, and the heading shrinks, so no text is cut.
        val tight = maxHeight < 400.dp
        val textRoom = if (tight) 190.dp else 210.dp
        val artHeight = minOf(maxHeight * fraction, maxHeight - textRoom).coerceIn(90.dp, 440.dp)
        Column(
            Modifier.fillMaxWidth().heightIn(min = maxHeight).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.fillMaxWidth().height(artHeight), contentAlignment = Alignment.Center) {
                // The artwork overlaps itself below its design height, so it is laid out there and scaled down.
                val scale = (artHeight / ArtDesignHeight).coerceAtMost(1f)
                art(
                    page,
                    Modifier.widthIn(max = MaxArtWidth).fillMaxWidth()
                        .requiredHeight(maxOf(artHeight, ArtDesignHeight))
                        .graphicsLayer { scaleX = scale; scaleY = scale },
                )
            }
            Spacer(Modifier.height(if (tight) 8.dp else 16.dp))
            OnboardingPageText(page, Modifier.widthIn(max = MaxTextWidth).padding(horizontal = hPad + 4.dp), tight)
        }
    }
}

@Composable
internal fun OnboardingPageText(page: OnboardingPage, modifier: Modifier = Modifier, tight: Boolean = false) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            stringResource(page.eyebrow),
            color = GlassyPalette.AuroraBlue,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 2.sp,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(page.heading),
            Modifier.semantics { heading() },
            color = GlassyPalette.TextPrimary,
            fontSize = if (tight) 23.sp else 31.sp,
            lineHeight = if (tight) 29.sp else 38.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(if (tight) 8.dp else 12.dp))
        Text(
            stringResource(page.description),
            color = GlassyPalette.TextSecondary,
            fontSize = if (tight) 13.sp else 15.sp,
            lineHeight = if (tight) 19.sp else 22.sp,
            textAlign = TextAlign.Center,
        )
    }
}
