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
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

private fun DrawScope.glass(topLeft: Offset, size: Size, tint: Color, radius: Float, strong: Float = 0.30f) {
    val corner = CornerRadius(radius)
    drawRoundRect(Brush.linearGradient(listOf(tint.copy(alpha = strong), Color.White.copy(alpha = 0.05f)), topLeft, topLeft + Offset(size.width, size.height)), topLeft, size, corner)
    drawRoundRect(Color.White.copy(alpha = 0.35f), topLeft, size, corner, style = Stroke(1.dp.toPx()))
}

/** A small Android home screen holding three glass widgets and a dock. Static: nothing animates. */
@Composable
internal fun HomeScreenArt(size: Dp = 112.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clearAndSetSemantics {}) {
        val w = this.size.width; val h = this.size.height
        val phoneW = w * 0.62f; val left = (w - phoneW) / 2f
        glass(Offset(left, h * 0.02f), Size(phoneW, h * 0.96f), GlassyPalette.AuroraBlue, phoneW * 0.14f, 0.16f)
        val pad = phoneW * 0.10f
        glass(Offset(left + pad, h * 0.10f), Size(phoneW - pad * 2, h * 0.22f), GlassyPalette.IceMint, h * 0.05f, 0.45f)
        glass(Offset(left + pad, h * 0.38f), Size((phoneW - pad * 3) / 2, h * 0.22f), GlassyPalette.AuroraBlue, h * 0.05f, 0.45f)
        glass(Offset(left + pad * 2 + (phoneW - pad * 3) / 2, h * 0.38f), Size((phoneW - pad * 3) / 2, h * 0.22f), GlassyPalette.CrystalLavender, h * 0.05f, 0.45f)
        repeat(4) { i -> drawCircle(Color.White.copy(alpha = 0.40f), h * 0.035f, Offset(left + pad + (phoneW - pad * 2) * (i + 0.5f) / 4f, h * 0.86f)) }
    }
}

/** An idea waiting to be made: three stacked glass tiles. Static. */
@Composable
internal fun IdeaArt(size: Dp = 96.dp, modifier: Modifier = Modifier) {
    Canvas(modifier.size(size).clearAndSetSemantics {}) {
        val s = this.size.minDimension
        glass(Offset(s * 0.06f, s * 0.30f), Size(s * 0.52f, s * 0.52f), GlassyPalette.CrystalLavender, s * 0.12f, 0.28f)
        glass(Offset(s * 0.40f, s * 0.12f), Size(s * 0.52f, s * 0.52f), GlassyPalette.AuroraBlue, s * 0.12f, 0.30f)
        glass(Offset(s * 0.24f, s * 0.44f), Size(s * 0.56f, s * 0.46f), GlassyPalette.IceMint, s * 0.12f, 0.42f)
        val c = Offset(s * 0.52f, s * 0.67f); val r = s * 0.10f
        drawLine(Color.White.copy(alpha = 0.85f), c - Offset(r, 0f), c + Offset(r, 0f), 2.dp.toPx())
        drawLine(Color.White.copy(alpha = 0.85f), c - Offset(0f, r), c + Offset(0f, r), 2.dp.toPx())
    }
}
