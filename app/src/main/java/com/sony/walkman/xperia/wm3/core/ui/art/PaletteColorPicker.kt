package com.sony.walkman.xperia.wm3.core.ui.art

import android.graphics.Bitmap
import androidx.palette.graphics.Palette
import androidx.palette.graphics.Target

object PaletteColorPicker {
    // Port of original PaletteGenerator: LIGHT_VIBRANT, VIBRANT, LIGHT_MUTED, MUTED, DARK_VIBRANT, DARK_MUTED
    private val targets = listOf(
        Target.LIGHT_VIBRANT, Target.VIBRANT, Target.LIGHT_MUTED,
        Target.MUTED, Target.DARK_VIBRANT, Target.DARK_MUTED,
    )

    fun pick(bitmap: Bitmap?, fallbackColor: Int): Int {
        if (bitmap == null) return fallbackColor
        val palette = Palette.from(bitmap).generate()
        val pixels = bitmap.width * bitmap.height
        var swatch: Palette.Swatch? = null
        for (target in targets) {
            val candidate = palette.getSwatchForTarget(target) ?: continue
            if (swatch == null) swatch = candidate
            if (pixels > 0 && (candidate.population * 100) / pixels > 5) {
                swatch = candidate
                break
            }
        }
        return swatch?.rgb ?: fallbackColor
    }
}
