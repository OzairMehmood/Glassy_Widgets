package com.lumina.glasswidgets.app.domain.repository

import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId

/** The deterministic, bundled widget catalogue. No network, no analytics. */
interface WidgetCatalogRepository {
    val templates: List<CatalogTemplate>

    /** Editorially curated "popular" ids, in display order. Not derived from usage data. */
    val popularIds: List<WidgetTemplateId>
}
