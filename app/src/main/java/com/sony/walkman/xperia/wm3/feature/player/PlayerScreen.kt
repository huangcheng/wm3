package com.sony.walkman.xperia.wm3.feature.player

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.RepeatMode
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.playback.InputFormatInfo
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.core.playback.lyrics.LyricContent
import com.sony.walkman.xperia.wm3.core.playback.lyrics.LyricParser
import com.sony.walkman.xperia.wm3.core.playback.lyrics.LyricsProvider
import com.sony.walkman.xperia.wm3.core.ui.art.CoverArtLoader
import com.sony.walkman.xperia.wm3.core.ui.art.PaletteColorPicker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun PlayerScreen(
    controller: PlayerController,
    prefs: AppPreferences,
    onBack: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val state by controller.state.collectAsState()
    val track = state.track
    val context = androidx.compose.ui.platform.LocalContext.current
    val lyricsProvider = remember { LyricsProvider(context) }
    var bitmap by remember(track?.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
    var pickedColor by remember(track?.id) { mutableStateOf(Color(0xFF101010)) }
    var lyrics by remember(track?.id) { mutableStateOf<LyricContent>(LyricContent.NoLyric) }
    var showLyrics by remember { mutableStateOf(false) }
    var showInfo by remember { mutableStateOf(false) }
    var showCassette by remember { mutableStateOf(prefs.cassetteMode) }
    var menuOpen by remember { mutableStateOf(false) }
    var seeking by remember { mutableStateOf(false) }
    var seekValue by remember { mutableStateOf(0f) }
    val scrollState = rememberScrollState()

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
            pickedColor = Color(col)
            lyrics = lyr
        } else {
            bitmap = null
            lyrics = LyricContent.NoLyric
        }
    }

    val fmt = track?.let { InputFormatInfo.from(it) }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount > 20f) onBack()
                }
            },
    ) {
        Column(
            Modifier
                .fillMaxSize(),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WmImage(
 resId = android.R.drawable.ic_media_previous,
 contentDescription = "Back",
 modifier = Modifier
                        .size(48.dp)
                        .clickable { onBack() }
                        .padding(12.dp
 )                )
                Text(
                    text = stringResource(R.string.ID520000),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                WmImage(
 resId = R.mipmap.btn_option_normal,
 contentDescription = stringResource(R.string.ID500019),
 modifier = Modifier
                        .size(48.dp)
                        .clickable { menuOpen = true }
                        .padding(12.dp
 )                )
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID500019)) },
                        onClick = { menuOpen = false; onOpenSettings() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID510005)) },
                        onClick = { menuOpen = false; showCassette = true; prefs.cassetteMode = true },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID500021)) },
                        onClick = { menuOpen = false; showInfo = true; showLyrics = false },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID500062)) },
                        onClick = { menuOpen = false; showLyrics = true; showInfo = false },
                    )
                }
            }

            if (showCassette) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    WmImage(
 resId = R.drawable.ic_audio_play_substitute_jacket_no_track_picture,
 contentDescription = null,
 modifier = Modifier.size(180.dp).clickable { showCassette = false },
 )
                }
            } else if (showLyrics) {
                LyricDisplay(
                    lyrics = lyrics,
                    positionMs = state.positionMs,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                )
            } else if (showInfo) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(16.dp),
                ) {
                    InfoLine(stringResource(R.string.ID500021), track?.title ?: track?.displayName.orEmpty())
                    InfoLine("Artist", track?.artist.orEmpty())
                    InfoLine("Album", track?.album.orEmpty())
                    InfoLine("Format", "${fmt?.codecName.orEmpty()} ${fmt?.sampleRate ?: 0}Hz ${fmt?.bitsPerSample ?: 0}bit ${fmt?.bitrate ?: 0}kbps")
                    InfoLine("Hi-Res", if (fmt?.isHiRes == true) stringResource(R.string.ID500004) else stringResource(R.string.ID500005))
                    InfoLine("Path", track?.data.orEmpty())
                }
            } else {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        Modifier
                            .size(200.dp)
                            .background(Color(0xFF1A1A1A), androidx.compose.foundation.shape.RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        val bmp = bitmap
                        if (bmp != null) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = stringResource(R.string.ID510002),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(184.dp),
                            )
                        } else {
                            WmImage(
 resId = R.drawable.ic_audio_play_substitute_jacket_no_track_picture,
 contentDescription = stringResource(R.string.ID510002),
 contentScale = ContentScale.Crop,
 modifier = Modifier.size(184.dp)
 )
                        }
                    }
                }
            }

            // Metadata block
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = formatQualityLine(fmt),
                        color = Color.White,
                        fontSize = 12.sp,
                    )
                    if (fmt?.isHiRes == true) {
                        Spacer(Modifier.width(4.dp))
                        WmImage(
 resId = R.drawable.ic_audio_play_hr_mark,
 contentDescription = stringResource(R.string.ID500077),
 modifier = Modifier.size(24.dp, 14.dp
 )                        )
                    }
                }
                Text(
                    text = track?.title ?: track?.displayName.orEmpty(),
                    color = Color.White,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Light,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 40.dp),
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

            // Seek bar
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(formatDuration(state.positionMs), color = Color.White, fontSize = 12.sp)
                    Spacer(Modifier.weight(1f))
                    Text(formatDuration(state.durationMs), color = Color.White, fontSize = 12.sp)
                }
                Slider(
                    value = if (seeking) seekValue else {
                        if (state.durationMs > 0) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f
                    },
                    onValueChange = {
                        seeking = true
                        seekValue = it
                    },
                    onValueChangeFinished = {
                        if (state.durationMs > 0) controller.seekTo((seekValue * state.durationMs).toLong())
                        seeking = false
                    },
                )
            }

            // Controls
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                WmImage(
                    resId = if (state.shuffleMode) R.drawable.basic_player_shuffle_on_button else R.drawable.basic_player_shuffle_off_button,
                    contentDescription = null,
                    modifier = Modifier.size(42.dp).clickable { controller.toggleShuffle() }.padding(6.dp),
                )
                Spacer(Modifier.width(10.dp))
                WmImage(
 resId = R.drawable.prev_button,
 contentDescription = stringResource(R.string.ID510006),
 modifier = Modifier.size(42.dp).clickable { controller.previous() }.padding(4.dp
 )                )
                Spacer(Modifier.width(15.dp))
                WmImage(
 resId = R.drawable.play_button,
 contentDescription = stringResource(if (state.isPlaying) R.string.ID510001 else R.string.ID510000),
 modifier = Modifier.size(54.dp).clickable { controller.togglePlayPause() }.padding(4.dp
 )                )
                Spacer(Modifier.width(15.dp))
                WmImage(
 resId = R.drawable.next_button,
 contentDescription = stringResource(R.string.ID510007),
 modifier = Modifier.size(42.dp).clickable { controller.next() }.padding(4.dp
 )                )
                Spacer(Modifier.width(10.dp))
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
}

@Composable
private fun InfoLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = Color(0xFF99FFFFFF), fontSize = 14.sp, modifier = Modifier.width(90.dp))
        Text(value, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
    }
}

private fun formatQualityLine(fmt: InputFormatInfo?): String {
    if (fmt == null) return ""
    val rate = if (fmt.sampleRate > 0) "${fmt.sampleRate / 1000.0}kHz" else ""
    return listOf(fmt.codecName, rate, if (fmt.bitsPerSample > 0) "${fmt.bitsPerSample}bit" else "").filter { it.isNotEmpty() }.joinToString(" ")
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
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}
