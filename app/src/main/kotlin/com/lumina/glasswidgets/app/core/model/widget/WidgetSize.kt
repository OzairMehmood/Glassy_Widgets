package com.lumina.glasswidgets.app.core.model.widget

/**
 * Logical widget footprint in launcher grid cells.
 *
 * Provisional set pending product specification. Actual on-screen size is
 * decided by the launcher (see audit.md RISK-004 / RISK-010).
 */
enum class WidgetSize(val columns: Int, val rows: Int) {
    SMALL(columns = 2, rows = 2),
    WIDE(columns = 4, rows = 1),
    MEDIUM(columns = 4, rows = 2),
    LARGE(columns = 4, rows = 4),
}
