package com.lumina.glasswidgets.app.core.designsystem.glass

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size

/** Original line icons on a 24-unit grid, drawn with Canvas (no icon-library dependency). */
internal enum class Glyph {
    Search, Filter, Close, Settings, Heart, HeartFilled, Home, Explore, Plus, Saved, Studio,
    Clock, Cloud, Battery, Calendar, Music, Photo, Notes, More, Arrow, Refresh, Check,
    Palette, Globe, Shield, Help, Lock, Info,
}

/** Decorative by default: the parent control carries the accessible name. */
@Composable
internal fun GlyphIcon(glyph: Glyph, tint: Color, modifier: Modifier = Modifier, size: Dp = 24.dp) {
    Canvas(modifier.size(size).clearAndSetSemantics {}) { drawGlyph(glyph, tint, this.size.minDimension / 24f) }
}

private fun DrawScope.drawGlyph(glyph: Glyph, c: Color, k: Float) {
    val w = 1.9f * k
    val st = Stroke(w, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun o(x: Float, y: Float) = Offset(x * k, y * k)
    fun line(x1: Float, y1: Float, x2: Float, y2: Float) = drawLine(c, o(x1, y1), o(x2, y2), w, StrokeCap.Round)
    fun path(block: Path.() -> Unit) = Path().apply(block)
    fun Path.m(x: Float, y: Float) = moveTo(x * k, y * k)
    fun Path.l(x: Float, y: Float) = lineTo(x * k, y * k)
    fun Path.cu(a: Float, b: Float, c2: Float, d: Float, e: Float, f: Float) = cubicTo(a * k, b * k, c2 * k, d * k, e * k, f * k)
    when (glyph) {
        Glyph.Search -> { drawCircle(c, 6.5f * k, o(10.5f, 10.5f), style = st); line(15.5f, 15.5f, 20f, 20f) }
        Glyph.Filter -> {
            line(4f, 7f, 20f, 7f); line(7f, 12f, 17f, 12f); line(10f, 17f, 14f, 17f)
        }
        Glyph.Close -> { line(6f, 6f, 18f, 18f); line(18f, 6f, 6f, 18f) }
        Glyph.Settings -> {
            drawCircle(c, 3.2f * k, o(12f, 12f), style = st)
            for (i in 0 until 8) {
                val a = Math.toRadians(i * 45.0)
                val dx = kotlin.math.cos(a).toFloat(); val dy = kotlin.math.sin(a).toFloat()
                line(12f + dx * 6.6f, 12f + dy * 6.6f, 12f + dx * 9f, 12f + dy * 9f)
            }
            drawCircle(c, 6.6f * k, o(12f, 12f), style = st)
        }
        Glyph.Heart, Glyph.HeartFilled -> {
            val p = path { m(12f, 20f); cu(5f, 15f, 3f, 11f, 3f, 8.4f); cu(3f, 5.8f, 5f, 4f, 7.2f, 4f); cu(9.2f, 4f, 11f, 5.2f, 12f, 7f); cu(13f, 5.2f, 14.8f, 4f, 16.8f, 4f); cu(19f, 4f, 21f, 5.8f, 21f, 8.4f); cu(21f, 11f, 19f, 15f, 12f, 20f); close() }
            if (glyph == Glyph.HeartFilled) drawPath(p, c) else drawPath(p, c, style = st)
        }
        Glyph.Home -> {
            drawPath(path { m(4f, 11f); l(12f, 4f); l(20f, 11f) }, c, style = st)
            drawPath(path { m(6f, 10f); l(6f, 20f); l(18f, 20f); l(18f, 10f) }, c, style = st)
            line(10f, 20f, 10f, 14.5f); line(14f, 20f, 14f, 14.5f); line(10f, 14.5f, 14f, 14.5f)
        }
        Glyph.Explore -> {
            drawCircle(c, 9f * k, o(12f, 12f), style = st)
            drawPath(path { m(15.5f, 8.5f); l(13.5f, 13.5f); l(8.5f, 15.5f); l(10.5f, 10.5f); close() }, c, style = st)
        }
        Glyph.Plus -> { line(12f, 5f, 12f, 19f); line(5f, 12f, 19f, 12f) }
        Glyph.Saved -> drawPath(path { m(7f, 4f); l(17f, 4f); l(17f, 20f); l(12f, 16f); l(7f, 20f); close() }, c, style = st)
        Glyph.Studio -> {
            line(4f, 7f, 20f, 7f); line(4f, 17f, 20f, 17f)
            drawCircle(c, 2.4f * k, o(9f, 7f), style = st); drawCircle(c, 2.4f * k, o(15f, 17f), style = st)
        }
        Glyph.Clock -> { drawCircle(c, 8.5f * k, o(12f, 12f), style = st); line(12f, 7f, 12f, 12f); line(12f, 12f, 15.5f, 14f) }
        Glyph.Cloud -> drawPath(path { m(7f, 18f); cu(4f, 18f, 3f, 14.5f, 5.5f, 13f); cu(5f, 9f, 9.5f, 7.5f, 11.5f, 10f); cu(14f, 7.5f, 19f, 9f, 18.2f, 13.5f); cu(21f, 14f, 21f, 18f, 17.5f, 18f); close() }, c, style = st)
        Glyph.Battery -> {
            drawRoundRect(c, o(3f, 7.5f), Size(16f * k, 9f * k), CornerRadius(2.4f * k), st)
            line(21.5f, 10.5f, 21.5f, 13.5f); line(7f, 10.8f, 7f, 13.2f); line(10.5f, 10.8f, 10.5f, 13.2f)
        }
        Glyph.Calendar -> {
            drawRoundRect(c, o(4f, 5.5f), Size(16f * k, 14.5f * k), CornerRadius(3f * k), st)
            line(4f, 10f, 20f, 10f); line(8.5f, 3.5f, 8.5f, 7f); line(15.5f, 3.5f, 15.5f, 7f)
        }
        Glyph.Music -> {
            drawCircle(c, 2.8f * k, o(8f, 17.5f), style = st)
            drawPath(path { m(10.8f, 17.5f); l(10.8f, 5f); l(18f, 7f); l(18f, 9.5f); l(10.8f, 7.5f) }, c, style = st)
        }
        Glyph.Photo -> {
            drawRoundRect(c, o(3.5f, 5f), Size(17f * k, 14f * k), CornerRadius(3f * k), st)
            drawCircle(c, 1.6f * k, o(9f, 10f), style = st)
            drawPath(path { m(4f, 17.5f); l(9.5f, 13f); l(13f, 16f); l(16f, 13.5f); l(20f, 17f) }, c, style = st)
        }
        Glyph.Notes -> {
            drawRoundRect(c, o(5f, 3.5f), Size(14f * k, 17f * k), CornerRadius(3f * k), st)
            line(8.5f, 9f, 15.5f, 9f); line(8.5f, 13f, 15.5f, 13f); line(8.5f, 17f, 12f, 17f)
        }
        Glyph.More -> for (x in listOf(6f, 12f, 18f)) drawCircle(c, 1.7f * k, o(x, 12f))
        Glyph.Check -> drawPath(path { m(5f, 12.5f); l(10f, 17.5f); l(19f, 7f) }, c, style = st)
        Glyph.Refresh -> {
            drawArc(c, 40f, 280f, false, o(5f, 5f), Size(14f * k, 14f * k), style = st)
            drawPath(path { m(17.5f, 2.5f); l(18.5f, 7f); l(14f, 7.5f) }, c, style = st)
        }
        Glyph.Palette -> {
            drawCircle(c, 9f * k, o(12f, 12f), style = st)
            for ((x, y) in listOf(8.5f to 9.5f, 12.5f to 7.5f, 16f to 10.5f)) drawCircle(c, 1.3f * k, o(x, y))
        }
        Glyph.Globe -> {
            drawCircle(c, 9f * k, o(12f, 12f), style = st); line(3f, 12f, 21f, 12f)
            drawOval(c, o(8f, 3f), Size(8f * k, 18f * k), style = st)
        }
        Glyph.Shield -> drawPath(path { m(12f, 3.5f); l(19f, 6f); l(19f, 11.5f); cu(19f, 16f, 16f, 19f, 12f, 20.5f); cu(8f, 19f, 5f, 16f, 5f, 11.5f); l(5f, 6f); close() }, c, style = st)
        Glyph.Help -> {
            drawCircle(c, 9f * k, o(12f, 12f), style = st)
            drawPath(path { m(9.5f, 9.5f); cu(9.5f, 6f, 14.5f, 6f, 14.5f, 9.5f); cu(14.5f, 11.5f, 12f, 11.5f, 12f, 13.5f) }, c, style = st)
            drawCircle(c, 1.2f * k, o(12f, 16.5f))
        }
        Glyph.Lock -> {
            drawRoundRect(c, o(5f, 10.5f), Size(14f * k, 10f * k), CornerRadius(2.5f * k), st)
            drawPath(path { m(8f, 10.5f); l(8f, 8f); cu(8f, 2.7f, 16f, 2.7f, 16f, 8f); l(16f, 10.5f) }, c, style = st)
        }
        Glyph.Info -> { drawCircle(c, 9f * k, o(12f, 12f), style = st); line(12f, 11f, 12f, 16.5f); drawCircle(c, 1.2f * k, o(12f, 7.8f)) }
        Glyph.Arrow -> { line(5f, 12f, 19f, 12f); drawPath(path { m(13f, 6f); l(19f, 12f); l(13f, 18f) }, c, style = st) }
    }
}
