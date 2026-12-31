package com.mertcaliskanyurek.motodash.data.apps

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppIconProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val cache = ConcurrentHashMap<String, ImageBitmap>()

    fun getIcon(packageName: String): ImageBitmap? {
        cache[packageName]?.let { return it }
        val drawable = try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (_: android.content.pm.PackageManager.NameNotFoundException) {
            return null
        }
        val bitmap = drawable.toSquareBitmap(ICON_SIZE_PX).asImageBitmap()
        cache[packageName] = bitmap
        return bitmap
    }

    private fun Drawable.toSquareBitmap(sizePx: Int): Bitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bitmap
    }

    private companion object {
        const val ICON_SIZE_PX = 128
    }
}
