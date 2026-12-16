package com.sony.walkman.xperia.wm3.core.data.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "objects",
    indices = [
        Index("data"), Index("albumId"), Index("artistId"), Index("parent"),
        Index("title"), Index("genreId"), Index("composerId"),
    ],
)
data class TrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val storageUuid: String? = null,
    val data: String,
    val size: Long = 0,
    val format: Int = 0,
    val parent: Long = 0,
    val dateAdded: Long = 0,
    val dateModified: Long = 0,
    val mimeType: String? = null,
    val title: String? = null,
    val titleKey: String = "",
    val titleIndex: String = "",
    val normalizedTitle: String = "",
    val normalizedTitleKana: String = "",
    val normalizedTitleAbbreviatedKana: String = "",
    val displayName: String = "",
    val displayNameKey: String = "",
    val artist: String? = null,
    val album: String? = null,
    val artistId: Long = 0,
    val albumId: Long = 0,
    val isCompilation: Int = 0,
    val track: Int = 0,
    val totalTracks: Int = 0,
    val disc: String = "",
    val totalDiscs: Int = 0,
    val year: Int = -1,
    val albumArtistId: Long = 0,
    val albumArtistAlbumId: Long = 0,
    val duration: Long = 0,
    val dateLastPlayed: Long = 0,
    val playlistName: String? = null,
    val playlistNameKey: String? = null,
    val playlistNameIndex: String? = null,
    val playlistNameKanaOrder: String? = null,
    val mediaType: Int = 0,
    val codec: Int = 0,
    val channel: Int = 0,
    val samplingrate: Int = 0,
    val bitspersample: Int = 0,
    val bitrate: Int = 0,
    val backupId: Int = 0,
    val genreId: Long = 0,
    val composerId: Long = 0,
    val startTime: Int = 0,
    val isVideo: Int = 0,
    val containCoverArtHash: String? = null,
    val scanDate: Long = -1,
    val crossfadeFadeInStartTime: Int? = null,
    val crossfadeFadeOutEndTime: Int? = null,
    val isFavorite: Int = 0,
)

@Entity(tableName = "albums", indices = [Index(value = ["albumKey"], unique = true)])
data class AlbumEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val albumKey: String,
    val albumIndex: String = "",
    val albumKanaOrder: String = "",
    val album: String? = null,
    val normalizedAlbum: String = "",
    val normalizedAlbumKana: String = "",
    val normalizedAlbumAbbreviatedKana: String = "",
    val albumItemType: Int = 10,
)

@Entity(tableName = "artists", indices = [Index(value = ["artistKey"], unique = true)])
data class ArtistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val artistKey: String,
    val artistIndex: String = "",
    val artistKanaOrder: String = "",
    val artist: String? = null,
    val normalizedArtist: String = "",
    val normalizedArtistKana: String = "",
    val normalizedArtistAbbreviatedKana: String = "",
    val artistItemType: Int = 10,
)

@Entity(tableName = "composers", indices = [Index(value = ["nameKey"], unique = true)])
data class ComposerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameKey: String,
    val nameIndex: String = "",
    val nameKanaOrder: String = "",
    val name: String? = null,
    val normalizedName: String = "",
)

@Entity(tableName = "genres", indices = [Index(value = ["nameKey"], unique = true)])
data class GenreEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nameKey: String,
    val nameIndex: String = "",
    val nameKanaOrder: String = "",
    val name: String? = null,
    val normalizedName: String = "",
)

@Entity(tableName = "playlist_entities")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val nameKey: String = "",
    val dateAdded: Long = 0,
    val dateModified: Long = 0,
    val isFavorite: Int = 0,
)

@Entity(tableName = "playlists_map", indices = [Index("playlistId"), Index("mediaId"), Index("playOrder")])
data class PlaylistMapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val playlistId: Long,
    val mediaId: Long,
    val playOrder: Int,
    val backupMemberId: Int = -1,
)

@Entity(tableName = "favorite_tracks", indices = [Index("mediaId")])
data class FavoriteTrackEntity(
    @PrimaryKey val mediaId: Long,
    val addedAt: Long = 0,
    val orderIndex: Int = 0,
)

@Entity(tableName = "favorite_albums")
data class FavoriteAlbumEntity(
    @PrimaryKey val albumId: Long,
    val albumOrder: Int = 0,
)

@Entity(tableName = "favorite_playlists")
data class FavoritePlaylistEntity(
    @PrimaryKey val playlistId: Long,
    val playlistOrder: Int = 0,
)

@Entity(tableName = "cue_sheets")
data class CueSheetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val album: String? = null,
    val albumKey: String? = null,
    val albumIndex: String? = null,
    val albumKanaOrder: String? = null,
    val artist: String? = null,
    val data: String? = null,
    val apeId: Long? = null,
    val apeDateModified: Long? = null,
    val storageUuid: String? = null,
    val dateAdded: Long = 0,
    val dateModified: Long = 0,
)

@Entity(tableName = "cue_sheet_tracks", indices = [Index("cueSheetId")])
data class CueSheetTrackEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mediaId: Long,
    val cueSheetId: Long,
    val trackOrder: Int,
)

@Entity(tableName = "folder_tree")
data class FolderTreeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ancestor: Long,
    val descendant: Long,
    val distance: Int,
)

@Entity(tableName = "play_queue")
data class PlayQueueEntity(
    @PrimaryKey val id: Long,
    val mediaId: Long,
    val selectionSourceId: Long = 0,
)

@Entity(tableName = "play_queue_original_order")
data class PlayQueueOriginalOrderEntity(
    @PrimaryKey val id: Long,
    val originalOrder: Int,
)

@Entity(tableName = "play_queue_play_order")
data class PlayQueuePlayOrderEntity(
    @PrimaryKey val id: Long,
    val playOrder: Int,
)

@Entity(tableName = "thumbnails")
data class ThumbnailEntity(
    @PrimaryKey val mediaId: Long,
    val parent: Long = 0,
    val hash: String? = null,
    val folderJacketId: Int = -1,
)
