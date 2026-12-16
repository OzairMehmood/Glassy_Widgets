package com.lumina.glasswidgets.app.feature.onboarding.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** Active page is a 24 x 7dp pill, others 7dp dots; width and colour animate. */
@Composable
internal fun OnboardingPageIndicator(current: Int, count: Int, reduceMotion: Boolean, modifier: Modifier = Modifier) {
    val description = stringResource(R.string.onboarding_page_indicator, current + 1, count)
    Row(
        modifier.semantics { contentDescription = description },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val active = index == current
            val spec = if (reduceMotion) snap<Dp>() else tween<Dp>(250)
            val width by animateDpAsState(if (active) 24.dp else 7.dp, spec, label = "dotWidth")
            val color by animateColorAsState(
                if (active) GlassyPalette.IceMint else GlassyPalette.TextMuted.copy(alpha = 0.5f),
                if (reduceMotion) snap<Color>() else tween<Color>(250),
                label = "dotColor",
            )
            Box(
                Modifier.width(width).height(7.dp).background(color, CircleShape).clearAndSetSemantics {},
            )
        }
    }
}
