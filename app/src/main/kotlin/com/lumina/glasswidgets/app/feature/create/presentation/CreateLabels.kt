package com.lumina.glasswidgets.app.feature.create.presentation

import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.TextFont

internal val DesignKind.glyph: Glyph
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK, DesignKind.ANALOG_CLOCK, DesignKind.COUNTDOWN -> Glyph.Clock
        DesignKind.BATTERY -> Glyph.Battery
        DesignKind.CALENDAR -> Glyph.Calendar
        DesignKind.PHOTO -> Glyph.Photo
        DesignKind.NOTES -> Glyph.Notes
        DesignKind.WEATHER -> Glyph.Cloud
        DesignKind.MUSIC -> Glyph.Music
        DesignKind.APP_SHORTCUTS -> Glyph.Studio
        DesignKind.DEVICE_INFO -> Glyph.Settings
        DesignKind.FUSION -> Glyph.More
    }

/** Why an unsupported category is unavailable: missing renderer, or missing data integration. */
internal val DesignKind.unavailableRes: Int
    get() = when (this) {
        DesignKind.DEVICE_INFO -> R.string.create_needs_integration
        else -> R.string.create_coming_soon
    }

internal val DesignKind.descRes: Int
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK -> R.string.create_desc_digital_clock
        DesignKind.ANALOG_CLOCK -> R.string.create_desc_analog
        DesignKind.BATTERY -> R.string.create_desc_battery
        DesignKind.CALENDAR -> R.string.create_desc_calendar
        DesignKind.PHOTO -> R.string.create_desc_photo
        DesignKind.NOTES -> R.string.create_desc_notes
        DesignKind.COUNTDOWN -> R.string.create_desc_countdown
        DesignKind.APP_SHORTCUTS -> R.string.create_desc_shortcuts
        DesignKind.WEATHER -> R.string.create_desc_weather
        DesignKind.MUSIC -> R.string.cat_desc_music
        DesignKind.FUSION -> R.string.cat_desc_fusion
        else -> R.string.create_desc_generic
    }

internal val DesignSize.blurbRes: Int
    get() = when (this) {
        DesignSize.W2H1 -> R.string.create_size_w2h1
        DesignSize.W2H2 -> R.string.create_size_w2h2
        DesignSize.W4H1 -> R.string.create_size_w4h1
        DesignSize.W4H2 -> R.string.create_size_w4h2
        DesignSize.W1H1 -> R.string.create_size_w1h1
        else -> R.string.create_size_other
    }

internal val TextFont.labelRes: Int
    get() = when (this) {
        TextFont.LIGHT -> R.string.studio_font_light
        TextFont.REGULAR -> R.string.studio_font_regular
        TextFont.BOLD -> R.string.studio_font_bold
        TextFont.SERIF -> R.string.studio_font_serif
    }
