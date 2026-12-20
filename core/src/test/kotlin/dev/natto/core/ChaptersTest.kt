package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ChaptersTest {
    @Test fun `a goal passes on the last window only, right enough and fast enough`() {
        val g = Goal(4, avgMs = 2000)
        val slowStart = List(10) { Answer(false, 9000) }
        val good = List(4) { Answer(true, 1500) }
        assertTrue(GoalProgress.of(g, slowStart + good).passed)          // the slow start has rolled out
        assertFalse(GoalProgress.of(g, good.take(3)).passed)             // not enough yet
        assertFalse(GoalProgress.of(g, good.take(3) + Answer(false, 1500)).passed)   // 75 % < 90 %
        assertFalse(GoalProgress.of(g, List(4) { Answer(true, 2500) }).passed)        // too slow
        val p = GoalProgress.of(g, good.take(2) + Answer(false, 1000))
        assertEquals(3, p.answered); assertEquals(2, p.right); assertEquals(1333, p.avgMs)
    }

    @Test fun `chapters widen the treble first, then the bass, then groups`() {
        assertEquals(listOf("C4", "G4", "C5"), ReadingChapter.TREBLE_LANDMARKS.notes)
        assertEquals("C4 D4 E4 F4 G4", ReadingChapter.TREBLE_LOW.notes.joinToString(" "))
        assertEquals(13, ReadingChapter.TREBLE_HIGH.notes.size)           // C4..A5
        assertEquals(Clef.BASS, ReadingChapter.BASS.clef)
        assertEquals(4, ReadingChapter.TREBLE_GROUPS.chunk)
        assertEquals(1, ReadingChapter.TREBLE_LANDMARKS.number)
    }

    @Test fun `missed notes come up more, and never twice in a row`() {
        val ch = ReadingChapter.TREBLE_LOW
        val r = Random(7)
        var prev: Pitch? = null
        val counts = HashMap<String, Int>()
        repeat(3000) {
            val p = Chapters.nextNote(ch, mapOf("E4" to 5), prev, r)
            assertFalse(p == prev); prev = p
            counts[p.name] = (counts[p.name] ?: 0) + 1
        }
        assertTrue(counts.getValue("E4") > 2 * counts.getValue("D4"), "$counts")
    }

    @Test fun `misses go up when wrong and fade when right`() {
        val e4 = Pitch.parse("E4")
        var m = Chapters.updateMisses(emptyMap(), e4, right = false)
        m = Chapters.updateMisses(m, e4, right = false)
        assertEquals(2, m["E4"])
        m = Chapters.updateMisses(m, e4, right = true)
        m = Chapters.updateMisses(m, e4, right = true)
        assertEquals(emptyMap<String, Int>(), m)
    }

    @Test fun `groups move by steps and small skips, in range, never repeating a note`() {
        val ch = ReadingChapter.TREBLE_GROUPS
        val r = Random(3)
        repeat(500) {
            val g = Chapters.nextGroup(ch, r)
            assertEquals(4, g.size)
            assertTrue(g.all { it in ch.pitches })
            g.zipWithNext().forEach { (a, b) ->
                val leap = kotlin.math.abs(a.diatonic - b.diatonic)
                assertTrue(leap in 1..3, "$g")
            }
        }
    }
}
