package com.sony.walkman.xperia.wm3.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color
import com.sony.walkman.xperia.wm3.R

object WmColors {
    val B0 = Color(R.color.B0)
    val B1 = Color(R.color.B1)
    val B2 = Color(R.color.B2)
    val C1 = Color(R.color.C1)
    val C2 = Color(R.color.C2)
    val C3 = Color(R.color.C3)
    val C5 = Color(R.color.C5)
    val White0 = Color(R.color.White0)
    val White1 = Color(R.color.White1)
    val Highlight = Color(0x99FFFFFF)

    fun darkScheme() = darkColorScheme(
        primary = C1,
        onPrimary = B0,
        secondary = C2,
        onSecondary = B0,
        background = B0,
        onBackground = C1,
        surface = B0,
        onSurface = C1,
        surfaceVariant = B1,
        onSurfaceVariant = C2,
        outline = White1,
        error = Color(0xFFCF6679),
    )
}
