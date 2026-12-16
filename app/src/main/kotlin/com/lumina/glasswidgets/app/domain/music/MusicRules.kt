package com.lumina.glasswidgets.app.domain.music

import com.lumina.glasswidgets.app.core.model.design.MusicSource
import com.lumina.glasswidgets.app.core.model.design.MusicSpec
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.core.model.music.MusicSession
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.core.model.music.Playback
import kotlin.math.abs

object MusicRules {
    /**
     * What a widget configured with [spec] shows. Automatic: playing beats buffering beats paused beats stopped,
     * ties keep the system's order. Selected player: never falls back to another app.
     */
    fun content(state: MusicState, spec: MusicSpec): MusicContent {
        if (state.access == MusicAccess.DENIED) return MusicContent.AccessNeeded
        if (state.access == MusicAccess.DISCONNECTED) return MusicContent.Reconnecting
        val usable = state.sessions.filter { it.title.isNotBlank() || it.playback != Playback.STOPPED }
        val wanted = if (spec.source == MusicSource.SELECTED) usable.filter { it.packageName == spec.player } else usable
        val best = wanted.minByOrNull { it.playback.ordinal }
        return when {
            best != null -> MusicContent.Track(best)
            spec.source == MusicSource.SELECTED -> MusicContent.PlayerUnavailable(spec.player, spec.playerName)
            else -> MusicContent.Idle
        }
    }

    /** Buttons that fit: one-row widgets get one or two, taller ones up to three 48dp targets. */
    fun buttonCount(spec: MusicSpec, widthDp: Int, heightDp: Int): Int = when {
        !spec.showControls -> 0
        heightDp < ONE_ROW_BELOW_DP -> if (widthDp >= 250) 2 else 1
        else -> (widthDp / 48).coerceIn(1, 3)
    }

    /** Advertised commands only, in display order. Play/pause is kept first when space is short, then next. */
    fun buttons(session: MusicSession, count: Int): List<MusicCommand> {
        val moving = session.playback == Playback.PLAYING || session.playback == Playback.BUFFERING
        val toggle = (if (moving) MusicCommand.PAUSE else MusicCommand.PLAY).takeIf { it in session.commands }
        return listOfNotNull(toggle, MusicCommand.NEXT.takeIf { it in session.commands }, MusicCommand.PREVIOUS.takeIf { it in session.commands })
            .take(count)
            .sortedBy { when (it) { MusicCommand.PREVIOUS -> 0; MusicCommand.PLAY, MusicCommand.PAUSE -> 1; MusicCommand.NEXT -> 2 } }
    }

    /** A tap is honoured only if the widget would still show [packageName] and that player still offers [command]. */
    fun mayRoute(state: MusicState, spec: MusicSpec, packageName: String, command: MusicCommand): Boolean {
        val s = (content(state, spec) as? MusicContent.Track)?.session ?: return false
        return s.packageName == packageName && command in s.commands
    }

    /** Position at [now] (elapsed realtime), clamped to the track. Null when unknown. */
    fun positionAt(s: MusicSession, now: Long): Long? {
        var p = s.positionMs ?: return null
        if (s.playback == Playback.PLAYING) p += ((now - s.positionAt) * s.speed).toLong()
        return p.coerceIn(0, s.durationMs ?: Long.MAX_VALUE)
    }

    /** True when redrawing for [b] would show nothing new: some players report position every second. */
    fun sameForWidget(a: MusicState, b: MusicState): Boolean = a.access == b.access && a.sessions.size == b.sessions.size &&
        a.sessions.zip(b.sessions).all { (x, y) ->
            val expected = positionAt(x, y.positionAt)
            val moved = y.positionMs
            x.copy(positionMs = null, positionAt = 0) == y.copy(positionMs = null, positionAt = 0) &&
                if (expected == null || moved == null) expected == moved else abs(expected - moved) < SEEK_THRESHOLD_MS
        }

    const val ONE_ROW_BELOW_DP = 100
    private const val SEEK_THRESHOLD_MS = 3_000L
}
