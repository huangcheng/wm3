package com.sony.walkman.xperia.wm3.core.data

import com.sony.walkman.xperia.wm3.core.data.db.AlbumEntity
import com.sony.walkman.xperia.wm3.core.data.db.ArtistEntity
import com.sony.walkman.xperia.wm3.core.data.db.ComposerEntity
import com.sony.walkman.xperia.wm3.core.data.db.CueSheetEntity
import com.sony.walkman.xperia.wm3.core.data.db.GenreEntity
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.data.db.PlaylistEntity
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import com.sony.walkman.xperia.wm3.core.data.prefs.LibraryAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class RepeatMode { OFF, ALL, ONE }
enum class PlaybackRange { ALL, RANGE }

data class BrowseRow(
    val id: Long,
    val title: String,
    val subtitle: String = "",
    val artworkPath: String? = null,
    val itemType: Int = 0,
)

class ContentsRepository(
    private val db: MediaDatabase,
    private val prefs: AppPreferences,
) {
    private val trackDao = db.trackDao()
    private val albumDao = db.albumDao()
    private val artistDao = db.artistDao()
    private val composerDao = db.composerDao()
    private val genreDao = db.genreDao()
    private val playlistDao = db.playlistDao()
    private val favoriteDao = db.favoriteDao()
    private val cueSheetDao = db.cueSheetDao()

    fun observeTracks(): Flow<List<TrackEntity>> = trackDao.observeTracks()
    fun observeAlbums(): Flow<List<AlbumEntity>> = albumDao.observeAlbums()
    fun observeArtists(): Flow<List<ArtistEntity>> = artistDao.observeArtists()
    fun observeComposers(): Flow<List<ComposerEntity>> = composerDao.observeComposers()
    fun observeGenres(): Flow<List<GenreEntity>> = genreDao.observeGenres()
    fun observePlaylists(): Flow<List<PlaylistEntity>> = playlistDao.observePlaylists()
    fun observeFavorites(): Flow<List<TrackEntity>> = trackDao.observeFavoriteTracks()
    fun observePlaylistTracks(id: Long): Flow<List<TrackEntity>> = playlistDao.observeTracks(id)
    fun observeAlbumTracks(albumId: Long): Flow<List<TrackEntity>> = trackDao.observeTracksByAlbum(albumId)
    fun observeArtistTracks(artistId: Long): Flow<List<TrackEntity>> = trackDao.observeTracksByArtist(artistId)
    fun observeArtistAlbums(artistId: Long): Flow<List<AlbumEntity>> = artistDao.observeAlbumsByArtist(artistId)
    fun observeGenreTracks(genreId: Long): Flow<List<TrackEntity>> = trackDao.observeTracksByGenre(genreId)
    fun observeComposerTracks(composerId: Long): Flow<List<TrackEntity>> = trackDao.observeTracksByComposer(composerId)
    fun observeYearTracks(year: Int): Flow<List<TrackEntity>> = trackDao.observeTracksByYear(year)
    fun observeRecentlyAdded(): Flow<List<TrackEntity>> = trackDao.observeRecentlyAdded()
    fun observeRecentlyPlayed(): Flow<List<TrackEntity>> = trackDao.observeRecentlyPlayed()
    fun observeHiRes(): Flow<List<TrackEntity>> = trackDao.observeHiResTracks()
    fun observeCueSheets(): Flow<List<CueSheetEntity>> = cueSheetDao.observeCueSheets()
    fun observeCueSheetTracks(id: Long): Flow<List<TrackEntity>> = cueSheetDao.observeTracks(id)
    fun search(keyword: String): Flow<List<TrackEntity>> = trackDao.searchTracks(keyword)
    fun observeAlbum(id: Long): Flow<AlbumEntity?> = albumDao.observeById(id)
    fun observeArtist(id: Long): Flow<ArtistEntity?> = artistDao.observeById(id)
    fun observePlaylist(id: Long): Flow<PlaylistEntity?> = playlistDao.observeById(id)
    fun observeFavoriteAlbums(): Flow<List<AlbumEntity>> = favoriteDao.observeAlbums()
    fun observeFavoritePlaylists(): Flow<List<PlaylistEntity>> = favoriteDao.observePlaylists()

    fun observeYears(): Flow<List<Int>> =
        trackDao.observeTracks().map { list ->
            list.map { it.year }.filter { it > 0 }.distinct().sorted()
        }

    fun observeFolders(): Flow<List<String>> =
        trackDao.observeTracks().map { list ->
            list.map { java.io.File(it.data).parent ?: "" }.filter { it.isNotEmpty() }.distinct().sorted()
        }

    fun observeFolderTracks(folder: String): Flow<List<TrackEntity>> =
        trackDao.observeTracks().map { list ->
            list.filter { (java.io.File(it.data).parent ?: "") == folder }
        }

    suspend fun albumArtTrack(albumId: Long): TrackEntity? = trackDao.getFirstByAlbum(albumId)
    suspend fun albumArtist(albumId: Long): String? = albumDao.albumArtist(albumId)
    suspend fun albumTrackCount(albumId: Long): Int = albumDao.albumTrackCount(albumId)
    suspend fun artistTrackCount(artistId: Long): Int = albumDao.artistTrackCount(artistId)
    suspend fun artistArtTrack(artistId: Long): TrackEntity? = trackDao.getFirstByArtist(artistId)

    fun supportsUsbDac(): Boolean = false

    suspend fun setFavorite(trackId: Long, favorite: Boolean) {
        trackDao.setFavorite(trackId, if (favorite) 1 else 0)
        if (favorite) favoriteDao.upsertTrack(com.sony.walkman.xperia.wm3.core.data.db.FavoriteTrackEntity(trackId, System.currentTimeMillis()))
        else favoriteDao.removeTrack(trackId)
    }

    suspend fun toggleFavorite(track: TrackEntity): Boolean {
        val next = track.isFavorite == 0
        setFavorite(track.id, next)
        return next
    }

    suspend fun createPlaylist(name: String): Long =
        playlistDao.upsert(PlaylistEntity(name = name, dateAdded = System.currentTimeMillis(), dateModified = System.currentTimeMillis()))

    suspend fun renamePlaylist(id: Long, name: String) =
        playlistDao.rename(id, name, System.currentTimeMillis())

    suspend fun deletePlaylist(id: Long) {
        playlistDao.clearPlaylistTracks(id)
        playlistDao.deletePlaylist(id)
    }

    suspend fun addToPlaylist(playlistId: Long, mediaId: Long) {
        val max = playlistDao.maxPlayOrder(playlistId) ?: -1
        playlistDao.insertMap(
            com.sony.walkman.xperia.wm3.core.data.db.PlaylistMapEntity(
                playlistId = playlistId, mediaId = mediaId, playOrder = max + 1
            )
        )
    }

    suspend fun removeFromPlaylist(playlistId: Long, mediaId: Long) =
        playlistDao.removeTrack(playlistId, mediaId)

    suspend fun reorderPlaylist(playlistId: Long, entries: List<Pair<Long, Long>>) {
        playlistDao.clearPlaylistTracks(playlistId)
        entries.forEachIndexed { index, (_, mediaId) ->
            playlistDao.insertMap(
                com.sony.walkman.xperia.wm3.core.data.db.PlaylistMapEntity(
                    playlistId = playlistId, mediaId = mediaId, playOrder = index
                )
            )
        }
    }

    suspend fun toggleFavoriteAlbum(albumId: Long, favorite: Boolean) {
        if (favorite) favoriteDao.addFavoriteAlbum(com.sony.walkman.xperia.wm3.core.data.db.FavoriteAlbumEntity(albumId))
        else favoriteDao.removeFavoriteAlbum(albumId)
    }

    suspend fun toggleFavoritePlaylist(playlistId: Long, favorite: Boolean) {
        if (favorite) favoriteDao.addFavoritePlaylist(com.sony.walkman.xperia.wm3.core.data.db.FavoritePlaylistEntity(playlistId))
        else favoriteDao.removeFavoritePlaylist(playlistId)
    }

    suspend fun deleteTrack(track: TrackEntity) {
        trackDao.deleteById(track.id)
    }

    suspend fun removeAllFromPlaylist(playlistId: Long) = playlistDao.clearPlaylistTracks(playlistId)

    fun visibleLibraryIcons(): List<com.sony.walkman.xperia.wm3.core.data.prefs.LibraryIcon> =
        prefs.loadIconOrder().filter { icon ->
            prefs.isIconEnabled(icon) &&
                (icon.action != LibraryAction.USB_DAC || supportsUsbDac())
        }
}
