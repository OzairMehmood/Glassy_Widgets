package com.lumina.glasswidgets.app.core

import java.io.File
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdsConfigTest {
    @Test
    fun `switches default on and the master switch wins`() {
        val config = AdsConfig.parse("""{"category_banner":0,"home_native":false,"settings_banner":"0"}""")!!
        assertFalse(AdsConfig.isOn(config, AdsConfig.CATEGORY_BANNER))
        assertFalse(AdsConfig.isOn(config, AdsConfig.HOME_NATIVE))
        assertFalse(AdsConfig.isOn(config, AdsConfig.SETTINGS_BANNER))
        assertTrue(AdsConfig.isOn(config, AdsConfig.APP_OPEN))
        assertFalse(AdsConfig.isOn(AdsConfig.parse("""{"all_ads":0,"app_open_ad":1}""")!!, AdsConfig.APP_OPEN))
    }

    @Test
    fun `the sample json lists every switch and unit id`() {
        val sample = AdsConfig.parse(File("../docs/ads_config.json").readText())!!.keys
        val switches = AdsConfig::class.java.declaredFields
            .filter { it.type == String::class.java && it.name != "REMOTE_KEY" && !it.name.startsWith("TEST_") }
            .map { it.apply { isAccessible = true }.get(null) as String }
        val ids = listOf("banner", "native", "inter", "app_open", "rewarded").map { "admob_${it}_id" }
        assertEquals((switches + ids).toSet(), sample)
    }

    @Test
    fun `a missing or blank unit id falls back to the test id`() {
        val config = AdsConfig.parse("""{"admob_banner_id":"ca-app-pub-1/2","admob_inter_id":" "}""")!!
        assertEquals("ca-app-pub-1/2", AdsConfig.bannerId(config))
        assertEquals(AdsConfig.TEST_INTER, AdsConfig.interId(config))
        assertEquals(AdsConfig.TEST_NATIVE, AdsConfig.nativeId(config))
        assertEquals(AdsConfig.TEST_REWARDED, AdsConfig.rewardedId(config))
        assertNull(AdsConfig.parse("not json"))
    }
}
