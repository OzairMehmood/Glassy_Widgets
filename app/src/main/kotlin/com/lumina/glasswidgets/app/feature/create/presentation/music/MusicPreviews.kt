package com.lumina.glasswidgets.app.feature.create.presentation.music

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.MusicLayout
import com.lumina.glasswidgets.app.core.model.design.MusicSource
import com.lumina.glasswidgets.app.core.model.design.MusicSpec
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.core.model.music.MusicSession
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.core.model.music.Playback
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.widget.engine.data.BatteryReading
import com.lumina.glasswidgets.app.widget.render.WidgetBitmap
import java.time.ZonedDateTime

private val track = MusicSession(
    "com.example.player", "Example Player", "A Rather Long Track Title That Has To Be Shortened", "Example Artist", "Example Album",
    Playback.PLAYING, positionMs = 45_000, durationMs = 180_000, commands = MusicCommand.entries.toSet(),
)

private fun design(size: DesignSize, layout: MusicLayout) =
    DesignDefaults.blank(DesignKind.MUSIC, size, 0L, "p").with(MusicSpec(layout = layout, showAlbum = true))

@Composable
private fun Widget(size: DesignSize, layout: MusicLayout, content: MusicContent) {
    val bmp = WidgetBitmap.render(
        LocalContext.current, design(size, layout), size.widthDp, size.heightDp, 2f, ZonedDateTime.now(),
        BatteryReading(null, false), music = content,
    )
    Image(bmp.asImageBitmap(), null, Modifier.padding(8.dp).size(size.widthDp.dp, size.heightDp.dp))
}

@Preview(name = "Populated", heightDp = 700)
@Composable private fun Populated() = Column {
    Widget(DesignSize.W4H2, MusicLayout.CLASSIC, MusicContent.Track(track))
    Widget(DesignSize.W2H2, MusicLayout.ALBUM_ART, MusicContent.Track(track))
    Widget(DesignSize.W4H2, MusicLayout.MINIMAL, MusicContent.Track(track))
}

@Preview(name = "Paused and sample", heightDp = 500)
@Composable private fun Paused() = Column {
    Widget(DesignSize.W4H2, MusicLayout.CLASSIC, MusicContent.Track(track.copy(playback = Playback.PAUSED, durationMs = null)))
    Widget(DesignSize.W4H2, MusicLayout.CLASSIC, MusicContent.Sample)
}

@Preview(name = "Empty and permission", heightDp = 600)
@Composable private fun Empty() = Column {
    Widget(DesignSize.W2H2, MusicLayout.CLASSIC, MusicContent.Idle)
    Widget(DesignSize.W4H2, MusicLayout.CLASSIC, MusicContent.AccessNeeded)
    Widget(DesignSize.W4H2, MusicLayout.CLASSIC, MusicContent.PlayerUnavailable("com.example.player", "Example Player"))
}

@Preview(name = "Compact")
@Composable private fun Compact() = Column {
    Widget(DesignSize.W2H1, MusicLayout.COMPACT, MusicContent.Track(track))
    Widget(DesignSize.W4H1, MusicLayout.COMPACT, MusicContent.Track(track))
}

@Preview(name = "Expanded", heightDp = 700)
@Composable private fun Expanded() = Column {
    Widget(DesignSize.W4H4, MusicLayout.CLASSIC, MusicContent.Track(track))
    Widget(DesignSize.W4H4, MusicLayout.ALBUM_ART, MusicContent.Track(track))
}

@Composable
private fun Controls(state: MusicState, spec: MusicSpec = MusicSpec()) = GlassyTheme(darkTheme = true, amoled = false) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
        MusicControls(design(DesignSize.W4H2, MusicLayout.CLASSIC).with(spec), { _, _ -> }, state, {})
    }
}

@Preview(name = "Controls no access", widthDp = 360, heightDp = 900, showBackground = true, backgroundColor = 0xFF090D16)
@Composable private fun NoAccess() = Controls(MusicState(MusicAccess.DENIED))

@Preview(name = "Controls selected player", widthDp = 360, heightDp = 1200, showBackground = true, backgroundColor = 0xFF090D16)
@Composable private fun Selected() =
    Controls(MusicState(MusicAccess.GRANTED, listOf(track)), MusicSpec(source = MusicSource.SELECTED, player = "com.gone.player", playerName = "Old Player"))

@Preview(name = "Controls large font", widthDp = 320, heightDp = 1600, fontScale = 2f, showBackground = true, backgroundColor = 0xFF090D16)
@Composable private fun LargeFont() = Controls(MusicState(MusicAccess.GRANTED))
