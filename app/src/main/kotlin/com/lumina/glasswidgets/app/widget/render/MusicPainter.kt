package com.lumina.glasswidgets.app.widget.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.core.graphics.withClip
import androidx.core.graphics.withSave
import androidx.core.graphics.drawable.toBitmap
import com.lumina.glasswidgets.app.R
import com.lumina.glasswidgets.app.core.model.design.ArtCorner
import com.lumina.glasswidgets.app.core.model.design.ArtCrop
import com.lumina.glasswidgets.app.core.model.design.MusicLayout
import com.lumina.glasswidgets.app.core.model.design.TextAlignment
import com.lumina.glasswidgets.app.core.model.design.WidgetDesign
import com.lumina.glasswidgets.app.core.model.design.music
import com.lumina.glasswidgets.app.core.model.music.MusicArtwork
import com.lumina.glasswidgets.app.core.model.music.MusicCommand
import com.lumina.glasswidgets.app.core.model.music.MusicContent
import com.lumina.glasswidgets.app.core.model.music.MusicSession
import com.lumina.glasswidgets.app.core.model.music.Playback
import com.lumina.glasswidgets.app.domain.music.MusicRules
import kotlin.math.max
import kotlin.math.min

internal fun sampleSession(context: Context) = MusicSession(
    packageName = "", appName = context.getString(R.string.music_sample),
    title = context.getString(R.string.music_sample_title), artist = context.getString(R.string.music_sample_artist),
    album = context.getString(R.string.music_sample_album), playback = Playback.PAUSED, positionMs = 72_000, durationMs = 204_000,
    commands = MusicCommand.entries.toSet(),
)

private fun MusicContent.session(context: Context): MusicSession? = when (this) {
    is MusicContent.Track -> session
    MusicContent.Sample -> sampleSession(context)
    else -> null
}

/** The buttons both the installed widget and the preview show. */
internal fun musicButtons(context: Context, d: WidgetDesign, content: MusicContent, widthDp: Int, heightDp: Int): List<MusicCommand> =
    content.session(context)?.let { MusicRules.buttons(it, MusicRules.buttonCount(d.music, widthDp, heightDp)) }.orEmpty()

internal val MusicCommand.iconRes: Int
    get() = when (this) {
        MusicCommand.PREVIOUS -> R.drawable.ic_music_previous
        MusicCommand.PLAY -> R.drawable.ic_music_play
        MusicCommand.PAUSE -> R.drawable.ic_music_pause
        MusicCommand.NEXT -> R.drawable.ic_music_next
    }

internal val MusicCommand.labelRes: Int
    get() = when (this) {
        MusicCommand.PREVIOUS -> R.string.music_previous
        MusicCommand.PLAY -> R.string.music_play
        MusicCommand.PAUSE -> R.string.music_pause
        MusicCommand.NEXT -> R.string.music_next
    }

/** Title and hint of a state without a track. */
private fun MusicContent.message(context: Context): Pair<String, String>? = when (this) {
    MusicContent.AccessNeeded -> context.getString(R.string.music_access_required) to context.getString(R.string.music_access_required_hint)
    MusicContent.Reconnecting -> context.getString(R.string.music_disconnected) to context.getString(R.string.music_disconnected_hint)
    MusicContent.Idle -> context.getString(R.string.music_nothing) to context.getString(R.string.music_nothing_hint)
    is MusicContent.PlayerUnavailable ->
        if (name.isBlank()) context.getString(R.string.music_choose_player) to context.getString(R.string.music_choose_player_hint)
        else context.getString(R.string.music_player_unavailable, name) to context.getString(R.string.music_player_unavailable_hint)
    MusicContent.Sample, is MusicContent.Track -> null
}

/** Full spoken summary: the bitmap itself says nothing to TalkBack. */
fun WidgetBitmap.describeMusic(context: Context, d: WidgetDesign, content: MusicContent): String {
    content.message(context)?.let { return "${it.first}. ${it.second}" }
    val s = content.session(context) ?: return d.name
    val spec = d.music
    return listOfNotNull(
        context.getString(if (s.playback == Playback.PLAYING) R.string.music_playing else R.string.music_paused),
        s.title.ifBlank { context.getString(R.string.music_unknown_title) },
        s.artist.takeIf { spec.showArtist && it.isNotBlank() },
        s.album.takeIf { spec.showAlbum && it.isNotBlank() },
        s.appName.takeIf { it.isNotBlank() },
    ).joinToString(". ")
}

private fun clock(ms: Long): String {
    val s = ms / 1000
    return if (s >= 3600) "%d:%02d:%02d".format(s / 3600, s / 60 % 60, s % 60) else "%d:%02d".format(s / 60, s % 60)
}

/** [drawButtons] is true for previews; installed widgets overlay real 48dp buttons on the space left for them. */
internal fun Painter.music(content: MusicContent, drawButtons: Boolean) {
    content.message(ctx)?.let { (title, hint) ->
        val size = min(13f, h / dp * 0.2f)
        line(title, paint(size, bold = true), inset / 2, w - inset / 2, h / 2, TextAlignment.CENTER)
        line(hint, paint(size * 0.85f), inset / 2, w - inset / 2, h / 2 + size * dp * 1.3f, TextAlignment.CENTER)
        return
    }
    val s = content.session(ctx) ?: return
    val spec = d.music
    val wDp = (w / dp).toInt()
    val hDp = (h / dp).toInt()
    val oneRow = hDp < MusicRules.ONE_ROW_BELOW_DP
    val buttons = musicButtons(ctx, d, content, wDp, hDp)
    val pad = if (oneRow) (d.glass.borderWidthDp + 4) * dp else inset
    val area = RectF(pad, pad, w - pad, h - pad)
    if (buttons.isNotEmpty()) {
        if (oneRow) area.right = w - buttons.size * 48 * dp else area.bottom = h - 48 * dp
    }
    // Rounded ends of a one-row card: keep art and text clear of the curve.
    if (oneRow) area.left += 6 * dp
    // A wide card puts the cover beside the text; stacking it there would leave a thumbnail-sized square.
    val artOnTop = spec.showArt && wDp < hDp * 1.5f && (spec.layout == MusicLayout.ALBUM_ART || (spec.layout == MusicLayout.CLASSIC && wDp < 170))
    // A narrow one-row card has room for the title or the cover, not both.
    val artBeside = spec.showArt && !artOnTop && spec.layout != MusicLayout.MINIMAL && !(oneRow && wDp < 170)

    // Progress only with a real duration: live streams get no bar rather than an invented one.
    val position = MusicRules.positionAt(s, SystemClock.elapsedRealtime())
    val duration = s.durationMs
    if (spec.showProgress && !oneRow && position != null && duration != null && area.height() > 44 * dp) {
        val times = area.height() > 70 * dp
        val barY = area.bottom - (if (times) 13 * dp else 3 * dp)
        val track = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = textColor; alpha = 60; strokeWidth = 3 * dp; strokeCap = Paint.Cap.ROUND }
        c.drawLine(area.left, barY, area.right, barY, track)
        c.drawLine(area.left, barY, area.left + area.width() * (position.toFloat() / duration), barY, Paint(track).apply { alpha = 255 })
        if (times) {
            line(clock(position), paint(9f), area.left, area.centerX(), area.bottom, TextAlignment.START)
            line(clock(duration), paint(9f), area.centerX(), area.right, area.bottom, TextAlignment.END)
        }
        area.bottom = barY - 5 * dp
    }

    val icon = if (spec.showPlayerIcon && !oneRow && s.packageName.isNotEmpty()) {
        runCatching { ctx.packageManager.getApplicationIcon(s.packageName).toBitmap((16 * dp).toInt(), (16 * dp).toInt()) }.getOrNull()
    } else null

    val text = RectF(area)
    if (artBeside) {
        val side = min(area.height(), area.width() * (if (spec.layout == MusicLayout.COMPACT) 0.3f else 0.4f))
        artwork(s.artwork, RectF(area.left, area.centerY() - side / 2, area.left + side, area.centerY() + side / 2))
        text.left = area.left + side + 8 * dp
    } else if (artOnTop) {
        val textNeed = min(area.height() * 0.45f, 34 * dp)
        val side = min(area.width(), area.height() - textNeed - 4 * dp)
        if (side > 24 * dp) {
            artwork(s.artwork, RectF(area.centerX() - side / 2, area.top, area.centerX() + side / 2, area.top + side))
            text.top = area.top + side + 4 * dp
        }
    }

    // Most important first: whatever does not fit is left out rather than squeezed.
    val lines = mutableListOf(s.title.ifBlank { ctx.getString(R.string.music_unknown_title) })
    if (spec.showArtist && s.artist.isNotBlank()) lines += s.artist
    if (spec.showAlbum && s.album.isNotBlank()) lines += s.album
    val titleSize = min(min(d.text.sizeSp.toFloat(), 18f), max(10f, text.height() / dp * 0.45f))
    val subSize = titleSize * 0.8f
    var fit = 1 + max(0, ((text.height() / dp - titleSize * 1.25f) / (subSize * 1.3f)).toInt())
    val sample = content == MusicContent.Sample
    // The "Sample" label takes a line before artist or album do.
    if (sample) fit = max(1, fit - 1)
    while (lines.size > fit) lines.removeAt(lines.lastIndex)
    if (sample) lines += ctx.getString(R.string.music_sample)

    val block = titleSize * 1.25f * dp + (lines.size - 1) * subSize * 1.3f * dp
    var y = if (artOnTop) text.top else text.centerY() - block / 2
    lines.forEachIndexed { i, value ->
        val size = if (i == 0) titleSize else subSize
        y += size * (if (i == 0) 1.25f else 1.3f) * dp
        val right = if (i == 0 && icon != null) text.right - 20 * dp else text.right
        line(value, paint(size, bold = i == 0), text.left, right, y - size * 0.3f * dp, if (artBeside) TextAlignment.START else d.text.align)
    }
    icon?.let { c.drawBitmap(it, area.right - it.width, if (artOnTop) text.top else area.top, Paint(Paint.FILTER_BITMAP_FLAG)) }

    if (drawButtons && buttons.isNotEmpty()) {
        val cell = 48 * dp
        var x = if (oneRow) w - buttons.size * cell else (w - buttons.size * cell) / 2
        val cy = if (oneRow) h / 2 else h - cell / 2
        val density = ctx.resources.displayMetrics.density
        buttons.forEach { b ->
            ContextCompat.getDrawable(ctx, R.drawable.music_button_bg)?.let { disc ->
                // The drawable's insets are in screen dp; scale it to the bitmap's dp.
                c.withSave {
                    translate(x, cy - cell / 2)
                    scale(cell / (48 * density), cell / (48 * density))
                    disc.setBounds(0, 0, (48 * density).toInt(), (48 * density).toInt())
                    disc.draw(this)
                }
            }
            ContextCompat.getDrawable(ctx, b.iconRes)?.mutate()?.let { drawable ->
                drawable.setTint(textColor)
                val r = (11 * dp).toInt()
                drawable.bounds = Rect((x + cell / 2).toInt() - r, cy.toInt() - r, (x + cell / 2).toInt() + r, cy.toInt() + r)
                drawable.draw(c)
            }
            x += cell
        }
    }
}

private fun Painter.artwork(art: MusicArtwork?, box: RectF) {
    val spec = d.music
    val radius = when (spec.artCorner) { ArtCorner.ROUNDED -> box.width() * 0.16f; ArtCorner.SQUARE -> 0f; ArtCorner.CIRCLE -> box.width() / 2 }
    c.withClip(Path().apply { addRoundRect(box, radius, radius, Path.Direction.CW) }) {
        if (art != null) {
            val bmp = Bitmap.createBitmap(art.pixels, art.width, art.height, Bitmap.Config.ARGB_8888)
            val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG)
            if (spec.artCrop == ArtCrop.CROP) {
                val side = min(bmp.width, bmp.height)
                val left = (bmp.width - side) / 2
                val top = (bmp.height - side) / 2
                c.drawBitmap(bmp, Rect(left, top, left + side, top + side), box, paint)
            } else {
                val k = min(box.width() / bmp.width, box.height() / bmp.height)
                val dw = bmp.width * k
                val dh = bmp.height * k
                c.drawBitmap(bmp, null, RectF(box.centerX() - dw / 2, box.centerY() - dh / 2, box.centerX() + dw / 2, box.centerY() + dh / 2), paint)
            }
        } else {
            // Original abstract cover: aurora gradient with soft discs and a note.
            c.drawRect(box, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(box.left, box.top, box.right, box.bottom, 0xFF83B9FF.toInt(), 0xFFB5A7F5.toInt(), Shader.TileMode.CLAMP)
            })
            val u = box.width() / 100f
            c.drawCircle(box.left + 74 * u, box.top + 26 * u, 30 * u, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x559BEBD9 })
            c.drawCircle(box.left + 22 * u, box.top + 82 * u, 36 * u, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0x33FFFFFF })
            val note = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF4F7FC.toInt(); strokeWidth = 5 * u }
            c.drawOval(RectF(box.left + 30 * u, box.top + 60 * u, box.left + 50 * u, box.top + 74 * u), note)
            c.drawLine(box.left + 48 * u, box.top + 67 * u, box.left + 48 * u, box.top + 30 * u, note)
            c.drawLine(box.left + 48 * u, box.top + 30 * u, box.left + 68 * u, box.top + 38 * u, note)
        }
    }
}
