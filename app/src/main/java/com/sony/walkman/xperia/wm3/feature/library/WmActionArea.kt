package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage

/**
 * Original action_item_area.xml layout: 56dp bar, 48x48 buttons 4dp vertical margin,
 * gravity end. Order in original: volume, update_database, (transition_music_player|transition_library_top), open_menu.
 */
@Composable
fun WmActionArea(
    title: String,
    modifier: Modifier = Modifier,
    fontSize: Int = 20,
    showBackToLibrary: Boolean = false,
    onBackToLibrary: (() -> Unit)? = null,
    showUpdateDatabase: Boolean = false,
    updating: Boolean = false,
    onUpdateDatabase: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null,
    menuExpanded: Boolean,
    onMenuDismiss: () -> Unit,
    menuContent: @Composable () -> Unit = {},
) {
    Box(modifier.fillMaxWidth().height(56.dp)) {
        Text(
            text = title,
            color = Color.White,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 16.dp, end = 148.dp),
        )
        Row(
            Modifier.align(Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Volume (original: transition_volume_dialog_000, 48dp, 4dp vertical margin)
            if (showUpdateDatabase) {
                // Count HUD (original shows volume level text in the same position).
                Box(
                    Modifier.size(48.dp).clickable(enabled = !updating) { onUpdateDatabase?.invoke() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (updating) {
                        Text("…", color = Color.White, fontSize = 14.sp)
                    } else {
                        Box(
                            Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFDDDDDD)),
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
                        .padding(vertical = 4.dp)
                        .size(48.dp)
                        .clickable(enabled = !updating) { onUpdateDatabase?.invoke() },
                )
            }
            if (showBackToLibrary && onBackToLibrary != null) {
                WmImage(
                    resId = R.mipmap.btn_audio_action_item_transition_to_library_normal,
                    contentDescription = stringResource(R.string.ID520000),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .size(48.dp)
                        .clickable { onBackToLibrary() },
                )
            }
            if (onOpenMenu != null) {
                WmImage(
                    resId = R.mipmap.btn_option_normal,
                    contentDescription = stringResource(R.string.ID500020),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .size(48.dp)
                        .clickable { onOpenMenu() },
                )
            }
        }
        if (menuExpanded) {
            Box(Modifier.align(Alignment.TopEnd).padding(top = 48.dp)) {
                menuContent()
            }
        }
    }
}
