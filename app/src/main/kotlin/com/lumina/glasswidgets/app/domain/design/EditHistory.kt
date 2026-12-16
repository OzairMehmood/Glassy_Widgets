package com.lumina.glasswidgets.app.domain.design

import com.lumina.glasswidgets.app.core.model.design.WidgetDesign

/**
 * Immutable undo/redo history. Consecutive edits with the same non-null [group] (one slider drag) collapse
 * into a single undo step until [endGroup] is called.
 */
data class EditHistory(
    val present: WidgetDesign,
    val past: List<WidgetDesign> = emptyList(),
    val future: List<WidgetDesign> = emptyList(),
    val openGroup: String? = null,
) {
    val canUndo get() = past.isNotEmpty()
    val canRedo get() = future.isNotEmpty()

    fun edit(next: WidgetDesign, group: String? = null): EditHistory {
        if (next == present) return this
        val merge = group != null && group == openGroup
        val newPast = if (merge) past else (past + present).takeLast(LIMIT)
        return EditHistory(next, newPast, emptyList(), group)
    }

    fun endGroup() = if (openGroup == null) this else copy(openGroup = null)

    fun undo(): EditHistory =
        if (!canUndo) this else EditHistory(past.last(), past.dropLast(1), listOf(present) + future)

    fun redo(): EditHistory =
        if (!canRedo) this else EditHistory(future.first(), past + present, future.drop(1))

    companion object { const val LIMIT = 60 }
}

/** `#RRGGBB` / `RRGGBB` / `#AARRGGBB` to opaque ARGB, or null when invalid. */
fun parseHex(text: String): Int? {
    val t = text.trim().removePrefix("#")
    if (t.length != 6 && t.length != 8) return null
    val v = t.toLongOrNull(16) ?: return null
    return if (t.length == 6) (0xFF000000L or v).toInt() else v.toInt()
}

fun toHex(argb: Int): String = "#%06X".format(argb and 0xFFFFFF)
