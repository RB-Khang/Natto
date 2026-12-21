package dev.natto.core

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * One piece of the kit as drum notation writes it (the common five-line layout: kick in the bottom
 * space, snare in the third, cymbals as x heads on and above the top line) and the General MIDI key
 * the standard kit plays it with. [position] is a staff position on the percussion clef (0 = bottom
 * line), the same pitches as treble so [Notation] tokens work: kick "F4", snare "C5", hi-hat "G5".
 */
enum class Drum(val position: Int, val key: Int, val cross: Boolean, val vi: String, val en: String) {
    CRASH(10, 49, true, "Crash", "Crash"),
    HIHAT(9, 42, true, "Hi-hat", "Hi-hat"),
    RIDE(8, 51, true, "Ride", "Ride"),
    HIGH_TOM(7, 50, false, "Tom cao", "High tom"),
    MID_TOM(6, 47, false, "Tom giữa", "Mid tom"),
    SNARE(5, 38, false, "Snare", "Snare"),
    FLOOR_TOM(3, 43, false, "Tom sàn", "Floor tom"),
    KICK(1, 36, false, "Kick", "Kick");

    val pitch: Pitch get() = Clef.PERCUSSION.pitchAt(position)
    val txt: Txt get() = Txt(vi, en)
    /** Cymbals ring; drums are short. */
    val length: Double get() = if (this == CRASH || this == RIDE) 2.0 else if (this == HIHAT) 0.25 else 0.5

    companion object {
        fun at(position: Int): Drum? = entries.firstOrNull { it.position == position }
        fun of(p: Pitch): Drum? = at(Clef.PERCUSSION.position(p))
    }
}

/**
 * One bar of 4/4 on a sixteenth grid: [hits][i] = the drums struck on sixteenth i (0..15).
 * Written as notes per beat at the coarsest value that holds the beat's hits (a quarter, eighths or
 * sixteenths); an empty spot is a rest of that value.
 */
data class DrumBar(val hits: List<Set<Drum>>) {
    init { require(hits.size == 16) }

    /** The sixteenths where [d] is struck. */
    fun slots(d: Drum): List<Int> = hits.indices.filter { d in hits[it] }

    fun with(d: Drum, slots: Iterable<Int>): DrumBar = DrumBar(hits.mapIndexed { i, s -> if (i in slots) s + d else s })

    /** The bar as staff notes on the percussion clef (all stems up, one voice). */
    fun notes(): List<StaffNote> {
        val out = mutableListOf<StaffNote>()
        for (beat in 0 until 4) {
            val cell = hits.subList(beat * 4, beat * 4 + 4)
            val step = when {
                cell[1].isEmpty() && cell[2].isEmpty() && cell[3].isEmpty() -> 4
                cell[1].isEmpty() && cell[3].isEmpty() -> 2
                else -> 1
            }
            val d = when (step) { 4 -> Duration.QUARTER; 2 -> Duration.EIGHTH; else -> Duration.SIXTEENTH }
            for (i in 0 until 4 step step) {
                val s = cell[i]
                out += if (s.isEmpty()) StaffNote.rest(d) else StaffNote(s.sortedBy { it.position }.map { it.pitch }, d)
            }
        }
        return out
    }

    /** Each note of [notes] → the sixteenth it starts on (for marks and the playhead). */
    fun noteSlots(): List<Int> {
        var t = 0
        return notes().map { n -> (t / (PPQ / 4)).also { t += n.duration.ticks } }
    }

    fun score(): Score = Score(Clef.PERCUSSION, time = TimeSig.FOUR_FOUR, notes = notes())

    /** The bar in [Notation] tokens (lesson figures). */
    fun notation(): String = notes().joinToString(" ") { n ->
        val d = when (n.duration.base) { 4 -> "q"; 8 -> "e"; else -> "s" }
        if (n.rest) "R:$d" else n.pitches.joinToString("+") { Names.ascii(it) } + ":$d"
    }

    companion object {
        val EMPTY = DrumBar(List(16) { emptySet() })

        /** Eighth-note positions (0 = "1", 1 = "1 &", … 7 = "4 &") as sixteenths. */
        fun eighths(vararg e: Int): List<Int> = e.map { it * 2 }

        /** Hi-hat eighths, snare and kick on the given eighths: the grooves the chapters use. */
        fun groove(kick: List<Int>, snare: List<Int> = listOf(2, 6), hat: List<Int> = (0..7).toList()): DrumBar =
            EMPTY.with(Drum.HIHAT, eighths(*hat.toIntArray())).with(Drum.SNARE, eighths(*snare.toIntArray())).with(Drum.KICK, eighths(*kick.toIntArray()))
    }
}

/** The two tapping chapters of Part 8: a groove read off the staff, kick on the left pad, snare on the right; the app plays the hi-hat. */
enum class DrumChapter(val grooves: List<Pair<List<Int>, List<Int>>>, val goal: Goal) {
    /** Backbeat: snare on 2 and 4, the kick on 1 and 3 and their "&"s, or on every beat (four on the floor). */
    DRUM_BACKBEAT(listOf(
        listOf(0, 4) to listOf(2, 6), listOf(0, 1, 4) to listOf(2, 6), listOf(0, 4, 5) to listOf(2, 6),
        listOf(0, 1, 4, 5) to listOf(2, 6), listOf(0, 2, 4, 6) to listOf(2, 6), listOf(0) to listOf(2, 6),
    ), Goal(6, accuracy = 0.8, avgMs = Int.MAX_VALUE)),
    /** Off the beat: the kick on "2 &" / "4 &", half-time (snare on 3 only), a snare on "4 &". */
    DRUM_OFFBEAT(listOf(
        listOf(0, 3, 4) to listOf(2, 6), listOf(0, 5, 7) to listOf(2, 6), listOf(0, 3, 5) to listOf(2, 6),
        listOf(0, 5) to listOf(4), listOf(0, 1, 7) to listOf(4), listOf(0, 4) to listOf(2, 6, 7), listOf(0, 3) to listOf(2, 6, 7),
    ), Goal(6, accuracy = 0.8, avgMs = Int.MAX_VALUE));

    fun bars(): List<DrumBar> = grooves.map { (k, s) -> DrumBar.groove(k, s) }
}

/** A tapped groove graded per pad, with one output delay taken out of both (the same speaker). */
data class DrumGrade(val kick: TapScore, val snare: TapScore, val latencyMs: Int) {
    val clean: Boolean get() = listOf(kick, snare).all { s -> s.results.all { it.grade == TapGrade.ON_TIME } && s.extraTaps == 0 }
    val onTime: Int get() = kick.onTime + snare.onTime
    val hits: Int get() = kick.results.size + snare.results.size
}

object Drums {
    /** GM side stick: the count-in. */
    const val STICKS = 37
    const val BPM = 80.0
    val CHANNEL: Int get() = Inst.STANDARD_KIT.channel
    private val SIXTEENTH = PPQ / 4

    fun next(ch: DrumChapter, previous: DrumBar?, random: Random = Random.Default): DrumBar =
        ch.bars().filter { it != previous }.let { it[random.nextInt(it.size)] }

    /** One hit on the kit (the drum map drill, a tapped pad). */
    fun hit(d: Drum): Phrase = Phrase(listOf(PlayNote(d.key, 0.0, d.length, 100, CHANNEL)), 90.0)

    private fun velocity(d: Drum, slot: Int): Int = when (d) {
        Drum.HIHAT, Drum.RIDE -> if (slot % 4 == 0) 82 else 62
        Drum.KICK, Drum.SNARE -> 104
        else -> 96
    }

    /**
     * The bar played [times] times after [countIn] beats of sticks, on the standard kit. [only] =
     * the drums to sound (null = all): the tapping chapters play the hi-hat and leave kick and snare
     * to the pads.
     */
    fun phrase(bar: DrumBar, bpm: Double = BPM, times: Int = 1, countIn: Int = 0, only: Set<Drum>? = null): Phrase {
        val notes = mutableListOf<PlayNote>()
        repeat(countIn) { b -> notes += PlayNote(STICKS, b.toDouble(), 0.2, if (b == 0) 110 else 90, CHANNEL) }
        repeat(times) { r ->
            bar.hits.forEachIndexed { i, set ->
                set.filter { only == null || it in only }.forEach { d ->
                    notes += PlayNote(d.key, countIn + r * 4 + i / 4.0, d.length, velocity(d, i), CHANNEL)
                }
            }
        }
        return Phrase(notes, bpm)
    }

    /** Several bars of [Notation] on the percussion clef played on the kit (lesson Listen buttons). */
    fun playNotation(text: String, start: Double = 0.0): List<PlayNote> {
        val out = mutableListOf<PlayNote>()
        var t = start
        for (it in Notation.parse(text)) {
            if (!it.rest) it.pitches.forEach { p -> Drum.of(p)?.let { d -> out += PlayNote(d.key, t, d.length, if (d.cross) 78 else 100, CHANNEL) } }
            t += it.duration.ticks.toDouble() / PPQ
        }
        return out
    }

    /** Where [d] is struck in a bar repeated [times] times, in ms from the first downbeat. */
    fun expectedMs(bar: DrumBar, d: Drum, bpm: Double, times: Int): List<Int> {
        val msPerTick = 60_000.0 / bpm / PPQ
        return (0 until times).flatMap { r -> bar.slots(d).map { ((r * 4 * PPQ + it * SIXTEENTH) * msPerTick).roundToInt() } }
    }

    /**
     * Grade the pads: the median offset of every tap near a hit (clamped −60..300 ms, the phone's
     * output delay) is taken out of both pads, then each pad is graded against its drum.
     */
    fun grade(bar: DrumBar, bpm: Double, times: Int, kickTaps: List<Int>, snareTaps: List<Int>, onTimeMs: Int = 90, windowMs: Int = 200): DrumGrade {
        val k = expectedMs(bar, Drum.KICK, bpm, times); val s = expectedMs(bar, Drum.SNARE, bpm, times)
        fun offs(expected: List<Int>, taps: List<Int>) = expected.mapNotNull { e -> taps.minByOrNull { abs(it - e) }?.let { it - e }?.takeIf { abs(it) <= 300 } }
        val all = (offs(k, kickTaps) + offs(s, snareTaps)).sorted()
        val latency = if (all.isEmpty()) 0 else all[all.size / 2].coerceIn(-60, 300)
        return DrumGrade(gradeTapsAt(k, kickTaps.map { it - latency }, onTimeMs, windowMs),
            gradeTapsAt(s, snareTaps.map { it - latency }, onTimeMs, windowMs), latency)
    }

    /** "1 · 1& · 3" : where [d] falls in the bar, counted in eighths ("&" = the half beat). */
    fun countOf(bar: DrumBar, d: Drum): String = bar.slots(d).joinToString(" · ") { s -> "${s / 4 + 1}" + if (s % 4 == 2) "&" else "" }
}
