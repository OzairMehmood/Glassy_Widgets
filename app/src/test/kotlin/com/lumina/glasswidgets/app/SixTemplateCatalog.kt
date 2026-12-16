package com.lumina.glasswidgets.app

import com.lumina.glasswidgets.app.data.catalog.LocalWidgetCatalog
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository

/** The six templates that shipped first, in their original order: a small fixture for filter and screen-state tests. */
class SixTemplateCatalog : WidgetCatalogRepository {
    private val byId = LocalWidgetCatalog().templates.associateBy { it.id.value }
    override val templates = listOf("clock.aurora", "weather.crystal", "battery.mint", "calendar.frost", "clock.midnight", "music.lavender").map(byId::getValue)
    override val popularIds = templates.map { it.id }
}
