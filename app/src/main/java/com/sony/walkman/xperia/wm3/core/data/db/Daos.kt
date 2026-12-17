package com.sony.walkman.xperia.wm3.core.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT * FROM objects WHERE isVideo = 0 ORDER BY title COLLATE NOCASE")
    fun observeTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE id = :id")
    suspend fun getById(id: Long): TrackEntity?

    @Query("SELECT * FROM objects WHERE id = :id")
    fun observeById(id: Long): Flow<TrackEntity?>

    @Query("SELECT * FROM objects WHERE data = :path LIMIT 1")
    suspend fun findByPath(path: String): TrackEntity?

    @Query("SELECT * FROM objects WHERE albumId = :albumId AND isVideo = 0 ORDER BY disc, track, title COLLATE NOCASE")
    fun observeTracksByAlbum(albumId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE artistId = :artistId AND isVideo = 0 ORDER BY title COLLATE NOCASE")
    fun observeTracksByArtist(artistId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE genreId = :genreId AND isVideo = 0 ORDER BY title COLLATE NOCASE")
    fun observeTracksByGenre(genreId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE composerId = :composerId AND isVideo = 0 ORDER BY title COLLATE NOCASE")
    fun observeTracksByComposer(composerId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE year = :year AND isVideo = 0 ORDER BY title COLLATE NOCASE")
    fun observeTracksByYear(year: Int): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE parent = :parentId AND isVideo = 0 ORDER BY title COLLATE NOCASE")
    fun observeTracksInFolder(parentId: Long): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE isFavorite = 1 AND isVideo = 0 ORDER BY title COLLATE NOCASE")
    fun observeFavoriteTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE isVideo = 0 ORDER BY dateAdded DESC")
    fun observeRecentlyAdded(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE isVideo = 0 ORDER BY dateLastPlayed DESC LIMIT 100")
    fun observeRecentlyPlayed(): Flow<List<TrackEntity>>

    @Query(
        "SELECT * FROM objects WHERE isVideo = 0 AND (" +
            "LOWER(title) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(normalizedTitle) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(displayName) LIKE '%' || LOWER(:query) || '%' OR " +
            "LOWER(titleKey) LIKE '%' || LOWER(:query) || '%') ORDER BY title COLLATE NOCASE"
    )
    fun searchTracks(query: String): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE isVideo = 0 AND (samplingrate > 48000 OR bitspersample > 16 OR format IN (1,2,3)) ORDER BY title COLLATE NOCASE")
    fun observeHiResTracks(): Flow<List<TrackEntity>>

    @Query("SELECT * FROM objects WHERE isVideo = 0 ORDER BY title COLLATE NOCASE")
    suspend fun getAllTracks(): List<TrackEntity>

    @Query("SELECT * FROM objects WHERE albumId = :albumId AND isVideo = 0 LIMIT 1")
    suspend fun getFirstByAlbum(albumId: Long): TrackEntity?

    @Query("SELECT * FROM objects WHERE artistId = :artistId AND isVideo = 0 LIMIT 1")
    suspend fun getFirstByArtist(artistId: Long): TrackEntity?

    @Upsert
    suspend fun upsert(track: TrackEntity): Long

    @Upsert
    suspend fun upsertAll(tracks: List<TrackEntity>)

    @Query("UPDATE objects SET isFavorite = :fav WHERE id = :id")
    suspend fun setFavorite(id: Long, fav: Int)

    @Query("UPDATE objects SET dateLastPlayed = :time WHERE id = :id")
    suspend fun setLastPlayed(id: Long, time: Long)

    @Query("DELETE FROM objects WHERE data = :path")
    suspend fun deleteByPath(path: String)

    @Query("DELETE FROM objects WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT COUNT(*) FROM objects WHERE isVideo = 0")
    fun observeTrackCount(): Flow<Int>

    @Query("DELETE FROM objects WHERE isVideo = 0 AND data = :path")
    suspend fun deleteByPathExact(path: String)

    @Query("UPDATE objects SET data = :path WHERE id = :id")
    suspend fun updatePath(id: Long, path: String)
}

@Dao
interface AlbumDao {
    @Query("SELECT * FROM albums ORDER BY normalizedAlbum COLLATE NOCASE")
    fun observeAlbums(): Flow<List<AlbumEntity>>

    @Query("SELECT artist FROM artists WHERE id = (SELECT albumArtistId FROM objects WHERE albumId = :albumId LIMIT 1)")
    suspend fun albumArtist(albumId: Long): String?

    @Query("SELECT COUNT(*) FROM objects WHERE albumId = :albumId AND isVideo = 0")
    suspend fun albumTrackCount(albumId: Long): Int

    @Query("SELECT COUNT(*) FROM objects WHERE artistId = :artistId AND isVideo = 0")
    suspend fun artistTrackCount(artistId: Long): Int

    @Query("SELECT * FROM albums WHERE id = :id")
    suspend fun getById(id: Long): AlbumEntity?

    @Query("SELECT * FROM albums WHERE albumKey = :key LIMIT 1")
    suspend fun findByKey(key: String): AlbumEntity?

    @Upsert
    suspend fun upsert(album: AlbumEntity): Long

    /** Upsert that always returns the row id (Room @Upsert returns -1 when it updated an existing row). */
    suspend fun upsertReturningId(album: AlbumEntity): Long {
        findByKey(album.albumKey)?.let { existing ->
            upsert(album.copy(id = existing.id))
            return existing.id
        }
        return upsert(album)
    }

    @Query("SELECT * FROM albums WHERE id = :id")
    fun observeById(id: Long): Flow<AlbumEntity?>

    @Query("DELETE FROM albums WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface ArtistDao {
    @Query("SELECT * FROM artists ORDER BY normalizedArtist COLLATE NOCASE")
    fun observeArtists(): Flow<List<ArtistEntity>>

    @Query("SELECT * FROM artists WHERE id = :id")
    suspend fun getById(id: Long): ArtistEntity?

    @Query("SELECT * FROM artists WHERE artistKey = :key LIMIT 1")
    suspend fun findByKey(key: String): ArtistEntity?

    @Upsert
    suspend fun upsert(artist: ArtistEntity): Long

    suspend fun upsertReturningId(artist: ArtistEntity): Long {
        findByKey(artist.artistKey)?.let { existing ->
            upsert(artist.copy(id = existing.id))
            return existing.id
        }
        return upsert(artist)
    }

    @Query("SELECT * FROM artists WHERE id = :id")
    fun observeById(id: Long): Flow<ArtistEntity?>

    @Query("SELECT * FROM albums WHERE id IN (SELECT DISTINCT albumId FROM objects WHERE artistId = :artistId AND isVideo = 0) ORDER BY normalizedAlbum COLLATE NOCASE")
    fun observeAlbumsByArtist(artistId: Long): Flow<List<AlbumEntity>>
}

@Dao
interface ComposerDao {
    @Query("SELECT * FROM composers ORDER BY normalizedName COLLATE NOCASE")
    fun observeComposers(): Flow<List<ComposerEntity>>

    @Query("SELECT * FROM composers WHERE nameKey = :key LIMIT 1")
    suspend fun findByKey(key: String): ComposerEntity?

    @Upsert
    suspend fun upsert(composer: ComposerEntity): Long

    suspend fun upsertReturningId(composer: ComposerEntity): Long {
        findByKey(composer.nameKey)?.let { existing ->
            upsert(composer.copy(id = existing.id))
            return existing.id
        }
        return upsert(composer)
    }
}

@Dao
interface GenreDao {
    @Query("SELECT * FROM genres ORDER BY normalizedName COLLATE NOCASE")
    fun observeGenres(): Flow<List<GenreEntity>>

    @Query("SELECT * FROM genres WHERE nameKey = :key LIMIT 1")
    suspend fun findByKey(key: String): GenreEntity?

    @Upsert
    suspend fun upsert(genre: GenreEntity): Long

    suspend fun upsertReturningId(genre: GenreEntity): Long {
        findByKey(genre.nameKey)?.let { existing ->
            upsert(genre.copy(id = existing.id))
            return existing.id
        }
        return upsert(genre)
    }
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlist_entities ORDER BY name COLLATE NOCASE")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlist_entities WHERE id = :id")
    suspend fun getById(id: Long): PlaylistEntity?

    @Query("SELECT * FROM playlist_entities WHERE id = :id")
    fun observeById(id: Long): Flow<PlaylistEntity?>

    @Upsert
    suspend fun upsert(playlist: PlaylistEntity): Long

    @Query("DELETE FROM playlist_entities WHERE id = :id")
    suspend fun deletePlaylist(id: Long)

    @Query("DELETE FROM playlists_map WHERE playlistId = :playlistId")
    suspend fun clearPlaylistTracks(playlistId: Long)

    @Query("SELECT * FROM playlists_map WHERE playlistId = :playlistId ORDER BY playOrder")
    fun observePlaylistMap(playlistId: Long): Flow<List<PlaylistMapEntity>>

    @Query("SELECT MAX(playOrder) FROM playlists_map WHERE playlistId = :playlistId")
    suspend fun maxPlayOrder(playlistId: Long): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMap(entry: PlaylistMapEntity): Long

    @Query("DELETE FROM playlists_map WHERE playlistId = :playlistId AND mediaId = :mediaId")
    suspend fun removeTrack(playlistId: Long, mediaId: Long)

    @Query("UPDATE playlists_map SET playOrder = :order WHERE playlistId = :playlistId AND mediaId = :mediaId")
    suspend fun setPlayOrder(playlistId: Long, mediaId: Long, order: Int)

    @Query("UPDATE playlist_entities SET name = :name, dateModified = :time WHERE id = :id")
    suspend fun rename(id: Long, name: String, time: Long)

    @Query("SELECT * FROM objects WHERE id IN (SELECT mediaId FROM playlists_map WHERE playlistId = :playlistId) AND isVideo = 0")
    fun observeTracks(playlistId: Long): Flow<List<TrackEntity>>
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorite_tracks ORDER BY addedAt DESC")
    fun observeFavoriteTracks(): Flow<List<FavoriteTrackEntity>>

    @Query("SELECT * FROM favorite_albums ORDER BY albumOrder")
    fun observeFavoriteAlbums(): Flow<List<FavoriteAlbumEntity>>

    @Query("SELECT * FROM favorite_playlists ORDER BY playlistOrder")
    fun observeFavoritePlaylists(): Flow<List<FavoritePlaylistEntity>>

    @Upsert
    suspend fun upsertTrack(fav: FavoriteTrackEntity)

    @Query("DELETE FROM favorite_tracks WHERE mediaId = :mediaId")
    suspend fun removeTrack(mediaId: Long)

    @Query("UPDATE objects SET isFavorite = 1 WHERE id = :mediaId")
    suspend fun markTrackFavorite(mediaId: Long)

    @Query("UPDATE objects SET isFavorite = 0 WHERE id = :mediaId")
    suspend fun markTrackNotFavorite(mediaId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoriteAlbum(album: FavoriteAlbumEntity)

    @Query("DELETE FROM favorite_albums WHERE albumId = :albumId")
    suspend fun removeFavoriteAlbum(albumId: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavoritePlaylist(playlist: FavoritePlaylistEntity)

    @Query("DELETE FROM favorite_playlists WHERE playlistId = :playlistId")
    suspend fun removeFavoritePlaylist(playlistId: Long)

    @Query("SELECT albums.* FROM albums INNER JOIN favorite_albums ON albums.id = favorite_albums.albumId ORDER BY favorite_albums.albumOrder")
    fun observeAlbums(): Flow<List<AlbumEntity>>

    @Query("SELECT playlist_entities.* FROM playlist_entities INNER JOIN favorite_playlists ON playlist_entities.id = favorite_playlists.playlistId ORDER BY favorite_playlists.playlistOrder")
    fun observePlaylists(): Flow<List<PlaylistEntity>>
}

@Dao
interface CueSheetDao {
    @Query("SELECT * FROM cue_sheets ORDER BY album COLLATE NOCASE")
    fun observeCueSheets(): Flow<List<CueSheetEntity>>

    @Query("SELECT * FROM cue_sheets WHERE data = :path LIMIT 1")
    suspend fun findByPath(path: String): CueSheetEntity?

    @Query("DELETE FROM cue_sheet_tracks WHERE cueSheetId = :sheetId")
    suspend fun clearTracks(sheetId: Long)

    @Query("SELECT * FROM cue_sheet_tracks WHERE cueSheetId = :sheetId")
    suspend fun getTracks(sheetId: Long): List<CueSheetTrackEntity>

    @Upsert
    suspend fun upsert(sheet: CueSheetEntity): Long

    @Upsert
    suspend fun upsertTrack(track: CueSheetTrackEntity)

    @Query("SELECT * FROM objects WHERE id IN (SELECT mediaId FROM cue_sheet_tracks WHERE cueSheetId = :sheetId) ORDER BY id")
    fun observeTracks(sheetId: Long): Flow<List<TrackEntity>>

    @Query("DELETE FROM cue_sheets WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface QueueDao {
    @Query("SELECT * FROM play_queue ORDER BY id")
    suspend fun getQueue(): List<PlayQueueEntity>

    @Query("DELETE FROM play_queue")
    suspend fun clearQueue()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(queue: List<PlayQueueEntity>)

    @Query("INSERT OR REPLACE INTO play_queue (id, mediaId, selectionSourceId) VALUES (:id, :mediaId, :sourceId)")
    suspend fun insertOne(id: Long, mediaId: Long, sourceId: Long)

    @Query("SELECT * FROM play_queue_original_order ORDER BY id")
    suspend fun getOriginalOrder(): List<PlayQueueOriginalOrderEntity>

    @Query("SELECT * FROM play_queue_play_order ORDER BY playOrder")
    suspend fun getPlayOrder(): List<PlayQueuePlayOrderEntity>

    @Query("DELETE FROM play_queue_original_order")
    suspend fun clearOriginalOrder()

    @Query("DELETE FROM play_queue_play_order")
    suspend fun clearPlayOrder()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOriginalOrder(rows: List<PlayQueueOriginalOrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlayOrder(rows: List<PlayQueuePlayOrderEntity>)
}

@Database(
    entities = [
        TrackEntity::class, AlbumEntity::class, ArtistEntity::class, ComposerEntity::class,
        GenreEntity::class, PlaylistEntity::class, PlaylistMapEntity::class,
        FavoriteTrackEntity::class, FavoriteAlbumEntity::class, FavoritePlaylistEntity::class,
        CueSheetEntity::class, CueSheetTrackEntity::class, FolderTreeEntity::class,
        PlayQueueEntity::class, PlayQueueOriginalOrderEntity::class, PlayQueuePlayOrderEntity::class,
        ThumbnailEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class MediaDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun albumDao(): AlbumDao
    abstract fun artistDao(): ArtistDao
    abstract fun composerDao(): ComposerDao
    abstract fun genreDao(): GenreDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun cueSheetDao(): CueSheetDao
    abstract fun queueDao(): QueueDao

    companion object {
        const val DB_NAME = "localplayer.db"

        @Volatile
        private var instance: MediaDatabase? = null

        fun get(context: android.content.Context): MediaDatabase =
            instance ?: synchronized(this) {
                instance ?: androidx.room.Room.databaseBuilder(
                    context.applicationContext, MediaDatabase::class.java, DB_NAME
                ).fallbackToDestructiveMigration(true).build().also { instance = it }
            }
    }
}
