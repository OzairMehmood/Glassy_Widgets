package com.lumina.glasswidgets.app.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyRadius

internal val GlassyShapes: Shapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(GlassyRadius.Button),
    large = RoundedCornerShape(GlassyRadius.CardCompact),
    extraLarge = RoundedCornerShape(GlassyRadius.Card),
)
