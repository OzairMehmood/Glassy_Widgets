package com.lumina.glasswidgets.app.feature.create.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.feature.create.presentation.CategoryRoute
import com.lumina.glasswidgets.app.feature.create.presentation.CreateDashboardRoute
import com.lumina.glasswidgets.app.feature.create.presentation.InstallRoute
import com.lumina.glasswidgets.app.feature.create.presentation.SaveRoute
import com.lumina.glasswidgets.app.feature.create.presentation.SimulatorRoute
import com.lumina.glasswidgets.app.feature.create.presentation.SizeRoute
import com.lumina.glasswidgets.app.feature.create.presentation.details.DetailsRoute
import com.lumina.glasswidgets.app.feature.create.presentation.StartDesignRoute
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioRoute
import com.lumina.glasswidgets.app.feature.create.presentation.fusion.FusionConfigRoute
import com.lumina.glasswidgets.app.feature.create.presentation.music.MusicConfigRoute
import com.lumina.glasswidgets.app.feature.create.presentation.weather.WeatherConfigRoute
import kotlinx.serialization.Serializable

/** Create tab root (Screen 07). */
@Serializable
data object CreateNavKey : NavKey

/** Screen 19. Not a create step: it sits above Home or Explore and returns there on back. */
@Serializable
data class DetailsNavKey(val templateId: String) : NavKey

/** Marks every key of the create flow that sits above [CreateNavKey]; the host pops them together. */
@Serializable
data object CreateCategoryNavKey : NavKey

@Serializable
data class CreateSizeNavKey(val kind: DesignKind) : NavKey

@Serializable
data class CreateStartNavKey(val kind: DesignKind, val size: DesignSize) : NavKey

@Serializable
data class StudioNavKey(val designId: String) : NavKey

/** Why the simulator is open: decides what its main button does and whether leaving removes a temporary draft. */
@Serializable
enum class SimulatorPurpose {
    /** Part of making a widget: Continue enters the Save flow. */
    Create,

    /** Read-only look at a saved or installed design: Done returns to where it was opened. */
    Saved,

    /** Preview of a catalogue template from Widget Details: Done returns there and drops the temporary draft. */
    Template;

    /** Only the creation preview goes on to the Save flow; the others close. */
    val continuesToSave: Boolean get() = this == Create

    /** A template preview made a throwaway draft, which leaving removes. */
    val discardsDraftOnExit: Boolean get() = this == Template
}

@Serializable
data class SimulatorNavKey(val designId: String, val purpose: SimulatorPurpose = SimulatorPurpose.Create) : NavKey

/** Screen 26: location and forecast settings of a weather draft. */
@Serializable
data class WeatherNavKey(val designId: String) : NavKey

/** Screen 27: music source and layout of a music draft. */
@Serializable
data class MusicNavKey(val designId: String) : NavKey

/** Screen 28: components and composition of a Fusion draft. */
@Serializable
data class FusionNavKey(val designId: String) : NavKey

/** The data screen a kind passes through before Glass Studio, or null when it has none. */
fun configKey(kind: DesignKind?, designId: String): NavKey? = when (kind) {
    DesignKind.WEATHER -> WeatherNavKey(designId)
    DesignKind.MUSIC -> MusicNavKey(designId)
    DesignKind.FUSION -> FusionNavKey(designId)
    else -> null
}

@Serializable
data class SaveNavKey(val designId: String) : NavKey

@Serializable
data class InstallNavKey(val designId: String) : NavKey

/** True for the keys that belong to an in-progress create flow (everything except the tab root). */
fun NavKey.isCreateStep(): Boolean = this is CreateCategoryNavKey || this is CreateSizeNavKey || this is CreateStartNavKey ||
    this is StudioNavKey || this is SimulatorNavKey || this is SaveNavKey || this is InstallNavKey || this is WeatherNavKey || this is MusicNavKey || this is FusionNavKey

/** What the create flow needs from the host back stack; the flow never touches the stack itself. */
internal interface CreateNavigator {
    fun openTab(tab: AppTab)
    fun push(key: NavKey)
    fun back()
    fun replaceTop(key: NavKey)

    /** Drops every create step and shows the Create dashboard. */
    fun finish()

    /** Drops every create step, then opens [key] (used when a draft becomes a studio session). */
    fun finishThen(key: NavKey)
}

internal fun EntryProviderScope<NavKey>.createEntries(reduceMotion: Boolean, nav: CreateNavigator) {
    entry<DetailsNavKey> { key -> DetailsRoute(key.templateId, reduceMotion, nav) }
    entry<CreateNavKey> { CreateDashboardRoute(reduceMotion, nav) }
    entry<CreateCategoryNavKey> { CategoryRoute(reduceMotion, nav) }
    entry<CreateSizeNavKey> { key -> SizeRoute(key.kind, reduceMotion, nav) }
    entry<CreateStartNavKey> { key -> StartDesignRoute(key.kind, key.size, reduceMotion, nav) }
    entry<StudioNavKey> { key -> StudioRoute(key.designId, reduceMotion, nav) }
    entry<SimulatorNavKey> { key -> SimulatorRoute(key.designId, key.purpose, reduceMotion, nav) }
    entry<WeatherNavKey> { key -> WeatherConfigRoute(key.designId, reduceMotion, nav) }
    entry<MusicNavKey> { key -> MusicConfigRoute(key.designId, reduceMotion, nav) }
    entry<FusionNavKey> { key -> FusionConfigRoute(key.designId, reduceMotion, nav) }
    entry<SaveNavKey> { key -> SaveRoute(key.designId, reduceMotion, nav) }
    entry<InstallNavKey> { key -> InstallRoute(key.designId, reduceMotion, nav) }
}
