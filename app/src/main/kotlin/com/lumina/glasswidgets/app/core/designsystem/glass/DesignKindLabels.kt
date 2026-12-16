package com.lumina.glasswidgets.app.core.designsystem.glass

import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.DesignKind

/** Display name of a widget category; shared by Create and My Studio. */
internal val DesignKind.nameRes: Int
    get() = when (this) {
        DesignKind.DIGITAL_CLOCK -> R.string.create_kind_digital_clock
        DesignKind.ANALOG_CLOCK -> R.string.create_kind_analog_clock
        DesignKind.BATTERY -> R.string.create_kind_battery
        DesignKind.CALENDAR -> R.string.create_kind_calendar
        DesignKind.PHOTO -> R.string.create_kind_photo
        DesignKind.NOTES -> R.string.create_kind_notes
        DesignKind.COUNTDOWN -> R.string.create_kind_countdown
        DesignKind.APP_SHORTCUTS -> R.string.create_kind_shortcuts
        DesignKind.WEATHER -> R.string.create_kind_weather
        DesignKind.MUSIC -> R.string.create_kind_music
        DesignKind.DEVICE_INFO -> R.string.create_kind_device
        DesignKind.FUSION -> R.string.create_kind_fusion
    }
