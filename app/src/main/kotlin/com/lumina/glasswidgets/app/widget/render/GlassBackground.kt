package com.lumina.glasswidgets.app.widget.render

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import kotlin.math.min
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import android.graphics.RadialGradient
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import androidx.core.graphics.ColorUtils
import com.lumina.glasswidgets.app.core.model.design.GlassSpec
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Draws the glass layers as a bounded bitmap. This is a simulated glass look (tint, gradient, sheen, border);
 * Android widgets cannot blur the wallpaper behind them.
 */
object GlassBackground {
    /** Longest side in px; RemoteViews bitmaps count against a per-update memory limit. */
    const val MAX_SIDE_PX = 720

    fun render(spec: GlassSpec, widthDp: Int, heightDp: Int, density: Float): Bitmap {
        val w0 = max(1f, widthDp * density)
        val h0 = max(1f, heightDp * density)
        val scale = minOf(1f, MAX_SIDE_PX / max(w0, h0))
        val w = max(1, (w0 * scale).roundToInt())
        val h = max(1, (h0 * scale).roundToInt())
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val border = spec.borderWidthDp * density * scale
        val r = spec.cornerRadiusDp * density * scale
        val rect = RectF(border / 2, border / 2, w - border / 2, h - border / 2)
        val rr = minOf(r, rect.width() / 2, rect.height() / 2)

        val a = (spec.backgroundOpacity * 255).roundToInt()
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                ColorUtils.setAlphaComponent(spec.tintArgb, a),
                ColorUtils.setAlphaComponent(spec.gradientEndArgb, a),
                Shader.TileMode.CLAMP,
            )
        }
        c.drawRoundRect(rect, rr, rr, fill)

        c.save()
        c.clipPath(Path().apply { addRoundRect(rect, rr, rr, Path.Direction.CW) })
        material(c, spec, w.toFloat(), h.toFloat(), density * scale)
        c.restore()
        if (spec.highlight > 0f) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, 0f, h * 0.5f,
                    white(spec.highlight * 170), 0x00FFFFFF, Shader.TileMode.CLAMP,
                )
            }
            c.drawRoundRect(rect, rr, rr, p)
        }
        if (spec.reflection > 0f) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(0x00FFFFFF, white(spec.reflection * 120), 0x00FFFFFF, white(spec.reflection * 55), 0x00FFFFFF),
                    floatArrayOf(0.22f, 0.34f, 0.44f, 0.52f, 0.62f), Shader.TileMode.CLAMP,
                )
            }
            c.drawRoundRect(rect, rr, rr, p)
        }
        // Depth: the lower half falls into shade and a rim catches light. Scaled by opacity so clear glass stays clear.
        val depth = spec.backgroundOpacity
        if (depth > 0f) {
            fun black(alpha: Int) = ColorUtils.setAlphaComponent(0x000000, (alpha * depth).roundToInt())
            fun white(alpha: Int) = ColorUtils.setAlphaComponent(0xFFFFFF, (alpha * depth).roundToInt())
            c.drawRoundRect(rect, rr, rr, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(0f, h * 0.55f, 0f, h.toFloat(), black(0), black(55), Shader.TileMode.CLAMP)
            })
            val rim = 1.5f * density * scale
            val inner = RectF(rect).apply { inset(border / 2 + rim / 2, border / 2 + rim / 2) }
            val innerRadius = (rr - border / 2 - rim / 2).coerceAtLeast(0f)
            c.drawRoundRect(inner, innerRadius, innerRadius, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = rim
                shader = LinearGradient(0f, 0f, 0f, h.toFloat(), intArrayOf(white(120), white(0), black(90)), null, Shader.TileMode.CLAMP)
            })
        }
        if (border > 0f) {
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = border
                color = ColorUtils.setAlphaComponent(spec.borderArgb, (spec.borderOpacity * 255).roundToInt())
            }
            c.drawRoundRect(rect, rr, rr, p)
        }
        return bmp
    }

    private fun white(alpha: Float) = ColorUtils.setAlphaComponent(0xFFFFFF, alpha.roundToInt().coerceIn(0, 255))

    /** The signature of each material, so two materials differ by more than their colour. Fades with the background. */
    private fun material(c: Canvas, spec: GlassSpec, w: Float, h: Float, px: Float) {
        val k = spec.backgroundOpacity
        if (k <= 0f) return
        val long = max(w, h)
        val short = min(w, h)
        fun glow(x: Float, y: Float, r: Float, color: Int, alpha: Int) = c.drawCircle(x, y, r, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(x, y, r, ColorUtils.setAlphaComponent(color, (alpha * k).roundToInt()), ColorUtils.setAlphaComponent(color, 0), Shader.TileMode.CLAMP)
        })
        fun line(alpha: Int, width: Float, color: Int = 0xFFFFFF) = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = width * px; this.color = ColorUtils.setAlphaComponent(color, (alpha * k).roundToInt())
        }
        fun disc(x: Float, y: Float, r: Float, alpha: Int) {
            c.drawCircle(x, y, r, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = white(alpha * k) })
            c.drawCircle(x, y, r, line(alpha * 2, 1f))
        }
        when (spec.material) {
            GlassMaterial.LIQUID -> {
                glow(w * 0.12f, h * 0.1f, long * 0.45f, 0x83B9FF, 150)
                glow(w * 0.92f, h * 0.95f, long * 0.5f, 0x9BEBD9, 130)
                disc(w * 0.9f, h * 0.12f, short * 0.2f, 28)
                disc(w * 0.08f, h * 0.92f, short * 0.13f, 24)
            }
            GlassMaterial.FROSTED -> {
                val grain = Paint().apply { color = white(70 * k) }
                val random = java.util.Random(7)
                repeat(420) { c.drawCircle(random.nextFloat() * w, random.nextFloat() * h, px * 0.7f, grain) }
                glow(w * 0.85f, h * 0.15f, long * 0.45f, 0xFFFFFF, 90)
            }
            GlassMaterial.SMOKED -> {
                val band = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = white(16 * k) }
                for (i in 0..2) {
                    val x = w * (0.45f + i * 0.2f)
                    c.drawPath(Path().apply { moveTo(x, 0f); lineTo(x + w * 0.09f, 0f); lineTo(x - w * 0.18f, h); lineTo(x - w * 0.27f, h); close() }, band)
                }
                glow(w * 0.05f, h, long * 0.55f, 0x83B9FF, 80)
            }
            GlassMaterial.CRYSTAL -> {
                val facet = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = white(38 * k) }
                c.drawPath(Path().apply { moveTo(w * 0.58f, 0f); lineTo(w, 0f); lineTo(w, h * 0.55f); close() }, facet)
                c.drawPath(Path().apply { moveTo(0f, h * 0.55f); lineTo(w * 0.36f, h); lineTo(0f, h); close() }, facet)
                c.drawLine(w * 0.58f, 0f, w, h * 0.55f, line(150, 1f))
                c.drawLine(0f, h * 0.55f, w * 0.36f, h, line(120, 1f))
            }
            GlassMaterial.HOLOGRAPHIC -> {
                c.drawRect(0f, 0f, w, h, Paint().apply {
                    shader = LinearGradient(0f, h, w, 0f,
                        intArrayOf(0xFF5FE3FF.toInt(), 0xFFB57BFF.toInt(), 0xFFFF7BC0.toInt(), 0xFFFFD36E.toInt(), 0xFF6CF2C2.toInt()), null, Shader.TileMode.CLAMP)
                    alpha = (80 * k).roundToInt()
                })
                glow(w * 0.75f, h * 0.2f, long * 0.4f, 0xFFFFFF, 90)
            }
            GlassMaterial.NEON -> {
                glow(0f, 0f, long * 0.55f, 0x00E5FF, 120)
                glow(w, h, long * 0.55f, 0xFF2FB9, 120)
                val inset = 5 * px
                val r = (spec.cornerRadiusDp * px - inset).coerceAtLeast(0f)
                c.drawRoundRect(RectF(inset, inset, w - inset, h - inset), r, r, line(170, 1.2f, 0x6CFCEB))
            }
            GlassMaterial.PASTEL -> {
                glow(w * 0.1f, h * 0.15f, long * 0.45f, 0xFFB38A, 130)
                glow(w * 0.9f, h * 0.2f, long * 0.4f, 0xC7A6FF, 130)
                glow(w * 0.7f, h, long * 0.45f, 0x8FE3D0, 130)
                disc(w * 0.93f, h * 0.85f, short * 0.14f, 70)
            }
            GlassMaterial.LUXURY -> {
                val inset = 5 * px
                val r = (spec.cornerRadiusDp * px - inset).coerceAtLeast(0f)
                c.drawRoundRect(RectF(inset, inset, w - inset, h - inset), r, r, line(150, 0.8f, 0xF5D68D))
                glow(w * 0.5f, 0f, long * 0.5f, 0xF5D68D, 60)
            }
        }
    }
}
