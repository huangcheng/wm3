package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage

/**
 * Screen header matching original action_item_area.xml:
 * height 56dp, title text_size_L (20sp), weight 500, 16dp start margin, 148dp end margin.
 * Action order: volume count "0" (48dp), update_db or playback transition (48dp), options menu (48dp).
 * No back arrow in originals: navigation uses the system back gesture/button.
 */
@Composable
fun WmTopAppBar(
    title: String,
    onBack: (() -> Unit)? = null,
    showUpdateDatabase: Boolean = false,
    showPlaybackTransition: Boolean = false,
    showLibraryTransition: Boolean = false,
    onLibraryTransition: (() -> Unit)? = null,
    updating: Boolean = false,
    onUpdateDatabase: (() -> Unit)? = null,
    onPlaybackTransition: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null,
    showVolume: Boolean = true,
    menuExpanded: Boolean = false,
    menuTitle: String? = null,
    onMenuDismiss: () -> Unit = {},
    menuContent: @Composable () -> Unit = {},
) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 24.dp)
            .height(56.dp),
    ) {
        // Inner 56dp header at y=24dp (original: content inset 136px + 24dp layer padding)
        Box(Modifier.fillMaxWidth().height(56.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp, end = 148.dp),
        )
        Row(Modifier.align(Alignment.CenterEnd).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (showVolume) {
                // Volume count HUD (original transition_volume_dialog: 48dp button showing count)
                Box(
                    Modifier.size(48.dp).clickable(enabled = false) {},
                    contentAlignment = Alignment.Center,
                ) {
                    if (updating) {
                        Text("…", color = Color.White, fontSize = 14.sp)
                    } else {
                        Box(
                            Modifier.size(24.dp).background(Color(0xFFDDDDDD), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("0", color = Color(0xFF333333), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            if (showUpdateDatabase) {
                WmImage(
                    resId = R.mipmap.btn_music_library_db_update_normal,
                    contentDescription = stringResource(R.string.ID520036),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable(enabled = !updating) { onUpdateDatabase?.invoke() },
                )
            }
            if (showPlaybackTransition && onPlaybackTransition != null) {
                WmImage(
                    resId = R.mipmap.btn_audio_action_item_transition_to_audio_play_normal,
                    contentDescription = stringResource(R.string.ID510002),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .size(48.dp)
                        .clickable { onPlaybackTransition() },
                )
            }
            if (showLibraryTransition && onLibraryTransition != null) {
                // original transition_library_top icon uses btn_audio_action_item_transition_to_library_normal
                WmImage(
                    resId = R.mipmap.btn_audio_action_item_transition_to_library_normal,
                    contentDescription = stringResource(R.string.ID520000),
                    modifier = Modifier.size(48.dp).clickable { onLibraryTransition() },
                )
            }
            if (onOpenMenu != null) {
                WmImage(
                    resId = R.mipmap.btn_option_normal,
                    contentDescription = stringResource(R.string.ID500020),
                    modifier = Modifier
                        .size(48.dp)
                        .clickable { onOpenMenu() },
                )
            }
        }
        }
    }
    if (menuExpanded) {
        WmDialogPanel(title = menuTitle, onDismiss = onMenuDismiss) {
            menuContent()
        }
    }
}
