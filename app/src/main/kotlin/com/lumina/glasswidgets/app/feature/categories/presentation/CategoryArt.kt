package com.lumina.glasswidgets.app.feature.categories.presentation

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import com.lumina.glasswidgets.app.core.designsystem.glass.art.drawSunCloud
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import kotlin.math.cos
import kotlin.math.sin

/** Aspect of every category illustration; callers size it by width only, so it is never stretched. */
internal const val ArtAspect = 1.6f

/**
 * Original Canvas illustration of a category. Purely decorative: numbers and levels drawn here are
 * sample shapes, not data from the device, so it is hidden from accessibility services.
 */
@Composable
internal fun CategoryArt(kind: DesignKind, modifier: Modifier = Modifier, simplified: Boolean = false) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier.aspectRatio(ArtAspect).clearAndSetSemantics {}) {
        backdrop(accentOf(kind))
        when (kind) {
            DesignKind.DIGITAL_CLOCK -> digital(measurer, simplified)
            DesignKind.ANALOG_CLOCK -> analog()
            DesignKind.BATTERY -> battery()
            DesignKind.CALENDAR -> calendar(simplified)
            DesignKind.PHOTO -> photo()
            DesignKind.NOTES -> notes()
            DesignKind.COUNTDOWN -> countdown(measurer)
            DesignKind.APP_SHORTCUTS -> shortcuts()
            DesignKind.WEATHER -> drawSunCloud()
            DesignKind.MUSIC -> music()
            DesignKind.DEVICE_INFO -> device()
            DesignKind.FUSION -> fusion()
        }
    }
}

/** The accent that tints one category's hero and artwork; always one of the Aurora Crystal colours. */
internal fun accentOf(kind: DesignKind): Color = when (kind) {
    DesignKind.DIGITAL_CLOCK, DesignKind.CALENDAR, DesignKind.WEATHER -> GlassyPalette.AuroraBlue
    DesignKind.ANALOG_CLOCK, DesignKind.MUSIC, DesignKind.FUSION -> GlassyPalette.CrystalLavender
    DesignKind.BATTERY, DesignKind.PHOTO, DesignKind.APP_SHORTCUTS, DesignKind.DEVICE_INFO -> GlassyPalette.IceMint
    DesignKind.NOTES, DesignKind.COUNTDOWN -> GlassyPalette.SunGlow
}

private val Ink = Color(0xFFF4F7FC)

private fun DrawScope.backdrop(accent: Color) {
    drawRoundRect(Brush.linearGradient(listOf(accent.copy(alpha = 0.26f), accent.copy(alpha = 0.05f))), cornerRadius = CornerRadius(size.height * 0.12f))
    drawCircle(accent.copy(alpha = 0.18f), size.height * 0.5f, Offset(size.width * 0.82f, size.height * 0.15f))
}

/** Frosted pane: tinted gradient, hairline border and a soft top sheen. */
private fun DrawScope.pane(at: Offset, s: Size, radius: Float, tint: Color, fill: Float = 0.30f) {
    val r = CornerRadius(radius)
    drawRoundRect(Brush.linearGradient(listOf(tint.copy(alpha = fill), tint.copy(alpha = fill * 0.35f)), start = at, end = at + Offset(s.width, s.height)), at, s, r)
    drawRoundRect(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.Transparent), startY = at.y, endY = at.y + s.height * 0.5f), at, s, r)
    drawRoundRect(Ink.copy(alpha = 0.45f), at, s, r, style = Stroke(size.height * 0.012f))
}

private fun DrawScope.bar(x: Float, y: Float, w: Float, h: Float, alpha: Float = 0.55f, color: Color = Ink) =
    drawRoundRect(color.copy(alpha = alpha), Offset(x, y), Size(w, h), CornerRadius(h / 2))

private fun DrawScope.text(m: TextMeasurer, value: String, at: Offset, px: Float, weight: FontWeight = FontWeight.Light, color: Color = Ink) =
    drawText(m, value, at, TextStyle(color = color, fontSize = px.toSp(), fontWeight = weight))

private fun DrawScope.digital(m: TextMeasurer, simplified: Boolean) {
    val w = size.width; val h = size.height
    pane(Offset(w * 0.12f, h * 0.2f), Size(w * 0.76f, h * 0.6f), h * 0.09f, GlassyPalette.AuroraBlue)
    text(m, "10:24", Offset(w * 0.2f, h * 0.27f), h * 0.3f)
    if (!simplified) bar(w * 0.2f, h * 0.68f, w * 0.26f, h * 0.045f, 0.4f)
    drawLine(Color.White.copy(alpha = 0.25f), Offset(w * 0.62f, h * 0.2f), Offset(w * 0.46f, h * 0.8f), h * 0.02f, StrokeCap.Round)
}

private fun DrawScope.analog() {
    val c = Offset(size.width / 2, size.height / 2); val r = size.height * 0.4f
    drawCircle(Brush.linearGradient(listOf(GlassyPalette.CrystalLavender.copy(alpha = 0.4f), GlassyPalette.CrystalLavender.copy(alpha = 0.1f))), r, c)
    drawCircle(Ink.copy(alpha = 0.5f), r, c, style = Stroke(size.height * 0.014f))
    for (i in 0 until 12) {
        val a = Math.toRadians(i * 30.0 - 90.0); val long = i % 3 == 0
        val from = r * (if (long) 0.78f else 0.86f)
        drawLine(Ink.copy(alpha = if (long) 0.9f else 0.5f), c + Offset(cos(a).toFloat() * from, sin(a).toFloat() * from), c + Offset(cos(a).toFloat() * r * 0.94f, sin(a).toFloat() * r * 0.94f), size.height * 0.012f, StrokeCap.Round)
    }
    fun hand(deg: Float, len: Float, width: Float, color: Color) {
        val a = Math.toRadians(deg - 90.0)
        drawLine(color, c, c + Offset(cos(a).toFloat() * r * len, sin(a).toFloat() * r * len), width, StrokeCap.Round)
    }
    hand(305f, 0.5f, size.height * 0.035f, Ink)
    hand(60f, 0.72f, size.height * 0.022f, GlassyPalette.IceMint)
    drawCircle(GlassyPalette.SunGlow, size.height * 0.025f, c)
}

private fun DrawScope.battery() {
    val c = Offset(size.width / 2, size.height / 2); val r = size.height * 0.34f; val sw = size.height * 0.1f
    drawCircle(Ink.copy(alpha = 0.14f), r, c, style = Stroke(sw))
    drawArc(Brush.sweepGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint, GlassyPalette.IceMint), c), -90f, 260f, false, c - Offset(r, r), Size(r * 2, r * 2), style = Stroke(sw, cap = StrokeCap.Round))
    drawCircle(Ink.copy(alpha = 0.4f), r + sw / 2, c, style = Stroke(size.height * 0.01f))
    drawCircle(Ink.copy(alpha = 0.4f), r - sw / 2, c, style = Stroke(size.height * 0.01f))
    val bolt = Path().apply {
        moveTo(c.x + r * 0.08f, c.y - r * 0.4f); lineTo(c.x - r * 0.22f, c.y + r * 0.06f); lineTo(c.x - r * 0.02f, c.y + r * 0.06f)
        lineTo(c.x - r * 0.1f, c.y + r * 0.42f); lineTo(c.x + r * 0.24f, c.y - r * 0.1f); lineTo(c.x + r * 0.04f, c.y - r * 0.1f); close()
    }
    drawPath(bolt, GlassyPalette.IceMint.copy(alpha = 0.9f))
}

private fun DrawScope.calendar(simplified: Boolean) {
    val w = size.width; val h = size.height
    val at = Offset(w * 0.22f, h * 0.12f); val s = Size(w * 0.56f, h * 0.76f)
    pane(at, s, h * 0.08f, GlassyPalette.AuroraBlue)
    drawRoundRect(GlassyPalette.AuroraBlue.copy(alpha = 0.55f), at, Size(s.width, s.height * 0.2f), CornerRadius(h * 0.08f))
    val cols = 7; val rows = if (simplified) 3 else 4
    val cell = s.width * 0.82f / cols; val x0 = at.x + s.width * 0.09f; val y0 = at.y + s.height * 0.3f
    for (r in 0 until rows) for (col in 0 until cols) {
        val today = r == 1 && col == 3
        val p = Offset(x0 + col * cell + cell / 2, y0 + r * cell * 1.15f + cell / 2)
        if (today) drawCircle(GlassyPalette.IceMint, cell * 0.5f, p) else drawCircle(Ink.copy(alpha = 0.4f), cell * 0.16f, p)
    }
}

private fun DrawScope.photo() {
    val w = size.width; val h = size.height
    rotate(-8f, Offset(w * 0.4f, h * 0.5f)) { pane(Offset(w * 0.17f, h * 0.17f), Size(w * 0.46f, h * 0.62f), h * 0.06f, GlassyPalette.IceMint, 0.25f) }
    val at = Offset(w * 0.34f, h * 0.2f); val s = Size(w * 0.46f, h * 0.64f)
    pane(at, s, h * 0.06f, GlassyPalette.IceMint, 0.35f)
    val inset = h * 0.04f
    val pa = at + Offset(inset, inset); val ps = Size(s.width - inset * 2, s.height - inset * 2)
    drawRoundRect(Brush.verticalGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.CrystalLavender, GlassyPalette.SoftRose), pa.y, pa.y + ps.height), pa, ps, CornerRadius(h * 0.04f))
    val ridge = Path().apply {
        moveTo(pa.x, pa.y + ps.height); lineTo(pa.x, pa.y + ps.height * 0.7f); lineTo(pa.x + ps.width * 0.3f, pa.y + ps.height * 0.45f)
        lineTo(pa.x + ps.width * 0.55f, pa.y + ps.height * 0.68f); lineTo(pa.x + ps.width * 0.78f, pa.y + ps.height * 0.5f)
        lineTo(pa.x + ps.width, pa.y + ps.height * 0.72f); lineTo(pa.x + ps.width, pa.y + ps.height); close()
    }
    drawPath(ridge, Color(0xFF1E293B).copy(alpha = 0.6f))
    drawCircle(GlassyPalette.SunGlow, ps.width * 0.08f, pa + Offset(ps.width * 0.74f, ps.height * 0.22f))
}

private fun DrawScope.notes() {
    val w = size.width; val h = size.height
    val at = Offset(w * 0.2f, h * 0.14f); val s = Size(w * 0.6f, h * 0.72f)
    pane(at, s, h * 0.07f, GlassyPalette.SunGlow, 0.28f)
    drawCircle(GlassyPalette.SunGlow, h * 0.04f, at + Offset(s.width * 0.9f, s.height * 0.12f))
    bar(at.x + s.width * 0.1f, at.y + s.height * 0.14f, s.width * 0.5f, h * 0.05f, 0.85f)
    listOf(0.78f, 0.7f, 0.74f, 0.42f).forEachIndexed { i, f -> bar(at.x + s.width * 0.1f, at.y + s.height * (0.36f + i * 0.14f), s.width * f * 0.9f, h * 0.035f, 0.4f) }
}

private fun DrawScope.countdown(m: TextMeasurer) {
    val w = size.width; val h = size.height
    pane(Offset(w * 0.2f, h * 0.15f), Size(w * 0.6f, h * 0.7f), h * 0.09f, GlassyPalette.SunGlow, 0.24f)
    text(m, "12", Offset(w * 0.3f, h * 0.2f), h * 0.4f, FontWeight.Bold)
    text(m, "days", Offset(w * 0.55f, h * 0.45f), h * 0.12f, FontWeight.Medium, Ink.copy(alpha = 0.8f))
    bar(w * 0.3f, h * 0.72f, w * 0.34f, h * 0.045f, 0.45f)
}

private fun DrawScope.shortcuts() {
    val w = size.width; val h = size.height; val t = h * 0.3f; val gap = h * 0.08f
    val colors = listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint, GlassyPalette.CrystalLavender, GlassyPalette.SoftRose)
    val x0 = (w - t * 2 - gap) / 2; val y0 = (h - t * 2 - gap) / 2
    colors.forEachIndexed { i, c -> pane(Offset(x0 + (i % 2) * (t + gap), y0 + (i / 2) * (t + gap)), Size(t, t), t * 0.3f, c, 0.4f) }
}

private fun DrawScope.music() {
    val w = size.width; val h = size.height
    val at = Offset(w * 0.14f, h * 0.18f); val s = h * 0.64f
    drawRoundRect(Brush.linearGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.CrystalLavender, GlassyPalette.SoftRose), at, at + Offset(s, s)), at, Size(s, s), CornerRadius(h * 0.08f))
    drawCircle(Color.White.copy(alpha = 0.25f), s * 0.3f, at + Offset(s * 0.68f, s * 0.3f))
    val heights = listOf(0.3f, 0.7f, 0.5f, 0.9f, 0.4f, 0.6f, 0.25f)
    heights.forEachIndexed { i, f -> bar(w * 0.52f + i * w * 0.05f, h * 0.5f - h * 0.3f * f, w * 0.03f, h * 0.6f * f, 0.7f, GlassyPalette.CrystalLavender) }
}

private fun DrawScope.device() {
    val w = size.width; val h = size.height
    val at = Offset(w * 0.16f, h * 0.14f); val s = Size(w * 0.24f, h * 0.72f)
    pane(at, s, h * 0.06f, GlassyPalette.IceMint, 0.22f)
    drawCircle(Ink.copy(alpha = 0.5f), h * 0.016f, Offset(at.x + s.width / 2, at.y + s.height * 0.06f))
    listOf(0.7f, 0.5f, 0.85f).forEachIndexed { i, f ->
        val y = h * (0.28f + i * 0.2f)
        bar(w * 0.5f, y, w * 0.32f, h * 0.04f, 0.5f)
        bar(w * 0.5f, y + h * 0.075f, w * 0.32f * f, h * 0.05f, 0.85f, GlassyPalette.IceMint)
    }
}

private fun DrawScope.fusion() {
    val w = size.width; val h = size.height
    pane(Offset(w * 0.1f, h * 0.12f), Size(w * 0.8f, h * 0.76f), h * 0.1f, GlassyPalette.CrystalLavender, 0.18f)
    pane(Offset(w * 0.18f, h * 0.24f), Size(w * 0.38f, h * 0.5f), h * 0.07f, GlassyPalette.AuroraBlue, 0.4f)
    pane(Offset(w * 0.4f, h * 0.34f), Size(w * 0.38f, h * 0.46f), h * 0.07f, GlassyPalette.IceMint, 0.4f)
}
