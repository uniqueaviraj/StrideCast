package com.stridecast.app.media

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import androidx.compose.ui.graphics.Color
import androidx.palette.graphics.Palette
import com.stridecast.app.model.MediaUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

class MediaListenerService : NotificationListenerService() {

    private var sessionManager: MediaSessionManager? = null
    private var attachedController: MediaController? = null

    private val sessionsChangedListener =
        MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            bindBestController(controllers.orEmpty())
        }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishCurrentState(attachedController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishCurrentState(attachedController)
        }

        override fun onSessionDestroyed() {
            refreshFromSystem()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        instance = this
        sessionManager = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
        val component = ComponentName(this, MediaListenerService::class.java)
        runCatching {
            sessionManager?.addOnActiveSessionsChangedListener(sessionsChangedListener, component)
            refreshFromSystem()
        }
    }

    override fun onListenerDisconnected() {
        detachController()
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        instance = null
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        detachController()
        runCatching { sessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener) }
        if (instance === this) instance = null
        super.onDestroy()
    }

    private fun refreshFromSystem() {
        val component = ComponentName(this, MediaListenerService::class.java)
        val controllers = runCatching {
            sessionManager?.getActiveSessions(component).orEmpty()
        }.getOrDefault(emptyList())
        bindBestController(controllers)
    }

    private fun bindBestController(controllers: List<MediaController>) {
        val preferred = controllers.firstOrNull { controller ->
            controller.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers.firstOrNull { controller ->
            controller.metadata != null
        } ?: controllers.firstOrNull()

        if (attachedController?.sessionToken != preferred?.sessionToken) {
            detachController()
            attachedController = preferred
            activeController = preferred
            preferred?.registerCallback(controllerCallback)
        }
        publishCurrentState(preferred)
    }

    private fun detachController() {
        runCatching { attachedController?.unregisterCallback(controllerCallback) }
        attachedController = null
        activeController = null
    }

    private fun publishCurrentState(controller: MediaController?) {
        if (controller == null) {
            _mediaState.value = MediaUiState(hasActiveSession = false)
            return
        }

        val metadata = controller.metadata
        val playback = controller.playbackState

        val title = metadata?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty()
        val artist = metadata?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: ""
        val duration = metadata?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val bitmap: Bitmap? = metadata?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata?.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val artUri: String? = metadata?.getString(MediaMetadata.METADATA_KEY_ALBUM_ART_URI)
            ?: metadata?.getString(MediaMetadata.METADATA_KEY_ART_URI)

        val isPlaying = playback?.state == PlaybackState.STATE_PLAYING
        val position = playback?.position?.coerceAtLeast(0L) ?: 0L
        val speed = playback?.playbackSpeed?.takeIf { it > 0f } ?: 1f
        val updateTime = playback?.lastPositionUpdateTime?.takeIf { it > 0L }
            ?: SystemClock.elapsedRealtime()

        val hasSession = title.isNotBlank() || artist.isNotBlank() || playback != null
        val accent = extractAccentColor(bitmap)
        val sourceApp = formatSourceApp(controller.packageName)

        _mediaState.value = MediaUiState(
            hasActiveSession = hasSession,
            title = title.ifBlank { "Unknown Track" },
            artist = artist.ifBlank { "Unknown Artist" },
            sourceApp = sourceApp,
            durationMs = duration,
            positionMs = position,
            lastPositionMs = position,
            lastPositionUpdateElapsedMs = updateTime,
            playbackSpeed = speed,
            isPlaying = isPlaying,
            artBitmap = bitmap,
            artUri = artUri,
            ambientColor = accent
        )
    }

    private fun formatSourceApp(pkg: String?): String {
        if (pkg.isNullOrBlank()) return ""
        return when {
            pkg.contains("spotify", ignoreCase = true) -> "SPOTIFY"
            pkg.contains("youtube.music", ignoreCase = true) -> "YT MUSIC"
            pkg.contains("youtube", ignoreCase = true) -> "YOUTUBE"
            pkg.contains("apple.android.music", ignoreCase = true) -> "APPLE MUSIC"
            pkg.contains("amazon.mp3", ignoreCase = true) -> "AMAZON MUSIC"
            pkg.contains("gaana", ignoreCase = true) -> "GAANA"
            pkg.contains("jiosaavn", ignoreCase = true) || pkg.contains("saavn", ignoreCase = true) -> "JIOSAAVN"
            pkg.contains("soundcloud", ignoreCase = true) -> "SOUNDCLOUD"
            else -> pkg.substringAfterLast(".").replaceFirstChar { it.titlecase(Locale.getDefault()) }
                .uppercase(Locale.getDefault())
                .take(12)
        }
    }

    companion object {
        private val DEFAULT_ACCENT = Color(0xFF22E3D2)

        private val _mediaState = MutableStateFlow(MediaUiState())
        val mediaState: StateFlow<MediaUiState> = _mediaState.asStateFlow()

        @Volatile
        private var activeController: MediaController? = null

        @Volatile
        private var instance: MediaListenerService? = null

        fun isNotificationAccessEnabled(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ).orEmpty()
            return enabled.contains(context.packageName)
        }

        fun requestRefresh() {
            instance?.refreshFromSystem()
        }

        fun updateAmbientColor(color: Color) {
            _mediaState.value = _mediaState.value.copy(ambientColor = color)
        }

        fun playPause() {
            val controller = activeController ?: return
            val playing = controller.playbackState?.state == PlaybackState.STATE_PLAYING
            if (playing) {
                controller.transportControls.pause()
            } else {
                controller.transportControls.play()
            }
        }

        fun seekTo(positionMs: Long) {
            val safe = positionMs.coerceAtLeast(0L)
            activeController?.transportControls?.seekTo(safe)
            val now = SystemClock.elapsedRealtime()
            _mediaState.value = _mediaState.value.copy(
                positionMs = safe,
                lastPositionMs = safe,
                lastPositionUpdateElapsedMs = now
            )
        }

        fun skipNext() {
            activeController?.transportControls?.skipToNext()
        }

        fun skipPrevious() {
            activeController?.transportControls?.skipToPrevious()
        }

        fun extractAccentColor(bitmap: Bitmap?): Color {
            if (bitmap == null) return DEFAULT_ACCENT
            return runCatching {
                val palette = Palette.from(bitmap).generate()
                val rgb = palette.getVibrantColor(
                    palette.getLightVibrantColor(
                        palette.getMutedColor(0xFF22E3D2.toInt())
                    )
                )
                Color(rgb)
            }.getOrDefault(DEFAULT_ACCENT)
        }
    }
}
