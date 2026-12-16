package com.lumina.glasswidgets.app.widget.engine.configuration

import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId

/**
 * User customisation applied to a [com.lumina.glasswidgets.app.widget.engine.template.WidgetTemplate].
 * Shared by the in-app preview and the home screen widget so both render the same result.
 * Construction is unchecked; use [WidgetConfigurationValidator] before persisting.
 */
data class WidgetConfiguration(
    val templateId: WidgetTemplateId,
    val size: WidgetSize,
    val material: GlassMaterial,
    /** Opacity of the glass tint layer, 0.0 (clear) to 1.0 (opaque). */
    val tintOpacity: Float,
    val cornerRadiusDp: Int,
)
