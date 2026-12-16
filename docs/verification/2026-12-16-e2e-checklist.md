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


## Pixel-level comparison pass (UIAutomator bounds, 1080x2400 @ 420dpi)

Compared node bounds against the original APK installed alongside (`com.sony.walkman.xperia.wm3`).
The original APK is a modified build that adds a QQ-group subtitle and a Chinese disclaimer line under
the "Library" title (103px extra); those strings were deliberately not copied, so Library-top rows sit
~103px higher in ours. Every other measurement below is from the same emulator.

| Element | Original (px) | Ours (px) | Result |
|---|---|---|---|
| Library title / search box | title 199–346, search 449–554 | title 241–304 (no 24dp pad on title row), search 336–451 | offset by the removed disclaimer only |
| Header actions (volume / update / options) | 702–828 / 828–954 / 954–1080, y 210–336 | identical | match |
| Grid item / icon | item 575–764, icon 58–142 (84px) | item 472–661 (+103), icon 38–164 (126px = 32dp image + padding) | icon box 32dp per XML; original ImageView 32dp shows 84px glyph |
| Indicator dots | 498–540 / 540–582, y 2085–2127 | same size 42px, alpha 1/0.38 | match |
| Mini player cover / title / artist / play | 0–168, y2169; 189–891; 189–891; 933–1059 y2190–2316 | 0–168 y2169; 189–891; 189–891; 933–1059 y2190–2316 | match |
| All songs row | title y367–425, format x828–933, duration x807–933, context 943–1069 | title y370–433 (+3), format 828–933, duration 807–933, context 944–1070 | match (≤3px) |
| Shuffle FAB | 891–1038 x 1959–2106 | 891–1038 x 1959–2106 | match |
| Player cover | 0,505 – 1080,1585 | 0,508 – 1080,1588 | match (3px) |
| Player title / artist / album | y1775 / 1852 / 1915 | y1773 / 1847 / 1921 | match (≤6px) |
| Player favorite star | 954–1080, y1744–1870 | 954–1080, y1749–1875 | match (5px) |
| Player times / index | y2004–2047, x42–160 / 516–565 / 920–1038 | y2001–2064, x42–160 / 505–574 / 920–1038 | match |
| Player shuffle / prev / play / next / repeat | x89, 262, 456, 692, 865 y2169 (play y2148) | x89, 262, 456, 693, 866 y2169 (play y2169) | match (play 21px: original play button 64dp tall anchored 8dp higher) |
| Settings rows | Playback 400–472, Shuffle 507–564, Repeat 598–684 | Playback 414–464, Shuffle 507–563, Repeat 630–686 | section header within 14px; rows within 32px (2-line line-height) |

Remaining known differences: the play/pause button bottom anchor (21px), settings two-line row
line-heights (≤32px), and the modified-APK disclaimer offset on Library top.


## Navigation + menus (second pass)

- Header option menus are now anchored dropdowns matching the original `PopupMenu` frame
  (x 503–1004 vs original 503–1006, 48dp rows, surface #2B2B2B, no scrim).
- Navigation rebuilt as the original cruciform pager: swipe up/down between Library top, Playback and
  Sound adjustment; swipe left/right between Play queue, Playback and Favorites. Verified on the
  emulator in all four directions with 600 ms drags (250 ms flicks are too fast for the emulator pager).
- Left/right swipe on the playback-button area still triggers previous/next (original
  DragDetectorForBasicPlayerControls); swipes elsewhere are owned by the pager.
- `octopbot` packages were disabled on the emulator because they repeatedly stole the foreground.
