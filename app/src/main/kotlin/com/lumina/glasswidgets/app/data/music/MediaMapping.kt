package com.lumina.glasswidgets.app.data.music

import android.media.MediaMetadata
import android.media.session.PlaybackState
import com.lumina.glasswidgets.app.core.model.music.MusicArtwork
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicSession
import com.lumina.glasswidgets.app.core.model.music.Playback

// Plain values in, plain values out: only compile-time constants of the platform classes, so this runs on the JVM.

private const val MAX_TEXT = 200

internal fun playbackOf(state: Int?): Playback = when (state) {
    PlaybackState.STATE_PLAYING, PlaybackState.STATE_FAST_FORWARDING, PlaybackState.STATE_REWINDING -> Playback.PLAYING
    PlaybackState.STATE_BUFFERING, PlaybackState.STATE_CONNECTING, PlaybackState.STATE_SKIPPING_TO_NEXT,
    PlaybackState.STATE_SKIPPING_TO_PREVIOUS, PlaybackState.STATE_SKIPPING_TO_QUEUE_ITEM -> Playback.BUFFERING
    PlaybackState.STATE_PAUSED -> Playback.PAUSED
    else -> Playback.STOPPED
}

internal fun commandsOf(actions: Long): Set<MusicCommand> = buildSet {
    fun has(a: Long) = actions and a != 0L
    if (has(PlaybackState.ACTION_PLAY) || has(PlaybackState.ACTION_PLAY_PAUSE)) add(MusicCommand.PLAY)
    if (has(PlaybackState.ACTION_PAUSE) || has(PlaybackState.ACTION_PLAY_PAUSE)) add(MusicCommand.PAUSE)
    if (has(PlaybackState.ACTION_SKIP_TO_PREVIOUS)) add(MusicCommand.PREVIOUS)
    if (has(PlaybackState.ACTION_SKIP_TO_NEXT)) add(MusicCommand.NEXT)
}

internal fun sessionOf(
    packageName: String, appName: String, text: (String) -> String?, durationMs: Long,
    state: Int?, positionMs: Long, positionAt: Long, speed: Float, actions: Long, artwork: MusicArtwork?,
): MusicSession {
    fun first(vararg keys: String) = keys.firstNotNullOfOrNull { text(it)?.trim()?.takeIf(String::isNotEmpty) }.orEmpty().take(MAX_TEXT)
    return MusicSession(
        packageName, appName,
        title = first(MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE),
        artist = first(MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST, MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE),
        album = first(MediaMetadata.METADATA_KEY_ALBUM),
        playback = playbackOf(state),
        positionMs = positionMs.takeIf { it >= 0 && state != null },
        positionAt = positionAt,
        speed = speed.takeIf { it.isFinite() } ?: 1f,
        durationMs = durationMs.takeIf { it > 0 },
        commands = commandsOf(actions),
        artwork = artwork,
    )
}
