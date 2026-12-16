package com.sony.walkman.xperia.wm3.core.playback.lyrics

data class LyricLine(val timeMs: Long, val text: String)

sealed class LyricContent {
    data object NoLyric : LyricContent()
    data object Invalid : LyricContent()
    data class Async(val lines: List<String>) : LyricContent()
    data class Sync(val lines: List<LyricLine>) : LyricContent()
}

object LyricParser {
    private val timeTag = Regex("\\[(\\d{1,2}):(\\d{1,2})(?:[.:](\\d{1,3}))?]")

    fun parse(content: String): LyricContent {
        if (content.isBlank()) return LyricContent.NoLyric
        val lines = content.replace("\r\n", "\n").replace('\r', '\n').split('\n')
        val syncLines = mutableListOf<LyricLine>()
        val asyncLines = mutableListOf<String>()
        for (raw in lines) {
            val tags = timeTag.findAll(raw).toList()
            if (tags.isEmpty()) {
                val text = raw.trim()
                if (text.isNotEmpty() && !text.startsWith("[") && !isMetadataTag(raw)) asyncLines.add(text)
                continue
            }
            val text = timeTag.replace(raw, "").trim()
            for (tag in tags) {
                val min = tag.groupValues[1].toLongOrNull() ?: 0
                val sec = tag.groupValues[2].toLongOrNull() ?: 0
                val fracRaw = tag.groupValues[3]
                val frac = when (fracRaw.length) {
                    0 -> 0L
                    1 -> (fracRaw.toLongOrNull() ?: 0) * 100
                    2 -> (fracRaw.toLongOrNull() ?: 0) * 10
                    else -> (fracRaw.take(3).toLongOrNull() ?: 0)
                }
                syncLines.add(LyricLine(min * 60_000 + sec * 1000 + frac, text))
            }
        }
        if (syncLines.isNotEmpty()) {
            syncLines.sortBy { it.timeMs }
            return LyricContent.Sync(syncLines)
        }
        if (asyncLines.isNotEmpty()) return LyricContent.Async(asyncLines)
        return LyricContent.NoLyric
    }

    private fun isMetadataTag(raw: String): Boolean {
        val t = raw.trim()
        return t.startsWith("[ti:") || t.startsWith("[ar:") || t.startsWith("[al:") ||
            t.startsWith("[by:") || t.startsWith("[offset:") || t.startsWith("[re:") ||
            t.startsWith("[ve:") || t.startsWith("[length:")
    }

    fun indexAt(lines: List<LyricLine>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var idx = -1
        for (i in lines.indices) {
            if (lines[i].timeMs <= positionMs) idx = i else break
        }
        return idx
    }
}
