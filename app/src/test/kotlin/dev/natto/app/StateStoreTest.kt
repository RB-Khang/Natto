package dev.natto.app

import dev.natto.core.Card
import dev.natto.core.Skill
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
        store.update { it.copy(minutes = 5, cards = listOf(Card("note-TREBLE-E4", Skill.NOTE, 2.5, 20_003, 2))) }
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
        assertEquals(dev.natto.core.Clef.TREBLE, s.clef)
        assertEquals(8, s.minutes)
    }
}
