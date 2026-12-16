package com.lumina.glasswidgets.app.feature.categories.presentation

import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.DesignKind

/** Display copy of a category. Features are written to match what each renderer supports today. */
internal val DesignKind.descRes: Int
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK -> R.string.cat_desc_digital_clock
        DesignKind.ANALOG_CLOCK -> R.string.cat_desc_analog_clock
        DesignKind.BATTERY -> R.string.cat_desc_battery
        DesignKind.CALENDAR -> R.string.cat_desc_calendar
        DesignKind.PHOTO -> R.string.cat_desc_photo
        DesignKind.NOTES -> R.string.cat_desc_notes
        DesignKind.COUNTDOWN -> R.string.cat_desc_countdown
        DesignKind.APP_SHORTCUTS -> R.string.cat_desc_shortcuts
        DesignKind.WEATHER -> R.string.cat_desc_weather
        DesignKind.MUSIC -> R.string.cat_desc_music
        DesignKind.DEVICE_INFO -> R.string.cat_desc_device
        DesignKind.FUSION -> R.string.cat_desc_fusion
    }

internal val DesignKind.eyebrowRes: Int
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK -> R.string.cat_eyebrow_digital_clock
        DesignKind.ANALOG_CLOCK -> R.string.cat_eyebrow_analog_clock
        DesignKind.BATTERY -> R.string.cat_eyebrow_battery
        DesignKind.CALENDAR -> R.string.cat_eyebrow_calendar
        DesignKind.PHOTO -> R.string.cat_eyebrow_photo
        DesignKind.NOTES -> R.string.cat_eyebrow_notes
        DesignKind.COUNTDOWN -> R.string.cat_eyebrow_countdown
        DesignKind.APP_SHORTCUTS -> R.string.cat_eyebrow_shortcuts
        DesignKind.WEATHER -> R.string.cat_eyebrow_weather
        DesignKind.MUSIC -> R.string.cat_eyebrow_music
        DesignKind.DEVICE_INFO -> R.string.cat_eyebrow_device
        DesignKind.FUSION -> R.string.cat_eyebrow_fusion
    }

internal val DesignKind.lineRes: Int
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK -> R.string.cat_line_digital_clock
        DesignKind.ANALOG_CLOCK -> R.string.cat_line_analog_clock
        DesignKind.BATTERY -> R.string.cat_line_battery
        DesignKind.CALENDAR -> R.string.cat_line_calendar
        DesignKind.PHOTO -> R.string.cat_line_photo
        DesignKind.NOTES -> R.string.cat_line_notes
        DesignKind.COUNTDOWN -> R.string.cat_line_countdown
        DesignKind.APP_SHORTCUTS -> R.string.cat_line_shortcuts
        DesignKind.WEATHER -> R.string.cat_line_weather
        DesignKind.MUSIC -> R.string.cat_line_music
        DesignKind.FUSION -> R.string.cat_line_fusion
        else -> R.string.cat_line_unavailable
    }

/** Null for a category without a renderer: there is nothing honest to offer. */
internal val DesignKind.ctaRes: Int?
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK -> R.string.cat_cta_digital_clock
        DesignKind.ANALOG_CLOCK -> R.string.cat_cta_analog_clock
        DesignKind.BATTERY -> R.string.cat_cta_battery
        DesignKind.CALENDAR -> R.string.cat_cta_calendar
        DesignKind.PHOTO -> R.string.cat_cta_photo
        DesignKind.NOTES -> R.string.cat_cta_notes
        DesignKind.COUNTDOWN -> R.string.cat_cta_countdown
        DesignKind.APP_SHORTCUTS -> R.string.cat_cta_shortcuts
        DesignKind.WEATHER -> R.string.cat_cta_weather
        DesignKind.MUSIC -> R.string.cat_cta_music
        DesignKind.FUSION -> R.string.cat_cta_fusion
        else -> null
    }

/** Empty for a category without a renderer: unsupported capabilities are never advertised. */
internal val DesignKind.featureRes: List<Int>
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK -> listOf(R.string.cat_feat_digital_clock_1, R.string.cat_feat_digital_clock_2, R.string.cat_feat_digital_clock_3)
        DesignKind.ANALOG_CLOCK -> listOf(R.string.cat_feat_analog_clock_1, R.string.cat_feat_analog_clock_2, R.string.cat_feat_analog_clock_3)
        DesignKind.BATTERY -> listOf(R.string.cat_feat_battery_1, R.string.cat_feat_battery_2, R.string.cat_feat_battery_3)
        DesignKind.CALENDAR -> listOf(R.string.cat_feat_calendar_1, R.string.cat_feat_calendar_2, R.string.cat_feat_calendar_3)
        DesignKind.PHOTO -> listOf(R.string.cat_feat_photo_1, R.string.cat_feat_photo_2, R.string.cat_feat_photo_3)
        DesignKind.NOTES -> listOf(R.string.cat_feat_notes_1, R.string.cat_feat_notes_2, R.string.cat_feat_notes_3)
        DesignKind.COUNTDOWN -> listOf(R.string.cat_feat_countdown_1, R.string.cat_feat_countdown_2, R.string.cat_feat_countdown_3)
        DesignKind.APP_SHORTCUTS -> listOf(R.string.cat_feat_shortcuts_1, R.string.cat_feat_shortcuts_2, R.string.cat_feat_shortcuts_3)
        DesignKind.WEATHER -> listOf(R.string.weather_feat_1, R.string.weather_feat_2, R.string.weather_feat_3)
        DesignKind.MUSIC -> listOf(R.string.music_feat_1, R.string.music_feat_2, R.string.music_feat_3)
        DesignKind.FUSION -> listOf(R.string.fusion_feat_1, R.string.fusion_feat_2, R.string.fusion_feat_3)
        else -> emptyList()
    }
