package com.lumina.glasswidgets.app.widget.render

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.TempUnit
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.WeatherIconStyle
import com.lumina.glasswidgets.app.core.model.design.WeatherLayout
import com.lumina.glasswidgets.app.core.model.design.WeatherSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.WindUnit
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.weather.CachedForecast
import com.lumina.glasswidgets.app.core.model.weather.CurrentWeather
import com.lumina.glasswidgets.app.core.model.weather.DayForecast
import com.lumina.glasswidgets.app.core.model.weather.Forecast
import com.lumina.glasswidgets.app.core.model.weather.HourForecast
import com.lumina.glasswidgets.app.core.model.weather.WeatherCondition
import com.lumina.glasswidgets.app.core.model.weather.WeatherContent
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.weather.WeatherRepository
import com.lumina.glasswidgets.app.widget.engine.data.WeatherMath
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** What the cache allows us to show for [d] right now. */
fun weatherContent(d: WidgetDesign, repo: WeatherRepository, now: Long = System.currentTimeMillis()): WeatherContent {
    val w = d.weather
    val place = w.place ?: return WeatherContent.NoLocation
    val data = repo.cached(place) ?: return WeatherContent.Unavailable
    return WeatherContent.Ready(data, WeatherMath.isStale(data.fetchedAt, now, w.refreshMinutes))
}

/** Fixed illustrative numbers for design previews; always drawn with the "Sample" label. */
fun sampleForecast(now: Long): CachedForecast {
    val s = now / 1000
    val hours = List(8) { HourForecast(s + (it + 1) * 3600L, 21.0 + it % 3, if (it < 3) WeatherCondition.PARTLY_CLOUDY else WeatherCondition.CLEAR, true, 10 * it) }
    val days = List(5) { DayForecast(s + it * 86_400L, if (it % 2 == 0) WeatherCondition.PARTLY_CLOUDY else WeatherCondition.RAIN, 25.0 - it, 16.0 - it) }
    return CachedForecast(Forecast(ZoneId.systemDefault().id, CurrentWeather(s, 22.0, 23.0, 54, 12.0, WeatherCondition.PARTLY_CLOUDY, true), hours, days), now)
}

fun conditionRes(c: WeatherCondition): Int = when (c) {
    WeatherCondition.CLEAR -> R.string.weather_clear
    WeatherCondition.MAINLY_CLEAR -> R.string.weather_mainly_clear
    WeatherCondition.PARTLY_CLOUDY -> R.string.weather_partly_cloudy
    WeatherCondition.OVERCAST -> R.string.weather_overcast
    WeatherCondition.FOG -> R.string.weather_fog
    WeatherCondition.DRIZZLE -> R.string.weather_drizzle
    WeatherCondition.FREEZING_DRIZZLE -> R.string.weather_freezing_drizzle
    WeatherCondition.RAIN -> R.string.weather_rain
    WeatherCondition.FREEZING_RAIN -> R.string.weather_freezing_rain
    WeatherCondition.SNOW -> R.string.weather_snow
    WeatherCondition.RAIN_SHOWERS -> R.string.weather_rain_showers
    WeatherCondition.SNOW_SHOWERS -> R.string.weather_snow_showers
    WeatherCondition.THUNDERSTORM -> R.string.weather_thunderstorm
    WeatherCondition.THUNDERSTORM_HAIL -> R.string.weather_thunderstorm_hail
    WeatherCondition.UNKNOWN -> R.string.weather_unknown
}

/** Full spoken summary: the bitmap itself says nothing to TalkBack. */
fun WidgetBitmap.describeWeather(context: Context, d: WidgetDesign, content: WeatherContent): String {
    val w = d.weather
    val data = when (content) {
        WeatherContent.NoLocation -> return context.getString(R.string.weather_no_location)
        WeatherContent.Unavailable -> return context.getString(R.string.weather_unavailable)
        WeatherContent.Sample -> sampleForecast(System.currentTimeMillis())
        is WeatherContent.Ready -> content.data
    }
    val f = data.forecast
    fun t(c: Double) = WeatherMath.temp(c, w.tempUnit)
    val name = if (content == WeatherContent.Sample) context.getString(R.string.weather_sample) else w.place?.name.orEmpty()
    val unit = context.getString(if (w.tempUnit == TempUnit.CELSIUS) R.string.weather_celsius else R.string.weather_fahrenheit)
    val parts = mutableListOf(context.getString(R.string.weather_spoken, name, t(f.current.tempC), unit, context.getString(conditionRes(f.current.condition))))
    if (w.showHighLow) f.today()?.let { parts += context.getString(R.string.weather_high_low, t(it.highC), t(it.lowC)) }
    when (w.layout) {
        WeatherLayout.HOURLY -> f.upcomingHours().take(3).forEach { parts += "${f.clock(it.time)} ${t(it.tempC)}° ${context.getString(conditionRes(it.condition))}" }
        WeatherLayout.DAILY -> f.upcomingDays().take(3).forEach { parts += "${f.weekday(it.time)} ${context.getString(conditionRes(it.condition))} ${t(it.highC)}° ${t(it.lowC)}°" }
        WeatherLayout.DETAILED -> parts += details(context, w, f)
        WeatherLayout.CURRENT -> Unit
    }
    if (content is WeatherContent.Ready && content.stale) parts += context.getString(R.string.weather_stale, f.clock(data.fetchedAt / 1000))
    return parts.joinToString(". ")
}

private fun Forecast.at(seconds: Long) = Instant.ofEpochSecond(seconds).atZone(ZoneId.of(zoneId))
private fun Forecast.clock(seconds: Long) = at(seconds).format(DateTimeFormatter.ofPattern("HH:mm"))
private fun Forecast.weekday(seconds: Long) = at(seconds).dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.getDefault())

/** Hours still ahead: an old cache must not present the past as a forecast. */
internal fun Forecast.upcomingHours(now: Long = System.currentTimeMillis() / 1000) = hourly.filter { it.time > now }
internal fun Forecast.upcomingDays(now: Long = System.currentTimeMillis() / 1000): List<DayForecast> {
    val today = at(now).toLocalDate()
    return daily.filter { !at(it.time).toLocalDate().isBefore(today) }
}
private fun Forecast.today(): DayForecast? {
    val today = at(System.currentTimeMillis() / 1000).toLocalDate()
    return daily.firstOrNull { at(it.time).toLocalDate() == today }
}

private fun details(context: Context, w: WeatherSpec, f: Forecast): List<String> = buildList {
    val c = f.current
    if (w.showFeels) c.feelsC?.let { add(context.getString(R.string.weather_feels, WeatherMath.temp(it, w.tempUnit))) }
    if (w.showHumidity) c.humidity?.let { add(context.getString(R.string.weather_humidity, it)) }
    if (w.showWind) c.windKmh?.let {
        add(context.getString(if (w.windUnit == WindUnit.MPH) R.string.weather_wind_mph else R.string.weather_wind_kmh, WeatherMath.wind(it, w.windUnit)))
    }
    if (w.showRain) f.upcomingHours().firstOrNull()?.rainChance?.let { add(context.getString(R.string.weather_rain_chance, it)) }
}

internal fun Painter.weather(content: WeatherContent, refreshButton: Boolean = true) {
    val spec = d.weather
    val data = when (content) {
        WeatherContent.NoLocation -> return message(ctx.getString(R.string.weather_no_location), ctx.getString(R.string.weather_open_app))
        WeatherContent.Unavailable -> return message(ctx.getString(R.string.weather_unavailable), ctx.getString(R.string.weather_open_app))
        WeatherContent.Sample -> sampleForecast(now.toInstant().toEpochMilli())
        is WeatherContent.Ready -> content.data
    }
    val sample = content == WeatherContent.Sample
    val stale = content is WeatherContent.Ready && content.stale
    val f = data.forecast
    val cur = f.current
    val hDp = h / dp
    val wDp = w / dp
    val oneRow = hDp < 70
    val pad = if (oneRow) (d.glass.borderWidthDp + 6) * dp else inset + 3 * dp
    val left = pad
    val right = w - pad - if (refreshButton && hDp < 70 && spec.place != null && content != WeatherContent.Sample) 30 * dp else 0f
    // The refresh button sits at the top end (centred on one-row widgets); text stops before it.
    val reserve = if (refreshButton && spec.place != null && !sample && !oneRow) 26 * dp else 0f
    fun t(c: Double) = "${WeatherMath.temp(c, spec.tempUnit)}°"
    val unit = if (spec.tempUnit == TempUnit.CELSIUS) "C" else "F"
    val condition = ctx.getString(conditionRes(cur.condition))
    val place = if (sample) ctx.getString(R.string.weather_sample) else spec.place?.name.orEmpty()
    val small = min(11f, hDp * 0.16f)

    // A stale forecast always says so. The data credit lives in Help.
    val status = when {
        stale -> ctx.getString(R.string.weather_stale, f.clock(data.fetchedAt / 1000))
        spec.showUpdated && !oneRow && !sample -> ctx.getString(R.string.weather_updated, f.clock(data.fetchedAt / 1000))
        else -> null
    }
    val footSize = if (oneRow) 7f else 8f
    val footer = status.orEmpty()
    var placeShown = false
    // One-row widgets have no footer line unless the forecast is stale.
    val bottom = if (oneRow && status == null) h - pad else h - pad - footSize * 1.4f * dp
    val top = pad

    fun highLow(): String? = if (!spec.showHighLow) null else f.upcomingDays().firstOrNull()?.let {
        ctx.getString(R.string.weather_high_low, WeatherMath.temp(it.highC, spec.tempUnit), WeatherMath.temp(it.lowC, spec.tempUnit))
    }

    /** Icon, big temperature, then place and condition in words. */
    fun header(y0: Float, height: Float) {
        val tempSize = min(d.text.sizeSp.toFloat(), height / dp * 0.62f).coerceAtLeast(12f)
        val tp = paint(tempSize, bold = true)
        val temp = t(cur.tempC) + unit
        val iconR = min(height * 0.36f, tempSize * dp * 0.55f)
        val tw = tp.measureText(temp)
        icon(cur.condition, cur.isDay, left + iconR, y0 + height / 2, iconR, spec)
        val tx = left + iconR * 2 + 4 * dp
        line(temp, tp, tx, if (y0 <= pad) right - reserve else right, y0 + height / 2 + tp.textSize * 0.35f, TextAlignment.START)
        val sx = tx + tw + 6 * dp
        val sub = min(small + 1f, height / dp * 0.3f)
        val end = if (y0 <= pad) right - reserve else right
        if (end - sx > 36 * dp) {
            line(place, paint(sub, bold = true), sx, end, y0 + height / 2 - 1 * dp, TextAlignment.START)
            line(condition, paint(sub), sx, end, y0 + height / 2 + sub * dp * 1.15f, TextAlignment.START)
            placeShown = true
        }
    }

    if (oneRow && wDp < 170) {
        // 2 x 1: temperature with the place under it, centred in the space left of the refresh button.
        val tp = paint(hDp * 0.4f, bold = true)
        val temp = t(cur.tempC) + unit
        val iconR = hDp * 0.2f * dp
        val x0 = left + 2 * dp
        line(temp, tp, x0 + iconR * 2 + 4 * dp, right, h * 0.52f, TextAlignment.START)
        icon(cur.condition, cur.isDay, x0 + iconR, h * 0.52f - tp.textSize * 0.35f, iconR, spec)
        line(if (stale) footer else place, paint(hDp * 0.23f), x0, right, h * 0.83f, TextAlignment.START)
        return
    }

    when (spec.layout) {
        WeatherLayout.CURRENT -> if (hDp < 100) {
            header(top, bottom - top)
        } else {
            val area = bottom - top
            header(top, area * 0.45f)
            // Place first: on a narrow widget the header had room for the temperature only.
            val lines = if (placeShown) listOfNotNull(highLow()) else listOfNotNull(place, condition, highLow())
            val step = area * 0.55f / lines.size.coerceAtLeast(1)
            val size = min(small + 1f, step / dp * 0.75f)
            lines.forEachIndexed { i, text -> line(text, paint(size), left, right, top + area * 0.45f + step * (i + 0.75f)) }
            placeShown = true
        }
        WeatherLayout.HOURLY -> {
            val headH = if (hDp < 100) 0f else (bottom - top) * (if (hDp > 200) 0.3f else 0.45f)
            if (headH > 0f) header(top, headH)
            // One row has no room for a place line under the hours.
            if (oneRow) placeShown = true
            val count = ((wDp - 16) / 46).toInt().coerceIn(2, 6)
            val hours = f.upcomingHours().take(count)
            if (hours.isEmpty()) line(ctx.getString(R.string.weather_no_forecast), paint(small), left, right, (top + headH + bottom) / 2)
            else {
                // Keep the columns together instead of spreading time and temperature to opposite edges.
                val block = min(bottom - top - headH, 90 * dp)
                val y0 = top + headH + (bottom - top - headH - block) / 2
                columns(hours.map { Triple(f.clock(it.time), it.condition to it.isDay, t(it.tempC)) }, left, right, y0, if (oneRow) h - 5 * dp else y0 + block, spec)
            }
        }
        WeatherLayout.DAILY -> {
            val tall = hDp > 200
            val days = f.upcomingDays()
            if (days.isEmpty()) line(ctx.getString(R.string.weather_no_forecast), paint(small), left, right, (top + bottom) / 2)
            else if (!tall) {
                // Short and wide: days side by side, with the place on top.
                line(place, paint(small, bold = true), left, right - reserve, top + small * dp)
                placeShown = true
                val count = ((wDp - 16) / 56).toInt().coerceIn(2, 5)
                columns(days.take(count).map { Triple(f.weekday(it.time), it.condition to true, "${t(it.highC)} ${t(it.lowC)}") }, left, right, top + small * dp * 1.6f, bottom, spec)
            } else {
                val headH = (bottom - top) * 0.26f
                header(top, headH)
                val rows = days.take(5)
                val rowH = (bottom - top - headH) / rows.size
                val span = right - left
                rows.forEachIndexed { i, day ->
                    val cy = top + headH + rowH * (i + 0.5f)
                    val p = paint(min(14f, rowH / dp * 0.45f))
                    val base = cy + p.textSize * 0.35f
                    line(f.weekday(day.time), p, left, left + span * 0.2f, base, TextAlignment.START)
                    icon(day.condition, true, left + span * 0.26f, cy, min(rowH * 0.36f, 11 * dp), spec)
                    line(ctx.getString(conditionRes(day.condition)), p, left + span * 0.33f, left + span * 0.68f, base, TextAlignment.START)
                    line("${t(day.highC)} / ${t(day.lowC)}", p, left + span * 0.7f, right, base, TextAlignment.END)
                }
            }
        }
        WeatherLayout.DETAILED -> {
            val headH = (bottom - top) * (if (hDp > 200) 0.3f else 0.36f)
            header(top, headH)
            val all = listOfNotNull(highLow()) + details(ctx, spec, f)
            val cols = if (wDp >= 200) 2 else 1
            // Show what fits at a readable size; the rest is left out rather than squeezed.
            val area = bottom - top - headH
            val items = all.take(maxOf(1, (area / (13 * dp)).toInt()) * cols)
            val rows = (items.size + cols - 1) / cols
            if (rows > 0) {
                val rowH = min(area / rows, 30 * dp)
                val y0 = top + headH + (area - rowH * rows) / 2
                val p = paint(min(14f, rowH / dp * 0.75f))
                val cw = (right - left) / cols
                items.forEachIndexed { i, text ->
                    val x = left + cw * (i % cols)
                    line(text, p, x, x + cw - 4 * dp, y0 + rowH * (i / cols) + (rowH + p.textSize * 0.7f) / 2)
                }
            }
        }
    }
    if (placeShown) { if (footer.isNotEmpty()) line(footer, paint(footSize), left, right, h - pad, TextAlignment.END) }
    else {
        val split = left + (right - left) * 0.4f
        line(place, paint(footSize + 1f, bold = true), left, split - 2 * dp, h - pad, TextAlignment.START)
        line(footer, paint(footSize), split, right, h - pad, TextAlignment.END)
    }
}

private fun Painter.message(title: String, hint: String) {
    val size = min(13f, h / dp * 0.2f)
    line(title, paint(size, bold = true), inset / 2, w - inset / 2, h / 2)
    line(hint, paint(size * 0.85f), inset / 2, w - inset / 2, h / 2 + size * dp * 1.3f)
}

private fun Painter.columns(items: List<Triple<String, Pair<WeatherCondition, Boolean>, String>>, x0: Float, x1: Float, y0: Float, y1: Float, spec: WeatherSpec) {
    val cw = (x1 - x0) / items.size
    val hh = y1 - y0
    val compact = hh / dp < 40f
    val size = if (compact) 9f else min(12f, hh / dp * 0.22f)
    items.forEachIndexed { i, (label, sky, temp) ->
        val x = x0 + cw * i
        if (compact) {
            // One-row widgets: time on top, icon beside the temperature.
            line(label, paint(size), x, x + cw, y0 + size * dp, TextAlignment.CENTER)
            icon(sky.first, sky.second, x + cw * 0.25f, y1 - 5 * dp, min(5 * dp, cw * 0.18f), spec)
            line(temp, paint(size + 1f, bold = true), x + cw * 0.45f, x + cw, y1 - 1 * dp, TextAlignment.START)
            return@forEachIndexed
        }
        line(label, paint(size), x, x + cw, y0 + size * dp, TextAlignment.CENTER)
        icon(sky.first, sky.second, x + cw / 2, y0 + hh * 0.52f, min(hh * 0.18f, cw * 0.32f), spec)
        line(temp, paint(size, bold = true), x, x + cw, y1 - 1 * dp, TextAlignment.CENTER)
    }
}

private fun Painter.icon(condition: WeatherCondition, isDay: Boolean, cx: Float, cy: Float, r: Float, spec: WeatherSpec) =
    drawWeatherIcon(c, condition, isDay, cx, cy, r, if (spec.icon == WeatherIconStyle.MONO) textColor else null)

/** Original vector artwork for every condition, day and night. */
internal fun drawWeatherIcon(c: Canvas, condition: WeatherCondition, isDay: Boolean, cx: Float, cy: Float, r: Float, mono: Int?) {
    fun paint(colour: Long, stroke: Float = 0f) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = mono ?: colour.toInt()
        if (stroke > 0f) { style = Paint.Style.STROKE; strokeWidth = stroke; strokeCap = Paint.Cap.ROUND }
    }
    fun sun(x: Float, y: Float, s: Float) {
        c.drawCircle(x, y, s * 0.48f, paint(0xFFF5D68D))
        val ray = paint(0xFFF5D68D, s * 0.14f)
        for (i in 0 until 8) {
            val a = Math.toRadians(i * 45.0)
            val dx = cos(a).toFloat(); val dy = sin(a).toFloat()
            c.drawLine(x + dx * s * 0.68f, y + dy * s * 0.68f, x + dx * s * 0.92f, y + dy * s * 0.92f, ray)
        }
    }
    fun moon(x: Float, y: Float, s: Float) {
        val path = Path().apply { addCircle(x, y, s * 0.7f, Path.Direction.CW) }
        path.op(Path().apply { addCircle(x + s * 0.38f, y - s * 0.28f, s * 0.6f, Path.Direction.CW) }, Path.Op.DIFFERENCE)
        c.drawPath(path, paint(0xFFDCE6F5))
    }
    fun cloud(x: Float, y: Float, s: Float, colour: Long = 0xFFDCE6F5) {
        val path = Path().apply {
            addCircle(x - s * 0.45f, y + s * 0.1f, s * 0.38f, Path.Direction.CW)
            addCircle(x + s * 0.05f, y - s * 0.18f, s * 0.52f, Path.Direction.CW)
            addCircle(x + s * 0.52f, y + s * 0.12f, s * 0.36f, Path.Direction.CW)
            addRoundRect(RectF(x - s * 0.83f, y + s * 0.02f, x + s * 0.88f, y + s * 0.48f), s * 0.23f, s * 0.23f, Path.Direction.CW)
        }
        c.drawPath(path, paint(colour))
    }
    fun sky() = if (isDay) sun(cx, cy, r) else moon(cx, cy, r)
    fun drops(colour: Long, length: Float) {
        for (i in -1..1) {
            val x = cx + i * r * 0.5f
            c.drawLine(x, cy + r * 0.48f, x - r * length * 0.4f, cy + r * (0.48f + length), paint(colour, r * 0.14f))
        }
    }
    when (condition) {
        WeatherCondition.CLEAR -> sky()
        WeatherCondition.MAINLY_CLEAR, WeatherCondition.PARTLY_CLOUDY -> {
            if (isDay) sun(cx + r * 0.3f, cy - r * 0.3f, r * 0.7f) else moon(cx + r * 0.3f, cy - r * 0.3f, r * 0.75f)
            cloud(cx - r * 0.12f, cy + r * 0.25f, r * if (condition == WeatherCondition.MAINLY_CLEAR) 0.6f else 0.85f)
        }
        WeatherCondition.OVERCAST -> { cloud(cx + r * 0.25f, cy - r * 0.3f, r * 0.7f, 0xFFA0AEC0); cloud(cx - r * 0.1f, cy + r * 0.15f, r * 0.9f) }
        WeatherCondition.FOG -> {
            cloud(cx, cy - r * 0.3f, r * 0.8f)
            for (i in 0..2) {
                val y = cy + r * (0.35f + i * 0.28f)
                c.drawLine(cx - r * 0.75f + i * r * 0.1f, y, cx + r * 0.65f + i * r * 0.1f, y, paint(0xFFA0AEC0, r * 0.14f))
            }
        }
        WeatherCondition.DRIZZLE, WeatherCondition.FREEZING_DRIZZLE -> { cloud(cx, cy - r * 0.2f, r * 0.9f); drops(0xFF83B9FF, 0.22f) }
        WeatherCondition.RAIN, WeatherCondition.FREEZING_RAIN, WeatherCondition.RAIN_SHOWERS -> {
            if (condition == WeatherCondition.RAIN_SHOWERS) sky()
            cloud(cx, cy - r * 0.2f, r * 0.9f); drops(0xFF83B9FF, 0.45f)
        }
        WeatherCondition.SNOW, WeatherCondition.SNOW_SHOWERS -> {
            if (condition == WeatherCondition.SNOW_SHOWERS) sky()
            cloud(cx, cy - r * 0.2f, r * 0.9f)
            for (i in -1..1) c.drawCircle(cx + i * r * 0.48f, cy + r * (if (i == 0) 0.86f else 0.64f), r * 0.12f, paint(0xFFF4F7FC))
        }
        WeatherCondition.THUNDERSTORM, WeatherCondition.THUNDERSTORM_HAIL -> {
            cloud(cx, cy - r * 0.2f, r * 0.9f, 0xFFA0AEC0)
            val bolt = Path().apply {
                moveTo(cx + r * 0.1f, cy + r * 0.15f); lineTo(cx - r * 0.3f, cy + r * 0.65f); lineTo(cx - r * 0.02f, cy + r * 0.65f)
                lineTo(cx - r * 0.12f, cy + r); lineTo(cx + r * 0.34f, cy + r * 0.45f); lineTo(cx + r * 0.05f, cy + r * 0.45f); close()
            }
            c.drawPath(bolt, paint(0xFFF5D68D))
            if (condition == WeatherCondition.THUNDERSTORM_HAIL) for (x in listOf(-0.6f, 0.6f)) c.drawCircle(cx + r * x, cy + r * 0.7f, r * 0.12f, paint(0xFFF4F7FC))
        }
        WeatherCondition.UNKNOWN -> cloud(cx, cy, r * 0.9f, 0xFFA0AEC0)
    }
}
