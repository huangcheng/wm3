package com.sony.walkman.xperia.wm3.feature.effects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar

@Composable
fun EffectsScreen(onBack: () -> Unit) {
    // Original Sound adjustment screen is a ViewPager-hosted page: the page itself must not consume
    // vertical drags, so the cruciform pager can swipe back down to the Playback screen.
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = "Sound adjustment", showVolume = false)
        if (!EffectGating.soundEffectsAvailable) {
            LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
                item {
                    Text(
                        text = "Sound adjustment features (Equalizer, DSEE AI, DSD Remastering, ClearAudio+, " +
                            "DC Phase Linearizer, Vinyl Processor, Dynamic Normalizer, Source Direct, DAC mode, " +
                            "USB/BT output) require Sony Walkman/Xperia audio firmware and are not available on this device.",
                        color = Color(0xFF99FFFFFF),
                        fontSize = 14.sp,
                    )
                }
                item { Spacer(Modifier.height(16.dp)) }
                item { DisabledEffectRow(stringResource(R.string.ID500060)) }
                item { DisabledEffectRow("Equalizer") }
                item { DisabledEffectRow("DSEE AI") }
                item { DisabledEffectRow("DSD Remastering") }
                item { DisabledEffectRow("ClearAudio+") }
                item { DisabledEffectRow("DC Phase Linearizer") }
                item { DisabledEffectRow("Vinyl Processor") }
                item { DisabledEffectRow("Dynamic Normalizer") }
                item { DisabledEffectRow("Source Direct") }
                item { DisabledEffectRow("USB DAC") }
            }
        }
    }
}

@Composable
private fun DisabledEffectRow(title: String) {
    Text(
        text = title,
        color = Color(0xFF555555),
        fontSize = 16.sp,
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
    )
}
