package com.lumina.glasswidgets.app.feature.settings

import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry
import com.lumina.glasswidgets.app.feature.settings.presentation.ExternalLink
import com.lumina.glasswidgets.app.feature.settings.presentation.Faqs
import com.lumina.glasswidgets.app.feature.settings.presentation.HelpLink
import com.lumina.glasswidgets.app.feature.settings.presentation.PrivacyTopics
import com.lumina.glasswidgets.app.feature.settings.presentation.helpSectionIndex
import com.lumina.glasswidgets.app.feature.settings.presentation.openExternal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class HelpTest {

    // Unit tests run with the module directory as the working directory.
    private fun source(path: String) = File("src/main/$path").readText()
    private val strings = source("res/values/strings_help.xml")

    @Test fun `every help topic is answered once`() {
        assertEquals(
            listOf("add", "customize", "resize", "remove", "manual", "weather", "music", "fusion", "battery", "backup"),
            Faqs.map { it.id },
        )
        assertEquals(Faqs.size, Faqs.map { it.answer }.distinct().size)
    }

    @Test fun `help reaches all four screens`() {
        assertEquals(HelpLink.entries.toSet(), Faqs.flatMap { it.links.toList() }.toSet())
        assertEquals(
            listOf(SettingsEntry.Performance, SettingsEntry.Permissions, null, SettingsEntry.Backup),
            HelpLink.entries.map { it.entry },
        )
    }

    @Test fun `each settings row opens its own section`() {
        assertEquals(listOf(0, 3, 4), listOf(SettingsEntry.Help, SettingsEntry.Privacy, SettingsEntry.About).map(::helpSectionIndex))
    }

    @Test fun `privacy text states the facts`() {
        assertEquals(8, PrivacyTopics.size)
        listOf("Open-Meteo", "about 1 km", "IP address", "notification access", "not encrypted or signed", "not a published privacy policy", "AdMob", "Crashlytics", "advertising ID")
            .forEach { assertTrue(it, strings.contains(it)) }
    }

    /** Fails when a permission or an outside host appears, so the privacy text is reviewed with it. */
    @Test fun `privacy text still covers the permissions and hosts in the source`() {
        val permissions = Regex("uses-permission android:name=\"android\\.permission\\.(\\w+)\"")
            .findAll(source("AndroidManifest.xml")).map { it.groupValues[1] }.toSet()
        assertEquals(setOf("INTERNET", "ACCESS_NETWORK_STATE", "ACCESS_COARSE_LOCATION"), permissions)

        val requests = File("src/main/kotlin/com/lumina/glasswidgets/app/data").walk().filter { it.isFile }
            .flatMap { Regex("https://([a-z.\\-]+)").findAll(it.readText()).map { m -> m.groupValues[1] } }.toSet()
        assertEquals(setOf("open-meteo.com", "api.open-meteo.com", "geocoding-api.open-meteo.com"), requests)
    }

    @Test fun `privacy text matches the backup rules`() {
        val cloud = source("res/xml/data_extraction_rules.xml").substringAfter("<cloud-backup>").substringBefore("</cloud-backup>")
        assertTrue(cloud.contains("glassy_designs/") && cloud.contains("photos/"))
        assertTrue(strings.contains("cloud backup leaves out designs, drafts and photos"))
    }

    @Test fun `links are secure and a missing browser is reported`() {
        assertTrue(ExternalLink.entries.all { it.url.startsWith("https://") })
        var opened = ""
        assertTrue(openExternal(ExternalLink.Weather) { opened = it })
        assertEquals("https://open-meteo.com/", opened)
        assertFalse(openExternal(ExternalLink.Weather) { throw IllegalArgumentException("no handler") })
    }
}
