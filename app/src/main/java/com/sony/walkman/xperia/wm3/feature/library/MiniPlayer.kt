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
        Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFF333333))) {
            Box(Modifier.fillMaxWidth(progress).height(2.dp).background(Color.White))
        }
        Row(
            Modifier.fillMaxWidth().height(70.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MiniPlayerArt(track)
            Column(
                Modifier.weight(1f).padding(horizontal = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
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
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            WmImage(
                resId = if (state.isPlaying) R.drawable.btn_audio_miniplayer_play_pause_normal_02 else R.drawable.btn_audio_miniplayer_play_pause_normal_01,
                contentDescription = stringResource(if (state.isPlaying) R.string.ID510001 else R.string.ID510000),
                modifier = Modifier.padding(end = 8.dp).size(48.dp).clickable {
                    controller.togglePlayPause()
                }.padding(8.dp),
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
    Box(Modifier.size(64.dp).padding(top = 8.dp).background(Color(0xFF262626))) {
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
