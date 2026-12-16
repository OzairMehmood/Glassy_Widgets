package com.lumina.glasswidgets.app.feature.create.presentation

import com.lumina.glasswidgets.app.core.ads.AdTag
import com.lumina.glasswidgets.app.core.ads.AdNative
import com.lumina.glasswidgets.app.core.ads.AdsConfig
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lumina.glasswidgets.app.core.ads.rememberMaterialGate
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.nameRes
import com.lumina.glasswidgets.app.core.designsystem.glass.GlyphIcon
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.materialLabel
import com.lumina.glasswidgets.app.core.designsystem.tokens.GlassySpacing
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.DesignSize
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.GlassMaterial
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory
import com.lumina.glasswidgets.app.domain.design.CategoryPresets
import com.lumina.glasswidgets.app.domain.design.DesignDefaults
import com.lumina.glasswidgets.app.domain.design.PresetOption
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.DesignRules
import com.lumina.glasswidgets.app.domain.design.GlassPresets
import com.lumina.glasswidgets.app.domain.repository.WidgetCatalogRepository
import com.lumina.glasswidgets.app.feature.create.navigation.CreateNavigator
import com.lumina.glasswidgets.app.feature.create.navigation.CreateSizeNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.CreateStartNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.StudioNavKey
import com.lumina.glasswidgets.app.feature.create.navigation.configKey
import com.lumina.glasswidgets.app.feature.create.presentation.components.CenteredContent
import com.lumina.glasswidgets.app.feature.create.presentation.components.CreateScaffold
import com.lumina.glasswidgets.app.feature.create.presentation.components.GlassCard
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.PrimaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SectionLabel
import com.lumina.glasswidgets.app.feature.create.presentation.components.activityViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private val GridPadding = PaddingValues(horizontal = GlassySpacing.ScreenPadding, vertical = GlassySpacing.Small)

/** Screen 08. Only categories with a real renderer and data provider are selectable. */
@Composable
internal fun CategoryRoute(reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val colors = homeColors()
    CreateScaffold(stringResource(R.string.create_category_title), reduceMotion, modifier, onBack = nav::back, banner = AdsConfig.CREATE_CATEGORY_BANNER) { inner ->
        CenteredContent(Modifier.padding(inner)) {
            LazyVerticalGrid(
                GridCells.Adaptive(168.dp), contentPadding = GridPadding,
                horizontalArrangement = Arrangement.spacedBy(GlassySpacing.Small), verticalArrangement = Arrangement.spacedBy(GlassySpacing.Small),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) { Note(stringResource(R.string.create_category_body)) }
                items(DesignKind.entries, key = { it.name }) { kind ->
                    val name = stringResource(kind.nameRes)
                    val unavailable = stringResource(kind.unavailableRes)
                    GlassCard(
                        Modifier.fillMaxWidth().then(
                            if (kind.supported) Modifier else Modifier.alpha(0.55f).semantics { disabled(); contentDescription = "$name. $unavailable" },
                        ),
                        onClick = if (kind.supported) ({ nav.push(CreateSizeNavKey(kind)) }) else null,
                    ) {
                        Column(Modifier.padding(GlassySpacing.Medium), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlyphIcon(kind.glyph, if (kind.supported) colors.accent else colors.textSecondary, size = 32.dp)
                            Text(name, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                            Text(
                                if (kind.supported) stringResource(kind.descRes) else unavailable,
                                color = if (kind.supported) colors.textSecondary else colors.gold, fontSize = 13.sp, lineHeight = 17.sp,
                            )
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) { AdNative(AdsConfig.CREATE_CATEGORY_NATIVE) }
            }
        }
    }
}

/** Screen 09. */
@Composable
internal fun SizeRoute(kind: DesignKind, reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val colors = homeColors()
    var selected by rememberSaveable { mutableStateOf(kind.sizes.firstOrNull { it == DesignSize.W2H2 } ?: kind.sizes.first()) }
    CreateScaffold(
        stringResource(R.string.create_size_title), reduceMotion, modifier, onBack = nav::back,
        bottomBar = { BottomAction(stringResource(R.string.create_continue)) { nav.push(CreateStartNavKey(kind, selected)) } },
        banner = AdsConfig.SIZE_BANNER,
    ) { inner ->
        CenteredContent(Modifier.padding(inner)) {
            LazyColumn(contentPadding = GridPadding, verticalArrangement = Arrangement.spacedBy(GlassySpacing.Small)) {
                item { Note(stringResource(R.string.create_size_body)) }
                items(kind.sizes, key = { it.name }) { size ->
                    GlassCard(Modifier.fillMaxWidth(), onClick = { selected = size }, selected = size == selected) {
                        Row(Modifier.padding(GlassySpacing.Medium), verticalAlignment = Alignment.CenterVertically) {
                            SizeDiagram(size, if (size == selected) colors.accent else colors.textSecondary)
                            Column(Modifier.weight(1f).padding(start = GlassySpacing.Medium)) {
                                Text(size.label, color = colors.textPrimary, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                                Text(stringResource(size.blurbRes), color = colors.textSecondary, fontSize = 13.sp)
                            }
                        }
                    }
                }
                item { Note(stringResource(R.string.create_size_launcher_note)) }
                item { AdNative(AdsConfig.SIZE_NATIVE) }
            }
        }
    }
}

/** Cell-grid pictogram of a footprint; purely decorative (the label carries the meaning). */
@Composable
internal fun SizeDiagram(size: DesignSize, color: androidx.compose.ui.graphics.Color, cell: androidx.compose.ui.unit.Dp = 14.dp) {
    Canvas(Modifier.size(cell * 4 + 9.dp, cell * 4 + 9.dp).clearAndSetSemantics {}) {
        val c = cell.toPx(); val gap = 3.dp.toPx()
        for (x in 0 until 4) for (y in 0 until 4) {
            val on = x < size.columns && y < size.rows
            drawRoundRect(
                if (on) color.copy(alpha = 0.85f) else color.copy(alpha = 0.14f),
                Offset(x * (c + gap), y * (c + gap)), Size(c, c), CornerRadius(4.dp.toPx()),
            )
        }
    }
}

@Composable
internal fun BottomAction(label: String, enabled: Boolean = true, onClick: () -> Unit) {
    Box(
        Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .padding(GlassySpacing.ScreenPadding, GlassySpacing.Small),
        contentAlignment = Alignment.Center,
    ) { PrimaryButton(label, onClick, Modifier, enabled) }
}

@HiltViewModel
internal class StartDesignViewModel @Inject constructor(
    catalog: WidgetCatalogRepository,
    private val repo: DesignRepository,
) : ViewModel() {
    private val all = catalog.templates

    /** Existing catalogue entries that match the category; a category with no renderer gets none. */
    fun templatesFor(kind: DesignKind): List<CatalogTemplate> = when (kind) {
        DesignKind.DIGITAL_CLOCK, DesignKind.ANALOG_CLOCK -> all.filter { it.category == WidgetCategory.CLOCK }
        DesignKind.BATTERY -> all.filter { it.category == WidgetCategory.BATTERY }
        DesignKind.CALENDAR -> all.filter { it.category == WidgetCategory.CALENDAR }
        DesignKind.WEATHER -> all.filter { it.category == WidgetCategory.WEATHER }
        DesignKind.MUSIC -> all.filter { it.category == WidgetCategory.MUSIC }
        else -> emptyList()
    }

    /** Creates a draft (the catalogue entry is only read, never modified) and returns its id. */
    fun create(kind: DesignKind, size: DesignSize, material: GlassMaterial?, template: CatalogTemplate?, preset: PresetOption? = null, onDone: (Result<String>) -> Unit) {
        viewModelScope.launch {
            val base = DesignDefaults.blank(kind, size, System.currentTimeMillis())
            val m = template?.material ?: material
            val styled = base.copy(
                name = template?.name ?: preset?.name ?: base.name,
                glass = m?.let { GlassPresets.of(it) } ?: base.glass,
                sourceTemplateId = template?.id?.value,
            )
            val design = (preset?.apply?.invoke(styled) ?: styled).copy(name = styled.name)
            onDone(repo.saveDraft(design).map { design.id })
        }
    }
}

/** Screen 10. */
@Composable
internal fun StartDesignRoute(kind: DesignKind, size: DesignSize, reduceMotion: Boolean, nav: CreateNavigator, modifier: Modifier = Modifier) {
    val vm: StartDesignViewModel = activityViewModel()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val failed = stringResource(R.string.create_start_failed)
    fun start(material: GlassMaterial?, template: CatalogTemplate?, preset: PresetOption? = null) {
        if (busy) return
        busy = true
        vm.create(kind, size, material, template, preset) { result ->
            busy = false
            result.onSuccess { nav.finishThen(configKey(kind, it) ?: StudioNavKey(it)) }.onFailure { scope.launch { snackbar.showSnackbar(failed) } }
        }
    }
    val blank = remember(kind, size) { DesignDefaults.blank(kind, size, 0L, "preview") }
    // A composition that does not fit the chosen size is not offered.
    val presets = remember(kind, blank) { CategoryPresets.of(kind).filter { kind != DesignKind.FUSION || DesignRules.validate(it.apply(blank)).isEmpty() } }

    CreateScaffold(stringResource(R.string.create_start_title), reduceMotion, modifier, onBack = nav::back, snackbar = snackbar, banner = AdsConfig.START_BANNER) { inner ->
        CenteredContent(Modifier.padding(inner)) {
            LazyVerticalGrid(
                GridCells.Adaptive(168.dp), contentPadding = GridPadding,
                horizontalArrangement = Arrangement.spacedBy(GlassySpacing.Small), verticalArrangement = Arrangement.spacedBy(GlassySpacing.Small),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(verticalArrangement = Arrangement.spacedBy(GlassySpacing.XSmall)) {
                        Note(stringResource(R.string.create_start_body, stringResource(kind.nameRes), size.label))
                        SectionLabel(stringResource(R.string.create_blank_section))
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) { StartCard(blank, stringResource(R.string.create_blank), !busy) { start(null, null) } }
                item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel(stringResource(R.string.create_templates_section)) }
                items(presets, key = { "p" + it.id }) { pr ->
                    val d = remember(pr, size) { pr.apply(blank) }
                    StartCard(d, pr.name, !busy) { start(null, null, pr) }
                }
                items(vm.templatesFor(kind), key = { "t" + it.id.value }) { t ->
                    val d = remember(t, size) { blank.copy(glass = GlassPresets.of(t.material), name = t.name) }
                    StartCard(d, t.name, !busy) { start(null, t) }
                }
                item(span = { GridItemSpan(maxLineSpan) }) { AdNative(AdsConfig.START_NATIVE) }
                item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel(stringResource(R.string.create_styles_section)) }
                items(GlassMaterial.entries, key = { it.name }) { m ->
                    val d = remember(m, size) { blank.copy(glass = GlassPresets.of(m)) }
                    StartCard(d, stringResource(materialLabel(m)), !busy) { start(m, null) }
                }
            }
        }
    }
}

@Composable
private fun StartCard(design: WidgetDesign, label: String, enabled: Boolean, onClick: () -> Unit) {
    val colors = homeColors()
    val gate = rememberMaterialGate()
    GlassCard(Modifier.fillMaxWidth(), onClick = if (enabled) ({ gate(design.glass.material, onClick) }) else null) {
        Column(Modifier.padding(GlassySpacing.Small), verticalArrangement = Arrangement.spacedBy(GlassySpacing.XSmall)) {
            Box {
                FitWidgetPreview(design, Modifier.fillMaxWidth().height(110.dp), maxScale = 1.1f)
                AdTag(design.glass.material)
            }
            Text(label, color = colors.textPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
        }
    }
}
