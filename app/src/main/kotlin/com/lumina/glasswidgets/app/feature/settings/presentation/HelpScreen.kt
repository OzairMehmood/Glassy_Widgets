package com.lumina.glasswidgets.app.feature.settings.presentation

import com.lumina.glasswidgets.app.core.ads.BottomBanner
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import android.content.pm.ApplicationInfo
import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.pm.PackageInfoCompat
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.brand.GlassyBrandLogo
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.feature.settings.navigation.SettingsEntry
import kotlinx.coroutines.launch

/** What the installed package says about itself. */
internal data class BuildDetails(val version: String, val code: Long, val debug: Boolean, val targetSdk: Int, val minAndroid: String)

@Composable
internal fun HelpRoute(section: SettingsEntry, reduceMotion: Boolean, onBack: () -> Unit, onLink: (HelpLink) -> Unit) {
    val context = LocalContext.current
    val build = remember(context) {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        val app = context.applicationInfo
        BuildDetails(
            version = info.versionName.orEmpty(),
            code = PackageInfoCompat.getLongVersionCode(info),
            debug = app.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0,
            targetSdk = app.targetSdkVersion,
            // minSdk 26 is Android 8.0.
            minAndroid = if (app.minSdkVersion == Build.VERSION_CODES.O) "8.0" else "API ${app.minSdkVersion}",
        )
    }
    HelpScreen(section, build, reduceMotion, onBack, onLink)
}

/** Stateless Help, Privacy and About screen (Screen 33). */
@Composable
internal fun HelpScreen(
    section: SettingsEntry,
    build: BuildDetails,
    reduceMotion: Boolean,
    onBack: () -> Unit,
    onLink: (HelpLink) -> Unit,
) {
    val list = rememberLazyListState(helpSectionIndex(section))
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val uri = LocalUriHandler.current
    val resources = LocalResources.current
    fun jumpTo(target: SettingsEntry) {
        val index = if (target == SettingsEntry.Help) 2 else helpSectionIndex(target)
        scope.launch { if (reduceMotion) list.scrollToItem(index) else list.animateScrollToItem(index) }
    }
    fun open(link: ExternalLink) {
        if (!openExternal(link, uri::openUri)) {
            val message = resources.getString(R.string.about_link_failed, link.url)
            scope.launch { snackbar.showSnackbar(message) }
        }
    }

    CompositionLocalProvider(LocalReduceMotion provides reduceMotion) {
        Scaffold(containerColor = MaterialTheme.colorScheme.background, snackbarHost = { SnackbarHost(snackbar) }, bottomBar = { BottomBanner(AdsConfig.HELP_BANNER) }) { inner ->
            Box(Modifier.padding(inner).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                LazyColumn(
                    Modifier.widthIn(max = 640.dp).fillMaxSize(),
                    state = list,
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                ) {
                    item { Header(onBack, R.string.help_eyebrow, R.string.help_title, R.string.help_subtitle) }
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Jump(R.string.help_section_help) { jumpTo(SettingsEntry.Help) }
                            Jump(R.string.help_section_privacy) { jumpTo(SettingsEntry.Privacy) }
                            Jump(R.string.help_section_about) { jumpTo(SettingsEntry.About) }
                        }
                    }
                    item { Help(onLink) }
                    item { Privacy(onLink) }
                    item { About(build, ::open) }
                    item { AdNative(AdsConfig.HELP_NATIVE) }
                }
            }
        }
    }
}

@Composable
private fun Jump(label: Int, onClick: () -> Unit) =
    OutlinedButton(onClick, Modifier.heightIn(min = GlassySize.MinTouchTarget)) { Text(stringResource(label)) }

@Composable
private fun Section(title: Int, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            stringResource(title), Modifier.semantics { heading() },
            color = homeColors().textPrimary, fontSize = 20.sp, fontWeight = FontWeight.SemiBold,
        )
        content()
    }
}

@Composable
private fun Links(links: Array<out HelpLink>, onLink: (HelpLink) -> Unit) {
    links.forEach { link -> Secondary(stringResource(link.label)) { onLink(link) } }
}

/** A title that shows or hides what is under it; the state is spoken, not only drawn. */
@Composable
private fun Expandable(key: String, title: String, content: @Composable () -> Unit) {
    var open by rememberSaveable(key) { mutableStateOf(false) }
    val state = stringResource(if (open) R.string.help_expanded else R.string.help_collapsed)
    Panel(null) {
        Text(
            (if (open) "− " else "+ ") + title,
            Modifier.fillMaxWidth().heightIn(min = GlassySize.MinTouchTarget).pressable { open = !open }
                .semantics { stateDescription = state }.padding(vertical = 12.dp),
            color = homeColors().textPrimary, fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium,
        )
        if (open) content()
    }
}

@Composable
private fun Help(onLink: (HelpLink) -> Unit) = Section(R.string.help_section_help) {
    Faqs.forEach { faq ->
        Expandable(faq.id, stringResource(faq.question)) {
            Body(stringResource(faq.answer))
            Links(faq.links, onLink)
        }
    }
}

@Composable
private fun Privacy(onLink: (HelpLink) -> Unit) = Section(R.string.help_section_privacy) {
    PrivacyTopics.forEach { topic ->
        Panel(stringResource(topic.title)) {
            Body(stringResource(topic.body))
            Links(topic.links, onLink)
        }
    }
}

@Composable
private fun About(build: BuildDetails, onOpen: (ExternalLink) -> Unit) = Section(R.string.help_section_about) {
    val resources = LocalResources.current
    Panel(null) {
        GlassyBrandLogo(size = 56.dp)
        Status(stringResource(R.string.app_name))
        Body(stringResource(R.string.splash_tagline))
        Body(stringResource(R.string.about_version, build.version, build.code.toString()))
        Body(stringResource(if (build.debug) R.string.about_build_debug else R.string.about_build_release, build.minAndroid, build.targetSdk))
        Body(stringResource(R.string.about_no_contact))
    }
    Panel(stringResource(R.string.about_credits)) {
        Body(stringResource(R.string.about_credits_body))
        ExternalLink.entries.forEach { link -> Secondary(stringResource(link.label)) { onOpen(link) } }
    }
    Panel(stringResource(R.string.about_licences)) { Body(stringResource(R.string.about_licences_body)) }
    Licences.forEach { licence ->
        Expandable(licence.id, stringResource(licence.title)) {
            Body(stringResource(licence.libraries))
            val text = remember(licence.id) { resources.openRawResource(licence.text).bufferedReader().use { it.readText() } }
            Body(text)
        }
    }
}
