package com.lumina.glasswidgets.app.core.designsystem.glass

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** True when the user turned system animations off; animated values then snap. */
internal val LocalReduceMotion = compositionLocalOf { false }

/** Dashboard colours derived from the active colour scheme (dark-first, readable light equivalents). */
@Immutable
internal class HomeColors(
    val dark: Boolean,
    val card: Color,
    val cardBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    /** The chosen accent, toned for the active theme. */
    val accent: Color,
    val gold: Color,
    val blue: Color,
    val lavender: Color,
)

@Composable
internal fun homeColors(): HomeColors {
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.background.luminance() < 0.5f
    return remember(scheme, dark) {
        if (dark) {
            HomeColors(true, GlassyPalette.Surface, Color.White.copy(alpha = 0.10f), GlassyPalette.TextPrimary,
                GlassyPalette.TextSecondary, scheme.primary, GlassyPalette.PremiumGold,
                GlassyPalette.AuroraBlue, GlassyPalette.CrystalLavender)
        } else {
            HomeColors(false, Color.White, Color.Black.copy(alpha = 0.10f), scheme.onBackground,
                Color(0xFF475569), scheme.primary, Color(0xFF8A6A12), Color(0xFF2B6CD9), Color(0xFF6D5BD0))
        }
    }
}

/** Glass surface from gradients and a hairline border; no blur. */
internal fun Modifier.glassPanel(
    corner: Dp,
    tint: Color,
    fillAlpha: Float,
    borderAlpha: Float = 0.5f,
    edge: Color = GlassyPalette.IceMint,
    tint2: Color = tint,
): Modifier = drawWithCache {
    val radius = CornerRadius(corner.toPx())
    val end = Offset(size.width, size.height)
    val fill = Brush.linearGradient(
        listOf(tint.copy(alpha = (fillAlpha * 1.3f).coerceAtMost(1f)), tint2.copy(alpha = fillAlpha * 0.6f)),
        end = end,
    )
    val sheen = Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.2f), Color.Transparent), endY = size.height * 0.45f)
    val border = Brush.linearGradient(
        listOf(GlassyPalette.AuroraBlue.copy(alpha = borderAlpha), Color.White.copy(alpha = 0.12f), edge.copy(alpha = borderAlpha)),
        end = end,
    )
    onDrawBehind {
        drawRoundRect(fill, cornerRadius = radius)
        drawRoundRect(sheen, cornerRadius = radius)
        drawRoundRect(border, cornerRadius = radius, style = Stroke(1.dp.toPx()))
    }
}

/** Clickable with a ripple plus a slight press-scale (skipped under reduced motion). */
@Composable
internal fun Modifier.pressable(
    role: Role = Role.Button,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val reduce = LocalReduceMotion.current
    val scale by animateFloatAsState(if (pressed && !reduce) 0.97f else 1f, tween(if (reduce) 0 else 90), label = "press")
    return this
        .graphicsLayer { scaleX = scale; scaleY = scale }
        .let { m ->
            if (onLongClick == null) m.clickable(interactionSource = source, indication = androidx.compose.material3.ripple(), role = role, onClick = onClick)
            else m.combinedClickable(interactionSource = source, indication = androidx.compose.material3.ripple(), role = role, onLongClick = onLongClick, onClick = onClick)
        }
}
