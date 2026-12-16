package com.lumina.glasswidgets.app.widget.install

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.lumina.glasswidgets.app.domain.design.PinOutcome
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import com.lumina.glasswidgets.app.widget.provider.async
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import com.lumina.glasswidgets.app.widget.schedule.RefreshScheduler

object WidgetPinner {
    const val EXTRA_DESIGN = "com.lumina.glasswidgets.app.extra.PIN_DESIGN_ID"

    fun isSupported(context: Context) = AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

    suspend fun request(context: Context, designId: String): PinOutcome {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return PinOutcome.Unsupported
        val entry = context.widgetEntry()
        if (!entry.bindings().setPending(designId, System.currentTimeMillis())) return PinOutcome.AlreadyInProgress
        // The system fills in EXTRA_APPWIDGET_ID, so the PendingIntent must be mutable; the target is an explicit
        // component of this app.
        val cb = Intent(context, PinResultReceiver::class.java).putExtra(EXTRA_DESIGN, designId)
        val pi = PendingIntent.getBroadcast(context, designId.hashCode(), cb, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE)
        val ok = manager.requestPinAppWidget(ClockWidgetProvider.component(context), null, pi)
        if (!ok) { entry.bindings().clearPending(); return PinOutcome.Unsupported }
        return PinOutcome.Requested
    }
}

/** Receives the launcher's confirmation that the user actually placed the widget. */
class PinResultReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val designId = intent.getStringExtra(WidgetPinner.EXTRA_DESIGN)
        if (id == AppWidgetManager.INVALID_APPWIDGET_ID || designId == null) return
        async {
            val entry = context.widgetEntry()
            // Only bind a real, saved design; the confirmation is what the success screen waits for.
            if (entry.designs().get(designId) != null) {
                entry.bindings().bind(id, designId)
                ClockWidgetProvider.refresh(context, AppWidgetManager.getInstance(context), id)
                RefreshScheduler.reschedule(context)
            }
            entry.bindings().clearPending()
        }
    }
}
