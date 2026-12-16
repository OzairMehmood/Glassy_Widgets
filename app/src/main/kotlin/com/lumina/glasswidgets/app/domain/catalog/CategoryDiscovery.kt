package com.lumina.glasswidgets.app.domain.catalog

import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.widget.CatalogTemplate
import com.lumina.glasswidgets.app.core.model.widget.WidgetCategory

/**
 * Category discovery (Screens 24 and 25). The one category registry is [DesignKind]: its `supported` flag is the
 * availability, so a future renderer flips a category to available with no change here. Catalogue templates are
 * grouped under a kind through [TemplateBlueprints] plus the unsupported kinds' catalogue categories.
 */
object CategoryDiscovery {
    /** Stable id of a category; the enum name is serialised in navigation keys and must never be renamed. */
    fun idOf(kind: DesignKind): String = kind.name

    /** Null for an unknown, blank or stale id, so a bad deep link or restored key shows a safe not-found state. */
    fun parse(id: String?): DesignKind? = DesignKind.entries.firstOrNull { it.name == id }

    val available: List<DesignKind> get() = DesignKind.entries.filter { it.supported }
    val unavailable: List<DesignKind> get() = DesignKind.entries.filterNot { it.supported }

    /** The kind a catalogue template belongs to, including templates whose renderer does not exist yet. */
    fun kindOf(t: CatalogTemplate): DesignKind? = TemplateBlueprints.kindOf(t) ?: when (t.category) {
        WidgetCategory.DEVICE_INFO -> DesignKind.DEVICE_INFO
        WidgetCategory.WIDGET_FUSION -> DesignKind.FUSION
        else -> null
    }

    /** Home's broad catalogue category -> the category page it opens ("Clock" opens Digital Clock). */
    fun kindFor(category: WidgetCategory): DesignKind? = when (category) {
        WidgetCategory.CLOCK -> DesignKind.DIGITAL_CLOCK
        WidgetCategory.WEATHER -> DesignKind.WEATHER
        WidgetCategory.BATTERY -> DesignKind.BATTERY
        WidgetCategory.CALENDAR -> DesignKind.CALENDAR
        WidgetCategory.MUSIC -> DesignKind.MUSIC
        WidgetCategory.PHOTO -> DesignKind.PHOTO
        WidgetCategory.NOTES -> DesignKind.NOTES
        WidgetCategory.COUNTDOWN -> DesignKind.COUNTDOWN
        WidgetCategory.APP_LAUNCHER -> DesignKind.APP_SHORTCUTS
        WidgetCategory.DEVICE_INFO -> DesignKind.DEVICE_INFO
        WidgetCategory.WIDGET_FUSION -> DesignKind.FUSION
        else -> null
    }

    /** Catalogue order is kept, so "Recommended" is deterministic. */
    fun templatesOf(kind: DesignKind, all: List<CatalogTemplate>): List<CatalogTemplate> = all.filter { kindOf(it) == kind }

    /** English search keywords beyond the localized name and description. */
    fun aliases(kind: DesignKind): List<String> = when (kind) {
        DesignKind.DIGITAL_CLOCK -> listOf("clock", "time", "digital", "hours")
        DesignKind.ANALOG_CLOCK -> listOf("clock", "dial", "hands", "watch")
        DesignKind.BATTERY -> listOf("power", "charge", "charging", "level")
        DesignKind.CALENDAR -> listOf("date", "day", "month", "agenda")
        DesignKind.PHOTO -> listOf("picture", "image", "gallery", "frame")
        DesignKind.NOTES -> listOf("memo", "note", "text", "reminder")
        DesignKind.COUNTDOWN -> listOf("timer", "event", "days", "deadline")
        DesignKind.APP_SHORTCUTS -> listOf("apps", "launcher", "shortcut", "icons")
        DesignKind.WEATHER -> listOf("forecast", "temperature", "rain", "sun")
        DesignKind.MUSIC -> listOf("player", "song", "album", "audio")
        DesignKind.DEVICE_INFO -> listOf("storage", "memory", "system", "phone")
        DesignKind.FUSION -> listOf("combine", "mix", "multi", "blend")
    }

    /**
     * Case-insensitive, trimmed match against the localized [name], [description] and the aliases. A blank query
     * keeps every kind. The caller supplies the localized strings, so the domain stays free of Android resources.
     */
    fun search(kinds: List<DesignKind>, query: String, name: (DesignKind) -> String, description: (DesignKind) -> String): List<DesignKind> {
        val q = query.trim()
        if (q.isEmpty()) return kinds
        return kinds.filter { k ->
            name(k).contains(q, ignoreCase = true) || description(k).contains(q, ignoreCase = true) ||
                aliases(k).any { it.contains(q, ignoreCase = true) }
        }
    }
}

/** What the Category Details template list is showing; material and size chips are limited to what the category has. */
data class CategoryTemplateView(
    val all: List<CatalogTemplate>,
    val shown: List<CatalogTemplate>,
    val materials: List<com.lumina.glasswidgets.app.core.model.widget.GlassMaterial>,
    val sizes: List<com.lumina.glasswidgets.app.core.model.widget.WidgetSize>,
)

/** Reuses Explore's filter and sort rules on one category's templates; chips appear only where they can discriminate. */
fun categoryTemplates(kind: DesignKind, catalog: List<CatalogTemplate>, f: ExploreFilters): CategoryTemplateView {
    val all = CategoryDiscovery.templatesOf(kind, catalog)
    return CategoryTemplateView(
        all = all,
        shown = exploreCatalog(all, f.copy(category = null)),
        materials = all.map { it.material }.distinct().takeIf { it.size > 1 }.orEmpty(),
        sizes = all.map { it.size }.distinct().takeIf { it.size > 1 }.orEmpty(),
    )
}
