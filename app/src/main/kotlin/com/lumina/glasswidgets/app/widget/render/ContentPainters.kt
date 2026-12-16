package com.lumina.glasswidgets.app.widget.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Shader
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.graphics.ColorUtils
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.AnalogSpec
import com.lumina.glasswidgets.app.core.model.design.BatteryLayout
import com.lumina.glasswidgets.app.core.model.design.CalendarLayout
import com.lumina.glasswidgets.app.core.model.design.CountdownLayout
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.MarkerStyle
import com.lumina.glasswidgets.app.core.model.design.NoteIcon
import com.lumina.glasswidgets.app.core.model.design.PhotoFit
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.TextFont
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.calendar
import com.lumina.glasswidgets.app.core.model.design.countdown
import com.lumina.glasswidgets.app.core.model.design.notes
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.core.model.weather.WeatherContent
import com.lumina.glasswidgets.app.widget.engine.data.BatteryReading
import com.lumina.glasswidgets.app.widget.engine.data.CalendarMath
import com.lumina.glasswidgets.app.widget.engine.data.CountdownMath
import com.lumina.glasswidgets.app.widget.engine.data.CountdownState
import java.time.YearMonth
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Draws the content of the bitmap-based widgets (battery, calendar, photo, notes, countdown, analog face) on top of the
 * glass background. The same function feeds the editor preview and the installed RemoteViews, so they cannot drift.
 * Limit: the result is one bounded bitmap (<= GlassBackground.MAX_SIDE_PX), so text does not follow the system font scale.
 */
object WidgetBitmap {
    fun render(context: Context, d: WidgetDesign, widthDp: Int, heightDp: Int, density: Float, now: ZonedDateTime, battery: BatteryReading, locale: Locale = Locale.getDefault(), weather: WeatherContent = WeatherContent.Sample,
        music: MusicContent = MusicContent.Sample, drawButtons: Boolean = true, refreshButton: Boolean = true): Bitmap {
        val bmp = GlassBackground.render(d.glass, widthDp, heightDp, density)
        val p = Painter(context, d, bmp.width.toFloat(), bmp.height.toFloat(), bmp.width / widthDp.toFloat(), Canvas(bmp), now, locale)
        when (d.kind) {
            DesignKind.BATTERY -> p.battery(battery)
            DesignKind.CALENDAR -> p.calendar()
            DesignKind.PHOTO -> p.photo()
            DesignKind.NOTES -> p.notes()
            DesignKind.COUNTDOWN -> p.countdown()
            DesignKind.ANALOG_CLOCK -> p.analogFace()
            DesignKind.WEATHER -> p.weather(weather, refreshButton)
            DesignKind.MUSIC -> p.music(music, drawButtons)
            else -> Unit
        }
        return bmp
    }

    /** Short spoken summary for the widget's contentDescription. */
    fun describe(context: Context, d: WidgetDesign, battery: BatteryReading): String = when (d.kind) {
        DesignKind.BATTERY -> battery.percent?.let { context.getString(R.string.widget_battery_desc, it) } ?: context.getString(R.string.widget_battery_unknown)
        DesignKind.NOTES -> listOf(d.notes.title, d.notes.body).filter { it.isNotBlank() }.joinToString(". ").ifBlank { d.name }
        DesignKind.PHOTO -> d.photo.caption.ifBlank { d.name }
        DesignKind.COUNTDOWN -> d.countdown.event.ifBlank { d.name }
        else -> d.name
    }
}

internal class Painter(
    val ctx: Context, val d: WidgetDesign, val w: Float, val h: Float, val dp: Float,
    val c: Canvas, val now: ZonedDateTime, val locale: Locale,
) {
    val textColor = ColorUtils.setAlphaComponent(d.text.colorArgb, (d.text.opacity * 255).roundToInt())
    private val face: Typeface = when (d.text.font) {
        TextFont.LIGHT -> Typeface.create("sans-serif-light", Typeface.NORMAL)
        TextFont.REGULAR -> Typeface.SANS_SERIF
        TextFont.BOLD -> Typeface.create("sans-serif", Typeface.BOLD)
        TextFont.SERIF -> Typeface.SERIF
    }
    val inset = (d.glass.borderWidthDp + 8) * dp

    fun paint(sizeDp: Float, color: Int = textColor, bold: Boolean = false) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sizeDp * dp; this.color = color; typeface = if (bold) Typeface.create(face, Typeface.BOLD) else face
    }

    /** Draws one line inside [x0,x1], shrinking (to 55%) then ellipsizing so it is never clipped silently. */
    fun line(text: String, p: TextPaint, x0: Float, x1: Float, baseline: Float, align: TextAlignment = d.text.align) {
        val max = x1 - x0
        if (max <= 0f || text.isEmpty()) return
        val orig = p.textSize
        while (p.measureText(text) > max && p.textSize > orig * 0.55f) p.textSize -= 1f
        val s = TextUtils.ellipsize(text, p, max, TextUtils.TruncateAt.END).toString()
        val tw = p.measureText(s)
        val x = when (align) { TextAlignment.START -> x0; TextAlignment.CENTER -> (x0 + x1 - tw) / 2; TextAlignment.END -> x1 - tw }
        c.drawText(s, x, baseline, p)
        p.textSize = orig
    }

    private val fmt = { pattern: String -> now.format(DateTimeFormatter.ofPattern(pattern, locale)) }

    // ---------- battery ----------
    fun battery(b: BatteryReading) {
        val s = d.battery
        val pct = b.percent
        val col = when {
            !s.useThresholds -> s.progressArgb
            b.charging -> s.chargingArgb
            pct != null && pct <= 20 -> s.lowArgb
            else -> s.progressArgb
        }
        val label = pct?.let { "$it%" } ?: "--"
        val t = s.thicknessDp * dp
        val fontDp = min(d.text.sizeSp.toFloat(), (h - t) / dp / 2.2f)
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s.trackArgb; style = Paint.Style.STROKE; strokeWidth = t; strokeCap = Paint.Cap.ROUND }
        val prog = Paint(track).apply { color = col }
        val sweep = (pct ?: 0) * 3.6f
        val charging = s.showIcon && b.charging
        val textCol = if (s.useThresholds && s.layout == BatteryLayout.MINIMAL) legible(col) else textColor
        /** Percentage with the charging bolt beside it, sized so both always fit between [x0] and [x1]. */
        fun value(size: Float, x0: Float, x1: Float, baseline: Float) {
            val p = paint(size, textCol, bold = true)
            val boltW = if (charging) p.textSize * 0.6f else 0f
            val room = x1 - x0 - boltW
            if (p.measureText(label) > room) p.textSize *= room / p.measureText(label)
            val tw = p.measureText(label)
            val left = when (d.text.align) { TextAlignment.START -> x0; TextAlignment.CENTER -> (x0 + x1 - tw - boltW) / 2; TextAlignment.END -> x1 - tw - boltW }
            c.drawText(label, left, baseline, p)
            if (charging) bolt(left + tw + boltW * 0.6f, baseline - p.textSize * 0.36f, p.textSize * 0.36f, legible(col))
        }
        when (s.layout) {
            BatteryLayout.RING -> {
                val dia = min(w, h) - 2 * inset - t
                val r = RectF(w / 2 - dia / 2, h / 2 - dia / 2, w / 2 + dia / 2, h / 2 + dia / 2)
                c.drawArc(r, 0f, 360f, false, track)
                if (sweep > 0f) c.drawArc(r, -90f, sweep, false, prog)
                val size = min(fontDp, dia / dp * 0.24f)
                if (s.showLabel) line(label, paint(size, bold = true), r.left + t / 2, r.right - t / 2, h / 2 + size * dp * 0.35f, TextAlignment.CENTER)
                if (charging) bolt(w / 2, h / 2 + if (s.showLabel) size * dp * 1.05f else 0f, size * dp * 0.3f, legible(col))
            }
            BatteryLayout.BAR -> {
                val textH = if (s.showLabel) fontDp * dp * 1.2f else 0f
                val top = (h - t - textH) / 2
                if (s.showLabel) value(fontDp, inset, w - inset, top + textH * 0.85f)
                val y = top + textH + t / 2
                c.drawLine(inset + t / 2, y, w - inset - t / 2, y, track)
                if (pct != null && pct > 0) c.drawLine(inset + t / 2, y, inset + t / 2 + (w - 2 * inset - t) * pct / 100f, y, prog)
            }
            BatteryLayout.VERTICAL -> {
                val bh = h - 2 * inset; val bw = min(bh * 0.5f, w * 0.22f)
                val size = min(fontDp, w / dp * 0.2f)
                val textW = if (s.showLabel) paint(size, bold = true).measureText("100%") + 10 * dp else 0f
                val left = when (d.text.align) { TextAlignment.START -> inset; TextAlignment.CENTER -> (w - bw - textW) / 2; TextAlignment.END -> w - inset - bw - textW }
                    .coerceAtLeast(inset)
                val body = RectF(left, inset + bh * 0.06f, left + bw, inset + bh)
                val stroke = Paint(track).apply { strokeWidth = min(t, bw / 5) }
                c.drawRoundRect(body, bw * 0.2f, bw * 0.2f, stroke)
                c.drawRect(left + bw * 0.3f, inset, left + bw * 0.7f, inset + bh * 0.05f, Paint(prog).apply { style = Paint.Style.FILL })
                if (pct != null && pct > 0) {
                    val pad = stroke.strokeWidth * 1.2f
                    val top = body.bottom - pad - (body.height() - 2 * pad) * pct / 100f
                    c.drawRoundRect(RectF(body.left + pad, top, body.right - pad, body.bottom - pad), bw * 0.1f, bw * 0.1f, Paint(prog).apply { style = Paint.Style.FILL })
                }
                if (s.showLabel) line(label, paint(size, bold = true), body.right + 8 * dp, w - inset / 2, h / 2 + size * dp * 0.35f, TextAlignment.START)
                if (charging) bolt(body.centerX(), body.centerY(), bw * 0.25f, textColor)
            }
            BatteryLayout.MINIMAL -> {
                val size = min(fontDp * 1.4f, h / dp * 0.45f)
                value(size, inset, w - inset, h / 2 + size * dp * 0.35f)
            }
        }
    }

    private fun bolt(cx: Float, cy: Float, r: Float, color: Int) {
        val path = Path().apply {
            moveTo(cx + r * 0.2f, cy - r); lineTo(cx - r * 0.6f, cy + r * 0.15f); lineTo(cx - r * 0.05f, cy + r * 0.15f)
            lineTo(cx - r * 0.2f, cy + r); lineTo(cx + r * 0.6f, cy - r * 0.15f); lineTo(cx + r * 0.05f, cy - r * 0.15f); close()
        }
        c.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    // ---------- calendar ----------
    fun calendar() {
        val s = d.calendar
        val today = now.toLocalDate()
        val first = CalendarMath.firstDay(s.firstDay, locale)
        // The large date stacks three lines (about 2.8x the size).
        val big = min(d.text.sizeSp.toFloat(), h / dp / if (s.layout == CalendarLayout.LARGE_DATE) 3.5f else 1.5f)
        when (s.layout) {
            CalendarLayout.LARGE_DATE -> {
                val numP = paint(big * 1.8f, legible(s.todayArgb), bold = true)
                val sub = paint(big * 0.42f)
                val lines = (if (s.showWeekday) 1 else 0) + (if (s.showMonth) 1 else 0)
                val total = numP.textSize * 0.85f + lines * sub.textSize * 1.3f
                var y = (h - total) / 2
                if (s.showWeekday) { y += sub.textSize * 1.1f; line(fmt("EEEE").uppercase(locale), sub, inset, w - inset, y); y += sub.textSize * 0.2f }
                y += numP.textSize * 0.85f; line(today.dayOfMonth.toString(), numP, inset, w - inset, y)
                if (s.showMonth) { y += sub.textSize * 1.3f; line(fmt("MMMM yyyy"), sub, inset, w - inset, y) }
            }
            CalendarLayout.COMPACT -> {
                val parts = buildList { if (s.showWeekday) add(fmt("EEE")); add(today.dayOfMonth.toString()); if (s.showMonth) add(fmt("MMM")) }
                val text = if (s.showWeekday && s.showMonth) fmt(s.dateStyle.pattern) else parts.joinToString(" ")
                val p = paint(big * 0.8f, bold = true)
                // Too long for one readable line (a square widget): weekday, big day, month instead.
                if (p.measureText(text) * 0.6f > w - 2 * inset && h > 70 * dp) {
                    val day = paint(min(big, h / dp * 0.3f) * 1.2f, bold = true)
                    val sub = paint(min(14f, h / dp * 0.12f))
                    line(fmt("EEEE"), sub, inset, w - inset, h / 2 - day.textSize * 0.6f)
                    line(today.dayOfMonth.toString(), day, inset, w - inset, h / 2 + day.textSize * 0.35f)
                    line(fmt("MMM yyyy"), sub, inset, w - inset, h / 2 + day.textSize * 0.55f + sub.textSize)
                } else {
                    line(text, p, inset, w - inset, h / 2 + p.textSize * 0.35f)
                }
            }
            CalendarLayout.WEEK_STRIP -> {
                val days = CalendarMath.weekStrip(today, first)
                val cw = (w - 2 * inset) / 7
                val titleH = if (s.showMonth && h > 90 * dp) 14 * dp * 1.6f else 0f
                if (titleH > 0f) line(fmt("MMMM yyyy"), paint(14f, bold = true), inset, w - inset, inset + titleH * 0.7f)
                val pad = if (h < 70 * dp) inset / 2 else inset
                val rowH = (h - 2 * pad - titleH)
                days.forEachIndexed { i, day ->
                    val cx = inset + cw * (i + 0.5f)
                    val cy = pad + titleH + rowH / 2
                    val isToday = day == today
                    val num = paint(minOf(big * 0.6f, cw / dp * 0.45f, rowH / dp * 0.34f), if (isToday) 0xFFFFFFFF.toInt() else dayColor(day, s.weekendArgb), bold = isToday)
                    val numberY = cy + num.textSize * (if (s.showWeekday) 0.95f else 0.35f)
                    if (isToday) c.drawCircle(cx, numberY - num.textSize * 0.36f, min(num.textSize * 0.75f, cw * 0.45f), Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s.todayArgb })
                    if (s.showWeekday) line(day.dayOfWeek.getDisplayName(java.time.format.TextStyle.NARROW, locale), paint(minOf(big * 0.4f, cw / dp * 0.35f, rowH / dp * 0.28f), dayColor(day, s.weekendArgb)), cx - cw / 2, cx + cw / 2, cy - num.textSize * 0.55f, TextAlignment.CENTER)
                    line(day.dayOfMonth.toString(), num, cx - cw / 2, cx + cw / 2, numberY, TextAlignment.CENTER)
                }
            }
            CalendarLayout.MONTH_GRID -> {
                val grid = CalendarMath.monthGrid(YearMonth.from(today), first)
                // A short widget trades margins and gaps for legible digits.
                val short = h < 150 * dp
                val pad = if (short) (d.glass.borderWidthDp + 4) * dp else inset
                val cw = (w - 2 * inset) / 7
                var top = pad
                if (s.showMonth) { val p = paint(if (short) 10f else 16f, bold = true); top += p.textSize; line(fmt("MMMM yyyy"), p, inset, w - inset, top); top += p.textSize * if (short) 0.2f else 0.4f }
                val headH = if (s.showWeekday) (if (short) 10 else 14) * dp else 0f
                val gap = if (short) 0f else s.spacingDp * dp
                val rowH = ((h - pad - top - headH) - gap * (grid.size - 1)) / grid.size
                val fontDp = minOf(14f, rowH / dp * 0.78f, cw / dp * 0.55f).coerceAtLeast(6f)
                if (s.showWeekday) CalendarMath.weekdays(first).forEachIndexed { i, wd ->
                    line(wd.getDisplayName(java.time.format.TextStyle.NARROW, locale), paint(fontDp * 0.8f), inset + cw * i, inset + cw * (i + 1), top + headH * 0.75f, TextAlignment.CENTER)
                }
                grid.forEachIndexed { r, row ->
                    row.forEachIndexed { i, day ->
                        if (day == null) return@forEachIndexed
                        val cy = top + headH + r * (rowH + gap) + rowH / 2
                        val cx = inset + cw * (i + 0.5f)
                        val isToday = day == today
                        val p = paint(fontDp, if (isToday) 0xFFFFFFFF.toInt() else dayColor(day, s.weekendArgb), bold = isToday)
                        if (isToday) c.drawCircle(cx, cy, min(rowH, cw) * 0.48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = s.todayArgb })
                        line(day.dayOfMonth.toString(), p, cx - cw / 2, cx + cw / 2, cy + p.textSize * 0.35f, TextAlignment.CENTER)
                    }
                }
            }
        }
    }

    private fun dayColor(day: java.time.LocalDate, weekend: Int) = if (CalendarMath.isWeekend(day)) legible(weekend) else textColor

    /** Accent colours are chosen for one kind of card; push them towards the text's side so they stay readable. */
    fun legible(accent: Int): Int =
        if (ColorUtils.calculateLuminance(d.text.colorArgb or 0xFF000000.toInt()) < 0.3) {
            if (ColorUtils.calculateLuminance(accent) > 0.25) ColorUtils.blendARGB(accent, 0xFF000000.toInt(), 0.45f) else accent
        } else {
            if (ColorUtils.calculateLuminance(accent) < 0.3) ColorUtils.blendARGB(accent, 0xFFFFFFFF.toInt(), 0.5f) else accent
        }

    // ---------- photo ----------
    fun photo() {
        val s = d.photo
        val frame = s.frameDp * dp + d.glass.borderWidthDp * dp
        val box = RectF(frame, frame, w - frame, h - frame)
        val radius = (d.glass.cornerRadiusDp * dp - frame).coerceAtLeast(0f)
        val src = s.file?.let { PhotoFiles.decode(ctx, it, 1024) }
        c.save()
        c.clipPath(Path().apply { addRoundRect(box, radius, radius, Path.Direction.CW) })
        if (src == null) {
            scene(box)
            if (d.extras["p.sample"] == null) {
                val p = paint(min(12f, box.height() / dp * 0.2f), 0xFFFFFFFF.toInt(), bold = true)
                p.setShadowLayer(3 * dp, 0f, dp, 0xAA000000.toInt())
                line(ctx.getString(if (s.file == null) R.string.widget_photo_none else R.string.widget_photo_missing), p, box.left + 8 * dp, box.right - 8 * dp, box.bottom - 8 * dp, TextAlignment.CENTER)
            }
        } else {
            val sw = src.width.toFloat(); val sh = src.height.toFloat()
            val srcRect: android.graphics.Rect?; val dst: RectF
            when (s.fit) {
                PhotoFit.STRETCH -> { srcRect = null; dst = box }
                PhotoFit.FIT -> {
                    val k = min(box.width() / sw, box.height() / sh)
                    srcRect = null; dst = RectF(0f, 0f, sw * k, sh * k).also { it.offset(box.centerX() - it.centerX(), box.centerY() - it.centerY()) }
                }
                PhotoFit.CROP -> {
                    val k = maxOf(box.width() / sw, box.height() / sh)
                    val vw = box.width() / k; val vh = box.height() / k
                    val l = ((sw - vw) * s.focusX).roundToInt(); val t = ((sh - vh) * s.focusY).roundToInt()
                    srcRect = android.graphics.Rect(l, t, (l + vw).roundToInt(), (t + vh).roundToInt()); dst = box
                }
            }
            c.drawBitmap(src, srcRect, dst, Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG))
            src.recycle()
        }
        if (s.tintOpacity > 0f) c.drawRect(box, Paint().apply { color = ColorUtils.setAlphaComponent(s.tintArgb, (s.tintOpacity * 255).roundToInt()) })
        if (s.caption.isNotBlank()) {
            val p = paint(d.text.sizeSp.toFloat().coerceAtMost(18f))
            val band = p.textSize * 2f
            c.drawRect(box.left, box.bottom - band, box.right, box.bottom, Paint().apply { color = 0x88000000.toInt() })
            line(s.caption, p, box.left + 8 * dp, box.right - 8 * dp, box.bottom - band * 0.32f)
        }
        c.restore()
    }

    /** Original sunset landscape, coloured by the design's accent. */
    private fun scene(box: RectF) {
        val accent = d.photo.tintArgb
        c.drawRect(box, Paint().apply { shader = LinearGradient(0f, box.top, 0f, box.bottom, ColorUtils.blendARGB(accent, 0xFF1B2A55.toInt(), 0.65f), ColorUtils.blendARGB(accent, 0xFFFFB38A.toInt(), 0.5f), Shader.TileMode.CLAMP) })
        val u = min(box.width(), box.height())
        c.drawCircle(box.left + box.width() * 0.7f, box.top + box.height() * 0.38f, u * 0.14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFFE08A.toInt() })
        fun hill(color: Int, from: Float, peak: Float) {
            c.drawPath(Path().apply {
                moveTo(box.left, box.top + box.height() * from)
                quadTo(box.left + box.width() * peak, box.top + box.height() * (from - 0.3f), box.right, box.top + box.height() * from)
                lineTo(box.right, box.bottom); lineTo(box.left, box.bottom); close()
            }, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
        }
        hill(0xFF3B4B7A.toInt(), 0.74f, 0.25f)
        hill(0xFF1D2744.toInt(), 0.86f, 0.72f)
    }

    // ---------- notes ----------
    fun notes() {
        val s = d.notes
        val pad = s.paddingDp * dp + d.glass.borderWidthDp * dp
        val width = (w - 2 * pad).toInt().coerceAtLeast(1)
        var y = pad
        val align = when (d.text.align) { TextAlignment.START -> Layout.Alignment.ALIGN_NORMAL; TextAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER; TextAlignment.END -> Layout.Alignment.ALIGN_OPPOSITE }
        val iconR = if (s.icon != NoteIcon.NONE) 9 * dp else 0f
        if (iconR > 0f) icon(s.icon, w - pad - iconR, pad + iconR, iconR, d.text.colorArgb)
        if (s.title.isNotBlank()) {
            val tp = paint(min(d.text.sizeSp * 1.15f, w / dp * 0.13f), bold = true)
            val lay = layout(s.title, tp, width - (iconR * 2.2f).toInt(), align, 2, ((h - pad - y) / 3).toInt())
            c.withTranslate(pad, y) { lay.draw(this) }; y += lay.height + 4 * dp
        }
        // A template's title is not the user's note yet: say what to do until there is one.
        val body = s.body.ifBlank { if (s.title.isBlank() || d.sourceTemplateId != null) ctx.getString(R.string.widget_notes_empty) else "" }
        if (body.isNotEmpty()) {
            val bp = paint(min(d.text.sizeSp.toFloat(), w / dp * 0.12f))
            // Overflow policy: whole lines that fit are shown, the last visible line ends with "…". Nothing is scrolled.
            val lay = layout(body, bp, width, align, Int.MAX_VALUE, (h - pad - y).toInt())
            c.withTranslate(pad, y) { lay.draw(this) }
        }
    }

    private fun layout(text: String, p: TextPaint, width: Int, align: Layout.Alignment, maxLines: Int, maxHeight: Int): StaticLayout {
        val full = StaticLayout.Builder.obtain(text, 0, text.length, p, width.coerceAtLeast(1)).setAlignment(align).build()
        val lineH = (full.height / full.lineCount.coerceAtLeast(1)).coerceAtLeast(1)
        val fit = (maxHeight / lineH).coerceAtLeast(1)
        val lines = min(maxLines, fit)
        if (full.lineCount <= lines) return full
        return StaticLayout.Builder.obtain(text, 0, text.length, p, width.coerceAtLeast(1)).setAlignment(align)
            .setMaxLines(lines).setEllipsize(TextUtils.TruncateAt.END).setEllipsizedWidth(width.coerceAtLeast(1)).build()
    }

    // ---------- countdown ----------
    fun countdown() {
        val s = d.countdown
        val st = CountdownMath.state(s, now.toInstant(), now.zone)
        val wDp = w / dp
        val hDp = h / dp
        val event = s.event.ifBlank { d.name }
        val oneRow = hDp < 90
        val sub = paint(if (oneRow) hDp * 0.22f else min(14f, hDp * 0.12f))
        val iconR = if (s.icon != NoteIcon.NONE) min(9f, hDp * 0.16f) * dp else 0f
        when (st) {
            CountdownState.NotSet -> line(ctx.getString(R.string.widget_countdown_set), paint(min(14f, hDp * 0.25f)), inset, w - inset, h / 2)
            CountdownState.Completed -> {
                val p = paint(min(24f, hDp * 0.3f), legible(s.accentArgb), bold = true)
                line(s.completion.ifBlank { ctx.getString(R.string.widget_countdown_done) }, p, inset, w - inset, h / 2 + p.textSize * 0.1f)
                line(event, sub, inset, w - inset, h / 2 + p.textSize * 0.1f + sub.textSize * 1.5f)
            }
            is CountdownState.Running -> {
                val big = s.layout == CountdownLayout.BIG_DAYS
                val days = st.days.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
                val value = when (s.layout) {
                    CountdownLayout.BIG_DAYS -> st.days.toString()
                    CountdownLayout.COMPACT -> ctx.resources.getQuantityString(R.plurals.widget_days_count, days, st.days)
                    CountdownLayout.DAYS_HOURS -> ctx.getString(R.string.widget_countdown_dh, st.days, st.hours)
                }
                // Everything below the value, one line each.
                val below = buildList { if (big) add(ctx.resources.getQuantityString(R.plurals.widget_days, days)); add(event) }
                if (oneRow) {
                    val np = paint(hDp * if (big) 0.36f else 0.42f, legible(s.accentArgb), bold = true)
                    val left = if (iconR > 0f) inset + iconR * 2.4f else inset
                    if (iconR > 0f) icon(s.icon, inset + iconR, h / 2, iconR, legible(s.accentArgb))
                    val block = np.textSize + sub.textSize * 1.2f
                    val base = (h - block) / 2 + np.textSize * 0.82f
                    line(if (big) ctx.resources.getQuantityString(R.plurals.widget_days_count, days, st.days) else value, np, left, w - inset, base)
                    line(event, sub, left, w - inset, base + sub.textSize * 1.15f)
                } else {
                    // Stacked and centred as one block: icon, value, captions. Nothing can overlap anything else.
                    val pad = inset
                    val iconH = if (iconR > 0f) iconR * 2 + 2 * dp else 0f
                    val rest = below.size * sub.textSize * 1.3f
                    val room = h - 2 * pad - iconH - rest
                    val np = paint(min(if (big) 64f else 32f, room / dp), legible(s.accentArgb), bold = true)
                    if (np.measureText(value) > w - 2 * pad) np.textSize *= (w - 2 * pad) / np.measureText(value)
                    var y = (h - iconH - np.textSize * 0.95f - rest) / 2
                    if (iconR > 0f) {
                        val cx = when (d.text.align) { TextAlignment.START -> pad + iconR; TextAlignment.CENTER -> wDp * dp / 2; TextAlignment.END -> w - pad - iconR }
                        icon(s.icon, cx, y + iconR, iconR, legible(s.accentArgb)); y += iconH
                    }
                    y += np.textSize * 0.82f
                    line(value, np, pad, w - pad, y)
                    y += np.textSize * 0.13f
                    below.forEach { y += sub.textSize * 1.2f; line(it, sub, pad, w - pad, y); y += sub.textSize * 0.1f }
                }
            }
        }
    }

    private fun icon(i: NoteIcon, cx: Float, cy: Float, r: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        val path = Path()
        when (i) {
            NoteIcon.NONE -> return
            NoteIcon.PIN -> { c.drawCircle(cx, cy - r * 0.35f, r * 0.55f, p); path.moveTo(cx - r * 0.35f, cy - r * 0.1f); path.lineTo(cx, cy + r); path.lineTo(cx + r * 0.35f, cy - r * 0.1f); path.close() }
            NoteIcon.STAR -> { for (k in 0 until 10) {
                val a = Math.toRadians(-90.0 + k * 36); val rr = if (k % 2 == 0) r else r * 0.45f
                val x = cx + (rr * cos(a)).toFloat(); val y = cy + (rr * sin(a)).toFloat()
                if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }; path.close() }
            NoteIcon.HEART -> {
                path.moveTo(cx, cy + r * 0.9f)
                path.cubicTo(cx - r * 1.6f, cy - r * 0.1f, cx - r * 0.6f, cy - r * 1.2f, cx, cy - r * 0.35f)
                path.cubicTo(cx + r * 0.6f, cy - r * 1.2f, cx + r * 1.6f, cy - r * 0.1f, cx, cy + r * 0.9f)
            }
        }
        c.drawPath(path, p)
    }

    // ---------- analog face (hands are native, see widget_analog_*.xml) ----------
    fun analogFace() {
        val s: AnalogSpec = d.analog
        val r = min(w, h) / 2 * 0.94f
        val cx = w / 2; val cy = h / 2
        c.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ColorUtils.setAlphaComponent(s.faceArgb, 90) })
        c.drawCircle(cx, cy, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ColorUtils.setAlphaComponent(textColor, 120); style = Paint.Style.STROKE; strokeWidth = 1.5f * dp })
        val tick = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColor; strokeCap = Paint.Cap.ROUND }
        val roman = listOf("XII", "I", "II", "III", "IIII", "V", "VI", "VII", "VIII", "IX", "X", "XI")
        val tp = paint(r / dp * 0.17f)
        for (i in 0 until 12) {
            val a = Math.toRadians(i * 30.0 - 90)
            val ca = cos(a).toFloat(); val sa = sin(a).toFloat()
            when (s.markers) {
                MarkerStyle.NONE -> Unit
                MarkerStyle.MINIMAL -> {
                    tick.strokeWidth = (if (i % 3 == 0) 3f else 1.5f) * dp
                    val len = if (i % 3 == 0) 0.14f else 0.07f
                    c.drawLine(cx + ca * r * (0.92f - len), cy + sa * r * (0.92f - len), cx + ca * r * 0.92f, cy + sa * r * 0.92f, tick)
                }
                else -> {
                    val label = if (s.markers == MarkerStyle.ROMAN) roman[i] else (if (i == 0) 12 else i).toString()
                    val rr = r * (if (s.markers == MarkerStyle.ROMAN) 0.76f else 0.78f)
                    val tw = tp.measureText(label)
                    c.drawText(label, cx + ca * rr - tw / 2, cy + sa * rr + tp.textSize * 0.35f, tp)
                }
            }
        }
    }
}

private inline fun Canvas.withTranslate(x: Float, y: Float, block: Canvas.() -> Unit) { save(); translate(x, y); block(); restore() }
