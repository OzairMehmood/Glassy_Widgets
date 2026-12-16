package com.lumina.glasswidgets.app.data.di

import com.lumina.glasswidgets.app.data.catalog.LocalWidgetCatalog
import com.lumina.glasswidgets.app.data.repository.DataStoreFavouriteTemplatesRepository
import com.lumina.glasswidgets.app.data.repository.DataStoreOnboardingStateRepository
import com.lumina.glasswidgets.app.data.repository.DataStoreThemePreferenceRepository
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.domain.repository.OnboardingStateRepository
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository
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
        implementation: DataStoreThemePreferenceRepository,
    ): ThemePreferenceRepository

    @Binds
    @Singleton
    abstract fun bindOnboardingStateRepository(
        implementation: DataStoreOnboardingStateRepository,
    ): OnboardingStateRepository

    @Binds
    @Singleton
    abstract fun bindFavouriteTemplatesRepository(
        implementation: DataStoreFavouriteTemplatesRepository,
    ): FavouriteTemplatesRepository

    @Binds
    @Singleton
    abstract fun bindWidgetCatalogRepository(
        implementation: LocalWidgetCatalog,
    ): WidgetCatalogRepository
}
