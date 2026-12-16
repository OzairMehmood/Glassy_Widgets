package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import kotlinx.coroutines.flow.Flow

/** Saved designs and autosaved drafts. Drafts share a design's id so a draft reopens the same identity. */
interface DesignRepository {
    val designs: Flow<List<WidgetDesign>>
    val drafts: Flow<List<WidgetDesign>>

    suspend fun get(id: String): WidgetDesign?
    suspend fun getDraft(id: String): WidgetDesign?

    /** Fails (Result.failure) on validation or IO error; never swallows. Clears the matching draft. */
    suspend fun save(design: WidgetDesign): Result<Unit>
    suspend fun saveDraft(design: WidgetDesign): Result<Unit>
    suspend fun discardDraft(id: String)
    suspend fun delete(id: String)

    /**
     * Re-reads designs, drafts and bindings from storage and reports failure instead of hiding it. The flows above
     * stay empty-until-loaded, so a screen calls this to tell "still loading" from "could not load" and to retry.
     */
    suspend fun reload(): Result<Unit> = Result.success(Unit)
}

/** appWidgetId -> design binding policy: every installed instance points at exactly one saved design. */
interface WidgetBindingRepository {
    val bindings: Flow<Map<Int, String>>

    suspend fun designIdFor(appWidgetId: Int): String?
    suspend fun widgetIdsFor(designId: String): List<Int>
    suspend fun bind(appWidgetId: Int, designId: String)
    suspend fun unbind(appWidgetId: Int)
    suspend fun remap(oldId: Int, newId: Int)

    /** Pin handshake: the design the next newly added instance should claim. */
    suspend fun setPending(designId: String, now: Long): Boolean
    suspend fun claimPending(now: Long): String?
    suspend fun clearPending()
}
