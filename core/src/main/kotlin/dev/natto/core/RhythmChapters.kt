package dev.natto.core

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Nhịp phách chapters (after the note chapters): first what each note value and rest is worth,
 * then reading a one-bar rhythm off the staff and tapping it against a metronome. Each tapping
 * chapter adds one thing; bars are made up from that chapter's beat-sized cells. [bars] > 1 = an
 * item of several bars with a push tied across each barline; [swing] = eighths written straight,
 * played and graded swung (the off-beat eighth at 2/3 of the beat).
 */
enum class RhythmChapter(val time: TimeSig, val cells: List<List<Event>>, val goal: Goal, val bars: Int = 1, val swing: Boolean = false) {
    VALUES(TimeSig.FOUR_FOUR, emptyList(), Goal(12, avgMs = 3000)),
    TAP_LONG(TimeSig.FOUR_FOUR, listOf(c(Q), c(Q), c(H), c(W)), TAP_GOAL),
    TAP_EIGHTHS(TimeSig.FOUR_FOUR, listOf(c(Q), c(H), c(E, E), c(E, E)), TAP_GOAL),
    TAP_RESTS(TimeSig.FOUR_FOUR, listOf(c(Q), c(E, E), listOf(Event(Q, rest = true)), listOf(Event(E, rest = true), Event(E)), c(H)), TAP_GOAL),
    TAP_DOTS_TIES(TimeSig.FOUR_FOUR, listOf(c(Q), c(E, E), c(DQ, E), listOf(Event(Q, tiedToNext = true), Event(E), Event(E)), c(DH)), TAP_GOAL),
    TAP_THREE(TimeSig.THREE_FOUR, listOf(c(Q), c(E, E), c(H), c(DH)), TAP_GOAL),
    TAP_SYNC(TimeSig.FOUR_FOUR, listOf(c(Q), c(E, E), c(DQ, E), listOf(Event(Q, tiedToNext = true), Event(E), Event(E)), c(H),
        c(E, Q, E), listOf(Event(E, rest = true), Event(E))), TAP_GOAL, bars = 2),
    TAP_SWING(TimeSig.FOUR_FOUR, listOf(c(Q), c(E, E), c(E, E), c(H)), TAP_GOAL, swing = true);

    val isTap: Boolean get() = this != VALUES
}

private val Q = Duration.QUARTER; private val E = Duration.EIGHTH; private val H = Duration.HALF
private val W = Duration.WHOLE; private val DQ = Duration.DOTTED_QUARTER; private val DH = Duration.DOTTED_HALF
private fun c(vararg d: Duration) = d.map { Event(it) }

/** A tapping chapter is done after 6 bars in a row with at least 5 played cleanly (every hit on time, no extra tap). */
private val TAP_GOAL = Goal(6, accuracy = 0.8, avgMs = Int.MAX_VALUE)

/** "What is this worth?" for the VALUES chapter: a note or rest, and its length in quarter-note beats. */
data class ValueQuestion(val duration: Duration, val rest: Boolean) {
    val beats: Double get() = duration.ticks.toDouble() / PPQ
}

object Rhythms {
    /** The values the VALUES chapter asks: the notes and rests piece-level reading needs. */
    val VALUES: List<ValueQuestion> = listOf(W, DH, H, DQ, Q, E).map { ValueQuestion(it, false) } +
        listOf(W, H, Q, E).map { ValueQuestion(it, true) }

    /** The answer buttons: beats as a musician says them. */
    val BEAT_CHOICES: List<Double> = listOf(4.0, 3.0, 2.0, 1.5, 1.0, 0.5)

    fun nextValue(previous: ValueQuestion?, random: Random = Random.Default): ValueQuestion =
        VALUES.filter { it != previous }.let { it[random.nextInt(it.size)] }

    /** How a bar of several pushes into the next: "& of 4" (or "4 &" after an off-beat 3) tied over the barline. */
    private val PUSHES = listOf(listOf(Event(E), Event(E, tiedToNext = true)), listOf(Event(E, rest = true), Event(E, tiedToNext = true)),
        listOf(Event(E), Event(Q), Event(E, tiedToNext = true)))

    /**
     * One made-up item (the chapter's [RhythmChapter.bars] bars) from its cells: cells are drawn until
     * each bar is full (a cell that would overflow is skipped), at least two hits, not the same as
     * [previous]. Several bars: each bar but the last ends in a push tied into a note on the next 1.
     * Swing: at least one off-beat eighth (else there is nothing to swing).
     */
    fun nextBar(ch: RhythmChapter, previous: List<Event>? = null, random: Random = Random.Default): List<Event> {
        require(ch.isTap)
        repeat(500) {
            val bar = mutableListOf<Event>()
            for (b in 0 until ch.bars) {
                val push = if (b < ch.bars - 1) PUSHES[random.nextInt(PUSHES.size)] else emptyList()
                var left = ch.time.barTicks - push.sumOf { it.duration.ticks }
                val start = bar.size
                while (left > 0) {
                    val fits = ch.cells.filter { cell -> cell.sumOf { it.duration.ticks } <= left }
                    if (fits.isEmpty()) break
                    val cell = fits[random.nextInt(fits.size)]
                    bar += cell; left -= cell.sumOf { it.duration.ticks }
                }
                if (left != 0 || (b > 0 && bar[start].rest)) { bar.clear(); break }
                bar += push
            }
            val ok = bar.isNotEmpty() && onsets(bar).size >= 2 && bar != previous &&
                (!ch.swing || onsets(bar).any { it % PPQ == PPQ / 2 })
            if (ok) return bar
        }
        error("no bar for $ch")
    }

    /** Where a written tick is played: swung, an off-beat eighth moves to 2/3 of its beat. */
    fun swingTick(tick: Int, swing: Boolean): Int = if (swing && tick % PPQ == PPQ / 2) tick + PPQ / 6 else tick

    /** The metronome: [countIn] beats of count-in, then the bar's beats; accent on each 1. Beats are quarter notes. */
    fun metronome(time: TimeSig, bars: Int = 1, countIn: Int = time.beats, bpm: Double): Phrase {
        val total = countIn + bars * time.beats
        return Phrase((0 until total).map { b ->
            val inBar = if (b < countIn) b else (b - countIn) % time.beats
            PlayNote(if (inBar == 0) CLICK_HIGH else CLICK_LOW, b.toDouble(), 0.12, if (b < countIn) 100 else 70)
        }, bpm)
    }

    /** The bar (or bars) played on one note after the count-in (what it should have sounded like); [swing] = eighths swung, clicks on the beat. */
    fun barPhrase(bar: List<Event>, time: TimeSig, bpm: Double, midi: Int = 71, countIn: Int = time.beats, swing: Boolean = false): Phrase {
        var t = 0
        val notes = mutableListOf<PlayNote>()
        var prevTied = false
        for (e in bar) {
            val start = swingTick(t, swing); val end = swingTick(t + e.duration.ticks, swing)
            val beats = (end - start).toDouble() / PPQ
            if (!e.rest) {
                // A tied continuation lengthens the previous hit instead of striking again.
                if (prevTied) notes[notes.lastIndex] = notes.last().let { it.copy(length = it.length + beats) }
                else notes += PlayNote(midi, countIn + start.toDouble() / PPQ, beats * 0.9, 90)
            }
            prevTied = !e.rest && e.tiedToNext
            t += e.duration.ticks
        }
        val bars = maxOf(1, t / time.barTicks)
        return Phrase(notes + metronome(time, bars, countIn, bpm).notes.map { it.copy(velocity = 45) }, bpm)
    }

    /**
     * How the bar is counted, one label per event, as teachers write it under the notes: the beat
     * number on a beat (from 1 again in each bar), "&" halfway; rests and tied continuations in
     * brackets (counted, not played).
     */
    fun countLabels(bar: List<Event>, time: TimeSig = TimeSig.FOUR_FOUR): List<String> {
        var t = 0; var tiedIn = false
        return bar.map { e ->
            val word = if (t % PPQ == 0) "${t % time.barTicks / PPQ + 1}" else if (t % PPQ == PPQ / 2) "&" else "·"
            val label = if (e.rest || tiedIn) "($word)" else word
            tiedIn = !e.rest && e.tiedToNext
            t += e.duration.ticks
            label
        }
    }

    /** The event sounding at [tick] (played time, swung or not) of the bar, for the playhead while the answer plays; null past the end. */
    fun eventAt(bar: List<Event>, tick: Int, swing: Boolean = false): Int? {
        var t = 0
        bar.forEachIndexed { i, e ->
            if (tick >= swingTick(t, swing) && tick < swingTick(t + e.duration.ticks, swing)) return i
            t += e.duration.ticks
        }
        return null
    }

    const val CLICK_HIGH = 96   // C7: a short, bright piano click
    const val CLICK_LOW = 91    // G6
}

/**
 * Taps graded with the phone's output latency taken out: the speaker sounds later than the app
 * thinks, so a player in time with what they hear taps late by a constant amount. The median offset
 * of the taps near a hit (clamped to −60..+300 ms) is subtracted before [gradeTaps] judges them.
 */
data class LatencyGrade(val score: TapScore, val latencyMs: Int) {
    /** Clean = every hit on time and no stray taps. */
    val clean: Boolean get() = score.results.all { it.grade == TapGrade.ON_TIME } && score.extraTaps == 0
}

@Suppress("UNUSED_PARAMETER")
fun gradeTapsWithLatency(bar: List<Event>, time: TimeSig, bpm: Double, taps: List<Int>, onTimeMs: Int = 90, windowMs: Int = 220, swing: Boolean = false): LatencyGrade {
    val msPerTick = 60_000.0 / bpm / PPQ
    val expected = onsets(bar).map { (Rhythms.swingTick(it, swing) * msPerTick).roundToInt() }
    val offsets = expected.mapNotNull { e -> taps.minByOrNull { abs(it - e) }?.let { it - e }?.takeIf { abs(it) <= 350 } }.sorted()
    val latency = if (offsets.isEmpty()) 0 else offsets[offsets.size / 2].coerceIn(-60, 300)
    return LatencyGrade(gradeTapsAt(expected, taps.map { it - latency }, onTimeMs, windowMs), latency)
}

/**
 * Câu giai điệu: two made-up bars with pitch and rhythm (quarters, halves, eighth pairs; no rests,
 * so every note is a key to press), moving like the note groups: steps and small skips in range.
 */
object Melodies {
    private val CELLS = listOf(c(Q), c(Q), c(H), c(E, E))

    fun next(range: List<Pitch>, time: TimeSig = TimeSig.FOUR_FOUR, bars: Int = 2, random: Random = Random.Default): List<Pair<Pitch, Duration>> {
        val durations = mutableListOf<Duration>()
        repeat(bars) {
            var left = time.barTicks
            while (left > 0) {
                val cell = CELLS.filter { cl -> cl.sumOf { it.duration.ticks } <= left }.let { it[random.nextInt(it.size)] }
                durations += cell.map { it.duration }; left -= cell.sumOf { it.duration.ticks }
            }
        }
        var i = random.nextInt(range.size)
        val pitches = mutableListOf(range[i])
        while (pitches.size < durations.size) {
            val size = listOf(1, 1, 1, 2, 2, 3)[random.nextInt(6)]
            val up = if (i - size < 0) true else if (i + size >= range.size) false else random.nextBoolean()
            i += if (up) size else -size
            pitches += range[i]
        }
        return pitches.zip(durations)
    }

    /** The melody played back in time, after it has been read. */
    fun phrase(m: List<Pair<Pitch, Duration>>, bpm: Double = 80.0): Phrase {
        var t = 0.0
        return Phrase(m.map { (p, d) -> val beats = d.ticks.toDouble() / PPQ; PlayNote(p.midi, t, beats * 0.92, 88).also { t += beats } }, bpm)
    }
}

/** The whole Đọc course in order, as chapter ids: notes, then rhythm, then melodies (pitch + rhythm). */
object Course {
    /** Reading drills only v2 lessons open (1.7, 4.3): not in the old Đọc list. */
    val V2_ONLY = setOf(ReadingChapter.ACCIDENTALS, ReadingChapter.KEY_READING, ReadingChapter.KEY_MELODY, ReadingChapter.LEAD_SHEET)

    val ORDER: List<String> = ReadingChapter.entries.filter { !it.melody && it !in V2_ONLY }.map { it.name } +
        RhythmChapter.entries.map { it.name } + ReadingChapter.entries.filter { it.melody && it !in V2_ONLY }.map { it.name }

    fun number(id: String): Int = ORDER.indexOf(id) + 1
    fun next(id: String): String? = ORDER.getOrNull(ORDER.indexOf(id) + 1)
}
