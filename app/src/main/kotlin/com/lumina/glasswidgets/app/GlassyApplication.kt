package com.lumina.glasswidgets.app

import com.lumina.glasswidgets.app.core.ads.Ads
import android.app.Application
import com.lumina.glasswidgets.app.domain.backup.BackupRepository
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class GlassyApplication : Application() {
    @Inject lateinit var photos: PhotoAssets
    @Inject lateinit var backups: BackupRepository

    override fun onCreate() {
        super.onCreate()
        Ads.fetchConfig(this)
        // Photos no saved design or draft references any more (replaced, deleted) are removed once per process start.
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            // An interrupted restore is undone first, so cleanup then sees the final set of designs.
            runCatching { backups.recover() }
            runCatching { photos.cleanup() }
        }
    }
}
