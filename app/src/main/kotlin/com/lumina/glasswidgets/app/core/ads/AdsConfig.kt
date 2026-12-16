package com.lumina.glasswidgets.app.core.ads

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** The Remote Config value `ads_config_json`: one flat JSON with every on/off switch and unit ID. */
object AdsConfig {
    const val REMOTE_KEY = "ads_config_json"

    const val ALL = "all_ads"
    const val APP_OPEN = "app_open_ad"
    const val SPLASH_INTER = "splash_inter"
    const val ONBOARDING_INTER = "onboarding_inter"
    const val HOME_NATIVE = "home_native"
    const val HOME_ITEM_INTER = "home_item_inter"
    const val EXPLORE_NATIVE = "explore_native"
    const val EXPLORE_ITEM_INTER = "explore_item_inter"
    const val CATEGORY_BANNER = "category_banner"
    const val CATEGORY_NATIVE = "category_native"
    const val CATEGORY_ITEM_INTER = "category_item_inter"
    const val SAVED_ITEM_INTER = "saved_item_inter"
    const val SETTINGS_BANNER = "settings_banner"
    const val SETTINGS_NATIVE = "settings_native"
    const val MATERIAL_REWARDED = "material_rewarded"
    const val SAVE_INTER = "save_inter"
    const val INSTALL_DONE_INTER = "install_done_inter"
    /** One banner and one native switch for each remaining screen. */
    const val CREATE_NATIVE = "create_native"
    const val CREATE_CATEGORY_BANNER = "create_category_banner"
    const val CREATE_CATEGORY_NATIVE = "create_category_native"
    const val SIZE_BANNER = "size_banner"
    const val SIZE_NATIVE = "size_native"
    const val START_BANNER = "start_banner"
    const val START_NATIVE = "start_native"
    const val CONFIG_BANNER = "config_banner"
    const val GLASS_STUDIO_BANNER = "glass_studio_banner"
    const val SIMULATOR_BANNER = "simulator_banner"
    const val SAVE_BANNER = "save_banner"
    const val INSTALL_BANNER = "install_banner"
    const val INSTALL_NATIVE = "install_native"
    const val DETAILS_BANNER = "details_banner"
    const val DETAILS_NATIVE = "details_native"
    const val ALL_CATEGORIES_BANNER = "all_categories_banner"
    const val ALL_CATEGORIES_NATIVE = "all_categories_native"
    const val SAVED_NATIVE = "saved_native"
    const val STUDIO_NATIVE = "studio_native"
    const val INSTALLED_BANNER = "installed_banner"
    const val INSTALLED_NATIVE = "installed_native"
    const val LIBRARY_BANNER = "library_banner"
    const val LIBRARY_NATIVE = "library_native"
    const val APPEARANCE_BANNER = "appearance_banner"
    const val APPEARANCE_NATIVE = "appearance_native"
    const val BACKUP_BANNER = "backup_banner"
    const val BACKUP_NATIVE = "backup_native"
    const val HELP_BANNER = "help_banner"
    const val HELP_NATIVE = "help_native"
    const val PERMISSIONS_BANNER = "permissions_banner"
    const val PERMISSIONS_NATIVE = "permissions_native"
    const val WIDGET_CONFIG_BANNER = "widget_config_banner"
    const val ONBOARDING_NATIVE = "onboarding_native"
    /** Every third navigation click. */
    const val CLICK_INTER = "click_inter"
    /** Every "Apply" and "Add to home screen" press. */
    const val APPLY_INTER = "apply_inter"

    // Google's public test units, used whenever Remote Config gives no ID.
    const val TEST_BANNER = "ca-app-pub-3940256099942544/6300978111"
    const val TEST_INTER = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_NATIVE = "ca-app-pub-3940256099942544/2247696110"
    const val TEST_APP_OPEN = "ca-app-pub-3940256099942544/9257395921"
    const val TEST_REWARDED = "ca-app-pub-3940256099942544/5224354917"

    fun parse(raw: String): JsonObject? = runCatching { Json.parseToJsonElement(raw) as JsonObject }.getOrNull()

    /** A missing switch is on; `0` or `false` turns it off. `all_ads` off wins over everything. */
    fun isOn(config: JsonObject, key: String): Boolean = flag(config, ALL) && flag(config, key)

    fun bannerId(config: JsonObject) = id(config, "admob_banner_id", TEST_BANNER)
    fun interId(config: JsonObject) = id(config, "admob_inter_id", TEST_INTER)
    fun nativeId(config: JsonObject) = id(config, "admob_native_id", TEST_NATIVE)
    fun appOpenId(config: JsonObject) = id(config, "admob_app_open_id", TEST_APP_OPEN)
    fun rewardedId(config: JsonObject) = id(config, "admob_rewarded_id", TEST_REWARDED)

    private fun flag(config: JsonObject, key: String): Boolean {
        val value = (config[key] as? JsonPrimitive)?.content?.trim() ?: return true
        return value != "0" && !value.equals("false", ignoreCase = true)
    }

    private fun id(config: JsonObject, key: String, test: String): String =
        (config[key] as? JsonPrimitive)?.takeIf { it.isString }?.content?.trim()?.takeIf { it.isNotEmpty() } ?: test
}
