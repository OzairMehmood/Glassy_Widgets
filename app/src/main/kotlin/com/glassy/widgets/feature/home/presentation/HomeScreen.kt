package com.glassy.widgets.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.glassy.widgets.core.designsystem.theme.GlassyTheme
import com.glassy.widgets.core.designsystem.tokens.GlassySpacing
import com.glassy.widgets.R

/**
 * TEMPORARY technical smoke-test destination proving the module, theme and
 * navigation wiring. Not an approved production Home design (audit.md AUD-005).
 * It has no state, so it has no ViewModel yet.
 */
@Composable
internal fun HomeRoute(modifier: Modifier = Modifier) {
    HomeScreen(modifier = modifier)
}

@Composable
internal fun HomeScreen(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = GlassySpacing.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(GlassySpacing.XSmall, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.feature_home_smoke_title),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.feature_home_smoke_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Preview(name = "Light")
@Composable
private fun HomeScreenLightPreview() {
    GlassyTheme(darkTheme = false) { HomeScreen() }
}

@Preview(name = "AMOLED")
@Composable
private fun HomeScreenAmoledPreview() {
    GlassyTheme(darkTheme = true, amoled = true) { HomeScreen() }
}
