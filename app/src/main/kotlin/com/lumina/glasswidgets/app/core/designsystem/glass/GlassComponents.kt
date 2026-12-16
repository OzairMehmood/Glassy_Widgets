package com.lumina.glasswidgets.app.core.designsystem.glass

import com.lumina.glasswidgets.app.core.ads.Ads
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.core.model.widget.WidgetSize

/** Components shared by the Home and Explore screens; neither feature imports the other. */

@Composable
internal fun categoryName(category: WidgetCategory): String = when (category) {
    WidgetCategory.CLOCK -> stringResource(R.string.home_category_clock)
    WidgetCategory.WEATHER -> stringResource(R.string.home_category_weather)
    WidgetCategory.BATTERY -> stringResource(R.string.home_category_battery)
    WidgetCategory.CALENDAR -> stringResource(R.string.home_category_calendar)
    WidgetCategory.MUSIC -> stringResource(R.string.home_category_music)
    WidgetCategory.PHOTO -> stringResource(R.string.home_category_photo)
    WidgetCategory.NOTES -> stringResource(R.string.home_category_notes)
    else -> category.name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }
}

internal fun materialLabel(m: GlassMaterial): Int = when (m) {
    GlassMaterial.LIQUID -> R.string.home_material_liquid
    GlassMaterial.FROSTED -> R.string.home_material_frosted
    GlassMaterial.SMOKED -> R.string.home_material_smoked
    GlassMaterial.CRYSTAL -> R.string.home_material_crystal
    GlassMaterial.HOLOGRAPHIC -> R.string.home_material_holographic
    GlassMaterial.LUXURY -> R.string.home_material_luxury
    GlassMaterial.NEON -> R.string.home_material_neon
    else -> R.string.home_material_crystal
}

/** "2 × 2" from the template's grid footprint. */
internal fun sizeLabel(size: WidgetSize): String = "${size.columns} × ${size.rows}"

/** Heart in the preview's corner: 48dp touch target around a 32dp scrim, pops on selection. */
@Composable
internal fun FavouriteButton(name: String, favourite: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val reduce = LocalReduceMotion.current
    val tint by animateColorAsState(
        if (favourite) GlassyPalette.SoftRose else Color.White,
        if (reduce) snap() else tween(160), label = "heartTint",
    )
    val pop = remember { Animatable(1f) }
    var previous by remember { mutableStateOf(favourite) }
    LaunchedEffect(favourite) {
        if (favourite && !previous && !reduce) {
            pop.animateTo(1.28f, tween(90))
            pop.animateTo(1f, spring(Spring.DampingRatioMediumBouncy))
        }
        previous = favourite
    }
    val label = stringResource(if (favourite) R.string.home_favourite_remove else R.string.home_favourite_add, name)
    Box(
        modifier.size(GlassySize.MinTouchTarget).pressable(onClick = onClick).semantics { contentDescription = label; selected = favourite },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier.size(32.dp).graphicsLayer { scaleX = pop.value; scaleY = pop.value }.clip(CircleShape).background(Color.Black.copy(alpha = 0.38f)),
            contentAlignment = Alignment.Center,
        ) { GlyphIcon(if (favourite) Glyph.HeartFilled else Glyph.Heart, tint, size = 18.dp) }
    }
}

/** The five primary destinations of the bottom navigation. */
internal enum class AppTab { Home, Explore, Create, Saved, Studio }

/** Shared bottom navigation. [selected] is highlighted; tapping it is the caller's "scroll to top". */
@Composable
internal fun AppBottomBar(selected: AppTab, onSelect: (AppTab) -> Unit, modifier: Modifier = Modifier) {
    val colors = homeColors()
    val line = colors.cardBorder
    // Tab switches never show an ad.
    fun go(tab: AppTab) = Ads.withoutAd { onSelect(tab) }
    Box(
        modifier.fillMaxWidth().background(colors.card).drawBehind { drawLine(line, Offset(0f, 0f), Offset(size.width, 0f), 1.dp.toPx()) },
    ) {
        Row(
            Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
                .fillMaxWidth().heightIn(min = 68.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavItem(Glyph.Home, R.string.home_nav_home, selected == AppTab.Home, Modifier.weight(1f)) { go(AppTab.Home) }
            NavItem(Glyph.Explore, R.string.home_nav_explore, selected == AppTab.Explore, Modifier.weight(1f)) { go(AppTab.Explore) }
            NavItem(Glyph.Plus, R.string.home_nav_create, false, Modifier.weight(1f), primary = true) { go(AppTab.Create) }
            NavItem(Glyph.Saved, R.string.home_nav_saved, selected == AppTab.Saved, Modifier.weight(1f)) { go(AppTab.Saved) }
            NavItem(Glyph.Studio, R.string.home_nav_studio, false, Modifier.weight(1f)) { go(AppTab.Studio) }
        }
    }
}

@Composable
private fun NavItem(
    glyph: Glyph,
    label: Int,
    selected: Boolean,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = homeColors()
    val reduce = LocalReduceMotion.current
    val tint by animateColorAsState(
        if (selected) colors.accent else colors.textSecondary,
        if (reduce) snap() else tween(200), label = "navTint",
    )
    Column(
        modifier.heightIn(min = 64.dp).pressable(role = Role.Tab, onClick = onClick).semantics { this.selected = selected }.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            if (primary) {
                Box(
                    Modifier.size(40.dp).clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(GlassyPalette.AuroraBlue, GlassyPalette.AuroraBlue.copy(alpha = 0.85f)))),
                    contentAlignment = Alignment.Center,
                ) { GlyphIcon(glyph, GlassyPalette.Background, size = 24.dp) }
            } else {
                GlyphIcon(glyph, tint, size = 24.dp)
            }
        }
        Text(
            stringResource(label),
            color = if (primary) colors.textPrimary else tint,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            maxLines = 1,
        )
    }
}
