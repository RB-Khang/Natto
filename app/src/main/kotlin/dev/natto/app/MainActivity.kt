package dev.natto.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.natto.app.audio.PianoEngine
import java.io.File

class MainActivity : ComponentActivity() {
    private val piano by lazy { PianoEngine(applicationContext) }
    private val store by lazy { StateStore(File(filesDir, "natto.json")) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var crash by remember { mutableStateOf(CrashLog.pending(CrashLog.dir(this))) }
            NattoApp(piano, store, crash, ::shareCrash, onDismissCrash = { CrashLog.dismiss(CrashLog.dir(this)); crash = null })
        }
    }

    private fun shareCrash(report: String) {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Natto crash report")
            putExtra(Intent.EXTRA_TEXT, report)
        }
        startActivity(Intent.createChooser(send, S.SHARE_CRASH.of(store.state.value.language)))
    }

    /** No sound in the background: leaving the app stops whatever plays. */
    override fun onStop() {
        super.onStop()
        piano.stop()
    }
}
