package com.lumina.glasswidgets.app.feature.onboarding.presentation.artwork

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** Screen 02: three floating glass widgets. Values are illustrative, not live readings. */
@Composable
internal fun DiscoverArtwork(entrance: () -> Float, modifier: Modifier = Modifier) {
    ArtworkCanvas(modifier) { art ->
        ArtHalo(GlassyPalette.AuroraBlue, Modifier.fillMaxSize())
        // Rear: weather
        art.GlassCard(
            x = 186f, y = 10f, w = 126f, h = 120f, rotation = 9f, corner = 24f,
            tint = GlassyPalette.CrystalLavender, fillAlpha = 0.26f,
            enter = Modifier.entrance(entrance, 0f, 0.55f, riseDp = -10f),
        ) {
            WeatherGlyph(Modifier.offset(art.u(12f), art.u(10f)).size(art.u(44f), art.u(34f)))
            ArtText(R.string.art_weather_temp, art.sp(40f), Modifier.offset(art.u(62f), art.u(4f)))
            ArtText(R.string.art_weather_condition, art.sp(12f), Modifier.offset(art.u(14f), art.u(58f)), secondary = true)
        }
        // Front: clock, the focal element
        art.GlassCard(
            x = 18f, y = 104f, w = 236f, h = 126f, rotation = -6f, corner = 28f,
            tint = GlassyPalette.ElevatedSurface, fillAlpha = 0.62f, borderAlpha = 0.8f,
            enter = Modifier.entrance(entrance, 0.1f, 0.8f, fromScale = 0.92f),
        ) {
            ArtText(R.string.art_clock_time, art.sp(56f), Modifier.offset(art.u(18f), art.u(14f)), weight = FontWeight.Light)
            ArtText(R.string.art_date, art.sp(13f), Modifier.offset(art.u(20f), art.u(92f)), secondary = true)
            Sparkle(art.u(18f), Modifier.align(Alignment.TopEnd).offset(art.u(-18f), art.u(16f)))
        }
        // Lower: battery
        art.GlassCard(
            x = 158f, y = 232f, w = 150f, h = 82f, rotation = 5f, corner = 22f,
            tint = GlassyPalette.Surface, fillAlpha = 0.7f,
            enter = Modifier.entrance(entrance, 0.3f, 1f, riseDp = 12f),
        ) {
            BatteryRing(0.84f, Modifier.offset(art.u(14f), art.u(14f)).size(art.u(54f)), art.u(6f).value)
            ArtText(R.string.art_battery_value, art.sp(24f), Modifier.offset(art.u(80f), art.u(12f)))
            ArtText(R.string.art_battery_label, art.sp(12f), Modifier.offset(art.u(80f), art.u(46f)), secondary = true)
        }
    }
}

@Composable
internal fun ArtText(
    res: Int,
    size: androidx.compose.ui.unit.TextUnit,
    modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Medium,
    secondary: Boolean = false,
) {
    Text(
        stringResource(res),
        modifier,
        color = if (secondary) GlassyPalette.TextSecondary else GlassyPalette.TextPrimary,
        fontSize = size,
        fontWeight = weight,
        maxLines = 1,
        softWrap = false,
        overflow = TextOverflow.Clip,
    )
}

/** Original sun-behind-cloud glyph. */
@Composable
private fun WeatherGlyph(modifier: Modifier) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawCircle(GlassyPalette.SunGlow, radius = h * 0.3f, center = Offset(w * 0.34f, h * 0.36f))
        val cloud = Brush.linearGradient(listOf(Color.White, GlassyPalette.AuroraBlue.copy(alpha = 0.85f)))
        drawCircle(cloud, radius = h * 0.26f, center = Offset(w * 0.5f, h * 0.7f))
        drawCircle(cloud, radius = h * 0.34f, center = Offset(w * 0.72f, h * 0.6f))
        drawRoundRect(
            cloud,
            topLeft = Offset(w * 0.28f, h * 0.68f),
            size = Size(w * 0.62f, h * 0.28f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(h * 0.14f),
        )
    }
}

/** Circular progress ring; [fraction] is 0..1. [stroke] is in px-per-unit dp value of the scale. */
@Composable
internal fun BatteryRing(fraction: Float, modifier: Modifier, stroke: Float) {
    Canvas(modifier) {
        val s = stroke * density
        val inset = s / 2f
        val arcSize = Size(size.width - s, size.height - s)
        drawArc(Color.White.copy(alpha = 0.14f), 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(s))
        drawArc(
            Brush.sweepGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint)),
            -90f, 360f * fraction, false, Offset(inset, inset), arcSize,
            style = Stroke(s, cap = StrokeCap.Round),
        )
    }
}
