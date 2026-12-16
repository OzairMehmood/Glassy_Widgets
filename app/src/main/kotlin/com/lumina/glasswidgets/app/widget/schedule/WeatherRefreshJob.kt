package com.lumina.glasswidgets.app.widget.schedule

import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.util.Log
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.widget.engine.data.WeatherMath
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * One periodic, network-constrained job for all weather widgets (platform JobScheduler, so no new dependency).
 * The system decides the real timing (Doze, standby buckets). It is not persisted across reboot: the launcher's
 * APPWIDGET_UPDATE after boot re-arms it.
 */
class WeatherRefreshJob : JobService() {
    private var work: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        work = CoroutineScope(Dispatchers.Default).launch {
            try {
                run(applicationContext)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("GlassyWidgets", "Weather refresh failed", e)
            } finally {
                jobFinished(params, false)
            }
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        work?.cancel()
        return false
    }

    private suspend fun run(context: Context) {
        val entry = context.widgetEntry()
        val widgets = entry.bindings().bindings.first().mapNotNull { (id, designId) ->
            entry.designs().get(designId)?.takeIf { d -> d.parts().any { it.kind == DesignKind.WEATHER } }?.let { id to it }
        }
        // Slightly under the interval, so an early run still fetches. Same place = one request.
        val minAge = ((WeatherMath.intervalMinutes(widgets.map { it.second }) ?: return) - 5) * 60_000L
        widgets.flatMap { it.second.parts() }.filter { it.kind == DesignKind.WEATHER }.mapNotNull { it.weather.place }.distinctBy { it.key }.forEach { entry.weather().refresh(it, minAge) }
        val manager = AppWidgetManager.getInstance(context)
        // Not refreshAll(): that would reschedule, and with no cache ask for another immediate run.
        widgets.forEach { ClockWidgetProvider.refresh(context, manager, it.first) }
    }

    companion object {
        private const val PERIODIC = 4101
        private const val NOW = 4102

        /** Arms, re-times or cancels the job to match the installed weather widgets. */
        fun sync(context: Context, installed: List<WidgetDesign>) {
            val jobs = context.getSystemService(JobScheduler::class.java) ?: return
            val minutes = WeatherMath.intervalMinutes(installed)
            if (minutes == null) { jobs.cancel(PERIODIC); jobs.cancel(NOW); return }
            val service = ComponentName(context, WeatherRefreshJob::class.java)
            val period = minutes * 60_000L
            // Re-scheduling restarts the period, so only do it when the interval changed.
            if (jobs.getPendingJob(PERIODIC)?.intervalMillis != period) {
                jobs.schedule(JobInfo.Builder(PERIODIC, service).setPeriodic(period).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build())
            }
            val cache = context.widgetEntry().weather()
            val missing = installed.flatMap { it.parts() }.any { d -> d.kind == DesignKind.WEATHER && d.weather.place?.let { cache.cached(it) == null } == true }
            if (missing && jobs.getPendingJob(NOW) == null) {
                jobs.schedule(JobInfo.Builder(NOW, service).setMinimumLatency(0).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).build())
            }
        }
    }
}
