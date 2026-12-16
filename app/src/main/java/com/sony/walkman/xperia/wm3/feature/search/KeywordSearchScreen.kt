package com.sony.walkman.xperia.wm3.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.AlbumEntity
import com.sony.walkman.xperia.wm3.core.data.db.ArtistEntity
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.feature.library.MiniPlayer
import com.sony.walkman.xperia.wm3.feature.library.TrackRow
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar
import com.sony.walkman.xperia.wm3.feature.library.formatDuration
import com.sony.walkman.xperia.wm3.feature.library.trackFormatLabel
import com.sony.walkman.xperia.wm3.ui.WmImage

@Composable
fun KeywordSearchScreen(
    repo: ContentsRepository,
    prefs: AppPreferences,
    controller: PlayerController,
    onBack: () -> Unit,
    onOpenPlayer: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    var history by remember { mutableStateOf(prefs.keywordSearchHistory) }
    var tab by remember { mutableStateOf(0) }
    val results by remember(query) {
        if (query.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList())
        else repo.search(query.trim())
    }.collectAsState(initial = emptyList())
    val albums by repo.observeAlbums().collectAsState(initial = emptyList())
    val artists by repo.observeArtists().collectAsState(initial = emptyList())
    val filteredAlbums = remember(query, albums) {
        if (query.isBlank()) emptyList()
        else albums.filter { it.album.orEmpty().contains(query.trim(), ignoreCase = true) }
    }
    val filteredArtists = remember(query, artists) {
        if (query.isBlank()) emptyList()
        else artists.filter { it.artist.orEmpty().contains(query.trim(), ignoreCase = true) }
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = "Library search", showPlaybackTransition = true, onPlaybackTransition = onOpenPlayer)
        // Search field area matching fragment_keyword_search_frame: 40dp pill, 16dp horizontal margin
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, Color(0x61FFFFFF), RoundedCornerShape(20.dp))
                .padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WmImage(
                resId = R.drawable.btn_music_library_filter_keyword_search_normal,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
            )
            Spacer(Modifier.width(8.dp))
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.weight(1f),
                singleLine = true,
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            text = stringResource(R.string.ID560000),
                            color = Color(0xFF99FFFFFF),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Light,
                        )
                    }
                    inner()
                },
            )
            Box(Modifier.size(24.dp).padding(end = 4.dp), contentAlignment = Alignment.Center) {
                if (query.isNotEmpty()) {
                    WmImage(
                        resId = R.drawable.ic_music_library_list_keyword_keyword_erase_icon_normal,
                        contentDescription = stringResource(R.string.ID500100),
                        modifier = Modifier.size(24.dp).clickable { query = "" },
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
        }
        Box(Modifier.weight(1f)) {
            when {
                query.isBlank() -> Column(Modifier.fillMaxSize()) {
                    // no_keyword_information: margin 16dp, text_size_SS, lineHeight 16dp
                    Text(
                        text = stringResource(R.string.ID560501),
                        color = Color(0xFF99FFFFFF),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(16.dp),
                    )
                    if (history.isNotEmpty()) {
                        LazyColumn(Modifier.fillMaxSize()) {
                            items(history) { term ->
                                HistoryRow(
                                    term = term,
                                    onClick = { query = term },
                                    onDelete = {
                                        val updated = history.filter { it != term }
                                        prefs.keywordSearchHistory = updated
                                        history = updated
                                    },
                                )
                            }
                        }
                    }
                }
                else -> Column(Modifier.fillMaxSize()) {
                    TabRow3(tab, listOf(results.size, filteredAlbums.size, filteredArtists.size)) { tab = it }
                    when (tab) {
                        0 -> {
                            if (results.isEmpty()) NoResults() else LazyColumn(Modifier.fillMaxSize()) {
                                items(results, key = { it.id }) { track: TrackEntity ->
                                    val (fmtLabel, hiRes) = trackFormatLabel(track)
                                    TrackRow(
                                        title = track.title ?: track.displayName,
                                        subtitle = track.artist.orEmpty(),
                                        durationText = formatDuration(track.duration),
                                        formatLabel = fmtLabel,
                                        hiRes = hiRes,
                                        onClick = {
                                            val idx = results.indexOf(track)
                                            controller.play(results, idx)
                                        },
                                    )
                                }
                            }
                        }
                        1 -> {
                            if (filteredAlbums.isEmpty()) NoResults() else LazyColumn(Modifier.fillMaxSize()) {
                                items(filteredAlbums, key = { it.id }) { album: AlbumEntity ->
                                    com.sony.walkman.xperia.wm3.feature.library.ArtworkRow(
                                        title = album.album.orEmpty(),
                                        subtitle = "",
                                        bitmap = null,
                                        artworkRes = null,
                                        onClick = {},
                                    )
                                }
                            }
                        }
                        else -> {
                            if (filteredArtists.isEmpty()) NoResults() else LazyColumn(Modifier.fillMaxSize()) {
                                items(filteredArtists, key = { it.id }) { artist: ArtistEntity ->
                                    com.sony.walkman.xperia.wm3.feature.library.ArtworkRow(
                                        title = artist.artist.orEmpty(),
                                        subtitle = "",
                                        bitmap = null,
                                        artworkRes = null,
                                        onClick = {},
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }
}

@Composable
private fun NoResults() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No results", color = Color(0xFF99FFFFFF))
    }
}

/** keyword_search_result_tab.xml: icon 24dp (8dp v-margin) + 8dp + count text 48dp wide (text_size_S, textColorPrimaryDisableOnly). */
@Composable
private fun TabRow3(selected: Int, counts: List<Int>, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(top = 8.dp).height(56.dp)) {
            listOf(
                R.drawable.ic_music_library_list_keyword_tracks_icon_normal,
                R.drawable.ic_music_library_list_keyword_albums_icon_normal,
                R.drawable.ic_music_library_list_keyword_artists_icon_normal,
            ).forEachIndexed { i, icon ->
                Box(
                    Modifier.weight(1f).fillMaxHeight().clickable { onSelect(i) },
                    contentAlignment = Alignment.Center,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        WmImage(
                            resId = icon,
                            contentDescription = null,
                            modifier = Modifier.padding(vertical = 8.dp).size(24.dp).alpha(if (selected == i) 1f else 0.38f),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = counts.getOrElse(i) { 0 }.toString(),
                            color = if (selected == i) Color.White else Color(0x61FFFFFF),
                            fontSize = 14.sp,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Start,
                            modifier = Modifier.width(48.dp),
                        )
                    }
                }
            }
        }
        // divider (#626262) at the bottom of the 56dp tab bar
        Box(Modifier.fillMaxWidth().height(3.dp).background(Color.Black))
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF626262)))
    }
}

@Composable
private fun HistoryRow(term: String, onClick: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onClick() }
            .padding(start = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WmImage(
            resId = R.drawable.ic_music_library_list_history_icon_normal,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = term,
            color = Color.White,
            fontSize = 16.sp,
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            WmImage(
                resId = R.drawable.ic_music_library_list_history_delete_normal,
                contentDescription = stringResource(R.string.ID560003),
                modifier = Modifier.size(24.dp).clickable { onDelete() },
            )
        }
    }
}
