package com.lumina.glasswidgets.app.widget.music

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.domain.design.FusionRules
import com.lumina.glasswidgets.app.domain.music.MusicRules
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import com.lumina.glasswidgets.app.widget.provider.async
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import kotlinx.coroutines.delay

/** Widget button taps. Not exported, so only PendingIntents we created can reach it. */
class MusicCommandReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val player = intent.getStringExtra(EXTRA_PLAYER) ?: return
        val command = MusicCommand.entries.firstOrNull { it.name == intent.getStringExtra(EXTRA_COMMAND) } ?: return
        val component = intent.getStringExtra(EXTRA_COMPONENT)
        val app = context.applicationContext
        async {
            val entry = app.widgetEntry()
            val bound = entry.bindings().designIdFor(id)?.let { entry.designs().get(it) } ?: return@async
            // A Fusion button names its component, so it is checked against that component's own player choice.
            val design = (if (component == null) bound else FusionRules.part(bound, component))?.takeIf { it.kind == DesignKind.MUSIC } ?: return@async
            val music = entry.music()
            // A button drawn for one player never controls another.
            if (MusicRules.mayRoute(music.refresh(), design.music, player, command)) music.send(player, command)
            delay(SETTLE_MILLIS)
            // Redraws whatever the player now reports; nothing is assumed to have worked.
            ClockWidgetProvider.refresh(app, AppWidgetManager.getInstance(app), id)
        }
    }

    companion object {
        private const val EXTRA_PLAYER = "player"
        private const val EXTRA_COMPONENT = "component"
        private const val EXTRA_COMMAND = "command"
        private const val SETTLE_MILLIS = 700L

        fun pendingIntent(context: Context, widgetId: Int, player: String, command: MusicCommand, component: String? = null): PendingIntent {
            val i = Intent(context, MusicCommandReceiver::class.java)
                // The data URI keeps one PendingIntent per widget and button.
                .setData("glassy-music://widget/$widgetId/${component.orEmpty()}/${command.name}".toUri())
                .putExtra(EXTRA_COMPONENT, component)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, widgetId)
                .putExtra(EXTRA_PLAYER, player)
                .putExtra(EXTRA_COMMAND, command.name)
            return PendingIntent.getBroadcast(context, 0, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
    }
}
