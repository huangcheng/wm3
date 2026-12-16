package com.sony.walkman.xperia.wm3.feature.library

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
import com.sony.walkman.xperia.wm3.core.data.db.*
import com.sony.walkman.xperia.wm3.core.playback.PlayerController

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
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = playlist?.name.orEmpty(), showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.weight(1f)) { TrackListContent(tracks, repo, controller, onTrackClick) }
        MiniPlayer(controller, onOpenPlayer)
    }
}
