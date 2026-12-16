package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.core.ui.art.CoverArtLoader
import com.sony.walkman.xperia.wm3.ui.WmImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Mini player matching original mini_player.xml (sw360dp) + mini_player_content_info_view.xml:
 * total 72dp; progress bar 2dp at top spanning full width; cover 64dp at start with 8dp top margin;
 * text block from x=72dp to x=340dp (marginStart 8dp, marginEnd 16dp) centered: title 18sp primary
 * at 12.6dp from top (single line marquee), artist 14sp #B3FFFFFF 4dp below;
 * play/pause 48dp at end with 8dp end margin and 8dp bottom margin.
 */
@Composable
fun MiniPlayer(
    controller: PlayerController,
    onOpenPlayer: () -> Unit,
) {
    val state by controller.state.collectAsState()
    val track = state.track
    val progress = if (state.durationMs > 0) (state.positionMs.toFloat() / state.durationMs).coerceIn(0f, 1f) else 0f

    Column(
        Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color.Black)
            .clickable { onOpenPlayer() },
    ) {
        // Progress bar: 2dp, track #999999, progress White0
        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFF999999))) {
            Box(Modifier.fillMaxWidth(progress).height(2.dp).background(Color.White))
        }
        Box(Modifier.fillMaxWidth().weight(1f)) {
            MiniPlayerArt(track)
            // Text block: constrained between cover (ends at 64dp) + 8dp and play button (48dp + 8dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(start = 72.dp, end = 72.dp, top = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                if (track == null) {
                    Text(
                        text = stringResource(R.string.ID500008),
                        color = Color(0xFF99FFFFFF),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Light,
                    )
                } else {
                    Text(
                        text = track.title ?: track.displayName,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth().basicMarquee(iterations = 2),
                    )
                    Text(
                        text = track.artist.orEmpty(),
                        color = Color(0xB3FFFFFF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Light,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    )
                }
            }
            WmImage(
                resId = if (state.isPlaying) R.drawable.btn_audio_miniplayer_play_pause_normal_02 else R.drawable.btn_audio_miniplayer_play_pause_normal_01,
                contentDescription = stringResource(if (state.isPlaying) R.string.ID510001 else R.string.ID510000),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 8.dp, bottom = 8.dp)
                    .size(48.dp)
                    .clickable {
                        controller.togglePlayPause()
                    },
            )
        }
    }
}

@Composable
fun MiniPlayerArt(track: TrackEntity?) {
    var bitmap by remember(track?.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(track?.id) {
        bitmap = if (track == null) null else withContext(Dispatchers.IO) { CoverArtLoader.load(track) }
    }
    Box(Modifier.padding(top = 8.dp).size(64.dp).background(Color(0xFF262626))) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = androidx.compose.ui.res.painterResource(R.drawable.ic_audio_play_substitute_jacket_no_track_picture),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
