package com.lumina.glasswidgets.app.feature.mystudio.presentation

import android.content.res.Configuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.InstalledSummary
import com.lumina.glasswidgets.app.domain.design.reconcileInstalled

// Local samples built from domain defaults: composables must not reach into `data`.
internal val clock = DesignDefaults.blank(DesignKind.DIGITAL_CLOCK, DesignSize.W4H2, 3_000, "p1").copy(name = "Aurora desk clock")
internal val battery = DesignDefaults.blank(DesignKind.BATTERY, DesignSize.W2H2, 2_000, "p2").copy(name = "Mint battery")
private val calendar = DesignDefaults.blank(DesignKind.CALENDAR, DesignSize.W4H2, 1_000, "p3").copy(name = "Frost calendar")
private val notes = DesignDefaults.blank(DesignKind.NOTES, DesignSize.W2H2, 500, "p4").copy(name = "Weekend notes")
internal val sampleDesigns = listOf(clock, battery, calendar, notes)
internal val sampleDrafts = listOf(
    DesignDefaults.blank(DesignKind.ANALOG_CLOCK, DesignSize.W2H2, 4_000, "d1").copy(name = "Midnight dial"),
    battery.copy(updatedAt = 3_500),
)
internal val sampleInstalled = reconcileInstalled(mapOf(11 to "p1", 12 to "p1", 13 to "p2"), setOf(11, 12, 13), sampleDesigns)

internal fun populated() = MyStudioUiState(loading = false, designs = sampleDesigns, drafts = sampleDrafts, installed = sampleInstalled, boundCounts = mapOf("p1" to 2, "p2" to 1))
internal fun empty() = MyStudioUiState(loading = false, installed = InstalledSummary(emptyList()))

@Composable
private fun Shown(state: MyStudioUiState, dark: Boolean = true) {
    GlassyTheme(darkTheme = dark) {
        MyStudioScreen(
            state, {}, reduceMotion = true, snackbarHostState = remember { SnackbarHostState() },
            links = MyStudioLinks({}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}),
        )
    }
}

@Preview(name = "Populated", widthDp = 393, heightDp = 852) @Composable private fun Populated() = Shown(populated())
@Preview(name = "Empty", widthDp = 393, heightDp = 852) @Composable private fun Empty() = Shown(empty())
@Preview(name = "Compact 320x568", widthDp = 320, heightDp = 568) @Composable private fun Compact() = Shown(populated())
@Preview(name = "Standard 360x800", widthDp = 360, heightDp = 800) @Composable private fun Standard() = Shown(populated())
@Preview(name = "Large 430x932", widthDp = 430, heightDp = 932) @Composable private fun Large() = Shown(populated())
@Preview(name = "Tablet", widthDp = 1280, heightDp = 800) @Composable private fun Tablet() = Shown(populated())
@Preview(name = "Landscape", widthDp = 852, heightDp = 393) @Composable private fun Landscape() = Shown(populated())
@Preview(name = "Light", widthDp = 393, heightDp = 852, uiMode = Configuration.UI_MODE_NIGHT_NO) @Composable private fun Light() = Shown(populated(), dark = false)
@Preview(name = "Font scale 2.0", widthDp = 393, heightDp = 852, fontScale = 2f) @Composable private fun BigText() = Shown(populated())
@Preview(name = "Installed unavailable", widthDp = 393, heightDp = 852) @Composable private fun Unavailable() = Shown(populated().copy(installed = null))
@Preview(name = "Load failed", widthDp = 393, heightDp = 852) @Composable private fun LoadFailedPreview() = Shown(MyStudioUiState(loading = false, loadFailed = true))
@Preview(name = "Delete linked design", widthDp = 393, heightDp = 852) @Composable private fun DeleteDialog() =
    Shown(populated().copy(dialog = StudioDialog.DeleteDesign("p1", clock.name, 2)))
