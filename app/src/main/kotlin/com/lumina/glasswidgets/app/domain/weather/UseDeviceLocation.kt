package com.lumina.glasswidgets.app.domain.weather

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.FusionRules
import javax.inject.Inject

/** True when the widget shows weather somewhere and no city has been chosen for it. */
fun WidgetDesign.needsPlace(): Boolean = parts().any { it.kind == DesignKind.WEATHER && it.weather.place == null }

/** Gives every weather part without a city [place]; chosen cities are never replaced. */
fun WidgetDesign.withPlace(place: WeatherPlace): WidgetDesign {
    fun WidgetDesign.fill() = if (weather.place == null) with(weather.copy(place = place)) else this
    if (kind == DesignKind.WEATHER) return fill()
    if (kind != DesignKind.FUSION) return this
    return fusion.components.filter { it.kind == DesignKind.WEATHER }.fold(this) { d, c -> FusionRules.edit(d, c.id) { it.fill() } }
}

/**
 * A weather widget added without a city uses the phone's approximate location, so it shows weather at once. Runs only
 * in the foreground, after the location permission was asked for; without it the widget asks for a city instead.
 */
class UseDeviceLocation @Inject constructor(
    private val designs: DesignRepository,
    private val locator: DeviceLocator,
    private val weather: WeatherRepository,
) {
    suspend operator fun invoke(designId: String, placeName: String) {
        val design = designs.get(designId)?.takeIf { it.needsPlace() } ?: return
        val found = locator.locate() as? LocationResult.Found ?: return
        val place = WeatherPlace(placeName, found.lat, found.lon, "", "", true)
        if (designs.save(design.withPlace(place)).isSuccess) weather.refresh(place)
    }
}
