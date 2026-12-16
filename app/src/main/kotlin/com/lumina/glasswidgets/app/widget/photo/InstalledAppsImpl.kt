package com.lumina.glasswidgets.app.widget.photo

import android.content.Context
import android.content.Intent
import com.lumina.glasswidgets.app.domain.design.AppEntry
import com.lumina.glasswidgets.app.domain.design.InstalledApps
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

/** Lists launchable apps through a <queries> LAUNCHER intent; QUERY_ALL_PACKAGES is not used. */
class InstalledAppsImpl(private val context: Context, private val io: CoroutineDispatcher) : InstalledApps {
    override suspend fun launchable(): List<AppEntry> = withContext(io) {
        val pm = context.packageManager
        pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
            .map { AppEntry(it.activityInfo.packageName, it.loadLabel(pm).toString()) }
            .filter { it.packageName != context.packageName }
            .distinctBy { it.packageName }
            .sortedBy { it.label.lowercase() }
    }
}
