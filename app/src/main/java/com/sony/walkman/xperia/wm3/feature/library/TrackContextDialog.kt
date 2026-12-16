package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.ui.WmImage
import kotlinx.coroutines.launch

/**
 * Menu/dialog container matching the original Material dark dialog:
 * surface #2B2B2B, radius ~4dp, title 20sp bold at 24dp inset, 56dp rows with 16sp white text.
 */
@Composable
fun WmDialogPanel(
    title: String?,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = true),
    ) {
        Surface(
            shape = RoundedCornerShape(4.dp),
            color = Color(0xFF2B2B2B),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(top = 8.dp, bottom = 8.dp)) {
                if (title != null) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 8.dp),
                    )
                }
                content()
            }
        }
    }
}

@Composable
fun WmMenuRow(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        color = Color.White,
        fontSize = 16.sp,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() }
            .padding(horizontal = 24.dp)
            .wrapContentHeight(),
    )
}

@Composable
fun WmMenuRowWithIcon(text: String, iconRes: Int?, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() }
            .padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconRes != null) {
            WmImage(resId = iconRes, contentDescription = null, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(16.dp))
        }
        Text(text = text, color = Color.White, fontSize = 16.sp)
    }
}

@Composable
fun TrackContextDialog(
    track: TrackEntity,
    controller: PlayerController,
    repo: ContentsRepository,
    onDismiss: () -> Unit,
) {
    var mode by remember { mutableStateOf(0) }
    var newPlaylistName by remember { mutableStateOf("") }
    val playlists by repo.observePlaylists().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    when (mode) {
        0 -> WmDialogPanel(title = track.title ?: track.displayName, onDismiss = onDismiss) {
            val isFav = track.isFavorite == 1
            WmMenuRow(stringResource(if (isFav) R.string.ID520030 else R.string.ID520059)) {
                scope.launch {
                    repo.toggleFavorite(track)
                    onDismiss()
                }
            }
            WmMenuRow(stringResource(R.string.ID520024)) { mode = 1 }
            WmMenuRow(stringResource(R.string.ID510044)) {
                controller.playNext(track)
                onDismiss()
            }
            WmMenuRow(stringResource(R.string.ID520060)) {
                controller.addToQueue(track)
                onDismiss()
            }
            WmMenuRow(stringResource(R.string.ID520061)) {
                controller.replaceQueueAndPlay(track)
                onDismiss()
            }
            WmMenuRow(stringResource(R.string.ID500021)) { mode = 2 }
            WmMenuRow(stringResource(R.string.ID500016)) { mode = 3 }
        }
        1 -> WmDialogPanel(title = stringResource(R.string.ID520044), onDismiss = onDismiss) {
            LazyColumn(Modifier.heightIn(max = 400.dp)) {
                item {
                    WmMenuRowWithIcon(stringResource(R.string.ID520051), R.drawable.ic_music_library_list_virtual_playlist) {
                        mode = 4
                    }
                }
                items(playlists, key = { it.id }) { playlist ->
                    WmMenuRowWithIcon(playlist.name, R.drawable.ic_music_library_list_virtual_playlist) {
                        scope.launch {
                            repo.addToPlaylist(playlist.id, track.id)
                            onDismiss()
                        }
                    }
                }
            }
        }
        4 -> WmDialogPanel(title = stringResource(R.string.ID520050), onDismiss = { mode = 1 }) {
            Column(Modifier.padding(horizontal = 24.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    label = { Text(stringResource(R.string.ID520053)) },
                    singleLine = true,
                )
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        stringResource(R.string.ID500001),
                        color = Color(0xFF99FFFFFF),
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { mode = 1 }.padding(8.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.ID500000),
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable {
                            if (newPlaylistName.isNotBlank()) {
                                scope.launch {
                                    val id = repo.createPlaylist(newPlaylistName.trim())
                                    repo.addToPlaylist(id, track.id)
                                    onDismiss()
                                }
                            }
                        }.padding(8.dp),
                    )
                }
            }
        }
        2 -> WmDialogPanel(title = stringResource(R.string.ID500021), onDismiss = onDismiss) {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                InfoText("Title", track.title ?: track.displayName)
                InfoText("Artist", track.artist.orEmpty())
                InfoText("Album", track.album.orEmpty())
                InfoText("Format", trackFormatLabel(track).first)
                InfoText("Path", track.data)
            }
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
                Text(
                    stringResource(R.string.ID500000),
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onDismiss() }.padding(8.dp),
                )
            }
        }
        3 -> WmDialogPanel(title = stringResource(R.string.ID500016), onDismiss = onDismiss) {
            Text(
                text = stringResource(R.string.ID500503, track.data),
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
            )
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
                Text(
                    stringResource(R.string.ID500001),
                    color = Color(0xFF99FFFFFF),
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onDismiss() }.padding(8.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.ID500000),
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable {
                        scope.launch {
                            java.io.File(track.data).delete()
                            repo.deleteTrack(track)
                            onDismiss()
                        }
                    }.padding(8.dp),
                )
            }
        }
    }
}

@Composable
private fun InfoText(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(label, color = Color(0xFF99FFFFFF), fontSize = 14.sp, modifier = Modifier.width(90.dp))
        Text(value, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
    }
}
