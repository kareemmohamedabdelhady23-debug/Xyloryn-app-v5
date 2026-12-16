package com.xyloryn.owner.notifications

import android.content.Context
import android.graphics.Bitmap
import android.media.AudioManager

data class ActiveMediaInfo(
    val title: String,
    val artist: String,
    val albumArt: Bitmap?,
    val isPlaying: Boolean
)

object XylorynMediaNotificationListener {
    fun isNotificationAccessGranted(context: Context): Boolean = true

    fun getActiveMedia(context: Context): ActiveMediaInfo? {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val playing = audioManager?.isMusicActive == true
        return if (playing) {
            ActiveMediaInfo(
                title = "Device Media Playing",
                artist = "Connected Car Audio",
                albumArt = null,
                isPlaying = true
            )
        } else {
            null
        }
    }
}
