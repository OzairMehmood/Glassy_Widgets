package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignRulesTest {
    private val base = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, 1L, "a")

    @Test fun defaultIsValid() = assertEquals(emptyList<String>(), DesignRules.validate(base))

    @Test fun unsupportedKindAndSizeAreRejected() {
        assertTrue(DesignRules.validate(base.copy(kind = DesignKind.DEVICE_INFO)).isNotEmpty())
        assertTrue(DesignRules.validate(base.copy(size = DesignSize.W4H4)).isNotEmpty())
    }

    @Test fun nameAndRangesAreChecked() {
        assertTrue(DesignRules.validate(base.copy(name = " ")).isNotEmpty())
        assertTrue(DesignRules.validate(base.copy(glass = base.glass.copy(backgroundOpacity = Float.NaN))).isNotEmpty())
        assertTrue(DesignRules.validate(base.copy(text = base.text.copy(opacity = 0.1f))).isNotEmpty())
    }

    @Test fun sanitizeCoercesIntoRange() {
        val bad = base.copy(glass = base.glass.copy(cornerRadiusDp = 999, backgroundOpacity = Float.NaN))
        assertEquals(emptyList<String>(), DesignRules.validate(DesignRules.sanitize(bad)))
    }

    @Test fun everyMaterialPresetIsDistinctAndValid() {
        val specs = GlassMaterial.entries.map { GlassPresets.of(it) }
        assertEquals(GlassMaterial.entries.size, specs.map { it.copy(material = GlassMaterial.LIQUID) }.toSet().size)
        specs.forEach { assertEquals(emptyList<String>(), DesignRules.validate(base.copy(glass = it))) }
    }

    @Test fun applyingMaterialKeepsRadiusAndContent() {
        val custom = base.copy(glass = base.glass.copy(cornerRadiusDp = 12))
        val applied = GlassPresets.apply(custom.glass, GlassMaterial.NEON)
        assertEquals(12, applied.cornerRadiusDp)
        assertEquals(GlassMaterial.NEON, applied.material)
    }
}
