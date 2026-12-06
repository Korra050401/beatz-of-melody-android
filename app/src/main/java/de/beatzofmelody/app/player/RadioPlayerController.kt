package de.beatzofmelody.app.player

import android.content.ComponentName
import android.content.Context
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import de.beatzofmelody.app.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val volume: Float = 0.85f,
    val isMuted: Boolean = false,
    val statusText: String = "BEREIT",
    val errorMessage: String? = null
)

class RadioPlayerController(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("bom_prefs", Context.MODE_PRIVATE)

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var pendingPlay: Boolean = false
    private var lastNonZeroVolume: Float = prefs.getFloat("volume", 0.85f).coerceIn(0.05f, 1f)
    private var currentTitle: String = "Beatz of Melody"
    private var currentArtist: String = "Live-Stream"

    private val _state = MutableStateFlow(
        PlayerUiState(
            volume = prefs.getFloat("volume", 0.85f).coerceIn(0f, 1f),
            isMuted = prefs.getFloat("volume", 0.85f) <= 0.001f
        )
    )
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncPlayerState()
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            syncPlayerState()
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    statusText = "STREAM NICHT ERREICHBAR",
                    errorMessage = "Der Livestream konnte nicht verbunden werden. Bitte erneut versuchen."
                )
            }
        }
    }

    fun connect() {
        if (controllerFuture != null) return
        val token = SessionToken(appContext, ComponentName(appContext, RadioPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        controllerFuture = future
        future.addListener(
            {
                runCatching { future.get() }.onSuccess { controller ->
                    mediaController = controller
                    controller.addListener(playerListener)
                    controller.volume = if (_state.value.isMuted) 0f else _state.value.volume
                    if (pendingPlay) {
                        pendingPlay = false
                        startLiveStream(controller)
                    } else {
                        syncPlayerState()
                    }
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
    }

    fun togglePlayStop() {
        val controller = mediaController ?: run {
            pendingPlay = true
            _state.update { it.copy(isBuffering = true, statusText = "VERBINDET…", errorMessage = null) }
            connect()
            return
        }
        if (controller.isPlaying || controller.playbackState == Player.STATE_BUFFERING) {
            pendingPlay = false
            controller.stop()
            controller.clearMediaItems()
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    statusText = "GESTOPPT",
                    errorMessage = null
                )
            }
        } else {
            startLiveStream(controller)
        }
    }

    private fun startLiveStream(controller: MediaController) {
        val streamUri = "${BuildConfig.STREAM_URL}?_t=${System.currentTimeMillis()}"
        val metadata = MediaMetadata.Builder()
            .setTitle(currentTitle)
            .setArtist(currentArtist)
            .setStation("Beatz of Melody")
            .build()
        val mediaItem = MediaItem.Builder()
            .setUri(streamUri)
            .setMediaMetadata(metadata)
            .build()
        controller.volume = if (_state.value.isMuted) 0f else _state.value.volume
        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
        _state.update {
            it.copy(
                isBuffering = true,
                statusText = "VERBINDET…",
                errorMessage = null
            )
        }
    }

    fun updateNowPlayingMetadata(title: String, artist: String) {
        val cleanTitle = title.ifBlank { "Beatz of Melody" }
        val cleanArtist = artist.ifBlank { "Live-Stream" }
        if (cleanTitle == currentTitle && cleanArtist == currentArtist) return
        currentTitle = cleanTitle
        currentArtist = cleanArtist

        val controller = mediaController ?: return
        if (controller.mediaItemCount > 0) {
            val current = controller.currentMediaItem ?: return
            val updated = current.buildUpon()
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(cleanTitle)
                        .setArtist(cleanArtist)
                        .setStation("Beatz of Melody")
                        .build()
                )
                .build()
            controller.replaceMediaItem(0, updated)
        }
    }

    fun setVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        if (clamped > 0.01f) {
            lastNonZeroVolume = clamped
        }
        prefs.edit().putFloat("volume", clamped).apply()
        mediaController?.volume = clamped
        _state.update {
            it.copy(
                volume = clamped,
                isMuted = clamped <= 0.001f
            )
        }
    }

    fun toggleMute() {
        if (_state.value.isMuted || _state.value.volume <= 0.001f) {
            setVolume(lastNonZeroVolume.coerceAtLeast(0.5f))
        } else {
            setVolume(0f)
        }
    }

    private fun syncPlayerState() {
        val controller = mediaController ?: return
        val buffering = controller.playbackState == Player.STATE_BUFFERING
        val playing = controller.isPlaying
        val status = when {
            playing -> "LIVE"
            buffering -> "PUFFERN…"
            else -> if (_state.value.statusText == "STREAM NICHT ERREICHBAR") "STREAM NICHT ERREICHBAR" else "BEREIT"
        }
        _state.update {
            it.copy(
                isPlaying = playing,
                isBuffering = buffering,
                statusText = status,
                errorMessage = if (playing) null else it.errorMessage
            )
        }
    }

    fun release() {
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        controllerFuture = null
        mediaController = null
    }
}
