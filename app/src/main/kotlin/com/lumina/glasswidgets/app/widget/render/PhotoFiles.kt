package com.lumina.glasswidgets.app.widget.render

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File

/** App-private photo directory shared by import (PhotoStore) and rendering. Names are validated; no path ever comes from a design. */
object PhotoFiles {
    fun dir(context: Context) = File(context.filesDir, "photos").apply { mkdirs() }

    fun file(context: Context, name: String): File? =
        File(dir(context), name).takeIf { '/' !in name && '\\' !in name && ".." !in name && it.isFile }

    /** Decodes with inSampleSize so a large photo never allocates its full size. Null when missing or corrupt. */
    fun decode(context: Context, name: String, maxSide: Int): Bitmap? = runCatching {
        val f = file(context, name) ?: return null
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, o)
        if (o.outWidth <= 0 || o.outHeight <= 0) return null
        var s = 1
        while (maxOf(o.outWidth, o.outHeight) / (s * 2) >= maxSide) s *= 2
        BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = s })
    }.getOrNull()
}
