package com.lumina.glasswidgets.app.data.music

import android.media.MediaMetadata
import android.media.session.PlaybackState
import com.lumina.glasswidgets.app.core.model.design.ArtCorner
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.MusicLayout
import com.lumina.glasswidgets.app.core.model.design.MusicSource
import com.lumina.glasswidgets.app.core.model.design.MusicSpec
import com.lumina.glasswidgets.app.core.model.design.fitLayoutToSize
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.design.withExtras
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.core.model.music.MusicSession
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.core.model.music.Playback
import com.lumina.glasswidgets.app.data.design.DesignCodec
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.music.MusicRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MusicTest {
    private fun session(pkg: String, playback: Playback = Playback.PAUSED, title: String = "Song", commands: Set<MusicCommand> = MusicCommand.entries.toSet()) =
        MusicSession(pkg, pkg, title = title, playback = playback, commands = commands)

    private fun state(vararg s: MusicSession) = MusicState(MusicAccess.GRANTED, s.toList())
    private val automatic = MusicSpec()
    private val chosen = MusicSpec(source = MusicSource.SELECTED, player = "a.music", playerName = "A")

    private fun track(state: MusicState, spec: MusicSpec) = (MusicRules.content(state, spec) as MusicContent.Track).session.packageName

    @Test
    fun `automatic prefers playing, then buffering, then paused, and keeps system order on ties`() {
        val paused = session("a.paused")
        assertEquals("b.playing", track(state(paused, session("b.playing", Playback.PLAYING)), automatic))
        assertEquals("b.buffer", track(state(paused, session("b.buffer", Playback.BUFFERING)), automatic))
        assertEquals("a.paused", track(state(paused, session("b.paused")), automatic))
    }

    @Test
    fun `nothing playing when there is no usable session`() {
        assertEquals(MusicContent.Idle, MusicRules.content(state(), automatic))
        assertEquals(MusicContent.Idle, MusicRules.content(state(session("a.empty", Playback.STOPPED, title = "")), automatic))
    }

    @Test
    fun `a selected player is never replaced by another one`() {
        val other = session("b.music", Playback.PLAYING)
        assertEquals(MusicContent.PlayerUnavailable("a.music", "A"), MusicRules.content(state(other), chosen))
        assertEquals("a.music", track(state(other, session("a.music")), chosen))
        assertEquals(MusicContent.PlayerUnavailable(null, ""), MusicRules.content(state(other), MusicSpec(source = MusicSource.SELECTED)))
    }

    @Test
    fun `revoked access and disconnection hide every session`() {
        assertEquals(MusicContent.AccessNeeded, MusicRules.content(MusicState(MusicAccess.DENIED, listOf(session("a.music"))), automatic))
        assertEquals(MusicContent.Reconnecting, MusicRules.content(MusicState(MusicAccess.DISCONNECTED), chosen))
    }

    @Test
    fun `commands are routed only to the shown player and only when offered`() {
        val s = state(session("a.music", commands = setOf(MusicCommand.PLAY)), session("b.music", Playback.PLAYING))
        assertTrue(MusicRules.mayRoute(s, chosen, "a.music", MusicCommand.PLAY))
        assertFalse(MusicRules.mayRoute(s, chosen, "a.music", MusicCommand.NEXT))
        assertFalse("another player than the widget's", MusicRules.mayRoute(s, chosen, "b.music", MusicCommand.PLAY))
        assertFalse("automatic has moved on", MusicRules.mayRoute(s, automatic, "a.music", MusicCommand.PLAY))
        assertFalse(MusicRules.mayRoute(MusicState(MusicAccess.DENIED, s.sessions), chosen, "a.music", MusicCommand.PLAY))
    }

    @Test
    fun `only advertised buttons appear, play first when space is short`() {
        val playing = session("a", Playback.PLAYING)
        assertEquals(listOf(MusicCommand.PREVIOUS, MusicCommand.PAUSE, MusicCommand.NEXT), MusicRules.buttons(playing, 3))
        assertEquals(listOf(MusicCommand.PAUSE), MusicRules.buttons(playing, 1))
        assertEquals(listOf(MusicCommand.PLAY), MusicRules.buttons(session("a", commands = setOf(MusicCommand.PLAY)), 3))
        assertTrue(MusicRules.buttons(session("a", commands = emptySet()), 3).isEmpty())
        assertEquals(0, MusicRules.buttonCount(MusicSpec(showControls = false), 250, 110))
        assertEquals(1, MusicRules.buttonCount(automatic, 110, 40))
        assertEquals(2, MusicRules.buttonCount(automatic, 110, 110))
        assertEquals(3, MusicRules.buttonCount(automatic, 250, 110))
    }

    @Test
    fun `platform actions and states map to commands and playback`() {
        assertEquals(setOf(MusicCommand.PLAY, MusicCommand.PAUSE), commandsOf(PlaybackState.ACTION_PLAY_PAUSE))
        assertEquals(setOf(MusicCommand.NEXT), commandsOf(PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SEEK_TO))
        assertTrue(commandsOf(0).isEmpty())
        assertEquals(Playback.PLAYING, playbackOf(PlaybackState.STATE_PLAYING))
        assertEquals(Playback.BUFFERING, playbackOf(PlaybackState.STATE_BUFFERING))
        assertEquals(Playback.PAUSED, playbackOf(PlaybackState.STATE_PAUSED))
        assertEquals(Playback.STOPPED, playbackOf(null))
    }

    private fun converted(text: Map<String, String>, duration: Long = 0, state: Int? = PlaybackState.STATE_PLAYING, position: Long = -1) =
        sessionOf("a.music", "A", { text[it] }, duration, state, position, 0, 1f, 0, null)

    @Test
    fun `metadata falls back to display fields and missing values stay missing`() {
        val s = converted(mapOf(MediaMetadata.METADATA_KEY_DISPLAY_TITLE to " Shown ", MediaMetadata.METADATA_KEY_ALBUM_ARTIST to "Band"))
        assertEquals("Shown", s.title)
        assertEquals("Band", s.artist)
        assertEquals("", s.album)
        assertNull("live or unknown length", s.durationMs)
        assertNull("unknown position", s.positionMs)
        assertNull(s.artwork)
        assertEquals("", converted(emptyMap()).title)
        assertEquals(200, converted(mapOf(MediaMetadata.METADATA_KEY_TITLE to "x".repeat(5000))).title.length)
    }

    @Test
    fun `position advances only while playing and is clamped to the track`() {
        val s = MusicSession("a", "A", playback = Playback.PLAYING, positionMs = 10_000, positionAt = 1_000, speed = 2f, durationMs = 30_000)
        assertEquals(20_000L, MusicRules.positionAt(s, 6_000))
        assertEquals(30_000L, MusicRules.positionAt(s, 600_000))
        assertEquals(10_000L, MusicRules.positionAt(s.copy(playback = Playback.PAUSED), 600_000))
        assertEquals(0L, MusicRules.positionAt(s.copy(speed = -10f), 60_000))
        assertNull(MusicRules.positionAt(s.copy(positionMs = null), 6_000))
    }

    @Test
    fun `ordinary progress reports do not redraw, real changes do`() {
        val s = MusicSession("a", "A", title = "Song", playback = Playback.PLAYING, positionMs = 0, positionAt = 0, durationMs = 200_000)
        assertTrue(MusicRules.sameForWidget(state(s), state(s.copy(positionMs = 5_000, positionAt = 5_000))))
        assertFalse("seek", MusicRules.sameForWidget(state(s), state(s.copy(positionMs = 90_000, positionAt = 5_000))))
        assertFalse("pause", MusicRules.sameForWidget(state(s), state(s.copy(playback = Playback.PAUSED))))
        assertFalse("next track", MusicRules.sameForWidget(state(s), state(s.copy(title = "Other"))))
        assertFalse("session gone", MusicRules.sameForWidget(state(s), state()))
    }

    private fun design(id: String, size: DesignSize = DesignSize.W4H2) = DesignDefaults.blank(DesignKind.MUSIC, size, 1L, id)

    @Test
    fun `configuration survives the codec and each design keeps its own`() {
        val spec = MusicSpec(MusicSource.SELECTED, "com.example.player", "Player", MusicLayout.ALBUM_ART, showArtist = false, artCorner = ArtCorner.CIRCLE)
        val first = design("one").with(spec)
        val second = design("two")
        assertEquals(spec, DesignCodec.decode(DesignCodec.encode(first))!!.music)
        assertEquals(MusicSpec(), DesignCodec.decode(DesignCodec.encode(second))!!.music)
        assertTrue(DesignRules.validate(first).isEmpty())
        assertNull(first.with(spec.copy(player = null)).music.player)
    }

    @Test
    fun `corrupt stored values fall back to safe defaults`() {
        val d = design("bad").withExtras("m.source" to "NOPE", "m.layout" to "", "m.player" to "not a package", "m.art" to "maybe")
        assertEquals(MusicSpec(), d.music)
    }

    @Test
    fun `every size has a layout and unsupported layouts are replaced`() {
        DesignKind.MUSIC.sizes.forEach { size ->
            assertTrue(MusicLayout.entries.any { size in it.sizes })
            MusicLayout.entries.forEach { layout ->
                val fitted = design("s", size).with(MusicSpec(layout = layout)).fitLayoutToSize().music.layout
                assertTrue(size in fitted.sizes)
            }
        }
        assertEquals(MusicLayout.COMPACT, design("row", DesignSize.W4H1).music.layout)
    }
}
