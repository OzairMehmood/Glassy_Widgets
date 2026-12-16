package com.lumina.glasswidgets.app.core.ads

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.art.MaterialSwatch
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial

private val Premium = setOf(GlassMaterial.HOLOGRAPHIC, GlassMaterial.NEON, GlassMaterial.LUXURY)

// shortcut: unlocks last until the app process ends; store them if users should keep them.
private var unlocked by mutableStateOf(emptySet<GlassMaterial>())

/** True while using [material] still needs a rewarded ad. */
@Composable
private fun isLocked(material: GlassMaterial): Boolean {
    val config by Ads.config.collectAsStateWithLifecycle()
    return material in Premium && material !in unlocked && AdsConfig.isOn(config, AdsConfig.MATERIAL_REWARDED)
}

/** The "AD" badge on anything premium; draws nothing once it is free or unlocked. */
@Composable
internal fun AdTag(material: GlassMaterial, modifier: Modifier = Modifier) {
    if (!isLocked(material)) return
    val description = stringResource(R.string.ad_tag_cd)
    Text(
        stringResource(R.string.ad_tag),
        modifier
            .clip(RoundedCornerShape(8.dp))
            .background(GlassyPalette.PremiumGold)
            .padding(horizontal = 7.dp, vertical = 2.dp)
            .semantics { contentDescription = description },
        color = GlassyPalette.Background,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
    )
}

/** Returns `use(material, action)`: runs the action at once, or after a rewarded ad the user agrees to. */
@Composable
fun rememberMaterialGate(): (GlassMaterial, () -> Unit) -> Unit {
    val activity = LocalActivity.current
    val config by Ads.config.collectAsStateWithLifecycle()
    var asking by remember { mutableStateOf<Pair<GlassMaterial, () -> Unit>?>(null) }
    asking?.let { (material, action) ->
        // Fetch while the user reads, so "Watch" usually plays at once.
        LaunchedEffect(material) { activity?.let(Ads::preloadRewarded) }
        UnlockDialog(
            material,
            onWatch = {
                asking = null
                Ads.showRewarded(activity) {
                    unlocked = unlocked + material
                    action()
                }
            },
            onDismiss = { asking = null },
        )
    }
    return { material, action ->
        val free = material !in Premium || material in unlocked || !AdsConfig.isOn(config, AdsConfig.MATERIAL_REWARDED)
        if (free) action() else asking = material to action
    }
}

@Composable
private fun UnlockDialog(material: GlassMaterial, onWatch: () -> Unit, onDismiss: () -> Unit) {
    val colors = homeColors()
    val gold = GlassyPalette.PremiumGold
    val shape = RoundedCornerShape(28.dp)
    Dialog(onDismissRequest = onDismiss) {
        Column(
            Modifier.widthIn(max = 360.dp).fillMaxWidth().clip(shape)
                .background(MaterialTheme.colorScheme.background)
                .background(Brush.verticalGradient(listOf(gold.copy(alpha = 0.22f), Color.Transparent)))
                .border(1.dp, gold.copy(alpha = 0.55f), shape)
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MaterialSwatch(material, Modifier.size(104.dp).clip(RoundedCornerShape(24.dp)))
            Text(
                stringResource(R.string.ad_unlock_title, stringResource(materialLabel(material))),
                Modifier.semantics { heading() },
                color = colors.textPrimary, fontSize = 22.sp, lineHeight = 28.sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
            )
            Text(
                stringResource(R.string.ad_unlock_body),
                color = colors.textSecondary, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center,
            )
            Box(
                Modifier.padding(top = 6.dp).fillMaxWidth().heightIn(min = 52.dp).clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(gold, GlassyPalette.IceMint)))
                    .pressable(onClick = onWatch).semantics(mergeDescendants = true) { role = Role.Button },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "▶  " + stringResource(R.string.ad_unlock_watch),
                    color = GlassyPalette.Background, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                )
            }
            Box(Modifier.fillMaxWidth().heightIn(min = 48.dp).pressable(onClick = onDismiss), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.ad_unlock_cancel), color = colors.textSecondary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
