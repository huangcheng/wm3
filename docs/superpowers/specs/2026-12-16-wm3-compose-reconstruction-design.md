# W. Music 4 Xperia — Modern Kotlin/Compose Reconstruction Design

## Intent

Reconstruct the Sony `W. Music 4 Xperia` APK (`com.sony.walkman.xperia.wm3`, v4.0.0) as a
real, modern, buildable Android application written in Kotlin with Jetpack Compose, preserving
the original behavior, features, resources and UI as faithfully as possible, while turning
Sony-device-only capabilities into graceful, generic-Android fallbacks.

## Goals

- Same user-facing feature set: library browsing (all categories), playback, playlists,
  favorites, lyrics, keyword search, folder browse, settings, sleep/audio features as
  applicable, widgets, playback notification/media controls.
- Reuse the original resources verbatim where technically possible: drawables (all densities),
  strings (all 80+ locales), dimensions, colors, values, assets.
- Modern stack: latest stable AGP, Kotlin (K2), Jetpack Compose (Material3), ViewModel +
  StateFlow, coroutines, Room or the original SQLite schema, Media3/ExoPlayer for playback.
- Generic Android: no Sony system properties, no vendor HAL, no signature permissions. Features
  that require Sony firmware (IzmAudioManager, sound effects DSP, DAC/volume panel, USB audio
  modes, etc.) are hidden or disabled on non-Sony devices, with stock-Android equivalents where
  reasonable.

## Non-goals

- Pixel-for-pixel XML layout cloning is not the acceptance bar; visual and behavioral fidelity
  is.
- Shipping to Play Store / changing package identity is out of scope unless requested.

## Constraints

- Package ID and provider/intent identities are kept so that shared preferences, widget
  actions, media button intents and internal data migration remain compatible.
- Source project lives in `~/Projects/walkman/` (new Gradle project root).
- Verification on an Android emulator (API 37 AVDs available) and the user's Redmi device;
  Sony-only paths cannot be verified on either and are covered by fallback behavior.

## Approaches considered

- **A. Full Kotlin + Compose rewrite with resource reuse (chosen).** Compose for all screens;
  copy `res/` drawables/strings/values/assets from the APK; port logic class-by-class from
  decompiled Java into modern architecture. Highest quality and meets "modern latest Android
  Kotlin Compose" requirement; largest effort, needs care to match original layouts.
- **B. Keep original XML layouts, rewrite Java to Kotlin without Compose.** Pixel-identical
  reskinning is easier and faster, but violates the Compose requirement and leaves the app
  architecturally dated.
- **C. Hybrid Compose shell + inflated XML for the most complex screens.** Middle ground;
  avoids duplication for dense screens but splits the UI stack and complicates maintenance.

Chosen: A, with selective reuse of XML-derived measurements/styles and verbatim resources. The
original XML layouts serve as the visual specification; where a layout is dense or animated,
its dimensions, drawables and view hierarchy are translated to Compose equivalents.

## Architecture

- **Modules (single app module with packages):**
  - `app` — activity shell, navigation host, DI wiring, theme, startup/permission flow.
  - `core:data` — media database (Room schema modeled on the original `PlayerMediaStore` /
    `PlayerMediaDbHelper` tables), media scanner, playlists, favorites, preferences.
  - `core:playback` — Media3 `MediaSessionService` replacement for `PlaybackService`, queue,
    shuffle/repeat, playback state, media button receiver, notification.
  - `core:audio` — audio compatibility layer: detects Sony hardware; exposes equalizer, DSEE,
    DC Phase Linearizer, Dynamic Normalizer, DAC, volume panel, USB output features. On stock
    Android: hide/disable unsupported entries or map to `android.media.audiofx` equivalents
    (e.g. `DynamicsProcessing`/`Equalizer`); never crash.
  - `core:ui` — Compose theme derived from `WmThemeBlack` colors/dimens, shared components
    (rows, action bars, dialogs, bottom sheets, animation helpers).
  - `feature:library` — category navigation (all tracks, albums, artists, composers, genres,
    release year, folders, playlists, favorites, recent, hi-res/quality/compressed tops,
    cue sheets, keyword/meta search).
  - `feature:player` — now-playing screen with cassette-tape visualization, cover art
    palette-derived background, seek bar, controls, lyrics display, metadata detail.
  - `feature:settings` — settings screens, sound effect screens (adapted), help guides.
  - `feature:widget` — small/large home-screen widgets.
- **Startup flow:** `LauncherActivity` equivalent → `InitActivity` startup animation +
  permission gate → `MainActivity` (single activity, Compose navigation, layered transition
  model inspired by original cruciform layer/snapshot transitions).
- **Data:** MediaStore scan via `MediaScanner`-equivalent (MediaStore + custom metadata read
  for format/hi-res fields), persisted in Room with original table concepts (tracks, albums,
  artists, composers, genres, folders, playlists, playlist members, favorites, cue sheets,
  keywords/pinyin search indices). Pinyin conversion assets copied.
- **Playback:** Media3 ExoPlayer + MediaSessionService; original queue semantics (shuffle,
  repeat, play-next/play-last, crossfade timings if feasible on Media3), lyrics parsing
  (LRC/synced; embedded tags), cover art extraction (embedded + folder jacket + palette).
- **Resources:** `res/drawable*`, `res/mipmap*`, `res/values*/strings.xml`, `colors.xml`,
  `dimens.xml`, `arrays.xml`, `assets/*`, animation XMLs copied verbatim; style/theme colors
  and dimens referenced from the originals. Layout XMLs are not copied as-is; Compose screens
  reproduce them using the same strings, drawables, colors, dimensions and structure.
- **Localization:** all original locale folders are preserved; the Compose UI reads all text
  via resources so all locales work.
- **Vendor features:** `IzmAudioManager`, `IzmProperties`, volume control panel, DAC modes,
  DSD remastering, DSEE AI, ClearAudio+, etc. are wrapped behind capability detection. When
  unsupported: the entry is hidden/disabled with a clear state, or approximated with stock
  `AudioEffect` behavior only where the original meaning maps cleanly. No functional feature
  is silently broken; unsupported ones are explicitly marked in the UI.

## Verification

- Build with Gradle on latest stable toolchain; install on emulator (`Pixel_10_API_37` and/or
  `Octop_E2E_API37`) and the Redmi device via adb.
- Side-by-side comparison against the original APK screenshots on the emulator for each
  major screen (library categories, player, playlists, lyrics, search, settings, dialogs).
- Drive real user flows end to end: scan music library, browse categories, play/pause/seek,
  queue shuffle/repeat, create playlist, favorite, search, lyrics, widget.
- Confirm no crashes on stock Android where Sony features are absent.

## Open decisions (recorded defaults)

- Package name: keep `com.sony.walkman.xperia.wm3` for compatibility of intents/providers;
  applicationId may be the same unless the user wants a distinct install alongside the
  original (needs user confirmation if side-by-side install matters).
- Playback engine: Media3/ExoPlayer (modern) with the original queue/state semantics.
- Database: Room over an SQLite schema close to the original; no migration from original DB
  required unless requested.
- Sound effects on stock Android: hide/disable Sony-only features; expose stock Equalizer /
  DynamicsProcessing only if it maps to original UI meaning.
