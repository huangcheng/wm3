package com.sony.walkman.xperia.wm3.feature.player

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.playback.InputFormatInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Codec ids as stored by the scanner: 1 FLAC, 2 ALAC, 3 DSD, 4 MP3, 5 AAC, 0 unknown. */
object CassetteTapeType {
    private const val MAX_BITRATE_CHF = 128_000
    private const val MAX_BITRATE_BHF = 160_000
    private const val MAX_BITRATE_AHF = 256_000

    /** Port of CassetteTapeParts.calculateCassetteTapeImage. */
    fun bodyImage(track: TrackEntity, hiRes: Boolean): Int {
        val fmt = InputFormatInfo.from(track)
        if (hiRes) {
            return when (fmt.codec) {
                1, 2 -> R.drawable.ic_audio_play_cassette_metal_picture
                3 -> R.drawable.ic_audio_play_cassette_metal_master_picture
                else -> R.drawable.ic_audio_play_cassette_chf_picture
            }
        }
        return when (fmt.codec) {
            1, 2 -> R.drawable.ic_audio_play_cassette_ucx_picture
            3 -> R.drawable.ic_audio_play_cassette_chf_picture
            0 -> R.drawable.ic_audio_play_cassette_chf_picture
            4, 5 -> when {
                fmt.bitrate <= MAX_BITRATE_CHF -> R.drawable.ic_audio_play_cassette_chf_picture
                fmt.bitrate <= MAX_BITRATE_BHF -> R.drawable.ic_audio_play_cassette_bhf_picture
                fmt.bitrate <= MAX_BITRATE_AHF -> R.drawable.ic_audio_play_cassette_ahf_picture
                else -> R.drawable.ic_audio_play_cassette_jhf_picture
            }
            else -> R.drawable.ic_audio_play_cassette_chf_picture
        }
    }

    /** Port of CassetteTapeAxis.setAxisImage: which reel set matches the body. */
    fun reelSet(bodyRes: Int): ReelSet = when (bodyRes) {
        R.drawable.ic_audio_play_cassette_metal_master_picture -> ReelSet.METAL_MASTER
        R.drawable.ic_audio_play_cassette_chf_picture -> ReelSet.CHF
        else -> ReelSet.OTHER
    }

    /** Port of CassetteTapeTitleAndArtistDataParts frame/baselines per body type. */
    fun labelFrame(bodyRes: Int): LabelSpec = when (bodyRes) {
        R.drawable.ic_audio_play_cassette_metal_master_picture ->
            LabelSpec(Rect(162, 837, 239, 1755), titleBaseline = 62, artistBaseline = 62, textSize = 60.75f)
        R.drawable.ic_audio_play_cassette_metal_picture ->
            LabelSpec(Rect(99, 1637 - 1538, 261, 1637), titleBaseline = 62, artistBaseline = 146, textSize = 60.75f)
        R.drawable.ic_audio_play_cassette_ucx_picture, R.drawable.ic_audio_play_cassette_ucx_s_picture ->
            LabelSpec(Rect(180, 324, 309, 1722), titleBaseline = 50, artistBaseline = 122, textSize = 47.25f)
        else ->
            LabelSpec(Rect(171, 302, 333, 1742), titleBaseline = 62, artistBaseline = 136, textSize = 60.75f)
    }

    enum class ReelSet(val frameNames: List<String>) {
        CHF((0..56).map { reelName("chf", it) }),
        METAL_MASTER((0..56).map { reelName("metal_master", it) }),
        OTHER((0..56).map { reelName("other", it) }),
    }

    fun reelResId(context: android.content.Context, set: ReelSet, frame: Int): Int =
        context.resources.getIdentifier(set.frameNames[frame.coerceIn(0, 56)], "drawable", context.packageName)

    private fun reelName(type: String, index: Int): String =
        "ic_audio_play_tape_reel_${type}_${"%02d".format(index.coerceIn(0, 56))}"

    data class LabelSpec(val frame: Rect, val titleBaseline: Int, val artistBaseline: Int, val textSize: Float)
}

private class TapeAssets(
    val body: Bitmap,
    val reels: Array<Bitmap?>,
    val reelSet: CassetteTapeType.ReelSet,
)

private suspend fun loadAssets(context: android.content.Context, track: TrackEntity, hiRes: Boolean): TapeAssets =
    withContext(Dispatchers.IO) {
        val bodyRes = CassetteTapeType.bodyImage(track, hiRes)
        val body = BitmapFactory.decodeResource(context.resources, bodyRes)
        val set = CassetteTapeType.reelSet(bodyRes)
        TapeAssets(body, arrayOfNulls(set.frameNames.size), set)
    }

private suspend fun ensureFrames(context: android.content.Context, assets: TapeAssets, frame: Int) {
    withContext(Dispatchers.IO) {
        for (i in listOf(frame, (frame + 1) % assets.reelSet.frameNames.size)) {
            if (assets.reels[i] == null) {
                assets.reels[i] = BitmapFactory.decodeResource(context.resources, CassetteTapeType.reelResId(context, assets.reelSet, i))
            }
        }
    }
}

/**
 * Cassette tape playback screen ported from the original CassetteTapeFragment/CassetteTapeParts:
 * 1080x1920 canvas, body bitmap stretched to the frame, reel overlay in Rect(360,429,622,1617)
 * stepping through 57 frames (3000 ms per revolution while playing, 1000 ms on FF/REW),
 * vertical (rotated -90) uppercase title and artist in the label area.
 */
@Composable
fun CassetteTapeScreen(
    track: TrackEntity,
    hiRes: Boolean,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
) {
    val context = LocalContext.current
    var assets by remember(track?.id) { mutableStateOf<TapeAssets?>(null) }
    var frame by remember { mutableIntStateOf(0) }
    var frameBitmap by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(track?.id, hiRes) {
        frame = 0
        frameBitmap = null
        assets = loadAssets(context, track, hiRes)
    }
    LaunchedEffect(assets, isPlaying) {
        val a = assets ?: return@LaunchedEffect
        ensureFrames(context, a, frame)
        frameBitmap = a.reels[frame]
        while (true) {
            if (isPlaying) {
                // 57 frames over 3000 ms = one revolution per 3 s
                delay(3000L / 57)
                frame = (frame + 1) % a.reelSet.frameNames.size
                ensureFrames(context, a, frame)
                frameBitmap = a.reels[frame]
            } else {
                delay(100)
            }
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(ComposeColor.Black)
            .clickable { onTap() },
    ) {
        val a = assets
        if (a != null) {
            Canvas(Modifier.fillMaxSize()) {
                val canvas = drawContext.canvas.nativeCanvas
                val scale = minOf(size.width / 1080f, size.height / 1920f)
                val dx = (size.width - 1080f * scale) / 2f
                val dy = (size.height - 1920f * scale) / 2f
                canvas.save()
                canvas.translate(dx, dy)
                canvas.scale(scale, scale)
                // Body (CassetteTapeBodyParts.FRAME = 0,0,1080,1920)
                canvas.drawBitmap(a.body, null, Rect(0, 0, 1080, 1920), null)
                // Reels (CassetteTapeAxis.FRAME = 360,429,622,1617)
                frameBitmap?.let { canvas.drawBitmap(it, null, Rect(360, 429, 622, 1617), null) }
                // Title + artist, rotated -90, drawn from frame bottom-left upward
                val spec = CassetteTapeType.labelFrame(CassetteTapeType.bodyImage(track, hiRes))
                val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = 0xDE000000.toInt()
                    textAlign = Paint.Align.LEFT
                    textSize = spec.textSize
                    typeface = Typeface.create(null, 500, false)
                }
                drawVerticalLabel(canvas, paint, spec, track.title ?: track.displayName, spec.titleBaseline)
                drawVerticalLabel(canvas, paint, spec, track.artist.orEmpty(), spec.artistBaseline)
                canvas.restore()
            }
        }
    }
}

private fun drawVerticalLabel(canvas: Canvas, paint: Paint, spec: CassetteTapeType.LabelSpec, text: String, baseline: Int) {
    val max = spec.frame.height().toFloat()
    val upper = text.uppercase()
    val ellipsized = android.text.TextUtils.ellipsize(upper, android.text.TextPaint(paint), max, android.text.TextUtils.TruncateAt.END).toString()
    canvas.save()
    canvas.translate(spec.frame.left.toFloat(), spec.frame.bottom.toFloat())
    canvas.rotate(-90f)
    canvas.drawText(ellipsized, 0f, baseline.toFloat(), paint)
    canvas.restore()
}
