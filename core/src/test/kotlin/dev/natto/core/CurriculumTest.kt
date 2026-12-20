package dev.natto.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/** Guards the lesson data written in lessons/P1.kt … P7.kt. */
class CurriculumTest {
    private val all = Curriculum.LESSONS

    private fun txts(l: Lesson): List<Txt> = listOf(l.title, l.canDo) + listOfNotNull(l.realPiano) +
        l.steps.flatMap { s -> listOf(s.heading, s.body) + s.listen.map { it.label } +
            listOfNotNull(s.tryIt?.prompt, s.tryIt?.explain) + (s.tryIt?.options ?: emptyList()) }

    @Test fun `every text has both languages`() {
        all.forEach { l -> txts(l).forEach { assertTrue(it.vi.isNotBlank() && it.en.isNotBlank(), "${l.id}: $it") } }
        Curriculum.PARTS.forEach { assertTrue(it.title.vi.isNotBlank() && it.title.en.isNotBlank() && it.promise.en.isNotBlank(), "part ${it.number}") }
    }

    @Test fun `ids are unique, 2 to 5 steps, links point at real lessons`() {
        assertEquals(all.size, all.map { it.id }.toSet().size)
        all.forEach { l ->
            assertTrue(l.steps.size in 2..5, "${l.id} has ${l.steps.size} steps")
            (l.needs + l.links).forEach { assertTrue(Curriculum.lesson(it) != null, "${l.id} → $it") }
            assertTrue(l.practice.isNotEmpty(), "${l.id} has no practice")
            l.practice.forEach { p -> assertTrue(p in Curriculum.BUILT || p in Curriculum.PLANNED, "${l.id}: unknown chapter $p") }
        }
    }

    @Test fun `every figure, listen and try-it parses and plays`() {
        all.forEach { l -> l.steps.forEach { s ->
            fun check(f: Figure?) { when (f) {
                is Figure.Staff -> { val sc = Notation.score(f); Engraver.layout(sc); f.time?.let { t ->
                    val ticks = Notation.parse(f.notes).sumOf { it.duration.ticks }
                    assertTrue(ticks % t.barTicks == 0, "${l.id}: staff not whole bars: ${f.notes}") } }
                is Figure.Keys -> (f.marked + f.labels.keys + f.low).forEach { Pitch.parse(it) }
                is Figure.Both -> { check(f.staff); check(f.keys) }
                null -> {}
            } }
            check(s.figure); check(s.tryIt?.figure)
            s.listen.forEach { assertTrue(Lessons.phrase(it).notes.isNotEmpty(), "${l.id}: empty listen ${it.label.en}") }
            s.tryIt?.let { t -> if (t.isKey) Pitch.parse(t.answer) else assertTrue(t.answer.toInt() in t.options.indices, "${l.id}: answer") }
        } }
    }

    @Test fun `every built chapter is the practice of exactly one lesson`() {
        if (all.isEmpty()) return
        Curriculum.BUILT.forEach { c ->
            val n = all.count { c in it.practice }
            if (c in Curriculum.SHARED) assertTrue(n >= 1, "chapter $c") else assertEquals(1, n, "chapter $c")
        }
    }

    @Test fun `notation parses dots, triplets, ties, rests, chords`() {
        val items = Notation.parse("[Am]A3+C4+E4:h C4:q. D4:e | R:q E4:q~ E4:e G4:e3")
        assertEquals("Am", items[0].chord); assertEquals(3, items[0].pitches.size)
        assertEquals(Duration.DOTTED_QUARTER, items[1].duration)
        assertTrue(items[3].rest); assertTrue(items[4].tie); assertTrue(items[6].duration.triplet)
        val played = Notation.playNotes("E4:q~ E4:e G4:e")
        assertEquals(2, played.size); assertEquals(1.5 * 0.92 + 0.0, played[0].length, 0.5)
        assertEquals(listOf(40, 55, 59, 62), Lessons.voiceChord("G/E").let { listOf(it[0]) + it.drop(1) }.let { listOf(it[0]) + it.drop(1).map { k -> k } })
    }
}
