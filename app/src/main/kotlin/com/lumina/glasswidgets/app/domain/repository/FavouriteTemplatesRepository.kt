package com.lumina.glasswidgets.app.domain.repository

import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import kotlinx.coroutines.flow.Flow

/** Persisted set of template ids the user has marked as favourite. */
interface FavouriteTemplatesRepository {
    /** Never fails: unreadable storage reads as "no favourites" (Home, Explore, Details). */
    val favouriteIds: Flow<Set<WidgetTemplateId>>

    /**
     * Favourites with the time (epoch millis) each was saved; 0 for those saved before times were stored.
     * Unlike [favouriteIds] a storage read failure is thrown to the collector, so Saved can offer Retry.
     */
    val saved: Flow<Map<WidgetTemplateId, Long>>

    /** Adds the id if absent, removes it if present. */
    suspend fun toggle(id: WidgetTemplateId)

    /** Removes the id; a no-op when it is not a favourite (safe against double taps). */
    suspend fun remove(id: WidgetTemplateId)

    /** Adds the id with its original [savedAt] (Undo); a no-op when already a favourite. */
    suspend fun restore(id: WidgetTemplateId, savedAt: Long)
}
