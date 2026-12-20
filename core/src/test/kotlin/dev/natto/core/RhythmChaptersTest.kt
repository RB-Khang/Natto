package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RhythmChaptersTest {
    @Test fun `the course runs notes, then rhythm, then melodies`() {
        assertEquals(18, Course.ORDER.size)
        assertEquals("TREBLE_LANDMARKS", Course.ORDER.first())
        assertEquals("VALUES", Course.ORDER[8])
        assertEquals(listOf("TREBLE_MELODY", "BASS_MELODY"), Course.ORDER.takeLast(2))
        assertEquals(9, Course.number("VALUES"))
        assertEquals("TAP_LONG", Course.next("VALUES"))
        assertEquals(null, Course.next("BASS_MELODY"))
    }

    @Test fun `note values are worth their beats`() {
        val beats = Rhythms.VALUES.associate { (if (it.rest) "r" else "n") + it.duration to it.beats }
        assertEquals(4.0, beats["n" + Duration.WHOLE]); assertEquals(3.0, beats["n" + Duration.DOTTED_HALF])
        assertEquals(1.5, beats["n" + Duration.DOTTED_QUARTER]); assertEquals(0.5, beats["r" + Duration.EIGHTH])
        assertTrue(Rhythms.VALUES.all { it.beats in Rhythms.BEAT_CHOICES })
    }

    @Test fun `made-up bars fill exactly one bar with the chapter's cells`() {
        val r = Random(11)
        for (ch in RhythmChapter.entries.filter { it.isTap }) {
            var prev: List<Event>? = null
            repeat(200) {
                val bar = Rhythms.nextBar(ch, prev, r)
                assertEquals(ch.bars * ch.time.barTicks, barTicks(bar), "$ch $bar")
                assertTrue(onsets(bar).size >= 2)
                assertFalse(bar == prev); prev = bar
            }
        }
        val rests = (1..200).map { Rhythms.nextBar(RhythmChapter.TAP_RESTS, null, r) }
        assertTrue(rests.any { b -> b.any { it.rest } })
        val long = (1..200).flatMap { Rhythms.nextBar(RhythmChapter.TAP_LONG, null, r) }
        assertTrue(long.none { it.duration == Duration.EIGHTH })
    }

    @Test fun `syncopation items are two whole bars with a push tied over the barline`() {
        val r = Random(3)
        repeat(300) {
            val bar = Rhythms.nextBar(RhythmChapter.TAP_SYNC, null, r)
            var t = 0
            val ends = bar.map { e -> t += e.duration.ticks; t }
            val barEnd = ends.indexOf(TimeSig.FOUR_FOUR.barTicks)
            assertTrue(barEnd >= 0, "no event ends on the barline: $bar")          // so both bars are whole
            assertTrue(bar[barEnd].tiedToNext && !bar[barEnd].rest && !bar[barEnd + 1].rest, "$bar")
            assertEquals(2 * TimeSig.FOUR_FOUR.barTicks, ends.last())
        }
        val labels = Rhythms.countLabels(listOf(Event(Duration.HALF), Event(Duration.QUARTER), Event(Duration.EIGHTH, rest = true),
            Event(Duration.EIGHTH, tiedToNext = true), Event(Duration.QUARTER), Event(Duration.DOTTED_HALF)))
        assertEquals(listOf("1", "3", "(4)", "&", "(1)", "2"), labels)
    }

    @Test fun `swing is played and graded with the off-beat at two thirds of the beat`() {
        assertEquals(32, Rhythms.swingTick(24, true)); assertEquals(24, Rhythms.swingTick(24, false)); assertEquals(48, Rhythms.swingTick(48, true))
        val r = Random(9)
        repeat(100) { assertTrue(onsets(Rhythms.nextBar(RhythmChapter.TAP_SWING, null, r)).any { it % PPQ == PPQ / 2 }) }
        // Q, E E, H at 72 bpm: beats 833 ms; the "&" of 2 is at 1250 ms straight, 1389 ms swung.
        val bar = listOf(Event(Duration.QUARTER), Event(Duration.EIGHTH), Event(Duration.EIGHTH), Event(Duration.HALF))
        val swung = gradeTapsWithLatency(bar, TimeSig.FOUR_FOUR, 72.0, listOf(0, 833, 1389, 1667), swing = true)
        assertTrue(swung.clean); assertEquals(0, swung.latencyMs)
        val straight = gradeTapsWithLatency(bar, TimeSig.FOUR_FOUR, 72.0, listOf(0, 833, 1250, 1667), swing = true)
        assertFalse(straight.clean); assertEquals(TapGrade.EARLY, straight.score.results[2].grade)
        assertFalse(gradeTapsWithLatency(bar, TimeSig.FOUR_FOUR, 72.0, listOf(0, 833, 1389, 1667)).clean)   // not swing: 1389 is late
        // The answer plays swung (long–short), the clicks stay on the beat.
        val p = Rhythms.barPhrase(bar, TimeSig.FOUR_FOUR, 72.0, swing = true)
        assertEquals(listOf(4.0, 5.0, 5.0 + 2.0 / 3, 6.0), p.notes.filter { it.midi == 71 }.map { it.start })
        assertTrue(p.notes.filter { it.midi != 71 }.all { it.start == Math.floor(it.start) })
        assertEquals(1, Rhythms.eventAt(bar, 76, swing = true)); assertEquals(2, Rhythms.eventAt(bar, 76))
    }

    @Test fun `a constant delay is taken out but a real early or late hit is not`() {
        val bar = listOf(Event(Duration.QUARTER), Event(Duration.QUARTER), Event(Duration.HALF))   // hits at 0, 500, 1000 ms at 120 bpm
        val late = gradeTapsWithLatency(bar, TimeSig.FOUR_FOUR, 120.0, listOf(150, 650, 1150))
        assertEquals(150, late.latencyMs); assertTrue(late.clean)
        val rushed = gradeTapsWithLatency(bar, TimeSig.FOUR_FOUR, 120.0, listOf(150, 450, 1150))   // the 2nd hit 200 ms early
        assertFalse(rushed.clean)
        assertEquals(TapGrade.EARLY, rushed.score.results[1].grade)
        val extra = gradeTapsWithLatency(bar, TimeSig.FOUR_FOUR, 120.0, listOf(0, 500, 750, 1000))
        assertFalse(extra.clean); assertEquals(1, extra.score.extraTaps)
        assertFalse(gradeTapsWithLatency(bar, TimeSig.FOUR_FOUR, 120.0, emptyList()).clean)
    }

    @Test fun `a tie lengthens the hit instead of striking again`() {
        val bar = listOf(Event(Duration.QUARTER, tiedToNext = true), Event(Duration.EIGHTH), Event(Duration.EIGHTH), Event(Duration.HALF))
        val hits = Rhythms.barPhrase(bar, TimeSig.FOUR_FOUR, 90.0).notes.filter { it.midi == 71 }
        assertEquals(listOf(4.0, 5.5, 6.0), hits.map { it.start })
        assertEquals(0.9 + 0.5, hits[0].length, 1e-9)
    }

    @Test fun `melodies are two full bars of keys, stepping in range`() {
        val range = ReadingChapter.TREBLE_MELODY.pitches
        val r = Random(5)
        repeat(300) {
            val m = Melodies.next(range, random = r)
            assertEquals(2 * TimeSig.FOUR_FOUR.barTicks, m.sumOf { it.second.ticks })
            assertTrue(m.all { it.first in range })
            m.zipWithNext().forEach { (a, b) -> assertTrue(kotlin.math.abs(a.first.diatonic - b.first.diatonic) in 1..3) }
        }
        val p = Melodies.phrase(listOf(Pitch.parse("C4") to Duration.HALF, Pitch.parse("E4") to Duration.QUARTER))
        assertEquals(listOf(0.0, 2.0), p.notes.map { it.start })
    }

    @Test fun `the count is written under the notes, rests and ties in brackets`() {
        val bar = listOf(Event(Duration.QUARTER, tiedToNext = true), Event(Duration.EIGHTH), Event(Duration.EIGHTH),
            Event(Duration.QUARTER, rest = true), Event(Duration.QUARTER))
        assertEquals(listOf("1", "(2)", "&", "(3)", "4"), Rhythms.countLabels(bar))
        assertEquals(listOf("1", "2", "&", "3"), Rhythms.countLabels(listOf(Event(Duration.QUARTER), Event(Duration.EIGHTH), Event(Duration.EIGHTH), Event(Duration.HALF))))
        assertEquals(0, Rhythms.eventAt(bar, 0)); assertEquals(2, Rhythms.eventAt(bar, 72)); assertEquals(null, Rhythms.eventAt(bar, 192))
    }
}
