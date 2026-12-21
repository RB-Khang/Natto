package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue

class DrumsTest {
    @Test fun `drums sit where drum notation puts them`() {
        assertEquals("F4", Drum.KICK.pitch.name); assertEquals("C5", Drum.SNARE.pitch.name); assertEquals("G5", Drum.HIHAT.pitch.name)
        assertEquals(Drum.entries.size, Drum.entries.map { it.position }.toSet().size)
        assertEquals(Drum.RIDE, Drum.of(Pitch.parse("F5")))
    }

    @Test fun `a groove is written per beat at the coarsest value`() {
        val rock = DrumBar.groove(listOf(0, 4))
        assertEquals("G5+F4:e G5:e G5+C5:e G5:e G5+F4:e G5:e G5+C5:e G5:e".split(" ").map { it.split(":")[1] }, rock.notation().split(" ").map { it.split(":")[1] })
        assertEquals(TimeSig.FOUR_FOUR.barTicks, rock.notes().sumOf { it.duration.ticks })
        val quarters = DrumBar.EMPTY.with(Drum.KICK, listOf(0, 8))
        assertEquals(listOf(true, false, true, false).map { !it }, quarters.notes().map { it.rest })   // kick, rest, kick, rest
        assertEquals("1 · 3 · 3&", Drums.countOf(DrumBar.groove(listOf(0, 4, 5)), Drum.KICK))
    }


    @Test fun `percussion staff has stems up, x heads for cymbals, no accidentals`() {
        val laid = Engraver.layout(DrumBar.groove(listOf(0, 4)).score())
        assertTrue(laid.notes.all { it.stemUp })
        val first = laid.notes.first()
        assertEquals(setOf(1, 9), first.heads.map { it.position }.toSet())
        assertTrue(first.heads.single { it.position == 9 }.cross); assertFalse(first.heads.single { it.position == 1 }.cross)
        assertTrue(laid.notes.flatMap { it.heads }.all { it.accidental == null })
    }

    @Test fun `phrase plays on the kit and leaves the pads out when asked`() {
        val bar = DrumBar.groove(listOf(0, 4))
        val all = Drums.phrase(bar, times = 2, countIn = 4)
        assertTrue(all.notes.all { it.channel == Inst.STANDARD_KIT.channel })
        assertEquals(4, all.notes.count { it.midi == Drums.STICKS })
        assertEquals(4, all.notes.count { it.midi == Drum.KICK.key })
        val hat = Drums.phrase(bar, times = 2, countIn = 4, only = setOf(Drum.HIHAT))
        assertEquals(0, hat.notes.count { it.midi == Drum.KICK.key || it.midi == Drum.SNARE.key })
        assertEquals(16, hat.notes.count { it.midi == Drum.HIHAT.key })
    }

    @Test fun `grading per pad with the delay taken out`() {
        val bar = DrumBar.groove(listOf(0, 4))
        val k = Drums.expectedMs(bar, Drum.KICK, 80.0, 2); val s = Drums.expectedMs(bar, Drum.SNARE, 80.0, 2)
        assertEquals(listOf(0, 1500, 3000, 4500), k)
        val late = Drums.grade(bar, 80.0, 2, k.map { it + 120 }, s.map { it + 120 })
        assertTrue(late.clean); assertEquals(120, late.latencyMs)
        val swapped = Drums.grade(bar, 80.0, 2, s, k)
        assertFalse(swapped.clean)
        val missing = Drums.grade(bar, 80.0, 2, k, s.drop(1))
        assertEquals(7, missing.onTime); assertEquals(8, missing.hits)
    }

    @Test fun `chapters make full bars and never repeat the last`() {
        DrumChapter.entries.forEach { ch ->
            var prev: DrumBar? = null
            repeat(50) { val b = Drums.next(ch, prev, Random(it)); assertTrue(b != prev); assertTrue(b.slots(Drum.KICK).isNotEmpty() && b.slots(Drum.SNARE).isNotEmpty()); prev = b }
            assertTrue(Curriculum.lessonOfChapter(ch.name) != null)
        }
    }

    @Test fun `lesson drum figures play on the kit`() {
        Curriculum.lessonsOf(8).flatMap { it.steps }.flatMap { it.listen }.forEach { l ->
            val ph = Lessons.phrase(l)
            assertTrue(ph.notes.isNotEmpty() && ph.notes.all { it.channel == Inst.STANDARD_KIT.channel }, l.label.en)
        }
    }
}
