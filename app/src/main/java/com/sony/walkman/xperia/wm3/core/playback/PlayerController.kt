package com.sony.walkman.xperia.wm3.core.playback

import android.content.Context
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.sony.walkman.xperia.wm3.core.data.ContentsRepository
import com.sony.walkman.xperia.wm3.core.data.RepeatMode
import com.sony.walkman.xperia.wm3.core.data.db.MediaDatabase
import com.sony.walkman.xperia.wm3.core.data.db.PlayQueueEntity
import com.sony.walkman.xperia.wm3.core.data.db.PlayQueueOriginalOrderEntity
import com.sony.walkman.xperia.wm3.core.data.db.PlayQueuePlayOrderEntity
import com.sony.walkman.xperia.wm3.core.data.db.TrackEntity
import com.sony.walkman.xperia.wm3.core.data.prefs.AppPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class PlayerUiState(
    val track: TrackEntity? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val shuffleMode: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val queue: List<TrackEntity> = emptyList(),
    val queueIndex: Int = -1,
    val isDacMode: Boolean = false,
    val playbackRange: com.sony.walkman.xperia.wm3.core.data.PlaybackRange = com.sony.walkman.xperia.wm3.core.data.PlaybackRange.ALL,
)

class PlayerController private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val db = MediaDatabase.get(appContext)
    private val prefs = AppPreferences(appContext)
    private val repo = ContentsRepository(db, prefs)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state

    private var player: ExoPlayer? = null
    private var pendingPlay: Pair<List<TrackEntity>, Int>? = null
    private var ensureStarted = false
    private val queue: MutableList<TrackEntity> = mutableListOf()
    private var currentIndex: Int = -1
    private var positionPoller: JobHandle? = null

    private class JobHandle(val job: kotlinx.coroutines.Job)

    init {
        scope.launch {
            restoreState()
            _state.value = _state.value.copy(
                shuffleMode = prefs.shuffleMode,
                repeatMode = RepeatMode.entries.getOrElse(prefs.repeatMode) { RepeatMode.OFF },
            )
        }
    }

    private fun ensureService() {
        if (!ensureStarted) {
            ensureStarted = true
            val intent = android.content.Intent(appContext, PlaybackService::class.java)
            appContext.startService(intent)
        }
    }

    fun attach(exo: ExoPlayer) {
        player = exo
        val pending = pendingPlay
        pendingPlay = null
        exo.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.value = _state.value.copy(isPlaying = isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    scope.launch { handleTrackEnded() }
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                scope.launch { syncCurrentFromPlayer() }
            }

            override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
                _state.value = _state.value.copy(positionMs = newPosition.positionMs)
            }
        })
        positionPoller?.job?.cancel()
        positionPoller = JobHandle(scope.launch {
            while (true) {
                val p = player
                if (p != null) {
                    val duration = if (p.duration == C.TIME_UNSET) 0L else p.duration
                    _state.value = _state.value.copy(
                        positionMs = p.currentPosition,
                        durationMs = duration,
                        isPlaying = p.isPlaying,
                    )
                }
                kotlinx.coroutines.delay(250)
            }
        })
        scope.launch { restoreState() }
        if (pending != null) {
            play(pending.first, pending.second)
        }
    }

    fun detach() {
        positionPoller?.job?.cancel()
        positionPoller = null
        player = null
    }

    private fun toMediaItem(track: TrackEntity): MediaItem {
        val uri = track.data.substringBefore("#cue=")
        val builder = MediaItem.Builder()
            .setMediaId(track.id.toString())
            .setUri(uri)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(track.title ?: track.displayName)
                    .build()
            )
        // CUE sheet tracks carry a start time (seconds) and a clipped duration
        if (track.startTime > 0) {
            val endMs = (track.startTime * 1000L) + track.duration
            builder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(track.startTime * 1000L)
                    .setEndPositionMs(endMs)
                    .build()
            )
        }
        return builder.build()
    }

    fun play(tracks: List<TrackEntity>, startIndex: Int) {
        val p = player
        if (p == null) {
            pendingPlay = tracks to startIndex
            ensureService()
            return
        }
        queue.clear()
        queue.addAll(tracks)
        currentIndex = startIndex.coerceIn(0, (queue.size - 1).coerceAtLeast(0))
        p.setMediaItems(queue.map { toMediaItem(it) }, currentIndex, 0L)
        p.prepare()
        p.playWhenReady = true
        updateStateFromQueue()
        persistQueue()
    }

    fun playNext(track: TrackEntity) {
        val p = player ?: run { ensureService(); return }
        val insertAt = (currentIndex + 1).coerceIn(0, queue.size)
        queue.add(insertAt, track)
        val items = queue.map { toMediaItem(it) }
        p.setMediaItems(items, currentIndex.coerceAtLeast(0), p.currentPosition.coerceAtLeast(0))
        p.prepare()
        updateQueueState()
        persistQueue()
    }

    fun addToQueue(track: TrackEntity) {
        val p = player ?: run { ensureService(); return }
        queue.add(track)
        val items = queue.map { toMediaItem(it) }
        p.setMediaItems(items, currentIndex.coerceAtLeast(0), p.currentPosition.coerceAtLeast(0))
        if (p.mediaItemCount == 0) {
            currentIndex = 0
            p.prepare()
            p.playWhenReady = true
        }
        updateQueueState()
        persistQueue()
    }

    fun replaceQueueAndPlay(track: TrackEntity) {
        play(listOf(track), 0)
    }

    fun playQueueIndex(index: Int) {
        val p = player ?: run { ensureService(); return }
        if (index !in queue.indices) return
        currentIndex = index
        p.seekTo(index, 0L)
        p.playWhenReady = true
        updateStateFromQueue()
        persistQueue()
    }

    fun removeFromQueue(index: Int) {
        if (index !in queue.indices) return
        val p = player ?: run { ensureService(); return }
        queue.removeAt(index)
        if (queue.isEmpty()) {
            currentIndex = -1
            p.clearMediaItems()
            _state.value = _state.value.copy(track = null, queue = emptyList(), queueIndex = -1, isPlaying = false)
            persistQueue()
            return
        }
        if (index < currentIndex) currentIndex--
        if (currentIndex >= queue.size) currentIndex = queue.size - 1
        val wasPlaying = p.isPlaying
        p.setMediaItems(queue.map { toMediaItem(it) }, currentIndex.coerceAtLeast(0), 0L)
        p.prepare()
        p.playWhenReady = wasPlaying
        updateStateFromQueue()
        persistQueue()
    }

    fun moveQueueItem(from: Int, to: Int) {
        if (from !in queue.indices || to !in queue.indices || from == to) return
        val item = queue.removeAt(from)
        queue.add(to, item)
        val currentTrack = _state.value.track
        currentIndex = queue.indexOfFirst { it.id == currentTrack?.id }
        val p = player ?: run { updateQueueState(); persistQueue(); return }
        p.setMediaItems(queue.map { toMediaItem(it) }, currentIndex.coerceIn(0, queue.size - 1), 0L)
        p.prepare()
        updateQueueState()
        persistQueue()
    }

    fun setPlaybackRange(range: com.sony.walkman.xperia.wm3.core.data.PlaybackRange) {
        _state.value = _state.value.copy(playbackRange = range)
    }

    private fun updateQueueState() {
        _state.value = _state.value.copy(queue = queue.toList(), queueIndex = currentIndex)
    }

    fun playAll(shuffle: Boolean = false) {
        scope.launch {
            val tracks = repo.observeTracks().first()
            if (tracks.isNotEmpty()) {
                setShuffle(shuffle)
                play(tracks.shuffled().takeIf { shuffle } ?: tracks, 0)
            }
        }
    }

    fun togglePlayPause() {
        val p = player
        if (p == null) {
            ensureService()
            return
        }
        if (p.isPlaying) p.pause() else {
            if (p.mediaItemCount == 0 && queue.isNotEmpty()) {
                p.setMediaItems(queue.map { toMediaItem(it) }, currentIndex.coerceAtLeast(0), 0L)
                p.prepare()
            }
            p.play()
        }
    }

    fun pause() { player?.pause() }
    fun resume() { player?.play() }

    fun next() {
        val p = player ?: return
        if (currentIndex < queue.lastIndex) {
            currentIndex++
            p.seekTo(currentIndex, 0L)
            p.playWhenReady = true
            updateStateFromQueue()
            persistQueue()
        }
    }

    fun previous() {
        val p = player ?: return
        if (p.currentPosition > 3000) {
            p.seekTo(0L)
            return
        }
        if (currentIndex > 0) {
            currentIndex--
            p.seekTo(currentIndex, 0L)
            p.playWhenReady = true
            updateStateFromQueue()
            persistQueue()
        }
    }

    fun seekTo(ms: Long) {
        player?.seekTo(ms.coerceAtLeast(0))
        _state.value = _state.value.copy(positionMs = ms.coerceAtLeast(0))
    }

    fun setShuffle(enabled: Boolean) {
        prefs.shuffleMode = enabled
        if (enabled && queue.isNotEmpty()) {
            val current = queue.getOrNull(currentIndex)
            val shuffled = queue.shuffled().toMutableList()
            if (current != null) {
                val idx = shuffled.indexOf(current)
                if (idx >= 0) {
                    shuffled.removeAt(idx)
                    shuffled.add(0, current)
                    currentIndex = 0
                }
            }
            queue.clear()
            queue.addAll(shuffled)
            val p = player
            if (p != null) {
                val pos = if (p.duration == C.TIME_UNSET) 0L else p.currentPosition
                p.setMediaItems(queue.map { toMediaItem(it) }, currentIndex.coerceAtLeast(0), pos)
                p.prepare()
                p.playWhenReady = _state.value.isPlaying
            }
        }
        _state.value = _state.value.copy(shuffleMode = enabled)
        persistQueue()
    }

    fun toggleShuffle() = setShuffle(!_state.value.shuffleMode)

    fun setRepeat(mode: RepeatMode) {
        prefs.repeatMode = mode.ordinal
        applyRepeatMode()
        _state.value = _state.value.copy(repeatMode = mode)
    }

    fun cycleRepeat() {
        val next = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        setRepeat(next)
    }

    private fun applyRepeatMode() {
        val p = player ?: return
        p.repeatMode = when (_state.value.repeatMode) {
            RepeatMode.OFF -> Player.REPEAT_MODE_OFF
            RepeatMode.ALL -> Player.REPEAT_MODE_ALL
            RepeatMode.ONE -> Player.REPEAT_MODE_ONE
        }
    }

    fun toggleFavorite() {
        val track = _state.value.track ?: return
        scope.launch {
            repo.toggleFavorite(track)
            val updated = db.trackDao().getById(track.id)
            if (updated != null) _state.value = _state.value.copy(track = updated)
        }
    }

    private suspend fun handleTrackEnded() {
        if (_state.value.repeatMode == RepeatMode.ALL) {
            val p = player ?: return
            val next = if (currentIndex + 1 >= queue.size) 0 else currentIndex + 1
            currentIndex = next
            p.seekTo(next, 0L)
            p.play()
            updateStateFromQueue()
            persistQueue()
        }
    }

    private suspend fun syncCurrentFromPlayer() {
        val p = player ?: return
        val mediaId = p.currentMediaItem?.mediaId?.toLongOrNull()
        if (mediaId != null) {
            val idx = queue.indexOfFirst { it.id == mediaId }
            if (idx >= 0) currentIndex = idx
            val track = db.trackDao().getById(mediaId)
            _state.value = _state.value.copy(track = track, queueIndex = currentIndex)
        }
        _state.value = _state.value.copy(isPlaying = p.isPlaying)
        if (currentIndex >= 0) persistQueue()
    }

    private fun updateStateFromQueue() {
        val track = queue.getOrNull(currentIndex)
        _state.value = _state.value.copy(
            track = track,
            queue = queue.toList(),
            queueIndex = currentIndex,
            shuffleMode = prefs.shuffleMode,
            repeatMode = RepeatMode.entries.getOrElse(prefs.repeatMode) { RepeatMode.OFF },
            isDacMode = false,
        )
        track?.let { scope.launch { db.trackDao().setLastPlayed(it.id, System.currentTimeMillis()) } }
    }

    private fun persistQueue() {
        val snapshot = queue.toList()
        val index = currentIndex
        scope.launch(Dispatchers.IO) {
            val dao = db.queueDao()
            dao.clearQueue()
            dao.clearOriginalOrder()
            dao.clearPlayOrder()
            dao.insertAll(snapshot.mapIndexed { i, t -> PlayQueueEntity(i.toLong(), t.id, 0) })
            dao.insertOriginalOrder(snapshot.mapIndexed { i, _ -> PlayQueueOriginalOrderEntity(i.toLong(), i) })
            dao.insertPlayOrder(snapshot.mapIndexed { i, _ -> PlayQueuePlayOrderEntity(i.toLong(), i) })
            prefs.queueIndex = index
        }
    }

    private suspend fun restoreState() {
        if (queue.isNotEmpty()) return
        val saved = db.queueDao().getQueue()
        if (saved.isEmpty()) return
        val tracks = saved.mapNotNull { db.trackDao().getById(it.mediaId) }
        if (tracks.isEmpty()) return
        val index = prefs.queueIndex.coerceIn(0, tracks.lastIndex)
        queue.clear()
        queue.addAll(tracks)
        currentIndex = index
        _state.value = _state.value.copy(
            queue = tracks,
            queueIndex = index,
            track = tracks[index],
            shuffleMode = prefs.shuffleMode,
            repeatMode = RepeatMode.entries.getOrElse(prefs.repeatMode) { RepeatMode.OFF },
        )
    }

    companion object {
        @Volatile private var instance: PlayerController? = null
        fun get(context: Context): PlayerController =
            instance ?: synchronized(this) {
                instance ?: PlayerController(context).also { instance = it }
            }
    }
}
