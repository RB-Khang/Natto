package dev.natto.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TheoryTest {
    private fun p(s: String) = Pitch.parse(s)
    private fun names(ps: List<Pitch>) = ps.joinToString(" ") { it.pitchClassName }

    @Test fun `pitches keep their spelling and MIDI number`() {
        assertEquals(60, p("C4").midi)
        assertEquals(60, p("B#3").midi)       // same key as middle C, different note
        assertEquals(59, p("Cb4").midi)
        assertEquals(66, p("F#4").midi); assertEquals(66, p("Gb4").midi)
        assertEquals("F♯4", p("F#4").name)
        assertEquals(p("C#4"), Pitch.sharpOf(61))
        assertEquals(p("A4"), Pitch.sharpOf(69))
    }

    @Test fun `treble clef positions and ledger lines`() {
        val t = Clef.TREBLE
        assertEquals(0, t.position(p("E4")))   // bottom line
        assertEquals(2, t.position(p("G4")))   // the line the clef curls round
        assertEquals(4, t.position(p("B4")))   // middle line
        assertEquals(8, t.position(p("F5")))   // top line
        assertEquals(-2, t.position(p("C4")))  // middle C: one ledger line below
        assertEquals(listOf(-2), t.ledgerLines(-2))
        assertEquals(listOf(-2), t.ledgerLines(t.position(p("B3"))))   // hangs under the same line
        assertEquals(listOf(10), t.ledgerLines(t.position(p("A5"))))
        assertEquals(listOf(10, 12), t.ledgerLines(t.position(p("C6"))))
        assertTrue(t.onLine(t.position(p("D5"))))                      // lines E G B D F: D5 is the 4th line
        assertFalse(t.onLine(t.position(p("C5"))))                     // spaces F A C E: C5 is the 3rd space
        assertEquals(p("A4"), t.pitchAt(3))                            // F A C E: 2nd space
    }

    @Test fun `bass clef positions`() {
        val b = Clef.BASS
        assertEquals(0, b.position(p("G2")))
        assertEquals(6, b.position(p("F3")))   // between the clef's dots
        assertEquals(8, b.position(p("A3")))   // top line
        assertEquals(10, b.position(p("C4")))  // middle C: one ledger line above the bass staff
        assertEquals(listOf(10), b.ledgerLines(10))
    }

    @Test fun `landmark hint counts steps from the nearest landmark`() {
        assertEquals(p("G4") to 1, Clef.nearestLandmark(Clef.TREBLE, p("A4")))
        assertEquals(p("C4") to 1, Clef.nearestLandmark(Clef.TREBLE, p("D4")))
        assertEquals(p("F3") to -1, Clef.nearestLandmark(Clef.BASS, p("E3")))
    }

    @Test fun `the ladder lowers exactly one note per step`() {
        val steps = Mode.entries.mapNotNull { it.darker?.let { (m, d) -> "${m.name}:$d" } }
        assertEquals(listOf("IONIAN:4", "MIXOLYDIAN:7", "DORIAN:3", "AEOLIAN:6", "PHRYGIAN:2", "LOCRIAN:5"), steps)
        Mode.entries.zipWithNext().forEach { (a, b) ->
            assertEquals(1, a.semis.zip(b.semis).count { (x, y) -> x != y }, "${a.name} → ${b.name}")
        }
    }

    @Test fun `colour notes and their reference modes`() {
        assertEquals("1 2 ♭3 4 5 6 ♭7", Mode.DORIAN.degreeLabels.joinToString(" "))
        assertEquals("1 2 3 ♯4 5 6 7", Mode.LYDIAN.degreeLabels.joinToString(" "))
        assertEquals(6, Mode.DORIAN.colourDegree); assertEquals(Mode.AEOLIAN, Mode.DORIAN.referenceMode)
        assertEquals(Mode.PHRYGIAN, Mode.LOCRIAN.referenceMode)
        // Each colour degree is exactly where the mode differs from its reference.
        Mode.entries.filter { it.referenceMode != null }.forEach { m ->
            val diff = (0..6).filter { m.semis[it] != m.referenceMode!!.semis[it] }.map { it + 1 }
            assertEquals(listOf(m.colourDegree), diff, m.name)
        }
        assertTrue(Mode.MIXOLYDIAN.isMajor); assertFalse(Mode.DORIAN.isMajor)
    }

    @Test fun `scales are spelled one letter each`() {
        assertEquals("D E F G A B C", names(scale(p("D4"), Mode.DORIAN)))
        assertEquals("C D E♭ F G A B♭", names(scale(p("C4"), Mode.DORIAN)))
        assertEquals("E♭ F G A B♭ C D", names(scale(p("Eb4"), Mode.LYDIAN)))
        assertEquals("B C D E F G A", names(scale(p("B3"), Mode.LOCRIAN)))
        assertEquals("F♯ G♯ A♯ B C♯ D♯ E♯", names(scale(p("F#4"), Mode.IONIAN)))
        assertEquals(listOf(60, 62, 63, 65, 67, 69, 70), scale(p("C4"), Mode.DORIAN).map { it.midi })
    }

    @Test fun `key signatures for modes`() {
        assertEquals(0, KeySignature.of(p("D4"), Mode.DORIAN)!!.fifths)
        assertEquals(-2, KeySignature.of(p("C4"), Mode.DORIAN)!!.fifths)
        assertEquals(-2, KeySignature.of(p("Eb4"), Mode.LYDIAN)!!.fifths)
        assertEquals(0, KeySignature.of(p("A4"), Mode.AEOLIAN)!!.fifths)
        assertEquals(6, KeySignature.of(p("F#4"), Mode.IONIAN)!!.fifths)
        assertEquals(1, KeySignature.of(p("G4"), Mode.IONIAN)!!.fifths)
        val g = KeySignature(1)
        assertEquals(listOf(Letter.F), g.letters); assertEquals(1, g.alterOf(Letter.F)); assertEquals(0, g.alterOf(Letter.C))
        assertEquals(listOf(8), g.staffPositions(Clef.TREBLE))     // F♯ on the top line
        assertEquals(listOf(6), g.staffPositions(Clef.BASS))       // F♯ on the bass 4th line
        assertEquals(listOf(4, 7), KeySignature(-2).staffPositions(Clef.TREBLE))   // B♭ middle line, E♭ top space
        assertEquals(listOf(2, 5), KeySignature(-2).staffPositions(Clef.BASS))
    }

    @Test fun `the chords a mode generates`() {
        val dorian = modeChords(p("C4"), Mode.DORIAN)
        assertEquals("Cm7 Dm7 E♭maj7 F7 Gm7 Am7♭5 B♭maj7", dorian.joinToString(" ") { it.name })
        assertEquals("i7 ii7 ♭IIImaj7 IV7 v7 viø7 ♭VIImaj7", dorian.joinToString(" ") { it.roman })
        val ionian = modeChords(p("C4"), Mode.IONIAN)
        assertEquals("Imaj7 ii7 iii7 IVmaj7 V7 vi7 viiø7", ionian.joinToString(" ") { it.roman })
        val mixo = modeChords(p("G4"), Mode.MIXOLYDIAN)
        assertEquals("I7 ii7 iiiø7 IVmaj7 v7 vi7 ♭VIImaj7", mixo.joinToString(" ") { it.roman })
    }

    @Test fun `characteristic chord against its twin`() {
        val pairs = characteristicPairs(p("C4"), Mode.DORIAN).map { (a, b) -> "${a.name}/${b.name}" }
        assertTrue("F7/Fm7" in pairs, pairs.toString())   // the Dorian IV7 vs the Aeolian iv7
        assertTrue(characteristicPairs(p("C4"), Mode.IONIAN).isEmpty())
        val mixo = characteristicPairs(p("C4"), Mode.MIXOLYDIAN).map { (a, b) -> "${a.name}/${b.name}" }
        assertTrue("C7/Cmaj7" in mixo, mixo.toString())   // I7 vs Imaj7
    }

    @Test fun `rhythm bars add up`() {
        assertTrue(isFullBar(Patterns.TRESILLO.written, TimeSig.FOUR_FOUR))
        assertTrue(isFullBar(Patterns.TRESILLO.withTies!!, TimeSig.FOUR_FOUR))
        assertEquals(onsets(Patterns.TRESILLO.written), onsets(Patterns.TRESILLO.withTies!!))
        assertEquals(listOf(0, 72, 144), onsets(Patterns.TRESILLO.written))
        Patterns.ALL.forEach { assertTrue(isFullBar(it.written, it.time), it.id) }
        assertEquals(listOf(0, 48, 96, 168), onsets(Patterns.BALLAD_ANTICIPATION.written))
        assertEquals(listOf(96), onsets(Patterns.HALF_TIME_BACKBEAT.written))
        assertEquals(16, Duration.TRIPLET_EIGHTH.ticks); assertEquals(72, Duration.DOTTED_QUARTER.ticks)
        assertEquals(84, Duration(4, dots = 2).ticks)
    }

    @Test fun `taps are graded on time, early, late or missed`() {
        val s = gradeTaps(Patterns.TRESILLO, bpm = 60.0, taps = listOf(10, 1580, 2900, 3500))
        assertEquals(listOf(TapGrade.ON_TIME, TapGrade.LATE, TapGrade.EARLY), s.results.map { it.grade })
        assertEquals(1, s.extraTaps)
        assertEquals(80, s.results[1].offsetMs)
        val missed = gradeTaps(Patterns.TRESILLO, 60.0, listOf(0))
        assertEquals(TapGrade.MISSED, missed.results[2].grade)
    }
}
