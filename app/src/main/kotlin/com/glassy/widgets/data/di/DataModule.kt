package com.glassy.widgets.data.di

import com.glassy.widgets.data.repository.InMemoryThemePreferenceRepository
import com.glassy.widgets.domain.repository.ThemePreferenceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Binds domain repository contracts to their :data implementations. */
@Module
@InstallIn(SingletonComponent::class)
internal abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindThemePreferenceRepository(
        implementation: InMemoryThemePreferenceRepository,
    ): ThemePreferenceRepository
}
