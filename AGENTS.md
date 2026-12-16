# W. Music 4 Xperia Compose Reconstruction — Project Instructions

## Goal

Rebuild the Sony `W. Music 4 Xperia` APK (`com.sony.walkman.xperia.wm3`, v4.0.0) as a modern
Kotlin + Jetpack Compose Android app that is **100% as original** — most importantly for the UI:
layouts, dimensions, spacing, styles, colours, drawables, icons, controls, screens, dialogs,
menus, animations and transitions must match the original screens as closely as possible.

Sony firmware/hardware-only features (IzmAudioManager, DSEE AI, DSD Remastering, ClearAudio+,
DC Phase Linearizer, Vinyl Processor, Dynamic Normalizer, DAC mode, USB DAC output, volume
panel Hal, etc.) are hidden or disabled on stock Android; never crash and never call
Sony-only APIs. Everything else must be reproduced faithfully.

## Source of truth

- Reference extraction lives in `reference/` (git-ignored), produced by
  `scripts/extract_reference.sh <apk>`: `reference/decoded` (apktool resources) and
  `reference/jadx` (jadx sources).
- The original APK's resources were copied verbatim into `app/src/main/res` and
  `app/src/main/assets`. **Never edit copied resource values** to "fix" a screen; adjust the
  Compose layout instead.
- Screen specifications are the original XML layouts, preferring the `layout-sw360dp` variants
  (the target phone is 1080×2400 ≈ 393dp wide, so sw360dp is the active qualifier), plus the
  original dimens/colours/styles/integers in `values/`. Read them before changing any screen.
- Layout XMLs are translated to Compose, keeping the original strings, drawables, colours,
  dimensions, paddings, margins, weights and control order.
- Original app strings are the ones in `strings.xml` (IDs like `ID520004`). The modified-build
  additions (QQ group number, Chinese "仅供个人研究" disclaimer) are **not** part of the
  original and must not be added.

## Verification

- Verification is real: build, install the debug build (`applicationId` suffix `.dev`) on the
  emulator next to the original APK (`com.sony.walkman.xperia.wm3`) and compare screenshots
  side by side. Use real audio files (the 96 kHz/24-bit FLACs used during development) to
  exercise Hi-Res/FLAC paths.
- Do not write synthetic unit tests (per global AGENTS.md §7). Drive the real UI via adb and
  UIAutomator dumps and read the actual output.
- Check the status-bar inset, header action area (volume count, update-database / playback
  transition, options), text sizes/weights from dimens, row heights, and dark Material dialog
  panels. The original header has **no** back arrow (system back is used); action icons are
  `0` HUD, then update-database or playback transition, then the options menu.
- Before claiming UI parity, dump both apps' view bounds with UIAutomator on the same emulator and
  compare element by element (x/y/width/height in px); do not rely on "it looks right". The installed
  original is a modified build whose QQ-group subtitle + Chinese disclaimer push Library-top content
  down 103px; ignore that offset and everything from the mod.
- Navigation is the original cruciform pager (`CruciformNav`): vertical Library top ↔ Playback ↔
  Sound adjustment, horizontal Play queue ↔ Playback ↔ Favorites. Header option menus are anchored
  dropdowns (`WmDropdownMenu`, original `PopupMenu`), not centred dialogs; dialogs are only for
  context menus / confirmations.

## Working rules

- Branch first: never implement on `main` directly; keep the feature branch
  `feature/wm3-compose-reconstruction` and commit per logical change.
- English-only engineering artifacts (code, comments, docs, commit messages).
- Never mention personal paths/hostnames in committed artifacts.
- Keep the progress ledger at `.superpowers/sdd/2026-12-16-wm3-compose-reconstruction/progress.md`
  (git-ignored scratch).
- Original package id is kept for release (`com.sony.walkman.xperia.wm3`); debug uses `.dev`
  so both can be installed side by side for comparison.
- Known remaining gaps are tracked in `docs/verification/2026-12-16-e2e-checklist.md`; close
  them rather than leaving them implied.
