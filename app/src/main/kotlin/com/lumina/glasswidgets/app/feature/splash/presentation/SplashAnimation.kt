package com.lumina.glasswidgets.app.feature.splash.presentation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Stable
import com.lumina.glasswidgets.app.core.designsystem.brand.GlassyLogoProgress

private const val TOTAL_MILLIS = 1400
private val Decelerate: Easing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/**
 * One clock (0..1400 ms) drives every entrance segment. Segments are read lazily from
 * draw/layer lambdas, so playing the animation causes no recomposition. Under a zero
 * system animator scale Compose finishes the clock immediately (reduced motion).
 */
@Stable
internal class SplashTimeline {
    private val clock = Animatable(0f)

    suspend fun play() {
        clock.animateTo(TOTAL_MILLIS.toFloat(), tween(TOTAL_MILLIS, easing = LinearEasing))
    }

    /** Jump to the fully revealed state (previews, tests). */
    suspend fun finish() {
        clock.snapTo(TOTAL_MILLIS.toFloat())
    }

    private fun segment(start: Int, duration: Int): Float =
        Decelerate.transform(((clock.value - start) / duration).coerceIn(0f, 1f))

    fun ambient(): Float = segment(0, 300)
    fun wordmark(): Float = segment(700, 600)
    fun tagline(): Float = segment(950, 450)

    val logo = GlassyLogoProgress(
        rear = { segment(100, 650) },
        front = { segment(200, 650) },
        reflection = { ((clock.value - 850) / 550f).coerceIn(0f, 1f) },
    )
}
