package com.lumina.glasswidgets.app.feature.create.presentation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.glass.AppTab
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.EditHistory
import com.lumina.glasswidgets.app.domain.design.GlassPresets
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioEditor
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioUiState

private val sample = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W2H2, 0L, "p1")
private val crystal = sample.copy(id = "p2", name = "Crystal", glass = GlassPresets.of(GlassMaterial.CRYSTAL))

private val nav = object : CreateNavigator {
    override fun openTab(tab: AppTab) = Unit
    override fun push(key: androidx.navigation3.runtime.NavKey) = Unit
    override fun back() = Unit
    override fun replaceTop(key: androidx.navigation3.runtime.NavKey) = Unit
    override fun finish() = Unit
    override fun finishThen(key: androidx.navigation3.runtime.NavKey) = Unit
}

@Composable
private fun Themed(dark: Boolean = true, content: @Composable () -> Unit) = GlassyTheme(darkTheme = dark, content = content)

@Composable
private fun DashboardPreview() = Themed {
    CreateDashboardScreen(
        DashboardUiState(false, listOf(sample), listOf(crystal), mapOf("p2" to 2)), false,
        onStart = {}, onOpen = {}, onDelete = {}, onDiscard = {}, onTab = {},
    )
}

@Composable
private fun StudioPreview(dark: Boolean = true) = Themed(dark) {
    com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold("Glass Studio", false, onBack = {}, banner = null) { inner ->
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(inner)) {
            StudioEditor(StudioUiState(false, false, EditHistory(crystal), null), { _, _ -> }, {}, {}, {})
        }
    }
}

@Composable
private fun InstallPreview(phase: InstallPhase) = Themed {
    com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold("Add to home screen", false, onBack = {}, banner = null) { inner ->
        androidx.compose.foundation.layout.Box(androidx.compose.ui.Modifier.padding(inner)) {
            InstallContent(InstallUiState(false, crystal, true, 1, phase), crystal, {}, {}, {}, {}, {})
        }
    }
}

private const val COMPACT = "spec:width=320dp,height=568dp"
private const val STANDARD = "spec:width=360dp,height=800dp"
private const val TABLET = "spec:width=900dp,height=1280dp"
private const val LANDSCAPE = "spec:width=800dp,height=360dp"

@Preview(name = "Dashboard compact", device = COMPACT) @Composable private fun P1() = DashboardPreview()
@Preview(name = "Dashboard 360", device = STANDARD) @Composable private fun P2() = DashboardPreview()
@Preview(name = "Dashboard font 2.0", device = COMPACT, fontScale = 2f) @Composable private fun P3() = DashboardPreview()
@Preview(name = "Studio compact", device = COMPACT) @Composable private fun P4() = StudioPreview()
@Preview(name = "Studio 360", device = STANDARD) @Composable private fun P5() = StudioPreview()
@Preview(name = "Studio tablet", device = TABLET) @Composable private fun P6() = StudioPreview()
@Preview(name = "Studio landscape", device = LANDSCAPE) @Composable private fun P7() = StudioPreview()
@Preview(name = "Studio font 2.0", device = COMPACT, fontScale = 2f) @Composable private fun P8() = StudioPreview()
@Preview(name = "Studio light", device = STANDARD) @Composable private fun P9() = StudioPreview(dark = false)
@Preview(name = "Install ready", device = STANDARD) @Composable private fun P10() = InstallPreview(InstallPhase.Ready)
@Preview(name = "Install waiting", device = STANDARD) @Composable private fun P11() = InstallPreview(InstallPhase.Waiting)
@Preview(name = "Install confirmed", device = STANDARD) @Composable private fun P12() = InstallPreview(InstallPhase.Confirmed(1))
@Preview(name = "Install unsupported", device = COMPACT) @Composable private fun P13() = InstallPreview(InstallPhase.Unsupported)
