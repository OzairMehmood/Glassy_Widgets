package com.lumina.glasswidgets.app.feature.onboarding.presentation.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette

/** Real button (semantics, ripple, press scale) with a restrained Aurora Blue to Ice Mint fill. */
@Composable
internal fun OnboardingPrimaryButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.97f else 1f, label = "buttonPress")
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(
                Brush.horizontalGradient(
                    0f to GlassyPalette.AuroraBlue,
                    0.75f to GlassyPalette.IceMint,
                    1f to GlassyPalette.CrystalLavender.copy(alpha = 0.9f),
                ),
            )
            .clickable(interactionSource = interaction, indication = ripple(color = Color.White), role = Role.Button, onClick = onClick)
            .heightIn(min = 56.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            Modifier.padding(horizontal = 48.dp, vertical = 16.dp),
            color = GlassyPalette.Background,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Canvas(Modifier.align(Alignment.CenterEnd).padding(end = 20.dp).size(16.dp)) {
            val w = 1.8.dp.toPx()
            drawLine(GlassyPalette.Background, Offset(0f, size.height / 2), Offset(size.width, size.height / 2), w, StrokeCap.Round)
            drawLine(GlassyPalette.Background, Offset(size.width * 0.58f, size.height * 0.16f), Offset(size.width, size.height / 2), w, StrokeCap.Round)
            drawLine(GlassyPalette.Background, Offset(size.width * 0.58f, size.height * 0.84f), Offset(size.width, size.height / 2), w, StrokeCap.Round)
        }
    }
}
