package com.lumina.glasswidgets.app.feature.onboarding.presentation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingPageTest {
    @Test
    fun `pages are Discover, Customize, Transform and only Transform is last`() {
        assertEquals(listOf("Discover", "Customize", "Transform"), OnboardingPage.entries.map { it.name })
        assertEquals(listOf(false, false, true), OnboardingPage.entries.map { it.isLast })
    }

    @Test
    fun `selecting a swatch changes only the swatch`() {
        val state = CustomizeDemoState().select(DemoSwatch.SoftRose)
        assertEquals(DemoSwatch.SoftRose, state.swatch)
        assertEquals(0.7f, state.opacity)
    }

    @Test
    fun `opacity updates and is clamped to 0 to 1`() {
        val state = CustomizeDemoState()
        assertEquals(0.4f, state.withOpacity(0.4f).opacity)
        assertEquals(1f, state.withOpacity(3f).opacity)
        assertEquals(0f, state.withOpacity(-1f).opacity)
    }

    @Test
    fun `default demo is Aurora Blue at 70 percent`() {
        assertEquals(CustomizeDemoState(DemoSwatch.AuroraBlue, 0.7f), CustomizeDemoState())
        assertTrue(DemoSwatch.entries.size == 4)
        assertFalse(DemoSwatch.entries.map { it.color }.toSet().size < 4)
    }
}
