package dev.natto.app

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import dev.natto.core.Card
import dev.natto.core.Clef
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * Everything Natto remembers between launches, saved as JSON in filesDir (like Miso). Enums are
 * kept as their names so a renamed value can't stop the file from loading; unknown keys are ignored,
 * so a newer file still opens in an older build. Bump [VERSION] and migrate in [StateStore.decode]
 * when a field changes meaning.
 */
@Serializable
data class NattoState(
    val version: Int = VERSION,
    val lang: String = Lang.VI.name,
    val minutes: Int = 8,
    val readingClef: String = Clef.TREBLE.name,
    val readingHint: Boolean = true,
    val cards: List<Card> = emptyList(),
) {
    val language: Lang get() = runCatching { Lang.valueOf(lang) }.getOrDefault(Lang.VI)
    val clef: Clef get() = runCatching { Clef.valueOf(readingClef) }.getOrDefault(Clef.TREBLE)

    companion object { const val VERSION = 1 }
}

/**
 * The state as Compose state, saved after every change. Writes go to one background thread and
 * replace the file atomically (write a temp file, then rename), so a crash mid-save leaves the old
 * file whole. A file that can't be read is moved aside to `.bad` (kept for a look) and Natto starts
 * fresh instead of crashing on every launch. `file = null` keeps everything in memory (previews, tests).
 */
class StateStore(
    private val file: File?,
    private val writer: Executor = Executors.newSingleThreadExecutor { Thread(it, "natto-state") },
) {
    private val current = mutableStateOf(load())
    val state: State<NattoState> get() = current

    fun update(change: (NattoState) -> NattoState) {
        val next = change(current.value)
        if (next == current.value) return
        current.value = next
        val text = encode(next)
        file?.let { f -> writer.execute { write(f, text) } }
    }

    private fun load(): NattoState {
        val f = file ?: return NattoState()
        if (!f.exists()) return NattoState()
        return runCatching { decode(f.readText()) }.getOrElse {
            f.renameTo(File(f.path + ".bad"))
            NattoState()
        }
    }

    companion object {
        private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

        fun encode(s: NattoState): String = json.encodeToString(NattoState.serializer(), s)
        fun decode(text: String): NattoState = json.decodeFromString(NattoState.serializer(), text).copy(version = NattoState.VERSION)

        private fun write(f: File, text: String) {
            f.parentFile?.mkdirs()
            val tmp = File(f.path + ".tmp")
            tmp.writeText(text)
            if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f) }
        }
    }
}

val LocalStore = staticCompositionLocalOf { StateStore(null) }
