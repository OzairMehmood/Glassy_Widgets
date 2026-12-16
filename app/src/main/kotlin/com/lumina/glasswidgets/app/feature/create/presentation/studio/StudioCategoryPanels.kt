@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.lumina.glasswidgets.app.feature.create.presentation.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.designsystem.glass.homeColors
import com.lumina.glasswidgets.app.core.designsystem.glass.pressable
import com.lumina.glasswidgets.app.core.model.design.AnalogPreset
import com.lumina.glasswidgets.app.core.model.design.BatteryLayout
import com.lumina.glasswidgets.app.core.model.design.CalendarLayout
import com.lumina.glasswidgets.app.core.model.design.CountdownLayout
import com.lumina.glasswidgets.app.core.model.design.DateStyle
import com.lumina.glasswidgets.app.core.model.design.DesignKind
import com.lumina.glasswidgets.app.core.model.design.HandTone
import com.lumina.glasswidgets.app.core.model.design.IconShape
import com.lumina.glasswidgets.app.core.model.design.MAX_CAPTION
import com.lumina.glasswidgets.app.core.model.design.MAX_EVENT
import com.lumina.glasswidgets.app.core.model.design.MAX_NOTE_BODY
import com.lumina.glasswidgets.app.core.model.design.MAX_NOTE_TITLE
import com.lumina.glasswidgets.app.core.model.design.MarkerStyle
import com.lumina.glasswidgets.app.core.model.design.NoteIcon
import com.lumina.glasswidgets.app.core.model.design.NotePreset
import com.lumina.glasswidgets.app.core.model.design.PhotoFit
import com.lumina.glasswidgets.app.core.model.design.ShortcutLayout
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.analog
import com.lumina.glasswidgets.app.core.model.design.battery
import com.lumina.glasswidgets.app.core.model.design.calendar
import com.lumina.glasswidgets.app.core.model.design.countdown
import com.lumina.glasswidgets.app.core.model.design.notes
import com.lumina.glasswidgets.app.core.model.design.photo
import com.lumina.glasswidgets.app.core.model.design.shortcuts
import com.lumina.glasswidgets.app.core.model.design.with
import com.lumina.glasswidgets.app.domain.design.AppEntry
import com.lumina.glasswidgets.app.domain.design.CategoryPresets
import com.lumina.glasswidgets.app.domain.design.toHex
import com.lumina.glasswidgets.app.feature.create.presentation.components.ChoicePill
import com.lumina.glasswidgets.app.feature.create.presentation.components.Note
import com.lumina.glasswidgets.app.feature.create.presentation.components.PrimaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SecondaryButton
import com.lumina.glasswidgets.app.feature.create.presentation.components.SectionLabel
import com.lumina.glasswidgets.app.feature.create.presentation.fusion.FusionSection
import com.lumina.glasswidgets.app.feature.create.presentation.music.MusicSection
import com.lumina.glasswidgets.app.feature.create.presentation.weather.WeatherSection
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.roundToInt

/** Things the editor needs from the platform; the route fills them in, previews use [None]. */
internal data class StudioHost(
    val pickPhoto: () -> Unit = {},
    val apps: List<AppEntry>? = null,
    val loadApps: () -> Unit = {},
    /** Photo picking for one Fusion component. */
    val pickPhotoFor: (String) -> Unit = {},
    /** The panel is editing a Fusion component: controls that would change the shared card are left out. */
    val embedded: Boolean = false,
) {
    companion object { val None = StudioHost() }
}

/** shortcut: option labels come from enum names (English); move to string resources with the localisation pass. */
private fun Enum<*>.label() = name.lowercase().replace('_', ' ').replaceFirstChar { it.uppercase() }

@Composable
internal fun CategoryDataPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    when (d.kind) {
        DesignKind.ANALOG_CLOCK -> AnalogPanel(d, edit)
        DesignKind.WEATHER -> WeatherSection(d, edit)
        DesignKind.MUSIC -> MusicSection(d, edit)
        DesignKind.BATTERY -> BatteryPanel(d, edit, endGroup)
        DesignKind.CALENDAR -> CalendarPanel(d, edit, endGroup)
        DesignKind.PHOTO -> PhotoPanel(d, edit, endGroup, host)
        DesignKind.NOTES -> NotesPanel(d, edit, endGroup, host)
        DesignKind.FUSION -> FusionSection(d, edit, endGroup, host)
        DesignKind.COUNTDOWN -> CountdownPanel(d, edit)
        DesignKind.APP_SHORTCUTS -> ShortcutsPanel(d, edit, endGroup, host)
        else -> Unit
    }
}

@Composable
private fun <E : Enum<E>> Pills(options: List<E>, selected: E, enabled: (E) -> Boolean = { true }, label: (E) -> String = { it.label() }, onPick: (E) -> Unit) {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        options.forEach { o -> ChoicePill(label(o), selected == o, { onPick(o) }, enabled = enabled(o)) }
    }
}

/** A colour row: tap the swatch to open the shared swatch grid and validated HEX field. */
@Composable
internal fun ColourRow(label: Int, argb: Int, key: String, onChange: (Int) -> Unit) {
    var open by rememberSaveable(key) { mutableStateOf(false) }
    val name = stringResource(label)
    val hex = toHex(argb)
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).pressable(onClick = { open = !open }).semantics { contentDescription = "$name $hex" }, verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f), color = homeColors().textPrimary)
        Text(hex, color = homeColors().textSecondary)
        Box(Modifier.padding(start = 12.dp).size(32.dp).clip(CircleShape).background(Color(argb)).border(1.dp, homeColors().cardBorder, CircleShape))
    }
    if (open) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Swatches.forEach { c ->
                Box(Modifier.size(48.dp).pressable(onClick = { onChange(c) }).semantics { contentDescription = toHex(c) }, contentAlignment = Alignment.Center) {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color(c)).border(if (c == argb) 3.dp else 1.dp, if (c == argb) homeColors().accent else homeColors().cardBorder, CircleShape))
                }
            }
        }
        HexField(argb, onChange)
    }
}


@Composable
private fun TextInput(label: Int, value: String, max: Int, singleLine: Boolean, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = { onChange(it.take(max)) }, label = { Text(stringResource(label)) },
        supportingText = { Text("${value.length}/$max") }, singleLine = singleLine, minLines = if (singleLine) 1 else 3, maxLines = if (singleLine) 1 else 6,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun AnalogPanel(d: WidgetDesign, edit: Edit) {
    val a = d.analog
    Note(stringResource(R.string.studio_analog_note))
    SectionLabel(stringResource(R.string.studio_preset))
    Pills(AnalogPreset.entries, a.preset) { p -> edit(null) { CategoryPresets.analog(it, p) } }
    SectionLabel(stringResource(R.string.studio_markers))
    Pills(MarkerStyle.entries, a.markers) { m -> edit(null) { it.with(it.analog.copy(markers = m)) } }
    SectionLabel(stringResource(R.string.studio_hour_hand))
    Pills(HandTone.entries, a.hourHand) { t -> edit(null) { it.with(it.analog.copy(hourHand = t)) } }
    SectionLabel(stringResource(R.string.studio_minute_hand))
    Pills(HandTone.entries, a.minuteHand) { t -> edit(null) { it.with(it.analog.copy(minuteHand = t)) } }
    ColourRow(R.string.studio_face_colour, a.faceArgb, "face") { c -> edit("face") { it.with(it.analog.copy(faceArgb = c)) } }
    ColourRow(R.string.studio_pin_colour, a.pinArgb, "pin") { c -> edit("pin") { it.with(it.analog.copy(pinArgb = c)) } }
    ToggleRow(R.string.studio_layer_date, a.showDate) { v -> edit(null) { it.with(it.analog.copy(showDate = v)) } }
}

@Composable
private fun BatteryPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit) {
    val b = d.battery
    Note(stringResource(R.string.studio_battery_note))
    SectionLabel(stringResource(R.string.studio_layout))
    Pills(BatteryLayout.entries, b.layout, enabled = { d.size in it.sizes }) { l -> edit(null) { it.with(it.battery.copy(layout = l)) } }
    ColourRow(R.string.studio_progress_colour, b.progressArgb, "bp") { c -> edit("bp") { it.with(it.battery.copy(progressArgb = c)) } }
    ColourRow(R.string.studio_track_colour, b.trackArgb, "bt") { c -> edit("bt") { it.with(it.battery.copy(trackArgb = c)) } }
    ColourRow(R.string.studio_charging_colour, b.chargingArgb, "bc") { c -> edit("bc") { it.with(it.battery.copy(chargingArgb = c)) } }
    if (b.layout != BatteryLayout.MINIMAL) {
        SliderRow(R.string.studio_thickness, b.thicknessDp.toFloat(), 2f..16f, "${b.thicknessDp} dp", endGroup) { v -> edit("thick") { it.with(it.battery.copy(thicknessDp = v.roundToInt())) } }
    }
    ToggleRow(R.string.studio_thresholds, b.useThresholds) { v -> edit(null) { it.with(it.battery.copy(useThresholds = v)) } }
    if (b.useThresholds) ColourRow(R.string.studio_low_colour, b.lowArgb, "bl") { c -> edit("bl") { it.with(it.battery.copy(lowArgb = c)) } }
    ToggleRow(R.string.studio_show_label, b.showLabel) { v -> edit(null) { it.with(it.battery.copy(showLabel = v)) } }
    ToggleRow(R.string.studio_show_charge_icon, b.showIcon) { v -> edit(null) { it.with(it.battery.copy(showIcon = v)) } }
}

@Composable
private fun CalendarPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit) {
    val c = d.calendar
    val locale = androidx.compose.ui.platform.LocalConfiguration.current.locales[0]
    Note(stringResource(R.string.studio_calendar_note))
    SectionLabel(stringResource(R.string.studio_layout))
    Pills(CalendarLayout.entries, c.layout, enabled = { d.size in it.sizes }) { l -> edit(null) { it.with(it.calendar.copy(layout = l)) } }
    SectionLabel(stringResource(R.string.studio_first_day))
    val days = listOf(0) + DayOfWeek.entries.map { it.value }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        days.forEach { v ->
            val label = if (v == 0) stringResource(R.string.studio_tz_device) else DayOfWeek.of(v).getDisplayName(TextStyle.SHORT, locale)
            ChoicePill(label, c.firstDay == v, { edit(null) { it.with(it.calendar.copy(firstDay = v)) } }, enabled = c.layout == CalendarLayout.WEEK_STRIP || c.layout == CalendarLayout.MONTH_GRID)
        }
    }
    if (c.layout == CalendarLayout.COMPACT) {
        SectionLabel(stringResource(R.string.studio_date_style))
        Pills(DateStyle.entries, c.dateStyle, label = { s -> java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern(s.pattern, locale)) }) { s -> edit(null) { it.with(it.calendar.copy(dateStyle = s)) } }
    }
    ToggleRow(R.string.studio_show_weekday, c.showWeekday) { v -> edit(null) { it.with(it.calendar.copy(showWeekday = v)) } }
    ToggleRow(R.string.studio_show_month, c.showMonth) { v -> edit(null) { it.with(it.calendar.copy(showMonth = v)) } }
    ColourRow(R.string.studio_today_colour, c.todayArgb, "ct") { v -> edit("ct") { it.with(it.calendar.copy(todayArgb = v)) } }
    ColourRow(R.string.studio_weekend_colour, c.weekendArgb, "cw") { v -> edit("cw") { it.with(it.calendar.copy(weekendArgb = v)) } }
    if (c.layout == CalendarLayout.MONTH_GRID) {
        SliderRow(R.string.studio_grid_spacing, c.spacingDp.toFloat(), 0f..6f, "${c.spacingDp} dp", endGroup) { v -> edit("spacing") { it.with(it.calendar.copy(spacingDp = v.roundToInt())) } }
    }
}

@Composable
private fun PhotoPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    val p = d.photo
    Note(stringResource(R.string.studio_photo_note))
    PrimaryButton(stringResource(if (p.file == null) R.string.studio_photo_pick else R.string.studio_photo_replace), host.pickPhoto)
    SectionLabel(stringResource(R.string.studio_fit))
    Pills(PhotoFit.entries, p.fit) { f -> edit(null) { it.with(it.photo.copy(fit = f)) } }
    if (p.fit == PhotoFit.CROP) {
        SliderRow(R.string.studio_focus_x, p.focusX, 0f..1f, pct(p.focusX), endGroup) { v -> edit("fx") { it.with(it.photo.copy(focusX = v)) } }
        SliderRow(R.string.studio_focus_y, p.focusY, 0f..1f, pct(p.focusY), endGroup) { v -> edit("fy") { it.with(it.photo.copy(focusY = v)) } }
    }
    SliderRow(R.string.studio_frame, p.frameDp.toFloat(), 0f..16f, "${p.frameDp} dp", endGroup) { v -> edit("frame") { it.with(it.photo.copy(frameDp = v.roundToInt())) } }
    ColourRow(R.string.studio_tint_colour, p.tintArgb, "pt") { c -> edit("pt") { it.with(it.photo.copy(tintArgb = c)) } }
    SliderRow(R.string.studio_tint_opacity, p.tintOpacity, 0f..1f, pct(p.tintOpacity), endGroup) { v -> edit("pto") { it.with(it.photo.copy(tintOpacity = v)) } }
    TextInput(R.string.studio_caption, p.caption, MAX_CAPTION, true) { t -> edit("caption") { it.with(it.photo.copy(caption = t)) } }
}

@Composable
private fun NotesPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    val n = d.notes
    Note(stringResource(R.string.studio_notes_note))
    // A note preset is mostly glass and text colour, which a Fusion component does not own.
    if (!host.embedded) {
        SectionLabel(stringResource(R.string.studio_preset))
        Pills(NotePreset.entries, NotePreset.entries.first(), label = { it.label() }) { p -> edit(null) { CategoryPresets.note(it, p) } }
    }
    TextInput(R.string.studio_note_title, n.title, MAX_NOTE_TITLE, true) { t -> edit("ntitle") { it.with(it.notes.copy(title = t)) } }
    TextInput(R.string.studio_note_body, n.body, MAX_NOTE_BODY, false) { t -> edit("nbody") { it.with(it.notes.copy(body = t)) } }
    SliderRow(R.string.studio_padding, n.paddingDp.toFloat(), 4f..24f, "${n.paddingDp} dp", endGroup) { v -> edit("npad") { it.with(it.notes.copy(paddingDp = v.roundToInt())) } }
    SectionLabel(stringResource(R.string.studio_icon))
    Pills(NoteIcon.entries, n.icon) { i -> edit(null) { it.with(it.notes.copy(icon = i)) } }
}

@Composable
private fun CountdownPanel(d: WidgetDesign, edit: Edit) {
    val c = d.countdown
    Note(stringResource(R.string.studio_countdown_note))
    TextInput(R.string.studio_event_name, c.event, MAX_EVENT, true) { t -> edit("event") { it.with(it.countdown.copy(event = t)) } }
    var showDate by rememberSaveable { mutableStateOf(false) }
    var showTime by rememberSaveable { mutableStateOf(false) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SecondaryButton(c.date.ifBlank { stringResource(R.string.studio_pick_date) }, { showDate = true }, Modifier.weight(1f))
        SecondaryButton(c.time, { showTime = true }, Modifier.weight(1f))
    }
    SectionLabel(stringResource(R.string.studio_timezone))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ChoicePill(stringResource(R.string.studio_tz_device), c.zoneId == null, { edit(null) { it.with(it.countdown.copy(zoneId = null)) } })
        CountdownZones.forEach { z -> ChoicePill(z.substringAfter('/').replace('_', ' '), c.zoneId == z, { edit(null) { it.with(it.countdown.copy(zoneId = z)) } }) }
    }
    SectionLabel(stringResource(R.string.studio_layout))
    Pills(CountdownLayout.entries, c.layout, enabled = { d.size in it.sizes }) { l -> edit(null) { it.with(it.countdown.copy(layout = l)) } }
    TextInput(R.string.studio_completion, c.completion, MAX_EVENT, true) { t -> edit("done") { it.with(it.countdown.copy(completion = t)) } }
    ColourRow(R.string.studio_accent_colour, c.accentArgb, "ca") { v -> edit("ca") { it.with(it.countdown.copy(accentArgb = v)) } }
    SectionLabel(stringResource(R.string.studio_icon))
    Pills(NoteIcon.entries, c.icon) { i -> edit(null) { it.with(it.countdown.copy(icon = i)) } }

    if (showDate) {
        val state = rememberDatePickerState(initialSelectedDateMillis = runCatching { LocalDate.parse(c.date) }.getOrDefault(LocalDate.now()).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli())
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton({
                    state.selectedDateMillis?.let { ms -> edit(null) { it.with(it.countdown.copy(date = java.time.Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString())) } }
                    showDate = false
                }) { Text(stringResource(R.string.studio_ok)) }
            },
            dismissButton = { TextButton({ showDate = false }) { Text(stringResource(R.string.create_cancel)) } },
        ) { DatePicker(state) }
    }
    if (showTime) {
        val t = runCatching { LocalTime.parse(c.time) }.getOrDefault(LocalTime.of(9, 0))
        val state = rememberTimePickerState(t.hour, t.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            text = { TimePicker(state) },
            confirmButton = {
                TextButton({ edit(null) { it.with(it.countdown.copy(time = "%02d:%02d".format(state.hour, state.minute))) }; showTime = false }) { Text(stringResource(R.string.studio_ok)) }
            },
            dismissButton = { TextButton({ showTime = false }) { Text(stringResource(R.string.create_cancel)) } },
        )
    }
}

private val CountdownZones = listOf("UTC", "Europe/London", "America/New_York", "Asia/Dubai", "Asia/Karachi", "Asia/Tokyo", "Australia/Sydney")

@Composable
private fun ShortcutsPanel(d: WidgetDesign, edit: Edit, endGroup: () -> Unit, host: StudioHost) {
    val s = d.shortcuts
    var picking by rememberSaveable { mutableStateOf(false) }
    Note(stringResource(R.string.studio_shortcuts_note))
    SectionLabel(stringResource(R.string.studio_layout))
    Pills(ShortcutLayout.entries, s.layout, enabled = { d.size in it.sizes }) { l -> edit(null) { it.with(it.shortcuts.copy(layout = l, packages = it.shortcuts.packages.take(l.maxApps))) } }
    SectionLabel(stringResource(R.string.studio_apps))
    s.packages.forEachIndexed { i, pkg ->
        val label = host.apps?.firstOrNull { it.packageName == pkg }?.label ?: pkg
        Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, Modifier.weight(1f), color = homeColors().textPrimary, maxLines = 1)
            ChoicePill("↑", false, { edit(null) { it.with(it.shortcuts.copy(packages = it.shortcuts.packages.swap(i, i - 1))) } }, enabled = i > 0, modifier = Modifier.semantics { contentDescription = "Move up" })
            ChoicePill("↓", false, { edit(null) { it.with(it.shortcuts.copy(packages = it.shortcuts.packages.swap(i, i + 1))) } }, enabled = i < s.packages.lastIndex, modifier = Modifier.semantics { contentDescription = "Move down" })
            ChoicePill("✕", false, { edit(null) { it.with(it.shortcuts.copy(packages = it.shortcuts.packages - pkg)) } }, modifier = Modifier.semantics { contentDescription = "Remove" })
        }
    }
    if (s.packages.size < s.layout.maxApps) SecondaryButton(stringResource(R.string.studio_add_app), { host.loadApps(); picking = true })
    SliderRow(R.string.studio_icon_size, s.iconDp.toFloat(), 28f..56f, "${s.iconDp} dp", endGroup) { v -> edit("icon") { it.with(it.shortcuts.copy(iconDp = v.roundToInt())) } }
    SliderRow(R.string.studio_icon_spacing, s.spacingDp.toFloat(), 0f..16f, "${s.spacingDp} dp", endGroup) { v -> edit("space") { it.with(it.shortcuts.copy(spacingDp = v.roundToInt())) } }
    ToggleRow(R.string.studio_show_label, s.showLabels) { v -> edit(null) { it.with(it.shortcuts.copy(showLabels = v)) } }
    SectionLabel(stringResource(R.string.studio_shape))
    Pills(IconShape.entries, s.shape) { sh -> edit(null) { it.with(it.shortcuts.copy(shape = sh)) } }

    if (picking) {
        AlertDialog(
            onDismissRequest = { picking = false },
            title = { Text(stringResource(R.string.studio_add_app)) },
            text = {
                val apps = host.apps
                if (apps == null) Text(stringResource(R.string.config_loading))
                else LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    items(apps.filter { it.packageName !in s.packages }, key = { it.packageName }) { app ->
                        Text(app.label, Modifier.fillMaxWidth().heightIn(min = 48.dp).pressable(onClick = {
                            edit(null) { it.with(it.shortcuts.copy(packages = (it.shortcuts.packages + app.packageName).take(it.shortcuts.layout.maxApps))) }
                            picking = false
                        }).padding(top = 12.dp), color = homeColors().textPrimary)
                    }
                }
            },
            confirmButton = { TextButton({ picking = false }) { Text(stringResource(R.string.create_cancel)) } },
        )
    }
}

private fun List<String>.swap(a: Int, b: Int): List<String> = toMutableList().also { if (a in indices && b in indices) { val t = it[a]; it[a] = it[b]; it[b] = t } }

