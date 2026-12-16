package com.lumina.glasswidgets.app.widget.engine.template

import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId

/**
 * Data-driven definition of a widget design. Templates are data, not code:
 * the long-term catalogue of ~100 templates is expressed as instances of this
 * type and rendered by shared renderers (see docs/ARCHITECTURE.md §8).
 */
data class WidgetTemplate(
    val id: WidgetTemplateId,
    val category: WidgetCategory,
    val supportedSizes: Set<WidgetSize>,
    val supportedMaterials: Set<GlassMaterial>,
    val defaultMaterial: GlassMaterial,
    val capabilities: Set<WidgetCapability> = emptySet(),
    val schemaVersion: Int = 1,
) {
    init {
        require(supportedSizes.isNotEmpty()) { "Template ${id.value} must support at least one size" }
        require(defaultMaterial in supportedMaterials) {
            "Template ${id.value} default material $defaultMaterial is not in its supported materials"
        }
        require(schemaVersion >= 1) { "Template ${id.value} schemaVersion must be >= 1" }
    }
}
