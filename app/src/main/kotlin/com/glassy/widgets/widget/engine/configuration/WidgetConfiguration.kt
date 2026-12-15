package com.glassy.widgets.widget.engine.configuration

import com.glassy.widgets.core.model.widget.GlassMaterial
import com.glassy.widgets.core.model.widget.WidgetSize
import com.glassy.widgets.core.model.widget.WidgetTemplateId

/**
 * User customisation applied to a [com.glassy.widgets.widget.engine.template.WidgetTemplate].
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
