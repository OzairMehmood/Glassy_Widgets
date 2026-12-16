@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.lumina.glasswidgets.app.feature.create.presentation.music

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.model.design.ArtCorner
import com.lumina.glasswidgets.app.core.model.design.ArtCrop
import com.lumina.glasswidgets.app.core.model.design.MusicLayout
import com.lumina.glasswidgets.app.core.model.design.MusicSource
import com.lumina.glasswidgets.app.core.model.design.MusicSpec
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.core.model.music.MusicAccess
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.core.model.music.MusicState
import com.lumina.glasswidgets.app.domain.music.MusicRepository
import com.lumina.glasswidgets.app.domain.music.MusicRules
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.presentation.ConfigRoute
import com.lumina.glasswidgets.app.feature.create.presentation.components.ChoicePill
import com.lumina.glasswidgets.app.feature.create.presentation.components.GlassCard
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.PrimaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SecondaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SectionLabel
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel
import com.lumina.glasswidgets.app.feature.create.presentation.studio.Edit
import com.lumina.glasswidgets.app.feature.create.presentation.studio.ToggleRow
import com.lumina.glasswidgets.app.widget.music.openMusicAccessSettings
import com.lumina.glasswidgets.app.widget.render.labelRes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class MusicViewModel @Inject constructor(private val repo: MusicRepository) : ViewModel() {
    val state: StateFlow<MusicState> = repo.state

    fun refresh() {
        viewModelScope.launch(Dispatchers.Default) { repo.refresh() }
    }
}

/** Screen 27. */
@Composable
internal fun MusicConfigRoute(designId: String, reduceMotion: Boolean, nav: CreateNavigator) =
    ConfigRoute(designId, R.string.music_header, R.string.music_heading, R.string.music_intro, R.string.music_continue, reduceMotion, nav) { d, edit, _, _ ->
        MusicSection(d, edit)
    }

/** Shared by Music Studio and the Glass Studio Data tab. */
@Composable
internal fun MusicSection(d: WidgetDesign, edit: Edit) {
    val vm: MusicViewModel = activityViewModel()
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    // Coming back from Android settings is a resume.
    LifecycleResumeEffect(Unit) {
        vm.refresh()
        onPauseOrDispose {}
    }
    MusicControls(d, edit, state, onOpenAccessSettings = { openMusicAccessSettings(context) })
}

@Composable
internal fun MusicControls(d: WidgetDesign, edit: Edit, state: MusicState, onOpenAccessSettings: () -> Unit) {
    val m = d.music
    val colors = homeColors()
    val context = LocalContext.current
    var explain by rememberSaveable { mutableStateOf(false) }
    fun set(change: (MusicSpec) -> MusicSpec) = edit(null) { it.with(change(it.music)) }

    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionLabel(stringResource(R.string.music_access_section))
        Status(
            stringResource(
                when (state.access) {
                    MusicAccess.GRANTED -> R.string.music_access_on
                    MusicAccess.DENIED -> R.string.music_access_off
                    MusicAccess.DISCONNECTED -> R.string.music_disconnected_hint
                },
            ),
        )
        if (state.access == MusicAccess.DENIED) {
            Note(stringResource(R.string.music_access_explain))
            PrimaryButton(stringResource(R.string.music_access_enable), { explain = true })
        } else {
            SecondaryButton(stringResource(R.string.music_access_manage), onOpenAccessSettings)
        }

        SectionLabel(stringResource(R.string.music_source))
        Pills {
            ChoicePill(stringResource(R.string.music_source_auto), m.source == MusicSource.AUTOMATIC, { set { it.copy(source = MusicSource.AUTOMATIC) } })
            ChoicePill(stringResource(R.string.music_source_selected), m.source == MusicSource.SELECTED, { set { it.copy(source = MusicSource.SELECTED) } })
        }
        if (m.source == MusicSource.AUTOMATIC) {
            Note(stringResource(R.string.music_source_auto_note))
        } else {
            // Only players with a session right now, plus the saved one; nothing is guessed.
            val active = state.sessions.distinctBy { it.packageName }.map { it.packageName to it.appName }
            val saved = m.player?.takeIf { p -> active.none { it.first == p } }
            val players = active + listOfNotNull(saved?.let { it to m.playerName.ifBlank { it } })
            if (active.isEmpty()) Status(stringResource(R.string.music_no_players))
            players.forEach { (pkg, name) ->
                val icon = remember(pkg) { runCatching { context.packageManager.getApplicationIcon(pkg).toBitmap(96, 96).asImageBitmap() }.getOrNull() }
                val launch = remember(pkg) { context.packageManager.getLaunchIntentForPackage(pkg) }
                val chosen = m.player == pkg
                GlassCard(Modifier.fillMaxWidth().semantics { selected = chosen }, onClick = { set { it.copy(player = pkg, playerName = name) } }) {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        icon?.let { Image(it, null, Modifier.size(32.dp)) }
                        Column(Modifier.weight(1f)) {
                            Text(name, color = colors.textPrimary, fontWeight = FontWeight.Medium)
                            val note = when {
                                pkg == saved && icon == null -> R.string.music_player_removed
                                pkg == saved -> R.string.music_player_inactive
                                else -> null
                            }
                            note?.let { Text(stringResource(it), color = colors.textSecondary, fontSize = 13.sp) }
                        }
                        if (chosen) Text(stringResource(R.string.music_selected), color = colors.accent, fontSize = 13.sp)
                    }
                }
                if (chosen && pkg == saved && launch != null) {
                    SecondaryButton(stringResource(R.string.music_open_player, name), { runCatching { context.startActivity(launch) } })
                }
            }
        }

        SectionLabel(stringResource(R.string.music_layout))
        Pills {
            MusicLayout.entries.filter { d.size in it.sizes }.forEach { l -> ChoicePill(stringResource(l.titleRes), m.layout == l, { set { it.copy(layout = l) } }) }
        }

        SectionLabel(stringResource(R.string.music_elements))
        // Only what the chosen layout and size can draw.
        val tall = d.size.rows > 1
        val artLayout = m.layout != MusicLayout.MINIMAL
        if (artLayout) ToggleRow(R.string.music_show_art, m.showArt) { v -> set { it.copy(showArt = v) } }
        ToggleRow(R.string.music_show_artist, m.showArtist) { v -> set { it.copy(showArtist = v) } }
        if (tall) ToggleRow(R.string.music_show_album, m.showAlbum) { v -> set { it.copy(showAlbum = v) } }
        ToggleRow(R.string.music_show_controls, m.showControls) { v -> set { it.copy(showControls = v) } }
        if (tall) {
            ToggleRow(R.string.music_show_progress, m.showProgress) { v -> set { it.copy(showProgress = v) } }
            ToggleRow(R.string.music_show_player_icon, m.showPlayerIcon) { v -> set { it.copy(showPlayerIcon = v) } }
        }
        if (artLayout && m.showArt) {
            SectionLabel(stringResource(R.string.music_art_crop))
            Pills {
                ArtCrop.entries.forEach { c ->
                    ChoicePill(stringResource(if (c == ArtCrop.CROP) R.string.music_art_fill else R.string.music_art_fit), m.artCrop == c, { set { it.copy(artCrop = c) } })
                }
            }
            SectionLabel(stringResource(R.string.music_art_corner))
            Pills {
                ArtCorner.entries.forEach { c ->
                    val label = when (c) {
                        ArtCorner.ROUNDED -> R.string.music_corner_rounded
                        ArtCorner.SQUARE -> R.string.music_corner_square
                        ArtCorner.CIRCLE -> R.string.music_corner_circle
                    }
                    ChoicePill(stringResource(label), m.artCorner == c, { set { it.copy(artCorner = c) } })
                }
            }
        }

        SectionLabel(stringResource(R.string.music_controls))
        val session = (MusicRules.content(state, m) as? MusicContent.Track)?.session
        if (session == null) {
            Note(stringResource(R.string.music_controls_unknown))
        } else if (session.commands.isEmpty()) {
            Note(stringResource(R.string.music_controls_none, session.appName))
        } else {
            val names = session.commands.sorted().map { stringResource(it.labelRes) }.joinToString(", ")
            Note(stringResource(R.string.music_controls_supported, session.appName, names))
        }
        Note(stringResource(R.string.music_limits))
    }

    if (explain) {
        AlertDialog(
            onDismissRequest = { explain = false },
            title = { Text(stringResource(R.string.music_access_enable)) },
            text = { Text(stringResource(R.string.music_access_explain)) },
            confirmButton = { TextButton({ explain = false; onOpenAccessSettings() }) { Text(stringResource(R.string.music_access_open)) } },
            dismissButton = { TextButton({ explain = false }) { Text(stringResource(R.string.music_cancel)) } },
        )
    }
}

@Composable
private fun Pills(content: @Composable () -> Unit) =
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }

/** Announced by TalkBack when it changes. */
@Composable
private fun Status(text: String) = Note(text, Modifier.semantics { liveRegion = LiveRegionMode.Polite })

private val MusicLayout.titleRes: Int
    get() = when (this) {
        MusicLayout.CLASSIC -> R.string.music_layout_classic
        MusicLayout.ALBUM_ART -> R.string.music_layout_album
        MusicLayout.COMPACT -> R.string.music_layout_compact
        MusicLayout.MINIMAL -> R.string.music_layout_minimal
    }
