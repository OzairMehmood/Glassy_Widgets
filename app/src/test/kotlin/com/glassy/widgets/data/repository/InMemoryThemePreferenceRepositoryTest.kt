package com.glassy.widgets.data.repository

import com.glassy.widgets.core.model.appearance.ThemeMode
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryThemePreferenceRepositoryTest {

    @Test
    fun `defaults to following the system theme`() = runTest {
        assertEquals(ThemeMode.SYSTEM, InMemoryThemePreferenceRepository().themeMode.first())
    }

    @Test
    fun `emits the most recently selected theme`() = runTest {
        val repository = InMemoryThemePreferenceRepository()

        repository.setThemeMode(ThemeMode.AMOLED)

        assertEquals(ThemeMode.AMOLED, repository.themeMode.first())
    }
}
