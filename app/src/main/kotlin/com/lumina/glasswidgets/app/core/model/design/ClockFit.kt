package com.lumina.glasswidgets.app.core.model.design

/** Digital clock sizes (dp) that fit inside a widget, so a small widget never clips its time or date. */
data class ClockFit(val timeDp: Float, val dateDp: Float, val showDate: Boolean, val paddingDp: Int) {
    companion object {
        fun of(wantedDp: Float, widthDp: Int, heightDp: Int, showDate: Boolean, amPm: Boolean): ClockFit {
            val pad = if (heightDp < 36) 1 else if (heightDp < 70 || widthDp < 100) 6 else 12
            val w = widthDp - 2f * pad
            val h = heightDp - 2f * pad
            // Too low for two lines: the time wins.
            val date = showDate && h >= 36f
            val byWidth = w / (if (amPm) 4.8f else 3f)
            val byHeight = if (date) minOf(h / 1.75f, (h - 13.5f) / 1.2f) else h / 1.2f
            val time = minOf(wantedDp, byWidth, byHeight).coerceAtLeast(10f)
            return ClockFit(time, minOf((time * 0.38f).coerceAtLeast(10f), w / 6.5f), date, pad)
        }
    }
}
