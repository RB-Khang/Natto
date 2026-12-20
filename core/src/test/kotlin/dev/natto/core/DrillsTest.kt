package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue

class DrillsTest {
    private fun items(d: Drill, n: Int = 300): List<DrillItem> { val r = Random(7); return List(n) { Drills.make(d, r) } }

    @Test fun `every drill makes sound items in both languages`() {
        Drill.entries.forEach { d ->
            items(d).forEach { item ->
                assertTrue(item.prompt.vi.isNotBlank() && item.prompt.en.isNotBlank(), "$d prompt")
                assertTrue(item.explain.vi.isNotBlank() && item.explain.en.isNotBlank(), "$d explain")
                (item.figure as? Figure.Staff)?.let { Notation.score(it) }
                when (item) {
                    is ChoiceItem -> {
                        assertTrue(item.answer in item.options.indices, "$d answer")
                        assertEquals(item.options.size, item.options.toSet().size, "$d options distinct")
                        if (item.autoPlay) assertTrue(item.listen != null, "$d plays the question")
                    }
                    is KeysItem -> {
                        assertTrue(item.steps.isNotEmpty() && item.steps.all { it.isNotEmpty() }, "$d steps")
                        item.steps.flatten().forEach { assertTrue(it.alter in -1..1, "$d spelling $it") }
                    }
                }
            }
        }
    }

    @Test fun `every drill is the practice of a lesson and no longer planned`() {
        Drill.entries.forEach { d ->
            assertTrue(Curriculum.lessonOfChapter(d.name) != null, "$d")
            assertFalse(d.name in Curriculum.PLANNED, "$d")
            assertTrue(d.name in Curriculum.BUILT, "$d")
        }
    }

    @Test fun `keys items fit their keyboard window`() {
        Drill.entries.forEach { d ->
            items(d).filterIsInstance<KeysItem>().forEach { k ->
                val top = generateSequence(k.low) { it + 1 }.filter { Math.floorMod(it, 12) !in setOf(1, 3, 6, 8, 10) }.take(k.whites).last()
                when (k.mode) {
                    KeyMode.SEQUENCE -> k.steps.flatten().forEach { assertTrue(it.midi in k.low..top, "$d ${it.name} in ${k.low}..$top") }
                    else -> k.steps.flatten().forEach { p -> assertTrue((k.low..top).any { Math.floorMod(it - p.midi, 12) == 0 }, "$d ${p.name}") }
                }
            }
        }
    }

    @Test fun `nearest voicing accepts both F to G answers of the curriculum`() {
        val from = listOf("C4", "F4", "A4").map { Pitch.parse(it).midi }
        val g = Chord(Pitch.parse("G4"), ChordQuality.MAJOR).pitchClasses
        val window = 57..77
        assertEquals(6, Drills.leastMovement(from, g, window))
        assertTrue(Drills.nearestOk(from, g, listOf("B3", "D4", "G4").map { Pitch.parse(it).midi }, window))
        assertTrue(Drills.nearestOk(from, g, listOf("D4", "G4", "B4").map { Pitch.parse(it).midi }, window))
        assertFalse(Drills.nearestOk(from, g, listOf("G4", "B4", "D5").map { Pitch.parse(it).midi }, window))
        assertFalse(Drills.nearestOk(from, g, listOf("G4", "B4").map { Pitch.parse(it).midi }, window))
    }

    @Test fun `diatonic chords and numerals`() {
        val c = Pitch.parse("C4")
        assertEquals(listOf("C", "Dm", "Em", "F", "G", "Am", "Bdim"), (1..7).map { Diatonic.chord(c, false, it, false).name })
        assertEquals("Bm7♭5", Diatonic.chord(c, false, 7, true).name)
        val a = Pitch.parse("A4")
        assertEquals("E7", Diatonic.chord(a, true, 5, true).name)
        assertEquals("G♯", Diatonic.chord(a, true, 5, true).notes[1].pitchClassName)
        assertEquals("F♯", Diatonic.chord(Pitch.parse("G4"), false, 7, false).root.pitchClassName)
    }

    @Test fun `key reading spells naturals by the signature`() {
        assertEquals("F♯4", KeySignature(1).spell(Pitch.parse("F4")).name)
        assertEquals("E♭4", KeySignature(-2).spell(Pitch.parse("E4")).name)
        assertEquals("A4", KeySignature(-2).spell(Pitch.parse("A4")).name)
    }
}
