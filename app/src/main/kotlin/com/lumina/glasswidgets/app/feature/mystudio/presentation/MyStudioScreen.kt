package com.lumina.glasswidgets.app.feature.mystudio.presentation

import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.AppBottomBar
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.feature.mystudio.navigation.LibraryTab
import kotlinx.coroutines.launch

private val MaxContentWidth = 840.dp
private val Gap = 12.dp
private val SectionGap = 24.dp

/** Collection changes glide unless the user asked for reduced motion. */
@Composable
private fun androidx.compose.foundation.lazy.LazyItemScope.anim(): Modifier =
    if (LocalReduceMotion.current) Modifier else Modifier.animateItem()

/** Where My Studio can send the user; the host maps these onto the back stack. */
internal data class MyStudioLinks(
    val onHome: () -> Unit,
    val onExplore: () -> Unit,
    val onSaved: () -> Unit,
    val onCreateTab: () -> Unit,
    val onNewWidget: () -> Unit,
    val onEdit: (String) -> Unit,
    val onSimulate: (String) -> Unit,
    val onInstall: (String) -> Unit,
    val onManageInstalled: () -> Unit,
    val onOpenLibrary: (LibraryTab) -> Unit,
    val onSettings: () -> Unit,
)

/** Stateless My Studio dashboard (Screen 21). */
@Composable
internal fun MyStudioScreen(
    state: MyStudioUiState,
    onAction: (MyStudioAction) -> Unit,
    reduceMotion: Boolean,
    snackbarHostState: SnackbarHostState,
    links: MyStudioLinks,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val scope = rememberCoroutineScope()
    val fontScale = LocalDensity.current.fontScale
    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                AppBottomBar(AppTab.Studio, { tab ->
                    when (tab) {
                        AppTab.Studio -> scope.launch { listState.animateScrollToItem(0) }
                        AppTab.Home -> links.onHome()
                        AppTab.Explore -> links.onExplore()
                        AppTab.Saved -> links.onSaved()
                        AppTab.Create -> links.onCreateTab()
                    }
                })
            },
        ) { inner ->
            BoxWithConstraints(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                val compact = maxWidth < 360.dp
                val pad = if (compact) 16.dp else 20.dp
                val roomy = !compact && fontScale <= 1.3f
                val content = minOf(maxWidth, MaxContentWidth) - pad * 2
                val creationColumns = when { content >= 640.dp -> 3; content >= 300.dp && fontScale <= 1.5f -> 2; else -> 1 }

                LazyColumn(
                    Modifier.widthIn(max = MaxContentWidth).fillMaxSize(),
                    state = listState,
                    contentPadding = PaddingValues(start = pad, end = pad, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(SectionGap),
                ) {
                    item(key = "header") { Header(links.onSettings) }
                    item(key = "hero") { Hero(roomy, links.onNewWidget) }
                    if (state.loadFailed) {
                        item(key = "failed") { LoadFailed(onRetry = { onAction(MyStudioAction.Retry) }) }
                    } else if (state.loading) {
                        item(key = "loading") { Loading() }
                    } else {
                        item(key = "stats") { Stats(state, stack = !roomy && (fontScale > 1.3f || maxWidth < 330.dp), links) }
                        item(key = "ad") { AdNative(AdsConfig.STUDIO_NATIVE) }
                        item(key = "installed") { Box(anim()) { InstalledSection(state, onAction, links) } }
                        item(key = "creations") { Box(anim()) { CreationsSection(state, creationColumns, onAction, links) } }
                        if (state.drafts.isNotEmpty()) item(key = "drafts") { Box(anim()) { DraftsSection(state, onAction, links) } }
                    }
                }
            }
        }
        StudioDialogs(state, onAction)
    }
}

@Composable
private fun Header(onSettings: () -> Unit) {
    val colors = homeColors()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(R.string.mystudio_eyebrow), color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
            Text(
                stringResource(R.string.mystudio_title), Modifier.semantics { heading() },
                color = colors.textPrimary, fontSize = 31.sp, lineHeight = 37.sp, fontWeight = FontWeight.Bold,
            )
            Text(stringResource(R.string.mystudio_subtitle), color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp)
        }
        val cd = stringResource(R.string.mystudio_settings_cd)
        Box(Modifier.size(48.dp).pressable(onClick = onSettings).semantics { contentDescription = cd }, contentAlignment = Alignment.Center) {
            GlyphIcon(Glyph.Settings, colors.textPrimary)
        }
    }
}

@Composable
private fun Hero(roomy: Boolean, onNewWidget: () -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        Modifier.fillMaxWidth().clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF16254A), Color(0xFF2A2458), Color(0xFF123A42))))
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape),
    ) {
        Row(Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.mystudio_hero_eyebrow), color = GlassyPalette.IceMint, fontSize = 11.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.4.sp)
                Text(stringResource(R.string.mystudio_hero_title), color = GlassyPalette.TextPrimary, fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.mystudio_hero_body), color = GlassyPalette.TextSecondary, fontSize = 14.sp, lineHeight = 20.sp)
                Spacer(Modifier.size(4.dp))
                Box(
                    Modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.IceMint)))
                        .pressable(onClick = onNewWidget).padding(horizontal = 22.dp),
                    contentAlignment = Alignment.Center,
                ) { Text(stringResource(R.string.mystudio_new_widget), color = GlassyPalette.Background, fontWeight = FontWeight.Bold) }
            }
            if (roomy) StudioArt()
        }
    }
}

@Composable
private fun Loading() {
    val label = stringResource(R.string.mystudio_loading)
    Box(Modifier.fillMaxWidth().padding(24.dp).semantics { contentDescription = label }, contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = homeColors().accent)
    }
}

@Composable
private fun Stats(state: MyStudioUiState, stack: Boolean, links: MyStudioLinks) {
    val colors = homeColors()
    val cards = listOf(
        Triple(R.string.mystudio_stat_installed, state.installedCount, colors.accent) to links.onManageInstalled,
        Triple(R.string.mystudio_stat_creations, state.designs.size, colors.blue) to { links.onOpenLibrary(LibraryTab.Creations) },
        Triple(R.string.mystudio_stat_drafts, state.drafts.size, colors.lavender) to { links.onOpenLibrary(LibraryTab.Drafts) },
    )
    val one: @Composable (Modifier, Triple<Int, Int?, Color>, () -> Unit) -> Unit = { m, t, open ->
        val label = stringResource(t.first)
        val value = t.second?.toString() ?: stringResource(R.string.mystudio_stat_unavailable)
        val cd = if (t.second == null) stringResource(R.string.mystudio_stat_cd_unavailable, label)
        else stringResource(R.string.mystudio_stat_cd, label, value)
        StudioCard(m.semantics(mergeDescendants = true) { contentDescription = cd }, onClick = open) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(value, color = t.third, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text(label, color = colors.textSecondary, fontSize = 13.sp)
            }
        }
    }
    if (stack) {
        Column(verticalArrangement = Arrangement.spacedBy(Gap)) { cards.forEach { (t, s) -> one(Modifier.fillMaxWidth(), t, s) } }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(Gap)) { cards.forEach { (t, s) -> one(Modifier.weight(1f), t, s) } }
    }
}

@Composable
private fun SectionHeader(title: Int, action: Int?, onAction: () -> Unit) {
    val colors = homeColors()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(title), Modifier.weight(1f).semantics { heading() }, color = colors.textPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        if (action != null) {
            Box(Modifier.heightIn(min = 48.dp).pressable(onClick = onAction).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(action), color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun InstalledSection(state: MyStudioUiState, onAction: (MyStudioAction) -> Unit, links: MyStudioLinks) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
        SectionHeader(R.string.mystudio_installed_title, R.string.mystudio_manage, links.onManageInstalled)
        val summary = state.installed
        when {
            summary == null -> Text(stringResource(R.string.mystudio_installed_unavailable), color = colors.textSecondary, fontSize = 14.sp)
            summary.instances.isEmpty() -> StudioCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.mystudio_installed_empty_title), color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(stringResource(R.string.mystudio_installed_empty_body), color = colors.textSecondary, fontSize = 14.sp)
                    Box(Modifier.heightIn(min = 48.dp).pressable(onClick = links.onExplore), contentAlignment = Alignment.CenterStart) {
                        Text(stringResource(R.string.mystudio_explore_widgets), color = colors.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            else -> state.recentInstalled.forEach { InstalledRow(it, onAction) }
        }
        if (summary != null && summary.withoutDesign > 0) {
            Text(
                androidx.compose.ui.res.pluralStringResource(R.plurals.mystudio_without_design, summary.withoutDesign, summary.withoutDesign),
                color = colors.textSecondary, fontSize = 13.sp,
            )
        }
    }
}

@Composable
private fun CreationsSection(state: MyStudioUiState, columns: Int, onAction: (MyStudioAction) -> Unit, links: MyStudioLinks) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
        SectionHeader(R.string.mystudio_creations_title, if (state.designs.isEmpty()) null else R.string.mystudio_view_all) { links.onOpenLibrary(LibraryTab.Creations) }
        if (state.designs.isEmpty()) {
            StudioCard(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.mystudio_creations_empty), color = colors.textSecondary, fontSize = 14.sp)
                    Box(Modifier.heightIn(min = 48.dp).pressable(onClick = links.onNewWidget), contentAlignment = Alignment.CenterStart) {
                        Text(stringResource(R.string.mystudio_start_creating), color = colors.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            state.recentCreations.chunked(columns).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Gap)) {
                    row.forEach { d -> CreationCard(d, state.installed?.instances?.count { it.design.id == d.id } ?: 0, onAction, links.onEdit, links.onInstall, Modifier.weight(1f)) }
                    repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun DraftsSection(state: MyStudioUiState, onAction: (MyStudioAction) -> Unit, links: MyStudioLinks) {
    Column(verticalArrangement = Arrangement.spacedBy(Gap)) {
        SectionHeader(R.string.mystudio_drafts_title, R.string.mystudio_view_all) { links.onOpenLibrary(LibraryTab.Drafts) }
        state.recentDrafts.forEach { DraftRow(it, state.isSaved(it.id), onAction, links.onEdit) }
    }
}
