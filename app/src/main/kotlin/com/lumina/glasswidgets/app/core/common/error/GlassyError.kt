package com.lumina.glasswidgets.app.core.common.error

/**
 * Typed, UI-safe error model. Data layers translate exceptions into these
 * cases so raw exceptions never reach the presentation layer.
 * `CancellationException` must always be rethrown, never mapped.
 */
sealed interface GlassyError {
    /** No connectivity or the request could not reach the server. */
    data object Network : GlassyError

    /** A requested item does not exist (e.g. deleted template). */
    data object NotFound : GlassyError

    /** The user denied a runtime permission required for the operation. */
    data class PermissionDenied(val permission: String) : GlassyError

    /** Input failed validation; [reason] is a developer-facing description, not UI copy. */
    data class Validation(val reason: String) : GlassyError

    /** Any failure that has no specific mapping yet. */
    data object Unknown : GlassyError
}
