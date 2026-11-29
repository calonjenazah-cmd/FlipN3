package com.example.data

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Ultra-lightweight, crash-proof icon cache tailored for Android 14-17 cover screens.
 * Safely converts adaptive/vector/hardware drawables to bounded ARGB_8888 ImageBitmaps
 * without crashing on zero-dimension drawables or restricted OEM icon wrappers.
 */
class AppIconCache(
    private val context: Context,
    maxEntries: Int = 140
) {
    private val cache = object : LruCache<String, ImageBitmap>(maxEntries) {}
    private val targetPx: Int = (56 * context.resources.displayMetrics.density)
        .toInt()
        .coerceIn(72, 160)

    fun getCached(componentKey: String): ImageBitmap? = cache.get(componentKey)

    suspend fun loadIcon(entry: AppEntry): ImageBitmap? {
        cache.get(entry.componentKey)?.let { return it }

        return withContext(Dispatchers.IO) {
            val loaded = runCatching {
                val pm = context.packageManager
                val component = ComponentName(entry.packageName, entry.activityName)
                val drawable = runCatching { pm.getActivityIcon(component) }
                    .getOrElse { pm.getApplicationIcon(entry.packageName) }
                drawableToSafeImageBitmap(drawable, targetPx)
            }.getOrNull()

            if (loaded != null) {
                cache.put(entry.componentKey, loaded)
            }
            loaded
        }
    }

    fun clear() {
        cache.evictAll()
    }

    private fun drawableToSafeImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap? {
        return try {
            if (drawable is BitmapDrawable && drawable.bitmap != null && !drawable.bitmap.isRecycled) {
                val src = drawable.bitmap
                val isHardware = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
                    src.config == Bitmap.Config.HARDWARE
                if (!isHardware && src.width in 1..sizePx && src.height in 1..sizePx) {
                    return src.asImageBitmap()
                }
            }
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            drawable.setBounds(0, 0, sizePx, sizePx)
            drawable.draw(canvas)
            bitmap.asImageBitmap()
        } catch (_: Throwable) {
            null
        }
    }
}
