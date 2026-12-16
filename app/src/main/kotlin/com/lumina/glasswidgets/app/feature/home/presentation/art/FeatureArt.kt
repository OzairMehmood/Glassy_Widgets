package com.lumina.glasswidgets.app.feature.home.presentation.art

import com.lumina.glasswidgets.app.core.designsystem.glass.art.PreviewCanvas
import com.lumina.glasswidgets.app.core.designsystem.glass.art.PreviewText
import com.lumina.glasswidgets.app.core.designsystem.glass.art.ProgressRing

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.util.lerp
import androidx.compose.animation.core.FastOutSlowInEasing
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.brand.sparklePath
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.glass.glassPanel

private fun stage(p: Float, start: Float, end: Float) = FastOutSlowInEasing.transform(((p - start) / (end - start)).coerceIn(0f, 1f))

/** Fade, rise and scale over the [start]..[end] slice of [progress]; reads state at draw time only. */
private fun Modifier.enter(progress: () -> Float, start: Float, end: Float, rise: Float = 10f): Modifier = graphicsLayer {
    val t = stage(progress(), start, end)
    alpha = t
    translationY = (1f - t) * rise * density
    scaleX = lerp(0.92f, 1f, t)
    scaleY = scaleX
}

/** Hero artwork: lavender sheet, dominant 10:24 clock and a smaller 84% battery. Design canvas 160 x 170. */
@Composable
internal fun LiquidGlassArt(progress: () -> Float, modifier: Modifier = Modifier) {
    PreviewCanvas(160f, 170f, modifier) { s ->
        Box(
            Modifier.offset(s.u(52f), s.u(4f)).enter(progress, 0f, 0.55f).graphicsLayer { rotationZ = 10f }
                .size(s.u(100f), s.u(124f))
                .glassPanel(s.u(22f), GlassyPalette.CrystalLavender, 0.32f, 0.6f, GlassyPalette.CrystalLavender),
        )
        Box(
            Modifier.offset(s.u(2f), s.u(46f)).enter(progress, 0.15f, 0.75f).graphicsLayer { rotationZ = -6f }
                .size(s.u(132f), s.u(70f))
                .glassPanel(s.u(18f), GlassyPalette.AuroraBlue, 0.38f, 0.8f, tint2 = GlassyPalette.CrystalLavender),
        ) {
            PreviewText(stringResource(R.string.art_clock_time), s.sp(38f), Modifier.offset(s.u(10f), s.u(4f)), weight = FontWeight.Light)
            PreviewText(stringResource(R.string.art_date_short), s.sp(10f), Modifier.offset(s.u(14f), s.u(50f)), GlassyPalette.TextSecondary)
            Canvas(Modifier.offset(s.u(106f), s.u(8f)).size(s.u(14f))) {
                drawPath(sparklePath(Offset(size.width / 2f, size.height / 2f), size.minDimension / 2f), Color.White)
            }
        }
        Box(
            Modifier.offset(s.u(78f), s.u(116f)).enter(progress, 0.3f, 1f, rise = 14f).graphicsLayer { rotationZ = 6f }
                .size(s.u(70f), s.u(46f))
                .glassPanel(s.u(16f), GlassyPalette.Surface, 0.7f, 0.55f),
        ) {
            ProgressRing(0.84f, 0.14f, Modifier.offset(s.u(8f), s.u(8f)).size(s.u(30f)))
            PreviewText(stringResource(R.string.art_battery_value), s.sp(13f), Modifier.offset(s.u(42f), s.u(14f)), weight = FontWeight.SemiBold)
        }
    }
}

/** Create card artwork: stacked glass tiles with a small plus. Design canvas 150 x 130. */
@Composable
internal fun CreateArt(modifier: Modifier = Modifier) {
    PreviewCanvas(150f, 130f, modifier) { s ->
        Box(Modifier.offset(s.u(14f), s.u(10f)).graphicsLayer { rotationZ = -10f }.size(s.u(76f)).glassPanel(s.u(18f), GlassyPalette.CrystalLavender, 0.3f, 0.5f))
        Box(Modifier.offset(s.u(52f), s.u(24f)).graphicsLayer { rotationZ = 6f }.size(s.u(80f)).glassPanel(s.u(18f), GlassyPalette.AuroraBlue, 0.34f, 0.6f))
        Box(Modifier.offset(s.u(34f), s.u(58f)).graphicsLayer { rotationZ = -3f }.size(s.u(72f)).glassPanel(s.u(18f), GlassyPalette.IceMint, 0.28f, 0.6f))
        Canvas(Modifier.offset(s.u(60f), s.u(80f)).size(s.u(30f))) {
            drawCircle(Color.White.copy(alpha = 0.92f), size.minDimension / 2f)
            val c = Offset(size.width / 2f, size.height / 2f)
            val a = size.width * 0.22f
            val w = size.width * 0.09f
            drawLine(GlassyPalette.Background, c - Offset(a, 0f), c + Offset(a, 0f), w, androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(GlassyPalette.Background, c - Offset(0f, a), c + Offset(0f, a), w, androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}
