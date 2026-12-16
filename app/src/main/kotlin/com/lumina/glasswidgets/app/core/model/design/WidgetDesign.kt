package com.lumina.glasswidgets.app.core.model.design

import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial

/** Bump when a stored field changes meaning; the codec rejects newer versions instead of guessing. */
const val DESIGN_SCHEMA_VERSION = 1

/** Widget categories of the Create flow. [supported] is true only once a real renderer + data provider exist. */
enum class DesignKind(val supported: Boolean, val sizes: List<DesignSize>) {
    DIGITAL_CLOCK(true, listOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
    ANALOG_CLOCK(true, listOf(DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
    BATTERY(true, listOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
    CALENDAR(true, listOf(DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2, DesignSize.W4H4)),
    PHOTO(true, listOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
    NOTES(true, listOf(DesignSize.W2H2, DesignSize.W4H2, DesignSize.W4H4)),
    COUNTDOWN(true, listOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2)),
    APP_SHORTCUTS(true, listOf(DesignSize.W1H1, DesignSize.W2H1, DesignSize.W4H1, DesignSize.W2H2)),
    WEATHER(true, listOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2, DesignSize.W4H4)),
    MUSIC(true, listOf(DesignSize.W2H1, DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2, DesignSize.W4H4)),
    DEVICE_INFO(false, emptyList()),
    FUSION(true, listOf(DesignSize.W2H2, DesignSize.W4H1, DesignSize.W4H2, DesignSize.W4H4)),
}

/** Preferred launcher footprint. Real placement is decided by the launcher. */
enum class DesignSize(val columns: Int, val rows: Int) {
    W1H1(1, 1), W2H1(2, 1), W2H2(2, 2), W3H2(3, 2), W4H1(4, 1), W4H2(4, 2), W4H3(4, 3), W4H4(4, 4);

    val label: String get() = "$columns × $rows"

    /** Typical launcher footprint (70dp cells minus padding); the real size is chosen by the launcher. */
    val widthDp: Int get() = columns * 70 - 30
    val heightDp: Int get() = rows * 70 - 30
}

/** Colours are ARGB ints; alpha channel is ignored for tint/border (opacity fields drive it). */
data class GlassSpec(
    val material: GlassMaterial,
    val tintArgb: Int,
    val gradientEndArgb: Int,
    val borderArgb: Int,
    /** 0..1 */ val backgroundOpacity: Float,
    val cornerRadiusDp: Int,
    val borderWidthDp: Float,
    /** 0..1 */ val borderOpacity: Float,
    /** 0..1 top-edge light. */ val highlight: Float,
    /** 0..1 diagonal sheen. */ val reflection: Float,
)

/** Static font choices; each maps to a prebuilt RemoteViews layout because fonts cannot be set at runtime. */
enum class TextFont { LIGHT, REGULAR, BOLD, SERIF }

enum class TextAlignment { START, CENTER, END }

data class TextSpec(
    val sizeSp: Int,
    val colorArgb: Int,
    /** 0.3..1 — floor keeps essential content readable. */ val opacity: Float,
    val font: TextFont = TextFont.REGULAR,
    val align: TextAlignment = TextAlignment.CENTER,
)

enum class DateStyle(val pattern: String) {
    WEEKDAY_DAY_MONTH("EEE, d MMM"),
    DAY_MONTH_YEAR("d MMM yyyy"),
    WEEKDAY("EEEE"),
}

data class ClockSpec(
    /** When true the system 12/24h setting decides; [use24h] is ignored. */
    val followSystemFormat: Boolean,
    val use24h: Boolean,
    val showAmPm: Boolean,
    val showDate: Boolean,
    val dateStyle: DateStyle,
    /** null = device time zone. */ val timeZoneId: String?,
)

enum class TapAction { OPEN_GLASSY, NONE }

data class WidgetDesign(
    val id: String,
    val name: String,
    val kind: DesignKind,
    val size: DesignSize,
    val glass: GlassSpec,
    val text: TextSpec,
    val clock: ClockSpec,
    val tap: TapAction,
    val createdAt: Long,
    val updatedAt: Long,
    /** Catalogue template this design was copied from; the template itself is never modified. */
    val sourceTemplateId: String? = null,
    /** Category-specific settings, see CategorySpecs.kt. Empty for Digital Clock. */
    val extras: Map<String, String> = emptyMap(),
    val schemaVersion: Int = DESIGN_SCHEMA_VERSION,
)
