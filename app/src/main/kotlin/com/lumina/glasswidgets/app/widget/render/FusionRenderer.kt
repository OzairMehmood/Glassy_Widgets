package com.lumina.glasswidgets.app.widget.render

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.text.format.DateFormat
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.graphics.ColorUtils
import androidx.core.net.toUri
import com.lumina.glasswidgets.app.MainActivity
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.model.design.ClockFit
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.FusionComponent
import com.lumina.glasswidgets.app.core.model.design.FusionLayout
import com.lumina.glasswidgets.app.core.model.design.FusionTap
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.design.shortcuts
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.core.model.weather.WeatherContent
import com.lumina.glasswidgets.app.domain.design.CellRect
import com.lumina.glasswidgets.app.domain.design.FusionRules
import com.lumina.glasswidgets.app.domain.music.MusicRules
import com.lumina.glasswidgets.app.widget.engine.data.AnalogMath
import com.lumina.glasswidgets.app.widget.engine.data.BatteryReading
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Fusion on both surfaces, from one geometry ([FusionRules.cells]) and the existing per-category painters.
 * Installed: a shared glass background plus one nested RemoteViews per component, so clocks keep ticking natively and
 * each component has its own tap target. Preview: the same content composed into one bitmap.
 */
object FusionRenderer {
    private val rowSlots = intArrayOf(R.id.fusion_s0, R.id.fusion_s1, R.id.fusion_s2, R.id.fusion_s3, R.id.fusion_s4, R.id.fusion_s5)
    private val rowIds = intArrayOf(R.id.fusion_row0, R.id.fusion_row1, R.id.fusion_row2)

    /** Which XML slot the component at each position fills. */
    internal fun slotsFor(layout: FusionLayout, count: Int): List<Int> = when (layout) {
        FusionLayout.STACK -> List(count) { it * 2 }
        else -> List(count) { it }
    }

    suspend fun build(context: Context, d: WidgetDesign, id: Int, w: Int, h: Int): RemoteViews {
        val f = d.fusion
        val cells = FusionRules.cells(f, d.size, w, h)
        if (cells.isEmpty() || FusionRules.problems(d).isNotEmpty()) return placeholder(context, d, id, w, h)
        val focus = f.layout == FusionLayout.FOCUS
        val rv = RemoteViews(context.packageName, if (focus) R.layout.widget_fusion_focus else R.layout.widget_fusion_rows)
        val density = context.resources.displayMetrics.density
        fun px(dp: Float) = (dp * density).roundToInt()
        rv.setImageViewBitmap(R.id.widget_bg, background(d, cells, w, h, density))
        val pad = px(f.paddingDp.toFloat())
        rv.setViewPadding(R.id.fusion_content, pad, pad, pad, pad)

        val used = slotsFor(f.layout, cells.size)
        val slotIds = if (focus) rowSlots.take(4).toIntArray() else rowSlots
        slotIds.forEachIndexed { slot, view ->
            val index = used.indexOf(slot)
            rv.removeAllViews(view)
            if (index < 0) {
                rv.setViewVisibility(view, View.GONE)
                return@forEachIndexed
            }
            val gap = px(f.spacingDp / 2f)
            rv.setViewVisibility(view, View.VISIBLE)
            rv.setViewPadding(view, gap, gap, gap, gap)
            rv.addView(view, cell(context, d, f.components[index], cells[index], id, index))
        }
        if (focus) rv.setViewVisibility(R.id.fusion_column, if (cells.size > 1) View.VISIBLE else View.GONE)
        else rowIds.forEachIndexed { r, view -> rv.setViewVisibility(view, if (used.any { it / 2 == r }) View.VISIBLE else View.GONE) }
        return rv
    }

    private suspend fun cell(context: Context, parent: WidgetDesign, c: FusionComponent, rect: CellRect, id: Int, index: Int): RemoteViews {
        val d = FusionRules.rendered(parent, c, rect)
        val w = rect.width.roundToInt().coerceAtLeast(1)
        val h = rect.height.roundToInt().coerceAtLeast(1)
        val density = context.resources.displayMetrics.density
        var player: String? = null
        val rv = when (d.kind) {
            DesignKind.DIGITAL_CLOCK -> ClockWidgetRenderer.build(context, d, id, w, h)
            DesignKind.ANALOG_CLOCK -> WidgetRenderer.buildAnalog(context, d, id, w, h)
            DesignKind.APP_SHORTCUTS ->
                if (launchable(context, d)) WidgetRenderer.buildShortcuts(context, d, id, w, h, SHORTCUT_REQUESTS + id * 32 + index * 4)
                else bitmap(context, message(context, d, context.getString(R.string.fusion_no_apps), w, h, density), context.getString(R.string.fusion_no_apps))
            DesignKind.MUSIC -> {
                player = (MusicRules.content(context.widgetEntry().music().refresh(), d.music) as? MusicContent.Track)?.session?.packageName
                WidgetRenderer.buildMusic(context, d, id, w, h, c.id)
            }
            else -> {
                val battery = if (d.kind == DesignKind.BATTERY) WidgetRenderer.readBattery(context) else BatteryReading(null, false)
                val weather = if (d.kind == DesignKind.WEATHER) weatherContent(d, context.widgetEntry().weather()) else null
                val bmp = WidgetBitmap.render(context, d, w, h, density, ZonedDateTime.now(ZoneId.systemDefault()), battery, weather = weather ?: WeatherContent.Sample, refreshButton = false)
                val spoken = if (weather != null) WidgetBitmap.describeWeather(context, d, weather) else WidgetBitmap.describe(context, d, battery)
                bitmap(context, bmp, spoken.ifBlank { context.getString(d.kind.nameRes) })
            }
        }
        // Shortcut slots are their own targets.
        if (d.kind != DesignKind.APP_SHORTCUTS) tap(context, c, player, parent.id, id, index)?.let { rv.setOnClickPendingIntent(R.id.widget_root, it) }
        return rv
    }

    /** Null = this component does nothing on tap. Request codes and data keep every component's intent separate. */
    private fun tap(context: Context, c: FusionComponent, player: String?, designId: String, id: Int, index: Int): PendingIntent? {
        if (c.tap == FusionTap.NONE) return null
        val own = if (c.tap != FusionTap.DEFAULT) null else when (c.kind) {
            DesignKind.CALENDAR -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
            DesignKind.BATTERY -> Intent(Intent.ACTION_POWER_USAGE_SUMMARY)
            DesignKind.MUSIC -> player?.let { context.packageManager.getLaunchIntentForPackage(it) }
            else -> null
        }
        val intent = own?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: Intent(context, MainActivity::class.java)
            .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .setData("glassy-fusion://widget/$id/${c.id}".toUri())
            .putExtra(ClockWidgetRenderer.EXTRA_DESIGN_ID, designId)
        return PendingIntent.getActivity(context, TAP_REQUESTS + id * 8 + index, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    }

    private fun bitmap(context: Context, bmp: Bitmap, spoken: String) = RemoteViews(context.packageName, R.layout.widget_bitmap).apply {
        setImageViewBitmap(R.id.widget_content, bmp)
        setContentDescription(R.id.widget_content, spoken)
    }

    /** Shown instead of guessing when the stored composition no longer fits; nothing is dropped. */
    private fun placeholder(context: Context, d: WidgetDesign, id: Int, w: Int, h: Int): RemoteViews {
        val bmp = GlassBackground.render(d.glass, w, h, context.resources.displayMetrics.density)
        drawCentred(Canvas(bmp), context.getString(R.string.fusion_finish), d.text.colorArgb, bmp.width, bmp.height)
        val rv = bitmap(context, bmp, context.getString(R.string.fusion_finish))
        WidgetTap.attach(context, rv, d, id)
        return rv
    }

    private fun message(context: Context, d: WidgetDesign, text: String, w: Int, h: Int, density: Float): Bitmap {
        val bmp = GlassBackground.render(d.glass, w, h, density)
        drawCentred(Canvas(bmp), text, d.text.colorArgb, bmp.width, bmp.height)
        return bmp
    }

    private fun drawCentred(c: Canvas, text: String, color: Int, w: Int, h: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; textSize = min(h * 0.2f, w * 0.09f); textAlign = Paint.Align.CENTER }
        val room = w * 0.92f
        if (p.measureText(text) > room) p.textSize *= room / p.measureText(text)
        c.drawText(text, w / 2f, h / 2f + p.textSize * 0.35f, p)
    }

    private fun launchable(context: Context, d: WidgetDesign) =
        ShortcutPainter.apps(context, d).any { context.packageManager.getLaunchIntentForPackage(it) != null }

    /** Glass plus dividers. Dividers sit in the middle of the gap before every cell that has a neighbour there. */
    private fun background(d: WidgetDesign, cells: List<CellRect>, w: Int, h: Int, density: Float): Bitmap {
        val bmp = GlassBackground.render(d.glass, w, h, density)
        val f = d.fusion
        if (!f.dividers) return bmp
        val k = bmp.width / w.toFloat()
        val edge = f.paddingDp + f.spacingDp / 2f + 0.5f
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = ColorUtils.setAlphaComponent(f.dividerArgb, (f.dividerOpacity * 255).roundToInt())
            strokeWidth = k
        }
        val c = Canvas(bmp)
        val gap = f.spacingDp / 2f
        cells.forEach {
            if (it.left > edge) c.drawLine((it.left - gap) * k, it.top * k, (it.left - gap) * k, it.bottom * k, p)
            if (it.top > edge) c.drawLine(it.left * k, (it.top - gap) * k, it.right * k, (it.top - gap) * k, p)
        }
        return bmp
    }

    // ---- preview ----

    fun composite(
        context: Context, d: WidgetDesign, w: Int, h: Int, density: Float, now: ZonedDateTime, battery: BatteryReading, locale: Locale,
        weatherOf: (WidgetDesign) -> WeatherContent, musicOf: (WidgetDesign) -> MusicContent,
    ): Bitmap {
        val f = d.fusion
        val cells = FusionRules.cells(f, d.size, w, h)
        if (cells.isEmpty()) return message(context, d, context.getString(R.string.fusion_finish), w, h, density)
        val bmp = background(d, cells, w, h, density)
        val canvas = Canvas(bmp)
        val k = bmp.width / w.toFloat()
        val paint = Paint(Paint.FILTER_BITMAP_FLAG)
        cells.forEachIndexed { i, rect ->
            val child = FusionRules.rendered(d, f.components[i], rect)
            val cw = rect.width.roundToInt().coerceAtLeast(1)
            val ch = rect.height.roundToInt().coerceAtLeast(1)
            val content = when (child.kind) {
                DesignKind.APP_SHORTCUTS ->
                    if (launchable(context, child)) ShortcutPainter.composite(context, child, cw, ch, density)
                    else message(context, child, context.getString(R.string.fusion_no_apps), cw, ch, density)
                DesignKind.DIGITAL_CLOCK -> digital(context, child, cw, ch, density, now, locale)
                else -> {
                    val b = WidgetBitmap.render(context, child, cw, ch, density, now, battery, locale, weatherOf(child), musicOf(child), refreshButton = false)
                    if (child.kind == DesignKind.ANALOG_CLOCK) hands(b, child, now)
                    b
                }
            }
            canvas.drawBitmap(content, null, RectF(rect.left * k, rect.top * k, rect.right * k, rect.bottom * k), paint)
        }
        return bmp
    }

    /** Stands in for the native TextClock, which only exists on the home screen. */
    internal fun digital(context: Context, d: WidgetDesign, w: Int, h: Int, density: Float, now: ZonedDateTime, locale: Locale): Bitmap {
        val bmp = GlassBackground.render(d.glass, w, h, density)
        val c = d.clock
        val time = c.timeZoneId?.let { now.withZoneSameInstant(ZoneId.of(it)) } ?: now
        val use24 = if (c.followSystemFormat) DateFormat.is24HourFormat(context) else c.use24h
        val pattern = if (use24) "HH:mm" else if (c.showAmPm) "h:mm a" else "h:mm"
        val painter = Painter(context, d, bmp.width.toFloat(), bmp.height.toFloat(), bmp.width / w.toFloat(), Canvas(bmp), time, locale)
        val sp = d.text.sizeSp * TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 1f, context.resources.displayMetrics) / density
        val fit = ClockFit.of(sp, w, h, c.showDate, c.showAmPm && !use24)
        val main = painter.paint(fit.timeDp)
        val small = painter.paint(fit.dateDp)
        val pad = fit.paddingDp * painter.dp
        val timeText = time.format(DateTimeFormatter.ofPattern(pattern, locale))
        val block = main.textSize + if (fit.showDate) small.textSize * 1.4f else 0f
        val baseline = (bmp.height - block) / 2 + main.textSize * 0.85f
        painter.line(timeText, main, pad, bmp.width - pad, baseline, d.text.align)
        if (fit.showDate) painter.line(time.format(DateTimeFormatter.ofPattern(c.dateStyle.pattern, locale)), small, pad, bmp.width - pad, baseline + small.textSize * 1.4f, d.text.align)
        return bmp
    }

    private fun hands(bmp: Bitmap, d: WidgetDesign, now: ZonedDateTime) {
        val a = d.analog
        val c = Canvas(bmp)
        val cx = bmp.width / 2f
        val cy = bmp.height / 2f
        val u = min(bmp.width, bmp.height) / 200f
        fun hand(angle: Float, len: Float, width: Float, color: Int) {
            val r = Math.toRadians(angle - 90.0)
            c.drawLine(cx, cy, cx + cos(r).toFloat() * len * u, cy + sin(r).toFloat() * len * u, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color; strokeWidth = width * u })
        }
        val t = now.toLocalTime()
        hand(AnalogMath.hourAngle(t), 42f, 7f, a.hourHand.argb)
        hand(AnalogMath.minuteAngle(t), 78f, 5f, a.minuteHand.argb)
        c.drawCircle(cx, cy, 7 * u, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = a.pinArgb })
    }

    private const val TAP_REQUESTS = 0x200000
    private const val SHORTCUT_REQUESTS = 0x400000
}
