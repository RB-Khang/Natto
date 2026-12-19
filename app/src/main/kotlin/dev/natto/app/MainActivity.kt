package dev.natto.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.natto.app.audio.PianoEngine

class MainActivity : ComponentActivity() {
    private val piano by lazy { PianoEngine(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NattoApp(piano) }
    }

    /** No sound in the background: leaving the app stops whatever plays. */
    override fun onStop() {
        super.onStop()
        piano.stop()
    }
}
