package com.sony.walkman.xperia.wm3.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var version by remember { mutableStateOf(0) }
    var scanning by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showRebuildDialog by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("") }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = stringResource(R.string.ID500019), onBack = onBack)
        LazyColumn(Modifier.fillMaxSize()) {
            item {
                SettingRow(stringResource(R.string.ID500067)) {
                    val next = when (controller.state.value.repeatMode) {
                        RepeatMode.OFF -> RepeatMode.ALL
                        RepeatMode.ALL -> RepeatMode.ONE
                        RepeatMode.ONE -> RepeatMode.OFF
                    }
                    controller.setRepeat(next)
                    version++
                }
            }
            item {
                SettingSwitchRow("Shuffle", controller.state.value.shuffleMode) {
                    controller.toggleShuffle()
                    version++
                }
            }
            item {
                SettingSwitchRow(stringResource(R.string.ID500062), false) { }
            }
            item {
                SettingSwitchRow("Cassette", prefs.cassetteMode) {
                    prefs.cassetteMode = !prefs.cassetteMode
                    version++
                }
            }
            item {
                SettingSwitchRow("Artist list display (album artist)", prefs.albumArtistMode) {
                    prefs.albumArtistMode = !prefs.albumArtistMode
                    version++
                }
            }
            item {
                SettingSwitchRow("Display off mode", prefs.displayOffMode) {
                    prefs.displayOffMode = !prefs.displayOffMode
                    version++
                }
            }
            item { SettingRow("Customize library icons") { onCustomizeIcons() } }
            item {
                SettingRow("Database update (${if (scanning) "scanning…" else statusText})") {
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
            item { SettingRow("Database rebuild") { showRebuildDialog = true } }
            item { SettingRow("Initialize settings") { showResetDialog = true } }
            item { SettingRow("Sound adjustment (unavailable on this device)") { } }
            item { SettingRow("About W. Music") { statusText = "W. Music 4 Xperia 4.0.0" } }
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
}

@Composable
private fun SettingRow(title: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x33FFFFFF)))
}

@Composable
private fun SettingSwitchRow(title: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onToggle() }
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = Color.White, fontSize = 16.sp, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = null)
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x33FFFFFF)))
}
