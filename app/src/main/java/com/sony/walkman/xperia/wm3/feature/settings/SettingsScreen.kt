package com.sony.walkman.xperia.wm3.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import com.sony.walkman.xperia.wm3.feature.library.MiniPlayer
import com.sony.walkman.xperia.wm3.feature.library.WmSingleChoiceDialog
import com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar
import com.sony.walkman.xperia.wm3.feature.library.WmDialogPanel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Settings screen, item order and strings follow the original SettingItemManager.createSettingItems:
 * [Playback] Shuffle / Repeat / Playback range / Play on cassette tape screen / Artist list display
 * [DSD] USB output for DSD / Filtering during DSD playback / Gain during DSD playback
 * [Database] Rebuild database / Update database / Folders to be imported
 * [Other] Play time / Reset settings / Reset Sound adjustment settings / About Music player
 */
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
    var statusText by remember { mutableStateOf("") }
    var choiceDialog by remember { mutableStateOf<String?>(null) }
    var confirmDialog by remember { mutableStateOf<String?>(null) }
    val state by controller.state.collectAsState()
    val scanDoneText = stringResource(R.string.ID520513)

    fun scan() {
        if (scanning) return
        scanning = true
        scope.launch {
            withContext(Dispatchers.IO) {
                MediaScanner(context.applicationContext, com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase.get(context.applicationContext)).scan()
            }
            statusText = scanDoneText
            scanning = false
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black).windowInsetsPadding(WindowInsets.statusBars)) {
        WmTopAppBar(
            title = stringResource(R.string.ID500019),
            showPlaybackTransition = true,
            onPlaybackTransition = onOpenPlayer,
            showLibraryTransition = true,
            onLibraryTransition = onBack,
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x99FFFFFF)))
        LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            item { SectionHeader(stringResource(R.string.ID510008)) }
            item { SettingSwitchRow(stringResource(R.string.ID510009), state.shuffleMode) { controller.toggleShuffle(); version++ } }
            item { SettingValueRow(stringResource(R.string.ID510010), repeatLabel(state.repeatMode)) { choiceDialog = "Repeat" } }
            item {
                SettingValueRow(stringResource(R.string.ID510014), stringResource(R.string.ID510015) + ":" + stringResource(R.string.ID510503)) {
                    choiceDialog = "Playback range"
                }
            }
            item {
                SettingSwitchRow(stringResource(R.string.ID510017), prefs.cassetteMode, stringResource(R.string.ID510505)) {
                    prefs.cassetteMode = !prefs.cassetteMode; version++
                }
            }
            item {
                SettingValueRow(
                    stringResource(R.string.ID520041),
                    (if (prefs.albumArtistMode) stringResource(R.string.ID500024) + ":" + stringResource(R.string.ID520520)
                    else stringResource(R.string.ID500023) + ":" + stringResource(R.string.ID520519)),
                ) { choiceDialog = "Artist list display" }
            }
            item { SettingDivider() }
            item { SectionHeader(stringResource(R.string.ID500053)) }
            item { SettingValueRow(stringResource(R.string.ID510019), stringResource(R.string.ID500068) + ":" + stringResource(R.string.ID510507)) { } }
            item { SettingValueRow(stringResource(R.string.ID510021), stringResource(R.string.ID510022) + ":" + stringResource(R.string.ID510511)) { } }
            item { SettingValueRow(stringResource(R.string.ID510024), stringResource(R.string.ID510026) + ":" + stringResource(R.string.ID510514)) { } }
            item { SettingDivider() }
            item { SectionHeader(stringResource(R.string.ID520038)) }
            item { SettingValueRow(stringResource(R.string.ID520037), stringResource(R.string.ID520535)) { confirmDialog = "Rebuild" } }
            item { SettingValueRow(stringResource(R.string.ID520036), stringResource(R.string.ID520536)) { scan() } }
            item { SettingValueRow(stringResource(R.string.ID500138), stringResource(R.string.ID520562)) { } }
            item { SettingDivider() }
            item { SectionHeader(stringResource(R.string.ID500067)) }
            item { PlayTimeRow() }
            item { SettingOneLineRow(stringResource(R.string.ID500064)) { confirmDialog = "Reset" } }
            item { SettingOneLineRow(stringResource(R.string.ID550003)) { confirmDialog = "ResetSound" } }
            item { SettingOneLineRow(stringResource(R.string.ID500065)) { confirmDialog = "About" } }
            if (statusText.isNotBlank()) {
                item { Text(statusText, color = Color(0xFF99FFFFFF), fontSize = 12.sp, modifier = Modifier.padding(16.dp)) }
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }

    choiceDialog?.let { which ->
        when (which) {
            "Repeat" -> WmSingleChoiceDialog(
                title = stringResource(R.string.ID510010),
                options = listOf(stringResource(R.string.ID510011), stringResource(R.string.ID510013), stringResource(R.string.ID510012)),
                selectedIndex = when (state.repeatMode) { RepeatMode.OFF -> 0; RepeatMode.ALL -> 1; RepeatMode.ONE -> 2 },
                onSelect = { i ->
                    controller.setRepeat(when (i) { 0 -> RepeatMode.OFF; 1 -> RepeatMode.ALL; else -> RepeatMode.ONE })
                    version++
                },
                onDismiss = { choiceDialog = null },
            )
            "Playback range" -> WmSingleChoiceDialog(
                title = stringResource(R.string.ID510014),
                options = listOf(stringResource(R.string.ID510015), stringResource(R.string.ID510016)),
                selectedIndex = 0,
                onSelect = { },
                onDismiss = { choiceDialog = null },
            )
            else -> WmSingleChoiceDialog(
                title = stringResource(R.string.ID520041),
                options = listOf(stringResource(R.string.ID500023), stringResource(R.string.ID500024)),
                selectedIndex = if (prefs.albumArtistMode) 1 else 0,
                onSelect = { i -> prefs.albumArtistMode = i == 1; version++ },
                onDismiss = { choiceDialog = null },
            )
        }
    }

    confirmDialog?.let { which ->
        when (which) {
            "About" -> WmDialogPanel(title = stringResource(R.string.ID500065), onDismiss = { confirmDialog = null }) {
                Text(
                    text = stringResource(R.string.ID500066, "1.0.0", "2019, 2020, 2021, 2022, 2023, 2024, 2025"),
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
                DialogOkButton { confirmDialog = null }
            }
            "Reset" -> WmDialogPanel(title = stringResource(R.string.ID500064), onDismiss = { confirmDialog = null }) {
                Text(
                    text = stringResource(R.string.ID500517),
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
                DialogButtons(
                    onCancel = { confirmDialog = null },
                    onOk = { prefs.resetAll(); confirmDialog = null; version++ },
                )
            }
            "Rebuild" -> WmDialogPanel(title = stringResource(R.string.ID520037), onDismiss = { confirmDialog = null }) {
                Text(
                    text = stringResource(R.string.ID520535),
                    color = Color.White,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp),
                )
                DialogButtons(onCancel = { confirmDialog = null }, onOk = { confirmDialog = null; scan() })
            }
            else -> WmDialogPanel(title = stringResource(R.string.ID550003), onDismiss = { confirmDialog = null }) {
                DialogOkButton { confirmDialog = null }
            }
        }
    }
}

@Composable
private fun DialogOkButton(onOk: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.End) {
        Text(stringResource(R.string.ID500000), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { onOk() }.padding(8.dp))
    }
}

@Composable
private fun DialogButtons(onCancel: () -> Unit, onOk: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.End) {
        Text(stringResource(R.string.ID500001), color = Color(0xFF99FFFFFF), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { onCancel() }.padding(8.dp))
        Spacer(Modifier.width(8.dp))
        Text(stringResource(R.string.ID500000), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.clickable { onOk() }.padding(8.dp))
    }
}

private fun repeatLabel(mode: RepeatMode): String = when (mode) {
    RepeatMode.OFF -> "Repeat off"
    RepeatMode.ALL -> "Repeat all"
    RepeatMode.ONE -> "Repeat 1 song"
}

/** list_item_setting_category.xml: minHeight 48dp, text_size_S secondary weight Medium, lastBaselineToBottomHeight 12dp. */
@Composable
private fun SectionHeader(title: String) {
    Box(
        Modifier.fillMaxWidth().height(48.dp).padding(horizontal = 16.dp),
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

/** list_item_setting_divider.xml: 8dp tall with a 1dp listDivider line at 7dp. */
@Composable
private fun SettingDivider() {
    Box(Modifier.fillMaxWidth().height(8.dp).padding(top = 7.dp)) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x33FFFFFF)))
    }
}

/** list_item_setting_one_line.xml: minHeight 48dp, text_size_M, lastBaselineToBottomHeight 20dp. */
@Composable
private fun SettingOneLineRow(title: String, onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { onClick() }.padding(horizontal = 16.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(title, color = Color.White, fontSize = 16.sp, lineHeight = 21.sp)
    }
}

/** list_item_setting_two_line.xml: minHeight 64dp; title baseline 28dp, description baseline 20dp below. */
@Composable
private fun SettingValueRow(title: String, subtitle: String, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clickable { onClick() }
            .padding(horizontal = 16.dp),
    ) {
        Text(title, color = Color.White, fontSize = 16.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 12.dp))
        Text(subtitle, color = Color(0xFF99FFFFFF), fontSize = 14.sp, lineHeight = 19.5.sp, modifier = Modifier.padding(bottom = 12.dp))
    }
}

/** list_item_setting_switch_two_line.xml */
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
            Text(title, color = Color.White, fontSize = 16.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = if (subtitle.isBlank()) 0.dp else 12.dp))
            if (subtitle.isNotBlank()) {
                Text(subtitle, color = Color(0xFF99FFFFFF), fontSize = 14.sp, lineHeight = 19.5.sp, modifier = Modifier.padding(bottom = 12.dp))
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF666666),
                checkedTrackColor = Color(0xFF9A9A9A),
                uncheckedThumbColor = Color(0xFF9A9A9A),
                uncheckedTrackColor = Color(0xFF555555),
                uncheckedBorderColor = Color(0xFF555555),
            ),
        )
    }
}

/** list_item_setting_play_time.xml: minHeight 104dp; title + 4 description lines (Audio played time). */
@Composable
private fun PlayTimeRow() {
    Column(Modifier.fillMaxWidth().heightIn(min = 104.dp).padding(horizontal = 16.dp)) {
        Text(stringResource(R.string.ID510045), color = Color.White, fontSize = 16.sp, lineHeight = 21.sp, modifier = Modifier.padding(top = 12.dp))
        Text(stringResource(R.string.ID510039) + " " + stringResource(R.string.ID500116), color = Color(0xFF99FFFFFF), fontSize = 14.sp, lineHeight = 19.5.sp, modifier = Modifier.padding(start = 14.dp))
        Text(stringResource(R.string.ID510050) + " " + stringResource(R.string.ID500116), color = Color(0xFF99FFFFFF), fontSize = 14.sp, lineHeight = 19.5.sp, modifier = Modifier.padding(bottom = 12.dp))
    }
}
