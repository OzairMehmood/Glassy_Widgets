package com.lumina.glasswidgets.app.widget.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.lumina.glasswidgets.app.widget.engine.data.RefreshPlanner
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.ZoneId

/**
 * One inexact alarm, only while a calendar or countdown widget is installed, set to the next moment its text can change.
 * No permission, no exact alarms, no WorkManager (weather uses [WeatherRefreshJob]). Doze may delay it; the system's own widget update also redraws.
 */
object RefreshScheduler {
    const val ACTION = "com.lumina.glasswidgets.app.action.REFRESH_WIDGETS"

    suspend fun reschedule(context: Context) {
        val entry = context.widgetEntry()
        val ids = entry.bindings().bindings.first().values.toSet()
        val designs = ids.mapNotNull { entry.designs().get(it) }
        WeatherRefreshJob.sync(context, designs)
        val next = RefreshPlanner.nextRefresh(designs, Instant.now(), ZoneId.systemDefault())
        val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pi = PendingIntent.getBroadcast(
            context, 0, Intent(context, ClockWidgetProvider::class.java).setAction(ACTION),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        if (next == null) am.cancel(pi) else am.set(AlarmManager.RTC, next.toEpochMilli(), pi)
    }
}
