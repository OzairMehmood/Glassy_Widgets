package com.lumina.glasswidgets.app.domain.music

import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicState
import kotlinx.coroutines.flow.StateFlow

/** The one shared observation of the device's media sessions. */
interface MusicRepository {
    val state: StateFlow<MusicState>

    /** Re-reads access and active sessions and returns the result. Blocking; keep it off the main thread. */
    fun refresh(): MusicState

    fun setListenerConnected(connected: Boolean)

    /** Asks the player; [state] changes only when the player reports it. False when nothing was sent. */
    fun send(packageName: String, command: MusicCommand): Boolean
}
