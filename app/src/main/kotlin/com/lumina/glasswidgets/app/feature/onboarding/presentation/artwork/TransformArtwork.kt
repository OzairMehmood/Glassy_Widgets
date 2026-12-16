package com.lumina.glasswidgets.app.feature.onboarding.presentation.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import kotlin.math.cos
import kotlin.math.sin

private enum class Glyph { Phone, Messages, Camera, Gallery, Music, Calendar, Settings, Browser }

private val GridGlyphs = listOf(
    Glyph.Phone, Glyph.Messages, Glyph.Camera, Glyph.Gallery,
    Glyph.Music, Glyph.Calendar, Glyph.Settings, Glyph.Browser,
)
private val DockGlyphs = listOf(Glyph.Phone, Glyph.Messages, Glyph.Browser, Glyph.Camera)

/** Screen 04: an Android home screen with glass widgets; icons and wallpaper are context only. */
@Composable
internal fun TransformArtwork(entrance: () -> Float, modifier: Modifier = Modifier) {
    ArtworkCanvas(modifier) { art ->
        ArtHalo(GlassyPalette.IceMint, Modifier.fillMaxSize(), alpha = 0.18f)
        CrystalWave(Modifier.fillMaxSize())
        // Phone frame
        Box(
            Modifier
                .offset(art.u(65f), art.u(15f))
                .entrance(entrance, 0f, 0.6f, riseDp = 22f, fromScale = 0.94f)
                .graphicsLayer { rotationZ = -5f }
                .size(art.u(190f), art.u(310f))
                .clip(RoundedCornerShape(art.u(30f)))
                .border(art.u(2f), Brush.linearGradient(listOf(GlassyPalette.AuroraBlue, Color.White.copy(alpha = 0.2f), GlassyPalette.IceMint.copy(alpha = 0.7f))), RoundedCornerShape(art.u(30f))),
        ) {
            Wallpaper(Modifier.fillMaxSize())
            PhoneContents(art, entrance)
        }
    }
}

@Composable
private fun PhoneContents(art: ArtScope, entrance: () -> Float) {
    // Glass clock widget (dominant)
    Box(
        Modifier
            .offset(art.u(14f), art.u(30f))
            .entrance(entrance, 0.2f, 0.55f, riseDp = 8f)
            .size(art.u(162f), art.u(64f))
            .glass(art.u(18f), GlassyPalette.ElevatedSurface, 0.62f, borderAlpha = 0.5f),
    ) {
        ArtText(R.string.art_clock_time, art.sp(34f), Modifier.offset(art.u(12f), art.u(3f)), weight = FontWeight.Light)
        ArtText(R.string.art_date_short, art.sp(10f), Modifier.offset(art.u(14f), art.u(45f)), secondary = true)
    }
    // Glass weather widget
    Box(
        Modifier
            .offset(art.u(14f), art.u(102f))
            .entrance(entrance, 0.35f, 0.7f, riseDp = 8f)
            .size(art.u(76f), art.u(62f))
            .glass(art.u(16f), GlassyPalette.Surface, 0.55f, borderAlpha = 0.35f),
    ) {
        ArtText(R.string.art_weather_temp, art.sp(24f), Modifier.offset(art.u(10f), art.u(6f)))
        ArtText(R.string.art_weather_condition, art.sp(8f), Modifier.offset(art.u(10f), art.u(40f)), secondary = true)
    }
    // Glass battery widget
    Box(
        Modifier
            .offset(art.u(100f), art.u(102f))
            .entrance(entrance, 0.45f, 0.8f, riseDp = 8f)
            .size(art.u(76f), art.u(62f))
            .glass(art.u(16f), GlassyPalette.Surface, 0.55f, borderAlpha = 0.35f),
    ) {
        BatteryRing(0.84f, Modifier.offset(art.u(8f), art.u(12f)).size(art.u(38f)), art.u(4f).value)
        ArtText(R.string.art_battery_value, art.sp(10f), Modifier.offset(art.u(48f), art.u(14f)))
        ArtText(R.string.art_battery_label, art.sp(8f), Modifier.offset(art.u(48f), art.u(28f)), secondary = true)
    }
    // App icon grid: two rows of four
    GridGlyphs.forEachIndexed { i, glyph ->
        AppIcon(glyph, art, Modifier.offset(art.u(16f + (i % 4) * 41f), art.u(176f + (i / 4) * 44f)).entrance(entrance, 0.55f + (i % 4) * 0.04f, 0.85f, riseDp = 6f))
    }
    // Dock
    Box(
        Modifier
            .offset(art.u(12f), art.u(262f))
            .entrance(entrance, 0.7f, 1f, riseDp = 8f)
            .size(art.u(166f), art.u(38f))
            .glass(art.u(18f), Color.White, 0.14f, borderAlpha = 0.3f),
    ) {
        DockGlyphs.forEachIndexed { i, glyph ->
            AppIcon(glyph, art, Modifier.offset(art.u(9f + i * 39f), art.u(4f)), size = 30f)
        }
    }
}

@Composable
private fun AppIcon(glyph: Glyph, art: ArtScope, modifier: Modifier, size: Float = 34f) {
    Canvas(
        modifier
            .size(art.u(size))
            .glass(art.u(10f), GlassyPalette.ElevatedSurface, 0.7f, borderAlpha = 0.3f),
    ) {
        drawGlyph(glyph, this.size.width)
    }
}

/** Simple outline symbols on a unit square, stroked in the primary text colour. */
private fun DrawScope.drawGlyph(glyph: Glyph, side: Float) {
    val c = GlassyPalette.TextPrimary
    val w = side * 0.06f
    val st = Stroke(w, cap = StrokeCap.Round)
    val m = side * 0.28f
    val s = side - 2 * m
    fun p(x: Float, y: Float) = Offset(m + x * s, m + y * s)
    when (glyph) {
        Glyph.Phone -> drawPath(
            Path().apply { moveTo(p(0.1f, 0.1f).x, p(0.1f, 0.1f).y); cubicTo(p(0.1f, 0.7f).x, p(0.1f, 0.7f).y, p(0.4f, 1f).x, p(0.4f, 1f).y, p(0.95f, 0.9f).x, p(0.95f, 0.9f).y) },
            c, style = Stroke(w * 1.6f, cap = StrokeCap.Round),
        )
        Glyph.Messages -> drawRoundRect(c, p(0f, 0.05f), Size(s, s * 0.75f), CornerRadius(s * 0.22f), st)
        Glyph.Camera -> {
            drawRoundRect(c, p(0f, 0.2f), Size(s, s * 0.7f), CornerRadius(s * 0.15f), st)
            drawCircle(c, s * 0.2f, p(0.5f, 0.55f), style = st)
        }
        Glyph.Gallery -> {
            drawRoundRect(c, p(0f, 0.05f), Size(s, s * 0.9f), CornerRadius(s * 0.12f), st)
            drawLine(c, p(0.05f, 0.85f), p(0.4f, 0.45f), w, StrokeCap.Round)
            drawLine(c, p(0.4f, 0.45f), p(0.95f, 0.9f), w, StrokeCap.Round)
        }
        Glyph.Music -> {
            drawCircle(c, s * 0.16f, p(0.3f, 0.82f), style = st)
            drawLine(c, p(0.46f, 0.82f), p(0.46f, 0.1f), w, StrokeCap.Round)
            drawLine(c, p(0.46f, 0.1f), p(0.85f, 0.25f), w, StrokeCap.Round)
        }
        Glyph.Calendar -> {
            drawRoundRect(c, p(0f, 0.1f), Size(s, s * 0.85f), CornerRadius(s * 0.12f), st)
            drawLine(c, p(0f, 0.38f), p(1f, 0.38f), w, StrokeCap.Round)
        }
        Glyph.Settings -> {
            drawCircle(c, s * 0.2f, p(0.5f, 0.5f), style = st)
            for (i in 0 until 8) {
                val a = Math.toRadians(i * 45.0)
                val d = Offset(cos(a).toFloat(), sin(a).toFloat())
                drawLine(c, p(0.5f, 0.5f) + d * (s * 0.36f), p(0.5f, 0.5f) + d * (s * 0.5f), w, StrokeCap.Round)
            }
        }
        Glyph.Browser -> {
            drawCircle(c, s * 0.5f, p(0.5f, 0.5f), style = st)
            drawOval(c, p(0.25f, 0f), Size(s * 0.5f, s), style = st)
            drawLine(c, p(0f, 0.5f), p(1f, 0.5f), w, StrokeCap.Round)
        }
    }
}

/** Aurora Crystal wallpaper: navy base with layered blue, lavender and mint curves. */
@Composable
private fun Wallpaper(modifier: Modifier) {
    Box(
        modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val base = Brush.verticalGradient(listOf(Color(0xFF0D1730), GlassyPalette.Background))
            fun wave(y: Float, amp: Float, brush: Brush) = Pair(
                Path().apply {
                    moveTo(0f, h * y)
                    cubicTo(w * 0.3f, h * (y - amp), w * 0.6f, h * (y + amp), w, h * (y - amp / 2f))
                    lineTo(w, h); lineTo(0f, h); close()
                },
                brush,
            )
            val layers = listOf(
                wave(0.55f, 0.16f, Brush.verticalGradient(listOf(GlassyPalette.AuroraBlue.copy(alpha = 0.40f), Color.Transparent), startY = h * 0.4f)),
                wave(0.68f, 0.12f, Brush.verticalGradient(listOf(GlassyPalette.CrystalLavender.copy(alpha = 0.34f), Color.Transparent), startY = h * 0.55f)),
                wave(0.80f, 0.08f, Brush.verticalGradient(listOf(GlassyPalette.IceMint.copy(alpha = 0.26f), Color.Transparent), startY = h * 0.7f)),
            )
            onDrawBehind {
                drawRect(base)
                layers.forEach { (path, brush) -> drawPath(path, brush) }
            }
        },
    )
}

/** Subtle translucent crystal wave behind the phone. */
@Composable
private fun CrystalWave(modifier: Modifier) {
    Box(
        modifier.drawWithCache {
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(w * 0.25f, h * 0.42f, w * 0.6f, h * 0.9f, w, h * 0.55f)
                lineTo(w, h * 0.8f)
                cubicTo(w * 0.6f, h * 1.0f, w * 0.25f, h * 0.65f, 0f, h * 0.85f)
                close()
            }
            val brush = Brush.horizontalGradient(
                listOf(GlassyPalette.AuroraBlue.copy(alpha = 0.22f), GlassyPalette.CrystalLavender.copy(alpha = 0.2f)),
            )
            onDrawBehind { drawPath(path, brush) }
        },
    )
}
