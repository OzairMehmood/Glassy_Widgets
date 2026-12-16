package com.lumina.glasswidgets.app.core.designsystem.brand

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** Per-layer entrance state, each value 0..1. Read lazily so animating never recomposes. */
class GlassyLogoProgress(
    val rear: () -> Float = { 1f },
    val front: () -> Float = { 1f },
    val reflection: () -> Float = { 1f },
)

private const val BASE_ROTATION = -13f
private const val TILE_FRACTION = 0.56f
private const val TILE_OFFSET_FRACTION = 0.11f
private const val CORNER_FRACTION = 0.22f

/**
 * Original Glassy mark: two overlapping translucent glass tiles with a four-point
 * crystal sparkle on the front tile. Drawn with Canvas only. Each tile is its own
 * layer so it can animate independently; with default [progress] it is fully assembled.
 *
 * Keep the geometry in sync with `res/drawable/ic_splash_logo.xml` (system splash).
 *
 * @param contentDescription null marks the logo decorative.
 */
@Composable
fun GlassyBrandLogo(
    modifier: Modifier = Modifier,
    size: Dp = 150.dp,
    progress: GlassyLogoProgress = GlassyLogoProgress(),
    contentDescription: String? = null,
) {
    val semanticsModifier = if (contentDescription != null) {
        Modifier.semantics { this.contentDescription = contentDescription }
    } else {
        Modifier.clearAndSetSemantics {}
    }
    Box(modifier.size(size).then(semanticsModifier)) {
        TileLayer(progress.rear, direction = -1f, front = false)
        TileLayer(progress.front, direction = 1f, front = true, reflection = progress.reflection)
    }
}

@Composable
private fun TileLayer(
    progress: () -> Float,
    direction: Float,
    front: Boolean,
    reflection: () -> Float = { 0f },
) {
    Canvas(
        Modifier
            .fillMaxSize()
            .graphicsLayer {
                val p = progress()
                val remaining = 1f - p
                // Rear enters from upper-left, front from lower-right.
                translationX = direction * size.width * 0.16f * remaining
                translationY = direction * size.height * 0.16f * remaining
                alpha = p
                scaleX = lerp(0.9f, 1f, p)
                scaleY = scaleX
                rotationZ = BASE_ROTATION + direction * 9f * remaining
            }
            .drawWithCache {
                val side = size.width * TILE_FRACTION
                val corner = side * CORNER_FRACTION
                val shift = size.width * TILE_OFFSET_FRACTION * direction
                val topLeft = Offset((size.width - side) / 2f + shift, (size.height - side) / 2f + shift)
                val tile = Path().apply {
                    addRoundRect(RoundRect(topLeft.x, topLeft.y, topLeft.x + side, topLeft.y + side, CornerRadius(corner)))
                }
                val fillAlpha = if (front) 0.62f else 0.30f
                val fill = Brush.linearGradient(
                    GlassyPalette.SignatureGradient.map { it.copy(alpha = fillAlpha) },
                    start = topLeft,
                    end = topLeft + Offset(side, side),
                )
                val sheen = Brush.linearGradient(
                    listOf(Color.White.copy(alpha = if (front) 0.28f else 0.16f), Color.Transparent),
                    start = topLeft,
                    end = topLeft + Offset(side * 0.7f, side * 0.7f),
                )
                val border = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.8f),
                        GlassyPalette.IceMint.copy(alpha = 0.35f),
                        Color.White.copy(alpha = 0.15f),
                    ),
                    start = topLeft,
                    end = topLeft + Offset(side, side),
                )
                val sparkle = if (front) sparklePath(topLeft + Offset(side * 0.5f, side * 0.5f), side * 0.2f) else null
                val sparkleBrush = Brush.linearGradient(listOf(Color.White, GlassyPalette.IceMint))
                onDrawBehind {
                    drawPath(tile, fill)
                    drawPath(tile, sheen)
                    if (front) drawReflection(tile, topLeft, side, reflection())
                    drawPath(tile, border, style = Stroke(1.2.dp.toPx()))
                    sparkle?.let { drawPath(it, sparkleBrush) }
                }
            },
    ) {}
}

/** Diagonal light band sweeping across the tile, clipped to its shape. */
private fun DrawScope.drawReflection(tile: Path, topLeft: Offset, side: Float, t: Float) {
    if (t <= 0f || t >= 1f) return
    val band = side * 0.5f
    val start = lerp(-band, side, t)
    clipPath(tile) {
        translate(topLeft.x, topLeft.y) {
            drawRect(
                Brush.linearGradient(
                    0f to Color.Transparent,
                    0.5f to Color.White.copy(alpha = 0.4f),
                    1f to Color.Transparent,
                    start = Offset(start, start),
                    end = Offset(start + band, start + band),
                ),
                size = Size(side, side),
            )
        }
    }
}

/** Four-point star with concave edges, centred on [c] with outer radius [r]. */
internal fun sparklePath(c: Offset, r: Float): Path = Path().apply {
    val k = r * 0.08f
    moveTo(c.x, c.y - r)
    quadraticTo(c.x + k, c.y - k, c.x + r, c.y)
    quadraticTo(c.x + k, c.y + k, c.x, c.y + r)
    quadraticTo(c.x - k, c.y + k, c.x - r, c.y)
    quadraticTo(c.x - k, c.y - k, c.x, c.y - r)
    close()
}
