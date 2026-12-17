# wm3

Reconstruction of Sony's **W. Music 4 Xperia** (`com.sony.walkman.xperia.wm3`, v4.0.0) as a modern
Kotlin + Jetpack Compose Android app. The goal is to match the original — UI, resources, strings
and behaviour — as closely as possible, with the Sony firmware/hardware-only features hidden or
disabled on generic Android.

## Status

**v1.0.0** is built and signed — see [Releases](https://github.com/huangcheng/wm3/releases). The debug build installs beside
the original as `com.sony.walkman.xperia.wm3.dev`; the release build uses the original package id.

The app is a local-only music player: no network, no analytics, no accounts.

## What's implemented

- **Library top** with the original icon grid (10 per page), icon customization, search box and
  operation guide.
- **Browse categories:** All songs, Album, Artist, Folder tree, Favorites, Playlists, Newest to
  oldest, Hi-Res, Genre, Release year, Composer, CUE sheets (per-track playback).
- **Cruciform swipe navigation** like the original pager:
  vertical Library top ↔ Playback ↔ Sound adjustment, horizontal Play queue ↔ Playback ↔
  Favorites. Left/right on the playback-button area goes to previous/next song.
- **Playback** with Media3/ExoPlayer and `MediaSession`: media keys, headset buttons,
  notification, queue persistence across process death, shuffle/repeat, play-next / add-to-queue.
- **Player screen:** full-width cover art with palette-tinted background, format line
  (`PCM 96 kHz / 24 bit`), Hi-Res badge, favorite star, custom seek bar, 19-frame play/pause
  morph animation, lyrics (`.lrc` sidecar), detailed song information, and the real
  **cassette tape** screen with animated reels (57 frames, 3 s per revolution).
- **Search** with per-category hit counts, search history, and meta search from the player.
- **Play queue** with reorder and remove.
- **Settings** rebuilt from the original item list, with its single-choice and confirmation
  dialogs.
- **Localization:** the original's 93 locale string sets are used verbatim (ja, zh-CN, zh-TW,
  zh-HK, ko, de, fr, …).

## Deliberately not included

- Sony firmware/hardware-only features — IzmAudioManager, DSEE AI, DSD Remastering, ClearAudio+,
  DC Phase Linearizer, Vinyl Processor, Dynamic Normalizer, DAC / USB DAC output, volume panel.
  They are hidden or disabled on stock Android and never call Sony-only APIs.
- The modified build's added QQ-group line and Chinese disclaimer. Those are not part of the
  original app.

## Install

Download `wm3-v<version>.apk` from the latest release. It is signed with a self-signed key.

- Package id is the original `com.sony.walkman.xperia.wm3`, so it **replaces** the stock app and
  cannot be installed beside it.
- Requires Android 11 (API 30) or newer.
- On first launch, grant notification and music-library access; "All files access" is needed for
  `.lrc` lyrics sidecars and CUE sheets, as in the original.

## Build

Requirements: JDK 17, Android SDK with platform 37.1 and build-tools 37.0.0.

```sh
./gradlew :app:assembleDebug      # com.sony.walkman.xperia.wm3.dev
./gradlew :app:assembleRelease    # needs keystore.properties (see below)
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Release signing

Release signing reads an untracked `keystore.properties` in the repo root:

```properties
storeFile=wm3-release.keystore
storePassword=<password>
keyAlias=wm3
keyPassword=<password>
```

Generate a key with `keytool -genkeypair -keystore wm3-release.keystore -alias wm3 -keyalg RSA
-keysize 2048 -validity 10000`. Without the file the release build is produced unsigned.

## Project layout

```
app/src/main/java/com/sony/walkman/xperia/wm3/
  core/data         Room schema (modelled on the original localplayer.db), media scanner,
                    text normalization, preferences, CUE parser
  core/playback     Media3 service, player controller, lyrics, format info
  core/ui           drawable helpers, palette picker
  feature/library   Library top, browse lists, rows, mini player, dialogs, menus
  feature/player    Player screen, cassette tape, seek bar
  feature/queue     Play queue
  feature/search    Keyword and meta search
  feature/settings  Settings, icon settings
  feature/effects   Capability gating for Sony sound effects
  feature/widget    Home-screen widgets
  ui                Theme, cruciform navigation
app/src/main/res, app/src/main/assets   the original APK's resources, copied verbatim
scripts/extract_reference.sh            apktool + jadx extraction of a reference APK
scripts/run_e2e.sh                      adb smoke run with screenshots
docs/verification/                      pixel-level comparison notes against the original
```

## How accuracy was verified

The original APK was installed on the same emulator as the debug build, and each screen was
compared element by element using UIAutomator view bounds (not just screenshots). The original's
`layout-sw360dp` XML and Java sources (via jadx) are the specification for every screen. Details
and the measured results are in
[`docs/verification/2026-12-16-e2e-checklist.md`](docs/verification/2026-12-16-e2e-checklist.md).

## Notes on the reference APK

The reference APK used during development is a modified build of v4.0.0 that adds a QQ-group
subtitle and a Chinese disclaimer under the "Library" title. Those strings are not Sony's and
were not copied. Everything else was treated as the original.

## License and attribution

This is an unofficial reconstruction for research and personal use. *W. Music*, *Walkman* and
*Xperia* are trademarks of Sony Group Corporation. The original application, its resources and
its localized strings are © Sony Corporation; they are included here only so that the
reconstruction can be built and compared against the original, and are not redistributed under
any open-source license.
