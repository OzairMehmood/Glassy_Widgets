package com.lumina.glasswidgets.app.feature.categories.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.feature.categories.presentation.AllCategoriesRoute
import com.lumina.glasswidgets.app.feature.categories.presentation.CategoryDetailsRoute
import kotlinx.serialization.Serializable

/** Screen 24. Nested destination: no bottom bar, back returns to whichever screen opened it. */
@Serializable
data object AllCategoriesNavKey : NavKey

/** Screen 25. [categoryId] is the stable `DesignKind` name; an unknown id shows a not-found state. */
@Serializable
data class CategoryDetailsNavKey(val categoryId: String) : NavKey

/** True for the discovery keys, so a tab switch can drop them. */
fun NavKey.isCategoryDiscovery(): Boolean = this is AllCategoriesNavKey || this is CategoryDetailsNavKey

/** The host decides what each destination means on the back stack; the screens only report intent. */
class CategoryDestinations(
    val onBack: () -> Unit,
    val onOpenCategory: (String) -> Unit,
    val onOpenDetails: (WidgetTemplateId) -> Unit,
    /** Enters the existing Create flow at its size step with the category already chosen. */
    val onCreate: (DesignKind) -> Unit,
)

fun EntryProviderScope<NavKey>.categoryEntries(reduceMotion: Boolean, to: CategoryDestinations) {
    entry<AllCategoriesNavKey> { AllCategoriesRoute(reduceMotion, to.onBack, to.onOpenCategory) }
    entry<CategoryDetailsNavKey> { key -> CategoryDetailsRoute(key.categoryId, reduceMotion, to.onBack, to.onOpenDetails, to.onCreate) }
}
