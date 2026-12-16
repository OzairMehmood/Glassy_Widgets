package com.lumina.glasswidgets.app.feature.explore.presentation

import androidx.compose.runtime.Immutable
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.ExploreFilters
import com.lumina.glasswidgets.app.domain.catalog.ExploreSeed
import com.lumina.glasswidgets.app.domain.catalog.SortOrder

/** Not-yet-built destinations reachable from Explore; each shows an honest "coming soon" notice. */
internal enum class ExploreNotice { Create }

/** Uncommitted choices inside the filter sheet; applied only on confirm. */
@Immutable
internal data class ExploreDraft(
    val materials: Set<GlassMaterial> = emptySet(),
    val sizes: Set<WidgetSize> = emptySet(),
)

@Immutable
internal data class ExploreUiState(
    val filters: ExploreFilters = ExploreFilters(),
    /** Options derived from the catalogue, in catalogue order; nothing is offered that has no template. */
    val categories: List<WidgetCategory> = emptyList(),
    val materials: List<GlassMaterial> = emptyList(),
    val sizes: List<WidgetSize> = emptyList(),
    val results: List<CatalogTemplate> = emptyList(),
    val favouriteIds: Set<WidgetTemplateId> = emptySet(),
    /** Non-null while the filter sheet is open. */
    val draft: ExploreDraft? = null,
    /** How many widgets the draft would show; drives "Show N widgets". */
    val draftCount: Int = 0,
    val notice: ExploreNotice? = null,
)

internal sealed interface ExploreAction {
    data class QueryChanged(val text: String) : ExploreAction
    data class CategorySelected(val category: WidgetCategory?) : ExploreAction
    data class SortSelected(val sort: SortOrder) : ExploreAction
    data class RemoveMaterial(val material: GlassMaterial) : ExploreAction
    data class RemoveSize(val size: WidgetSize) : ExploreAction
    data object ClearFilters : ExploreAction
    data object OpenSheet : ExploreAction
    data object DismissSheet : ExploreAction
    data class DraftMaterial(val material: GlassMaterial) : ExploreAction
    data class DraftSize(val size: WidgetSize) : ExploreAction
    data object DraftReset : ExploreAction
    data object ApplyDraft : ExploreAction
    data class ToggleFavourite(val id: WidgetTemplateId) : ExploreAction
    /** Opening a card; becomes a real navigation event once widget details exist. */
    data class Navigate(val notice: ExploreNotice) : ExploreAction
    data object NoticeShown : ExploreAction
    data class ApplySeed(val seed: ExploreSeed) : ExploreAction
}
