package com.lumina.glasswidgets.app.testing

import com.lumina.glasswidgets.app.core.model.widget.WidgetTemplateId
import com.lumina.glasswidgets.app.domain.repository.FavouriteTemplatesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import java.io.IOException

/** In-memory favourites shared by the ViewModel tests; [failReads] / [failWrites] simulate storage errors. */
class FakeFavourites(initial: Map<WidgetTemplateId, Long> = emptyMap()) : FavouriteTemplatesRepository {
    val state = MutableStateFlow(initial)
    var failReads = false
    var failWrites = false
    var now = 1_000L

    override val favouriteIds: Flow<Set<WidgetTemplateId>> = state.map { it.keys }
    override val saved: Flow<Map<WidgetTemplateId, Long>> = flow {
        if (failReads) throw IOException("read")
        emitAll(state)
    }

    private fun write(block: () -> Unit) { if (failWrites) throw IOException("write"); block() }

    override suspend fun toggle(id: WidgetTemplateId) = write {
        state.value = if (id in state.value) state.value - id else state.value + (id to now++)
    }
    override suspend fun remove(id: WidgetTemplateId) = write { state.value = state.value - id }
    override suspend fun restore(id: WidgetTemplateId, savedAt: Long) = write {
        if (id !in state.value) state.value = state.value + (id to savedAt)
    }
}
