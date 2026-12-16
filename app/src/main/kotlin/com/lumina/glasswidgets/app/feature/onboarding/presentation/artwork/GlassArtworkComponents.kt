package com.lumina.glasswidgets.app.feature.onboarding.presentation.artwork

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.lumina.glasswidgets.app.core.designsystem.brand.sparklePath
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

internal const val ART_WIDTH = 320f
internal const val ART_HEIGHT = 340f

/** Maps normalised design units (320 x 340) to dp / sp at the current uniform scale. */
@Stable
internal class ArtScope(private val unit: Dp, private val density: Density) {
    fun u(v: Float): Dp = unit * v

    /** Text size that follows the artwork scale and ignores the system font scale (decorative text). */
    fun sp(v: Float): TextUnit = with(density) { (unit * v).toSp() }
}

/**
 * Lays out artwork on a design canvas scaled uniformly to fit the available space, so the
 * internal aspect ratio never changes. [decorative] hides it from accessibility services.
 */
@Composable
internal fun ArtworkCanvas(
    modifier: Modifier = Modifier,
    decorative: Boolean = true,
    designHeight: Float = ART_HEIGHT,
    content: @Composable BoxScope.(ArtScope) -> Unit,
) {
    val density = LocalDensity.current
    BoxWithConstraints(
        if (decorative) modifier.clearAndSetSemantics {} else modifier,
        contentAlignment = Alignment.Center,
    ) {
        val scale = minOf(maxWidth.value / ART_WIDTH, maxHeight.value / designHeight)
        val scope = remember(scale, density) { ArtScope(scale.dp, density) }
        Box(Modifier.size(scope.u(ART_WIDTH), scope.u(designHeight))) { content(scope) }
    }
}

/** Fraction of [progress] that falls inside [start]..[end], eased. */
internal fun stage(progress: Float, start: Float, end: Float): Float =
    FastOutSlowInEasing.transform(((progress - start) / (end - start)).coerceIn(0f, 1f))

/** Fade / rise / scale-in over the [start]..[end] slice of [progress]; reads state only at draw time. */
internal fun Modifier.entrance(
    progress: () -> Float,
    start: Float = 0f,
    end: Float = 1f,
    riseDp: Float = 0f,
    fromScale: Float = 1f,
): Modifier = graphicsLayer {
    val t = stage(progress(), start, end)
    alpha = t
    translationY = (1f - t) * riseDp * density
    scaleX = lerp(fromScale, 1f, t)
    scaleY = scaleX
}

/** Glass surface from gradients, alpha and a hairline border; no blur. */
internal fun Modifier.glass(
    corner: Dp,
    tint: Color,
    fillAlpha: Float,
    borderAlpha: Float = 0.55f,
    edge: Color = GlassyPalette.IceMint,
): Modifier = drawWithCache {
    val radius = CornerRadius(corner.toPx())
    val end = Offset(size.width, size.height)
    val fill = Brush.linearGradient(
        listOf(tint.copy(alpha = (fillAlpha * 1.3f).coerceAtMost(1f)), tint.copy(alpha = fillAlpha * 0.6f)),
        end = end,
    )
    val sheen = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.2f), Color.Transparent),
        endY = size.height * 0.45f,
    )
    val border = Brush.linearGradient(
        listOf(GlassyPalette.AuroraBlue.copy(alpha = borderAlpha), Color.White.copy(alpha = 0.12f), edge.copy(alpha = borderAlpha)),
        end = end,
    )
    onDrawBehind {
        drawRoundRect(fill, cornerRadius = radius)
        drawRoundRect(sheen, cornerRadius = radius)
        drawRoundRect(border, cornerRadius = radius, style = Stroke(1.dp.toPx()))
    }
}

/**
 * A rotated glass card at design position ([x], [y]) sized [w] x [h]. [enter] animates it in;
 * rotation pivots on the card centre.
 */
@Composable
internal fun ArtScope.GlassCard(
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    rotation: Float,
    corner: Float,
    tint: Color,
    fillAlpha: Float,
    modifier: Modifier = Modifier,
    borderAlpha: Float = 0.55f,
    enter: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit = {},
) {
    Box(
        modifier
            .offset(u(x), u(y))
            .then(enter)
            .graphicsLayer { rotationZ = rotation }
            .size(u(w), u(h))
            .glass(u(corner), tint, fillAlpha, borderAlpha),
        content = content,
    )
}

/** Soft radial light behind artwork, centred in the design canvas. */
@Composable
internal fun ArtHalo(color: Color, modifier: Modifier = Modifier, alpha: Float = 0.28f) {
    Box(
        modifier.drawWithCache {
            val brush = Brush.radialGradient(
                listOf(color.copy(alpha = alpha), Color.Transparent),
                center = Offset(size.width / 2f, size.height / 2f),
                radius = size.minDimension * 0.62f,
            )
            onDrawBehind { drawRect(brush) }
        },
    )
}

/** Small four-point crystal sparkle. */
@Composable
internal fun Sparkle(size: Dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size)) {
        val path = sparklePath(Offset(this.size.width / 2f, this.size.height / 2f), this.size.minDimension / 2f)
        drawPath(path, Brush.linearGradient(listOf(Color.White, GlassyPalette.IceMint)))
    }
}
