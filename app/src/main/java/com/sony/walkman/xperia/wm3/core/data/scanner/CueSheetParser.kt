package com.sony.walkman.xperia.wm3.core.data.scanner

import java.io.File

data class CueTrack(
    val title: String?,
    val performer: String?,
    val startTimeMs: Long,
    val durationMs: Long,
    val disc: Int,
    val index: String?,
)

data class CueSheetData(
    val title: String?,
    val performer: String?,
    val apeFileName: String?,
    val filePath: String,
    val tracks: List<CueTrack>,
)

class CueSheetParser {
    private var sawTitle = false
    private var sawPerformer = false
    private var title: String? = null
    private var performer: String? = null
    private var apeFileName: String? = null
    private var tracks: MutableList<MutableTrack> = mutableListOf()

    private class MutableTrack(
        var disc: Int = 1,
        var title: String? = null,
        var performer: String? = null,
        var index: String? = null,
        var startTime: Long = -1,
        var duration: Long = 0,
    )

    fun parse(file: File): CueSheetData? {
        if (!file.isFile) return null
        val content = file.readText(Charsets.UTF_8)
        return parseInternal(content, file.absolutePath)
    }

    fun parse(content: String, filePath: String): CueSheetData? = parseInternal(content, filePath)

    private fun parseInternal(content: String, filePath: String): CueSheetData? {
        reset()
        val lines = content.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }
        for (line in lines) {
            val parts = line.split(Regex("\\s+"), limit = 2)
            val key = parts[0].uppercase()
            val value = if (parts.size > 1) unquote(parts[1].trim()) else ""
            when (key) {
                "TITLE" -> {
                    if (sawTitle || tracks.isNotEmpty()) {
                        if (tracks.isNotEmpty()) tracks.last().title = value
                    } else {
                        title = value
                        sawTitle = true
                    }
                }
                "PERFORMER" -> {
                    if (tracks.isNotEmpty()) tracks.last().performer = value
                    else if (!sawPerformer) {
                        performer = value
                        sawPerformer = true
                    }
                }
                "FILE" -> {
                    val m = Regex("^(.*?)\\s+(\\S+)$").find(value)
                    apeFileName = m?.groupValues?.get(1)?.let { unquote(it) } ?: value
                }
                "TRACK" -> {
                    val num = value.substringBefore(' ').toIntOrNull() ?: (tracks.size + 1)
                    tracks.add(MutableTrack(disc = 1))
                }
                "INDEX" -> {
                    val p = value.split(Regex("\\s+"))
                    if (p.size >= 2 && p[0] == "01") {
                        val t = tracks.lastOrNull() ?: continue
                        t.index = value
                        val time = convertTimeToLong(p[1])
                        if (time >= 0) t.startTime = time
                    }
                }
                else -> Unit
            }
        }
        if (tracks.isEmpty()) return null
        tracks.sortBy { it.startTime }
        val result = mutableListOf<CueTrack>()
        for (i in tracks.indices) {
            val cur = tracks[i]
            val nextStart = tracks.getOrNull(i + 1)?.startTime ?: -1
            val duration = if (nextStart >= 0 && cur.startTime >= 0) nextStart - cur.startTime else cur.duration
            result.add(
                CueTrack(
                    title = cur.title,
                    performer = cur.performer ?: performer,
                    startTimeMs = if (cur.startTime < 0) 0 else cur.startTime,
                    durationMs = if (duration < 0) 0 else duration,
                    disc = cur.disc,
                    index = cur.index,
                )
            )
        }
        return CueSheetData(
            title = title ?: File(filePath).parentFile?.name,
            performer = performer,
            apeFileName = apeFileName,
            filePath = filePath,
            tracks = result,
        )
    }

    private fun reset() {
        sawTitle = false
        sawPerformer = false
        title = null
        performer = null
        apeFileName = null
        tracks = mutableListOf()
    }

    private fun unquote(s: String): String {
        var out = s.trim()
        if (out.startsWith("\"") && out.endsWith("\"") && out.length >= 2) out = out.substring(1, out.length - 1)
        return out.replace("\\\\", "\\").replace("\\\"", "\"")
    }

    private fun convertTimeToLong(str: String): Long {
        val parts = str.split(":")
        if (parts.size != 3) return -1
        return try {
            val min = parts[0].toFloat().toLong()
            val sec = parts[1].toFloat().toLong()
            val frame = parts[2].toFloat().toLong()
            if (min >= 0 && sec in 0..59 && frame in 0..74) {
                min * 60 * 1000 + sec * 1000 + (frame * 1000) / 75
            } else -1
        } catch (e: NumberFormatException) {
            -1
        }
    }
}
