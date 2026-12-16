package com.lumina.glasswidgets.app.core.model.widget

/**
 * A browsable widget design in the local catalogue. Display metadata only: the rendering and
 * installation capability of a template belongs to the widget engine (`WidgetTemplate`).
 */
data class CatalogTemplate(
    val id: WidgetTemplateId,
    val name: String,
    val category: WidgetCategory,
    val size: WidgetSize,
    val material: GlassMaterial,
)
