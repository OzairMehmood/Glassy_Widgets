package com.glassy.widgets.widget.engine.template

import com.glassy.widgets.core.model.widget.GlassMaterial
import com.glassy.widgets.core.model.widget.WidgetCategory
import com.glassy.widgets.core.model.widget.WidgetSize
import com.glassy.widgets.core.model.widget.WidgetTemplateId
import org.junit.Test

class WidgetTemplateTest {

    @Test(expected = IllegalArgumentException::class)
    fun `template must support at least one size`() {
        WidgetTemplate(
            id = WidgetTemplateId("clock.empty"),
            category = WidgetCategory.CLOCK,
            supportedSizes = emptySet(),
            supportedMaterials = setOf(GlassMaterial.LIQUID),
            defaultMaterial = GlassMaterial.LIQUID,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `default material must be one of the supported materials`() {
        WidgetTemplate(
            id = WidgetTemplateId("clock.mismatch"),
            category = WidgetCategory.CLOCK,
            supportedSizes = setOf(WidgetSize.SMALL),
            supportedMaterials = setOf(GlassMaterial.LIQUID),
            defaultMaterial = GlassMaterial.NEON,
        )
    }

    @Test(expected = IllegalArgumentException::class)
    fun `blank template id is rejected`() {
        WidgetTemplateId("  ")
    }
}
