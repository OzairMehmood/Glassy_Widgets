package com.lumina.glasswidgets.app.widget.music

import android.content.ComponentName
import android.service.notification.NotificationListenerService
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.domain.music.MusicRules
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Exists only so Android grants media session access, and to redraw music widgets when playback changes.
 * It deliberately overrides no notification callback, and the manifest disables delivery of every notification type.
 */
class MediaAccessService : NotificationListenerService() {
    private var updates: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onListenerConnected() {
        val context = applicationContext
        val music = context.widgetEntry().music()
        updates?.cancel()
        updates = scope.launch {
            music.setListenerConnected(true)
            var drawn: MusicState? = null
            music.state.collect {
                delay(SETTLE_MILLIS) // players report a track change as several callbacks
                val now = music.state.value
                if (drawn?.let { d -> MusicRules.sameForWidget(d, now) } != true) {
                    ClockWidgetProvider.refreshMusic(context)
                    drawn = now
                }
            }
        }
    }

    override fun onListenerDisconnected() {
        updates?.cancel()
        val context = applicationContext
        scope.launch {
            context.widgetEntry().music().setListenerConnected(false) // also detects revoked access
            ClockWidgetProvider.refreshMusic(context)
        }
        // Ignored by the system when access was revoked.
        requestRebind(ComponentName(this, MediaAccessService::class.java))
    }

    private companion object {
        const val SETTLE_MILLIS = 300L
    }
}
