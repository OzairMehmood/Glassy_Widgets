package com.lumina.glasswidgets.app.core.model.music

/** Transport commands a widget can send. Seeking is left out: RemoteViews has no seek control. */
enum class MusicCommand { PREVIOUS, PLAY, PAUSE, NEXT }

enum class Playback { PLAYING, BUFFERING, PAUSED, STOPPED }

enum class MusicAccess { DENIED, DISCONNECTED, GRANTED }

/** Downsampled ARGB pixels, so artwork can travel through pure Kotlin layers. Held in memory only. */
class MusicArtwork(val pixels: IntArray, val width: Int, val height: Int)

data class MusicSession(
    val packageName: String,
    val appName: String,
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val playback: Playback = Playback.STOPPED,
    /** Null when the player does not report it. */
    val positionMs: Long? = null,
    /** Elapsed-realtime clock at which [positionMs] was measured. */
    val positionAt: Long = 0,
    val speed: Float = 1f,
    /** Null for live streams and unknown lengths. */
    val durationMs: Long? = null,
    val commands: Set<MusicCommand> = emptySet(),
    val artwork: MusicArtwork? = null,
)

/** [sessions] are in the system's priority order. */
data class MusicState(val access: MusicAccess = MusicAccess.DENIED, val sessions: List<MusicSession> = emptyList())

sealed interface MusicContent {
    /** Fixed illustration for design previews, always labelled "Sample". */
    data object Sample : MusicContent
    data object AccessNeeded : MusicContent
    data object Reconnecting : MusicContent
    data object Idle : MusicContent
    /** [name] is blank when no player has been chosen yet. */
    data class PlayerUnavailable(val packageName: String?, val name: String) : MusicContent
    data class Track(val session: MusicSession) : MusicContent
}
