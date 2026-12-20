package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReadingTest {
    @Test fun `ranges are naturals from middle C up, and from low E in the bass`() {
        assertEquals("C4 D4 E4 F4 G4 A4 B4 C5 D5 E5 F5 G5 A5", Reading.RANGE.getValue(Clef.TREBLE).joinToString(" ") { it.name })
        assertEquals(Pitch.parse("E2"), Reading.RANGE.getValue(Clef.BASS).first())
        assertEquals(Pitch.parse("E4"), Reading.RANGE.getValue(Clef.BASS).last())
    }

    @Test fun `questions never repeat the previous note and carry the landmark hint`() {
        val r = Random(7)
        var prev: Pitch? = null
        repeat(200) {
            val q = Reading.next(Clef.TREBLE, prev, r)
            assertNotEquals(prev, q.pitch)
            assertEquals(q.pitch.diatonic - q.landmark.diatonic, q.steps)
            prev = q.pitch
        }
        val a4 = ReadingQuestion(Clef.TREBLE, Pitch.parse("A4"), Pitch.parse("G4"), 1)
        assertTrue(a4.isRight(Letter.A)); assertFalse(a4.isRight(Letter.G)); assertEquals("+1", a4.stepsLabel)
    }

    @Test fun `the hint draws the landmark faint before the note`() {
        val q = ReadingQuestion(Clef.TREBLE, Pitch.parse("A4"), Pitch.parse("G4"), 1)
        val withHint = Reading.score(q, hint = true, answered = null).notes
        assertEquals(listOf(StaffNote.Mark.GHOST, StaffNote.Mark.CURRENT), withHint.map { it.mark })
        assertEquals("+1", withHint[1].label)
        assertEquals(1, Reading.score(q, hint = false, answered = true).notes.size)
        assertEquals(StaffNote.Mark.RIGHT, Reading.score(q, hint = false, answered = true).notes[0].mark)
    }

    @Test fun `a keyboard answer is right in any octave, and the card names clef and note`() {
        val q = ReadingQuestion(Clef.BASS, Pitch.parse("A2"), Pitch.parse("G2"), 1)
        assertTrue(q.isRightKey(57))     // A3 on the bass keyboard (C3–C4)
        assertTrue(q.isRightKey(45))
        assertFalse(q.isRightKey(58))    // A♯
        assertEquals("note-BASS-A2", q.cardId)
        assertEquals(48, Reading.keyboardLow(Clef.BASS))
    }
}
