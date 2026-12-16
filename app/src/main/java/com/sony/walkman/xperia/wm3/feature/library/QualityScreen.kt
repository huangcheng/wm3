package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.playback.PlayerController

/** Port of quality_top_row.xml (56dp single-line rows) -> Hi-Res / CD quality / Compressed. */
@Composable
fun QualityScreen(
    repo: ContentsRepository,
    controller: PlayerController,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
    onTrackClick: (List<TrackEntity>, Int) -> Unit,
) {
    var filter by remember { mutableStateOf<Int?>(null) }
    val all by repo.observeTracks().collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(
            title = stringResource(R.string.ID500056),
            showPlaybackTransition = true,
            onPlaybackTransition = onOpenPlayer,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF99FFFFFF)))
        when (filter) {
            null -> LazyColumn(Modifier.fillMaxSize()) {
                items(listOf(R.string.ID500117, R.string.ID500118, R.string.ID500119)) { res ->
                    Box(
                        Modifier.fillMaxWidth().height(56.dp).clickable { filter = res }.padding(horizontal = 16.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Text(stringResource(res), color = Color.White, fontSize = 16.sp)
                    }
                }
            }
            else -> {
                val tracks = remember(filter, all) {
                    all.filter { track ->
                        val fmt = com.sony.walkman.xperia.wm3.core.playback.InputFormatInfo.from(track)
                        when (filter) {
                            R.string.ID500117 -> fmt.isHiRes
                            R.string.ID500118 -> !fmt.isHiRes && (fmt.codec == 1 || fmt.codec == 2 || fmt.codec == 0 || fmt.codec == 3)
                            else -> !fmt.isHiRes && (fmt.codec == 4 || fmt.codec == 5)
                        }
                    }
                }
                TrackListContent(tracks, repo, controller, onTrackClick)
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }
}
