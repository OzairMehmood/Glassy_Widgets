package com.lumina.glasswidgets.app.feature.create.presentation.weather

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WeatherLayout
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.weather.WeatherContent
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.weather.WeatherFailure
import com.lumina.glasswidgets.app.widget.engine.data.BatteryReading
import com.lumina.glasswidgets.app.widget.render.WidgetBitmap
import com.lumina.glasswidgets.app.widget.render.sampleForecast
import java.time.ZonedDateTime

private fun design(size: DesignSize, layout: WeatherLayout) = DesignDefaults.blank(DesignKind.WEATHER, size, 0L, "p").let {
    it.with(it.weather.copy(place = WeatherPlace("Lahore", 31.55, 74.34, "Punjab", "Pakistan"), layout = layout))
}

@Composable
private fun Widget(size: DesignSize, layout: WeatherLayout, content: WeatherContent) {
    val bmp = WidgetBitmap.render(
        LocalContext.current, design(size, layout), size.widthDp, size.heightDp, 2f, ZonedDateTime.now(),
        BatteryReading(null, false), weather = content,
    )
    Image(bmp.asImageBitmap(), null, Modifier.padding(8.dp).size(size.widthDp.dp, size.heightDp.dp))
}

private fun ready(stale: Boolean) = WeatherContent.Ready(sampleForecast(System.currentTimeMillis()), stale)

@Preview(name = "Populated", heightDp = 700)
@Composable private fun Populated() = Column {
    Widget(DesignSize.W2H2, WeatherLayout.CURRENT, ready(false))
    Widget(DesignSize.W4H2, WeatherLayout.DAILY, ready(false))
    Widget(DesignSize.W4H4, WeatherLayout.DETAILED, ready(false))
}

@Preview(name = "Compact")
@Composable private fun Compact() = Column {
    Widget(DesignSize.W2H1, WeatherLayout.CURRENT, ready(false))
    Widget(DesignSize.W4H1, WeatherLayout.HOURLY, ready(false))
}

@Preview(name = "Expanded", heightDp = 600)
@Composable private fun Expanded() = Column {
    Widget(DesignSize.W4H4, WeatherLayout.HOURLY, ready(false))
    Widget(DesignSize.W4H4, WeatherLayout.DAILY, ready(false))
}

@Preview(name = "Stale and unavailable", heightDp = 500)
@Composable private fun Stale() = Column {
    Widget(DesignSize.W4H2, WeatherLayout.CURRENT, ready(true))
    Widget(DesignSize.W2H2, WeatherLayout.CURRENT, WeatherContent.Unavailable)
    Widget(DesignSize.W2H2, WeatherLayout.CURRENT, WeatherContent.NoLocation)
}

@Composable
private fun Controls(state: WeatherUiState) = GlassyTheme(darkTheme = true, amoled = false) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
        WeatherControls(design(DesignSize.W4H2, WeatherLayout.DETAILED), { _, _ -> }, state, WeatherActions())
    }
}

@Preview(name = "Controls loading", widthDp = 360, heightDp = 800, showBackground = true, backgroundColor = 0xFF090D16)
@Composable private fun Loading() = Controls(WeatherUiState(query = "Lah", searching = true, loading = true))

@Preview(name = "Controls error", widthDp = 360, heightDp = 800, showBackground = true, backgroundColor = 0xFF090D16)
@Composable private fun Failed() = Controls(WeatherUiState(query = "Lah", searchError = WeatherFailure.Offline, forecastError = WeatherFailure.RateLimited))

@Preview(name = "Controls large font", widthDp = 320, heightDp = 1200, fontScale = 2f, showBackground = true, backgroundColor = 0xFF090D16)
@Composable private fun LargeFont() = Controls(WeatherUiState())
