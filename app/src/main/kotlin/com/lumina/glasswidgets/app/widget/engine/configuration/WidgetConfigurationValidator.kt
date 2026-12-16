package com.lumina.glasswidgets.app.widget.engine.configuration

import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.widget.engine.template.WidgetTemplate

/** Checks a [WidgetConfiguration] against the [WidgetTemplate] it customises. */
class WidgetConfigurationValidator {

    fun validate(configuration: WidgetConfiguration, template: WidgetTemplate): WidgetConfigurationValidation {
        val violations = buildList {
            if (configuration.templateId != template.id) {
                add(WidgetConfigurationViolation.TemplateMismatch(expected = template.id, actual = configuration.templateId))
            }
            if (configuration.size !in template.supportedSizes) {
                add(WidgetConfigurationViolation.UnsupportedSize(configuration.size))
            }
            if (configuration.material !in template.supportedMaterials) {
                add(WidgetConfigurationViolation.UnsupportedMaterial(configuration.material))
            }
            // `in` is false for NaN, so NaN is rejected as out of range.
            if (configuration.tintOpacity !in TINT_OPACITY_RANGE) {
                add(WidgetConfigurationViolation.TintOpacityOutOfRange(configuration.tintOpacity))
            }
            if (configuration.cornerRadiusDp !in CORNER_RADIUS_DP_RANGE) {
                add(WidgetConfigurationViolation.CornerRadiusOutOfRange(configuration.cornerRadiusDp))
            }
        }
        return if (violations.isEmpty()) {
            WidgetConfigurationValidation.Valid
        } else {
            WidgetConfigurationValidation.Invalid(violations)
        }
    }

    companion object {
        val TINT_OPACITY_RANGE: ClosedFloatingPointRange<Float> = 0f..1f

        /** Provisional limit pending design approval; launchers may clip further (RISK-010). */
        val CORNER_RADIUS_DP_RANGE: IntRange = 0..32
    }
}

sealed interface WidgetConfigurationValidation {
    data object Valid : WidgetConfigurationValidation

    data class Invalid(val violations: List<WidgetConfigurationViolation>) : WidgetConfigurationValidation
}

sealed interface WidgetConfigurationViolation {
    data class TemplateMismatch(val expected: WidgetTemplateId, val actual: WidgetTemplateId) : WidgetConfigurationViolation
    data class UnsupportedSize(val size: WidgetSize) : WidgetConfigurationViolation
    data class UnsupportedMaterial(val material: GlassMaterial) : WidgetConfigurationViolation
    data class TintOpacityOutOfRange(val value: Float) : WidgetConfigurationViolation
    data class CornerRadiusOutOfRange(val value: Int) : WidgetConfigurationViolation
}
