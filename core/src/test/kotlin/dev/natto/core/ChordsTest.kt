package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ChordsTest {
    private fun p(s: String) = Pitch.parse(s)
    private fun names(c: Chord) = c.notes.joinToString(" ") { it.pitchClassName }

    @Test fun `chords are stacked thirds, spelled from the root`() {
        assertEquals("E♭ G♭ B♭", names(Chord(p("Eb4"), ChordQuality.MINOR)))
        assertEquals("B D♯ F♯", names(Chord(p("B4"), ChordQuality.MAJOR)))
        assertEquals("B D F", names(Chord(p("B4"), ChordQuality.DIMINISHED)))
        assertEquals("B♭ D F A♭", names(Chord(p("Bb4"), ChordQuality.DOM7)))
        assertEquals("F A C E", names(Chord(p("F4"), ChordQuality.MAJ7)))
        assertEquals("Fm7", Chord(p("F4"), ChordQuality.MIN7).name)
        assertEquals(setOf(7, 11, 2), Chord(p("G4"), ChordQuality.MAJOR).pitchClasses)
        assertEquals(listOf(9, 0, 4, 9), Chord(p("A4"), ChordQuality.MINOR).arpeggioClasses)
    }

    @Test fun `intervals and the 3rds that make major and minor`() {
        assertEquals("G♯", spelled(p("E4"), 2, 4).pitchClassName)
        assertEquals("G", spelled(p("E4"), 2, 3).pitchClassName)
        assertEquals(listOf(3, 4, 5, 7), Interval.entries.map { it.semis })
    }

    @Test fun `each chapter asks its own chords, never the same twice in a row`() {
        val r = Random(2)
        var prev: Chord? = null
        repeat(300) {
            val c = Chords.nextChord(ChordChapter.FIND_SEVENTHS, prev, r)
            assertTrue(c.quality.isSeventh); assertTrue(c != prev); prev = c
            assertTrue(c.notes.all { n -> n.alter in -1..1 })
        }
        val q = (1..300).map { Chords.nextChord(ChordChapter.QUALITIES, null, r) }
        assertTrue(q.any { it.quality == ChordQuality.DIMINISHED })
        assertTrue(q.filter { it.quality == ChordQuality.DIMINISHED }.all { it.root.alter == 0 })
        assertTrue((1..300).map { Chords.nextChord(ChordChapter.FIND_TRIADS, null, r) }.all { !it.quality.isSeventh && it.quality != ChordQuality.DIMINISHED })
    }

    @Test fun `the chord course runs in order`() {
        assertEquals(listOf("INTERVALS", "QUALITIES", "FIND_TRIADS", "FIND_SEVENTHS", "ARPEGGIOS"), ChordCourse.ORDER)
        assertEquals("QUALITIES", ChordCourse.next("INTERVALS")); assertEquals(5, ChordCourse.number("ARPEGGIOS"))
        assertTrue(ChordCourse.ORDER.none { it in Course.ORDER })    // one shared "done" set: ids must not clash
    }
}
