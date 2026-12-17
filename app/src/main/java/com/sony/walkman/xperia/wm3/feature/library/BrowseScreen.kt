package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.*
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.core.ui.art.CoverArtLoader
import com.sony.walkman.xperia.wm3.ui.WmImage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun BrowseScreen(
    action: LibraryAction,
    repo: ContentsRepository,
    controller: PlayerController,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
    onTrackClick: (List<TrackEntity>, Int) -> Unit,
    onOpenAlbum: (AlbumEntity) -> Unit,
    onOpenArtist: (ArtistEntity) -> Unit,
    onOpenGenre: (GenreEntity) -> Unit,
    onOpenComposer: (ComposerEntity) -> Unit,
    onOpenYear: (Int) -> Unit,
    onOpenPlaylist: (PlaylistEntity) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit = {},
    onOpenCueSheet: (CueSheetEntity) -> Unit = {},
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(
            title = stringResource(actionTitleRes(action)),
            showPlaybackTransition = true,
            onPlaybackTransition = onOpenPlayer,
            onOpenMenu = { menuExpanded = true },
            menuExpanded = menuExpanded,
            onMenuDismiss = { menuExpanded = false },
            menuItems = listOf(R.string.ID500019 to { onOpenSettings() }),
        )
        // Title separator (1dp, textColorSecondary = #99FFFFFF)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x99FFFFFF)))
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (action) {
                LibraryAction.ALL_TRACK -> TrackList(repo.observeTracks(), repo, controller, onTrackClick)
                LibraryAction.ALBUM -> AlbumList(repo, onOpenAlbum)
                LibraryAction.ARTIST -> ArtistList(repo, onOpenArtist)
                LibraryAction.GENRE -> GenreList(repo, onOpenGenre)
                LibraryAction.COMPOSER -> ComposerList(repo, onOpenComposer)
                LibraryAction.RELEASE_YEAR -> YearList(repo, onOpenYear)
                LibraryAction.STORAGE_TOP -> FolderList(repo, controller, onTrackClick)
                LibraryAction.PLAYLIST -> PlaylistList(repo, onOpenPlaylist)
                LibraryAction.FAVORITE -> FavoritesContainer(repo, controller, onTrackClick, onOpenAlbum, onOpenPlaylist)
                LibraryAction.RECENT_TRANSPORT -> TrackList(repo.observeRecentlyAdded(), repo, controller, onTrackClick)
                LibraryAction.QUALITY -> TrackList(repo.observeHiRes(), repo, controller, onTrackClick)
                LibraryAction.CUE_SHEET -> CueSheetList(repo, onOpenCueSheet)
                LibraryAction.USB_DAC -> EmptyMessage(stringResource(R.string.ID510047))
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }
}

@Composable
fun EmptyMessage(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text = text, color = Color(0xFF99FFFFFF), fontSize = 16.sp)
    }
}

fun actionTitleRes(action: LibraryAction): Int = when (action) {
    LibraryAction.ALL_TRACK -> R.string.ID520004
    LibraryAction.ALBUM -> R.string.ID500025
    LibraryAction.ARTIST -> R.string.ID500023
    LibraryAction.STORAGE_TOP -> R.string.ID520006
    LibraryAction.FAVORITE -> R.string.ID520048
    LibraryAction.PLAYLIST -> R.string.ID520009
    LibraryAction.RECENT_TRANSPORT -> R.string.ID520005
    LibraryAction.QUALITY -> R.string.ID500056
    LibraryAction.GENRE -> R.string.ID500026
    LibraryAction.USB_DAC -> R.string.ID510047
    LibraryAction.RELEASE_YEAR -> R.string.ID500027
    LibraryAction.COMPOSER -> R.string.ID500028
    LibraryAction.CUE_SHEET -> R.string.ID520007
}

fun trackFormatLabel(track: TrackEntity): Pair<String, Boolean> {
    val fmt = com.sony.walkman.xperia.wm3.core.playback.InputFormatInfo.from(track)
    val codec = when (fmt.codec) {
        1, 2, 3 -> "PCM"
        else -> fmt.codecName
    }
    return codec to fmt.isHiRes
}

@Composable
fun TrackList(
    flow: Flow<List<TrackEntity>>,
    repo: ContentsRepository,
    controller: PlayerController,
    onTrackClick: (List<TrackEntity>, Int) -> Unit,
) {
    val items by flow.collectAsState(initial = emptyList())
    TrackListContent(items, repo, controller, onTrackClick)
}

@Composable
fun TrackListContent(items: List<TrackEntity>, repo: ContentsRepository, controller: PlayerController, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    var contextTrack by remember { mutableStateOf<TrackEntity?>(null) }
    Box(Modifier.fillMaxSize()) {
    LazyColumn(Modifier.fillMaxSize()) {
        items(items, key = { it.id }) { track ->
            val (fmtLabel, hiRes) = trackFormatLabel(track)
            TrackRow(
                title = track.title ?: track.displayName,
                subtitle = track.artist.orEmpty(),
                durationText = formatDuration(track.duration),
                onClick = {
                    val idx = items.indexOf(track)
                    controller.play(items, idx)
                    onTrackClick(items, idx)
                },
                onContext = { contextTrack = track },
                formatLabel = fmtLabel,
                hiRes = hiRes,
            )
        }
    }
    if (items.isNotEmpty()) {
        // Shuffle FAB (original start_unit_shuffle_button: 56dp, 16dp margin, bg #474747, 6dp elevation)
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(56.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(Color(0xFF474747))
                .clickable {
                    controller.setShuffle(true)
                    controller.play(items.shuffled(), 0)
                },
            contentAlignment = Alignment.Center,
        ) {
            WmImage(
                resId = R.drawable.floating_action_button_shuffle,
                contentDescription = stringResource(R.string.ID510043),
                modifier = Modifier.size(24.dp),
            )
        }
    }
    }
    contextTrack?.let { track ->
        TrackContextDialog(
            track = track,
            controller = controller,
            repo = repo,
            onDismiss = { contextTrack = null },
        )
    }
}

@Composable
fun AlbumList(repo: ContentsRepository, onOpenAlbum: (AlbumEntity) -> Unit) {
    val albums by repo.observeAlbums().collectAsState(initial = emptyList())
    var albumArt by remember { mutableStateOf<Map<Long, android.graphics.Bitmap?>>(emptyMap()) }
    var albumMeta by remember { mutableStateOf<Map<Long, Pair<String, Int>>>(emptyMap()) }
    val favoriteAlbums by repo.observeFavoriteAlbums().collectAsState(initial = emptyList())
    var contextAlbum by remember { mutableStateOf<AlbumEntity?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(albums) {
        val loaded = withContext(Dispatchers.IO) {
            Triple(
                albums.associate { album -> album.id to (repo.albumArtTrack(album.id)?.let { CoverArtLoader.load(it) }) },
                albums.associate { album -> album.id to ((repo.albumArtist(album.id) ?: "") to repo.albumTrackCount(album.id)) },
                Unit,
            )
        }
        albumArt = loaded.first
        albumMeta = loaded.second
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(albums, key = { it.id }) { album ->
            val meta = albumMeta[album.id]
            ArtworkRow(
                title = album.album.orEmpty(),
                subtitle = meta?.first.orEmpty(),
                rightText = meta?.second?.toString().orEmpty(),
                bitmap = albumArt[album.id],
                artworkRes = null,
                onClick = { onOpenAlbum(album) },
                onContext = { contextAlbum = album },
            )
        }
    }
    contextAlbum?.let { album ->
        val isFav = favoriteAlbums.any { it.id == album.id }
        WmDialogPanel(title = album.album.orEmpty(), onDismiss = { contextAlbum = null }) {
            WmMenuRow(stringResource(if (isFav) R.string.ID520030 else R.string.ID520059)) {
                scope.launch { repo.toggleFavoriteAlbum(album.id, !isFav) }
                contextAlbum = null
            }
        }
    }
}

@Composable
fun ArtistList(repo: ContentsRepository, onOpenArtist: (ArtistEntity) -> Unit) {
    val artists by repo.observeArtists().collectAsState(initial = emptyList())
    var artistArt by remember { mutableStateOf<Map<Long, android.graphics.Bitmap?>>(emptyMap()) }
    LaunchedEffect(artists) {
        val loaded = withContext(Dispatchers.IO) {
            artists.associate { artist ->
                val track = repo.artistArtTrack(artist.id)
                artist.id to (track?.let { CoverArtLoader.load(it) })
            }
        }
        artistArt = loaded
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(artists, key = { it.id }) { artist ->
            ArtworkRow(
                title = artist.artist.orEmpty(),
                subtitle = "",
                bitmap = artistArt[artist.id],
                artworkRes = null,
                onClick = { onOpenArtist(artist) },
                onContext = { onOpenArtist(artist) },
            )
        }
    }
}

@Composable
fun GenreList(repo: ContentsRepository, onOpenGenre: (GenreEntity) -> Unit) {
    val genres by repo.observeGenres().collectAsState(initial = emptyList())
    LazyColumn(Modifier.fillMaxSize()) {
        items(genres, key = { it.id }) { genre ->
            ArtworkRow(title = genre.name.orEmpty(), subtitle = "", bitmap = null, artworkRes = null, onClick = { onOpenGenre(genre) })
        }
    }
}

@Composable
fun ComposerList(repo: ContentsRepository, onOpenComposer: (ComposerEntity) -> Unit) {
    val composers by repo.observeComposers().collectAsState(initial = emptyList())
    LazyColumn(Modifier.fillMaxSize()) {
        items(composers, key = { it.id }) { comp ->
            ArtworkRow(title = comp.name.orEmpty(), subtitle = "", bitmap = null, artworkRes = null, onClick = { onOpenComposer(comp) })
        }
    }
}

@Composable
fun YearList(repo: ContentsRepository, onOpenYear: (Int) -> Unit) {
    val years by repo.observeYears().collectAsState(initial = emptyList())
    LazyColumn(Modifier.fillMaxSize()) {
        items(years.reversed()) { year ->
            ArtworkRow(title = year.toString(), subtitle = "", bitmap = null, artworkRes = null, onClick = { onOpenYear(year) })
        }
    }
}

@Composable
fun FolderList(repo: ContentsRepository, controller: PlayerController, onTrackClick: (List<TrackEntity>, Int) -> Unit) {
    val allTracks by repo.observeTracks().collectAsState(initial = emptyList())
    var currentPath by remember { mutableStateOf<String?>(null) }
    val baseDir = allTracks.firstOrNull()?.data?.substringBeforeLast('/')?.substringBeforeLast('/') ?: "/storage/emulated/0"
    // Build direct children folders and tracks for the current libroot path
    val entries = remember(allTracks, currentPath) {
        val root = currentPath
        if (root == null) {
            val storage = "/storage/emulated/0"
            val dirs = allTracks.map { it.data }.filter { it.startsWith(storage) }
                .mapNotNull { run {
                    val rel = it.removePrefix(storage).trimStart('/')
                    val seg = rel.substringBefore('/', "")
                    seg.ifEmpty { null }
                } }.distinct().sorted()
            Pair(dirs, emptyList<TrackEntity>())
        } else {
            val prefix = currentPath!!.trimEnd('/') + "/"
            val dirs = allTracks.filter { it.data.startsWith(prefix) }
                .mapNotNull { t ->
                    val rel = t.data.removePrefix(prefix)
                    val seg = rel.substringBefore('/', "")
                    if (seg.isNotEmpty() && rel.contains('/')) seg else null
                }.distinct().sorted()
            val tracks = allTracks.filter { t ->
                val parent = t.data.substringBeforeLast('/')
                parent == currentPath
            }.sortedBy { it.displayName }
            Pair(dirs, tracks)
        }
    }
    val (dirs, tracks) = entries
    LazyColumn(Modifier.fillMaxSize()) {
        if (currentPath == null) {
            // Storage top row (original storage_top_row: 72dp, 64dp icon start 8dp)
            item {
                ArtworkRow(
                    title = "Internal memory",
                    subtitle = "",
                    bitmap = null,
                    artworkRes = R.drawable.ic_music_library_list_storage_internal_memory,
                    onClick = { currentPath = "/storage/emulated/0" },
                )
            }
        } else {
            item {
                Row(
                    Modifier.fillMaxWidth().height(48.dp).clickable {
                        val parent = currentPath!!.substringBeforeLast('/')
                        currentPath = if (parent == "/storage" || parent.isEmpty()) null else parent
                    }.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("← " + currentPath.orEmpty(), color = Color(0xFF99FFFFFF), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            items(dirs) { dir ->
                val childPath = currentPath!!.trimEnd('/') + "/" + dir
                ArtworkRow(
                    title = dir,
                    subtitle = "",
                    bitmap = null,
                    artworkRes = R.drawable.ic_music_library_list_folder,
                    onClick = { currentPath = childPath },
                )
            }
            items(tracks, key = { it.id }) { track ->
                val (fmtLabel, hiRes) = trackFormatLabel(track)
                TrackRow(
                    title = track.title ?: track.displayName,
                    subtitle = track.artist.orEmpty(),
                    durationText = formatDuration(track.duration),
                    formatLabel = fmtLabel,
                    hiRes = hiRes,
                    onClick = {
                        val idx = tracks.indexOf(track)
                        controller.play(tracks, idx)
                        onTrackClick(tracks, idx)
                    },
                )
            }
        }
    }
}

@Composable
fun PlaylistList(repo: ContentsRepository, onOpenPlaylist: (PlaylistEntity) -> Unit) {
    val playlists by repo.observePlaylists().collectAsState(initial = emptyList())
    var showCreate by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var contextPlaylist by remember { mutableStateOf<PlaylistEntity?>(null) }
    val scope = rememberCoroutineScope()
    LazyColumn(Modifier.fillMaxSize()) {
        item {
            Text(
                text = "+ " + stringResource(R.string.ID520009),
                color = Color.White,
                modifier = Modifier.fillMaxWidth().clickable { showCreate = true }.padding(16.dp),
            )
        }
        items(playlists, key = { it.id }) { playlist ->
            ArtworkRow(
                title = playlist.name,
                subtitle = "",
                bitmap = null,
                artworkRes = if (playlist.id > 0) R.drawable.ic_music_library_list_virtual_playlist else R.drawable.ic_music_library_list_physical_playlist,
                onClick = { onOpenPlaylist(playlist) },
                onContext = { contextPlaylist = playlist },
            )
        }
    }
    contextPlaylist?.let { playlist ->
        WmDialogPanel(title = playlist.name, onDismiss = { contextPlaylist = null }) {
            WmMenuRow(stringResource(R.string.ID520054)) {
                scope.launch { repo.renamePlaylist(playlist.id, playlist.name + " (renamed)") }
                contextPlaylist = null
            }
            WmMenuRow(stringResource(R.string.ID520030)) {
                scope.launch { repo.removeAllFromPlaylist(playlist.id) }
                contextPlaylist = null
            }
            WmMenuRow(stringResource(R.string.ID520052)) {
                scope.launch { repo.deletePlaylist(playlist.id) }
                contextPlaylist = null
            }
        }
    }
    if (showCreate) {
        WmDialogPanel(title = stringResource(R.string.ID520050), onDismiss = { showCreate = false }) {
            Column(Modifier.padding(horizontal = 24.dp)) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text(stringResource(R.string.ID520053)) },
                    singleLine = true,
                )
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        stringResource(R.string.ID500001),
                        color = Color(0xFF99FFFFFF),
                        fontSize = 14.sp,
                        modifier = Modifier.clickable { showCreate = false }.padding(8.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.ID500000),
                        color = Color.White,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable {
                            if (newName.isNotBlank()) {
                                scope.launch {
                                    repo.createPlaylist(newName.trim())
                                    newName = ""
                                    showCreate = false
                                }
                            }
                        }.padding(8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun FavoritesContainer(
    repo: ContentsRepository,
    controller: PlayerController,
    onTrackClick: (List<TrackEntity>, Int) -> Unit,
    onOpenAlbum: (AlbumEntity) -> Unit,
    onOpenPlaylist: (PlaylistEntity) -> Unit,
) {
    val tracks by repo.observeFavorites().collectAsState(initial = emptyList())
    val albums by repo.observeFavoriteAlbums().collectAsState(initial = emptyList())
    val playlists by repo.observeFavoritePlaylists().collectAsState(initial = emptyList())
    var tab by remember { mutableStateOf(0) }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().height(56.dp)) {
            listOf(
                R.string.ID500025 to R.drawable.ic_music_favorite_top_albums,
                R.string.ID520009 to R.drawable.ic_music_favorite_top_playlists,
                R.string.ID520004 to R.drawable.ic_music_favorite_top_tracks,
            ).forEachIndexed { i, (res, icon) ->
                Box(
                    Modifier.weight(1f).fillMaxHeight().clickable { tab = i },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WmImage(resId = icon, contentDescription = null, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(res),
                            color = if (tab == i) Color.White else Color(0xFF99FFFFFF),
                            fontSize = 14.sp,
                            fontWeight = if (tab == i) FontWeight.Medium else FontWeight.Normal,
                        )
                    }
                }
            }
        }
        when (tab) {
            0 -> LazyColumn(Modifier.fillMaxSize()) {
                items(albums, key = { it.id }) { album ->
                    val scope = rememberCoroutineScope()
                    ArtworkRow(
                        title = album.album.orEmpty(), subtitle = "", bitmap = null, artworkRes = null,
                        onClick = { onOpenAlbum(album) },
                        onContext = { scope.launch { repo.toggleFavoriteAlbum(album.id, false) } },
                    )
                }
            }
            1 -> LazyColumn(Modifier.fillMaxSize()) {
                items(playlists, key = { it.id }) { p ->
                    val scope = rememberCoroutineScope()
                    ArtworkRow(
                        title = p.name, subtitle = "", bitmap = null,
                        artworkRes = R.drawable.ic_music_library_list_virtual_playlist,
                        onClick = { onOpenPlaylist(p) },
                        onContext = { scope.launch { repo.toggleFavoritePlaylist(p.id, false) } },
                    )
                }
            }
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(tracks, key = { it.id }) { track ->
                    val (fmtLabel, hiRes) = trackFormatLabel(track)
                    TrackRow(
                        title = track.title ?: track.displayName,
                        subtitle = track.artist.orEmpty(),
                        durationText = formatDuration(track.duration),
                        formatLabel = fmtLabel,
                        hiRes = hiRes,
                        onClick = {
                            val idx = tracks.indexOf(track)
                            controller.play(tracks, idx)
                            onTrackClick(tracks, idx)
                        },
                    )
                }
            }
        }
    }
}

@Composable
fun CueSheetList(repo: ContentsRepository, onOpenCueSheet: (CueSheetEntity) -> Unit = {}) {
    val sheets by repo.observeCueSheets().collectAsState(initial = emptyList())
    LazyColumn(Modifier.fillMaxSize()) {
        items(sheets, key = { it.id }) { sheet ->
            ArtworkRow(title = sheet.album.orEmpty(), subtitle = sheet.artist.orEmpty(), bitmap = null, artworkRes = null, onClick = { onOpenCueSheet(sheet) })
        }
    }
}

@Composable
fun CueSheetTracksScreen(
    cueSheetId: Long,
    repo: ContentsRepository,
    controller: PlayerController,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    val sheet by repo.observeCueSheets().collectAsState(initial = emptyList())
    val tracks by repo.observeCueSheetTracks(cueSheetId).collectAsState(initial = emptyList())
    val title = sheet.firstOrNull { it.id == cueSheetId }?.album ?: stringResource(R.string.ID520007)
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = title, showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF99FFFFFF)))
        Box(Modifier.weight(1f)) { TrackListContent(tracks, repo, controller) { _, _ -> } }
        MiniPlayer(controller, onOpenPlayer)
    }
}
