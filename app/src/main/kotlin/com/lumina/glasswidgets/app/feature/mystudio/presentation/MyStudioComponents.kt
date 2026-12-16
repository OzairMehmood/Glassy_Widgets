package com.lumina.glasswidgets.app.feature.mystudio.presentation

import android.text.format.DateUtils
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.Glyph
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.domain.design.InstalledInstance
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview

internal data class MenuEntry(val label: String, val destructive: Boolean = false, val onClick: () -> Unit)

/** 48dp overflow button with a dropdown; the button is named after the item it acts on. */
@Composable
internal fun OverflowMenu(description: String, entries: List<MenuEntry>, modifier: Modifier = Modifier) {
    val colors = homeColors()
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Box(
            Modifier.size(48.dp).pressable { open = true }.semantics { contentDescription = description },
            contentAlignment = Alignment.Center,
        ) { GlyphIcon(Glyph.More, colors.textSecondary, size = 22.dp) }
        DropdownMenu(open, { open = false }) {
            entries.forEach { e ->
                DropdownMenuItem(
                    text = { Text(e.label, color = if (e.destructive) GlassyPalette.Error else colors.textPrimary) },
                    onClick = { open = false; e.onClick() },
                )
            }
        }
    }
}

/** Configuration-driven preview, fitted (never stretched) into a fixed frame. */
@Composable
internal fun DesignThumb(design: WidgetDesign, modifier: Modifier = Modifier, width: Dp = 84.dp, height: Dp = 64.dp) {
    val colors = homeColors()
    val shape = RoundedCornerShape(12.dp)
    val cd = stringResource(R.string.mystudio_preview_cd, design.name)
    Box(
        modifier.width(width).height(height).clip(shape).background(colors.cardBorder.copy(alpha = 0.06f)).semantics { contentDescription = cd },
        contentAlignment = Alignment.Center,
    ) { FitWidgetPreview(design, Modifier.fillMaxSize().padding(4.dp), maxScale = 1.2f) }
}

@Composable
internal fun StudioCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    val colors = homeColors()
    val shape = RoundedCornerShape(20.dp)
    val base = modifier.clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
    Box(if (onClick != null) base.pressable(onClick = onClick) else base) { content() }
}

@Composable
internal fun categoryAndSize(d: WidgetDesign) =
    stringResource(R.string.mystudio_meta, stringResource(d.kind.nameRes), d.size.label)

@Composable
internal fun InstalledRow(instance: InstalledInstance, onAction: (MyStudioAction) -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val d = instance.design
    val meta = categoryAndSize(d)
    val status = stringResource(R.string.mystudio_installed_status)
    val shared = if (instance.sharedWith > 1) pluralStringResource(R.plurals.mystudio_shared_by, instance.sharedWith, instance.sharedWith) else null
    val cd = listOfNotNull(d.name, meta, status, shared).joinToString(". ")
    StudioCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).heightIn(min = 72.dp).pressable { onAction(MyStudioAction.EditInstalled(instance.appWidgetId)) }
                    .semantics(mergeDescendants = true) { contentDescription = cd },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DesignThumb(d)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(d.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(meta, color = colors.textSecondary, fontSize = 13.sp)
                    // Words as well as colour: the status never relies on the accent alone.
                    Text("✓ $status", color = colors.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    if (shared != null) Text(shared, color = colors.textSecondary, fontSize = 12.sp)
                }
            }
            OverflowMenu(
                stringResource(R.string.mystudio_more_cd, d.name),
                listOf(
                    MenuEntry(stringResource(R.string.mystudio_action_edit)) { onAction(MyStudioAction.EditInstalled(instance.appWidgetId)) },
                    MenuEntry(stringResource(R.string.mystudio_action_preview)) { onAction(MyStudioAction.Preview(d.id)) },
                    MenuEntry(stringResource(R.string.mystudio_action_refresh)) { onAction(MyStudioAction.Refresh(instance.appWidgetId)) },
                    MenuEntry(stringResource(R.string.mystudio_action_info)) { onAction(MyStudioAction.Info(instance.appWidgetId)) },
                    MenuEntry(stringResource(R.string.mystudio_action_remove_help)) { onAction(MyStudioAction.ShowRemoveGuide) },
                ),
            )
        }
    }
}

@Composable
internal fun CreationCard(
    design: WidgetDesign,
    installed: Int,
    onAction: (MyStudioAction) -> Unit,
    onOpen: (String) -> Unit,
    onInstall: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = homeColors()
    val meta = categoryAndSize(design)
    val cd = stringResource(R.string.mystudio_open_cd, design.name, meta)
    StudioCard(modifier) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).pressable { onOpen(design.id) }.semantics { contentDescription = cd }) {
                DesignThumb(design, Modifier.fillMaxWidth(), width = Dp.Unspecified, height = 92.dp)
            }
            Row(verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f).padding(start = 2.dp, top = 4.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(design.name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(meta, color = colors.textSecondary, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    if (installed > 0) Text("✓ " + stringResource(R.string.mystudio_installed_status), color = colors.accent, fontSize = 11.sp)
                }
                OverflowMenu(
                    stringResource(R.string.mystudio_more_cd, design.name),
                    listOf(
                        MenuEntry(stringResource(R.string.mystudio_action_edit)) { onOpen(design.id) },
                        MenuEntry(stringResource(R.string.mystudio_action_rename)) { onAction(MyStudioAction.AskRename(design.id, draft = false)) },
                        MenuEntry(stringResource(R.string.mystudio_action_duplicate)) { onAction(MyStudioAction.Duplicate(design.id, draft = false)) },
                        MenuEntry(stringResource(R.string.mystudio_action_add_home)) { onInstall(design.id) },
                        MenuEntry(stringResource(R.string.mystudio_action_delete), destructive = true) { onAction(MyStudioAction.AskDeleteDesign(design.id)) },
                    ),
                )
            }
        }
    }
}

@Composable
internal fun DraftRow(design: WidgetDesign, isSaved: Boolean, onAction: (MyStudioAction) -> Unit, onOpen: (String) -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val name = design.name.ifBlank { stringResource(R.string.mystudio_untitled_draft) }
    val meta = categoryAndSize(design)
    val tag = stringResource(if (isSaved) R.string.mystudio_draft_unsaved else R.string.mystudio_draft_new)
    val edited = if (design.updatedAt > 0) stringResource(
        R.string.mystudio_edited,
        DateUtils.getRelativeTimeSpanString(design.updatedAt, System.currentTimeMillis(), DateUtils.MINUTE_IN_MILLIS),
    ) else null
    val cd = listOfNotNull(name, meta, tag, edited, stringResource(R.string.mystudio_continue)).joinToString(". ")
    StudioCard(modifier.fillMaxWidth()) {
        Row(Modifier.padding(start = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier.weight(1f).heightIn(min = 72.dp).pressable { onOpen(design.id) }.semantics(mergeDescendants = true) { contentDescription = cd },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DesignThumb(design)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(meta, color = colors.textSecondary, fontSize = 13.sp)
                    Text(listOfNotNull(tag, edited).joinToString(" · "), color = colors.lavender, fontSize = 12.sp)
                    Text(stringResource(R.string.mystudio_continue), color = colors.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            OverflowMenu(
                stringResource(R.string.mystudio_more_cd, name),
                listOf(
                    MenuEntry(stringResource(R.string.mystudio_continue)) { onOpen(design.id) },
                    MenuEntry(stringResource(R.string.mystudio_action_rename)) { onAction(MyStudioAction.AskRename(design.id, draft = true)) },
                    MenuEntry(stringResource(R.string.mystudio_action_duplicate_draft)) { onAction(MyStudioAction.Duplicate(design.id, draft = true)) },
                    MenuEntry(stringResource(R.string.mystudio_action_delete_draft), destructive = true) { onAction(MyStudioAction.AskDeleteDraft(design.id)) },
                ),
            )
        }
    }
}
