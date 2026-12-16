package com.sony.walkman.xperia.wm3.core.data.prefs

import com.sony.walkman.xperia.wm3.R

enum class LibraryAction {
    ALL_TRACK, ALBUM, ARTIST, STORAGE_TOP, FAVORITE, PLAYLIST,
    RECENT_TRANSPORT, QUALITY, GENRE, USB_DAC, RELEASE_YEAR, COMPOSER, CUE_SHEET
}

enum class LibraryIcon(
    val titleRes: Int,
    val drawableRes: Int,
    val smallDrawableRes: Int,
    val action: LibraryAction,
    val defaultOrder: Int,
    val isColorControl: Boolean,
) {
    ALL_TRACK(
        R.string.ID520004, R.drawable.btn_music_library_filter_all_songs_normal,
        R.drawable.btn_music_library_filter_all_songs_small_normal, LibraryAction.ALL_TRACK, 0, true
    ),
    ALBUM(
        R.string.ID500025, R.drawable.btn_music_library_filter_albums_normal,
        R.drawable.btn_music_library_filter_albums_small_normal, LibraryAction.ALBUM, 1, true
    ),
    ARTIST(
        R.string.ID500023, R.drawable.btn_music_library_filter_artists_normal,
        R.drawable.btn_music_library_filter_artists_small_normal, LibraryAction.ARTIST, 2, true
    ),
    STORAGE_TOP(
        R.string.ID520006, R.drawable.btn_music_library_filter_folders_normal,
        R.drawable.btn_music_library_filter_folders_small_normal, LibraryAction.STORAGE_TOP, 3, true
    ),
    FAVORITE(
        R.string.ID520048, R.drawable.btn_music_library_filter_favorite_normal,
        R.drawable.btn_music_library_filter_favorite_small_normal, LibraryAction.FAVORITE, 4, true
    ),
    PLAYLIST(
        R.string.ID520009, R.drawable.btn_music_library_filter_playlists_normal,
        R.drawable.btn_music_library_filter_playlists_small_normal, LibraryAction.PLAYLIST, 5, true
    ),
    RECENT_TRANSPORT(
        R.string.ID520005, R.drawable.btn_music_library_filter_recently_added_normal,
        R.drawable.btn_music_library_filter_recently_added_small_normal, LibraryAction.RECENT_TRANSPORT, 6, true
    ),
    HIGH_RES(
        R.string.ID500056, R.drawable.btn_music_library_filter_hi_res_normal,
        R.drawable.btn_music_library_filter_hi_res_small_normal, LibraryAction.QUALITY, 7, false
    ),
    GENRE(
        R.string.ID500026, R.drawable.btn_music_library_filter_genres_normal,
        R.drawable.btn_music_library_filter_genres_small_normal, LibraryAction.GENRE, 8, true
    ),
    USB_DAC(
        R.string.ID510047, R.drawable.btn_music_library_filter_usb_dac_normal,
        R.drawable.btn_music_library_filter_usb_dac_small_normal, LibraryAction.USB_DAC, 9, true
    ),
    RELEASE_YEAR(
        R.string.ID500027, R.drawable.btn_music_library_filter_release_year_normal,
        R.drawable.btn_music_library_filter_release_year_small_normal, LibraryAction.RELEASE_YEAR, 10, true
    ),
    COMPOSER(
        R.string.ID500028, R.drawable.btn_music_library_filter_composers_normal,
        R.drawable.btn_music_library_filter_composers_small_normal, LibraryAction.COMPOSER, 11, true
    ),
    CUE_SHEET(
        R.string.ID520007, R.drawable.btn_music_library_filter_cue_sheet_normal,
        R.drawable.btn_music_library_filter_cue_sheet_small_normal, LibraryAction.CUE_SHEET, 12, true
    );

    val orderKey: String get() = "KEY_${name}_ICON_ORDER"
    val enabledKey: String get() = "KEY_${name}_ICON_ENABLED"
}
