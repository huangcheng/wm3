package com.sony.walkman.xperia.wm3.core.data.prefs

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class AppPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    private val _iconOrder = MutableStateFlow(loadIconOrder())
    val iconOrder: StateFlow<List<LibraryIcon>> = _iconOrder

    private val _settingsVersion = MutableStateFlow(0)
    val settingsVersion: StateFlow<Int> = _settingsVersion

    fun loadIconOrder(): List<LibraryIcon> =
        LibraryIcon.entries.sortedBy { prefs.getInt(it.orderKey, it.defaultOrder) }

    fun setIconOrder(order: List<LibraryIcon>) {
        prefs.edit().apply {
            order.forEachIndexed { index, icon -> putInt(icon.orderKey, index) }
        }.apply()
        _iconOrder.value = loadIconOrder()
        _settingsVersion.value++
    }

    fun resetIconOrder() {
        prefs.edit().apply {
            LibraryIcon.entries.forEach { icon ->
                remove(icon.orderKey)
                remove(icon.enabledKey)
            }
        }.apply()
        _iconOrder.value = loadIconOrder()
        _settingsVersion.value++
    }

    fun isIconEnabled(icon: LibraryIcon): Boolean =
        prefs.getBoolean(icon.enabledKey, icon != LibraryIcon.HIGH_RES && icon != LibraryIcon.USB_DAC)

    fun setIconEnabled(icon: LibraryIcon, enabled: Boolean) {
        prefs.edit().putBoolean(icon.enabledKey, enabled).apply()
        _settingsVersion.value++
    }

    var cassetteMode: Boolean
        get() = prefs.getBoolean(KEY_CASSETTE_MODE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_CASSETTE_MODE, value).apply()
            _settingsVersion.value++
        }

    var displayOffMode: Boolean
        get() = prefs.getBoolean(KEY_DISPLAY_OFF_MODE, false)
        set(value) { prefs.edit().putBoolean(KEY_DISPLAY_OFF_MODE, value).apply() }

    var libraryTopHelpShown: Boolean
        get() = prefs.getBoolean(KEY_LIBRARY_TOP_HELP_IMAGE_DISPLAYED, false)
        set(value) { prefs.edit().putBoolean(KEY_LIBRARY_TOP_HELP_IMAGE_DISPLAYED, value).apply() }

    var musicPlayerHelpShown: Boolean
        get() = prefs.getBoolean(KEY_MUSIC_PLAYER_HELP_IMAGE_DISPLAYED, false)
        set(value) { prefs.edit().putBoolean(KEY_MUSIC_PLAYER_HELP_IMAGE_DISPLAYED, value).apply() }

    var sideTableTabIndex: Int
        get() = prefs.getInt(KEY_SIDE_TABLE_TAB_INDEX, 0)
        set(value) { prefs.edit().putInt(KEY_SIDE_TABLE_TAB_INDEX, value).apply() }

    var keywordSearchTabIndex: Int
        get() = prefs.getInt(KEY_KEYWORD_SEARCH_TAB_INDEX, 0)
        set(value) { prefs.edit().putInt(KEY_KEYWORD_SEARCH_TAB_INDEX, value).apply() }

    var albumArtistMode: Boolean
        get() = prefs.getBoolean(KEY_ALBUM_ARTIST_MODE, false)
        set(value) {
            prefs.edit().putBoolean(KEY_ALBUM_ARTIST_MODE, value).apply()
            _settingsVersion.value++
        }

    var shuffleMode: Boolean
        get() = prefs.getBoolean(KEY_SHUFFLE_MODE, false)
        set(value) { prefs.edit().putBoolean(KEY_SHUFFLE_MODE, value).apply() }

    var repeatMode: Int
        get() = prefs.getInt(KEY_REPEAT_MODE, 0)
        set(value) { prefs.edit().putInt(KEY_REPEAT_MODE, value).apply() }

    var playbackRange: Int
        get() = prefs.getInt(KEY_PLAYBACK_RANGE, 0)
        set(value) { prefs.edit().putInt(KEY_PLAYBACK_RANGE, value).apply() }

    var queueIndex: Int
        get() = prefs.getInt(KEY_QUEUE_INDEX, 0)
        set(value) { prefs.edit().putInt(KEY_QUEUE_INDEX, value).apply() }

    fun saveQueueIndex(index: Int) { queueIndex = index }

    var hideVideo: Boolean
        get() = prefs.getBoolean(KEY_HIDE_VIDEO, false)
        set(value) { prefs.edit().putBoolean(KEY_HIDE_VIDEO, value).apply() }

    var loudnessGain: Int
        get() = prefs.getInt(KEY_DSD_GAIN, 0)
        set(value) { prefs.edit().putInt(KEY_DSD_GAIN, value).apply() }

    var keywordSearchHistory: List<String>
        get() = prefs.getString(KEY_KEYWORD_SEARCH_HISTORY_KEYWORDS, "")
            ?.split('\n')?.filter { it.isNotBlank() } ?: emptyList()
        set(value) {
            prefs.edit().putString(KEY_KEYWORD_SEARCH_HISTORY_KEYWORDS, value.take(20).joinToString("\n")).apply()
        }

    fun clearKeywordSearchHistory() {
        prefs.edit().remove(KEY_KEYWORD_SEARCH_HISTORY_KEYWORDS).apply()
    }

    fun resetAll() {
        prefs.edit().clear().apply()
        _iconOrder.value = loadIconOrder()
        _settingsVersion.value++
    }

    companion object {
        const val PREF_NAME = "com.sony.walkman.xperia.wm3_preferences"
        const val KEY_CASSETTE_MODE = "KEY_CASSETTE_MODE"
        const val KEY_DISPLAY_OFF_MODE = "KEY_DISPLAY_OFF_MODE"
        const val KEY_LIBRARY_TOP_HELP_IMAGE_DISPLAYED = "KEY_LIBRARY_TOP_HELP_IMAGE_DISPLAYED"
        const val KEY_MUSIC_PLAYER_HELP_IMAGE_DISPLAYED = "KEY_MUSIC_PLAYER_HELP_IMAGE_DISPLAYED"
        const val KEY_SIDE_TABLE_TAB_INDEX = "KEY_SIDE_TABLE_TAB_INDEX"
        const val KEY_KEYWORD_SEARCH_TAB_INDEX = "KEY_KEYWORD_SEARCH_TAB_INDEX"
        const val KEY_KEYWORD_SEARCH_HISTORY_KEYWORDS = "KEY_KEYWORD_SEARCH_HISTORY_KEYWORDS"
        const val KEY_ALBUM_ARTIST_MODE = "KEY_ALBUM_ARTIST_MODE"
        const val KEY_SHUFFLE_MODE = "KEY_SHUFFLE_MODE"
        const val KEY_REPEAT_MODE = "KEY_REPEAT_MODE"
        const val KEY_PLAYBACK_RANGE = "KEY_PLAYBACK_RANGE"
        const val KEY_HIDE_VIDEO = "KEY_HIDE_VIDEO"
        const val KEY_DSD_GAIN = "KEY_DSD_GAIN"
        const val KEY_QUEUE_INDEX = "KEY_QUEUE_INDEX"
    }
}
