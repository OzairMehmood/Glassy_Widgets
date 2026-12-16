package com.lumina.glasswidgets.app.data.di

import android.content.Context
import com.lumina.glasswidgets.app.data.weather.AndroidDeviceLocator
import com.lumina.glasswidgets.app.data.weather.CachedWeatherRepository
import com.lumina.glasswidgets.app.data.weather.OpenMeteoProvider
import com.lumina.glasswidgets.app.domain.weather.DeviceLocator
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.Dispatchers
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object WeatherModule {
    // noBackupFilesDir: cached forecasts name places and must not travel in device backups.
    @Provides
    @Singleton
    fun provideWeather(@ApplicationContext context: Context): WeatherRepository =
        CachedWeatherRepository(File(context.noBackupFilesDir, "weather"), OpenMeteoProvider(), Dispatchers.IO)

    @Provides
    fun provideLocator(@ApplicationContext context: Context): DeviceLocator = AndroidDeviceLocator(context)
}
