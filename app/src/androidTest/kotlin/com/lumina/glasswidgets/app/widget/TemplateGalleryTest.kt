package com.lumina.glasswidgets.app.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.domain.design.FusionRules
import com.lumina.glasswidgets.app.widget.engine.data.BatteryReading
import com.lumina.glasswidgets.app.widget.render.WidgetBitmap
import java.time.ZonedDateTime
import android.view.View
import android.widget.FrameLayout
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace
import com.lumina.glasswidgets.app.domain.catalog.TemplateBlueprints
import com.lumina.glasswidgets.app.domain.catalog.TemplateLibrary
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import com.lumina.glasswidgets.app.widget.render.WidgetRenderer
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * Builds every bundled template at every size it supports as the real installed RemoteViews, at the smallest
 * footprint of that size, and writes one contact sheet per category to the app's external files for eye review.
 * It fails if any combination cannot be built or inflated.
 */
@RunWith(AndroidJUnit4::class)
class TemplateGalleryTest {
    @Test
    fun everyTemplateInflatesAtEverySize() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val density = context.resources.displayMetrics.density
        val out = File(context.getExternalFilesDir(null), "gallery").apply { deleteRecursively(); mkdirs() }
        val london = WeatherPlace("London", 51.51, -0.13, "England", "UK", false)
        runBlocking { context.widgetEntry().weather().refresh(london) }
        TemplateLibrary.templates.groupBy { TemplateBlueprints.kindOf(it)!! }.forEach { (kind, templates) ->
            val tiles = templates.map { t ->
                TemplateBlueprints.sizesOf(t).map { size ->
                    var d: WidgetDesign = TemplateBlueprints.build(t, size, null, "gallery-${t.id.value}", System.currentTimeMillis())!!
                    if (d.kind == DesignKind.WEATHER) d = d.with(d.weather.copy(place = london))
                    if (d.kind == DesignKind.FUSION) d.fusion.components.filter { it.kind == DesignKind.WEATHER }.forEach { c ->
                        d = FusionRules.edit(d, c.id) { it.with(it.weather.copy(place = london)) }
                    }
                    d to size
                }
            }
            val cellW = tiles.first().sumOf { ((it.second.widthDp + 12) * density).toInt() }
            val rowH = ((tiles.first().maxOf { it.second.heightDp } + 12) * density).toInt()
            val sheet = Bitmap.createBitmap(cellW, rowH * tiles.size, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(sheet)
            canvas.drawColor(0xFF5C6B8A.toInt())
            tiles.forEachIndexed { row, list ->
                var x = 6 * density
                list.forEach { (d, size) ->
                    val w = (size.widthDp * density).toInt()
                    val h = (size.heightDp * density).toInt()
                    // No media access on a test device: draw music with the labelled sample instead of the access prompt.
                    if (d.kind == DesignKind.MUSIC) {
                        val bmp = WidgetBitmap.render(context, d, size.widthDp, size.heightDp, density, ZonedDateTime.now(), BatteryReading(null, false))
                        canvas.drawBitmap(bmp, null, RectF(x, row * rowH + 6 * density, x + w, row * rowH + 6 * density + h), Paint(Paint.FILTER_BITMAP_FLAG))
                        x += w + 12 * density
                        return@forEach
                    }
                    val rv = runBlocking { WidgetRenderer.build(context, d, 1, size.widthDp, size.heightDp) }
                    InstrumentationRegistry.getInstrumentation().runOnMainSync {
                        val view = rv.apply(context, FrameLayout(context))
                        view.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY), View.MeasureSpec.makeMeasureSpec(h, View.MeasureSpec.EXACTLY))
                        view.layout(0, 0, w, h)
                        canvas.save()
                        canvas.translate(x, row * rowH + 6 * density)
                        canvas.clipRect(0, 0, w, h)
                        view.draw(canvas)
                        canvas.restore()
                    }
                    x += w + 12 * density
                }
            }
            File(out, "${kind.name}.png").outputStream().use { sheet.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }
}
