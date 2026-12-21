package dev.natto.core

import kotlin.random.Random
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ComboTest {
    private val keysChannels = setOf(Inst.PIANO.channel, Inst.RHODES.channel)

    @Test fun `every mix question has the band, the keys rootless, and the tension only in the keys`() {
        val r = Random(7)
        listOf(EarChapter.EAR_MIX_AB, EarChapter.EAR_MIX_PULL, EarChapter.EAR_MIX_NAME).forEach { ch ->
            var prev: EarQuestion? = null
            repeat(300) {
                val q = Ear.next(ch, prev, r).also { prev = it }
                val g = q.groove!!
                val p = Ear.phrase(q)
                assertEquals(g.bpm, p.bpm)
                val channels = p.notes.map { it.channel }.toSet()
                assertTrue(g.bass.channel in channels && g.kit.channel in channels && q.keysInst.channel in channels, "$q")
                assertEquals(g.pad, Inst.PAD.channel in channels)
                // Bass under the keys; the keys leave the root to the bass.
                val bass = p.notes.filter { it.channel == g.bass.channel }
                assertTrue(bass.all { it.midi in 27..52 }, "bass ${bass.map { it.midi }}")
                val keys = p.notes.filter { it.channel in keysChannels }
                assertTrue(keys.all { it.midi >= 46 }, "keys ${keys.map { it.midi }}")
                // The pad never sounds the tension (so A and B differ only in the keys).
                val tensionPc = Math.floorMod(q.rootPc + q.tension!!.semis, 12)
                if (ch.kind == EarKind.AB) assertFalse(p.notes.any { it.channel == Inst.PAD.channel && Math.floorMod(it.midi, 12) == tensionPc })
            }
        }
    }

    @Test fun `A and B in the band differ only in the keys' tension note`() {
        val r = Random(3)
        repeat(200) {
            val q = Ear.next(EarChapter.EAR_MIX_AB, null, r)
            val with = Ear.single(q, true); val without = Ear.single(q, false)
            assertEquals(with.notes.filter { it.channel !in keysChannels }, without.notes.filter { it.channel !in keysChannels })
            val tensionPc = Math.floorMod(q.rootPc + q.tension!!.semis, 12)
            assertTrue(with.notes.any { it.channel in keysChannels && Math.floorMod(it.midi, 12) == tensionPc })
        }
    }

    @Test fun `layers switch off by channel and the chord stays`() {
        val q = Ear.next(EarChapter.EAR_MIX_PULL, null, Random(1)).copy(groove = Groove.BALLAD, keysInst = Inst.RHODES)
        val p = Ear.phrase(q)
        val quiet = p.without(Groove.BALLAD.layers.flatMap { it.channels }.toSet())
        assertTrue(quiet.notes.isNotEmpty() && quiet.notes.all { it.channel == Inst.RHODES.channel })
        assertEquals(listOf(Layer.BASS, Layer.DRUMS), Groove.SWING.layers)
    }

    @Test fun `walking bass ends each bar a half step from the next root`() {
        val notes = Combo.backing(listOf(BandChord(2, Quality.MIN7), BandChord(7, Quality.DOM7), BandChord(0, Quality.MAJ7)), Groove.SWING, Random(5))
            .filter { it.channel == Inst.UPRIGHT_BASS.channel }
        assertEquals(12, notes.size)
        assertEquals(Combo.bassRoot(2), notes[0].midi)
        val g = Combo.bassRoot(7)
        assertTrue(notes[3].midi == g - 1 || notes[3].midi == g + 1)
        assertEquals(g, notes[4].midi)
    }

    @Test fun `the channels match the soundfont presets the app sets up`() {
        assertEquals(Inst.entries.size, Inst.entries.map { it.channel }.toSet().size)
        assertTrue(Inst.BAND.none { it.channel == 0 })
    }
}
