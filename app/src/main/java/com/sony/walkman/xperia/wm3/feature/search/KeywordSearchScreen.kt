package com.sony.walkman.xperia.wm3.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.feature.library.MiniPlayer
import com.sony.walkman.xperia.wm3.feature.library.TrackRow
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar
import com.sony.walkman.xperia.wm3.feature.library.formatDuration
import com.sony.walkman.xperia.wm3.feature.library.trackFormatLabel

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
    val results by remember(query) {
        if (query.isBlank()) kotlinx.coroutines.flow.flowOf(emptyList())
        else repo.search(query.trim())
    }.collectAsState(initial = emptyList())

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = stringResource(R.string.ID560000), onBack = onBack)
        Row(
            Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(Color(0xFF282828))
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = query,
                onValueChange = { query = it },
                textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                cursorBrush = SolidColor(Color.White),
                modifier = Modifier.weight(1f),
                singleLine = true,
                decorationBox = { inner ->
                    if (query.isEmpty()) Text(stringResource(R.string.ID560000), color = Color(0xFF99FFFFFF))
                    inner()
                },
            )
            if (query.isNotBlank()) {
                Text(
                    text = stringResource(R.string.ID500001),
                    color = Color.White,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable {
                        val updated = (listOf(query.trim()) + history).distinct().take(20)
                        prefs.keywordSearchHistory = updated
                        history = updated
                    },
                )
            }
        }
        Box(Modifier.weight(1f)) {
            when {
                query.isBlank() -> LazyColumn(Modifier.fillMaxSize()) {
                    if (history.isNotEmpty()) {
                        item {
                            Text(
                                text = stringResource(R.string.ID500001),
                                color = Color(0xFF99FFFFFF),
                                fontSize = 14.sp,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    prefs.clearKeywordSearchHistory()
                                    history = emptyList()
                                }.padding(16.dp),
                            )
                        }
                    }
                    items(history) { term ->
                        Text(
                            text = term,
                            color = Color.White,
                            fontSize = 16.sp,
                            modifier = Modifier.fillMaxWidth().clickable { query = term }.padding(16.dp),
                        )
                    }
                }
                results.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No results", color = Color(0xFF99FFFFFF))
                }
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(results, key = { it.id }) { track: TrackEntity ->
                        TrackRow(
                            title = track.title ?: track.displayName,
                            subtitle = track.artist.orEmpty(),
                            durationText = formatDuration(track.duration),
                            formatLabel = trackFormatLabel(track).first,
                            hiRes = trackFormatLabel(track).second,
                            onClick = {
                                val idx = results.indexOf(track)
                                controller.play(results, idx)
                            },
                        )
                    }
                }
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }
}
