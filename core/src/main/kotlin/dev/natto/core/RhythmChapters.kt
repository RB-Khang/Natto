package dev.natto.core

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Nhịp phách chapters (after the note chapters): first what each note value and rest is worth,
 * then reading a one-bar rhythm off the staff and tapping it against a metronome. Each tapping
 * chapter adds one thing; bars are made up from that chapter's beat-sized cells.
 */
enum class RhythmChapter(val time: TimeSig, val cells: List<List<Event>>, val goal: Goal) {
    VALUES(TimeSig.FOUR_FOUR, emptyList(), Goal(12, avgMs = 3000)),
    TAP_LONG(TimeSig.FOUR_FOUR, listOf(c(Q), c(Q), c(H), c(W)), TAP_GOAL),
    TAP_EIGHTHS(TimeSig.FOUR_FOUR, listOf(c(Q), c(H), c(E, E), c(E, E)), TAP_GOAL),
    TAP_RESTS(TimeSig.FOUR_FOUR, listOf(c(Q), c(E, E), listOf(Event(Q, rest = true)), listOf(Event(E, rest = true), Event(E)), c(H)), TAP_GOAL),
    TAP_DOTS_TIES(TimeSig.FOUR_FOUR, listOf(c(Q), c(E, E), c(DQ, E), listOf(Event(Q, tiedToNext = true), Event(E), Event(E)), c(DH)), TAP_GOAL),
    TAP_THREE(TimeSig.THREE_FOUR, listOf(c(Q), c(E, E), c(H), c(DH)), TAP_GOAL);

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

    /**
     * One made-up bar from the chapter's cells: cells are drawn until the bar is full (a cell that
     * would overflow is skipped), at least two hits, and not the same bar as [previous].
     */
    fun nextBar(ch: RhythmChapter, previous: List<Event>? = null, random: Random = Random.Default): List<Event> {
        require(ch.isTap)
        repeat(200) {
            val bar = mutableListOf<Event>()
            var left = ch.time.barTicks
            while (left > 0) {
                val fits = ch.cells.filter { cell -> cell.sumOf { it.duration.ticks } <= left }
                if (fits.isEmpty()) break
                val cell = fits[random.nextInt(fits.size)]
                bar += cell; left -= cell.sumOf { it.duration.ticks }
            }
            if (left == 0 && onsets(bar).size >= 2 && bar != previous) return bar
        }
        error("no bar for $ch")
    }

    /** The metronome: [countIn] beats of count-in, then the bar's beats; accent on each 1. Beats are quarter notes. */
    fun metronome(time: TimeSig, bars: Int = 1, countIn: Int = time.beats, bpm: Double): Phrase {
        val total = countIn + bars * time.beats
        return Phrase((0 until total).map { b ->
            val inBar = if (b < countIn) b else (b - countIn) % time.beats
            PlayNote(if (inBar == 0) CLICK_HIGH else CLICK_LOW, b.toDouble(), 0.12, if (b < countIn) 100 else 70)
        }, bpm)
    }

    /** The bar played on one note after the count-in (what it should have sounded like). */
    fun barPhrase(bar: List<Event>, time: TimeSig, bpm: Double, midi: Int = 71, countIn: Int = time.beats): Phrase {
        var t = countIn.toDouble()
        val notes = mutableListOf<PlayNote>()
        var prevTied = false
        for (e in bar) {
            val beats = e.duration.ticks.toDouble() / PPQ
            if (!e.rest) {
                // A tied continuation lengthens the previous hit instead of striking again.
                if (prevTied) notes[notes.lastIndex] = notes.last().let { it.copy(length = it.length + beats) }
                else notes += PlayNote(midi, t, beats * 0.9, 90)
            }
            prevTied = !e.rest && e.tiedToNext
            t += beats
        }
        return Phrase(notes + metronome(time, 1, countIn, bpm).notes.map { it.copy(velocity = 45) }, bpm)
    }

    /**
     * How the bar is counted, one label per event, as teachers write it under the notes: the beat
     * number on a beat, "&" halfway; rests and tied continuations in brackets (counted, not played).
     */
    fun countLabels(bar: List<Event>): List<String> {
        var t = 0; var tiedIn = false
        return bar.map { e ->
            val word = if (t % PPQ == 0) "${t / PPQ + 1}" else if (t % PPQ == PPQ / 2) "&" else "·"
            val label = if (e.rest || tiedIn) "($word)" else word
            tiedIn = !e.rest && e.tiedToNext
            t += e.duration.ticks
            label
        }
    }

    /** The event sounding at [tick] of the bar (for the playhead while the answer plays), or null past the end. */
    fun eventAt(bar: List<Event>, tick: Int): Int? {
        var t = 0
        bar.forEachIndexed { i, e -> if (tick >= t && tick < t + e.duration.ticks) return i; t += e.duration.ticks }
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

fun gradeTapsWithLatency(bar: List<Event>, time: TimeSig, bpm: Double, taps: List<Int>, onTimeMs: Int = 90, windowMs: Int = 220): LatencyGrade {
    val pattern = RhythmPattern("bar", "", "", time, bar)
    val msPerTick = 60_000.0 / bpm / PPQ
    val expected = onsets(bar).map { (it * msPerTick).roundToInt() }
    val offsets = expected.mapNotNull { e -> taps.minByOrNull { abs(it - e) }?.let { it - e }?.takeIf { abs(it) <= 350 } }.sorted()
    val latency = if (offsets.isEmpty()) 0 else offsets[offsets.size / 2].coerceIn(-60, 300)
    return LatencyGrade(gradeTaps(pattern, bpm, taps.map { it - latency }, onTimeMs, windowMs), latency)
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
    val ORDER: List<String> = ReadingChapter.entries.filter { !it.melody }.map { it.name } +
        RhythmChapter.entries.map { it.name } + ReadingChapter.entries.filter { it.melody }.map { it.name }

    fun number(id: String): Int = ORDER.indexOf(id) + 1
    fun next(id: String): String? = ORDER.getOrNull(ORDER.indexOf(id) + 1)
}
