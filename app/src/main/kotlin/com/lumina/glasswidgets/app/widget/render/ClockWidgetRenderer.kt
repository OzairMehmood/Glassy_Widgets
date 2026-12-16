package com.lumina.glasswidgets.app.widget.render

import android.content.Context
import android.text.format.DateFormat
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.graphics.ColorUtils
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.ClockFit
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.TextFont
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import kotlin.math.roundToInt

/**
 * Builds the installed Digital Clock widget. Time and date are drawn by the host through TextClock, so the
 * process is not woken per minute and no alarm or WorkManager job exists.
 *
 * Supported on the installed widget: glass tint/gradient/opacity/radius/border/highlight/reflection, text size,
 * colour and opacity, 12/24h (or system), AM/PM, date + date style, time zone, tap action.
 * Font (4 static choices) and start/centre/end alignment are layout variants. Not reproducible: arbitrary fonts, free layout, live backdrop blur.
 */
object ClockWidgetRenderer {
    const val EXTRA_DESIGN_ID = "com.lumina.glasswidgets.app.extra.DESIGN_ID"

    /** Font and alignment are static XML attributes, so every combination has its own layout (RISK-011). */
    internal fun layoutFor(design: WidgetDesign): Int = when (design.text.font) {
        TextFont.LIGHT -> when (design.text.align) {
            TextAlignment.START -> R.layout.widget_clock_light_start; TextAlignment.CENTER -> R.layout.widget_clock_light_center; TextAlignment.END -> R.layout.widget_clock_light_end
        }
        TextFont.REGULAR -> when (design.text.align) {
            TextAlignment.START -> R.layout.widget_clock_regular_start; TextAlignment.CENTER -> R.layout.widget_clock_regular_center; TextAlignment.END -> R.layout.widget_clock_regular_end
        }
        TextFont.BOLD -> when (design.text.align) {
            TextAlignment.START -> R.layout.widget_clock_bold_start; TextAlignment.CENTER -> R.layout.widget_clock_bold_center; TextAlignment.END -> R.layout.widget_clock_bold_end
        }
        TextFont.SERIF -> when (design.text.align) {
            TextAlignment.START -> R.layout.widget_clock_serif_start; TextAlignment.CENTER -> R.layout.widget_clock_serif_center; TextAlignment.END -> R.layout.widget_clock_serif_end
        }
    }

    fun build(context: Context, design: WidgetDesign, appWidgetId: Int, widthDp: Int, heightDp: Int): RemoteViews {
        val rv = RemoteViews(context.packageName, layoutFor(design))
        val d = context.resources.displayMetrics.density
        rv.setImageViewBitmap(R.id.widget_bg, GlassBackground.render(design.glass, widthDp, heightDp, d))

        val color = ColorUtils.setAlphaComponent(design.text.colorArgb, (design.text.opacity * 255).roundToInt())
        val c = design.clock
        val time = when {
            c.followSystemFormat -> (if (c.showAmPm) "h:mm a" else "h:mm") to "HH:mm"
            c.use24h -> "HH:mm" to "HH:mm"
            else -> (if (c.showAmPm) "h:mm a" else "h:mm").let { it to it }
        }
        rv.setCharSequence(R.id.widget_time, "setFormat12Hour", time.first)
        rv.setCharSequence(R.id.widget_time, "setFormat24Hour", time.second)
        rv.setTextColor(R.id.widget_time, color)
        val amPm = c.showAmPm && !(if (c.followSystemFormat) DateFormat.is24HourFormat(context) else c.use24h)
        val fit = ClockFit.of(design.text.sizeSp * context.resources.configuration.fontScale, widthDp, heightDp, c.showDate, amPm)
        val pad = (fit.paddingDp * d).roundToInt()
        rv.setViewPadding(R.id.widget_body, pad, pad, pad, pad)
        rv.setTextViewTextSize(R.id.widget_time, TypedValue.COMPLEX_UNIT_DIP, fit.timeDp)
        rv.setCharSequence(R.id.widget_date, "setFormat12Hour", c.dateStyle.pattern)
        rv.setCharSequence(R.id.widget_date, "setFormat24Hour", c.dateStyle.pattern)
        rv.setTextColor(R.id.widget_date, color)
        rv.setTextViewTextSize(R.id.widget_date, TypedValue.COMPLEX_UNIT_DIP, fit.dateDp)
        rv.setViewVisibility(R.id.widget_date, if (fit.showDate) View.VISIBLE else View.GONE)
        c.timeZoneId?.let {
            rv.setString(R.id.widget_time, "setTimeZone", it)
            rv.setString(R.id.widget_date, "setTimeZone", it)
        }

        WidgetTap.attach(context, rv, design, appWidgetId)
        return rv
    }
}
