package com.lumina.glasswidgets.app.core.designsystem.glass.art

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** Maps design units of one preview to dp / sp at a uniform scale; text ignores the font scale (decorative). */
@Stable
internal class PreviewScope(private val unit: Dp, private val density: Density) {
    fun u(v: Float): Dp = unit * v
    fun sp(v: Float): TextUnit = with(density) { (unit * v).toSp() }
}

/** Lays out artwork on a [designW] x [designH] canvas scaled to fit; hidden from accessibility services. */
@Composable
internal fun PreviewCanvas(
    designW: Float,
    designH: Float,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(PreviewScope) -> Unit,
) {
    val density = LocalDensity.current
    BoxWithConstraints(modifier.clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        val scale = minOf(maxWidth.value / designW, maxHeight.value / designH)
        val scope = remember(scale, density) { PreviewScope(scale.dp, density) }
        Box(Modifier.size(scope.u(designW), scope.u(designH))) { content(scope) }
    }
}

/** Single-line decorative text sized in design units. */
@Composable
internal fun PreviewText(
    text: String,
    size: TextUnit,
    modifier: Modifier = Modifier,
    color: Color = GlassyPalette.TextPrimary,
    weight: FontWeight = FontWeight.Medium,
) {
    Text(text, modifier, color = color, fontSize = size, fontWeight = weight, maxLines = 1, softWrap = false, overflow = TextOverflow.Clip)
}

/** Circular progress ring, [fraction] 0..1, Aurora Blue to Ice Mint. */
@Composable
internal fun ProgressRing(fraction: Float, strokeFraction: Float, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.minDimension * strokeFraction
        val arc = Size(size.width - s, size.height - s)
        val tl = Offset(s / 2f, s / 2f)
        drawArc(Color.White.copy(alpha = 0.14f), 0f, 360f, false, tl, arc, style = Stroke(s))
        drawArc(
            Brush.sweepGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint)),
            -90f, 360f * fraction, false, tl, arc, style = Stroke(s, cap = StrokeCap.Round),
        )
    }
}
