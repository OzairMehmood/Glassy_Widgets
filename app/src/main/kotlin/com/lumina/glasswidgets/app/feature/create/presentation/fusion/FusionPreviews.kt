package com.lumina.glasswidgets.app.feature.create.presentation.fusion

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.core.designsystem.theme.GlassyTheme
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.FusionLayout
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.fusion
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.FusionRules
import com.lumina.glasswidgets.app.feature.create.presentation.studio.StudioHost
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview

private fun design(layout: FusionLayout, size: DesignSize, vararg kinds: DesignKind): WidgetDesign {
    val d = FusionRules.compose(DesignDefaults.blank(DesignKind.FUSION, size, 0L, "p"), *kinds)
    return d.with(d.fusion.copy(layout = layout, dividers = true))
}

private val Four = arrayOf(DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER, DesignKind.BATTERY, DesignKind.CALENDAR)

@Composable
private fun Studio(d: WidgetDesign, dark: Boolean = true) = GlassyTheme(darkTheme = dark, amoled = false) {
    Surface {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
            FitWidgetPreview(d, Modifier.fillMaxWidth().height(200.dp))
            FusionSection(d, { _, _ -> }, {}, StudioHost.None)
        }
    }
}

@Preview(name = "Split", widthDp = 360, heightDp = 800) @Composable private fun Split() = Studio(design(FusionLayout.SPLIT, DesignSize.W4H2, DesignKind.DIGITAL_CLOCK, DesignKind.WEATHER))
@Preview(name = "Stack", widthDp = 360, heightDp = 800) @Composable private fun Stack() = Studio(design(FusionLayout.STACK, DesignSize.W4H4, DesignKind.ANALOG_CLOCK, DesignKind.MUSIC, DesignKind.COUNTDOWN))
@Preview(name = "Grid", widthDp = 393, heightDp = 852) @Composable private fun Grid() = Studio(design(FusionLayout.GRID, DesignSize.W4H4, *Four))
@Preview(name = "Focus", widthDp = 430, heightDp = 932) @Composable private fun Focus() = Studio(design(FusionLayout.FOCUS, DesignSize.W4H2, DesignKind.CALENDAR, DesignKind.BATTERY, DesignKind.DIGITAL_CLOCK))
@Preview(name = "Compact phone", widthDp = 320, heightDp = 568) @Composable private fun Compact() = Studio(design(FusionLayout.STACK, DesignSize.W2H2, DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY))
@Preview(name = "Tablet", widthDp = 800, heightDp = 1280) @Composable private fun Tablet() = Studio(design(FusionLayout.GRID, DesignSize.W4H4, *Four))
@Preview(name = "Light", widthDp = 393, heightDp = 852) @Composable private fun Light() = Studio(design(FusionLayout.SPLIT, DesignSize.W4H1, DesignKind.DIGITAL_CLOCK, DesignKind.BATTERY), dark = false)
@Preview(name = "Font 2.0", widthDp = 360, heightDp = 800, fontScale = 2f) @Composable private fun LargeFont() = Studio(design(FusionLayout.SPLIT, DesignSize.W4H2, DesignKind.NOTES, DesignKind.CALENDAR))
@Preview(name = "Too many for layout", widthDp = 393, heightDp = 852) @Composable private fun Invalid() = Studio(design(FusionLayout.SPLIT, DesignSize.W4H4, *Four))
@Preview(name = "Missing data", widthDp = 393, heightDp = 852) @Composable private fun Missing() = Studio(design(FusionLayout.GRID, DesignSize.W4H4, DesignKind.PHOTO, DesignKind.APP_SHORTCUTS, DesignKind.NOTES, DesignKind.COUNTDOWN))
