package com.lumina.glasswidgets.app.feature.splash.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** Midnight background with faint lavender (upper-left) and blue/mint (lower-right) glows. */
@Composable
internal fun SplashBackground(ambient: () -> Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxSize()
            .drawWithCache {
                val radius = size.maxDimension * 0.75f
                val lavender = Brush.radialGradient(
                    listOf(GlassyPalette.CrystalLavender.copy(alpha = 0.16f), Color.Transparent),
                    center = Offset.Zero,
                    radius = radius,
                )
                val aurora = Brush.radialGradient(
                    listOf(
                        GlassyPalette.AuroraBlue.copy(alpha = 0.13f),
                        GlassyPalette.IceMint.copy(alpha = 0.05f),
                        Color.Transparent,
                    ),
                    center = Offset(size.width, size.height),
                    radius = radius,
                )
                onDrawBehind {
                    drawRect(GlassyPalette.Background)
                    val a = ambient()
                    drawRect(lavender, alpha = a)
                    drawRect(aurora, alpha = a)
                }
            },
    )
}
