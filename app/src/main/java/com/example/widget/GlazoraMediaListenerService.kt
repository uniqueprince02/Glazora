package com.example.widget

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import com.example.util.DeviceCapabilities

data class ActiveMediaInfo(
    val title: String,
    val artist: String,
    val isPlaying: Boolean,
    val albumArt: Bitmap? = null,
    val hasPermission: Boolean = true
)

class GlazoraMediaListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        GlazoraWidgetProvider.updateAllWidgets(applicationContext)
    }

    override fun onNotificationPosted(sbn: android.service.notification.StatusBarNotification?) {
        // Refresh widgets when media notifications change (lightweight, only when listener is enabled)
        if (sbn?.notification?.extras?.containsKey(android.app.Notification.EXTRA_MEDIA_SESSION) == true) {
            GlazoraWidgetProvider.updateAllWidgets(applicationContext)
        }
    }

    companion object {
        fun getActiveController(context: Context): MediaController? {
            return runCatching {
                val msm = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
                val component = ComponentName(context, GlazoraMediaListenerService::class.java)
                val controllers = msm.getActiveSessions(component)
                controllers.firstOrNull {
                    it.playbackState?.state == PlaybackState.STATE_PLAYING
                } ?: controllers.firstOrNull()
            }.getOrNull()
        }

        fun getActiveMediaInfo(context: Context): ActiveMediaInfo? {
            if (!DeviceCapabilities.read(context).notificationAccessGranted) {
                return ActiveMediaInfo(
                    title = "Tap to allow",
                    artist = "Notification Access",
                    isPlaying = false,
                    albumArt = null,
                    hasPermission = false
                )
            }
            val controller = getActiveController(context) ?: return null
            val meta = controller.metadata ?: return null
            val title = meta.getString(MediaMetadata.METADATA_KEY_TITLE)
                ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                ?: return null
            val artist = meta.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                ?: ""
            val rawArt = meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta.getBitmap(MediaMetadata.METADATA_KEY_ART)
            val scaledArt = rawArt?.let {
                runCatching { Bitmap.createScaledBitmap(it, 160, 160, true) }.getOrNull()
            }
            val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
            return ActiveMediaInfo(
                title = title,
                artist = artist,
                isPlaying = isPlaying,
                albumArt = scaledArt,
                hasPermission = true
            )
        }

        fun sendAction(context: Context, action: String) {
            val controller = getActiveController(context) ?: return
            when (action) {
                GlazoraWidgetProvider.ACTION_MEDIA_PREV -> controller.transportControls.skipToPrevious()
                GlazoraWidgetProvider.ACTION_MEDIA_NEXT -> controller.transportControls.skipToNext()
                GlazoraWidgetProvider.ACTION_MEDIA_PLAY_PAUSE -> {
                    val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
                    if (isPlaying) controller.transportControls.pause()
                    else controller.transportControls.play()
                }
            }
        }
    }
}
