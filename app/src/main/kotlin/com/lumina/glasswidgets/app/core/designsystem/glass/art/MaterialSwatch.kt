package com.lumina.glasswidgets.app.core.designsystem.glass.art

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial

/**
 * A swatch that demonstrates [material] over a shared aurora backdrop, so translucency, sheen and
 * edge treatment are visible. Layers are built once per size in [drawWithCache]; no blur.
 */
@Composable
internal fun MaterialSwatch(material: GlassMaterial, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clearAndSetSemantics {}
            .drawWithCache {
                val w = size.width
                val h = size.height
                val backdrop = Brush.linearGradient(listOf(Color(0xFF1B3E86), Color(0xFF0D1730), Color(0xFF3B2C78)), Offset.Zero, Offset(w, h))
                val blobA = Brush.radialGradient(listOf(GlassyPalette.IceMint.copy(alpha = 0.55f), Color.Transparent), Offset(w * 0.2f, h * 0.85f), w * 0.5f)
                val blobB = Brush.radialGradient(listOf(GlassyPalette.CrystalLavender.copy(alpha = 0.55f), Color.Transparent), Offset(w * 0.85f, h * 0.15f), w * 0.5f)
                val inset = w * 0.12f
                val pane = Size(w - 2 * inset, h - 2 * inset)
                val paneTl = Offset(inset, inset)
                val corner = androidx.compose.ui.geometry.CornerRadius(h * 0.2f)
                val sheen = Brush.linearGradient(listOf(Color.White.copy(alpha = 0.5f), Color.Transparent), paneTl, paneTl + Offset(pane.width * 0.8f, pane.height * 0.8f))
                val facets = facetPaths(paneTl, pane)
                val grain = grainPoints(paneTl, pane)
                onDrawBehind {
                    drawRect(backdrop)
                    drawRect(blobA)
                    drawRect(blobB)
                    drawMaterialPane(material, paneTl, pane, corner, sheen, facets, grain)
                }
            }
    )
}


private fun DrawScope.drawMaterialPane(
    m: GlassMaterial,
    tl: Offset,
    pane: Size,
    corner: androidx.compose.ui.geometry.CornerRadius,
    sheen: Brush,
    facets: List<Path>,
    grain: List<Offset>,
) {
    val end = tl + Offset(pane.width, pane.height)
    val hair = Stroke(1.dp.toPx())
    fun border(a: Float, c: Color = Color.White) = drawRoundRect(c.copy(alpha = a), tl, pane, corner, style = hair)
    when (m) {
        GlassMaterial.LIQUID -> {
            drawRoundRect(Brush.linearGradient(listOf(GlassyPalette.AuroraBlue.copy(alpha = 0.55f), GlassyPalette.IceMint.copy(alpha = 0.35f)), tl, end), tl, pane, corner)
            drawRoundRect(sheen, tl, pane, corner)
            drawOval(Color.White.copy(alpha = 0.35f), tl + Offset(pane.width * 0.12f, pane.height * 0.1f), Size(pane.width * 0.4f, pane.height * 0.22f))
            border(0.7f)
        }
        GlassMaterial.FROSTED -> {
            drawRoundRect(Color.White.copy(alpha = 0.34f), tl, pane, corner)
            grain.forEach { drawCircle(Color.White.copy(alpha = 0.35f), 0.7.dp.toPx(), it) }
            drawRoundRect(sheen, tl, pane, corner)
            border(0.55f)
        }
        GlassMaterial.SMOKED -> {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xCC05080F), Color(0xEE1E293B)), tl, end), tl, pane, corner)
            drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(alpha = 0.14f), Color.Transparent), tl, tl + Offset(pane.width * 0.5f, pane.height * 0.6f)), tl, pane, corner)
            border(0.3f, GlassyPalette.AuroraBlue)
        }
        GlassMaterial.CRYSTAL -> {
            drawRoundRect(Color(0x33B8D8FF), tl, pane, corner)
            facets.forEachIndexed { i, p -> drawPath(p, Color.White.copy(alpha = 0.06f + 0.07f * (i % 3))) }
            drawRoundRect(sheen, tl, pane, corner)
            border(0.8f, Color(0xFFD9ECFF))
        }
        GlassMaterial.HOLOGRAPHIC -> {
            drawRoundRect(Brush.linearGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.CrystalLavender, GlassyPalette.SoftRose, GlassyPalette.IceMint).map { it.copy(alpha = 0.6f) }, tl, end), tl, pane, corner)
            drawRoundRect(sheen, tl, pane, corner)
            border(0.7f)
        }
        GlassMaterial.LUXURY -> {
            drawRoundRect(Brush.linearGradient(listOf(Color(0xE60B0F18), Color(0xE62A2433)), tl, end), tl, pane, corner)
            drawLine(GlassyPalette.PremiumGold.copy(alpha = 0.55f), tl + Offset(pane.width * 0.15f, pane.height * 0.95f), tl + Offset(pane.width * 0.6f, pane.height * 0.05f), 2.dp.toPx())
            drawRoundRect(Brush.linearGradient(listOf(GlassyPalette.PremiumGold, GlassyPalette.PremiumGold.copy(alpha = 0.25f), GlassyPalette.PremiumGold), tl, end), tl, pane, corner, style = Stroke(1.4.dp.toPx()))
        }
        else -> { // Neon / Pastel have no tile in this collection.
            drawRoundRect(Color.White.copy(alpha = 0.25f), tl, pane, corner)
            border(0.5f)
        }
    }
}

private fun facetPaths(tl: Offset, s: Size): List<Path> {
    fun p(a: Offset, b: Offset, c: Offset) = Path().apply { moveTo(a.x, a.y); lineTo(b.x, b.y); lineTo(c.x, c.y); close() }
    fun at(fx: Float, fy: Float) = tl + Offset(s.width * fx, s.height * fy)
    return listOf(
        p(at(0f, 0f), at(0.5f, 0f), at(0.25f, 0.6f)),
        p(at(0.5f, 0f), at(1f, 0f), at(0.7f, 0.5f)),
        p(at(0.25f, 0.6f), at(0.7f, 0.5f), at(0.5f, 1f)),
        p(at(0.7f, 0.5f), at(1f, 0f), at(1f, 1f)),
        p(at(0f, 0f), at(0.25f, 0.6f), at(0f, 1f)),
    )
}

/** Deterministic fine-grain dots (no random state) for the frosted look. */
private fun grainPoints(tl: Offset, s: Size): List<Offset> = buildList {
    val cols = 14
    val rows = 8
    for (r in 0 until rows) for (c in 0 until cols) {
        val jitterX = ((r * 7 + c * 13) % 5) / 5f - 0.4f
        val jitterY = ((r * 11 + c * 3) % 5) / 5f - 0.4f
        add(tl + Offset(s.width * ((c + 0.5f + jitterX * 0.5f) / cols), s.height * ((r + 0.5f + jitterY * 0.5f) / rows)))
    }
}
