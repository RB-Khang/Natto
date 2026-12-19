package dev.natto.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StaffLayoutTest {
    private fun p(s: String) = Pitch.parse(s)
    private fun q(s: String) = StaffNote.note(p(s))
    private fun e(s: String) = StaffNote.note(p(s), Duration.EIGHTH)
    private fun lay(vararg n: StaffNote, key: Int = 0, time: TimeSig? = TimeSig.FOUR_FOUR, clef: Clef = Clef.TREBLE) =
        Engraver.layout(Score(clef, KeySignature(key), time, n.toList()))

    @Test fun `stems go up below the middle line, down from it`() {
        val l = lay(q("E4"), q("B4"), q("C4"), q("A5"))
        val (e4, b4, c4, a5) = l.notes
        assertTrue(e4.stemUp); assertEquals(7.0, e4.stemEnd)
        assertFalse(b4.stemUp); assertEquals(-3.0, b4.stemEnd)         // middle line: down
        assertTrue(c4.stemUp); assertEquals(listOf(-2), c4.ledgers)     // middle C: one ledger line
        assertFalse(a5.stemUp); assertEquals(listOf(10), a5.ledgers)
    }

    @Test fun `bass clef positions and stems`() {
        val l = lay(q("F3"), q("C3"), q("C4"), clef = Clef.BASS)
        assertEquals(6, l.notes[0].heads[0].position); assertFalse(l.notes[0].stemUp)
        assertEquals(3, l.notes[1].heads[0].position); assertTrue(l.notes[1].stemUp)
        assertEquals(listOf(10), l.notes[2].ledgers)                    // middle C above the bass staff
    }

    @Test fun `accidentals follow the key signature and last to the barline`() {
        // G major: F♯ is in the key; an F♮ needs a natural, the same bar remembers it, a new bar forgets.
        val l = lay(q("F#4"), q("F4"), q("F4"), q("G4"), q("F4"), key = 1)
        assertEquals(listOf(null, 0, null, null, 0), l.notes.map { it.heads[0].accidental })
        assertEquals(1, l.barlines.size)
        // C major: a sharp, then the same sharp (nothing), then the natural back.
        val c = lay(q("F#4"), q("F#4"), q("F4"), q("C5"))
        assertEquals(listOf(1, null, 0, null), c.notes.map { it.heads[0].accidental })
        // Same letter, other octave: its own accidental.
        val o = lay(q("F#4"), q("F#5"), time = null)
        assertEquals(listOf(1, 1), o.notes.map { it.heads[0].accidental })
    }

    @Test fun `key signature accidentals and room for an accidental`() {
        val l = lay(q("E4"), key = -2)
        assertEquals(listOf(4, 7), l.keyAccidentals.map { it.second })   // B♭ middle line, E♭ top space
        assertFalse(l.keySharp)
        val plain = lay(q("E4"), q("E4"), time = null); val sharp = lay(q("E4"), q("E#4"), time = null)
        assertTrue(sharp.notes[1].x > plain.notes[1].x)                   // the sharp pushes its note right
    }

    @Test fun `eighths inside one beat share a beam, rests and beat lines break it`() {
        val eights = lay(e("C5"), e("D5"), e("E5"), e("F5"), e("G4"), e("A4"), e("B4"), e("C5"))
        assertEquals(listOf(0, 0, 1, 1, 2, 2, 3, 3), eights.notes.map { it.beamGroup })
        val mixed = lay(q("C5"), e("D5"), e("E5"), StaffNote.rest(Duration.EIGHTH), e("C5"), q("D5"))
        assertEquals(listOf(null, 0, 0, null, null, null), mixed.notes.map { it.beamGroup })
        assertEquals(1, mixed.notes[4].flags)                              // a lone eighth gets a flag
        val tresillo = lay(StaffNote.note(p("C5"), Duration.DOTTED_QUARTER), StaffNote.note(p("C5"), Duration.DOTTED_QUARTER), q("C5"))
        assertTrue(tresillo.notes.all { it.beamGroup == null && it.flags == 0 })
    }

    @Test fun `a beam group shares one stem direction and height`() {
        val l = lay(e("E4"), e("G4"), q("C5"), q("C5"), q("C5"))
        val (a, b) = l.notes
        assertTrue(a.stemUp && b.stemUp)
        assertEquals(9.0, a.stemEnd); assertEquals(9.0, b.stemEnd)        // G4 (2) + 7
        val high = lay(e("B4"), e("E5"), q("C5"), q("C5"), q("C5"))
        assertFalse(high.notes[0].stemUp); assertEquals(-3.0, high.notes[0].stemEnd)   // B4 (4) - 7
    }

    @Test fun `a chord has one stem by its average, notes advance left to right`() {
        val l = lay(StaffNote(listOf(p("C4"), p("E4"), p("G4")), Duration.HALF), q("D5"), q("E5"))
        assertEquals(listOf(-2, 0, 2), l.notes[0].heads.map { it.position })
        assertTrue(l.notes[0].stemUp); assertEquals(9.0, l.notes[0].stemEnd)
        assertTrue(l.notes.zipWithNext().all { (x, y) -> y.x > x.x })
        assertTrue(l.width > l.notes.last().x)
        assertNull(l.notes[0].heads[0].accidental)
    }
}
