package com.sony.walkman.xperia.wm3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.sony.walkman.xperia.wm3.R
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.feature.effects.EffectsScreen
import com.sony.walkman.xperia.wm3.feature.library.LibraryTopScreen
import com.sony.walkman.xperia.wm3.feature.player.PlayerScreen
import com.sony.walkman.xperia.wm3.feature.queue.PlayQueueScreen
import com.sony.walkman.xperia.wm3.feature.library.FavoritesContainer
import kotlinx.coroutines.launch

/**
 * Cruciform navigation, ported from the original ScreenTransitionController.initializeCruciformLayerScreenInfo:
 *  vertical group   : [LIBRARY_TOP, PLAYBACK_SCREEN_CONTAINER, SOUND_EFFECT_CONTAINER]
 *  horizontal group : [TRACK_SEQUENCE (Play queue), PLAYBACK_SCREEN_CONTAINER, SIDE_TABLE (Favorites)]
 * Swiping follows the finger (pager) exactly like the original ViewPager-based cruciform.
 */
@Composable
fun CruciformNav(
    prefs: AppPreferences,
    repo: ContentsRepository,
    controller: PlayerController,
    onOpenBrowse: (com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenIconSettings: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMetaSearch: () -> Unit,
    onScan: () -> Unit,
    scanning: Boolean,
) {
    val vState = rememberPagerState(initialPage = 0) { 3 }
    val hState = rememberPagerState(initialPage = 1) { 3 }
    val scope = rememberCoroutineScope()

    // Vertical: 0 Library top, 1 Playback (hosts the horizontal pager), 2 Sound adjustment
    VerticalPager(
        state = vState,
        modifier = Modifier.fillMaxSize().background(Color.Black),
        userScrollEnabled = true,
    ) { page ->
        when (page) {
            0 -> LibraryTopScreen(
                prefs = prefs,
                controller = controller,
                onOpenAction = onOpenBrowse,
                onSearch = onOpenSearch,
                onSettings = onOpenSettings,
                onCustomizeIcons = onOpenIconSettings,
                onHelp = { },
                onOpenPlayer = { scope.launch { vState.animateScrollToPage(1) } },
                onUpdateDatabase = onScan,
                updating = scanning,
            )
            1 -> HorizontalPager(
                state = hState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = true,
            ) { hPage ->
                when (hPage) {
                    0 -> PlayQueueScreen(
                        controller = controller,
                        repo = repo,
                        onBack = { scope.launch { hState.animateScrollToPage(1) } },
                        onOpenPlayer = { scope.launch { hState.animateScrollToPage(1) } },
                    )
                    1 -> PlayerScreen(
                        controller = controller,
                        prefs = prefs,
                        onBack = { scope.launch { vState.animateScrollToPage(0) } },
                        onOpenSettings = { scope.launch { vState.animateScrollToPage(2) } },
                        onOpenQueue = { scope.launch { hState.animateScrollToPage(0) } },
                        onOpenMetaSearch = onOpenMetaSearch,
                    )
                    else -> FavoritesContainerScreen(
                        repo = repo,
                        controller = controller,
                        onOpenPlayer = { scope.launch { hState.animateScrollToPage(1) } },
                        onOpenBrowse = onOpenBrowse,
                    )
                }
            }
            else -> EffectsScreen(onBack = { scope.launch { vState.animateScrollToPage(1) } })
        }
    }
}

@Composable
private fun FavoritesContainerScreen(
    repo: ContentsRepository,
    controller: PlayerController,
    onOpenPlayer: () -> Unit,
    onOpenBrowse: (com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction) -> Unit,
) {
    // Side table (Favorites) with original header: title "★ Favorites" + action area (volume, playback, library)
    Column(Modifier.fillMaxSize().background(Color.Black).windowInsetsPadding(WindowInsets.statusBars).padding(top = 24.dp)) {
        com.sony.walkman.xperia.wm3.feature.library.WmTopAppBar(
            title = stringResource(R.string.ID520022),
            showPlaybackTransition = true,
            onPlaybackTransition = onOpenPlayer,
            showLibraryTransition = true,
            onLibraryTransition = { onOpenBrowse(com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction.FAVORITE) },
        )
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x99FFFFFF)))
        Box(Modifier.weight(1f)) {
            FavoritesContainer(
                repo = repo,
                controller = controller,
                onTrackClick = { _, _ -> onOpenPlayer() },
                onOpenAlbum = { },
                onOpenPlaylist = { },
            )
        }
        com.sony.walkman.xperia.wm3.feature.library.MiniPlayer(controller = controller, onOpenPlayer = onOpenPlayer)
    }
}
