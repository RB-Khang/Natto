package dev.natto.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SoundsTest {
    private fun p(s: String) = Pitch.parse(s)

    /** Records what the player asks for, with the frame each call happened at. */
    private class FakeSynth : Synth {
        var frame = 0L
        val log = mutableListOf<String>()
        override fun noteOn(midi: Int, velocity: Int, channel: Int) { log += "$frame on $midi" }
        override fun noteOff(midi: Int, channel: Int) { log += "$frame off $midi" }
        override fun allOff() { log += "$frame alloff" }
        override fun render(out: FloatArray, frames: Int) { frame += frames }
    }

    @Test fun `events are sample accurate, offs before ons at the same sample`() {
        val ph = Phrase(listOf(PlayNote(60, 0.0, 1.0), PlayNote(60, 1.0, 1.0)), bpm = 60.0)
        val ev = schedule(ph, 1000)
        assertEquals(listOf("0 true", "1000 false", "1000 true", "2000 false"), ev.map { "${it.sample} ${it.on}" })
    }

    @Test fun `the player fires events at their sample whatever the block size`() {
        val ph = Phrase(listOf(PlayNote(60, 0.0, 0.5), PlayNote(64, 0.75, 0.25)), bpm = 60.0)
        val s = FakeSynth()
        val pl = PhrasePlayer(ph, s, sampleRate = 1000, tailFrames = 100)
        val buf = FloatArray(2 * 256)
        repeat(8) { pl.render(buf, 256) }
        assertEquals(listOf("0 on 60", "500 off 60", "750 on 64", "1000 off 64"), s.log)
        assertTrue(pl.done)
    }

    @Test fun `the audio thread renders into the same buffer every block`() {
        val used = mutableListOf<FloatArray>()
        val s = object : Synth {
            var n = 0
            override fun noteOn(midi: Int, velocity: Int, channel: Int) {}
            override fun noteOff(midi: Int, channel: Int) {}
            override fun allOff() {}
            override fun render(out: FloatArray, frames: Int) { used += out; for (i in 0 until frames * 2) out[i] = (n++).toFloat() }
        }
        val pl = PhrasePlayer(Phrase(listOf(PlayNote(60, 0.0, 0.1)), bpm = 60.0), s, sampleRate = 1000)   // an event at 100 splits a block
        val buf = FloatArray(2 * 64)
        val heard = (1..4).flatMap { pl.render(buf, 64); buf.toList() }
        assertEquals(List(2 * 256) { it.toFloat() }, heard)
        assertTrue(used.all { it === used[0] })
    }

    @Test fun `a looping phrase restarts and releases everything at the loop point`() {
        val ph = Phrase(listOf(PlayNote(48, 0.0, 2.0)), bpm = 60.0, loopBeats = 1.0)   // note longer than the loop
        val s = FakeSynth()
        val pl = PhrasePlayer(ph, s, sampleRate = 100)
        val buf = FloatArray(2 * 64)
        repeat(4) { pl.render(buf, 64) }                       // 256 frames = 2.56 loops
        assertEquals(listOf("0 on 48", "100 alloff", "100 on 48", "200 alloff", "200 on 48"), s.log)
        assertFalse(pl.done)
    }

    @Test fun `chords are voiced root low, the rest close above G3`() {
        val f7 = modeChords(p("C4"), Mode.DORIAN)[3]
        assertEquals("F7", f7.name)
        assertEquals(listOf(41, 57, 60, 63), Sounds.voicing(f7))   // F2 | A3 C4 E♭4
    }

    @Test fun `scale over drone plays 1 to 8 and back over root and fifth`() {
        val ph = Sounds.scaleOverDrone(p("D4"), Mode.DORIAN)
        val melody = ph.notes.filter { it.midi >= 60 }.map { it.midi }
        assertEquals(listOf(62, 64, 65, 67, 69, 71, 72, 74, 72, 71, 69, 67, 65, 64, 62), melody)
        assertEquals(setOf(38, 45), ph.notes.filter { it.midi < 60 }.map { it.midi }.toSet())   // D2 + A2
    }

    @Test fun `colour compare plays the reference note, then the mode's colour note`() {
        val ph = Sounds.colourCompare(p("D4"), Mode.DORIAN)
        val melody = ph.notes.filter { it.midi >= 60 }.sortedBy { it.start }.map { it.midi }
        assertEquals(listOf(69, 70, 72, 70, 62, 69, 71, 72, 71, 62), melody)   // … B♭ … then … B …
        assertTrue(Sounds.colourCompare(p("C4"), Mode.IONIAN).notes.isEmpty())
    }

    @Test fun `vamps loop one bar per chord and every mode has a use`() {
        val ph = Sounds.vamp(p("D4"), Mode.DORIAN, listOf(1, 4))
        assertEquals(8.0, ph.loopBeats)
        assertEquals(setOf(38, 43), ph.notes.filter { it.midi < 48 }.map { it.midi }.toSet())   // D2, G2 roots: i7 – IV7
        assertEquals(Mode.entries.toSet(), ModeUses.ALL.keys)
        ModeUses.ALL.values.forEach { u -> u.vamps.flatten().forEach { assertTrue(it in 1..7, u.mode.name) } }
        assertTrue(ModeUses.ALL.getValue(Mode.LOCRIAN).laterInV1)
    }
}
