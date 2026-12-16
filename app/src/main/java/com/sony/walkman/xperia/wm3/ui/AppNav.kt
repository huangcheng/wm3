package com.sony.walkman.xperia.wm3.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import kotlinx.coroutines.launch
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction
import com.sony.walkman.xperia.wm3.core.playback.PlayerController
import com.sony.walkman.xperia.wm3.feature.library.*
import com.sony.walkman.xperia.wm3.feature.player.PlayerScreen
import com.sony.walkman.xperia.wm3.feature.search.KeywordSearchScreen
import com.sony.walkman.xperia.wm3.feature.settings.IconSettingScreen
import com.sony.walkman.xperia.wm3.feature.settings.SettingsScreen

@Composable
fun AppNav(
    prefs: AppPreferences,
    repo: ContentsRepository,
    controller: PlayerController,
) {
    val nav = rememberNavController()
    Box(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.navigationBars),
    ) {
    NavHost(navController = nav, startDestination = "library") {
        composable("library") {
            var updating by remember { mutableStateOf(false) }
            val topScope = rememberCoroutineScope()
            val ctx = androidx.compose.ui.platform.LocalContext.current
            LibraryTopScreen(
                prefs = prefs,
                controller = controller,
                onOpenAction = { action -> nav.navigate("browse/${action.name}") },
                onSearch = { nav.navigate("search") },
                onSettings = { nav.navigate("settings") },
                onCustomizeIcons = { nav.navigate("icon_settings") },
                onHelp = { nav.navigate("help") },
                onOpenPlayer = { nav.navigate("player") },
                onUpdateDatabase = {
                    if (!updating) {
                        updating = true
                        topScope.launch {
                            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                com.sony.walkman.xperia.wm3.core.data.scanner.MediaScanner(ctx.applicationContext, com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase.get(ctx.applicationContext)).scan()
                            }
                            updating = false
                        }
                    }
                },
                updating = updating,
            )
        }
        composable(
            "browse/{action}",
            arguments = listOf(navArgument("action") { type = NavType.StringType }),
        ) { entry ->
            val action = LibraryAction.valueOf(entry.arguments?.getString("action") ?: "ALL_TRACK")
            if (action == LibraryAction.QUALITY) {
                com.sony.walkman.xperia.wm3.feature.library.QualityScreen(
                    repo = repo,
                    controller = controller,
                    onBack = { nav.popBackStack() },
                    onOpenPlayer = { nav.navigate("player") },
                    onTrackClick = { _, _ -> },
                )
            } else BrowseScreen(
                action = action,
                repo = repo,
                controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
                onTrackClick = { _, _ -> },
                onOpenAlbum = { album -> nav.navigate("album/${album.id}") },
                onOpenArtist = { artist -> nav.navigate("artist/${artist.id}") },
                onOpenGenre = { genre -> nav.navigate("genre/${genre.id}/${genre.name.orEmpty()}") },
                onOpenComposer = { comp -> nav.navigate("composer/${comp.id}/${comp.name.orEmpty()}") },
                onOpenYear = { year -> nav.navigate("year/$year") },
                onOpenPlaylist = { playlist -> nav.navigate("playlist/${playlist.id}") },
                onOpenSearch = { nav.navigate("search") },
                onOpenSettings = { nav.navigate("settings") },
                onOpenCueSheet = { sheet -> nav.navigate("cuesheet/${sheet.id}") },
            )
        }
        composable("album/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            AlbumTracksScreen(
                albumId = entry.arguments?.getLong("id") ?: 0L,
                repo = repo, controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
                onTrackClick = { _, _ -> },
            )
        }
        composable("artist/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            ArtistTracksScreen(
                artistId = entry.arguments?.getLong("id") ?: 0L,
                repo = repo, controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
                onTrackClick = { _, _ -> },
            )
        }
        composable(
            "genre/{id}/{name}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }, navArgument("name") { type = NavType.StringType }),
        ) { entry ->
            GenreTracksScreen(
                genreId = entry.arguments?.getLong("id") ?: 0L,
                title = entry.arguments?.getString("name").orEmpty(),
                repo = repo, controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
                onTrackClick = { _, _ -> },
            )
        }
        composable(
            "composer/{id}/{name}",
            arguments = listOf(navArgument("id") { type = NavType.LongType }, navArgument("name") { type = NavType.StringType }),
        ) { entry ->
            ComposerTracksScreen(
                composerId = entry.arguments?.getLong("id") ?: 0L,
                title = entry.arguments?.getString("name").orEmpty(),
                repo = repo, controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
                onTrackClick = { _, _ -> },
            )
        }
        composable("year/{year}", arguments = listOf(navArgument("year") { type = NavType.IntType })) { entry ->
            YearTracksScreen(
                year = entry.arguments?.getInt("year") ?: 0,
                repo = repo, controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
                onTrackClick = { _, _ -> },
            )
        }
        composable("playlist/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            PlaylistTracksScreen(
                playlistId = entry.arguments?.getLong("id") ?: 0L,
                repo = repo, controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
                onTrackClick = { _, _ -> },
            )
        }
        composable("player") {
            PlayerScreen(
                controller = controller,
                prefs = prefs,
                onBack = { nav.popBackStack() },
                onOpenSettings = { nav.navigate("settings") },
                onOpenQueue = { nav.navigate("queue") },
                onOpenMetaSearch = { nav.navigate("meta_search") },
            )
        }
        composable("settings") {
            SettingsScreen(
                prefs = prefs,
                repo = repo,
                controller = controller,
                onBack = { nav.popBackStack() },
                onCustomizeIcons = { nav.navigate("icon_settings") },
                onOpenPlayer = { nav.navigate("player") },
                onOpenEffects = { nav.navigate("effects") },
            )
        }
        composable("icon_settings") {
            IconSettingScreen(prefs = prefs, onBack = { nav.popBackStack() })
        }
        composable("search") {
            KeywordSearchScreen(
                repo = repo,
                prefs = prefs,
                controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
            )
        }
        composable("help") {
            HelpScreen(onBack = { nav.popBackStack() })
        }
        composable("cuesheet/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { entry ->
            CueSheetTracksScreen(
                cueSheetId = entry.arguments?.getLong("id") ?: 0L,
                repo = repo, controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
            )
        }
        composable("queue") {
            com.sony.walkman.xperia.wm3.feature.queue.PlayQueueScreen(
                controller = controller,
                repo = repo,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
            )
        }
        composable("meta_search") {
            com.sony.walkman.xperia.wm3.feature.search.MetaSearchScreen(
                track = controller.state.value.track,
                repo = repo,
                controller = controller,
                onBack = { nav.popBackStack() },
                onOpenPlayer = { nav.navigate("player") },
            )
        }
        composable("effects") {
            com.sony.walkman.xperia.wm3.feature.effects.EffectsScreen(onBack = { nav.popBackStack() })
        }
    }
    }
}


@Composable
private fun HelpScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().background(Color.Black)) {
        WmTopAppBar(title = "Operation guide", onBack = onBack)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Operation guide", color = Color(0xFF99FFFFFF))
        }
    }
}
