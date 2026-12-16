package com.lumina.glasswidgets.app.core.designsystem.glass.art

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.glass.glassPanel
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate

/** Aspect ratio of the preview stage that frames every widget thumbnail. */
internal const val STAGE_ASPECT = 1.15f

/** Draws a template's design. Provided by the app layer, which has the widget renderer; core stays free of it. */
val LocalTemplateArt = staticCompositionLocalOf<(@Composable (CatalogTemplate, Modifier) -> Unit)?> { null }

/**
 * Thumbnail of [template] on a mini backdrop: the same renderer as the home screen widget, with sample data.
 * Layout previews have no provider and show a plain glass tile.
 */
@Composable
internal fun TemplatePreview(template: CatalogTemplate, modifier: Modifier = Modifier) {
    val art = LocalTemplateArt.current
    Box(
        modifier
            .aspectRatio(STAGE_ASPECT)
            .clip(RoundedCornerShape(14.dp))
            .drawBehind {
                drawRect(Brush.verticalGradient(listOf(Color(0xFF3A4E8C), Color(0xFF1A2446))))
                drawRect(Brush.radialGradient(listOf(GlassyPalette.AuroraBlue.copy(alpha = 0.45f), Color.Transparent), Offset(size.width * 0.8f, size.height * 0.15f), size.minDimension * 0.8f))
                drawRect(Brush.radialGradient(listOf(GlassyPalette.SoftRose.copy(alpha = 0.30f), Color.Transparent), Offset(size.width * 0.1f, size.height * 0.9f), size.minDimension * 0.8f))
            }
            .padding(8.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (art != null) art(template, Modifier.fillMaxSize())
        else Box(Modifier.fillMaxSize().glassPanel(20.dp, GlassyPalette.AuroraBlue, 0.3f))
    }
}

/** Original sun-behind-cloud illustration. */
internal fun DrawScope.drawSunCloud() {
    val w = size.width
    val h = size.height
    drawCircle(GlassyPalette.SunGlow, h * 0.3f, Offset(w * 0.34f, h * 0.36f))
    val cloud = Brush.linearGradient(listOf(Color.White, GlassyPalette.AuroraBlue.copy(alpha = 0.85f)))
    drawCircle(cloud, h * 0.26f, Offset(w * 0.5f, h * 0.7f))
    drawCircle(cloud, h * 0.34f, Offset(w * 0.72f, h * 0.6f))
    drawRoundRect(cloud, Offset(w * 0.28f, h * 0.68f), Size(w * 0.62f, h * 0.28f), CornerRadius(h * 0.14f))
}
