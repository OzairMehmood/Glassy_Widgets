package com.lumina.glasswidgets.app.widget.photo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.lumina.glasswidgets.app.domain.design.referencedPhotos
import com.lumina.glasswidgets.app.domain.design.DesignRepository
import com.lumina.glasswidgets.app.domain.design.PhotoAssets
import com.lumina.glasswidgets.app.widget.render.PhotoFiles
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/** Imports Photo-Picker results into app-private storage. No storage permission; the picker URI is read once and never kept. */
class PhotoStore(
    private val context: Context,
    private val repo: DesignRepository,
    private val io: CoroutineDispatcher,
) : PhotoAssets {
    override suspend fun import(uri: String): String? = withContext(io) {
        runCatching {
            val u = Uri.parse(uri)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(u)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            var sample = 1
            while (maxOf(bounds.outWidth, bounds.outHeight) / (sample * 2) >= MAX_SIDE) sample *= 2
            val bmp = context.contentResolver.openInputStream(u)?.use {
                BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
            } ?: return@runCatching null
            val name = "photo-${UUID.randomUUID()}.jpg"
            val out = File(PhotoFiles.dir(context), "$name.tmp")
            out.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 88, it) }
            bmp.recycle()
            if (!out.renameTo(File(PhotoFiles.dir(context), name))) { out.delete(); return@runCatching null }
            name
        }.getOrNull()
    }

    override suspend fun cleanup() = withContext(io) {
        // Saved designs cover installed widgets (each widget is bound to a saved design); drafts cover open editors.
        val referenced = referencedPhotos(repo.designs.first() + repo.drafts.first())
        PhotoFiles.dir(context).listFiles()?.forEach { if (it.name !in referenced) it.delete() }
        Unit
    }

    private companion object { const val MAX_SIDE = 1024 }
}
