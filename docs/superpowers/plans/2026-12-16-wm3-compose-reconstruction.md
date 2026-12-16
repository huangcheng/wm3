# W. Music 4 Xperia Compose Reconstruction — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Rebuild the Sony `W. Music 4 Xperia` APK (`com.sony.walkman.xperia.wm3`, v4.0.0) as a modern Kotlin + Jetpack Compose Android app that preserves its resources, features and UI behavior, with Sony-hardware-only features capability-gated.

**Architecture:** Single Gradle `app` module with packages `core.*` (data, playback, audio, ui) and `feature.*` (library, player, settings, widget). Room/SQLite schema modeled on the original `localplayer.db`; Media3 playback service replacing `PlaybackService`; Compose UI reproducing the original screens using the original drawables/strings/dimens/colors copied verbatim.

**Tech Stack:** AGP 9.5.3, Kotlin 2.4.21, Compose BOM 2026.12.00, Material3, Navigation-Compose, Lifecycle ViewModel, Coroutines, Room, Media3 (ExoPlayer + MediaSession), Palette, kotlinx.serialization.

**Spec:** `docs/superpowers/specs/2026-12-16-wm3-compose-reconstruction-design.md`

## Global Constraints

- `applicationId` (release) = `com.sony.walkman.xperia.wm3`; debug build uses suffix `.dev` so it can install beside the original APK for side-by-side comparison.
- `namespace` = `com.sony.walkman.xperia.wm3`; `minSdk = 30`, `compileSdk = 36`, `targetSdk = 36`.
- Copy from the APK verbatim: all `res/drawable*`, `res/mipmap*`, `res/values*/strings.xml`, `colors.xml`, `dimens.xml`, `arrays.xml`, `bools.xml`, `integers.xml`, `res/anim*`, `res/interpolator*`, `res/menu*`, `res/xml/player_app_widget_*.xml`, `assets/*`. Layout XMLs are a visual spec only (translated to Compose), except widget layouts which may be copied.
- Never modify copied resource values to "fix" a screen; adjust Compose layout instead.
- All UI text goes through string resources so all 80+ original locales work.
- Sony-only features (IzmAudioManager, IzmProperties, DSEE AI, DSD Remastering, ClearAudio+, DC Phase Linearizer, Vinyl Processor, Dynamic Normalizer if HAL-only, DAC mode, volume panel, USB DAC output) must be hidden or disabled on stock Android with no crash; map to `android.media.audiofx` only where faithful.
- Reference decompile is reproducible via `scripts/extract_reference.sh` (uses `apktool d` + `jadx`); do not commit extracted reference trees.
- Verification is real: build, install on emulator (`Pixel_10_API_37` or `Octop_E2E_API37`) via `adb`, drive the real UI, capture screenshots. No synthetic unit tests (project rule).
- English-only engineering artifacts (code, comments, docs, commit messages).

## Review Focus

- Media files with no tags (missing title/artist/album): must not crash the scanner or show null; use display filename and "Unknown" string `ID500008`.
- Non-ASCII / CJK / accented metadata: search and sort must match original normalized keys (pinyin/kana conversion via copied `assets/pinyinconv` + `TextNormalizer`).
- Unsupported Sony hardware paths: starting app, opening Settings, opening sound-effect screens on stock Android must never throw `NoSuchMethodError`/`ClassNotFoundException`/`SecurityException`.
- Missing permission / no music on device: Init permission flow and empty library states must be reachable and non-crashing.
- Process death / playback service restart: queue, current track and position restore from persisted `play_queue`/preferences.

---

### Task 1: Project scaffold, reproducible reference extraction, build on emulator

**Files:**
- Create: `scripts/extract_reference.sh`
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/java/com/sony/walkman/xperia/wm3/MainActivity.kt`, `app/src/main/res/values/themes.xml` (minimal placeholder)
- Create: `.gitignore` (exclude `build/`, `.gradle/`, `reference/`, `local.properties`)

**Interfaces:**
- `scripts/extract_reference.sh <apk>` produces `reference/decoded` (apktool) and `reference/sources` (jadx), exiting non-zero on failure.
- Debug app installs and launches a placeholder Compose screen.

- [ ] **Step 1:** Write `scripts/extract_reference.sh`:
  `cp "$APK" reference/apk.zip && apktool d -f -s reference/apk.zip -o reference/decoded && jadx -d reference/sources --show-bad-code -q reference/apk.zip`.
- [ ] **Step 2:** Run script against `/Users/huangcheng/Downloads/wm1am3 1zm3本地音乐播放器.apk.1`, confirm both trees exist.
- [ ] **Step 3:** Write Gradle scaffold pinning versions from `libs.versions.toml` (AGP 9.5.3, Kotlin 2.4.21, Compose BOM 2026.12.00, Media3, Room, Palette, Navigation, Lifecycle), release `applicationId = "com.sony.walkman.xperia.wm3"`, debug `applicationIdSuffix = ".dev"`, `compileSdk 36`, `minSdk 30`, `targetSdk 36`, Compose enabled with Kotlin compose plugin. Include `appcompat` + `material` XML deps so copied styles/widgets resolve.
- [ ] **Step 4:** Placeholder `MainActivity` showing `"W. Music 4 Xperia"` text.
- [ ] **Step 5:** Verify: `./gradlew :app:assembleDebug`, then start AVD `Pixel_10_API_37`, `adb install -r app/build/outputs/apk/debug/app-debug.apk`, `adb shell am start -n com.sony.walkman.xperia.wm3.dev/com.sony.walkman.xperia.wm3.MainActivity`, screenshot via `adb exec-out screencap -p > /tmp/t1.png` shows the placeholder.
- [ ] **Step 6:** Commit (`git init` if needed): `git add ... && git commit -m "Scaffold Compose project and reference extraction script"`.

---

### Task 2: Copy original resources verbatim

**Files:**
- Copy into `app/src/main/res/`: `drawable*`, `mipmap*`, `anim*`, `animator*`, `interpolator*`, `menu*`, `color*`, `xml/player_app_widget_small_info.xml`, `xml/player_app_widget_large_info.xml`, `layout*/player_app_widget_small.xml`, `layout*/player_app_widget_large.xml`, and all `values*/` files (`strings.xml` all locales, `colors.xml`, `dimens.xml`, `arrays.xml`, `bools.xml`, `integers.xml`, `styles.xml`).
- Copy into `app/src/main/assets/`: `dsx_param_file.bin`, `jskncnvmb/`, `pinyinconv/`, `pinyinyomi/`, `silence.mp3`.
- Modify: `app/build.gradle.kts` (`androidResources { generateLocaleConfig = true }` if needed), Manifest (`android:supportsRtl="true"`, `android:allowBackup="false"`, label `W. Music 4 Xperia`, launcher icon from copied mipmaps).

**Interfaces:**
- `R.string.ID500000` == `"OK"`, `R.color.B0` == `#000000`, `R.dimen.text_size_M` == `16sp`, `R.drawable.btn_music_library_filter_all_songs_normal` exist and compile.
- `R.array.*`, `R.style.WmThemeBlack` resolve; widgets' layouts compile.

- [ ] **Step 1:** Copy directories with `cp -R` from `reference/decoded/res/*` (excluding `layout*` except widget layouts and any layout referencing `com.sony.*` custom views; exclude `values*/` files not listed above).
- [ ] **Step 2:** Copy assets to `app/src/main/assets/`. If aapt2 fails on any copied XML drawable due to missing attrs, add the `appcompat`/`material` dependency that supplies it (do not edit the drawable).
- [ ] **Step 3:** Set app label/icon in manifest from `@string/...`/`@mipmap/ic_launcher`.
- [ ] **Step 4:** Verify: `./gradlew :app:assembleDebug` succeeds; `adb shell aapt2 dump resources` or unit-check `R.string.ID500000` used in placeholder shows "OK". Install and confirm launcher label `W. Music 4 Xperia`.
- [ ] **Step 5:** Commit: `git add app/src/main/res app/src/main/assets && git commit -m "Import original resources and assets verbatim"`.

---

### Task 3: Preferences and app settings layer

**Files:**
- Create: `app/src/main/java/com/sony/walkman/xperia/wm3/core/data/prefs/AppPreferences.kt`
- Create: `.../core/data/prefs/LibraryIcon.kt`

**Interfaces:**
- `enum class LibraryIcon(titleRes: Int, drawableRes: Int, smallDrawableRes: Int, action: LibraryAction, defaultOrder: Int, isColorControl: Boolean)` with all 13 original entries: ALL_TRACK (ID520004, btn_music_library_filter_all_songs_normal/small), ALBUM (ID500025), ARTIST (ID500023), STORAGE_TOP (ID520006), FAVORITE (ID520048), PLAYLIST (ID520009), RECENT_TRANSPORT (ID520005), HIGH_RES (ID500056), GENRE (ID500026), USB_DAC (ID510047), RELEASE_YEAR (ID500027), COMPOSER (ID500028), CUE_SHEET (ID520007) with original order values 0..12.
- `class AppPreferences(context)` exposes `iconOrder: Flow<List<LibraryIcon>>`, `setIconOrder(...)`, `isIconEnabled(icon): Boolean`, `setIconEnabled(icon, Boolean)`, `cassetteMode: Boolean`, `displayOffMode`, `libraryTopHelpShown`, `musicPlayerHelpShown`, `keywordSearchHistory: List<String>`, `sideTableTabIndex`, `keywordSearchTabIndex`. Uses `SharedPreferences` keys matching original `KEY_*` strings where known.

- [ ] **Step 1:** Implement `LibraryIcon` with values read from `reference/sources/.../util/LibraryTopIconType.java` (seen above).
- [ ] **Step 2:** Implement `AppPreferences` with StateFlow-backed prefs and defaults matching original order/`isColorControl` (`HIGH_RES` default false, others true).
- [ ] **Step 3:** Verify on device via temporary debug log/UI in placeholder: toggle an icon, kill process (`adb shell am force-stop`), relaunch, value persists.
- [ ] **Step 4:** Commit: `git commit -m "Add preferences and library icon settings"`.

---

### Task 4: Database schema and DAOs (Room)

**Files:**
- Create: `.../core/data/db/Entities.kt` (`TrackEntity`, `AlbumEntity`, `ArtistEntity`, `ComposerEntity`, `GenreEntity`, `PlaylistEntity`, `PlaylistMapEntity`, `FavoriteAlbumEntity`, `FavoritePlaylistEntity`, `CueSheetEntity`, `FolderEntity`, `PlayQueueEntity`)
- Create: `.../core/data/db/Daos.kt`, `.../core/data/db/MediaDatabase.kt`
- Create: `.../core/data/db/MediaDbHelper.kt` (context builder for DB file `localplayer.db`)

**Interfaces:**
- Entities mirror original columns from `PlayerMediaDbHelper` (seen): `objects` → `TrackEntity(id, storageUuid, data, size, format, parent, dateAdded, dateModified, mimeType, title, titleKey, titleIndex, normalizedTitle, normalizedTitleKana, displayName, artistId, albumId, isCompilation, track, totalTracks, disc, year, albumArtistId, duration, dateLastPlayed, playlistName..., mediaType, codec, channel, samplingRate, bitsPerSample, bitrate, genreId, composerId, isVideo, containCoverArtHash, startTime, scanDate)`; `albums`, `artists`, `composers`, `genres`, `playlists_map`, `favorite_albums`, `favorite_playlists`, `cue_sheets`, `folder_tree`, `play_queue`.
- DAO methods: `observeTracks(): Flow<List<TrackEntity>>`, `observeAlbums(): Flow<List<AlbumEntity>>`, `observeArtists()`, `observeComposers()`, `observeGenres()`, `observePlaylists()`, `observeFavorites()`, `observeTracksByAlbum(albumId)`, `observeTracksByArtist(artistId)`, `searchTracks(query: String)`, `searchTracksByName(query)`, `setFavorite(trackId, Boolean)`, `deletePlaylist(id)`, etc.

- [ ] **Step 1:** Create entity/DAO/DB classes; use `@Database(version = 1)`. Use `TrackEntity` indices on `title`, `albumId`, `artistId`, `data`.
- [ ] **Step 2:** Verify schema compiles (`./gradlew :app:kspDebugKotlin` or assemble) and DB opens on device without crash via debug insert/read log.
- [ ] **Step 3:** Commit: `git commit -m "Add Room media database schema and DAOs"`.

---

### Task 5: Media scanner, metadata extraction, normalization, and search

**Files:**
- Create: `.../core/data/scanner/MediaScanner.kt`
- Create: `.../core/data/normalizer/TextNormalizer.kt` (port of original), `.../core/data/normalizer/PinyinConverter.kt` (uses assets `pinyinconv`/`jskncnvmb`/`pinyinyomi`)
- Create: `.../core/data/scanner/CueSheetParser.kt` (port of original `CueSheetParser`)

**Interfaces:**
- `class MediaScanner(context, db)` with `suspend fun scan(): ScanResult(tracks: Int, albums: Int, artists: Int)`; queries `MediaStore.Audio.Media.EXTERNAL_CONTENT_URI`, reads `MediaMetadataRetriever` (title/artist/album/duration/bitrate/samplerate/codec/embedded cover art), maps to entities, preserves existing favorites/playlists by path, handles untagged files (title falls back to display filename, string `ID500008` for Unknown artist/album).
- `TextNormalizer.normalize(input: String): String` returns uppercase ASCII-folded string (same behavior as original `TextNormalizer` seen); `kanaKey(input)` for Japanese; `PinyinConverter` reads assets and falls back to identity when no Han chars.
- `CueSheetParser.parse(file: File): List<CueTrack>` for `.cue` albums.

- [ ] **Step 1:** Port `TextNormalizer` maps from reference (`TODO` verify full map from file). Implement `PinyinConverter` reading the copied dictionaries; if binary format too complex to port quickly, fall back to `TextNormalizer` output for non-Han and document limitation.
- [ ] **Step 2:** Implement `MediaScanner` with MediaStore query (on API 33+ uses `READ_MEDIA_AUDIO`; permission request handled in Task 9), folder/album/artist/composer/genre rows upserted, `dateAdded` from MediaStore, `scanDate` = now.
- [ ] **Step 3:** Implement `CueSheetParser` port and wire cue files into cue_sheets/cue_sheet_tracks.
- [ ] **Step 4:** Verify: push 3–5 sample audio files (with tags, without tags, CJK tags, JPEG cover art) to emulator `adb push`, trigger scan via temporary debug UI, check `adb shell run-as ... sqlite3 databases/localplayer.db 'select _data,title,artist from objects'` (or instrumentation log) rows correct; untagged file has display filename and no crash.
- [ ] **Step 5:** Commit: `git commit -m "Add media scanner, normalization and cue sheet parser"`.

---

### Task 6: Search, content model and browse queries

**Files:**
- Create: `.../core/data/ContentsRepository.kt`
- Create: `.../core/data/model/BrowseModels.kt`

**Interfaces:**
- `enum class BrowseAction { ALL_TRACK, ALBUM, ARTIST, STORAGE_TOP, FAVORITE, PLAYLIST, RECENT_TRANSPORT, QUALITY, GENRE, USB_DAC, RELEASE_YEAR, COMPOSER, CUE_SHEET }`
- `data class BrowseRow(id, title, subtitle, artworkPath?, itemType)`; `class ContentsRepository(db, prefs)` exposes flows: `allTracks()`, `albums()`, `albumTracks(albumId)`, `artists()`, `artistAlbums(artistId)`, `artistTracks(artistId)`, `genres()`, `genreTracks(genreId)`, `composers()`, `years()`, `folders(parentId)`, `playlists()`, `playlistTracks(id)`, `favorites()`, `recentlyAdded()`, `qualityTracks(qualityFilter)`, `cueSheets()`, `search(keyword: String)`.
- `supportsUsbDac(): Boolean` always `false` on stock Android (capability gate).

- [ ] **Step 1:** Implement repository queries backed by DAOs with `normalizedTitle`/`displayNameKey` keyword matching (contains, case-insensitive) and category sorting (album order, track disc/track).
- [ ] **Step 2:** Verify: with sample library loaded, query each flow via debug screen/log and check counts match inserted tracks; keyword search finds subset; empty library returns empty lists without crash.
- [ ] **Step 3:** Commit: `git commit -m "Add contents repository and browse queries"`.

---

### Task 7: Playback service and player controller (Media3)

**Files:**
- Create: `.../core/playback/PlaybackService.kt` (Media3 `MediaSessionService`)
- Create: `.../core/playback/PlayerController.kt`
- Create: `.../core/playback/QueueStore.kt` (persists `play_queue`, `play_queue_original_order`, `play_queue_play_order`)
- Create: `.../core/playback/MediaButtonReceiver.kt`; modify Manifest to declare service (foregroundServiceType `mediaPlayback`), receiver, permissions `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK`, `POST_NOTIFICATIONS`.

**Interfaces:**
- `PlayerController` exposes `StateFlow<PlayerUiState>` with `track: TrackEntity?`, `isPlaying: Boolean`, `positionMs: Long`, `durationMs: Long`, `shuffleMode: ShuffleMode (OFF/ON)`, `repeatMode: RepeatMode (OFF/ALL/ONE)`, `playbackRange: PlaybackRange (ALL/RANGE)`, `queue: List<TrackEntity>`, `isDacMode` (always false), `inputFormat: InputFormatInfo?` (codec/sampleRate/bits/bitrate).
- Methods: `play(tracks, startIndex)`, `playAll(shuffle: Boolean = false)`, `togglePlayPause()`, `next()`, `previous()`, `seekTo(ms: Long)`, `setShuffle(Boolean)`, `setRepeat(RepeatMode)`, `toggleFavorite()`, `restoreState()`.
- Queue persistence round-trips across process kill; `MediaSession` exposes metadata, playback state, actions (play/pause/next/prev/seek/shuffle/repeat).

- [ ] **Step 1:** Implement `PlaybackService` with `ExoPlayer`, `MediaSession`, audio focus, noisy handling, notification via Media3 `DefaultMediaNotificationProvider`.
- [ ] **Step 2:** Implement `PlayerController` bridging ExoPlayer to `StateFlow`s and persisting queue/current index/modes in DB/prefs; implement shuffle/repeat mapping to `Player` constants; `QueueStore` saves on change and restores on start.
- [ ] **Step 3:** Implement `MediaButtonReceiver` forwarding to `PlayerController`; register manifest entries.
- [ ] **Step 4:** Verify on emulator: push audio files, scan, call play via debug UI; confirm audio output (`adb shell dumpsys media_session` shows active session, `adb shell dumpsys audio` shows player), notification appears with controls, headset play/pause works (`adb shell input keyevent KEYCODE_MEDIA_PLAY_PAUSE`), queue restores after `am force-stop` + relaunch.
- [ ] **Step 5:** Commit: `git commit -m "Add Media3 playback service and player controller"`.

---

### Task 8: Lyrics, cover art, palette, and format info

**Files:**
- Create: `.../core/playback/lyrics/LyricParser.kt`, `.../core/playback/lyrics/LyricsProvider.kt`
- Create: `.../core/ui/art/CoverArtLoader.kt`, `.../core/ui/art/PaletteColorPicker.kt`
- Create: `.../core/playback/FormatInfo.kt`

**Interfaces:**
- `sealed class LyricContent { NoLyric; Invalid; Async(lines: List<String>); Sync(lines: List<LyricLine(timeMs, text)>) }`
- `LyricsProvider.load(context, track: TrackEntity): LyricContent` — checks embedded lyrics via `MediaMetadataRetriever` (`METADATA_KEY_LYRICS`) and sidecar `.lrc`/`.txt` file next to the audio path; parses `[mm:ss.xx]` timestamps for sync.
- `CoverArtLoader.load(track): Bitmap?` — embedded art, else folder jacket (`folder.jpg`/`cover.jpg`), else default `ic_audio_play_substitute_jacket_*` drawables.
- `PaletteColorPicker.pick(bitmap): Int` — port of original `PaletteGenerator` (valid swatch population threshold 5%, targets order LIGHT_VIBRANT, VIBRANT, LIGHT_MUTED, MUTED, DARK_VIBRANT, DARK_MUTED, fallback window background).
- `FormatInfo.from(track): InputFormatInfo(codec, sampleRate, bitsPerSample, bitrate)` and `isHiRes`.

- [ ] **Step 1:** Implement `LyricParser` supporting LRC `[mm:ss.xx]`/`[mm:ss]`, multiple timestamps per line, metadata tags ignored; async plain-text lyrics as line list; error states for unreadable files.
- [ ] **Step 2:** Implement `LyricsProvider`, `CoverArtLoader`, `PaletteColorPicker`, `FormatInfo` per interfaces.
- [ ] **Step 3:** Verify on emulator: add a track with embedded LRC and an `.lrc` sidecar and cover art; open debug screen showing parsed sync line at position, palette color changes on track change; track without lyrics shows `ID500506`/`ID500507` state without crash.
- [ ] **Step 4:** Commit: `git commit -m "Add lyrics parsing, cover art and palette extraction"`.

---

### Task 9: App shell — startup, permissions, navigation, mini player

**Files:**
- Create: `app/src/main/java/com/sony/walkman/xperia/wm3/ui/MainActivity.kt`, `.../ui/AppRoot.kt`, `.../ui/navigation/AppNav.kt`
- Create: `.../ui/theme/Theme.kt`, `.../ui/theme/Colors.kt`, `.../ui/theme/Dimens.kt` (mirror copied `colors.xml`/`dimens.xml`/`WmThemeBlack`)
- Create: `.../feature/startup/StartupScreen.kt`, `.../feature/library/MiniPlayer.kt`
- Modify: Manifest (activities renamed/final, remove placeholder), `res/values/themes.xml`.

**Interfaces:**
- `MainActivity` (Compose, portrait, `singleTask`) hosts `AppRoot` which observes startup state: permission gate (notifications on 33+, `READ_MEDIA_AUDIO`, optional all-files access flow matching original `InitActivity` `MANAGE_APP_ALL_FILES_ACCESS_PERMISSION` intent with fallback `MANAGE_ALL_FILES_ACCESS_PERMISSION`) → startup animation screen (reuse `StartUpAnimation` concept; drawables `start_up_*`) → `AppNav` with routes `libraryTop`, `browse/{action}/{id}`, `player`, `settings`, `soundEffects` etc., and a persistent `MiniPlayer` visible on library screens (`library_top` bottom 64dp, progress bar 2dp, play/pause drawable `btn_audio_miniplayer_play_pause_normal_01`, cyclic track info).
- Theme maps `WmThemeBlack`: `windowBackground = B0 (#000000)`, `textColorPrimary = C1 (#FFFFFF)`, secondary `C2 (#99FFFFFF)`, disabled `C3 (#61FFFFFF)`, `colorBackgroundFloating = B1 (#282828)`, `textColorPrimaryInverse = C5`.

- [ ] **Step 1:** Implement theme/colors/dimens wrappers reading copied resources so values stay verbatim.
- [ ] **Step 2:** Implement `MainActivity` + startup flow: first launch asks permissions, then startup animation (600ms fade/scale), then `AppNav`; handle denial gracefully with permission explanation and a settings shortcut.
- [ ] **Step 3:** Implement `MiniPlayer` (height 64dp, bottom anchored, progress bar, title/artist marquee, cover, play/pause, tap opens player) bound to `PlayerController`; hidden on player/settings per original behavior.
- [ ] **Step 4:** Verify en emulator: clean install `adb install`, launch via launcher icon, grant permissions, see startup animation then library top; deny permission and confirm no crash; mini player shows current track after playback starts; screenshot per state.
- [ ] **Step 5:** Commit: `git commit -m "Add Compose app shell, startup flow and mini player"`.

---

### Task 10: Library top icon grid and icon setting screen

**Files:**
- Create: `.../feature/library/LibraryTopScreen.kt`, `.../feature/library/LibraryTopIcons.kt`, `.../feature/settings/IconSettingScreen.kt`
- Reuse: `R.drawable.btn_music_library_filter_*`, `library_top.xml` dimensions (header 88dp, title 56dp, search box 32dp at 16dp margins, pager 2 columns × 5 rows, icon scale 1.0/1.2, page indicator alpha 1.0/0.38, animation 600ms/300ms/200ms).

**Interfaces:**
- `LibraryTopScreen(onOpen: (LibraryAction) -> Unit, onSearch: () -> Unit, onSettings: () -> Unit, onCustomize: () -> Unit)` renders header title `ID520008` ("Library"), search box text `ID560000` with `btn_music_library_filter_keyword_search_normal`, paged grid (page size 10, 2×5) of enabled `LibraryIcon`s ordered by `AppPreferences.iconOrder`, 3-dot menu (settings, customize icons, help), page indicator `page_indicator_normal`.
- `IconSettingScreen` lists all 13 icons with checkboxes; must keep at least one checked; unchecking last shows `OkDialogFragment` `MID0017` equivalent (string from `strings.xml`), persists via prefs; back returns to library top.

- [ ] **Step 1:** Implement `LibraryTopScreen` matching layout dimensions/drawables; tap icon navigates to `Browse(action)`; USB_DAC icon hidden when `supportsUsbDac() == false`.
- [ ] **Step 2:** Implement `IconSettingScreen`; verify reorder (if original supports drag reorder, implement move up/down or drag as in `IconSettingListAdapter`; confirm from reference).
- [ ] **Step 3:** Verify on emulator: icon grid shows 10 per page, swipe/next page, toggle icons off → disappear after returning, last-icon guard shows dialog, order persists after restart. Compare screenshot with original APK on same AVD.
- [ ] **Step 4:** Commit: `git commit -m "Add library top grid and icon customization screen"`.

---

### Task 11: Browse lists for all library categories

**Files:**
- Create: `.../feature/library/BrowseScreen.kt`, `.../feature/library/BrowseRows.kt`, `.../feature/library/BrowseViewModel.kt`
- Reuse row dimensions from `track_row.xml` (height 64dp, left margin 16dp, title `text_size_M`, subtitle `text_size_S` secondary, right context button 56dp/48dp with `btn_launch_context_normal`), `album_row.xml`, `artist_row.xml`, `folder_row.xml`, `playlist_row.xml`, `favorite_*_row.xml`, `quality_top_row.xml`, `generic` `general_top_row.xml`.

**Interfaces:**
- `BrowseScreen(action: BrowseAction, parentId: Long?, onBack, onTrackClick(queue: List<Long>, index: Int), onNavigate)` renders:
  - 标题 `action.titleRes`; action bar icon buttons per original (search, sort/context).
  - `ALL_TRACK`: tracks sorted by title (original default sort/order per `QueryOrder`); row shows title + artist, duration right.
  - `ALBUM`: album rows with cover art (56dp?), tap → album tracks; `ARTIST`: artist rows → albums/tracks; `COMPOSER`, `GENRE`, `RELEASE_YEAR`: grouped lists; `STORAGE_TOP`: folder tree from `folder_tree` with storage/folder rows, `FOLDER` view; `PLAYLIST`: playlist list + create playlist action; `FAVORITE`: favorites top (album/playlist/track tabs per `favorite_top_row`); `RECENT_TRANSPORT`: recently added albums/tracks by `dateAdded`; `QUALITY`: hi-res/res/compressed filter (`quality_top_row`); `CUE_SHEET`: cue sheet albums; `USB_DAC`: hidden.
  - Context menu (long press/context button): play, play next/add to queue (if original), add to playlist, delete from playlist/favorites, show detailed info, delete file (confirm dialog).
  - Edit mode for playlists/track sequence per original `editing_title` (`ID520033`) and complete button (`ID500017`).

- [ ] **Step 1:** Build shared `BrowseList` scaffold with title bar 56dp, separator 1dp, edit mode, list `LazyColumn`; implement row composables using copied drawables/dimens.
- [ ] **Step 2:** Implement each category data binding from `ContentsRepository` flows; sort orders per original queries (`QueryOrder`).
- [ ] **Step 3:** Implement tap-to-play (sets queue to current category list and starts at index), context action sheet/dialog, album/artist drill-down navigation.
- [ ] **Step 4:** Verify on emulator with sample library: every category renders correct counts and rows, drill-downs work, playing from any list updates mini player, empty-state screens show (copied empty layout concepts — check `fragment_contents_browse_list.xml` / empty strings), no crash across all 13 entries. Compare key screens against original APK screenshots.
- [ ] **Step 5:** Commit: `git commit -m "Add browse screens for all library categories"`.

---

### Task 12: Playlists and favorites editing

**Files:**
- Create: `.../feature/library/PlaylistEditors.kt`, `.../feature/library/PlaylistDialogs.kt`, `.../feature/favorites/FavoritesScreen.kt`
- Reuse layouts' strings: `ID520009` Playlists, `ID520048` Favorites, `playlist_name_edit_dialog.xml`, `playlist_select_dialog.xml`, `user_preset_*` patterns for dialogs.

**Interfaces:**
- `PlaylistDialogs`: create playlist name edit (`PlaylistNameEditDialogFragment` equivalent), select playlist (`PlaylistSelectDialogFragment`), delete confirm, rename.
- `FavoritesScreen`: tabs matching `favorite_top_row` (albums/playlists/tracks), toggle favorite on track via `setFavorite`, favorite album/playlist via `favorite_albums`/`favorite_playlists`.
- Add-to-playlist updates `playlists_map` with `play_order`; delete from playlist removes row; playlist track reorder/edit mode persists `play_order`.

- [ ] **Step 1:** Implement create/rename/delete playlist and add-to-playlist flows.
- [ ] **Step 2:** Implement favorites toggling from player, track rows, album/playlist lists and favorites screen tabs.
- [ ] **Step 3:** Verify on emulator: create playlist, add 2 tracks, reorder, rename, delete; favorite track/album/playlist, verify persists across restart and rows show filled favorite icons (`btn_audio_play_favorite_on_*`); verify strings match original.
- [ ] **Step 4:** Commit: `git commit -m "Add playlist and favorites editing flows"`.

---

### Task 13: Player screen (now playing), controls, cassette and lyric display

**Files:**
- Create: `.../feature/player/PlayerScreen.kt`, `.../feature/player/PlayerComponents.kt`, `.../feature/player/LyricDisplay.kt`, `.../feature/player/CassetteTape.kt`, `.../feature/player/SeekBalloon.kt`

**Interfaces:**
- `PlayerScreen` follows `music_player_view.xml`: app bar 56dp; cover art 184dp (shadow background 200dp) with track-change cross-fade (previous/current/next); metadata `player_meta_data.xml` (title/artist/album, favorite button, hi-res badge when `isHiRes`, format info); seek bar with time balloon (40sp text, `ic_audio_play_larger_playtime_view_area`) showing time while dragging; basic controls 54dp with shuffle/repeat/prev/play-pause/next (`btn_audio_play_*` drawables); mini player hidden on this screen; swipe-down to library top, swipe-left to favorites, swipe-right/left track nav where original supports; detailed-info view (`content_detailed_info_play_track.xml`) and lyric display view (`lyric_display.xml` with `lyric_display_row.xml` centering + auto-scroll); cassette mode (`fragment_cassette_tape.xml` visual) when `KEY_CASSETTE_MODE` enabled and DAC off; help guide overlay (`KEY_MUSIC_PLAYER_HELP_IMAGE_DISPLAYED`).

- [ ] **Step 1:** Implement static player layout and controls bound to `PlayerController`; implement shuffle/repeat button states matching original drawables (`btn_audio_play_shuffle_off/on`, repeat all/one).
- [ ] **Step 2:** Implement cover-art cross-fade, metadata, favorite toggle, format info display, seek bar with drag balloon.
- [ ] **Step 3:** Implement lyric display: async lines, sync auto-scroll center highlight, seek-completed jump, error strings `ID500506`/`ID500507`, mode toggle.
- [ ] **Step 4:** Implement cassette tape screen/transition (simplified but visually faithful static layout with reels animation using copied cassette drawables); implement help guide overlay first-run.
- [ ] **Step 5:** Verify on emulator: play track, pause/next/prev/seek from UI, confirm seek balloon time, toggle shuffle/repeat and confirm `adb shell dumpsys media_session` state changes, favorite button updates DB and icon, lyrics appear and highlight current line and scroll, cassette mode opens/closes, help overlay shows once and stays hidden after restart. Compare screenshot with original APK player screen.
- [ ] **Step 6:** Commit: `git commit -m "Add player screen, lyrics display and cassette mode"`.

---

### Task 14: Keyword search and meta search

**Files:**
- Create: `.../feature/search/KeywordSearchScreen.kt`, `.../feature/search/MetaSearchScreen.kt`, `.../feature/search/SearchHistory.kt`
- Reference layouts: `fragment_keyword_search_frame.xml`, `fragment_keyword_search_no_word.xml`, `fragment_keyword_search_result.xml`, `keyword_search_result_tab.xml`, `keyword_history_row.xml`, `fragment_meta_search_menu_list.xml`, `meta_search_menu_row.xml`.

**Interfaces:**
- `KeywordSearchScreen`: search input (`KeywordSearchEditText` equivalent), tabs for Tracks/Albums/Artists (`keyword_search_result_tab`), results grouped by tabs, history list when empty (`keyword_history_row`) with clear/delete, saved in `KEY_KEYWORD_SEARCH_HISTORY_KEYWORDS`.
- `MetaSearchScreen`: list from `fragment_meta_search_menu_list` fields (title/artist/album/genre/composer etc.) with current track values; selecting a field searches by that field; no-word state shows `fragment_keyword_search_no_word` strings.

- [ ] **Step 1:** Implement search with normalized/pinyin matching via `ContentsRepository.search(keyword)`.
- [ ] **Step 2:** Implement history persistence and meta-search menu.
- [ ] **Step 3:** Verify on emulator: search "beat" finds tracks, CJK title search finds via pinyin/name, history shows recent terms and clears, tapping result opens track/album/artist, no-word state shows. Compare screenshots with original.
- [ ] **Step 4:** Commit: `git commit -m "Add keyword and meta search screens"`.

---

### Task 15: Settings screens and sound-effect capability gating

**Files:**
- Create: `.../feature/settings/SettingsScreen.kt`, `.../feature/settings/SettingItems.kt`, `.../feature/effects/EffectsScreen.kt`, `.../feature/effects/EffectGating.kt`
- Reference: `fragment_settings.xml`, `list_item_setting_*.xml`, `SettingItem*.java`, sound effect fragments under `com.sony.walkman.soundeffectapp`.

**Interfaces:**
- `SettingsScreen` rows matching original `SettingItemManager`: Playback range, Shuffle, Repeat, Cassette, Artist list display (`albumArtistMode`), Display off mode, Database scope, Database update, Database rebuild, Initialize settings, Initialize sound effect settings, About W. Music, DSD/USB output (hidden on stock Android), Sound effects entry, Icon setting.
- `EffectGating` detects Sony device (`Build.MANUFACTURER`/properties or `IzmProperties` availability): on stock Android `soundEffectsAvailable = false`; `EffectsScreen` hides Sony-only entries (DSEE AI, DSD Remastering, ClearAudio+, DC Phase Linearizer, Vinyl Processor, Dynamic Normalizer, Source Direct, USB/BT output, DAC) or shows them disabled with explanation; generic `EqualizerScreen` using stock `android.media.audiofx.Equalizer` only if `Equalizer` original screen semantics map (bands/pre-sets) and clearly uses stock effect.

- [ ] **Step 1:** Implement `SettingsScreen` list with all items; wire values to prefs/DB/PlayerController; database update triggers `MediaScanner.scan()` with progress; initialize settings resets prefs with confirm dialogs (strings `ID500517` etc.).
- [ ] **Step 2:** Implement `EffectGating` and `EffectsScreen`: on stock Android show supported subset (at minimum static Sound effect screen with disabled Sony entries), never call Izm APIs; catch any `Throwable` around audiofx calls.
- [ ] **Step 3:** Verify on emulator: open Settings, change each setting and verify effect/persistence; run Database update with new files and confirm library updates; confirm no crash on any settings/effect navigation; on emulator confirm Sony entries hidden/disabled as designed. Compare settings screenshot with original.
- [ ] **Step 4:** Commit: `git commit -m "Add settings and sound-effect capability gating"`.

---

### Task 16: Home-screen widgets

**Files:**
- Create: `.../feature/widget/PlayerWidgetProvider.kt` (small and large), `.../feature/widget/PlayerWidgetRemoteViews.kt`, `.../feature/widget/PlayerWidgetUpdateReceiver.kt`
- Reuse copied layouts `player_app_widget_small.xml`, `player_app_widget_large.xml` or build RemoteViews programmatically using copied drawables (`btn_widget_audio_play_*`, `ic_widget_audio_background`, `ic_widget_background_dimmer_288dp_4x1`, substitute jacket).

**Interfaces:**
- Small (4x1) and large widgets: cover art, track name (or `ID500120` no contents), play/pause (disabled drawable when no track), prev/next; update on playback state/track change via `PlayerController` broadcasts or `MediaSession` callbacks; tapping opens app player/library.

- [ ] **Step 1:** Implement providers with `AppWidgetProviderInfo` metadata (`player_app_widget_small_info.xml`, `player_app_widget_large_info.xml` copied), manifest receivers.
- [ ] **Step 2:** Implement state observation → `RemoteViews` updates; pending intents to `PlaybackService` actions.
- [ ] **Step 3:** Verify en emulator: long-press home → widgets → add both sizes; start playback, confirm title/cover/play state update; tap play/pause/next controls control playback; empty state shows `ID500120`. Screenshot widget vs original on launcher if possible.
- [ ] **Step 4:** Commit: `git commit -m "Add home screen widgets"`.

---

### Task 17: Final verification, localization, and cleanup

**Files:**
- Modify: any remaining gaps; create `docs/verification/2026-12-16-e2e-checklist.md`
- Create: `scripts/run_e2e.sh` (adb helper: push test audio, install debug, launch, capture screenshots for key screens)

**Interfaces:**
- `scripts/run_e2e.sh` drives: install, launch, permission grant, library scan wait, screenshot library top/browse/player/lyrics/settings, media key events, widget check.

- [ ] **Step 1:** Run full E2E script on emulator; record screenshots in `docs/verification/screenshots/` and compare each major screen against original APK (install original on emulator or use reference layout dims) — fix visual mismatches (dimens, colors, drawables, copy).
- [ ] **Step 2:** Switch emulator locale to `zh-rCN` and `ja` (`adb shell cmd locale set-app-locales` / device locale via settings); launch and confirm all UI text comes from localized strings (no raw `ID...` keys, no English leftovers where original had translations).
- [ ] **Step 3:** Edge checks from Review Focus: untagged files, CJK metadata sort/search, Sony paths on stock Android, permission denial, force-stop + relaunch queue restore.
- [ ] **Step 4:** Verify on user's Redmi device via adb (install debug, launch, grant permissions, scan device music, play, browse, search) and record results.
- [ ] **Step 5:** Remove placeholder/debug code, unused files; run `./gradlew :app:assembleRelease` (or `assembleDebug`) with no lint-blocking errors; commit `git commit -m "Complete E2E verification and localization checks"`.

---

## Open items to confirm against reference during implementation
- Exact default sort orders per category (`QueryOrder.java`) and grouping headers (album artist, release year).
- Full `TextNormalizer` character map and pinyin dictionary binary format; if format porting is impractical, document fallback (defer to `TextNormalizer`/identity for Han) and prefer reading existing asset via available native/pinyin lib only if no new risky dependency.
- Exact dialog strings (`DialogRoot.MessageId`) mapping to `strings.xml`.
- `IconSettingListAdapter` reorder behavior (drag vs move buttons).
- Cassette tape animation details (`fragment_cassette_tape.xml` + `CassetteTapeAxisAnimator`).
