package com.lumina.glasswidgets.app.feature.mystudio.presentation

import androidx.compose.runtime.Immutable
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.domain.design.DesignSort
import com.lumina.glasswidgets.app.domain.design.InstalledInstance
import com.lumina.glasswidgets.app.domain.design.categoriesOf
import com.lumina.glasswidgets.app.domain.design.queried

/** Sorts that make sense for hosted widgets. There is no "recently installed": no install time is stored. */
internal val InstalledSorts = listOf(DesignSort.RECENT, DesignSort.NAME_ASC, DesignSort.NAME_DESC, DesignSort.CATEGORY)

@Immutable
internal data class InstalledUiState(
    val studio: MyStudioUiState = MyStudioUiState(),
    val text: String = "",
    private val chosenCategory: DesignKind? = null,
    val sort: DesignSort = DesignSort.RECENT,
) {
    val all: List<InstalledInstance> = studio.installed?.instances.orEmpty()
    val categories: List<DesignKind> = categoriesOf(all.map { it.design })
    /** A chosen category that no installed widget has any more is ignored instead of showing an empty list. */
    val category: DesignKind? = chosenCategory?.takeIf { it in categories }
    val visible: List<InstalledInstance> = all.queried({ it.design }, text, category, sort)
    val filtering: Boolean = text.isNotBlank() || category != null
    val unbound = studio.installed?.unbound.orEmpty()
    val stale = studio.installed?.stale.orEmpty()
    /** Designs a hosted widget without one may be given: saved, and of a category that has a renderer. */
    val applicable = studio.designs.filter { it.kind.supported }
}

internal sealed interface InstalledEvent {
    data class Text(val value: String) : InstalledEvent
    data class Category(val kind: DesignKind?) : InstalledEvent
    data class Sort(val sort: DesignSort) : InstalledEvent
    data object ClearFilters : InstalledEvent
}
