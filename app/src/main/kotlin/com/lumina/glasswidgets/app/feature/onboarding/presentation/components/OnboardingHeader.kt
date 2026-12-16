package com.lumina.glasswidgets.app.feature.onboarding.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize

/** Wordmark (decorative branding) on the leading side, Skip on the trailing side. */
@Composable
internal fun OnboardingHeader(onSkip: () -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            buildAnnotatedString {
                append(stringResource(R.string.brand_wordmark))
                withStyle(SpanStyle(color = GlassyPalette.IceMint)) { append(".") }
            },
            Modifier.weight(1f).padding(vertical = 12.dp),
            color = GlassyPalette.TextPrimary,
            fontSize = 21.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
        Box(
            Modifier
                .heightIn(min = GlassySize.MinTouchTarget)
                .widthIn(min = GlassySize.MinTouchTarget)
                .clickable(role = Role.Button, onClick = onSkip),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(stringResource(R.string.onboarding_skip), color = GlassyPalette.TextSecondary, fontSize = 14.sp)
        }
    }
}
