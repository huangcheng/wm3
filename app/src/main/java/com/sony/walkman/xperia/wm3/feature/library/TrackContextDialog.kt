package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import kotlinx.coroutines.launch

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
        0 -> AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repo.toggleFavorite(track); onDismiss() }
                }) { Text(if (track.isFavorite == 0) "Add to Favorites" else "Remove from Favorites") }
            },
            dismissButton = {
                TextButton(onClick = { mode = 1 }) { Text("Add to playlist") }
            },
            title = { Text(track.title ?: track.displayName) },
            text = {
                Column {
                    Text("Play", Modifier.fillMaxWidth().clickable {
                        controller.play(listOf(track), 0)
                        onDismiss()
                    }.padding(8.dp), color = Color.White)
                    Text("Add to playlist", Modifier.fillMaxWidth().clickable { mode = 1 }.padding(8.dp), color = Color.White)
                    Text("Show detailed information", Modifier.fillMaxWidth().clickable { mode = 2 }.padding(8.dp), color = Color.White)
                }
            },
        )
        1 -> AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(onClick = {
                    if (newPlaylistName.isNotBlank()) {
                        scope.launch {
                            val id = repo.createPlaylist(newPlaylistName.trim())
                            repo.addToPlaylist(id, track.id)
                            onDismiss()
                        }
                    }
                }) { Text("Create & add") }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
            title = { Text("Add to playlist") },
            text = {
                Column {
                    OutlinedTextField(
                        value = newPlaylistName,
                        onValueChange = { newPlaylistName = it },
                        label = { Text("Playlist name") },
                        singleLine = true,
                    )
                    Spacer(Modifier.height(8.dp))
                    LazyColumn {
                        items(playlists, key = { it.id }) { playlist ->
                            Text(
                                text = playlist.name,
                                color = Color.White,
                                fontSize = 16.sp,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    scope.launch {
                                        repo.addToPlaylist(playlist.id, track.id)
                                        onDismiss()
                                    }
                                }.padding(vertical = 12.dp),
                            )
                        }
                    }
                }
            },
        )
        else -> AlertDialog(
            onDismissRequest = onDismiss,
            confirmButton = { TextButton(onClick = onDismiss) { Text("OK") } },
            title = { Text("Detailed information") },
            text = {
                Column {
                    Text("Title: ${track.title ?: track.displayName}")
                    Text("Artist: ${track.artist.orEmpty()}")
                    Text("Album: ${track.album.orEmpty()}")
                    Text("Path: ${track.data}")
                }
            },
        )
    }
}
