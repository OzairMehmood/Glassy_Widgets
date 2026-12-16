package com.lumina.glasswidgets.app.feature.settings.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.feature.settings.presentation.AppearanceRoute
import com.lumina.glasswidgets.app.feature.settings.presentation.BackupRoute
import com.lumina.glasswidgets.app.feature.settings.presentation.HelpRoute
import com.lumina.glasswidgets.app.feature.settings.presentation.PermissionsRoute
import com.lumina.glasswidgets.app.feature.settings.presentation.SettingsRoute
import kotlinx.serialization.Serializable

/** Screen 29. A nested destination: no bottom bar, back returns to whichever screen opened it. */
@Serializable
data object SettingsNavKey : NavKey

/** The dashboard rows, in display order. */
enum class SettingsEntry { Appearance, Language, Permissions, Performance, Backup, Help, Privacy, About }

/** Screen 30. */
@Serializable
data class AppearanceLanguageNavKey(val section: SettingsEntry) : NavKey

/** Screen 31. */
@Serializable
data class PermissionsPerformanceNavKey(val section: SettingsEntry) : NavKey

/** Screen 32. */
@Serializable
data object BackupRestoreNavKey : NavKey

/** Screen 33. */
@Serializable
data class HelpAboutNavKey(val section: SettingsEntry) : NavKey

fun SettingsEntry.destination(): NavKey = when (this) {
    SettingsEntry.Appearance, SettingsEntry.Language -> AppearanceLanguageNavKey(this)
    SettingsEntry.Permissions, SettingsEntry.Performance -> PermissionsPerformanceNavKey(this)
    SettingsEntry.Backup -> BackupRestoreNavKey
    SettingsEntry.Help, SettingsEntry.Privacy, SettingsEntry.About -> HelpAboutNavKey(this)
}

fun EntryProviderScope<NavKey>.settingsEntry(
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onOpen: (NavKey) -> Unit,
    onManageWidgets: () -> Unit,
    onConfigure: (DesignKind, String) -> Unit,
) {
    entry<SettingsNavKey> { SettingsRoute(reduceMotion, onBack) { onOpen(it.destination()) } }
    entry<AppearanceLanguageNavKey> { key -> AppearanceRoute(key.section, onBack) }
    entry<PermissionsPerformanceNavKey> { key -> PermissionsRoute(key.section, reduceMotion, onBack, onManageWidgets, onConfigure) }
    entry<BackupRestoreNavKey> { BackupRoute(reduceMotion, onBack) }
    entry<HelpAboutNavKey> { key ->
        HelpRoute(key.section, reduceMotion, onBack) { link -> link.entry?.let { onOpen(it.destination()) } ?: onManageWidgets() }
    }
}
