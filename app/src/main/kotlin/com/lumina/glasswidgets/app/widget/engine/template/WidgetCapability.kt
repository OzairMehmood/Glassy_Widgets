package com.lumina.glasswidgets.app.widget.engine.template

/**
 * Platform requirements a template declares up front, so installation and
 * permission flows can be planned before rendering. Not yet enforced.
 */
enum class WidgetCapability {
    PERIODIC_REFRESH,
    REQUIRES_LOCATION,
    REQUIRES_CALENDAR,
    REQUIRES_CONTACTS,
    REQUIRES_MEDIA_SESSION,
    REQUIRES_PHOTOS,
    REQUIRES_HEALTH_DATA,
}
