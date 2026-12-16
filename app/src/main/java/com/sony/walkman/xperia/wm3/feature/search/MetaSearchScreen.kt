package com.sony.walkman.xperia.wm3.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.feature.library.MiniPlayer
import com.sony.walkman.xperia.wm3.feature.library.TrackListContent
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar

/**
 * Meta search: original fragment_meta_search_menu_list.xml + meta_search_menu_row.xml
 * (64dp rows, title 16sp + count 14sp secondary).
 */
@Composable
fun MetaSearchScreen(
    track: TrackEntity?,
    repo: ContentsRepository,
    controller: PlayerController,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    var field by remember { mutableStateOf<Pair<String, String>?>(null) }
    val all by repo.observeTracks().collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = stringResource(R.string.ID560008), showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF99FFFFFF)))
        when (val active = field) {
            null -> LazyColumn(Modifier.fillMaxSize()) {
                val fields = listOf(
                    R.string.ID500022 to (track?.title ?: track?.displayName.orEmpty()),
                    R.string.ID500023 to track?.artist.orEmpty(),
                    R.string.ID500024 to track?.artist.orEmpty(),
                    R.string.ID500025 to track?.album.orEmpty(),
                    R.string.ID500026 to "",
                    R.string.ID500028 to "",
                )
                items(fields) { (labelRes, value) ->
                    val label = stringResource(labelRes)
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .clickable(enabled = value.isNotBlank()) { field = label to value }
                            .padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(label, color = Color.White, fontSize = 16.sp)
                        Text(value, color = Color(0xFF99FFFFFF), fontSize = 14.sp)
                    }
                }
            }
            else -> {
                val (_, value) = active
                val results = remember(value, all) {
                    all.filter {
                        it.artist.orEmpty().contains(value, ignoreCase = true) ||
                            it.album.orEmpty().contains(value, ignoreCase = true) ||
                            (it.title ?: it.displayName).contains(value, ignoreCase = true)
                    }
                }
                TrackListContent(results, repo, controller) { _, _ -> }
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }
}
