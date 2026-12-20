package dev.natto.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import dev.natto.app.audio.PianoEngine
import java.io.File

class MainActivity : ComponentActivity() {
    private val piano by lazy { PianoEngine(applicationContext) }
    private val store by lazy { StateStore(File(filesDir, "natto.json")) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { NattoApp(piano, store) }
    }

    /** No sound in the background: leaving the app stops whatever plays. */
    override fun onStop() {
        super.onStop()
        piano.stop()
    }
}
