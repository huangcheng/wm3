# W. Music 4 Xperia Compose Reconstruction — E2E Verification Checklist

Verified on emulator `Octop_E2E_API37` (API 37.1, 1080x2400) with debug build `com.sony.walkman.xperia.wm3.dev`,
side-by-side against the original APK installed as `com.sony.walkman.xperia.wm3` (modified build; its hardcoded
QQ-group/disclaimer strings were intentionally not copied per user ruling).

## Media preparation

- 5 synthetic tracks pushed to `/sdcard/Music/wmtest`: tagged MP3/FLAC, CJK-tagged MP3, untagged MP3, album2 with cover.png + LRC sidecar.
- 3 real FLAC tracks pushed to `/sdcard/Music/real`: `珂拉琪 - 万千花蕊慈母悲哀.flac` (96 kHz / 24-bit), `千秋(Live)片尾版.flac` (44.1 kHz / 16-bit),
  `The Handsome Family - Far From Any Road.flac` (44.1 kHz / 24-bit).
- MediaStore rescanned (`content call ... scan_file`, `scan_volume external_primary`).

## Checks

| Area | Check | Result |
|---|---|---|
| Build | `gradle :app:assembleDebug` | PASS |
| Startup | Fresh install → notification prompt → audio permission → startup animation → Library top | PASS |
| Permissions | Deny audio → permission screen with Allow/All files/Continue without scanning, no crash | PASS |
| Library top | Header "Library", action icons (count, update DB, options), pill Search, 10 icons/page in horizontal rows, page dots | PASS (screenshots 01) |
| Library icons | 13 icons in customization screen; uncheck USB DAC → disappears from grid, persists after restart; last-icon guard dialog | PASS |
| Help overlay | First launch shows Operation guide with original images/strings + Close; dismissed state persists | PASS |
| Scan | 9 tracks after rescan incl. real FLACs; CJK tags preserved; untagged track title = filename, artist = Unknown | PASS |
| All songs | 60dp rows: title/artist/format label (gold when Hi-Res)/duration/context dots | PASS (screenshots 02) |
| Categories | Album, Artist, Folder, Favorites, Playlists, Newest, Hi-Res, Genre, Release year, Composer routes all open; empty categories no crash | PASS |
| Album detail | Opens album title + tracks | PASS |
| Playback | Tap track → plays; player shows Pause; position/duration advance (00:30/03:56) | PASS |
| Real FLAC | 96 kHz/24-bit FLAC: `PCM 96 kHz / 24 bit`, HR badge, embedded cover art, palette background | PASS (screenshots 03) |
| Player layout | Format line top-left, cover full width, title/artist/album centered, favorite star, position 7/9, circular controls | PASS |
| Media keys | `KEYCODE_MEDIA_PAUSE` / `KEYCODE_MEDIA_PLAY` control playback | PASS |
| Queue restore | Force-stop + relaunch restores queue, current track, shuffle/repeat modes | PASS |
| Lyrics | Sidecar `.lrc` on real FLAC shows "First line / Second line / Third line"; missing lyrics shows `ID500506` | PASS |
| Playlists | Create "Roads", add track → persisted in DB; context dialog Play/Add to playlist/Show detailed info/Favorite | PASS |
| Favorites | Favorite toggle → `objects.isFavorite=1` + `favorite_tracks` row | PASS |
| Search | Query CJK "夜" finds `夜曲`; history persists and clears | PASS |
| Settings | Playback/DSD/Database/Other sections with original subtitles; switches and dialogs work | PASS (screenshots 04) |
| Sound effects | Sound adjustment opens capability-gated screen; Sony-only entries disabled/hidden, no crash on stock Android | PASS |
| Widgets | Both providers registered; launcher widget picker lists "W. Music 4 Xperia — 2 widgets" | PARTIAL: launcher placement not completed on this AVD |
| Localization | `ja-JP` → ライブラリー/検索/全曲…; `zh-CN` → 库/搜索/所有歌曲… | PASS |
| Sony hardware | IzmAudioManager/DAC/USB DAC paths never invoked on stock Android; no `NoSuchMethodError`/`SecurityException` | PASS |

## Known limitations (per design)

- Original modified-build strings (QQ group, Chinese disclaimer) deliberately omitted.
- Pinyin conversion deferred: original relies on native JNI libs absent from the APK; Han search uses normalized title matching.
- Cassette-tape animation, video/cue-sheet rendering, crossfade/DSD/HAL features not reimplemented beyond capability gating.
- Release build not yet assembled; debug verification only.
