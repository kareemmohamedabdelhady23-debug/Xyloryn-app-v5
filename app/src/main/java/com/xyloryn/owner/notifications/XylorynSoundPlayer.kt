package com.xyloryn.owner.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.ToneGenerator
import android.media.AudioManager
import com.xyloryn.owner.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

object XylorynSoundPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    fun playMessageChime(context: Context) {
        playRawRes(context, R.raw.xyloryn_msg_chime)
    }

    fun playAlertChime(context: Context) {
        playRawRes(context, R.raw.xyloryn_alert_chime)
    }

    fun playRevPulse(rpmRatio: Float) {
        scope.launch(Dispatchers.IO) {
            runCatching {
                val tone = ToneGenerator(AudioManager.STREAM_MUSIC, (55 + (rpmRatio * 40).toInt()).coerceIn(30, 95))
                tone.startTone(ToneGenerator.TONE_DTMF_1, 65)
                Thread.sleep(70)
                tone.release()
            }
        }
    }

    private fun playRawRes(context: Context, resId: Int) {
        scope.launch {
            runCatching {
                val mp = MediaPlayer.create(context.applicationContext, resId) ?: return@runCatching
                mp.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                mp.setOnCompletionListener { it.release() }
                mp.start()
            }
        }
    }
}
