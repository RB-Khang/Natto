package dev.natto.app.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper

/**
 * Shares the speaker with the rest of the phone (the same file in Miso). While something plays the app
 * holds the audio focus; when another app takes it (a call, a video) or the headphones come out,
 * [onLost] is called once, on the main thread: do what the user's own stop does. A loss that may
 * duck (a notification) is left to Android, which turns the volume down by itself. Nothing starts
 * again on its own afterwards.
 */
class AudioGuard(private val ctx: Context, private val onLost: () -> Unit) {
    private val manager = ctx.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private var on = false

    private val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        .setOnAudioFocusChangeListener({ change ->
            if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) lost()
        }, Handler(Looper.getMainLooper()))
        .build()

    private val unplugged = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) lost()
        }
    }

    /** Playback starts. Again while it plays = nothing to do. A refusal (during a call) doesn't stop a Play the user asked for. */
    @Synchronized
    fun start() {
        if (on) return
        on = true
        manager.requestAudioFocus(request)
        ctx.registerReceiver(unplugged, IntentFilter(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
    }

    /** Playback ended or was stopped: the focus goes back. */
    @Synchronized
    fun stop() {
        if (!on) return
        on = false
        manager.abandonAudioFocusRequest(request)
        ctx.unregisterReceiver(unplugged)
    }

    private fun lost() {
        if (!synchronized(this) { on }) return
        stop()
        onLost()
    }
}
