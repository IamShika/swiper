package com.swiper.app.util

import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val cache = LruCache<String, ImageBitmap>(96)

/**
 * Decodes a small bitmap off the main thread. Sampling happens in two passes so a
 * 12 MP photo costs a few hundred kilobytes instead of fifty megabytes.
 */
@Composable
fun rememberThumbnail(uri: Uri?, targetPx: Int = 512): ImageBitmap? {
    val context = LocalContext.current
    val state by produceState<ImageBitmap?>(initialValue = null, uri, targetPx) {
        value = uri?.let { withContext(Dispatchers.IO) { loadThumbnail(context, it, targetPx) } }
    }
    return state
}

private fun loadThumbnail(context: Context, uri: Uri, targetPx: Int): ImageBitmap? {
    val key = "$uri@$targetPx"
    cache.get(key)?.let { return it }

    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
    }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (bounds.outWidth / (sampleSize * 2) >= targetPx && bounds.outHeight / (sampleSize * 2) >= targetPx) {
        sampleSize *= 2
    }

    val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
    val bitmap = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, options)
        }
    }.getOrNull() ?: return null

    val result = bitmap.asImageBitmap()
    cache.put(key, result)
    return result
}
