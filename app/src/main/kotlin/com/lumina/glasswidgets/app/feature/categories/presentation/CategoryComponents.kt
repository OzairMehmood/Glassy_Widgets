package com.lumina.glasswidgets.app.feature.categories.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize

/** Compact top bar of both screens: a 48dp back target and a title. No bottom navigation on nested screens. */
@Composable
internal fun CategoryTopBar(title: String, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val back = stringResource(R.string.cats_back_cd)
    Row(modifier.fillMaxWidth().heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(GlassySize.MinTouchTarget).pressable(onClick = onBack).semantics { contentDescription = back }, contentAlignment = Alignment.Center) {
            GlyphIcon(Glyph.Arrow, colors.textPrimary, Modifier.rotate(180f))
        }
        Text(title, Modifier.weight(1f).padding(horizontal = 4.dp).semantics { heading() }, color = colors.textPrimary, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
    }
}

/** Filled call-to-action; a disabled one is dimmed and announced as disabled instead of silently doing nothing. */
@Composable
internal fun CtaButton(label: String, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val shape = RoundedCornerShape(16.dp)
    val base = modifier.heightIn(min = GlassySize.PrimaryButtonHeight).clip(shape)
    Box(
        if (enabled) base.background(colors.accent.copy(alpha = 0.2f)).border(1.dp, colors.accent, shape).pressable(role = Role.Button, onClick = onClick)
        else base.background(colors.card).border(1.dp, colors.cardBorder, shape).semantics { disabled() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label, Modifier.padding(horizontal = 20.dp, vertical = 12.dp), color = if (enabled) colors.accent else colors.textSecondary,
            fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
        )
    }
}

/** Centred explanation with an optional action; used for empty, no-match and not-found states. */
@Composable
internal fun StateCard(title: String, body: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) {
    val colors = homeColors()
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier.fillMaxWidth().clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape).padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(title, Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
        Text(body, color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        action()
    }
}
