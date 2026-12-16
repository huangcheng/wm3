package com.sony.walkman.xperia.wm3.feature.player

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.drawableToBitmap

/** Frames of btn_audio_play_pause_normal_01..19 (01 = play, 19 = pause). */
private val PLAY_PAUSE_FRAMES: List<Int> = (1..19).map { i ->
    val clamped = i.coerceIn(1, 19)
    when (clamped) {
        1 -> R.drawable.btn_audio_play_pause_normal_01
        2 -> R.drawable.btn_audio_play_pause_normal_02
        3 -> R.drawable.btn_audio_play_pause_normal_03
        4 -> R.drawable.btn_audio_play_pause_normal_04
        5 -> R.drawable.btn_audio_play_pause_normal_05
        6 -> R.drawable.btn_audio_play_pause_normal_06
        7 -> R.drawable.btn_audio_play_pause_normal_07
        8 -> R.drawable.btn_audio_play_pause_normal_08
        9 -> R.drawable.btn_audio_play_pause_normal_09
        10 -> R.drawable.btn_audio_play_pause_normal_10
        11 -> R.drawable.btn_audio_play_pause_normal_11
        12 -> R.drawable.btn_audio_play_pause_normal_12
        13 -> R.drawable.btn_audio_play_pause_normal_13
        14 -> R.drawable.btn_audio_play_pause_normal_14
        15 -> R.drawable.btn_audio_play_pause_normal_15
        16 -> R.drawable.btn_audio_play_pause_normal_16
        17 -> R.drawable.btn_audio_play_pause_normal_17
        18 -> R.drawable.btn_audio_play_pause_normal_18
        else -> R.drawable.btn_audio_play_pause_normal_19
    }
}

/**
 * Play/pause button ported from BasicPlayerControlsPresenter + MiniPlayerPlayPauseControlPresenter:
 * - frame 01 when paused, frame 19 when playing
 * - on state change plays the original morph: play_to_pause (01..19) or pause_to_play (19..01),
 *   19 frames x 20 ms (AnimationDrawable), skipped when the state is unchanged
 * - ImageButtonStyle: oval ripple (?colorControlHighlight) on press, tint primary_disable,
 *   alpha 1.0 when a track exists and 0.38 when the queue is empty (disabled)
 */
@Composable
fun PlayPauseButton(
    isPlaying: Boolean,
    enabled: Boolean,
    contentDescriptionRes: Int,
    size: Dp,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val context = LocalContext.current
    val frames = remember(context) { PLAY_PAUSE_FRAMES.map { drawableToBitmap(context, it) } }
    var frame by remember { mutableIntStateOf(if (isPlaying) 18 else 0) }
    val progress = remember { Animatable(if (isPlaying) 18f else 0f) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    LaunchedEffect(isPlaying) {
        val target = if (isPlaying) 18f else 0f
        if (progress.value != target) {
            progress.animateTo(target, animationSpec = tween(durationMillis = 19 * 20, easing = LinearEasing))
        }
    }
    frame = progress.value.toInt().coerceIn(0, 18)

    Box(
        modifier
            .size(size)
            .alpha(if (enabled) 1f else 0.38f)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled) { onClick() }
            .drawWithContent {
                // Oval ripple pressed feedback (ripple_oval_colorcontrolhighlight)
                if (pressed) {
                    val r = this.size.minDimension / 2f
                    drawCircle(color = Color(0x33FFFFFF), radius = r)
                    drawCircle(color = Color(0x66FFFFFF), radius = r, style = Stroke(width = 2.dp.toPx()))
                }
                drawContent()
            },
        contentAlignment = Alignment.Center,
    ) {
        frames[frame]?.let { bmp ->
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = stringResource(contentDescriptionRes),
                modifier = Modifier.size(size),
            )
        }
    }
}
