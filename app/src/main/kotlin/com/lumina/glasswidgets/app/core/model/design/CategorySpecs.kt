package com.lumina.glasswidgets.app.core.model.design

import com.lumina.glasswidgets.app.core.model.weather.WeatherPlace

/*
 * Category-specific configuration. It lives in WidgetDesign.extras (flat string map, stored as "x.<key>") so the
 * file format stays additive: a design without these keys decodes to the defaults, no schema bump is needed.
 */

private inline fun <reified E : Enum<E>> Map<String, String>.enumOr(k: String, d: E): E =
    this[k]?.let { runCatching { enumValueOf<E>(it) }.getOrNull() } ?: d

private fun Map<String, String>.intOr(k: String, d: Int, r: IntRange) = (this[k]?.toIntOrNull() ?: d).coerceIn(r)
private fun Map<String, String>.floatOr(k: String, d: Float) = (this[k]?.toFloatOrNull()?.takeIf { it.isFinite() } ?: d).coerceIn(0f, 1f)
private fun Map<String, String>.boolOr(k: String, d: Boolean) = this[k]?.toBooleanStrictOrNull() ?: d
private fun Map<String, String>.argbOr(k: String, d: Int) = this[k]?.toLongOrNull(16)?.toInt() ?: d
private fun Int.hex() = toUInt().toString(16)

// ---------- Analog clock ----------
enum class AnalogPreset { CRYSTAL_CLASSIC, MINIMAL_DIAL, MIDNIGHT_GLASS, LUXURY_ROMAN }
enum class MarkerStyle { ARABIC, ROMAN, MINIMAL, NONE }

/** Hands are native AnalogClock drawables, so their colour is one of these prebuilt tones, not free RGB. */
enum class HandTone(val argb: Int) { WHITE(0xFFF4F7FC.toInt()), DARK(0xFF1B2230.toInt()), GOLD(0xFFF5D68D.toInt()), AQUA(0xFF9BEBD9.toInt()) }

data class AnalogSpec(
    val preset: AnalogPreset = AnalogPreset.CRYSTAL_CLASSIC,
    val faceArgb: Int = 0xFFFFFFFF.toInt(),
    val hourHand: HandTone = HandTone.WHITE,
    val minuteHand: HandTone = HandTone.AQUA,
    val pinArgb: Int = 0xFFF5D68D.toInt(),
    val markers: MarkerStyle = MarkerStyle.ARABIC,
    val showDate: Boolean = false,
)

// ---------- Battery ----------
enum class BatteryLayout(val sizes: Set<DesignSize>) {
    RING(setOf(DesignSize.W2H2, DesignSize.W4H2)),
    BAR(setOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
    VERTICAL(setOf(DesignSize.W2H2, DesignSize.W4H2)),
    MINIMAL(setOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
}

data class BatterySpec(
    val layout: BatteryLayout = BatteryLayout.RING,
    val progressArgb: Int = 0xFF66E8B5.toInt(),
    val trackArgb: Int = 0x33FFFFFF,
    val thicknessDp: Int = 8,
    val chargingArgb: Int = 0xFFF5D68D.toInt(),
    val lowArgb: Int = 0xFFFF7B8B.toInt(),
    /** When on: low (<=20%) uses [lowArgb], charging uses [chargingArgb], otherwise [progressArgb]. */
    val useThresholds: Boolean = true,
    val showLabel: Boolean = true,
    val showIcon: Boolean = true,
)

// ---------- Calendar ----------
enum class CalendarLayout(val sizes: Set<DesignSize>) {
    LARGE_DATE(setOf(DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
    COMPACT(setOf(DesignSize.W4H1, DesignSize.W2H2, DesignSize.W4H2)),
    WEEK_STRIP(setOf(DesignSize.W4H1, DesignSize.W4H2)),
    MONTH_GRID(setOf(DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
}

data class CalendarSpec(
    val layout: CalendarLayout = CalendarLayout.MONTH_GRID,
    /** 0 = locale default, else java.time.DayOfWeek value (1 = Monday .. 7 = Sunday). */
    val firstDay: Int = 0,
    val dateStyle: DateStyle = DateStyle.WEEKDAY_DAY_MONTH,
    val showWeekday: Boolean = true,
    val showMonth: Boolean = true,
    val todayArgb: Int = 0xFF83B9FF.toInt(),
    val weekendArgb: Int = 0xFFF5A3BE.toInt(),
    val spacingDp: Int = 2,
)

// ---------- Photo ----------
enum class PhotoFit { FIT, STRETCH, CROP }

data class PhotoSpec(
    /** File name inside the app-private photo directory; null until the user picks one. */
    val file: String? = null,
    val fit: PhotoFit = PhotoFit.CROP,
    val focusX: Float = 0.5f,
    val focusY: Float = 0.5f,
    /** Inset of the glass frame around the photo. */
    val frameDp: Int = 4,
    val tintArgb: Int = 0xFF1B2230.toInt(),
    val tintOpacity: Float = 0f,
    val caption: String = "",
)

// ---------- Notes ----------
enum class NoteIcon { NONE, PIN, STAR, HEART }
enum class NotePreset { FROSTED_NOTE, MINIMAL_MEMO, PASTEL_NOTE, MIDNIGHT_NOTE }

data class NotesSpec(
    val title: String = "",
    val body: String = "",
    val paddingDp: Int = 12,
    val icon: NoteIcon = NoteIcon.NONE,
)

const val MAX_NOTE_TITLE = 60
const val MAX_NOTE_BODY = 600
const val MAX_CAPTION = 60
const val MAX_EVENT = 40

// ---------- Countdown ----------
enum class CountdownLayout(val sizes: Set<DesignSize>) {
    BIG_DAYS(setOf(DesignSize.W2H2, DesignSize.W4H2)),
    COMPACT(setOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
    DAYS_HOURS(setOf(DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
}

data class CountdownSpec(
    val layout: CountdownLayout = CountdownLayout.BIG_DAYS,
    val event: String = "",
    /** ISO local date and time, interpreted in [zoneId] (null = device zone). */
    val date: String = "",
    val time: String = "09:00",
    val zoneId: String? = null,
    val completion: String = "",
    val accentArgb: Int = 0xFFF5D68D.toInt(),
    val icon: NoteIcon = NoteIcon.NONE,
)

// ---------- App shortcuts ----------
enum class ShortcutLayout(val sizes: Set<DesignSize>, val maxApps: Int) {
    SINGLE(setOf(DesignSize.W1H1, DesignSize.W2H1), 1),
    ROW(setOf(DesignSize.W2H1, DesignSize.W4H1), 4),
    GRID(setOf(DesignSize.W2H2), 4),
}
enum class IconShape { CIRCLE, SQUIRCLE, SQUARE }

data class ShortcutSpec(
    val layout: ShortcutLayout = ShortcutLayout.ROW,
    val packages: List<String> = emptyList(),
    val iconDp: Int = 44,
    val showLabels: Boolean = true,
    val shape: IconShape = IconShape.SQUIRCLE,
    val spacingDp: Int = 6,
)

// ---------- Weather ----------
enum class WeatherLayout(val sizes: Set<DesignSize>) {
    CURRENT(setOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
    HOURLY(setOf(DesignSize.W4H1, DesignSize.W4H2, DesignSize.W4H4)),
    DAILY(setOf(DesignSize.W4H2, DesignSize.W4H4)),
    DETAILED(setOf(DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
}
enum class TempUnit { CELSIUS, FAHRENHEIT }
enum class WindUnit { KMH, MPH }
enum class WeatherIconStyle { COLOUR, MONO }

data class WeatherSpec(
    val place: WeatherPlace? = null,
    val tempUnit: TempUnit = TempUnit.CELSIUS,
    val windUnit: WindUnit = WindUnit.KMH,
    val layout: WeatherLayout = WeatherLayout.CURRENT,
    val showFeels: Boolean = true,
    val showHumidity: Boolean = true,
    val showWind: Boolean = true,
    val showRain: Boolean = true,
    val showHighLow: Boolean = true,
    val showUpdated: Boolean = true,
    val icon: WeatherIconStyle = WeatherIconStyle.COLOUR,
    /** A requested interval, never a guarantee. */
    val refreshMinutes: Int = 30,
)

val WeatherRefreshChoices = listOf(30, 60, 180)

val WidgetDesign.weather: WeatherSpec get() = extras.let {
    val d = WeatherSpec()
    val lat = it["w.lat"]?.toDoubleOrNull()?.takeIf { v -> v in -90.0..90.0 }
    val lon = it["w.lon"]?.toDoubleOrNull()?.takeIf { v -> v in -180.0..180.0 }
    val place = if (lat == null || lon == null) null else
        WeatherPlace(it["w.name"].orEmpty(), lat, lon, it["w.admin"].orEmpty(), it["w.country"].orEmpty(), it.boolOr("w.device", false))
    WeatherSpec(place, it.enumOr("w.tunit", d.tempUnit), it.enumOr("w.wunit", d.windUnit), it.enumOr("w.layout", d.layout),
        it.boolOr("w.feels", true), it.boolOr("w.hum", true), it.boolOr("w.wind", true), it.boolOr("w.rain", true), it.boolOr("w.hilo", true),
        it.boolOr("w.updated", true), it.enumOr("w.icon", d.icon), it["w.refresh"]?.toIntOrNull()?.takeIf { v -> v in WeatherRefreshChoices } ?: d.refreshMinutes)
}

// ---------- Music ----------
enum class MusicSource { AUTOMATIC, SELECTED }
enum class MusicLayout(val sizes: Set<DesignSize>) {
    CLASSIC(setOf(DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
    ALBUM_ART(setOf(DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
    COMPACT(setOf(DesignSize.W2H1, DesignSize.W4H1)),
    MINIMAL(setOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
}
enum class ArtCrop { CROP, FIT }
enum class ArtCorner { ROUNDED, SQUARE, CIRCLE }

/** Only the chosen player's package and label are stored; nothing about what was played. */
data class MusicSpec(
    val source: MusicSource = MusicSource.AUTOMATIC,
    val player: String? = null,
    val playerName: String = "",
    val layout: MusicLayout = MusicLayout.CLASSIC,
    val showArt: Boolean = true,
    val showArtist: Boolean = true,
    val showAlbum: Boolean = false,
    val showControls: Boolean = true,
    val showProgress: Boolean = true,
    val showPlayerIcon: Boolean = true,
    val artCrop: ArtCrop = ArtCrop.CROP,
    val artCorner: ArtCorner = ArtCorner.ROUNDED,
)

private val PACKAGE_NAME = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z0-9_]+)+")

val WidgetDesign.music: MusicSpec get() = extras.let {
    val d = MusicSpec()
    MusicSpec(it.enumOr("m.source", d.source), it["m.player"]?.takeIf { p -> p.length <= 255 && PACKAGE_NAME.matches(p) }, (it["m.pname"] ?: "").take(80),
        it.enumOr("m.layout", d.layout), it.boolOr("m.art", true), it.boolOr("m.artist", true), it.boolOr("m.album", false), it.boolOr("m.controls", true),
        it.boolOr("m.progress", true), it.boolOr("m.picon", true), it.enumOr("m.crop", d.artCrop), it.enumOr("m.corner", d.artCorner))
}

// ---------- Mapping to/from the extras map ----------
val WidgetDesign.analog: AnalogSpec get() = extras.let {
    AnalogSpec(it.enumOr("a.preset", AnalogPreset.CRYSTAL_CLASSIC), it.argbOr("a.face", 0xFFFFFFFF.toInt()), it.enumOr("a.hour", HandTone.WHITE),
        it.enumOr("a.minute", HandTone.AQUA), it.argbOr("a.pin", 0xFFF5D68D.toInt()), it.enumOr("a.markers", MarkerStyle.ARABIC), it.boolOr("a.date", false))
}
val WidgetDesign.battery: BatterySpec get() = extras.let {
    val d = BatterySpec()
    BatterySpec(it.enumOr("b.layout", d.layout), it.argbOr("b.progress", d.progressArgb), it.argbOr("b.track", d.trackArgb), it.intOr("b.thick", d.thicknessDp, 2..16),
        it.argbOr("b.charging", d.chargingArgb), it.argbOr("b.low", d.lowArgb), it.boolOr("b.thresholds", d.useThresholds), it.boolOr("b.label", d.showLabel), it.boolOr("b.icon", d.showIcon))
}
val WidgetDesign.calendar: CalendarSpec get() = extras.let {
    val d = CalendarSpec()
    CalendarSpec(it.enumOr("c.layout", d.layout), it.intOr("c.first", 0, 0..7), it.enumOr("c.style", d.dateStyle), it.boolOr("c.weekday", true), it.boolOr("c.month", true),
        it.argbOr("c.today", d.todayArgb), it.argbOr("c.weekend", d.weekendArgb), it.intOr("c.spacing", d.spacingDp, 0..6))
}
val WidgetDesign.photo: PhotoSpec get() = extras.let {
    val d = PhotoSpec()
    PhotoSpec(it["p.file"]?.takeIf { f -> f.isNotBlank() && '/' !in f && '\\' !in f && ".." !in f }, it.enumOr("p.fit", d.fit), it.floatOr("p.fx", 0.5f), it.floatOr("p.fy", 0.5f),
        it.intOr("p.frame", d.frameDp, 0..16), it.argbOr("p.tint", d.tintArgb), it.floatOr("p.tinto", 0f), (it["p.caption"] ?: "").take(MAX_CAPTION))
}
val WidgetDesign.notes: NotesSpec get() = extras.let {
    NotesSpec((it["n.title"] ?: "").take(MAX_NOTE_TITLE), (it["n.body"] ?: "").take(MAX_NOTE_BODY), it.intOr("n.pad", 12, 4..24), it.enumOr("n.icon", NoteIcon.NONE))
}
val WidgetDesign.countdown: CountdownSpec get() = extras.let {
    val d = CountdownSpec()
    CountdownSpec(it.enumOr("d.layout", d.layout), (it["d.event"] ?: "").take(MAX_EVENT), it["d.date"] ?: "", it["d.time"] ?: d.time, it["d.zone"],
        (it["d.done"] ?: "").take(MAX_EVENT), it.argbOr("d.accent", d.accentArgb), it.enumOr("d.icon", NoteIcon.NONE))
}
val WidgetDesign.shortcuts: ShortcutSpec get() = extras.let {
    val d = ShortcutSpec()
    ShortcutSpec(it.enumOr("s.layout", d.layout), (it["s.apps"] ?: "").split(',').filter { p -> p.isNotBlank() }.take(4), it.intOr("s.icon", d.iconDp, 28..56),
        it.boolOr("s.labels", true), it.enumOr("s.shape", d.shape), it.intOr("s.spacing", d.spacingDp, 0..16))
}

fun WidgetDesign.withExtras(vararg pairs: Pair<String, String>) = copy(extras = extras + pairs)
fun WidgetDesign.with(a: AnalogSpec) = withExtras("a.preset" to a.preset.name, "a.face" to a.faceArgb.hex(), "a.hour" to a.hourHand.name, "a.minute" to a.minuteHand.name,
    "a.pin" to a.pinArgb.hex(), "a.markers" to a.markers.name, "a.date" to a.showDate.toString())
fun WidgetDesign.with(b: BatterySpec) = withExtras("b.layout" to b.layout.name, "b.progress" to b.progressArgb.hex(), "b.track" to b.trackArgb.hex(), "b.thick" to b.thicknessDp.toString(),
    "b.charging" to b.chargingArgb.hex(), "b.low" to b.lowArgb.hex(), "b.thresholds" to b.useThresholds.toString(), "b.label" to b.showLabel.toString(), "b.icon" to b.showIcon.toString())
fun WidgetDesign.with(c: CalendarSpec) = withExtras("c.layout" to c.layout.name, "c.first" to c.firstDay.toString(), "c.style" to c.dateStyle.name, "c.weekday" to c.showWeekday.toString(),
    "c.month" to c.showMonth.toString(), "c.today" to c.todayArgb.hex(), "c.weekend" to c.weekendArgb.hex(), "c.spacing" to c.spacingDp.toString())
fun WidgetDesign.with(p: PhotoSpec) = copy(extras = extras - "p.file" + listOfNotNull(p.file?.let { "p.file" to it }) + mapOf("p.fit" to p.fit.name, "p.fx" to p.focusX.toString(),
    "p.fy" to p.focusY.toString(), "p.frame" to p.frameDp.toString(), "p.tint" to p.tintArgb.hex(), "p.tinto" to p.tintOpacity.toString(), "p.caption" to p.caption))
fun WidgetDesign.with(n: NotesSpec) = withExtras("n.title" to n.title, "n.body" to n.body, "n.pad" to n.paddingDp.toString(), "n.icon" to n.icon.name)
fun WidgetDesign.with(c: CountdownSpec) = copy(extras = extras - "d.zone" + listOfNotNull(c.zoneId?.let { "d.zone" to it }) + mapOf("d.layout" to c.layout.name, "d.event" to c.event,
    "d.date" to c.date, "d.time" to c.time, "d.done" to c.completion, "d.accent" to c.accentArgb.hex(), "d.icon" to c.icon.name))
fun WidgetDesign.with(s: ShortcutSpec) = withExtras("s.layout" to s.layout.name, "s.apps" to s.packages.joinToString(","), "s.icon" to s.iconDp.toString(),
    "s.labels" to s.showLabels.toString(), "s.shape" to s.shape.name, "s.spacing" to s.spacingDp.toString())

fun WidgetDesign.with(w: WeatherSpec): WidgetDesign {
    val place = w.place?.let {
        mapOf("w.name" to it.name, "w.admin" to it.admin, "w.country" to it.country, "w.lat" to it.lat.toString(), "w.lon" to it.lon.toString(), "w.device" to it.fromDevice.toString())
    }.orEmpty()
    val rest = extras - setOf("w.name", "w.admin", "w.country", "w.lat", "w.lon", "w.device")
    return copy(extras = rest + place + mapOf("w.tunit" to w.tempUnit.name, "w.wunit" to w.windUnit.name, "w.layout" to w.layout.name,
        "w.feels" to w.showFeels.toString(), "w.hum" to w.showHumidity.toString(), "w.wind" to w.showWind.toString(), "w.rain" to w.showRain.toString(),
        "w.hilo" to w.showHighLow.toString(), "w.updated" to w.showUpdated.toString(), "w.icon" to w.icon.name, "w.refresh" to w.refreshMinutes.toString()))
}

fun WidgetDesign.with(m: MusicSpec) = copy(extras = extras - "m.player" + listOfNotNull(m.player?.let { "m.player" to it }) + mapOf(
    "m.source" to m.source.name, "m.pname" to m.playerName, "m.layout" to m.layout.name, "m.art" to m.showArt.toString(), "m.artist" to m.showArtist.toString(),
    "m.album" to m.showAlbum.toString(), "m.controls" to m.showControls.toString(), "m.progress" to m.showProgress.toString(), "m.picon" to m.showPlayerIcon.toString(),
    "m.crop" to m.artCrop.name, "m.corner" to m.artCorner.name))

/** Keeps only layouts that the chosen size can actually show; called by DesignRules.sanitize and the editor. */
fun WidgetDesign.fitLayoutToSize(): WidgetDesign = when (kind) {
    DesignKind.BATTERY -> battery.let { if (size in it.layout.sizes) this else with(it.copy(layout = BatteryLayout.entries.first { l -> size in l.sizes })) }
    DesignKind.CALENDAR -> calendar.let { if (size in it.layout.sizes) this else with(it.copy(layout = CalendarLayout.entries.first { l -> size in l.sizes })) }
    DesignKind.COUNTDOWN -> countdown.let { if (size in it.layout.sizes) this else with(it.copy(layout = CountdownLayout.entries.first { l -> size in l.sizes })) }
    DesignKind.APP_SHORTCUTS -> shortcuts.let {
        val l = if (size in it.layout.sizes) it.layout else ShortcutLayout.entries.first { l -> size in l.sizes }
        with(it.copy(layout = l, packages = it.packages.take(l.maxApps)))
    }
    DesignKind.WEATHER -> weather.let { if (size in it.layout.sizes) this else with(it.copy(layout = WeatherLayout.entries.first { l -> size in l.sizes })) }
    DesignKind.MUSIC -> music.let { if (size in it.layout.sizes) this else with(it.copy(layout = MusicLayout.entries.first { l -> size in l.sizes })) }
    else -> this
}
