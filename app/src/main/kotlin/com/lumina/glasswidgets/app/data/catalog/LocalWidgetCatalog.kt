package com.lumina.glasswidgets.app.data.catalog

import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.TemplateLibrary
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository
import javax.inject.Inject
import javax.inject.Singleton

/** The bundled catalogue. Ids are permanent: favourites are stored by id. */
@Singleton
class LocalWidgetCatalog @Inject constructor() : WidgetCatalogRepository {
    override val templates: List<CatalogTemplate> = TemplateLibrary.templates
    override val popularIds: List<WidgetTemplateId> = TemplateLibrary.popularIds
}
