package com.wizlabs.snapnotes

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Small in-memory cache of grid thumbnails (about 16 MB), so scrolling never re-decodes. */
object Thumbs {
    private val cache = object : LruCache<String, ImageBitmap>(16 * 1024 * 1024) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
    }

    fun cached(path: String): ImageBitmap? = cache.get(path)

    suspend fun load(path: String, maxSide: Int = 520): ImageBitmap? = cache.get(path) ?: withContext(Dispatchers.IO) {
        val f = File(path)
        if (!f.exists()) return@withContext null
        val b = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, b)
        var sample = 1
        while (maxOf(b.outWidth, b.outHeight) / (sample * 2) >= maxSide) sample *= 2
        val bmp = BitmapFactory.decodeFile(path, BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.RGB_565 // half the memory; photos don't need alpha
        }) ?: return@withContext null
        bmp.asImageBitmap().also { if (maxSide <= 520) cache.put(path, it) }
    }

    fun evict(path: String) { cache.remove(path) }
}

@Composable
fun rememberImage(path: String, maxSide: Int = 520): State<ImageBitmap?> =
    produceState(initialValue = Thumbs.cached(path), path, maxSide) {
        if (value == null) value = Thumbs.load(path, maxSide)
    }


