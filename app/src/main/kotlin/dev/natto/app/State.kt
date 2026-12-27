package dev.natto.app

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.File
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * Everything Natto remembers between launches, saved as JSON in filesDir (like Miso). Enums are
 * kept as their names so a renamed value can't stop the file from loading; unknown keys are ignored,
 * so a newer file still opens in an older build. Version 2 (2026-12-20): no review schedule any more;
 * chapters done, notes missed (the reading drill asks them more), modes met in F-5. Version 3 adds
 * the theory lessons read and where each was left (older files load with nothing read).
 */
@Serializable
data class NattoState(
    val version: Int = VERSION,
    val lang: String = Lang.VI.name,
    val readingHint: Boolean = true,
    val chaptersDone: Set<String> = emptySet(),
    val misses: Map<String, Int> = emptyMap(),
    val modesMet: Set<String> = emptySet(),
    /** v3: lessons whose theory was read to the Thực hành step, and the step each lesson was left at. */
    val lessonsRead: Set<String> = emptySet(),
    val lessonStep: Map<String, Int> = emptyMap(),
    /** The lesson last opened (Tiếp tục falls back to it when the learner jumped ahead). */
    val lastLesson: String? = null,
) {
    val language: Lang get() = runCatching { Lang.valueOf(lang) }.getOrDefault(Lang.VI)

    companion object { const val VERSION = 3 }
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
        /** Any version: version 1's scheduler cards are dropped, except "mode-DORIAN" → Dorian met. */
        fun decode(text: String): NattoState {
            val s = json.decodeFromString(NattoState.serializer(), text)
            val root = json.parseToJsonElement(text).jsonObject
            val v1Modes = if ((root["version"]?.jsonPrimitive?.intOrNull ?: 1) < 2)
                root["cards"]?.jsonArray?.mapNotNull { it.jsonObject["id"]?.jsonPrimitive?.content }.orEmpty()
                    .filter { it.startsWith("mode-") }.map { it.removePrefix("mode-") }
            else emptyList()
            return s.copy(version = NattoState.VERSION, modesMet = s.modesMet + v1Modes)
        }

        private fun write(f: File, text: String) {
            f.parentFile?.mkdirs()
            val tmp = File(f.path + ".tmp")
            tmp.outputStream().use { out ->
                out.write(text.toByteArray())
                out.fd.sync()        // on disk before the rename, or a power cut can leave an empty file
            }
            if (!tmp.renameTo(f)) { f.delete(); tmp.renameTo(f) }
        }
    }
}

val LocalStore = staticCompositionLocalOf { StateStore(null) }
