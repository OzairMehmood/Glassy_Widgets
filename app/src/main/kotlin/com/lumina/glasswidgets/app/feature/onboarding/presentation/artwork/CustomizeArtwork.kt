package com.lumina.glasswidgets.app.feature.onboarding.presentation.artwork

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.feature.onboarding.presentation.CustomizeDemoState
import com.lumina.glasswidgets.app.feature.onboarding.presentation.DemoSwatch
import kotlin.math.roundToInt

private const val CUSTOMIZE_DESIGN_HEIGHT = 352f

/**
 * Screen 03: Glass Studio preview. Swatches and slider are live but local to the demonstration;
 * [onSliderDragging] lets the pager stop swiping while the slider is being dragged.
 */
@Composable
internal fun CustomizeArtwork(
    state: CustomizeDemoState,
    onStateChange: (CustomizeDemoState) -> Unit,
    onSliderDragging: (Boolean) -> Unit,
    entrance: () -> Float,
    reduceMotion: Boolean,
    modifier: Modifier = Modifier,
) {
    val tint by animateColorAsState(
        state.swatch.color,
        if (reduceMotion) tween(0) else tween(300),
        label = "previewTint",
    )
    // Opacity 0..100% maps to a visible-but-translucent fill so 0% never vanishes.
    val fillAlpha = 0.15f + 0.6f * state.opacity

    ArtworkCanvas(modifier, decorative = false, designHeight = CUSTOMIZE_DESIGN_HEIGHT) { art ->
        ArtHalo(GlassyPalette.AuroraBlue, Modifier.fillMaxSize().clearAndSetSemantics {})
        // Material layering behind the preview
        art.GlassCard(
            40f, 6f, 220f, 116f, rotation = -11f, corner = 26f, tint = GlassyPalette.CrystalLavender, fillAlpha = 0.14f,
            modifier = Modifier.clearAndSetSemantics {},
            enter = Modifier.entrance(entrance, 0f, 0.5f, fromScale = 0.94f),
        )
        art.GlassCard(
            66f, 20f, 220f, 116f, rotation = 3f, corner = 26f, tint = GlassyPalette.AuroraBlue, fillAlpha = 0.14f,
            modifier = Modifier.clearAndSetSemantics {},
            enter = Modifier.entrance(entrance, 0f, 0.5f, fromScale = 0.94f),
        )
        // Preview widget
        art.GlassCard(
            50f, 16f, 220f, 116f, rotation = -5f, corner = 26f, tint = tint, fillAlpha = fillAlpha, borderAlpha = 0.8f,
            modifier = Modifier.clearAndSetSemantics {},
            enter = Modifier.entrance(entrance, 0.05f, 0.65f, fromScale = 0.94f),
        ) {
            ArtText(R.string.art_clock_time, art.sp(52f), Modifier.offset(art.u(18f), art.u(10f)), weight = FontWeight.Light)
            ArtText(R.string.art_date, art.sp(13f), Modifier.offset(art.u(20f), art.u(84f)))
        }
        // Customisation panel
        Box(
            Modifier
                .offset(art.u(34f), art.u(130f))
                .entrance(entrance, 0.3f, 1f, riseDp = 16f)
                .width(art.u(252f))
                .heightIn(min = art.u(150f))
                .glass(art.u(24f), GlassyPalette.Surface, 0.82f, borderAlpha = 0.3f),
        ) {
            Column(Modifier.padding(horizontal = art.u(16f), vertical = art.u(10f))) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.art_glass_studio),
                        Modifier.weight(1f),
                        color = GlassyPalette.TextPrimary,
                        fontSize = art.sp(14f),
                        fontWeight = FontWeight.SemiBold,
                    )
                    SlidersIcon(Modifier.size(art.u(18f)).clearAndSetSemantics {})
                }
                SwatchRow(state.swatch, { onStateChange(state.select(it)) }, art)
                OpacityRow(state.opacity, { onStateChange(state.withOpacity(it)) }, onSliderDragging, tint, art)
                MaterialSamples(tint, art)
            }
        }
    }
}

@Composable
private fun SwatchRow(selected: DemoSwatch, onSelect: (DemoSwatch) -> Unit, art: ArtScope) {
    Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.SpaceEvenly) {
        DemoSwatch.entries.forEach { swatch ->
            val label = stringResource(swatch.label)
            Box(
                Modifier
                    .size(48.dp) // minimum touch target, whatever the artwork scale
                    .selectable(selected = swatch == selected, role = Role.RadioButton, onClick = { onSelect(swatch) })
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .size(art.u(30f))
                        .then(if (swatch == selected) Modifier.border(art.u(2f), Color.White, CircleShape) else Modifier)
                        .padding(art.u(4f))
                        .clip(CircleShape)
                        .background(swatch.color),
                )
            }
        }
    }
}

@Composable
private fun OpacityRow(
    opacity: Float,
    onChange: (Float) -> Unit,
    onDragging: (Boolean) -> Unit,
    tint: Color,
    art: ArtScope,
) {
    val interaction = remember { MutableInteractionSource() }
    val dragging by interaction.collectIsDraggedAsState()
    LaunchedEffect(dragging) { onDragging(dragging) }
    val percent = "${(opacity * 100).roundToInt()}%"
    val label = stringResource(R.string.art_opacity_slider)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.art_opacity), color = GlassyPalette.TextSecondary, fontSize = art.sp(11f), maxLines = 1)
        Slider(
            value = opacity,
            onValueChange = onChange,
            modifier = Modifier
                .weight(1f)
                .semantics { contentDescription = label; stateDescription = percent },
            interactionSource = interaction,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = tint,
                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
            ),
        )
        Text(
            percent,
            Modifier.clearAndSetSemantics {},
            color = GlassyPalette.TextPrimary,
            fontSize = art.sp(11f),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

/** Clear, frosted and tinted glass samples. Decorative. */
@Composable
private fun MaterialSamples(tint: Color, art: ArtScope) {
    Row(
        Modifier.fillMaxWidth().padding(top = art.u(2f)).clearAndSetSemantics {},
        horizontalArrangement = Arrangement.spacedBy(art.u(10f)),
    ) {
        listOf(0.06f to Color.White, 0.3f to Color.White, 0.5f to tint).forEach { (alpha, color) ->
            Box(
                Modifier
                    .weight(1f)
                    .height(art.u(26f))
                    .clip(RoundedCornerShape(art.u(9f)))
                    .background(color.copy(alpha = alpha))
                    .border(1.dp, Color.White.copy(alpha = 0.3f), RoundedCornerShape(art.u(9f))),
            )
        }
    }
}

@Composable
private fun SlidersIcon(modifier: Modifier) {
    Canvas(modifier) {
        val stroke = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round)
        val c = GlassyPalette.TextSecondary
        listOf(0.25f to 0.65f, 0.75f to 0.35f).forEach { (y, knob) ->
            drawLine(c, Offset(0f, size.height * y), Offset(size.width, size.height * y), stroke.width, StrokeCap.Round)
            drawCircle(GlassyPalette.TextPrimary, size.width * 0.14f, Offset(size.width * knob, size.height * y))
        }
    }
}
