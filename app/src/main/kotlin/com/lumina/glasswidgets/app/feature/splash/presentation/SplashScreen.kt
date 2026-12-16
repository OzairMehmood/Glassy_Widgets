package com.lumina.glasswidgets.app.feature.splash.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.brand.GlassyBrandLogo
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

private val LogoSize = 150.dp
private val LogoToWordmark = 28.dp
private val WordmarkToTagline = 8.dp
private const val MAX_FONT_SCALE = 1.1f

/** Stateless splash: the logo sits at the screen centre; wordmark and tagline hang below it. */
@Composable
internal fun SplashScreen(timeline: SplashTimeline, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize()) {
        SplashBackground(ambient = timeline::ambient)
        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
            // Equal-weight halves keep the logo exactly centred, matching the system splash icon.
            Spacer(Modifier.weight(1f))
            GlassyBrandLogo(size = LogoSize, progress = timeline.logo)
            // Brand text should not balloon with the font scale; cap it.
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(density.density, density.fontScale.coerceAtMost(MAX_FONT_SCALE)),
            ) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(top = LogoToWordmark)
                        .semantics(mergeDescendants = true) {},
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(WordmarkToTagline),
                ) {
                    Wordmark(Modifier.rise(timeline::wordmark))
                    Text(
                        text = stringResource(R.string.brand_subtitle),
                        modifier = Modifier.rise(timeline::wordmark),
                        color = GlassyPalette.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = stringResource(R.string.splash_tagline),
                        modifier = Modifier.graphicsLayer { alpha = timeline.tagline() },
                        color = GlassyPalette.TextSecondary,
                        fontSize = 14.sp,
                        letterSpacing = 0.2.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

@Composable
private fun Wordmark(modifier: Modifier) {
    Text(
        text = buildAnnotatedString {
            append(stringResource(R.string.brand_wordmark))
            withStyle(SpanStyle(color = GlassyPalette.IceMint)) { append(".") }
        },
        modifier = modifier,
        color = GlassyPalette.TextPrimary,
        fontSize = 36.sp,
        fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.SansSerif,
        letterSpacing = (-0.03).em,
        maxLines = 1,
        softWrap = false,
    )
}

/** Fade in while rising a few dp into place. */
private fun Modifier.rise(progress: () -> Float): Modifier = graphicsLayer {
    val p = progress()
    alpha = p
    translationY = (1f - p) * 12.dp.toPx()
}

@Preview(widthDp = 360, heightDp = 800)
@Composable
private fun SplashScreenPreview() {
    val timeline = remember { SplashTimeline() }
    LaunchedEffect(timeline) { timeline.finish() }
    SplashScreen(timeline)
}
