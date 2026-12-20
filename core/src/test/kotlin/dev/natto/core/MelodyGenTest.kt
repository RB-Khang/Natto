package dev.natto.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.File
import kotlin.random.Random

class MelodyGenTest {
    private fun p(s: String) = Pitch.parse(s)
    private val keys = listOf("C4" to false, "G4" to false, "F4" to false, "D4" to false, "Bb4" to false,
        "A4" to true, "E4" to true, "D4" to true).map { p(it.first) to it.second }

    private fun specFor(seed: Int, level: Int): MelodySpec {
        val r = Random(seed * 31L + level)
        val three = seed % 5 == 0
        return MelodyGen.randomSpec(keys, if (seed % 2 == 0) 4 else 2, level, r,
            twoPerBar = !three && seed % 3 == 0, time = if (three) TimeSig.THREE_FOUR else TimeSig.FOUR_FOUR)
    }

    @Test fun `10 000 seeds per level validate, notate in whole bars and keep the rhythm rules`() {
        for (level in 1..5) for (seed in 0 until 10_000) {
            val spec = specFor(seed, level)
            val m = MelodyGen.generate(spec, seed.toLong())
            val errs = MelodyRules.validate(m)
            assertTrue(errs.isEmpty(), "level $level seed $seed $spec: $errs")
            val text = MelodyGen.notation(m)
            val items = Notation.parse(text)
            assertEquals(m.notes.size, items.size)
            assertEquals(spec.bars * spec.time.beats.toDouble(), Notation.beats(text), 1e-9)
            // rule 4: never two rests in a row, no rest on beat 1 of bar 1 below L3
            m.notes.zipWithNext().forEach { (a, b) -> assertFalse(a.isRest && b.isRest, text) }
            if (level < 3) assertFalse(m.notes.any { it.isRest }, text)
            // rule 1: cells of the level only
            if (level < 2) assertTrue(m.notes.all { it.duration.base <= 4 && it.duration.dots == 0 || it.duration == Duration.DOTTED_HALF }, text)
            if (level < 4) assertTrue(m.notes.none { it.tie || it.duration == Duration.DOTTED_QUARTER }, text)
        }
    }

    @Test fun `bass clef melodies stay in the bass ranges`() {
        for (level in 1..5) for (seed in 0 until 500) {
            val spec = specFor(seed, level).copy(clef = Clef.BASS)
            val m = MelodyGen.generate(spec, seed.toLong())
            assertTrue(MelodyRules.validate(m).isEmpty(), "bass L$level seed $seed")
            val (lo, hi) = MelodyRules.range(level, Clef.BASS)
            assertTrue(m.notes.mapNotNull { it.pitch }.all { it.midi in lo.midi..hi.midi })
        }
    }

    @Test fun `same seed same melody, other seeds vary`() {
        val spec = MelodySpec(p("G4"), false, listOf(listOf("G"), listOf("C"), listOf("D"), listOf("G")), level = 3)
        assertEquals(MelodyGen.generate(spec, 42), MelodyGen.generate(spec, 42))
        assertTrue((0L until 20L).map { MelodyGen.notation(MelodyGen.generate(spec, it)) }.toSet().size > 10)
    }

    @Test fun `notation scores with the key and plays with backing`() {
        val spec = MelodySpec(p("F4"), false, listOf(listOf("F", "B♭"), listOf("C", "F")), level = 4)
        val m = MelodyGen.generate(spec, 7)
        val score = Notation.score(Figure.Staff(MelodyGen.notation(m), Clef.TREBLE, m.keyFifths, spec.time))
        assertEquals(-1, score.key.fifths)
        assertTrue(score.notes.first().chord == "F")
        assertEquals("B♭", m.chordAt(2.0))
        val ph = MelodyGen.phrase(m)
        assertTrue(ph.notes.any { it.midi in 36..47 && it.start == 2.0 })          // B♭ root at the change
        assertTrue(ph.notes.filter { it.midi >= 55 && it.velocity == 96 }.isNotEmpty())
        assertEquals(m.notes.count { !it.isRest } - m.notes.count { it.tie }, MelodyGen.phrase(m, backing = false).notes.size)
    }

    @Test fun `spelling comes from the key, never from sharpOf`() {
        for (seed in 0 until 300) {
            for ((tonic, letter, alter) in listOf(Triple("G4", Letter.F, 1), Triple("F4", Letter.B, -1), Triple("D4", Letter.C, 1), Triple("Bb4", Letter.E, -1))) {
                val spec = MelodyGen.randomSpec(listOf(p(tonic) to false), 4, 1 + seed % 5, Random(seed))
                MelodyGen.generate(spec, seed.toLong()).notes.mapNotNull { it.pitch }.filter { it.letter == letter }
                    .forEach { assertEquals(alter, it.alter, "$tonic seed $seed") }
            }
        }
        val src = File("src/main/kotlin/dev/natto/core/MelodyGen.kt")
        if (src.exists()) assertFalse("sharpOf" in src.readText())
    }

    @Test fun `minor raised 7th only over V or V7`() {
        var raised = 0
        for (seed in 0 until 2000) {
            val spec = MelodyGen.randomSpec(keys.filter { it.second }, 4, 2 + seed % 4, Random(seed), twoPerBar = seed % 2 == 0)
            val m = MelodyGen.generate(spec, seed.toLong())
            val key = KeyCtx(spec)
            var t = 0
            for (n in m.notes) {
                val pitch = n.pitch
                if (pitch != null && !key.inScale(pitch)) {
                    assertTrue(key.isRaised7(pitch), "$pitch in ${spec.tonic}")
                    val c = MelodyRules.chordAt(spec, t)
                    assertTrue(key.isVType(c), "${pitch.name} over ${c.name}")
                    raised++
                }
                t += n.duration.ticks
            }
        }
        assertTrue(raised > 50, "raised 7ths seen: $raised")
    }

    @Test fun `chord for melody items fit exactly one option`() {
        val r = Random(5)
        for (i in 0 until 600) {
            val tonic = listOf("C4", "G4", "F4", "D4", "Bb4")[i % 5]
            val item = MelodyGen.chordForMelody(p(tonic), r)
            assertEquals(3, item.options.size)
            assertEquals(4.0, Notation.beats(item.notation), 1e-9)
            assertFalse('[' in item.notation)
            val sets = item.options.map { Lessons.parseChord(it).first.pitchClasses }
            var t = 0
            val strong = mutableSetOf<Int>()
            Notation.parse(item.notation).forEach {
                val d = it.duration.ticks
                if (!it.rest && (t % (2 * PPQ) == 0 || d > PPQ)) strong += Math.floorMod(it.pitches[0].midi, 12)
                t += d
            }
            assertEquals(listOf(item.answer), sets.indices.filter { sets[it].containsAll(strong) }, "${item.notation} ${item.options}")
        }
        assertEquals(listOf("C", "F", "G"), MelodyGen.chordForMelody(p("C4"), Random(1)).options)
        assertEquals(listOf("B♭", "E♭", "F"), MelodyGen.chordForMelody(p("Bb4"), Random(1)).options)
    }

    @Test fun `progressions spell in the key`() {
        assertEquals("E", MelodyGen.romanChord(p("A4"), true, "V"))
        assertEquals("Bm7♭5", MelodyGen.romanChord(p("A4"), true, "iiø"))
        assertEquals("F♯m", MelodyGen.romanChord(p("D4"), false, "iii"))
        assertEquals("B♭", MelodyGen.romanChord(p("D4"), true, "♭VI"))
        assertEquals(ChordQuality.HALF_DIM7, Lessons.parseChord("Bm7♭5").first.quality)
    }

    // ---- the hand-written examples (CURRICULUM.md "Checked examples"), notes copied from lessons/P2, P4, P5 ----

    private data class Fixed(val name: String, val tonic: String, val minor: Boolean, val chords: String, val notes: String, val inLessons: Boolean = true)

    private val fixed = listOf(
        Fixed("2.7 Chiều qua ngõ (C)", "C4", false, "C | C G | C F | G C",
            "E4:q D4:q C4:q E4:q G4:e F4:e E4:q D4:h E4:q G4:q A4:q C5:q D5:e C5:e B4:q C5:h"),
        Fixed("4.2 Chiều qua ngõ in C (bars 1-2)", "C4", false, "C | C G", "[C]E4:q D4:q C4:q E4:q | [C]G4:e F4:e E4:q [G]D4:h"),
        Fixed("4.2 Chiều qua ngõ in G", "G4", false, "G | G D", "[G]B4:q A4:q G4:q B4:q | [G]D5:e C5:e B4:q [D]A4:h"),
        Fixed("4.5 same shape in A minor", "A4", true, "Am | Am Em", "[Am]C5:q B4:q A4:q C5:q | [Am]E5:e D5:e C5:q [Em]B4:h"),
        Fixed("4.3/4.6 G-major line", "G4", false, "G | D G", "[G]B4:q A4:q G4:q B4:q | [D]A4:q F#4:q [G]G4:h"),
        Fixed("5.2 Bến nước (C)", "C4", false, "C | G | Am | F", "[C]E4:q G4:q C5:h | [G]D5:q C5:q B4:h | [Am]C5:q B4:q A4:h | [F]A4:q G4:q F4:h"),
        Fixed("5.2 Bến nước (G)", "G4", false, "G | D | Em | C", "[G]B3:q D4:q G4:h | [D]A4:q G4:q F#4:h | [Em]G4:q F#4:q E4:h | [C]E4:q D4:q C4:h"),
        Fixed("5.4 bar over C + close", "C4", false, "C | G | C", "E4:q F4:q G4:q E4:q D4:h B3:h C4:w", inLessons = false),
        Fixed("5.4 bar over F + close", "C4", false, "F | G | C", "F4:q G4:q A4:q C5:q B4:h D5:h C5:w", inLessons = false),
        Fixed("5.8 lead sheet (F)", "F4", false, "F | Dm | Bb | C F", "[F]A4:q G4:q F4:q A4:q | [Dm]A4:q Bb4:q A4:h | [Bb]D5:q C5:q Bb4:q D5:q | [C]C5:q Bb4:q [F]A4:h"),
    )

    private fun strip(s: String) = s.replace(Regex("\\[[^]]*]"), "").replace("|", " ").split(Regex("\\s+")).filter { it.isNotBlank() }.joinToString(" ")

    private val lessonMelodies: List<String> by lazy {
        Curriculum.LESSONS.flatMap { l -> l.steps.flatMap { s ->
            val fig = s.figure
            listOfNotNull((fig as? Figure.Staff)?.notes, (fig as? Figure.Both)?.staff?.notes) + s.listen.mapNotNull { it.melody }
        } }.map { strip(it) }
    }

    @Test fun `the checked examples validate and are the ones in the lessons`() {
        for (f in fixed) {
            val spec = MelodySpec(p(f.tonic), f.minor, f.chords.split("|").map { bar -> bar.trim().split(" ").map { it.replace("b", "♭") } }, level = 5)
            val errs = MelodyRules.validate(MelodyGen.parse(f.notes, spec))
            assertTrue(errs.isEmpty(), "${f.name}: $errs")
            if (f.inLessons) assertTrue(strip(f.notes) in lessonMelodies, "${f.name} not found in the lessons")
        }
        // 5.4's single bars are in the lesson (closed above with a cadence for the check)
        assertTrue("E4:q F4:q G4:q E4:q" in lessonMelodies && "F4:q G4:q A4:q C5:q" in lessonMelodies)
    }

    @Test fun `the validator catches the first-draft kinds of mistakes`() {
        val spec = MelodySpec(p("C4"), false, listOf(listOf("C"), listOf("G"), listOf("C")), level = 5)
        fun errs(n: String) = MelodyRules.validate(MelodyGen.parse(n, spec))
        assertTrue(errs("E4:q F4:q G4:q E4:q D4:h B3:h C4:w").isEmpty())
        assertTrue(errs("F4:q E4:q G4:q E4:q D4:h B3:h C4:w").any { "start" in it || "chord tone" in it })      // strong non-chord tone
        assertTrue(errs("E4:q A4:q G4:q E4:q D4:h B3:h C4:w").any { "passing" in it })                          // weak NCT left by a skip
        assertTrue(errs("C4:q E4:q G4:q C5:q B4:h D5:h C5:w").any { "3 skips" in it })
        assertTrue(errs("E4:q F4:q G4:q E4:q D4:h B3:h D4:w").any { "degree" in it })
        assertTrue(errs("E4:q F4:q G4:q E4:q D4:h B3:h C4:h C4:q R:q").any { "last note" in it })
        val minor = MelodySpec(p("A4"), true, listOf(listOf("Am"), listOf("Dm"), listOf("Am")), level = 5)
        assertTrue(MelodyRules.validate(MelodyGen.parse("C5:q B4:q A4:q G#4:q A4:h F4:h E4:w", minor)).any { "spelled" in it })
    }
}
