package com.lumina.glasswidgets.app.widget.render

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalInspectionMode
import com.lumina.glasswidgets.app.core.model.weather.WeatherContent
import com.lumina.glasswidgets.app.widget.provider.widgetEntry
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.parts
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.FusionLayout
import androidx.compose.ui.res.stringResource
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.design.weather
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.domain.music.MusicRules
import com.lumina.glasswidgets.app.widget.engine.data.AnalogMath
import com.lumina.glasswidgets.app.widget.engine.data.BatteryReading
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/** Editor/simulator preview for every category. Bitmap kinds use the installed renderer's own bitmap code. */
@Composable
fun WidgetPreview(design: WidgetDesign, modifier: Modifier = Modifier, scale: Float = 1f) {
    Box(modifier, contentAlignment = Alignment.Center) { PreviewBody(design, design.size.widthDp * scale, design.size.heightDp * scale) }
}

@Composable
fun FitWidgetPreview(design: WidgetDesign, modifier: Modifier = Modifier, maxScale: Float = 1.6f) {
    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val s = min(
            min(this@BoxWithConstraints.maxWidth.value / design.size.widthDp, if (this@BoxWithConstraints.maxHeight.value.isFinite()) this@BoxWithConstraints.maxHeight.value / design.size.heightDp else maxScale),
            maxScale,
        )
        PreviewBody(design, design.size.widthDp * s, design.size.heightDp * s)
    }
}

@Composable
private fun PreviewBody(design: WidgetDesign, wDp: Float, hDp: Float) {
    val context = LocalContext.current
    val locale = LocalConfiguration.current.locales[0]
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) { while (true) { delay(20_000); tick++ } }
    // Weather reads the shared cache and redraws when a fetch lands; layout previews have no app graph.
    // A Fusion preview watches whatever its components show.
    val kinds = remember(design) { design.parts().map { it.kind }.toSet() }
    val weatherRepo = if (DesignKind.WEATHER in kinds && !LocalInspectionMode.current) remember { context.widgetEntry().weather() } else null
    val weatherVersion = weatherRepo?.updates?.collectAsState()?.value ?: 0
    val musicRepo = if (DesignKind.MUSIC in kinds && !LocalInspectionMode.current) remember { context.widgetEntry().music() } else null
    LaunchedEffect(musicRepo) { withContext(Dispatchers.Default) { musicRepo?.refresh() } }
    val musicState = musicRepo?.state?.collectAsState()?.value
    // Without access a preview is a labelled sample; the installed widget says access is required instead.
    val music = musicState?.let { MusicRules.content(it, design.music) }?.takeIf { it != MusicContent.AccessNeeded } ?: MusicContent.Sample
    val bmp by produceState<android.graphics.Bitmap?>(null, design, tick, locale, weatherVersion, music, musicState) {
        value = withContext(Dispatchers.Default) {
            val d = context.resources.displayMetrics.density
            val w = design.size.widthDp; val h = design.size.heightDp
            if (design.kind == DesignKind.APP_SHORTCUTS) ShortcutPainter.composite(context, design, w, h, d)
            else if (design.kind == DesignKind.DIGITAL_CLOCK) FusionRenderer.digital(context, design, w, h, d, ZonedDateTime.now(ZoneId.systemDefault()), locale)
            else if (design.kind == DesignKind.FUSION) FusionRenderer.composite(
                context, design, w, h, d, ZonedDateTime.now(ZoneId.systemDefault()),
                if (DesignKind.BATTERY in kinds) WidgetRenderer.readBattery(context) else BatteryReading(null, false), locale,
                { child -> previewWeather(child, weatherRepo) },
                // Each component has its own player choice.
                { child -> musicState?.let { MusicRules.content(it, child.music) }?.takeIf { it != MusicContent.AccessNeeded } ?: MusicContent.Sample },
            )
            else WidgetBitmap.render(context, design, w, h, d, ZonedDateTime.now(ZoneId.systemDefault()), if (design.kind == DesignKind.BATTERY) WidgetRenderer.readBattery(context) else BatteryReading(null, false), locale,
                previewWeather(design, weatherRepo), music)
        }
    }
    val fusionSpoken = if (design.kind != DesignKind.FUSION) "" else stringResource(
        R.string.fusion_spoken, stringResource(design.fusion.layout.titleRes), design.fusion.components.map { stringResource(it.kind.nameRes) }.joinToString(", "),
    )
    val spoken = when (design.kind) {
        DesignKind.FUSION -> fusionSpoken
        DesignKind.WEATHER -> WidgetBitmap.describeWeather(context, design, previewWeather(design, weatherRepo))
        DesignKind.MUSIC -> WidgetBitmap.describeMusic(context, design, music)
        DesignKind.DIGITAL_CLOCK -> remember(tick) { ZonedDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")) }
        else -> design.name
    }
    Box(Modifier.size(wDp.dp, hDp.dp).semantics { contentDescription = spoken }) {
        bmp?.let { Image(it.asImageBitmap(), null, Modifier.fillMaxSize()) }
        if (design.kind == DesignKind.ANALOG_CLOCK) AnalogHands(design, tick)
    }
}

/** Approximates the native AnalogClock hands (same 200-unit geometry as res/drawable/analog_*_*.xml). */
@Composable
private fun AnalogHands(design: WidgetDesign, tick: Long) {
    val a = design.analog
    val t = remember(tick) { ZonedDateTime.now().toLocalTime() }
    Canvas(Modifier.fillMaxSize()) {
        val u = min(size.width, size.height) / 200f
        val c = Offset(size.width / 2, size.height / 2)
        fun hand(angle: Float, len: Float, width: Float, tone: Int) {
            val r = Math.toRadians(angle - 90.0)
            val dir = Offset(cos(r).toFloat(), sin(r).toFloat())
            drawLine(Color(tone), c - dir * (8 * u), c + dir * (len * u), width * u, StrokeCap.Butt)
        }
        hand(AnalogMath.hourAngle(t), 42f, 7f, a.hourHand.argb)
        hand(AnalogMath.minuteAngle(t), 78f, 5f, a.minuteHand.argb)
        drawCircle(Color(a.pinArgb), 7 * u, c)
    }
}

internal val FusionLayout.titleRes: Int
    get() = when (this) {
        FusionLayout.SPLIT -> R.string.fusion_split
        FusionLayout.STACK -> R.string.fusion_stack
        FusionLayout.GRID -> R.string.fusion_grid
        FusionLayout.FOCUS -> R.string.fusion_focus
    }

private fun previewWeather(d: WidgetDesign, repo: com.lumina.glasswidgets.app.domain.weather.WeatherRepository?): WeatherContent =
    if (repo == null || d.weather.place == null) WeatherContent.Sample else weatherContent(d, repo)
