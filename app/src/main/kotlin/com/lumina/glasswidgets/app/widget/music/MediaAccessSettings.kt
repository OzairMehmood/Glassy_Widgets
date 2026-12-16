package com.lumina.glasswidgets.app.widget.music

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings

/** Android's notification-access page for this app, or the full list where there is none. False when neither opens. */
fun openMusicAccessSettings(context: Context): Boolean {
    val detail = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        Intent(Settings.ACTION_NOTIFICATION_LISTENER_DETAIL_SETTINGS)
            .putExtra(Settings.EXTRA_NOTIFICATION_LISTENER_COMPONENT_NAME, ComponentName(context, MediaAccessService::class.java).flattenToString())
    } else null
    // Some manufacturers lack the per-app page.
    return listOfNotNull(detail, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        .any { runCatching { context.startActivity(it) }.isSuccess }
}
