package com.sony.walkman.xperia.wm3.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.RepeatMode
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.data.scanner.MediaScanner
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(
    prefs: AppPreferences,
    repo: ContentsRepository,
    controller: PlayerController,
    onBack: () -> Unit,
    onCustomizeIcons: () -> Unit,
    onOpenPlayer: () -> Unit,
    onOpenEffects: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var version by remember { mutableStateOf(0) }
    var scanning by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showRebuildDialog by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("") }
    var showSubDialog by remember { mutableStateOf<String?>(null) }
    val state by controller.state.collectAsState()

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(
            title = stringResource(R.string.ID500019),
            showPlaybackTransition = true,
            onPlaybackTransition = onOpenPlayer,
            showLibraryTransition = true,
            onLibraryTransition = onBack,
        )
        LazyColumn(Modifier.fillMaxSize()) {
            item { SectionHeader("Playback") }
            item {
                SettingSwitchRow("Shuffle", state.shuffleMode) {
                    controller.toggleShuffle()
                    version++
                }
            }
            item {
                SettingValueRow("Repeat", repeatLabel(state.repeatMode)) {
                    val next = when (state.repeatMode) {
                        RepeatMode.OFF -> RepeatMode.ALL
                        RepeatMode.ALL -> RepeatMode.ONE
                        RepeatMode.ONE -> RepeatMode.OFF
                    }
                    controller.setRepeat(next)
                    version++
                }
            }
            item {
                SettingValueRow("Playback range", "All range:Continue with the next list after finishing the list that includes the selected song.") {
                    showSubDialog = "Playback range"
                }
            }
            item {
                SettingSwitchRow(
                    "Play on cassette tape screen",
                    prefs.cassetteMode,
                    "Display the cassette tape after a certain period of time when displaying the playback screen."
                ) {
                    prefs.cassetteMode = !prefs.cassetteMode
                    version++
                }
            }
            item {
                SettingValueRow(
                    "Artist list display",
                    if (prefs.albumArtistMode) "Album artist:Sort by album artist." else "Artist:Sort by song artist."
                ) {
                    prefs.albumArtistMode = !prefs.albumArtistMode
                    version++
                }
            }
            item { SectionHeader("DSD") }
            item {
                SettingValueRow("USB output for DSD", "Auto:Automatically selects DSD-RAW or PCM based on output device.") { }
            }
            item {
                SettingValueRow("Filtering during DSD playback", "Slow roll-off:Good for highly expressive music, such as breathy vocals or strings, to get the uniquely warm DSD sound.") { }
            }
            item {
                SettingValueRow("Gain during DSD playback", "-3 dB:Recommended gain setting") { }
            }
            item { SectionHeader("Database") }
            item {
                SettingValueRow("Database update", if (scanning) "Scanning…" else statusText) {
                    if (!scanning) {
                        scanning = true
                        scope.launch {
                            val res = withContext(Dispatchers.IO) {
                                MediaScanner(context.applicationContext, com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase.get(context.applicationContext)).scan()
                            }
                            statusText = "${res.tracks} tracks"
                            scanning = false
                        }
                    }
                }
            }
            item { SettingValueRow("Database rebuild", "") { showRebuildDialog = true } }
            item { SettingValueRow("Customize library icons", "") { onCustomizeIcons() } }
            item { SectionHeader("Other") }
            item { SettingValueRow("Display off mode", "") { prefs.displayOffMode = !prefs.displayOffMode; version++ } }
            item { SettingValueRow("Initialize settings", "") { showResetDialog = true } }
            item { SettingValueRow("Sound adjustment", if (com.sony.walkman.xperia.wm3.feature.effects.EffectGating.soundEffectsAvailable) "" else "Unavailable on this device") { onOpenEffects() } }
            item { SettingValueRow("About W. Music", "W. Music 4 Xperia 4.0.0") { } }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Initialize settings") },
            text = { Text(stringResource(R.string.ID500517)) },
            confirmButton = {
                TextButton(onClick = {
                    prefs.resetAll()
                    showResetDialog = false
                    version++
                }) { Text(stringResource(R.string.ID500000)) }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text(stringResource(R.string.ID500001)) } },
        )
    }
    if (showRebuildDialog) {
        AlertDialog(
            onDismissRequest = { showRebuildDialog = false },
            title = { Text("Database rebuild") },
            text = { Text("Rebuild the music library database?") },
            confirmButton = {
                TextButton(onClick = {
                    showRebuildDialog = false
                    scanning = true
                    scope.launch {
                        val res = withContext(Dispatchers.IO) {
                            MediaScanner(context.applicationContext, com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase.get(context.applicationContext)).scan()
                        }
                        statusText = "${res.tracks} tracks"
                        scanning = false
                    }
                }) { Text(stringResource(R.string.ID500000)) }
            },
            dismissButton = { TextButton(onClick = { showRebuildDialog = false }) { Text(stringResource(R.string.ID500001)) } },
        )
    }
    showSubDialog?.let { title ->
        AlertDialog(
            onDismissRequest = { showSubDialog = null },
            title = { Text(title) },
            text = { Text("This setting is not available on this device.") },
            confirmButton = { TextButton(onClick = { showSubDialog = null }) { Text(stringResource(R.string.ID500000)) } },
        )
    }
}

private fun repeatLabel(mode: RepeatMode): String = when (mode) {
    RepeatMode.OFF -> "Repeat off"
    RepeatMode.ALL -> "Repeat all"
    RepeatMode.ONE -> "Repeat one"
}

@Composable
private fun SectionHeader(title: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.BottomStart,
    ) {
        Text(
            text = title,
            color = Color(0xFF99FFFFFF),
            fontSize = 14.sp,
            lineHeight = 19.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 3.dp),
        )
    }
}

@Composable
private fun SettingDivider() {
    Box(Modifier.fillMaxWidth().height(8.dp).padding(top = 7.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x33FFFFFF)))
    }
}

@Composable
private fun SettingValueRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = if (subtitle.isBlank()) 48.dp else 64.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            title,
            color = Color.White,
            fontSize = 16.sp,
            lineHeight = 21.sp,
            modifier = Modifier.padding(top = if (subtitle.isBlank()) 0.dp else 12.dp, bottom = 0.dp),
        )
        if (subtitle.isNotBlank()) {
            Text(
                subtitle,
                color = Color(0xFF99FFFFFF),
                fontSize = 14.sp,
                lineHeight = 19.5.sp,
                modifier = Modifier.padding(bottom = 12.dp),
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(title: String, checked: Boolean, subtitle: String = "", onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = if (subtitle.isBlank()) 48.dp else 64.dp)
            .clickable { onToggle() }
            .padding(start = 16.dp, end = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                title,
                color = Color.White,
                fontSize = 16.sp,
                lineHeight = 21.sp,
                modifier = Modifier.padding(top = if (subtitle.isBlank()) 0.dp else 12.dp, bottom = if (subtitle.isBlank()) 0.dp else 0.dp),
            )
            if (subtitle.isNotBlank()) {
                Text(
                    subtitle,
                    color = Color(0xFF99FFFFFF),
                    fontSize = 14.sp,
                    lineHeight = 19.5.sp,
                    modifier = Modifier.padding(bottom = 12.dp),
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = androidx.compose.material3.SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF666666),
                checkedTrackColor = Color(0xFF9A9A9A),
                uncheckedThumbColor = Color(0xFF9A9A9A),
                uncheckedTrackColor = Color(0xFF555555),
                uncheckedBorderColor = Color(0xFF555555),
            ),
        )
    }
}
