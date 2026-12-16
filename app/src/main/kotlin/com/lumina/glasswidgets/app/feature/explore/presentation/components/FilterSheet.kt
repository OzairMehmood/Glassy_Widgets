package com.lumina.glasswidgets.app.feature.explore.presentation.components

import com.lumina.glasswidgets.app.core.designsystem.glass.GlassChip
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.glass.sizeLabel
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.feature.explore.presentation.ExploreAction
import com.lumina.glasswidgets.app.feature.explore.presentation.ExploreDraft
import com.lumina.glasswidgets.app.feature.explore.presentation.ExploreUiState

/**
 * Advanced filters in a native modal sheet. Works on [draft] only; nothing is applied until
 * "Show N widgets", and dismissing leaves the applied filters untouched.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun FilterSheet(state: ExploreUiState, draft: ExploreDraft, onAction: (ExploreAction) -> Unit) {
    val colors = homeColors()
    ModalBottomSheet(
        onDismissRequest = { onAction(ExploreAction.DismissSheet) },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.card,
    ) {
        Column(
            Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.explore_sheet_title), Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(stringResource(R.string.explore_sheet_subtitle), color = colors.textSecondary, fontSize = 14.sp)
            }
            Group(R.string.explore_group_material) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.materials.forEach { m ->
                        GlassChip(stringResource(materialLabel(m)), m in draft.materials, { onAction(ExploreAction.DraftMaterial(m)) })
                    }
                }
            }
            Group(R.string.explore_group_size) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.sizes.forEach { s -> GlassChip(sizeLabel(s), s in draft.sizes, { onAction(ExploreAction.DraftSize(s)) }) }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val shape = RoundedCornerShape(14.dp)
            Text(
                stringResource(R.string.explore_reset),
                Modifier.weight(1f).heightIn(min = GlassySize.PrimaryButtonHeight).clip(shape).border(1.dp, colors.cardBorder, shape)
                    .pressable(onClick = { onAction(ExploreAction.DraftReset) }).padding(horizontal = 8.dp, vertical = 14.dp),
                color = colors.textPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            )
            Text(
                pluralStringResource(R.plurals.explore_show_count, state.draftCount, state.draftCount),
                Modifier.weight(1.3f).heightIn(min = GlassySize.PrimaryButtonHeight).clip(shape).background(GlassyPalette.AuroraBlue)
                    .pressable(onClick = { onAction(ExploreAction.ApplyDraft) }).padding(horizontal = 8.dp, vertical = 14.dp),
                color = GlassyPalette.Background, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun Group(title: Int, content: @Composable () -> Unit) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(title), Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        content()
    }
}
