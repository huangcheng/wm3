package com.sony.walkman.xperia.wm3.core.data.scanner

import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.sony.walkman.xperia.wm3.core.data.db.AlbumEntity
import com.sony.walkman.xperia.wm3.core.data.db.ArtistEntity
import com.sony.walkman.xperia.wm3.core.data.db.ComposerEntity
import com.sony.walkman.xperia.wm3.core.data.db.CueSheetEntity
import com.sony.walkman.xperia.wm3.core.data.db.CueSheetTrackEntity
import com.sony.walkman.xperia.wm3.core.data.db.GenreEntity
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.data.normalizer.TextNormalizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class ScanResult(val tracks: Int, val albums: Int, val artists: Int, val cueSheets: Int = 0)

class MediaScanner(context: Context, private val db: MediaDatabase) {
    private val appContext = context.applicationContext

    suspend fun scan(): ScanResult = withContext(Dispatchers.IO) {
        val existing = db.trackDao().getAllTracks().associateBy { it.data }
        val rows = mutableListOf<TrackEntity>()
        val albumIds = mutableMapOf<String, Long>()
        val artistIds = mutableMapOf<String, Long>()
        val genreIds = mutableMapOf<String, Long>()
        val composerIds = mutableMapOf<String, Long>()
        val seenPaths = mutableSetOf<String>()
        val now = System.currentTimeMillis()

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ARTIST,
            MediaStore.Audio.Media.COMPOSER,
            MediaStore.Audio.Media.GENRE,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.DATE_MODIFIED,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.YEAR,
            MediaStore.Audio.Media.ARTIST_ID,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.IS_MUSIC,
        )

        val cursor = appContext.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, projection, null, null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )
        cursor?.use { c ->
            val idx = projection.associateWith { c.getColumnIndex(it) }
            while (c.moveToNext()) {
                fun str(col: String): String? = idx[col]?.takeIf { it >= 0 }?.let { c.getString(it) }
                fun long(col: String): Long = idx[col]?.takeIf { it >= 0 }?.let { c.getLong(it) } ?: 0L
                val path = str(MediaStore.Audio.Media.DATA) ?: continue
                if (seenPaths.contains(path)) continue
                val isMusicIdx = idx[MediaStore.Audio.Media.IS_MUSIC] ?: -1
                val isMusic = if (isMusicIdx >= 0 && !c.isNull(isMusicIdx)) c.getInt(isMusicIdx) else 1
                if (isMusic == 0) continue

                val displayName = str(MediaStore.Audio.Media.DISPLAY_NAME) ?: File(path).name
                val rawTitle = str(MediaStore.Audio.Media.TITLE)
                val title = if (rawTitle.isNullOrBlank() || rawTitle == "<unknown>") null else rawTitle
                val artist = normalizeUnknown(str(MediaStore.Audio.Media.ARTIST))
                val album = normalizeUnknown(str(MediaStore.Audio.Media.ALBUM))
                val albumArtist = normalizeUnknown(str(MediaStore.Audio.Media.ALBUM_ARTIST)) ?: artist
                val composer = normalizeUnknown(str(MediaStore.Audio.Media.COMPOSER))
                val genre = normalizeUnknown(str(MediaStore.Audio.Media.GENRE))

                val meta = readMetadata(path)
                val resolvedTitle = title ?: meta.title ?: stripExtension(displayName)
                val resolvedArtist = artist ?: meta.artist
                val resolvedAlbum = album ?: meta.album
                val resolvedComposer = composer ?: meta.composer
                val resolvedGenre = genre ?: meta.genre

                val albumKey = resolvedAlbum?.let { "a:" + TextNormalizer.normalizeKey(it) + ":" + TextNormalizer.normalizeKey(albumArtist ?: "") }
                val albumId = albumKey?.let { key ->
                    albumIds.getOrPut(key) {
                        db.albumDao().upsertReturningId(
                            AlbumEntity(
                                albumKey = key,
                                album = resolvedAlbum ?: "",
                                albumIndex = TextNormalizer.indexOf(resolvedAlbum),
                                normalizedAlbum = TextNormalizer.normalize(resolvedAlbum),
                            )
                        )
                    }
                } ?: 0L

                val artistKey = resolvedArtist?.let { "ar:" + TextNormalizer.normalizeKey(it) }
                val artistId = artistKey?.let { key ->
                    artistIds.getOrPut(key) {
                        db.artistDao().upsertReturningId(
                            ArtistEntity(
                                artistKey = key,
                                artist = resolvedArtist ?: "",
                                artistIndex = TextNormalizer.indexOf(resolvedArtist),
                                normalizedArtist = TextNormalizer.normalize(resolvedArtist),
                            )
                        )
                    }
                } ?: 0L

                val albumArtistId = if (albumArtist != null) {
                    val key = "ar:" + TextNormalizer.normalizeKey(albumArtist)
                    artistIds.getOrPut(key) {
                        db.artistDao().upsertReturningId(
                            ArtistEntity(
                                artistKey = key,
                                artist = albumArtist,
                                artistIndex = TextNormalizer.indexOf(albumArtist),
                                normalizedArtist = TextNormalizer.normalize(albumArtist),
                            )
                        )
                    }
                } else 0L

                val composerId = resolvedComposer?.let { comp ->
                    val key = TextNormalizer.normalizeKey(comp)
                    composerIds.getOrPut(key) {
                        db.composerDao().upsertReturningId(
                            ComposerEntity(
                                nameKey = key,
                                name = comp,
                                nameIndex = TextNormalizer.indexOf(comp),
                                normalizedName = TextNormalizer.normalize(comp),
                            )
                        )
                    }
                } ?: 0L

                val genreId = resolvedGenre?.let { g ->
                    val key = TextNormalizer.normalizeKey(g)
                    genreIds.getOrPut(key) {
                        db.genreDao().upsertReturningId(
                            GenreEntity(
                                nameKey = key,
                                name = g,
                                nameIndex = TextNormalizer.indexOf(g),
                                normalizedName = TextNormalizer.normalize(g),
                            )
                        )
                    }
                } ?: 0L

                val trackNo = str(MediaStore.Audio.Media.TRACK)?.substringBefore('/')?.toIntOrNull() ?: 0
                val totalTracks = str(MediaStore.Audio.Media.TRACK)?.substringAfter('/', "")?.toIntOrNull() ?: 0
                val duration = long(MediaStore.Audio.Media.DURATION).let { if (it > 0) it else meta.durationMs }
                val prev = existing[path]

                seenPaths.add(path)
                rows.add(
                    TrackEntity(
                        id = prev?.id ?: 0L,
                        data = path,
                        size = long(MediaStore.Audio.Media.SIZE),
                        format = meta.format,
                        parent = 0,
                        dateAdded = long(MediaStore.Audio.Media.DATE_ADDED) * 1000L,
                        dateModified = long(MediaStore.Audio.Media.DATE_MODIFIED) * 1000L,
                        mimeType = str(MediaStore.Audio.Media.MIME_TYPE),
                        title = resolvedTitle,
                        titleKey = TextNormalizer.normalizeKey(resolvedTitle),
                        titleIndex = TextNormalizer.indexOf(resolvedTitle),
                        normalizedTitle = TextNormalizer.normalize(resolvedTitle),
                        normalizedTitleKana = "",
                        normalizedTitleAbbreviatedKana = "",
                        displayName = displayName,
                        displayNameKey = TextNormalizer.normalizeKey(displayName),
                        artist = resolvedArtist ?: "",
                        album = resolvedAlbum ?: "",
                        artistId = artistId,
                        albumId = albumId,
                        isCompilation = 0,
                        track = trackNo,
                        totalTracks = totalTracks,
                        disc = "",
                        totalDiscs = 0,
                        year = long(MediaStore.Audio.Media.YEAR).toInt(),
                        albumArtistId = albumArtistId,
                        albumArtistAlbumId = albumId,
                        duration = duration,
                        dateLastPlayed = prev?.dateLastPlayed ?: 0L,
                        mediaType = 1,
                        codec = meta.codec,
                        channel = meta.channel,
                        samplingrate = meta.sampleRate,
                        bitspersample = meta.bitsPerSample,
                        bitrate = meta.bitrate,
                        genreId = genreId,
                        composerId = composerId,
                        isVideo = 0,
                        containCoverArtHash = meta.coverArtHash,
                        scanDate = now,
                        isFavorite = prev?.isFavorite ?: 0,
                    )
                )
            }
        }

        // Remove tracks that no longer exist on device.
        val allExisting = db.trackDao().getAllTracks()
        for (t in allExisting) {
            if (!seenPaths.contains(t.data)) db.trackDao().deleteById(t.id)
        }
        db.trackDao().upsertAll(rows)

        val cueSheets = scanCueSheets()

        ScanResult(
            tracks = rows.size,
            albums = albumIds.size,
            artists = artistIds.size,
            cueSheets = cueSheets,
        )
    }

    private suspend fun scanCueSheets(): Int {
        var count = 0
        val roots = listOfNotNull(
            appContext.getExternalFilesDir(null),
            File("/storage/emulated/0"),
        ).map { it }.distinct()
        val cueFiles = mutableListOf<File>()
        for (root in roots) {
            root.walkTopDown().maxDepth(6).onEnter { it.isDirectory && !it.name.startsWith(".") }.forEach { f ->
                if (f.isFile && f.extension.equals("cue", ignoreCase = true)) cueFiles.add(f)
            }
        }
        val parser = CueSheetParser()
        for (cue in cueFiles) {
            val prev = db.cueSheetDao().findByPath(cue.absolutePath)
            val existingId = prev?.id ?: 0L
            val parsed = parser.parse(cue) ?: continue
            val sheetId = db.cueSheetDao().upsert(
                CueSheetEntity(
                    id = existingId,
                    album = parsed.title,
                    albumKey = "cue:" + TextNormalizer.normalizeKey(parsed.title),
                    artist = parsed.performer,
                    data = cue.absolutePath,
                    dateAdded = prev?.dateAdded ?: System.currentTimeMillis(),
                    dateModified = cue.lastModified(),
                )
            )
            val audio = parsed.apeFileName?.let { File(cue.parentFile, it) }
            if (audio != null && audio.isFile) {
                val audioPath = audio.absolutePath
                val audioDuration = readMetadata(audioPath).durationMs
                val realSheetId = if (sheetId > 0) sheetId else db.cueSheetDao().findByPath(cue.absolutePath)?.id ?: sheetId
                db.cueSheetDao().clearTracks(realSheetId)
                // Remove cue tracks from a previous scan and any old cue rows of this sheet
                parsed.tracks.forEachIndexed { idx, cueTrack ->
                    val startMs = cueTrack.startTimeMs
                    val startSec = (startMs / 1000).toInt()
                    val last = idx == parsed.tracks.lastIndex
                    val duration = when {
                        cueTrack.durationMs > 0 -> cueTrack.durationMs
                        last && audioDuration > 0 -> (audioDuration - startMs).coerceAtLeast(0)
                        else -> 0
                    }
                    val title = cueTrack.title ?: (parsed.title ?: audio.nameWithoutExtension) + " ${idx + 1}"
                    val cuePath = "$audioPath#cue=$realSheetId:$idx"
                    val existingCue = db.trackDao().findByPath(cuePath)
                    val row = TrackEntity(
                        id = existingCue?.id ?: 0,
                        data = cuePath,
                        title = title,
                        titleKey = TextNormalizer.normalizeKey(title),
                        displayName = title,
                        displayNameKey = TextNormalizer.normalizeKey(title),
                        artist = cueTrack.performer ?: parsed.performer.orEmpty(),
                        album = parsed.title.orEmpty(),
                        duration = duration,
                        startTime = startSec,
                        scanDate = System.currentTimeMillis(),
                        mediaType = 2,
                    )
                    val trackId = existingCue?.id ?: db.trackDao().upsert(row)
                    db.cueSheetDao().upsertTrack(
                        CueSheetTrackEntity(mediaId = trackId, cueSheetId = realSheetId, trackOrder = idx)
                    )
                }
            }
            count++
        }
        return count
    }

    private fun normalizeUnknown(value: String?): String? {
        if (value.isNullOrBlank() || value == "<unknown>") return null
        return value
    }

    private fun stripExtension(name: String): String {
        val idx = name.lastIndexOf('.')
        return if (idx > 0) name.substring(0, idx) else name
    }

    private data class Meta(
        val title: String? = null,
        val artist: String? = null,
        val album: String? = null,
        val composer: String? = null,
        val genre: String? = null,
        val durationMs: Long = 0,
        val bitrate: Int = 0,
        val sampleRate: Int = 0,
        val bitsPerSample: Int = 0,
        val channel: Int = 0,
        val codec: Int = 0,
        val format: Int = 0,
        val coverArtHash: String? = null,
    )

    private fun readMetadata(path: String): Meta {
        val r = MediaMetadataRetriever()
        return try {
            r.setDataSource(path)
            fun v(key: Int) = r.extractMetadata(key)?.takeIf { it.isNotBlank() }
            val bitrate = v(MediaMetadataRetriever.METADATA_KEY_BITRATE)?.toIntOrNull() ?: 0
            val sampleRate = if (Build.VERSION.SDK_INT >= 31) v(MediaMetadataRetriever.METADATA_KEY_SAMPLERATE)?.toIntOrNull() ?: 0 else 0
            val bits = if (Build.VERSION.SDK_INT >= 31) v(MediaMetadataRetriever.METADATA_KEY_BITS_PER_SAMPLE)?.toIntOrNull() ?: 0 else 0
            val duration = v(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val mime = v(MediaMetadataRetriever.METADATA_KEY_MIMETYPE) ?: ""
            val ext = File(path).extension.lowercase()
            val codec = when {
                mime.contains("flac") || ext == "flac" -> 1
                mime.contains("alac") -> 2
                mime.contains("dsd") || ext == "dsf" || ext == "dff" -> 3
                mime.contains("mpeg") || ext == "mp3" -> 4
                mime.contains("mp4") || ext == "m4a" -> 5
                else -> 0
            }
            Meta(
                title = v(MediaMetadataRetriever.METADATA_KEY_TITLE),
                artist = v(MediaMetadataRetriever.METADATA_KEY_ARTIST),
                album = v(MediaMetadataRetriever.METADATA_KEY_ALBUM),
                composer = v(MediaMetadataRetriever.METADATA_KEY_COMPOSER),
                genre = v(MediaMetadataRetriever.METADATA_KEY_GENRE),
                durationMs = duration,
                bitrate = bitrate,
                sampleRate = sampleRate,
                bitsPerSample = bits,
                channel = v(MediaMetadataRetriever.METADATA_KEY_NUM_TRACKS)?.toIntOrNull() ?: 0,
                codec = codec,
                format = if (codec == 1) 1 else 0,
                coverArtHash = r.embeddedPicture?.let { java.util.UUID.nameUUIDFromBytes(it).toString() },
            )
        } catch (t: Throwable) {
            Meta()
        } finally {
            try { r.release() } catch (_: Throwable) {}
        }
    }
}
