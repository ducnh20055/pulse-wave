@file:OptIn(androidx.media3.common.util.UnstableApi::class)

package com.example.pulsewave.audio

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.example.pulsewave.MainActivity
import com.example.pulsewave.R
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import com.example.pulsewave.data.PulseWaveMusicRepository
import com.example.pulsewave.data.Song
import com.example.pulsewave.data.SongSourceType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AudioPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val progress: Float = 0f,
    val activeIndex: Int = -1,
    val currentSong: Song? = null,
    val playbackState: Int = Player.STATE_IDLE,
    val hasPlayableAudio: Boolean = false,
    val isShuffleEnabled: Boolean = false,
    val repeatMode: Int = Player.REPEAT_MODE_OFF,
    val playbackSpeed: Float = 1.0f,
    val fallbackNotice: String? = null
)

class PulseWaveAudioManager(
    context: Context,
    private val repository: PulseWaveMusicRepository
) {
    private val appContext = context.applicationContext
    private val managerScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val audioAttributes = AudioAttributes.Builder()
        .setUsage(C.USAGE_MEDIA)
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .build()

    private val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            64_000,
            128_000,
            3_000,
            6_000
        )
        .setPrioritizeTimeOverSizeThresholds(true)
        .build()

    private val renderersFactory = DefaultRenderersFactory(appContext).apply {
        setExtensionRendererMode(DefaultRenderersFactory.EXTENSION_RENDERER_MODE_OFF)
        setEnableAudioFloatOutput(true)
    }

    private val dataSourceFactory = androidx.media3.datasource.DefaultHttpDataSource.Factory()
        .setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
        .setConnectTimeoutMs(15_000)
        .setReadTimeoutMs(15_000)
        .setAllowCrossProtocolRedirects(true)

    private val mediaSourceFactory = androidx.media3.exoplayer.source.DefaultMediaSourceFactory(dataSourceFactory)

    private val exoPlayer: ExoPlayer = ExoPlayer.Builder(appContext, renderersFactory)
        .setMediaSourceFactory(mediaSourceFactory)
        .setAudioAttributes(audioAttributes, true)
        .setHandleAudioBecomingNoisy(true)
        .setLoadControl(loadControl)
        .build()

    private val mediaSession: MediaSession? = try {
        MediaSession.Builder(appContext, exoPlayer).build()
    } catch (_: Exception) {
        null
    }

    private val _playbackState = MutableStateFlow(AudioPlaybackState())
    val playbackState: StateFlow<AudioPlaybackState> = _playbackState.asStateFlow()

    private var queueSongs: List<Song> = emptyList()
    private var activeQueueIndex: Int = -1
    private var resolveJob: Job? = null
    private var progressPollingJob: Job? = null
    private var hasAttemptedStreamRetryForCurrent = false
    private var consecutiveFailures = 0
    private var isReleased = false

    private val broadcastReceiver = object : android.content.BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                "com.example.pulsewave.PREV" -> previous()
                "com.example.pulsewave.PLAY" -> {
                    if (!exoPlayer.isPlaying) exoPlayer.play()
                }
                "com.example.pulsewave.PAUSE" -> {
                    if (exoPlayer.isPlaying) exoPlayer.pause()
                }
                "com.example.pulsewave.NEXT" -> next()
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncPlayerState()
            val currentSong = _playbackState.value.currentSong
            if (isPlaying && currentSong != null) {
                consecutiveFailures = 0
                startProgressPolling()
                showMediaNotification(currentSong, true)
            } else {
                stopProgressPolling()
                if (currentSong != null) {
                    showMediaNotification(currentSong, false)
                } else {
                    cancelMediaNotification()
                }
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            when (playbackState) {
                Player.STATE_READY -> {
                    consecutiveFailures = 0
                    val format = exoPlayer.audioFormat
                    if (format != null) {
                        android.util.Log.d("PulseWaveAudio", "Audio Ready Format -> mime: ${format.sampleMimeType}, sampleRate: ${format.sampleRate}, channels: ${format.channelCount}")
                    }
                    syncPlayerState()
                }
                Player.STATE_ENDED -> {
                    stopProgressPolling()
                    if (exoPlayer.repeatMode == Player.REPEAT_MODE_ONE) {
                        exoPlayer.seekTo(0L)
                        exoPlayer.play()
                    } else if (queueSongs.size > 1 || _playbackState.value.repeatMode == Player.REPEAT_MODE_ALL) {
                        next()
                    } else {
                        val duration = resolveDurationMs()
                        _playbackState.update { state ->
                            state.copy(
                                isPlaying = false,
                                isBuffering = false,
                                playbackState = Player.STATE_ENDED,
                                currentPositionMs = duration,
                                durationMs = duration,
                                progress = if (duration > 0L) 1f else 0f
                            )
                        }
                    }
                }
                else -> syncPlayerState()
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            stopProgressPolling()
            handlePlaybackError()
        }
    }

    init {
        exoPlayer.addListener(playerListener)
        exoPlayer.playbackParameters = PlaybackParameters(1.0f, 1.0f)
        try {
            val filter = android.content.IntentFilter().apply {
                addAction("com.example.pulsewave.PREV")
                addAction("com.example.pulsewave.PLAY")
                addAction("com.example.pulsewave.PAUSE")
                addAction("com.example.pulsewave.NEXT")
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                appContext.registerReceiver(broadcastReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
            } else {
                appContext.registerReceiver(broadcastReceiver, filter)
            }
        } catch (_: Exception) {}
    }

    fun playQueue(
        songs: List<Song>,
        startIndex: Int = 0,
        autoPlay: Boolean = true
    ) {
        if (isReleased || songs.isEmpty()) return

        val safeIndex = startIndex.coerceIn(0, songs.lastIndex)
        queueSongs = songs
        activeQueueIndex = safeIndex
        consecutiveFailures = 0

        if (!autoPlay) {
            resolveJob?.cancel()
            stopProgressPolling()
            val selected = songs[safeIndex]
            _playbackState.update { state ->
                state.copy(
                    isPlaying = false,
                    isBuffering = false,
                    currentPositionMs = 0L,
                    durationMs = selected.durationMs,
                    progress = 0f,
                    activeIndex = safeIndex,
                    currentSong = selected,
                    hasPlayableAudio = false,
                    fallbackNotice = null
                )
            }
            return
        }

        loadAndPlayAtIndex(safeIndex)
    }

    fun updateQueueMetadata(songs: List<Song>) {
        if (songs.isEmpty()) return
        val currentId = _playbackState.value.currentSong?.id
        queueSongs = songs
        if (currentId != null) {
            val foundIndex = songs.indexOfFirst { it.id == currentId }
            if (foundIndex >= 0) {
                activeQueueIndex = foundIndex
            }
        }
    }

    fun togglePlayPause() {
        if (isReleased) return

        val state = _playbackState.value
        val activeSong = state.currentSong
        if (!state.hasPlayableAudio && activeSong != null) {
            if (resolveJob?.isActive != true) {
                val targetIndex = if (activeQueueIndex in queueSongs.indices) {
                    activeQueueIndex
                } else {
                    queueSongs = listOf(activeSong)
                    0
                }
                loadAndPlayAtIndex(targetIndex)
            }
            return
        }

        when {
            exoPlayer.isPlaying -> exoPlayer.pause()
            exoPlayer.playbackState == Player.STATE_ENDED -> {
                exoPlayer.seekTo(0L)
                exoPlayer.play()
            }
            exoPlayer.playbackState == Player.STATE_IDLE -> {
                exoPlayer.prepare()
                exoPlayer.play()
            }
            else -> exoPlayer.play()
        }
    }

    fun seekToFraction(fraction: Float) {
        if (isReleased) return
        val clamped = fraction.coerceIn(0f, 1f)

        if (!_playbackState.value.hasPlayableAudio) {
            val duration = _playbackState.value.durationMs.coerceAtLeast(1L)
            val newPosition = (duration * clamped).toLong()
            _playbackState.update { state ->
                state.copy(
                    currentPositionMs = newPosition,
                    progress = clamped
                )
            }
            return
        }

        val duration = resolveDurationMs()
        if (duration > 0L) {
            val targetMs = (duration * clamped).toLong()
            exoPlayer.seekTo(targetMs)
            _playbackState.update { state ->
                state.copy(
                    currentPositionMs = targetMs,
                    durationMs = duration,
                    progress = clamped
                )
            }
        }
    }

    fun next() {
        if (isReleased || queueSongs.isEmpty()) return
        val nextIndex = computeNextIndex()
        loadAndPlayAtIndex(nextIndex)
    }

    fun previous() {
        if (isReleased || queueSongs.isEmpty()) return
        if (_playbackState.value.hasPlayableAudio && exoPlayer.currentPosition > RESTART_THRESHOLD_MS) {
            exoPlayer.seekTo(0L)
            if (!exoPlayer.isPlaying) {
                exoPlayer.play()
            }
            syncPlayerState()
            return
        }
        val prevIndex = if (activeQueueIndex <= 0) {
            queueSongs.lastIndex
        } else {
            activeQueueIndex - 1
        }
        loadAndPlayAtIndex(prevIndex)
    }

    fun setShuffleEnabled(enabled: Boolean) {
        if (isReleased) return
        exoPlayer.shuffleModeEnabled = enabled
        _playbackState.update { it.copy(isShuffleEnabled = enabled) }
    }

    fun toggleRepeatMode(): Int {
        if (isReleased) return Player.REPEAT_MODE_OFF
        val nextMode = when (_playbackState.value.repeatMode) {
            Player.REPEAT_MODE_OFF -> Player.REPEAT_MODE_ALL
            Player.REPEAT_MODE_ALL -> Player.REPEAT_MODE_ONE
            else -> Player.REPEAT_MODE_OFF
        }
        exoPlayer.repeatMode = if (nextMode == Player.REPEAT_MODE_ONE) {
            Player.REPEAT_MODE_ONE
        } else {
            Player.REPEAT_MODE_OFF
        }
        _playbackState.update { it.copy(repeatMode = nextMode) }
        return nextMode
    }

    fun setPlaybackSpeed(speed: Float) {
        if (isReleased) return
        val clamped = speed.coerceIn(0.25f, 3.0f)
        android.util.Log.d("PulseWaveAudio", "setPlaybackSpeed -> speed: $clamped")
        exoPlayer.playbackParameters = PlaybackParameters(clamped, 1.0f)
        _playbackState.update { it.copy(playbackSpeed = clamped) }
    }

    fun clearFallbackNotice() {
        _playbackState.update { it.copy(fallbackNotice = null) }
    }

    fun release() {
        if (isReleased) return
        isReleased = true
        resolveJob?.cancel()
        stopProgressPolling()
        try {
            appContext.unregisterReceiver(broadcastReceiver)
        } catch (_: Exception) {}
        exoPlayer.removeListener(playerListener)
        mediaSession?.release()
        exoPlayer.release()
        managerScope.cancel()
    }

    private fun loadAndPlayAtIndex(index: Int) {
        if (isReleased || index !in queueSongs.indices) return

        resolveJob?.cancel()
        stopProgressPolling()

        activeQueueIndex = index
        hasAttemptedStreamRetryForCurrent = false
        val targetSong = queueSongs[index]

        exoPlayer.pause()
        exoPlayer.stop()
        exoPlayer.clearMediaItems()

        _playbackState.update { state ->
            state.copy(
                isPlaying = false,
                isBuffering = true,
                currentPositionMs = 0L,
                durationMs = targetSong.durationMs,
                progress = 0f,
                activeIndex = index,
                currentSong = targetSong,
                hasPlayableAudio = false,
                fallbackNotice = null
            )
        }

        resolveJob = managerScope.launch {
            val resolvedSong = withContext(Dispatchers.IO) {
                repository.resolvePlayableSong(targetSong)
            }
            if (isReleased || activeQueueIndex != index) return@launch

            replaceQueueItem(index, resolvedSong)

            val streamUrl = resolvedSong.streamUrl
            if (streamUrl.isNullOrBlank()) {
                consecutiveFailures++
                _playbackState.update { state ->
                    state.copy(
                        isPlaying = false,
                        isBuffering = false,
                        currentSong = resolvedSong,
                        durationMs = resolvedSong.durationMs,
                        hasPlayableAudio = false,
                        fallbackNotice = "Không kết nối được /api/stream cho \"${resolvedSong.title}\""
                    )
                }
                return@launch
            }

            val notice = when (resolvedSong.sourceType) {
                SongSourceType.DEEZER_FALLBACK -> "Đang phát bản xem trước 30s (Deezer) cho \"${resolvedSong.title}\""
                SongSourceType.LOCAL_FALLBACK -> "Đang phát bản nghe thử (Fallback) cho \"${resolvedSong.title}\""
                else -> null
            }

            playResolvedSong(resolvedSong, index, notice)
        }
    }

    private fun handlePlaybackError() {
        val currentSong = _playbackState.value.currentSong ?: return
        val currentIndex = activeQueueIndex

        if (!hasAttemptedStreamRetryForCurrent) {
            hasAttemptedStreamRetryForCurrent = true
            _playbackState.update { it.copy(isBuffering = true, isPlaying = false) }

            resolveJob?.cancel()
            resolveJob = managerScope.launch {
                val retriedSong = withContext(Dispatchers.IO) {
                    repository.resolvePlayableSong(currentSong.copy(streamUrl = null))
                }
                if (isReleased || activeQueueIndex != currentIndex) return@launch

                if (!retriedSong.streamUrl.isNullOrBlank()) {
                    replaceQueueItem(currentIndex, retriedSong)
                    val notice = when (retriedSong.sourceType) {
                        SongSourceType.DEEZER_FALLBACK -> "Đang phát bản xem trước 30s (Deezer) cho \"${retriedSong.title}\""
                        SongSourceType.LOCAL_FALLBACK -> "Đang phát bản nghe thử (Fallback) cho \"${retriedSong.title}\""
                        else -> null
                    }
                    playResolvedSong(
                        song = retriedSong,
                        index = currentIndex,
                        notice = notice
                    )
                } else {
                    advanceAfterFailure(currentSong)
                }
            }
        } else {
            advanceAfterFailure(currentSong)
        }
    }

    private fun advanceAfterFailure(failedSong: Song) {
        consecutiveFailures++
        if (queueSongs.size > 1 && consecutiveFailures < MAX_CONSECUTIVE_FAILURES) {
            val nextIndex = computeNextIndex()
            loadAndPlayAtIndex(nextIndex)
        } else {
            _playbackState.update { state ->
                state.copy(
                    isPlaying = false,
                    isBuffering = false,
                    hasPlayableAudio = false,
                    fallbackNotice = "Không thể phát \"${failedSong.title}\". Đã chuyển hoặc dừng phát."
                )
            }
        }
    }

    private fun playResolvedSong(
        song: Song,
        index: Int,
        notice: String?
    ) {
        val mediaItem = buildMediaItem(song)
        val currentSpeed = _playbackState.value.playbackSpeed.coerceIn(0.25f, 3.0f)
        android.util.Log.d("PulseWaveAudio", "playResolvedSong -> title: ${song.title}, streamUrl: ${song.streamUrl}, playbackSpeed: $currentSpeed")
        exoPlayer.playbackParameters = PlaybackParameters(currentSpeed, 1.0f)
        exoPlayer.setMediaItem(mediaItem, 0L)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
        exoPlayer.play()

        _playbackState.update { state ->
            state.copy(
                isPlaying = true,
                isBuffering = true,
                currentPositionMs = 0L,
                durationMs = song.durationMs,
                progress = 0f,
                activeIndex = index,
                currentSong = song,
                hasPlayableAudio = true,
                fallbackNotice = notice
            )
        }
    }

    private fun replaceQueueItem(index: Int, updatedSong: Song) {
        if (index !in queueSongs.indices) return
        val mutable = queueSongs.toMutableList()
        mutable[index] = updatedSong
        queueSongs = mutable
    }

    private fun computeNextIndex(): Int {
        if (queueSongs.size <= 1) return 0
        return if (_playbackState.value.isShuffleEnabled) {
            queueSongs.indices.filter { it != activeQueueIndex }.random()
        } else {
            (activeQueueIndex + 1) % queueSongs.size
        }
    }

    private fun buildMediaItem(song: Song): MediaItem {
        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setAlbumTitle(song.album)

        if (song.thumbnailUrl.isNotBlank()) {
            metadataBuilder.setArtworkUri(Uri.parse(song.thumbnailUrl))
        }

        return MediaItem.Builder()
            .setMediaId(song.id)
            .setUri(Uri.parse(song.streamUrl.orEmpty()))
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    private fun startProgressPolling() {
        if (progressPollingJob?.isActive == true) return
        progressPollingJob = managerScope.launch {
            while (isActive && !isReleased) {
                syncPlayerState()
                delay(PROGRESS_POLL_INTERVAL_MS)
            }
        }
    }

    private fun stopProgressPolling() {
        progressPollingJob?.cancel()
        progressPollingJob = null
    }

    private fun syncPlayerState() {
        if (isReleased || !_playbackState.value.hasPlayableAudio) return

        val duration = resolveDurationMs()
        val position = exoPlayer.currentPosition.coerceAtLeast(0L)
        val clampedPos = if (duration > 0L) position.coerceAtMost(duration) else position
        val progress = if (duration > 0L) {
            (clampedPos.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }

        _playbackState.update { state ->
            state.copy(
                isPlaying = exoPlayer.isPlaying,
                isBuffering = exoPlayer.playbackState == Player.STATE_BUFFERING,
                currentPositionMs = clampedPos,
                durationMs = duration,
                progress = progress,
                playbackState = exoPlayer.playbackState
            )
        }
    }

    private fun resolveDurationMs(): Long {
        val exoDuration = exoPlayer.duration
        if (exoDuration != C.TIME_UNSET && exoDuration > 0L) {
            return exoDuration
        }
        return _playbackState.value.currentSong?.durationMs?.coerceAtLeast(1_000L) ?: 180_000L
    }

    private fun showMediaNotification(song: Song, isPlaying: Boolean) {
        try {
            val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "pulsewave_media_channel"

            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                val channel = NotificationChannel(channelId, "PulseWave Media Playback", NotificationManager.IMPORTANCE_LOW).apply {
                    description = "Media playback controls"
                    setShowBadge(false)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val intent = Intent(appContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                appContext, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val prevIntent = PendingIntent.getBroadcast(
                appContext, 101, Intent("com.example.pulsewave.PREV").setPackage(appContext.packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val playPauseActionName = if (isPlaying) "com.example.pulsewave.PAUSE" else "com.example.pulsewave.PLAY"
            val playPauseIntent = PendingIntent.getBroadcast(
                appContext, 102, Intent(playPauseActionName).setPackage(appContext.packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val nextIntent = PendingIntent.getBroadcast(
                appContext, 103, Intent("com.example.pulsewave.NEXT").setPackage(appContext.packageName),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val playPauseIcon = if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
            val playPauseTitle = if (isPlaying) "Pause" else "Play"

            val builder = NotificationCompat.Builder(appContext, channelId)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle(song.title)
                .setContentText(song.artist)
                .setContentIntent(pendingIntent)
                .setOngoing(isPlaying)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .addAction(android.R.drawable.ic_media_previous, "Previous", prevIntent)
                .addAction(playPauseIcon, playPauseTitle, playPauseIntent)
                .addAction(android.R.drawable.ic_media_next, "Next", nextIntent)
                .setStyle(
                    androidx.media.app.NotificationCompat.MediaStyle()
                        .setShowActionsInCompactView(0, 1, 2)
                )

            notificationManager.notify(1001, builder.build())
        } catch (e: Exception) {
            android.util.Log.e("PulseWaveAudio", "Notification error", e)
        }
    }

    private fun cancelMediaNotification() {
        try {
            val notificationManager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.cancel(1001)
        } catch (_: Exception) {}
    }

    private companion object {
        const val PROGRESS_POLL_INTERVAL_MS = 50L
        const val RESTART_THRESHOLD_MS = 3_000L
        const val MAX_CONSECUTIVE_FAILURES = 2
    }
}
