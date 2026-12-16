package com.sony.walkman.xperia.wm3.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

fun drawableToBitmap(context: Context, resId: Int, sizePx: Int? = null): Bitmap? {
    return try {
        val d = ContextCompat.getDrawable(context, resId) ?: return null
        if (d is BitmapDrawable && d.bitmap != null) return d.bitmap
        val w = sizePx ?: d.intrinsicWidth.takeIf { it > 0 } ?: 96
        val h = sizePx ?: d.intrinsicHeight.takeIf { it > 0 } ?: 96
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        d.setBounds(0, 0, w, h)
        d.draw(canvas)
        bmp
    } catch (t: Throwable) {
        null
    }
}

@Composable
fun WmImage(
    resId: Int,
    modifier: Modifier = Modifier,
    size: Dp? = null,
    contentDescription: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
) {
    val context = LocalContext.current
    val bmp = remember(resId) { drawableToBitmap(context, resId) }
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = if (size != null) modifier.size(size) else modifier,
        )
    } else {
        androidx.compose.foundation.layout.Box(modifier = if (size != null) modifier.size(size) else modifier)
    }
}
