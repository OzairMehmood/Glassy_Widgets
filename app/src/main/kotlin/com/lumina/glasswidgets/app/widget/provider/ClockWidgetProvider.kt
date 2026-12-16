package com.lumina.glasswidgets.app.widget.provider

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.util.Log
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.WidgetBindingRepository
import com.lumina.glasswidgets.app.widget.render.WidgetRenderer
import com.lumina.glasswidgets.app.widget.schedule.RefreshScheduler
import android.content.Intent
import com.lumina.glasswidgets.app.widget.config.WidgetConfigActivity
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

@EntryPoint
@InstallIn(SingletonComponent::class)
interface WidgetEntryPoint {
    fun designs(): DesignRepository
    fun bindings(): WidgetBindingRepository
    fun weather(): WeatherRepository
    fun music(): MusicRepository
}

internal fun Context.widgetEntry(): WidgetEntryPoint =
    EntryPointAccessors.fromApplication(applicationContext, WidgetEntryPoint::class.java)

/** Runs [block] off the main thread while keeping the receiver alive (goAsync gives ~10s). */
internal fun BroadcastReceiver.async(block: suspend () -> Unit) {
    val result = goAsync()
    CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
        try {
            block()
        } catch (e: Exception) {
            // A failed widget update must not take the whole app down.
            Log.e("GlassyWidgets", "Widget broadcast failed", e)
        } finally {
            result.finish()
        }
    }
}

/**
 * Digital Clock provider. Policy: each installed instance (appWidgetId) is bound to exactly one saved design.
 * An unbound new instance claims the design that started the pin request, else the latest saved design, else the default clock.
 * Time/date tick inside the host (TextClock), so updatePeriodMillis is 0 and no scheduler exists.
 */
class ClockWidgetProvider : AppWidgetProvider() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            // Date/time/locale/battery changes and our own inexact alarm. Some of these may not reach a manifest receiver on
            // API 26+ (implicit-broadcast limits); the system's periodic update and the alarm are the guaranteed paths.
            RefreshScheduler.ACTION, Intent.ACTION_DATE_CHANGED, Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_LOCALE_CHANGED, Intent.ACTION_BATTERY_LOW, Intent.ACTION_BATTERY_OKAY,
            Intent.ACTION_POWER_CONNECTED, Intent.ACTION_POWER_DISCONNECTED ->
                async { refreshAll(context) }
            ACTION_WEATHER_REFRESH -> {
                val id = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
                async { manualWeatherRefresh(context, id) }
            }
            else -> super.onReceive(context, intent)
        }
    }

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        async { ids.forEach { refresh(context, manager, it) }; fetchWeather(context, manager, ids); RefreshScheduler.reschedule(context) }
    }

    override fun onAppWidgetOptionsChanged(context: Context, manager: AppWidgetManager, id: Int, options: Bundle) {
        async { refresh(context, manager, id) }
    }

    override fun onDeleted(context: Context, ids: IntArray) {
        async { val b = context.widgetEntry().bindings(); ids.forEach { b.unbind(it) }; RefreshScheduler.reschedule(context) }
    }

    override fun onRestored(context: Context, oldIds: IntArray, newIds: IntArray) {
        async { val b = context.widgetEntry().bindings(); oldIds.zip(newIds).forEach { (o, n) -> b.remap(o, n) } }
    }

    companion object {
        private const val FALLBACK_NAME = "Clock"
        const val ACTION_WEATHER_REFRESH = "com.lumina.glasswidgets.app.action.REFRESH_WEATHER"

        /** Draws from the cache first (above), then redraws the weather widgets whose forecast was older than 25 minutes. */
        private suspend fun fetchWeather(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val entry = context.widgetEntry()
            ids.forEach { id ->
                val design = entry.bindings().designIdFor(id)?.let { entry.designs().get(it) } ?: return@forEach
                val places = design.parts().filter { it.kind == DesignKind.WEATHER }.mapNotNull { it.weather.place }
                if (places.isEmpty()) return@forEach
                places.forEach { entry.weather().refresh(it, 25 * 60_000L) }
                refresh(context, manager, id)
            }
        }

        /** The repository rate-limits, so repeated taps (or a hostile broadcast) cost at most one request per 2 minutes. */
        private suspend fun manualWeatherRefresh(context: Context, id: Int) {
            val entry = context.widgetEntry()
            val designId = entry.bindings().designIdFor(id) ?: return
            val place = entry.designs().get(designId)?.weather?.place ?: return
            entry.weather().refresh(place, WeatherRepository.MANUAL_MIN_AGE_MILLIS)
            refresh(context, AppWidgetManager.getInstance(context), id)
        }

        suspend fun refresh(context: Context, manager: AppWidgetManager, id: Int) {
            val entry = context.widgetEntry()
            val now = System.currentTimeMillis()
            var designId = entry.bindings().designIdFor(id)
            if (designId == null) {
                // A pin request names the design; otherwise the configuration activity (WidgetConfigActivity) binds one.
                designId = entry.bindings().claimPending(now)
                if (designId != null) entry.bindings().bind(id, designId)
            }
            if (designId == null) { manager.updateAppWidget(id, placeholder(context, id)); return }
            // Missing/deleted design: never leave the widget undefined, show the default clock.
            val design: WidgetDesign = entry.designs().get(designId)
                ?: DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, now, "default")
                    .copy(name = FALLBACK_NAME)
            val o = manager.getAppWidgetOptions(id)
            // The options hold a range: portrait is min width x max height, landscape is max width x min height.
            val portrait = context.resources.configuration.orientation != Configuration.ORIENTATION_LANDSCAPE
            val w = o.getInt(if (portrait) AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH else AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0)
                .takeIf { it > 0 } ?: design.size.widthDp
            val h = o.getInt(if (portrait) AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT else AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0)
                .takeIf { it > 0 } ?: design.size.heightDp
            manager.updateAppWidget(id, WidgetRenderer.build(context, design, id, w, h))
        }

        /** Re-renders every instance bound to [designId] (call after saving an edit). */
        suspend fun refreshDesign(context: Context, designId: String) {
            val manager = AppWidgetManager.getInstance(context)
            context.widgetEntry().bindings().widgetIdsFor(designId).forEach { refresh(context, manager, it) }
            RefreshScheduler.reschedule(context)
        }

        suspend fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(component(context)).forEach { refresh(context, manager, it) }
            RefreshScheduler.reschedule(context)
        }

        /** Redraws widgets that show music only, when playback changes. */
        suspend fun refreshMusic(context: Context) {
            val entry = context.widgetEntry()
            val manager = AppWidgetManager.getInstance(context)
            manager.getAppWidgetIds(component(context)).forEach { id ->
                val designId = entry.bindings().designIdFor(id) ?: return@forEach
                if (entry.designs().get(designId)?.parts()?.any { it.kind == DesignKind.MUSIC } == true) refresh(context, manager, id)
            }
        }

        /** Shown while no design is bound (added from the picker, waiting for the configuration screen). */
        private fun placeholder(context: Context, id: Int): android.widget.RemoteViews {
            val rv = android.widget.RemoteViews(context.packageName, com.lumina.glasswidgets.app.R.layout.widget_bitmap)
            val bmp = com.lumina.glasswidgets.app.widget.render.GlassBackground.render(
                com.lumina.glasswidgets.app.domain.design.GlassPresets.of(com.lumina.glasswidgets.app.core.model.widget.GlassMaterial.FROSTED), 110, 110, context.resources.displayMetrics.density)
            val text = context.getString(com.lumina.glasswidgets.app.R.string.widget_choose_design)
            val p = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply { color = 0xFF1B2230.toInt(); textSize = bmp.width / 9f }
            android.graphics.Canvas(bmp).drawText(android.text.TextUtils.ellipsize(text, android.text.TextPaint(p), bmp.width * 0.9f, android.text.TextUtils.TruncateAt.END).toString(), bmp.width * 0.05f, bmp.height / 2f, p)
            rv.setImageViewBitmap(com.lumina.glasswidgets.app.R.id.widget_content, bmp)
            rv.setContentDescription(com.lumina.glasswidgets.app.R.id.widget_content, text)
            val i = Intent(context, WidgetConfigActivity::class.java).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            rv.setOnClickPendingIntent(com.lumina.glasswidgets.app.R.id.widget_root, android.app.PendingIntent.getActivity(context, id, i, android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE))
            return rv
        }

        fun component(context: Context) = ComponentName(context, ClockWidgetProvider::class.java)
    }
}
