package dev.natto.core

import kotlin.math.abs
import kotlin.math.roundToInt

/** Ticks per quarter note. 48 divides cleanly into 16ths (12) and eighth-note triplets (16). */
const val PPQ = 48

/** A written note value: base (1 = whole, 2 = half, 4, 8, 16), dots, and triplet (3 in the time of 2). */
data class Duration(val base: Int, val dots: Int = 0, val triplet: Boolean = false) {
    init { require(base in listOf(1, 2, 4, 8, 16)) { "base $base" }; require(dots in 0..2) }

    val ticks: Int get() {
        val plain = PPQ * 4 / base
        var t = plain; var add = plain
        repeat(dots) { add /= 2; t += add }
        return if (triplet) t * 2 / 3 else t
    }

    companion object {
        val WHOLE = Duration(1); val HALF = Duration(2); val QUARTER = Duration(4)
        val EIGHTH = Duration(8); val SIXTEENTH = Duration(16)
        val DOTTED_QUARTER = Duration(4, 1); val DOTTED_HALF = Duration(2, 1); val DOTTED_EIGHTH = Duration(8, 1)
        val TRIPLET_EIGHTH = Duration(8, triplet = true)
    }
}

data class TimeSig(val beats: Int, val unit: Int) {
    val barTicks: Int get() = beats * PPQ * 4 / unit
    companion object { val FOUR_FOUR = TimeSig(4, 4); val THREE_FOUR = TimeSig(3, 4) }
}

/** One written event: a note (hit) or a rest; `tiedToNext` joins it to the next note (no new hit). */
data class Event(val duration: Duration, val rest: Boolean = false, val tiedToNext: Boolean = false)

/** A bar is correct when its events add up to exactly one bar of the time signature. */
fun barTicks(events: List<Event>): Int = events.sumOf { it.duration.ticks }
fun isFullBar(events: List<Event>, time: TimeSig): Boolean = barTicks(events) == time.barTicks

/** Where the hits fall (ticks from the bar's start): rests and tied continuations make no new hit. */
fun onsets(events: List<Event>): List<Int> {
    val out = mutableListOf<Int>(); var t = 0; var tiedIn = false
    for (e in events) {
        if (!e.rest && !tiedIn) out += t
        tiedIn = !e.rest && e.tiedToNext
        t += e.duration.ticks
    }
    return out
}

/** A named groove the app teaches, written one way (and, when it helps, a second way with ties). */
data class RhythmPattern(
    val id: String, val vi: String, val en: String, val time: TimeSig,
    val written: List<Event>, val withTies: List<Event>? = null,
)

object Patterns {
    private fun n(d: Duration, tie: Boolean = false) = Event(d, tiedToNext = tie)
    private fun r(d: Duration) = Event(d, rest = true)
    private val Q = Duration.QUARTER; private val E = Duration.EIGHTH; private val H = Duration.HALF

    /** 3-3-2 (tresillo): dotted quarter, dotted quarter, quarter = the same hits as 8ths tied 3+3+2. */
    val TRESILLO = RhythmPattern(
        "tresillo", "3-3-2", "3-3-2 (tresillo)", TimeSig.FOUR_FOUR,
        written = listOf(n(Duration.DOTTED_QUARTER), n(Duration.DOTTED_QUARTER), n(Q)),
        withTies = listOf(n(Q, tie = true), n(E), n(E, tie = true), n(Q), n(Q)),
    )
    val STRAIGHT_EIGHTHS = RhythmPattern("eighths", "Móc đơn đều", "Straight eighths", TimeSig.FOUR_FOUR, List(8) { n(E) })
    val BALLAD_ANTICIPATION = RhythmPattern(
        "push", "Đảo phách cuối ô", "The push (anticipated 1)", TimeSig.FOUR_FOUR,
        written = listOf(n(Q), n(Q), n(Q), r(E), n(E)),
    )
    val HALF_TIME_BACKBEAT = RhythmPattern(
        "halftime", "Half-time: snare ở phách 3", "Half-time backbeat", TimeSig.FOUR_FOUR,
        written = listOf(r(H), n(H)),
    )
    val WALTZ = RhythmPattern("waltz", "Valse 3/4", "Waltz 3/4", TimeSig.THREE_FOUR, listOf(n(Q), n(Q), n(Q)))
    val TRIPLET_FEEL = RhythmPattern(
        "triplets", "Chùm ba", "Eighth-note triplets", TimeSig.FOUR_FOUR,
        written = List(12) { n(Duration.TRIPLET_EIGHTH) },
    )
    val ALL = listOf(STRAIGHT_EIGHTHS, TRESILLO, BALLAD_ANTICIPATION, HALF_TIME_BACKBEAT, WALTZ, TRIPLET_FEEL)
}

/** How one expected hit was played. */
enum class TapGrade { ON_TIME, EARLY, LATE, MISSED }

data class TapResult(val expectedMs: Int, val tappedMs: Int?, val grade: TapGrade) {
    val offsetMs: Int? get() = tappedMs?.minus(expectedMs)
}

/**
 * Grade taps (ms from the bar's downbeat) against the pattern's hits at [bpm]. Each expected hit
 * takes the nearest unused tap within [windowMs]; within [onTimeMs] it is on time, otherwise early
 * or late. Extra taps are counted separately (they are not errors on any hit).
 */
data class TapScore(val results: List<TapResult>, val extraTaps: Int) {
    val onTime: Int get() = results.count { it.grade == TapGrade.ON_TIME }
    val accuracy: Double get() = if (results.isEmpty()) 0.0 else onTime.toDouble() / results.size
}

fun gradeTaps(pattern: RhythmPattern, bpm: Double, taps: List<Int>, onTimeMs: Int = 60, windowMs: Int = 150): TapScore {
    val msPerTick = 60_000.0 / bpm / PPQ
    return gradeTapsAt(onsets(pattern.written).map { (it * msPerTick).roundToInt() }, taps, onTimeMs, windowMs)
}

/** [gradeTaps] against hits already in ms (e.g. swung). */
fun gradeTapsAt(expected: List<Int>, taps: List<Int>, onTimeMs: Int = 60, windowMs: Int = 150): TapScore {
    val used = BooleanArray(taps.size)
    val results = expected.map { e ->
        val best = taps.indices.filter { !used[it] && abs(taps[it] - e) <= windowMs }.minByOrNull { abs(taps[it] - e) }
        if (best == null) TapResult(e, null, TapGrade.MISSED) else {
            used[best] = true
            val off = taps[best] - e
            TapResult(e, taps[best], when { abs(off) <= onTimeMs -> TapGrade.ON_TIME; off < 0 -> TapGrade.EARLY; else -> TapGrade.LATE })
        }
    }
    return TapScore(results, used.count { !it })
}
