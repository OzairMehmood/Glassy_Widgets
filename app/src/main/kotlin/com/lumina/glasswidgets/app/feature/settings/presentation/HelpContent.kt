package com.lumina.glasswidgets.app.feature.settings.presentation

import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry

// What Screen 33 says, kept apart from how it looks so it can be unit-tested.
// Every statement describes current behaviour: change the text together with the code it describes.

/** A button under an answer. [entry] null opens the Installed Widgets Manager, which is not a Settings row. */
internal enum class HelpLink(val label: Int, val entry: SettingsEntry?) {
    Performance(R.string.help_open_performance, SettingsEntry.Performance),
    Permissions(R.string.help_open_permissions, SettingsEntry.Permissions),
    InstalledWidgets(R.string.help_open_installed, null),
    Backup(R.string.help_open_backup, SettingsEntry.Backup),
}

internal class Faq(val id: String, val question: Int, val answer: Int, vararg val links: HelpLink)

internal val Faqs = listOf(
    Faq("add", R.string.faq_add_q, R.string.faq_add_a),
    Faq("customize", R.string.faq_customize_q, R.string.faq_customize_a, HelpLink.InstalledWidgets),
    Faq("resize", R.string.faq_resize_q, R.string.faq_resize_a),
    Faq("remove", R.string.faq_remove_q, R.string.faq_remove_a, HelpLink.InstalledWidgets),
    Faq("manual", R.string.faq_manual_q, R.string.faq_manual_a),
    Faq("weather", R.string.faq_weather_q, R.string.faq_weather_a, HelpLink.Performance, HelpLink.Permissions),
    Faq("music", R.string.faq_music_q, R.string.faq_music_a, HelpLink.Permissions),
    Faq("fusion", R.string.faq_fusion_q, R.string.faq_fusion_a),
    Faq("battery", R.string.faq_battery_q, R.string.faq_battery_a, HelpLink.Performance),
    Faq("backup", R.string.faq_backup_q, R.string.faq_backup_a, HelpLink.Backup),
)

internal class PrivacyTopic(val title: Int, val body: Int, vararg val links: HelpLink)

internal val PrivacyTopics = listOf(
    PrivacyTopic(R.string.privacy_about_title, R.string.privacy_about_body),
    PrivacyTopic(R.string.privacy_network_title, R.string.privacy_network_body),
    PrivacyTopic(R.string.privacy_ads_title, R.string.privacy_ads_body),
    PrivacyTopic(R.string.privacy_music_title, R.string.privacy_music_body),
    PrivacyTopic(R.string.privacy_device_title, R.string.privacy_device_body),
    PrivacyTopic(R.string.privacy_export_title, R.string.privacy_export_body, HelpLink.Backup),
    PrivacyTopic(R.string.privacy_android_title, R.string.privacy_android_body),
    PrivacyTopic(R.string.privacy_control_title, R.string.privacy_control_body, HelpLink.Permissions, HelpLink.InstalledWidgets),
)

/** External pages the app links to. There is no support, website or store link: none exists yet. */
internal enum class ExternalLink(val label: Int, val url: String) {
    Weather(R.string.about_open_meteo, "https://open-meteo.com/"),
    Places(R.string.about_geonames, "https://www.geonames.org/"),
    DataLicence(R.string.about_cc_by, "https://creativecommons.org/licenses/by/4.0/"),
}

/** False when nothing on the device can open the link; [open] is the platform's URI handler, which throws then. */
internal fun openExternal(link: ExternalLink, open: (String) -> Unit): Boolean = runCatching { open(link.url) }.isSuccess

/** Libraries shipped in the APK, grouped by licence. Update when a dependency changes. */
internal class Licence(val id: String, val title: Int, val libraries: Int, val text: Int)

internal val Licences = listOf(
    Licence("apache", R.string.about_apache_title, R.string.about_apache_libraries, R.raw.license_apache_2_0),
    Licence("protobuf", R.string.about_bsd_title, R.string.about_bsd_libraries, R.raw.license_protobuf),
)

/** Position of each section in the screen's list: header, section buttons, Help, Privacy, About. */
internal fun helpSectionIndex(section: SettingsEntry): Int = when (section) {
    SettingsEntry.Privacy -> 3
    SettingsEntry.About -> 4
    else -> 0 // Help is the first section, shown below the header.
}
