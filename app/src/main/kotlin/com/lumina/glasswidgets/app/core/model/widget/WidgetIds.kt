package com.lumina.glasswidgets.app.core.model.widget

/** Stable identifier of a widget template definition (e.g. "clock.minimal"). */
@JvmInline
value class WidgetTemplateId(val value: String) {
    init {
        require(value.isNotBlank()) { "WidgetTemplateId must not be blank" }
    }
}

/** Stable identifier of a user-created widget instance. */
@JvmInline
value class WidgetInstanceId(val value: String) {
    init {
        require(value.isNotBlank()) { "WidgetInstanceId must not be blank" }
    }
}
