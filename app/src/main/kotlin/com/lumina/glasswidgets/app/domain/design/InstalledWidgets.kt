package com.lumina.glasswidgets.app.domain.design

sealed interface PinOutcome {
    /** The launcher was asked. This is NOT confirmation; wait for the binding to appear. */
    data object Requested : PinOutcome
    data object Unsupported : PinOutcome
    data object AlreadyInProgress : PinOutcome
}

/** The Android-side of installed widgets, kept behind an interface so features and tests stay platform-free. */
interface InstalledWidgets {
    val isPinSupported: Boolean
    suspend fun requestPin(designId: String): PinOutcome

    /** Re-renders every installed instance bound to [designId]. */
    suspend fun refresh(designId: String)

    /** Asks the system to redraw one instance. Nothing is known about when (or whether) the launcher shows it. */
    suspend fun refreshInstance(appWidgetId: Int)

    /** appWidgetIds the system currently hosts for this app. Throws when the system cannot be asked. */
    suspend fun liveIds(): Set<Int>

    /** Re-renders every instance, so one whose design was deleted shows its placeholder. */
    suspend fun refreshAll()
}
