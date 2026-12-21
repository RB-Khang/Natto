package dev.natto.core

import kotlin.random.Random

/**
 * The band around the piano, for hearing tensions inside a mix (Luyện tai, after the piano-only
 * chapters). The sounds come from `assets/sf2/band.sf2`: a cut of GeneralUser GS v2.0.3 made by
 * `scripts/sf2_subset.py` (bass, electric piano, pad, three drum kits). Each instrument has its own
 * channel; channel 0 stays the piano (its own soundfont).
 */
enum class Inst(val channel: Int, val bank: Int, val preset: Int) {
    PIANO(0, 0, 0),
    UPRIGHT_BASS(1, 0, 32), ELECTRIC_BASS(2, 0, 33), RHODES(3, 0, 4), PAD(4, 0, 89),
    JAZZ_KIT(5, 128, 32), BRUSH_KIT(6, 128, 40), STANDARD_KIT(7, 128, 0);

    companion object {
        /** The band's instruments (everything but the piano), for setting up the synth. */
        val BAND: List<Inst> = entries.filter { it != PIANO }
    }
}

/** What the learner can switch off to hear the chord better. KEYS (the chord) always plays. */
enum class Layer(val insts: Set<Inst>) {
    BASS(setOf(Inst.UPRIGHT_BASS, Inst.ELECTRIC_BASS)),
    DRUMS(setOf(Inst.JAZZ_KIT, Inst.BRUSH_KIT, Inst.STANDARD_KIT)),
    PAD(setOf(Inst.PAD));

    val channels: Set<Int> get() = insts.mapTo(mutableSetOf()) { it.channel }
}

/**
 * A style of accompaniment: swing (walking bass, ride, comping), ballad (bass in halves, brushes,
 * a pad holding the guide tones, chord held) and straight (electric bass, side stick and hi-hat,
 * pad, pushes). [texture] is how the chord instrument plays each bar.
 */
enum class Groove(val bpm: Double, val bass: Inst, val kit: Inst, val pad: Boolean, val texture: Texture) {
    SWING(132.0, Inst.UPRIGHT_BASS, Inst.JAZZ_KIT, false, Texture.COMP),
    BALLAD(70.0, Inst.UPRIGHT_BASS, Inst.BRUSH_KIT, true, Texture.ROLLED),
    STRAIGHT(100.0, Inst.ELECTRIC_BASS, Inst.STANDARD_KIT, true, Texture.COMP);

    /** The layers this groove has (the switches shown). */
    val layers: List<Layer> get() = listOfNotNull(Layer.BASS, Layer.DRUMS, if (pad) Layer.PAD else null)
}

/** One chord of a progression in the band: root pitch class, quality, and how many 4/4 bars it lasts. */
data class BandChord(val rootPc: Int, val quality: Quality, val bars: Int = 1)

/** Builds the band's notes for a progression. Bars are 4 beats; the chord instrument is added by the caller. */
object Combo {
    // General MIDI drum keys.
    private const val KICK = 36; private const val SIDE_STICK = 37; private const val SNARE = 38
    private const val CLOSED_HAT = 42; private const val PEDAL_HAT = 44; private const val RIDE = 51

    /** Swung eighth: the "and" of a beat at 2/3 of it. */
    private const val SWUNG = 2.0 / 3.0

    /** Bass register E1–D♯2, so the root sits under the piano's left hand. */
    fun bassRoot(pc: Int): Int = 28 + Math.floorMod(pc - 4, 12)

    /** Bass, drums and (if the groove has one) pad for [chords]; [random] only varies the walking line. */
    fun backing(chords: List<BandChord>, groove: Groove, random: Random = Random.Default): List<PlayNote> {
        val out = mutableListOf<PlayNote>()
        var bar = 0
        chords.forEachIndexed { i, c ->
            val next = chords.getOrNull(i + 1) ?: c
            repeat(c.bars) { b ->
                val at = (bar + b) * 4.0
                val lastBarOfChord = b == c.bars - 1
                out += bass(c, if (lastBarOfChord) next else c, groove, at, random)
                out += drums(groove, at, first = bar + b == 0)
            }
            if (groove.pad) out += pad(c, bar * 4.0, c.bars * 4.0)
            bar += c.bars
        }
        return out
    }

    /** One bar of bass. Swing walks (root, a chord tone, the 5th, a half step into the next root). */
    private fun bass(c: BandChord, next: BandChord, g: Groove, at: Double, r: Random): List<PlayNote> {
        val ch = g.bass.channel
        val root = bassRoot(c.rootPc)
        val fifth = root + c.quality.intervals[2]
        val third = root + c.quality.intervals[1]
        return when (g) {
            Groove.SWING -> {
                val target = bassRoot(next.rootPc)
                val approach = if (r.nextBoolean()) target - 1 else target + 1
                val second = if (r.nextBoolean()) third else root + 12
                listOf(root, second, fifth, approach).mapIndexed { i, k -> PlayNote(k, at + i, 0.95, if (i == 0) 92 else 84, ch) }
            }
            Groove.BALLAD -> listOf(PlayNote(root, at, 1.95, 88, ch), PlayNote(fifth, at + 2, 1.95, 80, ch))
            Groove.STRAIGHT -> listOf(
                PlayNote(root, at, 1.4, 92, ch), PlayNote(root, at + 1.5, 0.45, 80, ch),
                PlayNote(fifth, at + 2, 0.9, 84, ch), PlayNote(root + 12, at + 3, 0.45, 78, ch), PlayNote(root, at + 3.5, 0.45, 80, ch),
            )
        }
    }

    /** One bar of drums. [first] = the very first bar (a soft kick on 1 so the time is clear). */
    private fun drums(g: Groove, at: Double, first: Boolean): List<PlayNote> {
        val ch = g.kit.channel
        fun hit(key: Int, beat: Double, vel: Int) = PlayNote(key, at + beat, 0.25, vel, ch)
        return when (g) {
            Groove.SWING -> listOf(
                hit(RIDE, 0.0, 70), hit(RIDE, 1.0, 76), hit(RIDE, 1.0 + SWUNG, 56), hit(RIDE, 2.0, 70), hit(RIDE, 3.0, 76), hit(RIDE, 3.0 + SWUNG, 56),
                hit(PEDAL_HAT, 1.0, 62), hit(PEDAL_HAT, 3.0, 62),
                hit(KICK, 0.0, if (first) 60 else 38),
            )
            Groove.BALLAD -> (0..3).map { hit(SNARE, it.toDouble(), if (it % 2 == 1) 58 else 44) } +
                listOf(hit(PEDAL_HAT, 1.0, 50), hit(PEDAL_HAT, 3.0, 50), hit(KICK, 0.0, 46))
            Groove.STRAIGHT -> (0..7).map { hit(CLOSED_HAT, it * 0.5, if (it % 2 == 0) 64 else 48) } +
                listOf(hit(KICK, 0.0, 84), hit(KICK, 1.5, 70), hit(KICK, 2.0, 80), hit(SIDE_STICK, 1.0, 72), hit(SIDE_STICK, 3.0, 72))
        }
    }

    /** The pad holds the guide tones (3rd and 7th) around middle C: never a tension, so it is the same in A and B. */
    private fun pad(c: BandChord, at: Double, beats: Double): List<PlayNote> {
        val third = 52 + Math.floorMod(c.rootPc + c.quality.intervals[1] - 52, 12)   // E3..D♯4
        var seventh = 52 + Math.floorMod(c.rootPc + c.quality.intervals[3] - 52, 12)
        if (seventh < third) seventh += 12
        return listOf(third, seventh).map { PlayNote(it, at, beats - 0.05, 52, Inst.PAD.channel) }
    }

    /** The chord instrument's part: [keys] played with the groove's texture in every bar from [at]. */
    fun keysPart(keys: List<Int>, groove: Groove, inst: Inst, at: Double, bars: Int): List<PlayNote> =
        (0 until bars).flatMap { b ->
            val beats = if (groove.texture == Texture.COMP) 2.4 else 3.9
            textured(keys, groove.texture, at + b * 4.0, beats)
        }.map { n ->
            // Swing: the comp's "and of 2" lands on the swung eighth.
            val swungStart = if (groove == Groove.SWING && Math.floorMod(Math.round(n.start * 2).toInt(), 2) == 1) n.start + SWUNG - 0.5 else n.start
            n.copy(start = swungStart, channel = inst.channel)
        }
}
