package com.lumina.glasswidgets.app.widget.engine.configuration

import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.widget.engine.template.WidgetTemplate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetConfigurationValidatorTest {

    private val validator = WidgetConfigurationValidator()

    private val template = WidgetTemplate(
        id = WidgetTemplateId("clock.minimal"),
        category = WidgetCategory.CLOCK,
        supportedSizes = setOf(WidgetSize.SMALL, WidgetSize.MEDIUM),
        supportedMaterials = setOf(GlassMaterial.LIQUID, GlassMaterial.FROSTED),
        defaultMaterial = GlassMaterial.LIQUID,
    )

    private val validConfiguration = WidgetConfiguration(
        templateId = template.id,
        size = WidgetSize.SMALL,
        material = GlassMaterial.FROSTED,
        tintOpacity = 0.4f,
        cornerRadiusDp = 24,
    )

    private fun violationsOf(configuration: WidgetConfiguration): List<WidgetConfigurationViolation> =
        when (val result = validator.validate(configuration, template)) {
            WidgetConfigurationValidation.Valid -> emptyList()
            is WidgetConfigurationValidation.Invalid -> result.violations
        }

    @Test
    fun `configuration within template limits is valid`() {
        assertEquals(WidgetConfigurationValidation.Valid, validator.validate(validConfiguration, template))
    }

    @Test
    fun `range boundaries are inclusive`() {
        val lower = validConfiguration.copy(tintOpacity = 0f, cornerRadiusDp = 0)
        val upper = validConfiguration.copy(tintOpacity = 1f, cornerRadiusDp = 32)
        assertEquals(WidgetConfigurationValidation.Valid, validator.validate(lower, template))
        assertEquals(WidgetConfigurationValidation.Valid, validator.validate(upper, template))
    }

    @Test
    fun `size not offered by the template is rejected`() {
        assertEquals(
            listOf(WidgetConfigurationViolation.UnsupportedSize(WidgetSize.LARGE)),
            violationsOf(validConfiguration.copy(size = WidgetSize.LARGE)),
        )
    }

    @Test
    fun `material not offered by the template is rejected`() {
        assertEquals(
            listOf(WidgetConfigurationViolation.UnsupportedMaterial(GlassMaterial.NEON)),
            violationsOf(validConfiguration.copy(material = GlassMaterial.NEON)),
        )
    }

    @Test
    fun `tint opacity outside zero to one is rejected`() {
        assertEquals(
            listOf(WidgetConfigurationViolation.TintOpacityOutOfRange(1.5f)),
            violationsOf(validConfiguration.copy(tintOpacity = 1.5f)),
        )
        assertEquals(
            listOf(WidgetConfigurationViolation.TintOpacityOutOfRange(-0.1f)),
            violationsOf(validConfiguration.copy(tintOpacity = -0.1f)),
        )
    }

    @Test
    fun `NaN tint opacity is rejected`() {
        val violations = violationsOf(validConfiguration.copy(tintOpacity = Float.NaN))
        assertEquals(1, violations.size)
        assertTrue(violations.single() is WidgetConfigurationViolation.TintOpacityOutOfRange)
    }

    @Test
    fun `corner radius outside the allowed range is rejected`() {
        assertEquals(
            listOf(WidgetConfigurationViolation.CornerRadiusOutOfRange(33)),
            violationsOf(validConfiguration.copy(cornerRadiusDp = 33)),
        )
    }

    @Test
    fun `configuration for another template is rejected`() {
        val other = WidgetTemplateId("weather.compact")
        assertEquals(
            listOf(WidgetConfigurationViolation.TemplateMismatch(expected = template.id, actual = other)),
            violationsOf(validConfiguration.copy(templateId = other)),
        )
    }

    @Test
    fun `all violations are reported together`() {
        val invalid = validConfiguration.copy(
            size = WidgetSize.WIDE,
            material = GlassMaterial.LUXURY,
            tintOpacity = 2f,
            cornerRadiusDp = -1,
        )
        assertEquals(
            listOf(
                WidgetConfigurationViolation.UnsupportedSize(WidgetSize.WIDE),
                WidgetConfigurationViolation.UnsupportedMaterial(GlassMaterial.LUXURY),
                WidgetConfigurationViolation.TintOpacityOutOfRange(2f),
                WidgetConfigurationViolation.CornerRadiusOutOfRange(-1),
            ),
            violationsOf(invalid),
        )
    }
}
