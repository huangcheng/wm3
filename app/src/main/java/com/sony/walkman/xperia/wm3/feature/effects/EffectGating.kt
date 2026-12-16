package com.sony.walkman.xperia.wm3.feature.effects

import android.os.Build

object EffectGating {
    /**
     * Sony-only DSP paths (IzmAudioManager / vendor HAL) are not available on generic Android
     * devices. Detection is conservative: only real Sony firmware exposes these capabilities,
     * and on stock Android all Sony-only effect entries are hidden/disabled.
     */
    val isSonyDevice: Boolean =
        Build.MANUFACTURER.equals("Sony", ignoreCase = true) &&
            System.getProperty("ro.semc.product.name") != null

    val soundEffectsAvailable: Boolean get() = isSonyDevice

    val dacAvailable: Boolean get() = false
    val usbDacAvailable: Boolean get() = false
}
