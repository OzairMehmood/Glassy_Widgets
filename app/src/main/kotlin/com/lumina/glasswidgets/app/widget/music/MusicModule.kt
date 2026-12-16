package com.lumina.glasswidgets.app.widget.music

import android.content.ComponentName
import android.content.Context
import com.lumina.glasswidgets.app.data.music.AndroidMusicRepository
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Lives here, not in data.di, because it names the listener service. */
@Module
@InstallIn(SingletonComponent::class)
object MusicModule {
    @Provides
    @Singleton
    fun musicRepository(@ApplicationContext context: Context): MusicRepository =
        AndroidMusicRepository(context, ComponentName(context, MediaAccessService::class.java))
}
