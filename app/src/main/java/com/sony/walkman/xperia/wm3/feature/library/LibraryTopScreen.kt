package com.sony.walkman.xperia.wm3.feature.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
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

/**
 * Library top screen. Geometry matches the original sw360dp layout (density 2.625, 411dp wide):
 * - content starts below the status bar + 24dp layer padding (MainActivity.setViewPaddingTop)
 * - header_space 96dp: title 56dp (20sp, Medium, start 16dp, end 148dp), search box 40dp at bottom
 * - pager: 2 columns per page, column width = (width - 18dp) / 2, row height 72dp, top margin 8dp,
 *   horizontal margin 9dp; item design 48dp tall (12dp vertical margin), icon 32dp, text 14sp Light
 * - indicator 24dp with 16dp dots
 * - mini player 72dp at the bottom
 */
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
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 24.dp),
        ) {
            Box(Modifier.fillMaxWidth().height(96.dp)) {
                // Title 56dp, text_size_L 20sp weight Medium, gravity start|center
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
                        .wrapContentHeight(Alignment.CenterVertically),
                )
                // Action item area: 56dp bar aligned to header top; 48dp buttons flush end
                Row(
                    Modifier
                        .align(Alignment.TopEnd)
                        .height(56.dp)
                        .padding(top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(48.dp).clickable(enabled = !updating) { onUpdateDatabase() },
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
                        modifier = Modifier.size(48.dp).clickable(enabled = !updating) { onUpdateDatabase() },
                    )
                    WmImage(
                        resId = R.mipmap.btn_option_normal,
                        contentDescription = stringResource(R.string.ID500020),
                        modifier = Modifier.size(48.dp).clickable { menuExpanded = true },
                    )
                }
                // Search box 40dp at bottom of header: rounded 20dp, 1dp C3 border, drawableStart icon
                Row(
                    Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(40.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .border(1.dp, Color(0x61FFFFFF), RoundedCornerShape(20.dp))
                        .clickable { onSearch() }
                        .padding(start = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    WmImage(
                        resId = R.drawable.btn_music_library_filter_keyword_search_normal,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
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
                        Modifier.fillMaxSize().padding(horizontal = 9.dp, vertical = 8.dp),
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
                // Indicator 24dp; each dot 16dp, alpha 1.0 active / 0.38 inactive
                Row(
                    Modifier.fillMaxWidth().height(24.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(pages.size) { i ->
                        WmImage(
                            resId = R.mipmap.page_indicator_normal,
                            contentDescription = null,
                            modifier = Modifier
                                .size(16.dp)
                                .alpha(if (i == pagerState.currentPage) 1f else 0.38f),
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
        if (menuExpanded) {
            WmDialogPanel(title = null, onDismiss = { menuExpanded = false }) {
                WmMenuRow(stringResource(R.string.ID500019)) { menuExpanded = false; onSettings() }
                WmMenuRow(stringResource(R.string.ID520034)) { menuExpanded = false; onCustomizeIcons() }
                WmMenuRow(stringResource(R.string.ID520035)) { menuExpanded = false; prefs.resetIconOrder() }
                WmMenuRow(stringResource(R.string.ID500060)) { menuExpanded = false; showHelp = true }
            }
        }
    }
}

/** Original library_top_pager_fragment_item.xml: 72dp tall; design box 48dp (12dp vertical margin). */
@Composable
fun LibraryTopIconItem(
    icon: LibraryIcon,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Box(
        modifier.height(72.dp).clickable { onClick() },
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 9.dp, vertical = 12.dp)
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WmImage(
                resId = icon.drawableRes,
                contentDescription = null,
                modifier = Modifier.padding(start = 4.dp).size(32.dp),
            )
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
}
