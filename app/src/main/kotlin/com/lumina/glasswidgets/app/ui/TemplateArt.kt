package com.lumina.glasswidgets.app.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.domain.catalog.TemplateBlueprints
import com.lumina.glasswidgets.app.widget.render.FitWidgetPreview

/** Catalogue thumbnail: the template built as a design and drawn by the widget renderer with sample content. */
@Composable
internal fun TemplateArt(template: CatalogTemplate, modifier: Modifier) {
    val design = remember(template) { TemplateBlueprints.sample(template, System.currentTimeMillis()) }
    if (design != null) FitWidgetPreview(design, modifier)
}
