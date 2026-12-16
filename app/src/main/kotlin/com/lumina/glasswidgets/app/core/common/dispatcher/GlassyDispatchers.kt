package com.lumina.glasswidgets.app.core.common.dispatcher

import javax.inject.Qualifier

/**
 * Coroutine dispatchers available for injection. Inject them instead of
 * referencing `Dispatchers.*` directly so tests can substitute a test dispatcher.
 * Bindings are provided by the :app composition root.
 */
enum class GlassyDispatchers {
    Default,
    IO,
}

@Qualifier
@Retention(AnnotationRetention.RUNTIME)
annotation class Dispatcher(val dispatcher: GlassyDispatchers)
