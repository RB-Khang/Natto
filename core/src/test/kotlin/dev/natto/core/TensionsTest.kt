package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TensionsTest {
    private fun pcs(keys: List<Int>) = keys.map { Math.floorMod(it, 12) }

    @Test fun `voicings put the tension on top, over the left-hand root and 7th`() {
        val c13 = voicing(0, Quality.DOM7, Tension.THIRTEEN)
        assertEquals(listOf(0, 10, 4, 9), pcs(c13))              // C B♭ | E A: the 13 replaces the 5th
        assertEquals(c13.max(), c13.last())
        val cmaj9 = voicing(0, Quality.MAJ7, Tension.NINE)
        assertEquals(listOf(0, 11, 4, 7, 2), pcs(cmaj9))
        assertTrue(cmaj9.zipWithNext().all { (a, b) -> a < b })
        assertEquals(listOf(0, 11, 4, 7), pcs(voicing(0, Quality.MAJ7)))
        assertEquals(36, voicing(0, Quality.MAJ7).first())      // root in C2–B2
        assertEquals(6, pcs(voicing(0, Quality.MAJ7, Tension.SHARP_ELEVEN)).last())
    }

    @Test fun `smooth or pull and where tensions come from`() {
        assertEquals(listOf(Tension.FLAT_NINE, Tension.SHARP_NINE, Tension.FLAT_THIRTEEN), Tension.entries.filter { it.pulls })
        assertEquals(Mode.LYDIAN, Tension.SHARP_ELEVEN.modeOn(Quality.MAJ7))
        assertEquals(Mode.MIXOLYDIAN, Tension.THIRTEEN.modeOn(Quality.DOM7))
        assertEquals(Mode.DORIAN, Tension.ELEVEN.modeOn(Quality.MIN7))
        // The mode named for a tension holds the whole chord too (Phrygian has no major 3rd: not a dominant's scale).
        for (q in Quality.entries.filter { it.intervals.size == 4 }) for (t in Tension.entries) t.modeOn(q)?.let { m ->
            assertTrue(m.semis.containsAll(q.intervals + t.semis % 12), "$t on $q: $m")
        }
    }

    @Test fun `questions fit their chapter and the answer is right`() {
        val r = Random(4)
        repeat(200) {
            val ab = Ear.next(EarChapter.EAR_SHARP_ELEVEN, null, r)
            assertEquals(Tension.SHARP_ELEVEN, ab.tension); assertEquals(Quality.MAJ7, ab.quality)
            assertEquals(if (ab.tensionFirst) 0 else 1, ab.answer)
            val sp = Ear.next(EarChapter.EAR_SMOOTH_PULL, null, r)
            assertEquals(if (sp.tension!!.pulls) 1 else 0, sp.answer)
            val name = Ear.next(EarChapter.EAR_NAME_DOMINANT, null, r)
            assertEquals(name.tension!!.label, name.options[name.answer])
            val s7 = Ear.next(EarChapter.EAR_SEVENTHS, null, r)
            assertEquals(s7.quality.symbol, s7.options[s7.answer]); assertEquals(null, s7.tension)
        }
    }

    @Test fun `A-B plays the tension in the right half, ii-V-I resolves the top voice down`() {
        val q = EarQuestion(EarChapter.EAR_NINTH, 0, Quality.MAJ7, Tension.NINE, listOf("A", "B"), 1, tensionFirst = false, style = VoicingStyle.UPPER, rotation = 2, texture = Texture.BROKEN)
        val notes = Ear.phrase(q).notes
        assertFalse(notes.filter { it.start < 4.0 }.any { Math.floorMod(it.midi, 12) == 2 })     // A: plain
        assertTrue(notes.filter { it.start >= 4.0 }.any { Math.floorMod(it.midi, 12) == 2 })     // B: the 9
        val alt = EarQuestion(EarChapter.EAR_SMOOTH_PULL, 7, Quality.DOM7, Tension.FLAT_NINE, listOf("s", "p"), 1)   // G7(♭9) → C
        val p = Ear.phrase(alt).notes
        val vTop = p.filter { it.start == 4.0 }.maxOf { it.midi }
        val iTop = p.filter { it.start == 8.0 }.maxOf { it.midi }
        assertEquals(8, Math.floorMod(vTop, 12))                 // A♭
        assertEquals(vTop - 1, iTop)                             // → G
        assertEquals(0, alt.keyPc)
        assertEquals("G7(♭9)", alt.chordName)
    }

    @Test fun `the ear course has its own ids`() {
        assertEquals(10, EarCourse.ORDER.size)
        assertTrue(EarCourse.ORDER.none { it in Course.ORDER || it in ChordCourse.ORDER })
    }

    @Test fun `inversions put another chord tone in the bass, upper rotations move the tension inside`() {
        val inv = (0..3).map { voiced(0, Quality.MAJ7, null, VoicingStyle.INVERSION, it) }
        assertEquals(listOf(0, 4, 7, 11), inv.map { Math.floorMod(it.first(), 12) })            // C E G B in the bass
        inv.forEach { v -> assertEquals(setOf(0, 4, 7, 11), v.map { Math.floorMod(it, 12) }.toSet()); assertTrue(v.zipWithNext().all { (a, b) -> b - a in 1..11 }) }
        val tops = (0..3).map { voiced(0, Quality.DOM7, Tension.NINE, VoicingStyle.UPPER, it).last() % 12 }.toSet()
        assertTrue(tops.size > 1)                                // the 9 is not always on top
        (0..3).forEach { r ->
            val v = voiced(0, Quality.DOM7, Tension.NINE, VoicingStyle.UPPER, r)
            assertEquals(36, v.first()); assertTrue(2 in v.map { Math.floorMod(it, 12) })
        }
    }

    @Test fun `textures keep every note and change only the timing`() {
        val keys = voicing(0, Quality.MAJ7, Tension.NINE)
        Texture.entries.forEach { t -> assertEquals(keys.toSet(), textured(keys, t, 0.0, 3.0).map { it.midi }.toSet()) }
        assertEquals(1, textured(keys, Texture.BLOCK, 0.0, 3.0).map { it.start }.toSet().size)
        assertEquals(keys.size, textured(keys, Texture.ROLLED, 0.0, 3.0).map { it.start }.toSet().size)
        assertTrue(textured(keys, Texture.COMP, 0.0, 3.0).any { it.start == 1.5 })
        val r = Random(9)
        val seventhsQs = (1..100).map { Ear.next(EarChapter.EAR_SEVENTHS, null, r) }
        assertTrue(seventhsQs.all { it.style == VoicingStyle.INVERSION } && seventhsQs.map { it.rotation }.toSet().size == 4)
        assertTrue((1..100).map { Ear.next(EarChapter.EAR_SMOOTH_PULL, null, r) }.all { it.style == VoicingStyle.TOP })
    }
}
