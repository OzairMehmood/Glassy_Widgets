package com.lumina.glasswidgets.app.widget.di

import android.appwidget.AppWidgetManager
import android.content.Context
import com.lumina.glasswidgets.app.domain.design.InstalledWidgets
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.widget.install.WidgetPinner
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal object WidgetModule {
    @Provides
    fun provideInstalledWidgets(@ApplicationContext context: Context): InstalledWidgets = object : InstalledWidgets {
        override val isPinSupported get() = AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported
        override suspend fun requestPin(designId: String): PinOutcome = WidgetPinner.request(context, designId)
        override suspend fun refresh(designId: String) = ClockWidgetProvider.refreshDesign(context, designId)
        override suspend fun refreshInstance(appWidgetId: Int) =
            ClockWidgetProvider.refresh(context, AppWidgetManager.getInstance(context), appWidgetId)
        override suspend fun liveIds(): Set<Int> = AppWidgetManager.getInstance(context).getAppWidgetIds(ClockWidgetProvider.component(context)).toSet()
        override suspend fun refreshAll() = ClockWidgetProvider.refreshAll(context)
    }

    @Provides
    @javax.inject.Singleton
    fun providePhotoAssets(@ApplicationContext context: Context, repo: com.lumina.glasswidgets.app.domain.design.DesignRepository): com.lumina.glasswidgets.app.domain.design.PhotoAssets =
        com.lumina.glasswidgets.app.widget.photo.PhotoStore(context, repo, kotlinx.coroutines.Dispatchers.IO)

    @Provides
    fun provideInstalledApps(@ApplicationContext context: Context): com.lumina.glasswidgets.app.domain.design.InstalledApps =
        com.lumina.glasswidgets.app.widget.photo.InstalledAppsImpl(context, kotlinx.coroutines.Dispatchers.IO)
}
