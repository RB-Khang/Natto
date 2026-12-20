package dev.natto.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TheoryLessonTest {
    private fun names(ps: List<Pitch>) = ps.joinToString(" ") { it.name }

    @Test fun `arpeggio, scale and fill-ins for the four chords of piece 1`() {
        val (c, g, am, f) = Theory.PIECE1
        assertEquals("C4 E4 G4 C5 C5 G4 E4 C4", names(c.upDown))
        assertEquals("G3 A3 B3 C4 D4 E4 F♯4 G4", names(g.scaleNotes))
        assertEquals("A3 C4 E4 A4", names(am.arpeggio))
        assertEquals("F4 G4 A4 B♭4 C5 D5 E5 F5", names(f.scaleNotes))
        assertEquals(listOf(0, 2, 4, 7), (0..7).filter { c.isChordTone(it) })
        assertEquals(3, c.thumbUnder)      // thumb under to F
        assertEquals(4, f.thumbUnder)      // F major: 1 2 3 4, thumb under to C
    }

    @Test fun `the bridge keeps the chord and changes one fill-in`() {
        val c = Theory.PIECE1[0]
        assertEquals(listOf(Mode.IONIAN, Mode.LYDIAN, Mode.MIXOLYDIAN), c.bridge)
        assertEquals(4, changedDegree(Mode.LYDIAN, Mode.IONIAN))
        assertEquals(7, changedDegree(Mode.MIXOLYDIAN, Mode.IONIAN))
        assertEquals(6, changedDegree(Mode.DORIAN, Mode.AEOLIAN))
        assertEquals(null, changedDegree(Mode.IONIAN, Mode.IONIAN))
        // A fill-in, never a chord tone, except Locrian's ♭5 (why it sounds unstable).
        c.bridge.drop(1).forEach { assertFalse(c.isChordTone(changedDegree(it, c.home)!! - 1)) }
        assertEquals(5, changedDegree(Mode.LOCRIAN, Mode.PHRYGIAN))
    }

    @Test fun `play-along lights the next key and counts wrong ones without moving on`() {
        var a = PlayAlong(Theory.PIECE1[0].upDown.map { it.midi })
        assertEquals(60, a.next)
        assertTrue(a.isRight(60)); a = a.press(60)
        assertFalse(a.isRight(65)); a = a.press(65)
        a = a.press(64)
        assertEquals(2, a.index); assertEquals(1, a.mistakes)
        listOf(67, 72, 72, 67, 64, 60).forEach { a = a.press(it) }
        assertTrue(a.done); assertEquals(1, a.mistakes)
        assertEquals(a, a.press(60))
    }

    @Test fun `colour lessons sit on white keys, the reference note is the black key`() {
        val d = ColourLesson(Mode.DORIAN)
        assertEquals("D4", d.root.name)
        assertEquals("B4", d.colour.name)
        assertEquals("B♭4", d.referenceNote.name)
        assertEquals("G7", d.colourChord.name)
        assertEquals(listOf("Dm7", "G7"), d.chords.map { it.name })
        assertEquals(listOf("Dm7", "Gm7"), d.referenceChords.map { it.name })
        assertEquals("mode-DORIAN", d.cardId)
        for (m in listOf(Mode.LYDIAN, Mode.MIXOLYDIAN, Mode.DORIAN, Mode.PHRYGIAN)) {
            val l = ColourLesson(m)
            assertTrue(l.scaleKeys.all { Pitch.sharpOf(it).alter == 0 }, "$m on white keys")
            assertTrue(l.referenceNote.alter != 0, "$m reference note is black")
            assertTrue(l.colourChord.contains(l.colour.letter))
        }
        assertFalse(ColourLesson.has(Mode.IONIAN)); assertFalse(ColourLesson.has(Mode.LOCRIAN))
    }

    @Test fun `the vamp can carry a drone under the whole loop`() {
        val v = Sounds.vamp(Pitch.parse("D4"), Mode.DORIAN, listOf(1, 4), drone = true)
        assertEquals(8.0, v.loopBeats)
        assertTrue(v.notes.any { it.midi == 38 && it.start == 0.0 && it.length == 8.0 })
    }
}
