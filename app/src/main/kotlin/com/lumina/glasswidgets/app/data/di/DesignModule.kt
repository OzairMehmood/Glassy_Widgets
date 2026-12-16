package com.lumina.glasswidgets.app.data.di

import android.content.Context
import com.lumina.glasswidgets.app.data.design.FileDesignStore
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import java.io.File
import javax.inject.Singleton

/** One store instance backs both design and binding contracts so they share a lock. */
@Module
@InstallIn(SingletonComponent::class)
internal object DesignModule {
    @Provides
    @Singleton
    fun provideStore(@ApplicationContext context: Context): FileDesignStore =
        FileDesignStore(File(context.filesDir, "glassy_designs"), Dispatchers.IO)

    @Provides
    fun provideDesigns(store: FileDesignStore): DesignRepository = store

    @Provides
    fun provideBindings(store: FileDesignStore): WidgetBindingRepository = store
}
