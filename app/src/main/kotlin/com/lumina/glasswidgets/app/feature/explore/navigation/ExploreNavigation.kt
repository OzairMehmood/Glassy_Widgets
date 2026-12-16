package com.lumina.glasswidgets.app.feature.explore.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.catalog.ExploreSeed
import com.lumina.glasswidgets.app.feature.explore.presentation.ExploreRoute
import kotlinx.serialization.Serializable

/**
 * Navigation key for Explore. The defaults mean "open as it was left"; any non-default field replaces
 * Explore's filters with those values (Home search, category, collection and "view all" entries).
 */
@Serializable
data class ExploreNavKey(
    val query: String = "",
    val category: WidgetCategory? = null,
    val material: GlassMaterial? = null,
) : NavKey {
    fun toSeed() = ExploreSeed(query, category, material)
}

fun EntryProviderScope<NavKey>.exploreEntry(reduceMotion: Boolean, onOpenHome: () -> Unit, onCreate: () -> Unit, onOpenDetails: (WidgetTemplateId) -> Unit, onOpenSaved: () -> Unit, onOpenStudio: () -> Unit, onOpenCategories: () -> Unit) {
    entry<ExploreNavKey> { key -> ExploreRoute(key.toSeed(), reduceMotion, onOpenHome, onCreate, onOpenDetails, onOpenSaved, onOpenStudio, onOpenCategories) }
}
