package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryIcon
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.ui.WmImage

@Composable
fun LibraryTopScreen(
    prefs: AppPreferences,
    controller: PlayerController,
    onOpenAction: (LibraryAction) -> Unit,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onCustomizeIcons: () -> Unit,
    onHelp: () -> Unit,
    onOpenPlayer: () -> Unit,
    onUpdateDatabase: () -> Unit,
    updating: Boolean,
) {
    val order by prefs.iconOrder.collectAsState()
    val version by prefs.settingsVersion.collectAsState()
    val visibleIcons = remember(order, version) {
        order.filter { prefs.isIconEnabled(it) && it.action != LibraryAction.USB_DAC }
    }
    val pages = remember(visibleIcons) { visibleIcons.chunked(10).ifEmpty { listOf(emptyList()) } }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    var menuExpanded by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(!prefs.libraryTopHelpShown) }

    Box(Modifier.fillMaxSize()) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        // Header: 96dp — title (56dp) + search box (40dp)
        Box(Modifier.fillMaxWidth().height(96.dp)) {
            Text(
                text = stringResource(R.string.ID520008),
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, end = 148.dp)
                    .height(56.dp)
                    .wrapContentHeight(),
            )
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Update database button (circular progress indicator in original)
                Box(
                    Modifier.size(48.dp).clickable(enabled = !updating) { onUpdateDatabase() },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = if (updating) "…" else "0",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                WmImage(
                    resId = R.mipmap.btn_music_library_db_update_normal,
                    contentDescription = "Update database",
                    modifier = Modifier.size(48.dp).clickable(enabled = !updating) { onUpdateDatabase() }.padding(12.dp),
                )
                WmImage(
                    resId = R.mipmap.btn_option_normal,
                    contentDescription = stringResource(R.string.ID500019),
                    modifier = Modifier.size(48.dp).clickable { menuExpanded = true }.padding(12.dp),
                )
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID500019)) },
                        onClick = { menuExpanded = false; onSettings() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID520034)) },
                        onClick = { menuExpanded = false; onCustomizeIcons() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID520035)) },
                        onClick = { menuExpanded = false; prefs.resetIconOrder() },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.ID500060)) },
                        onClick = { menuExpanded = false; showHelp = true },
                    )
                }
            }
            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(40.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(20.dp))
                    .clickable { onSearch() }
                    .padding(start = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WmImage(
                    resId = R.drawable.btn_music_library_filter_keyword_search_normal,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.ID560000),
                    color = Color(0xFF99FFFFFF),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Light,
                )
            }
        }
        Column(Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                val items = pages[page]
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 9.dp),
                    verticalArrangement = Arrangement.Top,
                ) {
                    items.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { icon ->
                                LibraryTopIconItem(
                                    icon = icon,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onOpenAction(icon.action) },
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            Row(
                Modifier.fillMaxWidth().height(24.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(pages.size) { i ->
                    Box(
                        Modifier
                            .padding(horizontal = 4.dp)
                            .size(8.dp)
                            .alpha(if (i == pagerState.currentPage) 1f else 0.38f)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
        }
        MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }
    if (showHelp) {
        LibraryHelpGuideOverlay(onClose = {
            showHelp = false
            prefs.libraryTopHelpShown = true
        })
    }
    }
}

@Composable
fun LibraryTopIconItem(
    icon: LibraryIcon,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Row(
        modifier
            .height(72.dp)
            .padding(horizontal = 9.dp, vertical = 12.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        WmImage(
            resId = icon.drawableRes,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
        )
        Spacer(Modifier.width(4.dp))
        Text(
            text = stringResource(icon.titleRes),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Light,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp,
            modifier = Modifier.weight(1f).padding(start = 4.dp, end = 8.dp),
        )
    }
}
