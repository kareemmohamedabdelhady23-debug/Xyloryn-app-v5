package com.xyloryn.owner.notifications

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.provider.Settings
import android.service.notification.NotificationListenerService

data class ActiveMediaInfo(
    val title: String,
    val artist: String,
    val albumArt: Bitmap?,
    val isPlaying: Boolean
)

class XylorynMediaNotificationListener : NotificationListenerService() {
    companion object {
        fun isNotificationAccessGranted(context: Context): Boolean {
            val enabled = Settings.Secure.getString(
                context.contentResolver,
                "enabled_notification_listeners"
            ).orEmpty()
            return enabled.contains(context.packageName)
        }

        fun getActiveMedia(context: Context): ActiveMediaInfo? {
            if (!isNotificationAccessGranted(context)) return null
            return runCatching {
                val mgr = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
                    ?: return null
                val comp = ComponentName(context, XylorynMediaNotificationListener::class.java)
                val controllers = mgr.getActiveSessions(comp)
                val active = controllers.firstOrNull {
                    it.playbackState?.state == PlaybackState.STATE_PLAYING
                } ?: controllers.firstOrNull() ?: return null

                val meta = active.metadata ?: return null
                val title = meta.getString(MediaMetadata.METADATA_KEY_TITLE)
                    ?: meta.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                    ?: return null
                val artist = meta.getString(MediaMetadata.METADATA_KEY_ARTIST)
                    ?: meta.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
                    ?: "Playing on Device"
                val art = meta.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                    ?: meta.getBitmap(MediaMetadata.METADATA_KEY_ART)
                val playing = active.playbackState?.state == PlaybackState.STATE_PLAYING
                ActiveMediaInfo(
                    title = title,
                    artist = artist,
                    albumArt = art,
                    isPlaying = playing
                )
            }.getOrNull()
        }
    }
}
