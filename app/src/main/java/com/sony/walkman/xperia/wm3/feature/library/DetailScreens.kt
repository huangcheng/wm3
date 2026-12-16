package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.sony.walkman.xperia.wm3.core.data.db.*
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.ui.WmImage
import kotlinx.coroutines.launch

@Composable
fun AlbumTracksScreen(albumId: Long, repo: ContentsRepository, controller: PlayerController, onBack: () -> Unit, onOpenPlayer: () -> Unit, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    val album by repo.observeAlbum(albumId).collectAsState(initial = null)
    val tracks by repo.observeAlbumTracks(albumId).collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = album?.album.orEmpty(), showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.weight(1f)) { TrackListContent(tracks, repo, controller, onTrackClick) }
        MiniPlayer(controller, onOpenPlayer)
    }
}

@Composable
fun ArtistTracksScreen(artistId: Long, repo: ContentsRepository, controller: PlayerController, onBack: () -> Unit, onOpenPlayer: () -> Unit, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    val artist by repo.observeArtist(artistId).collectAsState(initial = null)
    val tracks by repo.observeArtistTracks(artistId).collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = artist?.artist.orEmpty(), showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.weight(1f)) { TrackListContent(tracks, repo, controller, onTrackClick) }
        MiniPlayer(controller, onOpenPlayer)
    }
}

@Composable
fun GenreTracksScreen(genreId: Long, title: String, repo: ContentsRepository, controller: PlayerController, onBack: () -> Unit, onOpenPlayer: () -> Unit, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    val tracks by repo.observeGenreTracks(genreId).collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = title, showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.weight(1f)) { TrackListContent(tracks, repo, controller, onTrackClick) }
        MiniPlayer(controller, onOpenPlayer)
    }
}

@Composable
fun ComposerTracksScreen(composerId: Long, title: String, repo: ContentsRepository, controller: PlayerController, onBack: () -> Unit, onOpenPlayer: () -> Unit, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    val tracks by repo.observeComposerTracks(composerId).collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = title, showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.weight(1f)) { TrackListContent(tracks, repo, controller, onTrackClick) }
        MiniPlayer(controller, onOpenPlayer)
    }
}

@Composable
fun YearTracksScreen(year: Int, repo: ContentsRepository, controller: PlayerController, onBack: () -> Unit, onOpenPlayer: () -> Unit, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    val tracks by repo.observeYearTracks(year).collectAsState(initial = emptyList())
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = year.toString(), showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.weight(1f)) { TrackListContent(tracks, repo, controller, onTrackClick) }
        MiniPlayer(controller, onOpenPlayer)
    }
}

@Composable
fun PlaylistTracksScreen(playlistId: Long, repo: ContentsRepository, controller: PlayerController, onBack: () -> Unit, onOpenPlayer: () -> Unit, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    val playlist by repo.observePlaylist(playlistId).collectAsState(initial = null)
    val tracks by repo.observePlaylistTracks(playlistId).collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var editMode by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var showRename by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var oldName by remember(playlist?.name) { mutableStateOf(playlist?.name.orEmpty()) }
    var newName by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(
            title = if (editMode) stringResource(R.string.ID520033) else playlist?.name.orEmpty(),
            showPlaybackTransition = true,
            onPlaybackTransition = onOpenPlayer,
            onOpenMenu = { menuOpen = true },
            menuExpanded = menuOpen,
            onMenuDismiss = { menuOpen = false },
            menuContent = {
                WmMenuRow(stringResource(R.string.ID520054)) { menuOpen = false; showRename = true }
                WmMenuRow(stringResource(R.string.ID520030)) { menuOpen = false; editMode = !editMode }
                WmMenuRow(stringResource(R.string.ID520052)) { menuOpen = false; showDelete = true }
            },
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF99FFFFFF)))
        Box(Modifier.weight(1f)) {
            if (editMode) {
                EditTrackList(tracks, repo, playlistId, controller)
            } else {
                TrackListContent(tracks, repo, controller, onTrackClick)
            }
        }
        MiniPlayer(controller, onOpenPlayer)
    }
    if (showRename) {
        WmDialogPanel(title = stringResource(R.string.ID520054), onDismiss = { showRename = false }) {
            Column(Modifier.padding(horizontal = 24.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = newName.ifEmpty { playlist?.name.orEmpty() },
                    onValueChange = { newName = it },
                    label = { Text(stringResource(R.string.ID520053)) },
                    singleLine = true,
                )
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(stringResource(R.string.ID500001), color = Color(0xFF99FFFFFF), fontSize = 14.sp, modifier = Modifier.clickable { showRename = false }.padding(8.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.ID500000), color = Color.White, fontSize = 14.sp, modifier = Modifier.clickable {
                        val name = newName.trim().ifEmpty { playlist?.name.orEmpty() }
                        scope.launch { repo.renamePlaylist(playlistId, name); showRename = false; newName = "" }
                    }.padding(8.dp))
                }
            }
        }
    }
    if (showDelete) {
        WmDialogPanel(title = stringResource(R.string.ID520052), onDismiss = { showDelete = false }) {
            Text(stringResource(R.string.ID520542), color = Color.White, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp))
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.End) {
                Text(stringResource(R.string.ID500001), color = Color(0xFF99FFFFFF), fontSize = 14.sp, modifier = Modifier.clickable { showDelete = false }.padding(8.dp))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.ID500000), color = Color.White, fontSize = 14.sp, modifier = Modifier.clickable {
                    scope.launch { repo.deletePlaylist(playlistId); showDelete = false; onBack() }
                }.padding(8.dp))
            }
        }
    }
}

@Composable
private fun EditTrackList(tracks: List<TrackEntity>, repo: ContentsRepository, playlistId: Long, controller: PlayerController) {
    val scope = rememberCoroutineScope()
    LazyColumn(Modifier.fillMaxSize()) {
        itemsIndexed(tracks, key = { _, t -> t.id }) { index, track ->
            Row(
                Modifier.fillMaxWidth().height(64.dp).padding(start = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WmImage(resId = R.drawable.btn_listsort_handle_normal, contentDescription = null, modifier = Modifier.padding(start = 8.dp).size(24.dp))
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text(track.title ?: track.displayName, color = Color.White, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text(track.artist.orEmpty(), color = Color(0xFF99FFFFFF), fontSize = 14.sp)
                }
                Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                    WmImage(
                        resId = R.drawable.btn_launch_context_normal,
                        contentDescription = stringResource(R.string.ID520040),
                        modifier = Modifier.size(48.dp).clickable {
                            scope.launch { repo.removeFromPlaylist(playlistId, track.id) }
                        },
                    )
                }
            }
        }
    }
}
