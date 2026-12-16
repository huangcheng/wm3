package com.sony.walkman.xperia.wm3.core.ui.art

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import java.io.File

object CoverArtLoader {
    private val folderArtNames = listOf("folder.jpg", "folder.png", "cover.jpg", "cover.png", "album.jpg", "album.png", "Folder.jpg", "Cover.jpg")

    fun load(track: TrackEntity): Bitmap? {
        val file = File(track.data)
        folderArt(file.parentFile)?.let { return it }
        return embedded(file)
    }

    fun folderArt(dir: File?): Bitmap? {
        if (dir == null || !dir.isDirectory) return null
        val files = dir.listFiles() ?: return null
        for (name in folderArtNames) {
            val f = files.firstOrNull { it.name.equals(name, ignoreCase = true) && it.isFile } ?: continue
            try {
                val bmp = BitmapFactory.decodeFile(f.absolutePath)
                if (bmp != null) return bmp
            } catch (_: Throwable) {
                continue
            }
        }
        return null
    }

    fun embedded(file: File): Bitmap? {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(file.absolutePath)
            val bytes = r.embeddedPicture
            if (bytes == null || bytes.isEmpty()) null else BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (t: Throwable) {
            null
        } finally {
            try { r.release() } catch (_: Throwable) {}
        }
    }
}
