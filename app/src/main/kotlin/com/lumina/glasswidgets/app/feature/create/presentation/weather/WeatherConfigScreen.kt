package com.lumina.glasswidgets.app.feature.create.presentation.weather

import androidx.compose.runtime.Composable
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.presentation.ConfigRoute

/** Screen 26. */
@Composable
internal fun WeatherConfigRoute(designId: String, reduceMotion: Boolean, nav: CreateNavigator) =
    ConfigRoute(designId, R.string.weather_header, R.string.weather_heading, R.string.weather_intro, R.string.weather_continue, reduceMotion, nav) { d, edit, _, _ ->
        WeatherSection(d, edit)
    }
