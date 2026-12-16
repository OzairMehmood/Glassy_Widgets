package com.lumina.glasswidgets.app.data.di

import android.content.Context
import android.provider.DocumentsContract
import androidx.core.net.toUri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.lumina.glasswidgets.app.data.backup.BackupDocuments
import com.lumina.glasswidgets.app.data.backup.FileBackupRepository
import com.lumina.glasswidgets.app.domain.backup.BackupRepository
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import com.lumina.glasswidgets.app.domain.repository.ThemePreferenceRepository
import com.lumina.glasswidgets.app.widget.render.PhotoFiles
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
internal object BackupModule {
    @Provides
    @Singleton
    fun provideBackup(
        @ApplicationContext context: Context,
        designs: DesignRepository,
        favourites: FavouriteTemplatesRepository,
        themes: ThemePreferenceRepository,
        log: DataStore<Preferences>,
    ): BackupRepository = FileBackupRepository(
        designs, favourites, themes, log,
        object : BackupDocuments {
            private val resolver = context.contentResolver
            override fun input(uri: String) = resolver.openInputStream(uri.toUri())
            // "wt" truncates when the user picked an existing file.
            override fun output(uri: String) = resolver.openOutputStream(uri.toUri(), "wt")
            override fun delete(uri: String) {
                DocumentsContract.deleteDocument(resolver, uri.toUri())
            }
        },
        PhotoFiles.dir(context),
        File(context.cacheDir, "restore"),
        File(context.noBackupFilesDir, "restore.journal"),
        Dispatchers.IO,
    )
}
