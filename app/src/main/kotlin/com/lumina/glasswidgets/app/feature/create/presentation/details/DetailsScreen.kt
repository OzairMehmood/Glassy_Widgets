package com.lumina.glasswidgets.app.feature.create.presentation.details

import com.lumina.glasswidgets.app.core.ads.AdTag
import com.lumina.glasswidgets.app.core.ads.rememberMaterialGate
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.FavouriteButton
import com.lumina.glasswidgets.app.core.designsystem.glass.LocalReduceMotion
import com.lumina.glasswidgets.app.core.designsystem.glass.art.TemplatePreview
import com.lumina.glasswidgets.app.core.designsystem.glass.categoryName
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassyPalette
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySize
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySpacing
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.domain.catalog.Availability
import com.lumina.glasswidgets.app.domain.catalog.QuickTint
import com.lumina.glasswidgets.app.domain.catalog.TemplateBlueprints
import com.lumina.glasswidgets.app.feature.create.presentation.SizeDiagram
import com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold
import com.lumina.glasswidgets.app.feature.create.presentation.components.PrimaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SecondaryButton
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview

/** What the user can do on the screen; one place so the stateless screen and its previews stay in sync. */
internal class DetailsActions(
    val onBack: () -> Unit = {},
    val onFavourite: () -> Unit = {},
    val onSize: (DesignSize) -> Unit = {},
    val onTint: (QuickTint) -> Unit = {},
    val onResetTint: () -> Unit = {},
    val onSimulate: () -> Unit = {},
    val onCustomize: () -> Unit = {},
    val onAdd: () -> Unit = {},
    val onRelated: (CatalogTemplate) -> Unit = {},
)

private val WideBreakpoint = 720.dp
private val PagePad = 20.dp

/** Screen 19. Stateless: state in, [DetailsActions] out. */
@Composable
internal fun DetailsScreen(
    state: DetailsUiState,
    reduceMotion: Boolean,
    actions: DetailsActions,
    modifier: Modifier = Modifier,
    snackbar: SnackbarHostState? = null,
) {
    val colors = homeColors()
    val t = state.template
    CreateScaffold(
        stringResource(R.string.details_title), reduceMotion, modifier, onBack = actions.onBack,
        trailing = { if (t != null) FavouriteButton(t.name, state.favourite, actions.onFavourite) },
        bottomBar = t?.let { { ActionBar(state, actions) } },
        snackbar = snackbar,
        banner = AdsConfig.DETAILS_BANNER,
    ) { inner ->
        when {
            state.loading -> Unit
            t == null -> Column(Modifier.padding(inner).fillMaxSize().padding(PagePad), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.details_not_found), color = colors.textSecondary, fontSize = 16.sp)
                SecondaryButton(stringResource(R.string.details_not_found_back), actions.onBack, Modifier.padding(top = GlassySpacing.Medium))
            }
            else -> BoxWithConstraints(Modifier.padding(inner).fillMaxSize()) {
                if (maxWidth >= WideBreakpoint) {
                    Row(Modifier.fillMaxSize().padding(horizontal = PagePad), horizontalArrangement = Arrangement.spacedBy(GlassySpacing.Large)) {
                        LazyColumn(Modifier.weight(1f).fillMaxSize(), contentPadding = PaddingValues(vertical = GlassySpacing.Small)) { item { Stage(state, t, actions) } }
                        LazyColumn(Modifier.weight(1f).fillMaxSize(), contentPadding = PaddingValues(vertical = GlassySpacing.Small), verticalArrangement = Arrangement.spacedBy(SectionGap)) {
                            sections(state, t, actions)
                        }
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize().padding(horizontal = PagePad), contentPadding = PaddingValues(vertical = GlassySpacing.Small), verticalArrangement = Arrangement.spacedBy(SectionGap)) {
                        item(key = "stage") { Stage(state, t, actions) }
                        sections(state, t, actions)
                    }
                }
            }
        }
    }
}

private val SectionGap = 24.dp

private fun LazyListScope.sections(state: DetailsUiState, t: CatalogTemplate, actions: DetailsActions) {
    item(key = "info") { Info(state, t) }
    if (state.sizes.isNotEmpty()) item(key = "sizes") { Sizes(state, actions) }
    val features = featuresOf(state.design?.kind)
    if (features.isNotEmpty()) item(key = "features") { Features(features) }
    item(key = "ad") { AdNative(AdsConfig.DETAILS_NATIVE) }
    if (state.tintable && state.availability == Availability.Available) item(key = "tint") { Tints(state, actions) }
    if (state.related.isNotEmpty()) item(key = "related") { Related(state.related, actions.onRelated) }
}

@Composable
private fun Heading(text: String) {
    Text(text, Modifier.semantics { heading() }, color = homeColors().textPrimary, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
}

/** Large preview of the temporary configuration, or a labelled sample for templates without a renderer. */
@Composable
private fun Stage(state: DetailsUiState, t: CatalogTemplate, actions: DetailsActions) {
    val reduce = LocalReduceMotion.current
    val enter = remember { Animatable(if (reduce) 1f else 0f) }
    LaunchedEffect(Unit) { if (enter.value < 1f) enter.animateTo(1f, tween(320)) }
    val design = state.design
    val cd = stringResource(R.string.details_preview_cd, t.name, design?.size?.label ?: "")
    Box(
        Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(24.dp)).drawBehind {
            drawRect(Brush.verticalGradient(listOf(Color(0xFF16254A), Color(0xFF0C1630))))
            fun glow(c: Color, x: Float, y: Float) = drawRect(Brush.radialGradient(listOf(c.copy(alpha = 0.30f), Color.Transparent), Offset(size.width * x, size.height * y), size.maxDimension * 0.45f))
            glow(GlassyPalette.AuroraBlue, 0.2f, 0.15f); glow(GlassyPalette.CrystalLavender, 0.85f, 0.3f); glow(GlassyPalette.IceMint, 0.5f, 1f)
        },
    ) {
        Box(
            Modifier.fillMaxSize().padding(horizontal = 24.dp, vertical = 52.dp).graphicsLayer { alpha = enter.value; scaleX = 0.94f + 0.06f * enter.value; scaleY = scaleX }
                .semantics { contentDescription = cd },
            contentAlignment = Alignment.Center,
        ) {
            if (design != null) FitWidgetPreview(design, Modifier.fillMaxSize(), maxScale = 1.6f)
            else TemplatePreview(t, Modifier.height(170.dp))
        }
        Pill(
            stringResource(if (design != null) R.string.details_preview_live else R.string.details_preview_sample), Color.White,
            Modifier.align(Alignment.BottomStart).padding(12.dp),
        )
        if (design != null && !state.busy) {
            Box(
                Modifier.align(Alignment.BottomEnd).padding(4.dp).heightIn(min = GlassySize.MinTouchTarget).pressable(role = Role.Button, onClick = actions.onSimulate).padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) { Text(stringResource(R.string.details_simulate), color = GlassyPalette.IceMint, fontSize = 13.sp, fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
private fun Pill(text: String, color: Color, modifier: Modifier = Modifier) {
    Text(
        text, modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f)).padding(horizontal = 9.dp, vertical = 4.dp),
        color = color, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 2,
    )
}

@Composable
private fun Info(state: DetailsUiState, t: CatalogTemplate) {
    val colors = homeColors()
    val kind = state.design?.kind ?: TemplateBlueprints.kindOf(t)
    val category = if (kind != null) stringResource(kind.nameRes) else categoryName(t.category)
    val material = stringResource(materialLabel(t.material))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(t.name, Modifier.semantics { heading() }, color = colors.textPrimary, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.details_meta, category, material), color = colors.accent, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        val desc = descriptionOf(t)
        Text(if (desc == R.string.details_desc_generic) stringResource(desc, category, material) else stringResource(desc), color = colors.textSecondary, fontSize = 15.sp, lineHeight = 22.sp)
        when (state.availability) {
            Availability.NoRenderer -> Note(stringResource(R.string.details_unavailable_renderer))
            Availability.Available -> Unit
        }
    }
}

@Composable
private fun Note(text: String) {
    val colors = homeColors()
    Text(
        text, Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).border(1.dp, colors.gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp)).padding(12.dp),
        color = colors.gold, fontSize = 13.sp, lineHeight = 18.sp,
    )
}

private fun descriptionOf(t: CatalogTemplate): Int = when (t.id.value) {
    "clock.aurora" -> R.string.details_desc_clock_aurora
    "clock.midnight" -> R.string.details_desc_clock_midnight
    "battery.mint" -> R.string.details_desc_battery_mint
    "calendar.frost" -> R.string.details_desc_calendar_frost
    "weather.crystal" -> R.string.details_desc_weather_crystal
    "music.lavender" -> R.string.details_desc_music_lavender
    else -> R.string.details_desc_generic
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Sizes(state: DetailsUiState, actions: DetailsActions) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(stringResource(R.string.details_sizes))
        if (state.sizes.size == 1) {
            Text(stringResource(R.string.details_size_only, state.sizes.first().label), color = colors.textPrimary, fontSize = 15.sp)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                state.sizes.forEach { size ->
                    val on = size == state.size
                    val shape = RoundedCornerShape(16.dp)
                    Column(
                        Modifier.widthMin().clip(shape).background(if (on) colors.accent.copy(alpha = 0.14f) else colors.card)
                            .border(if (on) 2.dp else 1.dp, if (on) colors.accent else colors.cardBorder, shape)
                            .selectable(on, enabled = !state.busy, role = Role.RadioButton, onClick = { actions.onSize(size) })
                            .semantics { contentDescription = size.label }.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SizeDiagram(size, if (on) colors.accent else colors.textSecondary, cell = 7.dp)
                        Text((if (on) "✓ " else "") + size.label, color = if (on) colors.accent else colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        Text(stringResource(R.string.details_sizes_note), color = colors.textSecondary, fontSize = 12.sp)
    }
}

private fun Modifier.widthMin() = this.heightIn(min = GlassySize.MinTouchTarget).width(84.dp)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Features(items: List<Int>) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(stringResource(R.string.details_features))
        FlowRow(maxItemsInEachRow = 2, horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEach { res ->
                Row(
                    Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(colors.card).border(1.dp, colors.cardBorder, RoundedCornerShape(14.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(colors.accent))
                    Text(stringResource(res), color = colors.textPrimary, fontSize = 14.sp, lineHeight = 18.sp)
                }
            }
        }
    }
}

/** Only capabilities the installed renderer really has. */
private fun featuresOf(kind: DesignKind?): List<Int> = when (kind) {
    DesignKind.DIGITAL_CLOCK -> listOf(R.string.details_feat_digital_1, R.string.details_feat_digital_2, R.string.details_feat_digital_3, R.string.details_feat_digital_4)
    DesignKind.ANALOG_CLOCK -> listOf(R.string.details_feat_analog_1, R.string.details_feat_analog_2, R.string.details_feat_analog_3, R.string.details_feat_analog_4)
    DesignKind.BATTERY -> listOf(R.string.details_feat_battery_1, R.string.details_feat_battery_2, R.string.details_feat_battery_3, R.string.details_feat_battery_4)
    DesignKind.CALENDAR -> listOf(R.string.details_feat_calendar_1, R.string.details_feat_calendar_2, R.string.details_feat_calendar_3, R.string.details_feat_calendar_4)
    DesignKind.WEATHER -> listOf(R.string.weather_feat_1, R.string.weather_feat_2, R.string.weather_feat_3)
    DesignKind.MUSIC -> listOf(R.string.music_feat_1, R.string.music_feat_2, R.string.music_feat_3)
    DesignKind.FUSION -> listOf(R.string.fusion_feat_1, R.string.fusion_feat_2, R.string.fusion_feat_3)
    else -> emptyList()
}

private val QuickTint.nameRes: Int
    get() = when (this) {
        QuickTint.AURORA_BLUE -> R.string.details_tint_aurora_blue
        QuickTint.ICE_MINT -> R.string.details_tint_ice_mint
        QuickTint.SOFT_LAVENDER -> R.string.details_tint_soft_lavender
        QuickTint.ROSE -> R.string.details_tint_rose
        QuickTint.CHAMPAGNE -> R.string.details_tint_champagne
        QuickTint.PEARL_WHITE -> R.string.details_tint_pearl_white
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tints(state: DetailsUiState, actions: DetailsActions) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Heading(stringResource(R.string.details_tint))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            QuickTint.entries.forEach { tint ->
                val on = tint == state.tint
                val name = stringResource(tint.nameRes)
                Box(
                    Modifier.size(GlassySize.MinTouchTarget).selectable(on, enabled = !state.busy, role = Role.RadioButton, onClick = { actions.onTint(tint) })
                        .semantics { contentDescription = name },
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(Color(tint.argb)).then(if (on) Modifier.border(3.dp, colors.textPrimary, CircleShape) else Modifier.border(1.dp, colors.cardBorder, CircleShape)),
                        contentAlignment = Alignment.Center,
                    ) { if (on) Text("✓", color = Color(0xFF090D16), fontSize = 16.sp, fontWeight = FontWeight.Bold) }
                }
            }
            Box(
                Modifier.heightIn(min = GlassySize.MinTouchTarget).then(if (state.tint != null) Modifier.pressable(role = Role.Button, onClick = actions.onResetTint) else Modifier).padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.details_tint_reset), color = if (state.tint != null) colors.accent else colors.textSecondary.copy(alpha = 0.5f),
                    fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun Related(items: List<CatalogTemplate>, onOpen: (CatalogTemplate) -> Unit) {
    val colors = homeColors()
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Heading(stringResource(R.string.details_related))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items, key = { it.id.value }) { r ->
                val shape = RoundedCornerShape(20.dp)
                val gate = rememberMaterialGate()
                Column(
                    Modifier.width(156.dp).clip(shape).background(colors.card).border(1.dp, colors.cardBorder, shape)
                        .pressable(onClick = { gate(r.material) { onOpen(r) } }).semantics(mergeDescendants = true) { contentDescription = r.name }.padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box {
                        TemplatePreview(r, Modifier.fillMaxWidth())
                        AdTag(r.material)
                    }
                    Text(r.name, color = colors.textPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
                    Text(categoryName(r.category), color = colors.textSecondary, fontSize = 12.sp)
                }
            }
        }
    }
}

/** Persistent actions. They stack when horizontal buttons would be cramped (narrow window or large text). */
@Composable
private fun ActionBar(state: DetailsUiState, actions: DetailsActions) {
    val enabled = state.availability == Availability.Available && state.design != null && !state.busy
    val stacked = LocalDensity.current.fontScale > 1.2f
    val edge = Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)).padding(PagePad, GlassySpacing.Small)
    BoxWithConstraints(edge) {
        if (stacked || maxWidth < 360.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PrimaryButton(stringResource(R.string.details_add), actions.onAdd, enabled = enabled)
                SecondaryButton(stringResource(R.string.details_customize), actions.onCustomize, enabled = enabled)
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton(stringResource(R.string.details_customize), actions.onCustomize, Modifier.weight(1f), enabled)
                PrimaryButton(stringResource(R.string.details_add), actions.onAdd, Modifier.weight(1f), enabled)
            }
        }
    }
}
