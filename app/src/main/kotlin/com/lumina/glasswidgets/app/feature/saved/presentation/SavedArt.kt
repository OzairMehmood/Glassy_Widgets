package com.lumina.glasswidgets.app.feature.saved.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors

/**
 * Original decorative art: two overlapping translucent glass tiles with opposing tilt and a heart in
 * front. [filled] is the luminous favourites heart; otherwise an outline heart with a few sparkles
 * (empty collection). Static: nothing animates, and it is hidden from accessibility by the caller.
 */
@Composable
internal fun CollectionArt(filled: Boolean, size: Dp, modifier: Modifier = Modifier) {
    val c = homeColors()
    Box(modifier.size(size)) {
        Canvas(Modifier.size(size)) {
            val s = this.size.minDimension
            tile(Offset(s * 0.06f, s * 0.14f), s * 0.52f, -9f, c.blue)
            tile(Offset(s * 0.38f, s * 0.30f), s * 0.52f, 8f, c.lavender)
            val heartSize = s * 0.46f
            val origin = Offset(s * 0.30f, s * 0.32f)
            val path = heartPath(heartSize).apply { translate(origin) }
            if (filled) {
                drawCircle(Brush.radialGradient(listOf(c.accent.copy(alpha = 0.45f), Color.Transparent), origin + Offset(heartSize / 2, heartSize / 2), heartSize), radius = heartSize)
                drawPath(path, Brush.linearGradient(listOf(c.accent, c.blue), origin, origin + Offset(heartSize, heartSize)))
            } else {
                drawPath(path, c.accent, style = Stroke(width = s * 0.035f))
                sparkle(Offset(s * 0.86f, s * 0.14f), s * 0.07f, c.accent)
                sparkle(Offset(s * 0.12f, s * 0.80f), s * 0.05f, c.lavender)
                sparkle(Offset(s * 0.90f, s * 0.78f), s * 0.04f, c.blue)
            }
        }
    }
}

private fun DrawScope.tile(topLeft: Offset, side: Float, degrees: Float, edge: Color) {
    rotate(degrees, topLeft + Offset(side / 2, side / 2)) {
        val r = CornerRadius(side * 0.2f)
        drawRoundRect(Brush.linearGradient(listOf(edge.copy(alpha = 0.30f), edge.copy(alpha = 0.08f)), topLeft, topLeft + Offset(side, side)), topLeft, Size(side, side), r)
        drawRoundRect(edge.copy(alpha = 0.55f), topLeft, Size(side, side), r, style = Stroke(width = side * 0.025f))
    }
}

private fun DrawScope.sparkle(center: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(center.x, center.y - r); lineTo(center.x + r * 0.28f, center.y - r * 0.28f)
        lineTo(center.x + r, center.y); lineTo(center.x + r * 0.28f, center.y + r * 0.28f)
        lineTo(center.x, center.y + r); lineTo(center.x - r * 0.28f, center.y + r * 0.28f)
        lineTo(center.x - r, center.y); lineTo(center.x - r * 0.28f, center.y - r * 0.28f); close()
    }
    drawPath(p, color.copy(alpha = 0.85f))
}

private fun heartPath(s: Float) = Path().apply {
    moveTo(s * 0.5f, s * 0.92f)
    cubicTo(s * 0.10f, s * 0.62f, s * 0.0f, s * 0.35f, s * 0.12f, s * 0.20f)
    cubicTo(s * 0.24f, s * 0.04f, s * 0.44f, s * 0.08f, s * 0.5f, s * 0.26f)
    cubicTo(s * 0.56f, s * 0.08f, s * 0.76f, s * 0.04f, s * 0.88f, s * 0.20f)
    cubicTo(s * 1.0f, s * 0.35f, s * 0.90f, s * 0.62f, s * 0.5f, s * 0.92f)
    close()
}
