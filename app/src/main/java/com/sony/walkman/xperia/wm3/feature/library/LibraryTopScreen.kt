package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.ui.WmImage
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryIcon
import com.sony.walkman.xperia.wm3.core.playback.PlayerController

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
) {
    val order by prefs.iconOrder.collectAsState()
    val version by prefs.settingsVersion.collectAsState()
    val visibleIcons = remember(order, version) {
        order.filter { prefs.isIconEnabled(it) && it.action != LibraryAction.USB_DAC }
    }
    val pages = remember(visibleIcons) { visibleIcons.chunked(10).ifEmpty { listOf(emptyList()) } }
    val pagerState = rememberPagerState(pageCount = { pages.size })
    var menuExpanded by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(Color.Black).windowInsetsPadding(WindowInsets.statusBars)) {
        Box(Modifier.fillMaxWidth().height(88.dp)) {
            Text(
                text = stringResource(R.string.ID520008),
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 16.dp, end = 148.dp, top = 8.dp)
                    .height(56.dp),
            )
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                WmImage(
 resId = R.mipmap.btn_option_normal,
 contentDescription = stringResource(R.string.ID500019),
 modifier = Modifier
                        .size(48.dp)
                        .clickable { menuExpanded = true }
                        .padding(12.dp
 )                )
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
                        onClick = { menuExpanded = false; onHelp() },
                    )
                }
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(32.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF282828))
                .clickable { onSearch() }
                .padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WmImage(
 resId = R.drawable.btn_music_library_filter_keyword_search_normal,
 contentDescription = null,
 modifier = Modifier.size(20.dp
 )            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.ID560000),
                color = Color(0xFF99FFFFFF),
                fontSize = 16.sp,
                fontWeight = FontWeight.Light,
            )
        }
        Spacer(Modifier.height(16.dp))
        Column(Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) { page ->
                val items = pages[page]
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.Center,
                ) {
                    items.chunked(2).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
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
}

@Composable
fun LibraryTopIconItem(
    icon: LibraryIcon,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Column(
        modifier
            .height(96.dp)
            .padding(4.dp)
            .clickable { onClick() },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1E1E1E)),
            contentAlignment = Alignment.Center,
        ) {
            WmImage(
 resId = icon.drawableRes,
 contentDescription = null,
 modifier = Modifier.size(56.dp
 )            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(icon.titleRes),
            color = Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Light,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp,
        )
    }
}
