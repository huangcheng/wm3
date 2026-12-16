package com.sony.walkman.xperia.wm3.core.playback.lyrics

import android.content.Context
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import java.io.File
import java.nio.charset.Charset

class LyricsProvider(private val context: Context) {
    fun load(track: TrackEntity): LyricContent {
        val file = File(track.data)
        val base = file.absolutePath.substringBeforeLast('.')
        val candidates = listOf(
            File("$base.lrc"), File("$base.LRC"), File("$base.txt"),
            File(file.parentFile, file.nameWithoutExtension + ".lrc"),
        )
        for (candidate in candidates) {
            if (candidate.isFile) {
                return try {
                    LyricParser.parse(candidate.readText())
                } catch (t: Throwable) {
                    LyricContent.Invalid
                }
            }
        }
        val embedded = readEmbeddedLyrics(file)
        if (!embedded.isNullOrBlank()) return LyricParser.parse(embedded)
        return LyricContent.NoLyric
    }

    private fun readEmbeddedLyrics(file: File): String? {
        if (!file.isFile) return null
        return try {
            val bytes = file.readBytes()
            // ID3v2 header "ID3", version 2 bytes, flags, 4-byte syncsafe size
            if (bytes.size < 10 || bytes[0] != 'I'.code.toByte() || bytes[1] != 'D'.code.toByte() || bytes[2] != '3'.code.toByte()) return null
            val flags = bytes[5].toInt()
            val tagSize = ((bytes[6].toInt() and 0x7f) shl 21) or
                ((bytes[7].toInt() and 0x7f) shl 14) or
                ((bytes[8].toInt() and 0x7f) shl 7) or
                (bytes[9].toInt() and 0x7f)
            var pos = 10
            if (flags and 0x40 != 0) {
                if (pos + 4 > bytes.size) return null
                val ext = ((bytes[pos].toInt() and 0x7f) shl 21) or
                    ((bytes[pos + 1].toInt() and 0x7f) shl 14) or
                    ((bytes[pos + 2].toInt() and 0x7f) shl 7) or
                    (bytes[pos + 3].toInt() and 0x7f)
                pos += 4 + ext
            }
            val end = minOf(bytes.size, 10 + tagSize)
            while (pos + 10 <= end) {
                val id = String(bytes, pos, 3, Charsets.ISO_8859_1)
                val size = ((bytes[pos + 3].toInt() and 0x7f) shl 21) or
                    ((bytes[pos + 4].toInt() and 0x7f) shl 14) or
                    ((bytes[pos + 5].toInt() and 0x7f) shl 7) or
                    (bytes[pos + 6].toInt() and 0x7f)
                if (size <= 0 || pos + 10 + size > end) break
                if (id == "USLT" || id == "SYLT") {
                    val data = bytes.copyOfRange(pos + 10, pos + 10 + size)
                    if (data.size > 4) {
                        val encoding = data[0].toInt()
                        val charset = when (encoding) {
                            0 -> Charset.forName("ISO-8859-1")
                            1 -> Charset.forName("UTF-16")
                            2 -> Charset.forName("UTF-16BE")
                            else -> Charsets.UTF_8
                        }
                        val body = data.copyOfRange(4, data.size)
                        return String(body, charset).trim('\u0000', '\uFEFF', '\n', '\r')
                    }
                }
                pos += 10 + size
            }
            null
        } catch (t: Throwable) {
            null
        }
    }
}
