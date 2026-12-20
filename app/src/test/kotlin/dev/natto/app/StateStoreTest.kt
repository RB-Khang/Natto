package dev.natto.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files
import java.util.concurrent.Executor

class StateStoreTest {
    private val now = Executor { it.run() }
    private fun tempFile() = File(Files.createTempDirectory("natto").toFile(), "natto.json")

    @Test fun startsFreshWithoutAFileAndSavesEachChange() {
        val f = tempFile()
        val store = StateStore(f, now)
        assertEquals(NattoState(), store.state.value)
        assertFalse(f.exists())
        store.update { it.copy(chaptersDone = setOf("TREBLE_LOW"), misses = mapOf("E4" to 2), modesMet = setOf("DORIAN")) }
        assertTrue(f.exists())
        assertFalse(File(f.path + ".tmp").exists())
        assertEquals(store.state.value, StateStore(f, now).state.value)
    }

    @Test fun aBrokenFileIsMovedAsideNotFatal() {
        val f = tempFile()
        f.writeText("{ not json")
        assertEquals(NattoState(), StateStore(f, now).state.value)
        assertTrue(File(f.path + ".bad").exists())
    }

    @Test fun unknownKeysAndValuesFallBack() {
        val s = StateStore.decode("""{"version":7,"lang":"FR","readingClef":"ALTO","future":true}""")
        assertEquals(Lang.VI, s.language)
        assertEquals(true, s.readingHint)
    }

    @Test fun aVersion1FileKeepsLanguageAndTheModesMet() {
        val v1 = """{"version":1,"lang":"EN","minutes":12,"readingClef":"BASS","readingHint":false,
            "cards":[{"id":"note-BASS-E3","skill":"NOTE","reviews":1},{"id":"mode-DORIAN","skill":"MODE_COLOUR","reviews":1},{"id":"arp-G","skill":"ARPEGGIO"}]}"""
        val s = StateStore.decode(v1)
        assertEquals(Lang.EN, s.language)
        assertEquals(false, s.readingHint)
        assertEquals(setOf("DORIAN"), s.modesMet)
        assertEquals(NattoState.VERSION, s.version)
    }
}
