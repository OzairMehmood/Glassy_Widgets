package com.lumina.glasswidgets.app.widget.render

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.widget.provider.ClockWidgetProvider
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.os.BatteryManager
import android.text.TextPaint
import android.text.TextUtils
import android.view.View
import android.widget.RemoteViews
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.drawable.toBitmap
import com.lumina.glasswidgets.app.MainActivity
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.HandTone
import com.lumina.glasswidgets.app.core.model.design.IconShape
import com.lumina.glasswidgets.app.core.model.design.ShortcutLayout
import com.lumina.glasswidgets.app.core.model.design.TapAction
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.domain.music.MusicRules
import com.lumina.glasswidgets.app.widget.music.MusicCommandReceiver
import android.view.Gravity
import com.lumina.glasswidgets.app.core.model.design.shortcuts
import com.lumina.glasswidgets.app.widget.engine.data.BatteryReading
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** Single entry point used by the provider: picks the renderer for the design's category. */
object WidgetRenderer {
    suspend fun build(context: Context, d: WidgetDesign, id: Int, widthDp: Int, heightDp: Int): RemoteViews = when (d.kind) {
        DesignKind.FUSION -> FusionRenderer.build(context, d, id, widthDp, heightDp)
        DesignKind.ANALOG_CLOCK -> buildAnalog(context, d, id, widthDp, heightDp)
        DesignKind.APP_SHORTCUTS -> buildShortcuts(context, d, id, widthDp, heightDp)
        DesignKind.WEATHER -> buildWeather(context, d, id, widthDp, heightDp)
        DesignKind.MUSIC -> buildMusic(context, d, id, widthDp, heightDp)
        DesignKind.BATTERY, DesignKind.CALENDAR, DesignKind.PHOTO, DesignKind.NOTES, DesignKind.COUNTDOWN -> buildBitmap(context, d, id, widthDp, heightDp)
        else -> ClockWidgetRenderer.build(context, d, id, widthDp, heightDp)
    }

    fun readBattery(context: Context): BatteryReading {
        // Sticky broadcast: readable without a permission or a registered receiver.
        val i = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return BatteryReading(null, false)
        return BatteryReading.from(i.getIntExtra(BatteryManager.EXTRA_LEVEL, -1), i.getIntExtra(BatteryManager.EXTRA_SCALE, -1),
            i.getIntExtra(BatteryManager.EXTRA_STATUS, -1), i.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0))
    }

    private fun buildBitmap(context: Context, d: WidgetDesign, id: Int, w: Int, h: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_bitmap)
        val battery = if (d.kind == DesignKind.BATTERY) readBattery(context) else BatteryReading(null, false)
        rv.setImageViewBitmap(R.id.widget_content, WidgetBitmap.render(context, d, w, h, context.resources.displayMetrics.density, ZonedDateTime.now(ZoneId.systemDefault()), battery))
        rv.setContentDescription(R.id.widget_content, WidgetBitmap.describe(context, d, battery))
        WidgetTap.attach(context, rv, d, id)
        return rv
    }

    private fun buildWeather(context: Context, d: WidgetDesign, id: Int, w: Int, h: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_weather)
        val content = weatherContent(d, context.widgetEntry().weather())
        rv.setImageViewBitmap(R.id.widget_content, WidgetBitmap.render(context, d, w, h, context.resources.displayMetrics.density,
            ZonedDateTime.now(ZoneId.systemDefault()), BatteryReading(null, false), weather = content))
        rv.setContentDescription(R.id.widget_content, WidgetBitmap.describeWeather(context, d, content))
        WidgetTap.attach(context, rv, d, id)
        val refreshable = d.weather.place != null
        rv.setInt(R.id.widget_refresh_box, "setGravity", if (h < 70) Gravity.CENTER_VERTICAL or Gravity.END else Gravity.TOP or Gravity.END)
        rv.setViewVisibility(R.id.widget_refresh, if (refreshable) View.VISIBLE else View.GONE)
        if (refreshable) {
            val i = Intent(context, ClockWidgetProvider::class.java).setAction(ClockWidgetProvider.ACTION_WEATHER_REFRESH)
                .putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id)
            rv.setOnClickPendingIntent(R.id.widget_refresh, PendingIntent.getBroadcast(context, id, i, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        }
        return rv
    }

    private val musicButtonIds = intArrayOf(R.id.music_button_0, R.id.music_button_1, R.id.music_button_2)

    internal fun buildMusic(context: Context, d: WidgetDesign, id: Int, w: Int, h: Int, component: String? = null): RemoteViews {
        val rv = RemoteViews(context.packageName, R.layout.widget_music)
        val content = MusicRules.content(context.widgetEntry().music().refresh(), d.music)
        rv.setImageViewBitmap(R.id.widget_content, WidgetBitmap.render(context, d, w, h, context.resources.displayMetrics.density,
            ZonedDateTime.now(ZoneId.systemDefault()), BatteryReading(null, false), music = content, drawButtons = false))
        rv.setContentDescription(R.id.widget_content, WidgetBitmap.describeMusic(context, d, content))
        rv.setInt(R.id.widget_controls, "setGravity",
            if (h < MusicRules.ONE_ROW_BELOW_DP) Gravity.CENTER_VERTICAL or Gravity.END else Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL)
        val buttons = musicButtons(context, d, content, w, h)
        val player = (content as? MusicContent.Track)?.session?.packageName
        val colour = ColorUtils.setAlphaComponent(d.text.colorArgb, (d.text.opacity * 255).roundToInt())
        musicButtonIds.forEachIndexed { i, view ->
            val command = buttons.getOrNull(i)
            if (command == null || player == null) {
                rv.setViewVisibility(view, View.GONE)
                return@forEachIndexed
            }
            rv.setViewVisibility(view, View.VISIBLE)
            rv.setImageViewResource(view, command.iconRes)
            rv.setInt(view, "setColorFilter", colour)
            rv.setContentDescription(view, context.getString(command.labelRes))
            rv.setOnClickPendingIntent(view, MusicCommandReceiver.pendingIntent(context, id, player, command, component))
        }
        // Tapping the card opens the player it shows (or the chosen one); otherwise Glassy, where access is granted.
        val open = (player ?: (content as? MusicContent.PlayerUnavailable)?.packageName)?.let { context.packageManager.getLaunchIntentForPackage(it) }
        if (open != null && d.tap != TapAction.NONE) {
            rv.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
        } else {
            WidgetTap.attach(context, rv, d, id)
        }
        return rv
    }

    internal fun layoutFor(h: HandTone, m: HandTone): Int = when (h to m) {
        HandTone.WHITE to HandTone.WHITE -> R.layout.widget_analog_white_white
        HandTone.WHITE to HandTone.DARK -> R.layout.widget_analog_white_dark
        HandTone.WHITE to HandTone.GOLD -> R.layout.widget_analog_white_gold
        HandTone.WHITE to HandTone.AQUA -> R.layout.widget_analog_white_aqua
        HandTone.DARK to HandTone.WHITE -> R.layout.widget_analog_dark_white
        HandTone.DARK to HandTone.DARK -> R.layout.widget_analog_dark_dark
        HandTone.DARK to HandTone.GOLD -> R.layout.widget_analog_dark_gold
        HandTone.DARK to HandTone.AQUA -> R.layout.widget_analog_dark_aqua
        HandTone.GOLD to HandTone.WHITE -> R.layout.widget_analog_gold_white
        HandTone.GOLD to HandTone.DARK -> R.layout.widget_analog_gold_dark
        HandTone.GOLD to HandTone.GOLD -> R.layout.widget_analog_gold_gold
        HandTone.GOLD to HandTone.AQUA -> R.layout.widget_analog_gold_aqua
        HandTone.AQUA to HandTone.WHITE -> R.layout.widget_analog_aqua_white
        HandTone.AQUA to HandTone.DARK -> R.layout.widget_analog_aqua_dark
        HandTone.AQUA to HandTone.GOLD -> R.layout.widget_analog_aqua_gold
        HandTone.AQUA to HandTone.AQUA -> R.layout.widget_analog_aqua_aqua
        else -> R.layout.widget_analog_white_aqua
    }

    internal fun buildAnalog(context: Context, d: WidgetDesign, id: Int, w: Int, h: Int): RemoteViews {
        val a = d.analog
        val rv = RemoteViews(context.packageName, layoutFor(a.hourHand, a.minuteHand))
        val dens = context.resources.displayMetrics.density
        rv.setImageViewBitmap(R.id.widget_bg, WidgetBitmap.render(context, d, w, h, dens, ZonedDateTime.now(), BatteryReading(null, false)))
        // The pin scales with small faces (Fusion cells).
        val px = ((min(w, h) * 0.08f).coerceIn(4f, 14f) * dens).roundToInt()
        val pin = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        Canvas(pin).drawCircle(px / 2f, px / 2f, px / 2f - 1, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = a.pinArgb })
        rv.setImageViewBitmap(R.id.widget_pin, pin)
        val date = a.showDate && min(w, h) >= 150
        rv.setViewVisibility(R.id.widget_date, if (date) View.VISIBLE else View.GONE)
        if (date) {
            val fmt = d.clock.dateStyle.pattern
            rv.setCharSequence(R.id.widget_date, "setFormat12Hour", fmt); rv.setCharSequence(R.id.widget_date, "setFormat24Hour", fmt)
            rv.setTextColor(R.id.widget_date, ColorUtils.setAlphaComponent(d.text.colorArgb, (d.text.opacity * 255).roundToInt()))
        }
        rv.setContentDescription(R.id.widget_analog, d.name)
        WidgetTap.attach(context, rv, d, id)
        return rv
    }

    private val slotIds = intArrayOf(R.id.s0, R.id.s1, R.id.s2, R.id.s3)

    internal fun buildShortcuts(context: Context, d: WidgetDesign, id: Int, w: Int, h: Int, requestBase: Int = 1000 + id * 8): RemoteViews {
        val s = d.shortcuts
        val grid = s.layout == ShortcutLayout.GRID
        val rv = RemoteViews(context.packageName, if (grid) R.layout.widget_shortcuts_grid else R.layout.widget_shortcuts_row)
        val dens = context.resources.displayMetrics.density
        rv.setImageViewBitmap(R.id.widget_bg, GlassBackground.render(d.glass, w, h, dens))
        val apps = ShortcutPainter.apps(context, d)
        val cells = ShortcutPainter.cells(s.layout, apps.size, w, h)
        slotIds.forEachIndexed { i, vid ->
            val pkg = apps.getOrNull(i)
            val intent = pkg?.let { context.packageManager.getLaunchIntentForPackage(it) }
            val bmp = if (pkg != null && intent != null) ShortcutPainter.slot(context, d, pkg, cells[i].width(), cells[i].height(), dens) else null
            if (bmp == null) {
                rv.setViewVisibility(vid, if (grid) View.INVISIBLE else View.GONE)
            } else {
                rv.setViewVisibility(vid, View.VISIBLE)
                rv.setImageViewBitmap(vid, bmp)
                rv.setContentDescription(vid, ShortcutPainter.label(context, pkg!!))
                // Intent comes from PackageManager for a package the user picked; immutable, so no one can redirect it.
                rv.setOnClickPendingIntent(vid, PendingIntent.getActivity(context, requestBase + i, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
            }
        }
        return rv
    }
}

internal object WidgetTap {
    fun attach(context: Context, rv: RemoteViews, design: WidgetDesign, appWidgetId: Int) {
        if (design.tap != TapAction.OPEN_GLASSY) return
        val intent = Intent(context, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(ClockWidgetRenderer.EXTRA_DESIGN_ID, design.id)
        // Explicit intent to our own activity, immutable: safe against intent redirection.
        rv.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(context, appWidgetId, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
    }
}

object ShortcutPainter {
    /** Cell rectangles in dp, in slot order. Installed layouts use equal weights, so the geometry matches. */
    fun cells(layout: ShortcutLayout, count: Int, wDp: Int, hDp: Int): List<RectF> {
        val n = max(1, count)
        return List(4) { i ->
            when (layout) {
                ShortcutLayout.GRID -> RectF((i % 2) * wDp / 2f, (i / 2) * hDp / 2f, (i % 2 + 1) * wDp / 2f, (i / 2 + 1) * hDp / 2f)
                else -> RectF(i * wDp / n.toFloat(), 0f, (i + 1) * wDp / n.toFloat(), hDp.toFloat())
            }
        }
    }

    /** The user's choice; until there is one, the phone's everyday apps, so a new widget works at once. */
    fun apps(context: Context, d: WidgetDesign): List<String> = d.shortcuts.let { s ->
        s.packages.ifEmpty { everyday(context) }.take(s.layout.maxApps)
    }

    private fun everyday(context: Context): List<String> {
        val pm = context.packageManager
        val wanted = listOf(
            Intent(Intent.ACTION_DIAL), Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE),
            Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://example.com")), Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY),
            Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING), Intent(android.provider.Settings.ACTION_SETTINGS),
        )
        val found = wanted.mapNotNull { pm.resolveActivity(it, 0)?.activityInfo?.packageName }.filter { pm.getLaunchIntentForPackage(it) != null }.distinct()
        // Package visibility can hide a resolver result; any launcher app is better than a blank widget.
        return found.ifEmpty {
            pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0).map { it.activityInfo.packageName }.distinct().sorted().take(4)
        }
    }

    fun label(context: Context, pkg: String): String = runCatching {
        context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString()
    }.getOrDefault(pkg)

    /** Icon + optional label for one app. Null when the app is gone (caller hides the slot). */
    fun slot(context: Context, d: WidgetDesign, pkg: String, wDp: Float, hDp: Float, density: Float): Bitmap? {
        val s = d.shortcuts
        val icon = runCatching { context.packageManager.getApplicationIcon(pkg) }.getOrNull() ?: return null
        val k = min(1f, 200f / max(wDp * density, hDp * density))
        val dp = density * k
        val bw = max(1, (wDp * dp).roundToInt()); val bh = max(1, (hDp * dp).roundToInt())
        val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val pad = min(s.spacingDp.toFloat(), min(wDp, hDp) * 0.08f) * dp
        // Under 50dp a label would shrink the icon to a dot.
        val labels = s.showLabels && hDp >= 50
        val labelPx = if (labels) min(d.text.sizeSp.toFloat(), 12f) * dp else 0f
        val labelBand = if (labels) labelPx * 1.5f else 0f
        val size = min(s.iconDp * dp, min(bw - 2 * pad, bh - 2 * pad - labelBand)).coerceAtLeast(8f)
        val left = (bw - size) / 2
        val top = (bh - labelBand - size) / 2
        val r = when (s.shape) { IconShape.CIRCLE -> size / 2; IconShape.SQUIRCLE -> size * 0.3f; IconShape.SQUARE -> size * 0.08f }
        c.save()
        c.clipPath(Path().apply { addRoundRect(RectF(left, top, left + size, top + size), r, r, Path.Direction.CW) })
        c.drawBitmap(icon.toBitmap(size.roundToInt(), size.roundToInt()), left, top, null)
        c.restore()
        if (labels) {
            val p = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = labelPx; color = ColorUtils.setAlphaComponent(d.text.colorArgb, (d.text.opacity * 255).roundToInt()); typeface = Typeface.SANS_SERIF
            }
            val text = TextUtils.ellipsize(label(context, pkg), p, bw - 2 * pad, TextUtils.TruncateAt.END).toString()
            c.drawText(text, (bw - p.measureText(text)) / 2, top + size + labelPx * 1.2f, p)
        }
        return bmp
    }

    /** Whole-widget bitmap for the editor preview (installed widgets use per-slot views so each can be tapped). */
    fun composite(context: Context, d: WidgetDesign, wDp: Int, hDp: Int, density: Float): Bitmap {
        val bg = GlassBackground.render(d.glass, wDp, hDp, density)
        val c = Canvas(bg)
        val s = d.shortcuts
        val apps = apps(context, d)
        val k = bg.width / wDp.toFloat()
        val cells = cells(s.layout, apps.size, wDp, hDp)
        apps.forEachIndexed { i, pkg ->
            val b = slot(context, d, pkg, cells[i].width(), cells[i].height(), density) ?: return@forEachIndexed
            c.drawBitmap(b, null, RectF(cells[i].left * k, cells[i].top * k, cells[i].right * k, cells[i].bottom * k), null)
        }
        return bg
    }
}
