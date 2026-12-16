package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import kotlin.math.cos
import kotlin.math.sin

/** Decorative workspace art: two tilted rear glass tiles, a front tile with a clock, one sparkle. No external images. */
@Composable
internal fun StudioArt(size: Dp = 132.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clearAndSetSemantics {}) {
        val s = this.size.minDimension
        tile(Offset(s * 0.05f, s * 0.20f), s * 0.52f, -12f, GlassyPalette.CrystalLavender)
        tile(Offset(s * 0.40f, s * 0.04f), s * 0.52f, 10f, GlassyPalette.AuroraBlue)
        tile(Offset(s * 0.20f, s * 0.38f), s * 0.60f, 0f, GlassyPalette.IceMint, front = true)
        sparkle(Offset(s * 0.88f, s * 0.62f), s * 0.09f)
    }
}

private fun DrawScope.tile(topLeft: Offset, side: Float, degrees: Float, tint: Color, front: Boolean = false) {
    val corner = CornerRadius(side * 0.22f)
    rotate(degrees, pivot = topLeft + Offset(side / 2, side / 2)) {
        drawRoundRect(
            Brush.linearGradient(listOf(tint.copy(alpha = if (front) 0.42f else 0.26f), Color.White.copy(alpha = 0.06f)), topLeft, topLeft + Offset(side, side)),
            topLeft, Size(side, side), corner,
        )
        drawRoundRect(
            Brush.linearGradient(listOf(Color.White.copy(alpha = 0.55f), tint.copy(alpha = 0.25f)), topLeft, topLeft + Offset(side, side)),
            topLeft, Size(side, side), corner, style = Stroke(1.dp.toPx()),
        )
        if (front) {
            val c = topLeft + Offset(side / 2, side / 2)
            val r = side * 0.30f
            drawCircle(Color.White.copy(alpha = 0.85f), r, c, style = Stroke(2.dp.toPx()))
            fun hand(angleDeg: Double, len: Float, w: Float, color: Color) {
                val a = Math.toRadians(angleDeg - 90.0)
                drawLine(color, c, c + Offset((cos(a) * len).toFloat(), (sin(a) * len).toFloat()), w, StrokeCap.Round)
            }
            hand(300.0, r * 0.55f, 2.5.dp.toPx(), Color.White)
            hand(60.0, r * 0.82f, 2.dp.toPx(), GlassyPalette.IceMint)
            drawCircle(GlassyPalette.CrystalLavender, 2.5.dp.toPx(), c)
        }
    }
}

private fun DrawScope.sparkle(c: Offset, r: Float) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); quadraticTo(c.x, c.y, c.x + r, c.y); quadraticTo(c.x, c.y, c.x, c.y + r)
        quadraticTo(c.x, c.y, c.x - r, c.y); quadraticTo(c.x, c.y, c.x, c.y - r); close()
    }
    drawPath(p, Color.White.copy(alpha = 0.9f))
}
