package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
 * title 56dp height, text_size_L (20sp) weight Medium, margins start 16dp / end 148dp;
 * action buttons 48x48 with 4dp vertical margin pinned to end.
 * Action order (from original): volume, update_database, transition_music_player|library_top, open_menu.
 */
@Composable
fun WmTopAppBar(
    title: String,
    onBack: (() -> Unit)? = null,
    showUpdateDatabase: Boolean = false,
    updating: Boolean = false,
    onUpdateDatabase: (() -> Unit)? = null,
    onOpenMenu: (() -> Unit)? = null,
    menuExpanded: Boolean = false,
    onMenuDismiss: () -> Unit = {},
    menuContent: @Composable () -> Unit = {},
) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars)
            .height(56.dp),
    ) {
        if (onBack != null) {
            WmImage(
                resId = R.mipmap.btn_audio_action_item_transition_to_library_normal,
                contentDescription = stringResource(R.string.ID520000),
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 4.dp, top = 4.dp, bottom = 4.dp)
                    .size(48.dp)
                    .clickable { onBack() },
            )
        }
        Text(
            text = title,
            color = Color(0xFFFFFFFF),
            fontSize = 20.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = if (onBack != null) 56.dp else 16.dp, end = 148.dp),
        )
        Row(Modifier.align(Alignment.CenterEnd), verticalAlignment = Alignment.CenterVertically) {
            if (showUpdateDatabase) {
                Box(
                    Modifier.size(48.dp).clickable(enabled = !updating) { onUpdateDatabase?.invoke() },
                    contentAlignment = Alignment.Center,
                ) {
                    if (updating) {
                        Text("…", color = Color.White, fontSize = 14.sp)
                    } else {
                        Box(
                            Modifier.size(24.dp).background(Color(0xFFDDDDDD), androidx.compose.foundation.shape.CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("0", color = Color(0xFF333333), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                WmImage(
                    resId = R.mipmap.btn_music_library_db_update_normal,
                    contentDescription = stringResource(R.string.ID520036),
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .size(48.dp)
                        .clickable(enabled = !updating) { onUpdateDatabase?.invoke() },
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
    }
    if (menuExpanded) {
        menuContent()
    }
}
