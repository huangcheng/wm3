package com.sony.walkman.xperia.wm3.feature.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll

import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.RepeatMode
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.playback.InputFormatInfo
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.core.playback.lyrics.LyricContent
import com.sony.walkman.xperia.wm3.core.playback.lyrics.LyricParser
import com.sony.walkman.xperia.wm3.core.playback.lyrics.LyricsProvider
import com.sony.walkman.xperia.wm3.core.ui.art.CoverArtLoader
import com.sony.walkman.xperia.wm3.core.ui.art.PaletteColorPicker
import com.sony.walkman.xperia.wm3.ui.WmImage
import com.sony.walkman.xperia.wm3.feature.library.WmDialogPanel
import com.sony.walkman.xperia.wm3.feature.library.WmMenuRow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

@Composable
fun PlayerScreen(
    controller: PlayerController,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenQueue: () -> Unit = {},
    onOpenMetaSearch: () -> Unit = {},
) {
    val state by controller.state.collectAsState()
    val track = state.track
    val context = androidx.compose.ui.platform.LocalContext.current
    val lyricsProvider = remember { LyricsProvider(context) }
    var bitmap by remember(track?.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var pickedColor by remember(track?.id) { mutableStateOf(0xFF101010.toInt()) }
    var lyrics by remember(track?.id) { mutableStateOf<LyricContent>(LyricContent.NoLyric) }
    var showLyrics by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var showCassette by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(!prefs.musicPlayerHelpShown) }
    // Original: "Play on cassette tape screen" shows the tape after a period of no interaction.
    var lastInteraction by remember { mutableStateOf(System.currentTimeMillis()) }
    var menuOpen by remember { mutableStateOf(false) }
    var seeking by remember { mutableStateOf(false) }
    var seekValue by remember { mutableStateOf(0f) }

    LaunchedEffect(track?.id) {
        val t = track
        if (t != null) {
            val (bmp, col, lyr) = withContext(Dispatchers.IO) {
                val b = CoverArtLoader.load(t)
                val c = if (b != null) PaletteColorPicker.pick(b, 0xFF101010.toInt()) else 0xFF101010.toInt()
                val l = lyricsProvider.load(t)
                Triple(b, c, l)
            }
            bitmap = bmp
            pickedColor = col
            lyrics = lyr
        } else {
            bitmap = null
            lyrics = LyricContent.NoLyric
        }
    }

    val fmt = track?.let { InputFormatInfo.from(it) }


    LaunchedEffect(prefs.cassetteMode, state.isPlaying, track?.id, showLyrics, showInfo) {
        if (!prefs.cassetteMode || !state.isPlaying || showLyrics || showInfo) return@LaunchedEffect
        while (true) {
            delay(15_000)
            if (System.currentTimeMillis() - lastInteraction >= 15_000) {
                showCassette = true
                break
            }
        }
    }

    val density = androidx.compose.ui.platform.LocalDensity.current
    val controlsZonePx = with(density) { 160.dp.toPx() }
    val rootHeightPx = with(density) { 2400.dp.toPx() }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                var startX = 0f
                var startY = 0f
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    startX = down.position.x
                    startY = down.position.y
                    var up = down
                    do {
                        val event = awaitPointerEvent()
                        up = event.changes.first()
                    } while (up.pressed)
                    val dx = up.position.x - startX
                    val dy = up.position.y - startY
                    val threshold = 120f
                    if (abs(dx) > abs(dy) && abs(dx) > threshold) {
                        if (dy < 0) {
                            if (dx > 0) controller.previous() else controller.next()
                        }
                    } else if (abs(dy) > threshold) {
                        if (dy < 0) onOpenSettings() else onBack()
                    }
                }
            },
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color(pickedColor).copy(alpha = 0.25f)),
        )
        Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)) {
            // App bar area 56dp: format text left, action items right
            Row(
                Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = formatFormatLine(fmt),
                    color = Color(0xFFEDD18E),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f).padding(start = 6.dp),
                )
                if (fmt?.isHiRes == true) {
                    WmImage(
                        resId = R.drawable.ic_audio_play_hr_mark,
                        contentDescription = stringResource(R.string.ID500077),
                        modifier = Modifier.size(28.dp, 24.dp),
                    )
                }
                Text("0", color = Color.White, fontSize = 14.sp, modifier = Modifier.padding(horizontal = 12.dp))
                WmImage(
                    resId = R.mipmap.btn_option_normal,
                    contentDescription = stringResource(R.string.ID500019),
                    modifier = Modifier.size(48.dp).clickable { menuOpen = true }.padding(12.dp),
                )
            }
            if (menuOpen) {
                WmDialogPanel(title = null, onDismiss = { menuOpen = false }) {
                    WmMenuRow(stringResource(R.string.ID500019)) { menuOpen = false; onOpenSettings() }
                    WmMenuRow(stringResource(R.string.ID520024)) { menuOpen = false }
                    WmMenuRow(stringResource(R.string.ID560008)) { menuOpen = false; onOpenMetaSearch() }
                    WmMenuRow(stringResource(R.string.ID520010)) { menuOpen = false; onOpenQueue() }
                    WmMenuRow(stringResource(R.string.ID510005)) { menuOpen = false; showCassette = true; showLyrics = false; showInfo = false }
                    WmMenuRow(stringResource(R.string.ID500021)) { menuOpen = false; showInfo = true; showLyrics = false; showCassette = false }
                    WmMenuRow(stringResource(R.string.ID500062)) { menuOpen = false; showLyrics = true; showInfo = false; showCassette = false }
                    WmMenuRow(stringResource(R.string.ID500016)) { menuOpen = false }
                    WmMenuRow(stringResource(R.string.ID500060)) { menuOpen = false }
                }
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    showLyrics -> LyricDisplay(
                        lyrics = lyrics,
                        positionMs = state.positionMs,
                        modifier = Modifier.fillMaxSize(),
                    )
                    showInfo -> Column(
                        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    ) {
                        InfoLine(stringResource(R.string.ID500021), track?.title ?: track?.displayName.orEmpty())
                        InfoLine("Artist", track?.artist.orEmpty())
                        InfoLine("Album", track?.album.orEmpty())
                        InfoLine("Format", "${fmt?.codecName.orEmpty()} ${fmt?.sampleRate ?: 0}Hz ${fmt?.bitsPerSample ?: 0}bit ${fmt?.bitrate ?: 0}kbps")
                        InfoLine("Hi-Res", if (fmt?.isHiRes == true) stringResource(R.string.ID500004) else stringResource(R.string.ID500005))
                        InfoLine("Path", track?.data.orEmpty())
                    }
                    else -> {
                        val bmp = bitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = stringResource(R.string.ID510002),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                            )
                        } else {
                            WmImage(
                                resId = R.drawable.ic_audio_play_substitute_jacket_no_track_picture,
                                contentDescription = stringResource(R.string.ID510002),
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                                contentScale = ContentScale.Crop,
                            )
                        }
                    }
                }
            }

            // Metadata 96dp: title centered + favorite star right
            Box(Modifier.fillMaxWidth().height(96.dp)) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = track?.title ?: track?.displayName.orEmpty(),
                        color = Color.White,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Light,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                    Text(
                        text = track?.artist.orEmpty(),
                        color = Color(0xB3FFFFFF),
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = track?.album.orEmpty(),
                        color = Color(0xB3FFFFFF),
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                WmImage(
                    resId = if (track?.isFavorite == 1) R.drawable.btn_audio_play_favorite_on_normal else R.drawable.btn_audio_play_favorite_off_normal,
                    contentDescription = stringResource(R.string.ID520046),
                    modifier = Modifier.align(Alignment.TopEnd).padding(end = 4.dp).size(48.dp).clickable { controller.toggleFavorite() }.padding(12.dp),
                )
            }

            // Seek bar block
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(formatDuration(state.positionMs), color = Color.White, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = if (state.queue.isNotEmpty()) "${state.queueIndex + 1}/${state.queue.size}" else "",
                        color = Color.White,
                        fontSize = 12.sp,
                    )
                    Spacer(Modifier.weight(1f))
                    Text(formatDuration(state.durationMs), color = Color.White, fontSize = 12.sp)
                }
                WmSeekBar(
                    progress = if (seeking) seekValue else {
                        if (state.durationMs > 0) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
                    },
                    onProgressChange = {
                        seeking = true
                        seekValue = it
                    },
                    onProgressCommit = {
                        if (state.durationMs > 0) controller.seekTo((seekValue * state.durationMs).toLong())
                        seeking = false
                    },
                )
            }

            // Basic player controls 64dp
            Row(
                Modifier.fillMaxWidth().height(64.dp).padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    WmImage(
                        resId = if (state.shuffleMode) R.drawable.basic_player_shuffle_on_button else R.drawable.basic_player_shuffle_off_button,
                        contentDescription = null,
                        modifier = Modifier.size(42.dp).clickable { controller.toggleShuffle() }.padding(6.dp),
                    )
                }
                WmImage(
                    resId = R.drawable.prev_button,
                    contentDescription = stringResource(R.string.ID510006),
                    modifier = Modifier.size(48.dp).clickable { controller.previous() }.padding(4.dp),
                )
                WmImage(
                    resId = R.drawable.play_button,
                    contentDescription = stringResource(if (state.isPlaying) R.string.ID510001 else R.string.ID510000),
                    modifier = Modifier.size(64.dp).clickable { controller.togglePlayPause() }.padding(4.dp),
                )
                WmImage(
                    resId = R.drawable.next_button,
                    contentDescription = stringResource(R.string.ID510007),
                    modifier = Modifier.size(48.dp).clickable { controller.next() }.padding(4.dp),
                )
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    WmImage(
                        resId = when (state.repeatMode) {
                            RepeatMode.OFF -> R.drawable.basic_player_repeat_off_button
                            RepeatMode.ALL -> R.drawable.basic_player_repeat_all_button
                            RepeatMode.ONE -> R.drawable.basic_player_repeat_one_button
                        },
                        contentDescription = null,
                        modifier = Modifier.size(42.dp).clickable { controller.cycleRepeat() }.padding(6.dp),
                    )
                }
            }
        }
        if (showHelp) {
            com.sony.walkman.xperia.wm3.feature.library.MusicPlayerHelpGuideOverlay(
                onClose = {
                    showHelp = false
                    prefs.musicPlayerHelpShown = true
                },
            )
        }
        if (showCassette && track != null) {
            CassetteTapeScreen(
                track = track,
                hiRes = fmt?.isHiRes == true,
                isPlaying = state.isPlaying,
                modifier = Modifier.fillMaxSize(),
                onTap = {
                    showCassette = false
                    lastInteraction = System.currentTimeMillis()
                },
            )
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = Color(0xFF99FFFFFF), fontSize = 14.sp, modifier = Modifier.width(90.dp))
        Text(value, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
    }
}

/**
 * Original seek bar: system SeekBar with SeekBarStyle (progressTint White0, thumbTint LightGray)
 * -> 2dp track (white active / #555555 inactive) and a 12dp round thumb, full-width with 16dp sides.
 */
@Composable
private fun WmSeekBar(
    progress: Float,
    onProgressChange: (Float) -> Unit,
    onProgressCommit: () -> Unit,
) {
    var widthPx by remember { mutableStateOf(0) }
    val barHeight = 40.dp
    Box(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(barHeight)
            .pointerInput(widthPx) {
                detectTapGestures { offset ->
                    if (widthPx > 0) {
                        onProgressChange((offset.x / widthPx).coerceIn(0f, 1f))
                        onProgressCommit()
                    }
                }
            }
            .pointerInput(widthPx) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        if (widthPx > 0) onProgressChange((offset.x / widthPx).coerceIn(0f, 1f))
                    },
                    onHorizontalDrag = { change, _ ->
                        if (widthPx > 0) onProgressChange((change.position.x / widthPx).coerceIn(0f, 1f))
                    },
                    onDragEnd = { onProgressCommit() },
                    onDragCancel = { onProgressCommit() },
                )
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Canvas(Modifier.fillMaxWidth().height(barHeight).onSizeChanged { widthPx = it.width }) {
            val cy = size.height / 2f
            val trackH = 2.dp.toPx()
            val thumbR = 6.dp.toPx()
            val left = thumbR
            val right = size.width - thumbR
            val usable = right - left
            val x = left + usable * progress.coerceIn(0f, 1f)
            // inactive track
            drawRoundRect(
                color = Color(0xFF555555),
                topLeft = Offset(left, cy - trackH / 2f),
                size = Size(usable, trackH),
                cornerRadius = CornerRadius(trackH / 2f),
            )
            // active track
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(left, cy - trackH / 2f),
                size = Size((x - left).coerceAtLeast(0f), trackH),
                cornerRadius = CornerRadius(trackH / 2f),
            )
            // thumb
            drawCircle(color = Color(0xFFD3D3D3), radius = thumbR, center = Offset(x, cy))
        }
    }
}

private fun formatFormatLine(fmt: InputFormatInfo?): String {
    if (fmt == null) return ""
    val codec = when (fmt.codec) {
        1, 2, 3 -> "PCM"
        else -> fmt.codecName
    }
    val rate = if (fmt.sampleRate > 0) {
        val khz = fmt.sampleRate / 1000.0
        if (khz == khz.toLong().toDouble()) "${khz.toLong()} kHz" else "%.1f kHz".format(khz)
    } else ""
    val bits = if (fmt.bitsPerSample > 0) "${fmt.bitsPerSample} bit" else ""
    return when {
        rate.isNotEmpty() && bits.isNotEmpty() -> "$codec $rate / $bits"
        rate.isNotEmpty() -> "$codec $rate"
        else -> codec
    }
}

@Composable
fun LyricDisplay(lyrics: LyricContent, positionMs: Long, modifier: Modifier = Modifier) {
    when (lyrics) {
        is LyricContent.NoLyric -> Box(modifier, contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.ID500506), color = Color(0xFF99FFFFFF), fontSize = 16.sp)
        }
        is LyricContent.Invalid -> Box(modifier, contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.ID500507), color = Color(0xFF99FFFFFF), fontSize = 16.sp)
        }
        is LyricContent.Async -> Column(
            modifier.verticalScroll(rememberScrollState()).padding(16.dp),
        ) {
            lyrics.lines.forEach { line ->
                Text(line, color = Color.White, fontSize = 18.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
            }
        }
        is LyricContent.Sync -> {
            val current = LyricParser.indexAt(lyrics.lines, positionMs)
            Column(
                modifier.verticalScroll(rememberScrollState()).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                lyrics.lines.forEachIndexed { index, line ->
                    Text(
                        text = line.text,
                        color = if (index == current) Color.White else Color(0x66FFFFFF),
                        fontSize = if (index == current) 20.sp else 16.sp,
                        fontWeight = if (index == current) FontWeight.Medium else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    )
                }
            }
        }
    }
}

internal fun formatDuration(ms: Long): String {
    if (ms <= 0) return "0:00"
    val totalSec = ms / 1000
    return "%02d:%02d".format(totalSec / 60, totalSec % 60)
}

