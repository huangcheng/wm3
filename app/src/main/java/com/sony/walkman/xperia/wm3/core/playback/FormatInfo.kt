package com.sony.walkman.xperia.wm3.core.playback

import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity

data class InputFormatInfo(
    val codec: Int,
    val codecName: String,
    val sampleRate: Int,
    val bitsPerSample: Int,
    val bitrate: Int,
    val channel: Int,
    val isHiRes: Boolean,
) {
    companion object {
        fun codecName(codec: Int): String = when (codec) {
            1 -> "FLAC"
            2 -> "ALAC"
            3 -> "DSD"
            4 -> "MP3"
            5 -> "AAC"
            else -> "PCM"
        }

        fun from(track: TrackEntity): InputFormatInfo {
            val sr = track.samplingrate
            val bits = track.bitspersample
            val codec = track.codec
            val hires = sr > 48000 || bits > 16 || codec == 1 || codec == 2 || codec == 3
            return InputFormatInfo(
                codec = codec,
                codecName = codecName(codec),
                sampleRate = sr,
                bitsPerSample = bits,
                bitrate = track.bitrate,
                channel = track.channel,
                isHiRes = hires,
            )
        }
    }
}
