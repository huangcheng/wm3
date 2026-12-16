package com.sony.walkman.xperia.wm3.feature.queue

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.feature.library.MiniPlayer
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar
import com.sony.walkman.xperia.wm3.feature.library.WmMenuRow
import com.sony.walkman.xperia.wm3.ui.WmImage
import com.sony.walkman.xperia.wm3.feature.library.formatDuration
import com.sony.walkman.xperia.wm3.feature.library.trackFormatLabel

/** Port of fragment_track_sequence.xml + track_sequence_row.xml. */
@Composable
fun PlayQueueScreen(
    controller: PlayerController,
    repo: ContentsRepository,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    val state by controller.state.collectAsState()
    var editMode by remember { mutableStateOf(false) }
    var contextIndex by remember { mutableStateOf<Int?>(null) }
    val queue = state.queue

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        var menuOpen by remember { mutableStateOf(false) }
        WmTopAppBar(
            title = if (editMode) stringResource(R.string.ID520033) else stringResource(R.string.ID520010),
            showLibraryTransition = true,
            onLibraryTransition = onBack,
            onOpenMenu = { menuOpen = true },
            menuExpanded = menuOpen,
            onMenuDismiss = { menuOpen = false },
            menuItems = if (editMode) listOf(R.string.ID500019 to { }) else listOf(
                R.string.ID500019 to { },
                R.string.ID520033 to { editMode = true },
                R.string.ID520024 to { },
            ),
        )
        // play_unit: 32dp strip (#B2 = #2A2A2A) directly under the 56dp header; icon 24dp at 12dp, name 14sp at 12dp after
        Row(
            Modifier.fillMaxWidth().height(32.dp).background(Color(0xFF2A2A2A)).padding(start = 12.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WmImage(
                resId = R.drawable.ic_music_playqueue_playing_filter_all_songs,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.ID520004),
                color = Color.White,
                fontSize = 14.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            itemsIndexed(queue, key = { index, track -> "${track.id}_$index" }) { index, track ->
                QueueRow(
                    number = index + 1,
                    track = track,
                    isCurrent = index == state.queueIndex,
                    editMode = editMode,
                    onClick = {
                        if (editMode) {
                            if (index > 0) controller.moveQueueItem(index, index - 1)
                        } else {
                            controller.playQueueIndex(index)
                        }
                    },
                    onContext = { contextIndex = index },
                )
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }

    contextIndex?.let { index ->
        val track = queue.getOrNull(index)
        if (track != null) {
            com.sony.walkman.xperia.wm3.feature.library.WmDialogPanel(title = track.title ?: track.displayName, onDismiss = { contextIndex = null }) {
                com.sony.walkman.xperia.wm3.feature.library.WmMenuRow(stringResource(R.string.ID520030)) {
                    controller.removeFromQueue(index)
                    contextIndex = null
                }
                com.sony.walkman.xperia.wm3.feature.library.WmMenuRow(stringResource(R.string.ID500021)) {
                    contextIndex = null
                }
            }
        }
    }
}

@Composable
private fun QueueRow(
    number: Int,
    track: TrackEntity,
    isCurrent: Boolean,
    editMode: Boolean,
    onClick: () -> Unit,
    onContext: () -> Unit,
) {
    val (fmtLabel, hiRes) = trackFormatLabel(track)
    Row(
        Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (editMode) {
            // track_sequence_sort_area: 40dp column, 24dp handle at 12dp start
            Box(Modifier.width(40.dp).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                WmImage(
                    resId = R.drawable.btn_listsort_handle_normal,
                    contentDescription = null,
                    modifier = Modifier.padding(start = 12.dp).size(24.dp),
                )
            }
        } else {
            Spacer(Modifier.width(16.dp))
        }
        Text(
            text = number.toString(),
            color = Color(0xFF99FFFFFF),
            fontSize = 14.sp,
            modifier = Modifier.width(40.dp),
        )
        Column(Modifier.weight(1f).padding(start = 8.dp, end = 8.dp)) {
            Text(
                text = track.title ?: track.displayName,
                color = Color.White,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isCurrent) {
                    WmImage(
                        resId = R.drawable.ic_music_playqueue_current_playing_indicator,
                        contentDescription = null,
                        modifier = Modifier.padding(end = 8.dp).size(24.dp, 18.dp),
                    )
                }
                Text(
                    text = track.artist.orEmpty().ifEmpty { stringResource(R.string.ID500008) },
                    color = Color(0xFF99FFFFFF),
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = fmtLabel, color = if (hiRes) Color(0xFFEDD18E) else Color.White, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.width(40.dp))
            Text(text = formatDuration(track.duration), color = Color(0xFF99FFFFFF), fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.End, modifier = Modifier.width(48.dp))
        }
        Box(Modifier.width(56.dp).height(64.dp), contentAlignment = Alignment.Center) {
            WmImage(
                resId = R.drawable.btn_launch_context_normal,
                contentDescription = stringResource(R.string.ID520040),
                modifier = Modifier.size(48.dp).clickable { onContext() },
            )
        }
    }
}
