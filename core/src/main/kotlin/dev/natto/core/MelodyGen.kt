package dev.natto.core

import kotlin.math.abs
import kotlin.math.ln
import kotlin.random.Random

/**
 * What a generated (or hand-written) melody is written over (CURRICULUM.md, "Melody generation").
 * [tonic]: only its letter and accidental matter (G4 = G major / G minor). [progression]: one entry
 * per bar, 1 chord symbol, or 2 (half a bar each, 4/4 only), spelled as [Chord.name] writes them
 * ("F♯m", "B♭", "Bm7♭5"). [level] 1..5 picks the rhythm cells and the range (rule 8).
 */
data class MelodySpec(
    val tonic: Pitch,
    val minor: Boolean,
    val progression: List<List<String>>,
    val time: TimeSig = TimeSig.FOUR_FOUR,
    val level: Int,
    val clef: Clef = Clef.TREBLE,
) {
    init {
        require(level in 1..5) { "level $level" }
        require(progression.isNotEmpty())
        require(time == TimeSig.FOUR_FOUR || time == TimeSig.THREE_FOUR) { "time $time" }
        progression.forEach { require(it.size in 1..2 && (it.size == 1 || time.beats % 2 == 0)) { "bar $it in $time" } }
    }

    val bars: Int get() = progression.size
    val mode: Mode get() = if (minor) Mode.AEOLIAN else Mode.IONIAN
    /** Sharps > 0, flats < 0: for `Figure.Staff(key = …)`. */
    val keyFifths: Int get() = KeySignature.of(tonic, mode)!!.fifths
}

/** One written note: [pitch] null = rest; [tie] = tied to the next note (same pitch, no new hit). */
data class MelNote(val pitch: Pitch?, val duration: Duration, val tie: Boolean = false) {
    val isRest: Boolean get() = pitch == null
}

data class Melody(val spec: MelodySpec, val notes: List<MelNote>) {
    val keyFifths: Int get() = spec.keyFifths

    /** The chord symbol sounding at [beat] (quarter notes from the start). */
    fun chordAt(beat: Double): String = MelodyRules.symbolAt(spec, (beat * PPQ).toInt())
}

/** A CHORD_FOR_MELODY question (rule 14): one bar, which of [options] (I IV V, spelled) fits it. */
data class ChordForMelodyItem(
    /** The bar in [Notation], no chord symbols. */
    val notation: String,
    val options: List<String>,
    val answer: Int,
    val keyFifths: Int,
    /** The bar as a one-bar [Melody] over the answer chord: `MelodyGen.phrase(melody, backing = false)` to play it. */
    val melody: Melody,
)

/** A parsed chord with its notes and pitch classes worked out once (Chord's are computed getters). */
internal class CI(val chord: Chord) {
    val notes: List<Pitch> = chord.notes
    val pcs: Set<Int> = chord.pitchClasses
    val mask: Int = pcs.fold(0) { m, pc -> m or (1 shl pc) }
    val triad: Set<Int> = notes.take(3).map { Math.floorMod(it.midi, 12) }.toSet()
    val name: String = chord.name
    val root: Pitch get() = chord.root
    val quality: ChordQuality get() = chord.quality
}

/** A note in time, ties joined (internal: shared by the validator and the generator). */
internal data class TimedNote(val pitch: Pitch, val onset: Int, val dur: Int, val restBefore: Boolean, val restAfter: Boolean)

/** Key facts the rules need: spelling per letter, degrees, the minor's raised 7th. */
internal class KeyCtx(val spec: MelodySpec) {
    val scale: List<Pitch> = scale(spec.tonic, spec.mode)
    private val alterOf: Map<Letter, Int> = scale.associate { it.letter to it.alter }
    fun inScale(p: Pitch): Boolean = alterOf[p.letter] == p.alter
    fun degree(p: Pitch): Int = Math.floorMod(p.letter.ordinal - spec.tonic.letter.ordinal, 7) + 1
    fun isRaised7(p: Pitch): Boolean = spec.minor && p.letter == scale[6].letter && p.alter == scale[6].alter + 1
    /** V or V7 (major 3rd on degree 5): where the minor's raised 7th may sound. */
    fun isVType(c: CI): Boolean = c.root.letter == scale[4].letter && c.root.alter == scale[4].alter &&
        (c.quality == ChordQuality.MAJOR || c.quality == ChordQuality.DOM7)
    /** The pitches in [lo]..[hi] spelled from the key: plain, and with the minor's raised 7th (over V). */
    fun pools(lo: Pitch, hi: Pitch): Pair<List<Pitch>, List<Pitch>> {
        fun pool(raise: Boolean) = (lo.diatonic..hi.diatonic).map { d ->
            val letter = Letter.entries[Math.floorMod(d, 7)]
            val alter = scale.first { it.letter == letter }.alter + if (raise && letter == scale[6].letter) 1 else 0
            Pitch(letter, alter, Math.floorDiv(d, 7))
        }.filter { it.midi in lo.midi..hi.midi }
        return pool(false) to (if (spec.minor) pool(true) else pool(false))
    }
    fun isTonic(c: CI): Boolean = c.root.letter == scale[0].letter && c.root.alter == scale[0].alter
    fun isDominant(c: CI): Boolean = c.root.letter == scale[4].letter && c.root.alter == scale[4].alter
}

/**
 * The checks of rules 3 and 5–11 (CURRICULUM.md), ported from `docs/design/v2/validate_examples.py`
 * and extended to rests, ties and the level range. Every generated melody and every hand-written
 * example goes through [validate].
 */
object MelodyRules {
    private val TREBLE = listOf("C4" to "G4", "C4" to "C5", "C4" to "E5", "B3" to "G5", "A3" to "A5")
    private val BASS = listOf("G2" to "D3", "G2" to "G3", "E2" to "G3", "E2" to "B3", "E2" to "C4")

    /** Lowest and highest pitch allowed at a level (rule 8; bass ranges are Natto's choice). */
    fun range(level: Int, clef: Clef): Pair<Pitch, Pitch> =
        (if (clef == Clef.TREBLE) TREBLE else BASS)[level - 1].let { Pitch.parse(it.first) to Pitch.parse(it.second) }

    private val chordCache = HashMap<String, CI>()
    internal fun chord(symbol: String): CI = synchronized(chordCache) { chordCache.getOrPut(symbol) { CI(Lessons.parseChord(symbol).first) } }

    internal fun symbolAt(spec: MelodySpec, tick: Int): String {
        val barT = spec.time.barTicks
        val bar = (tick / barT).coerceIn(0, spec.bars - 1)
        val chords = spec.progression[bar]
        return if (chords.size == 2 && tick - bar * barT >= barT / 2) chords[1] else chords[0]
    }

    internal fun chordAt(spec: MelodySpec, tick: Int): CI = chord(symbolAt(spec, tick))

    /** Strong beats inside a bar, in ticks: 4/4 beats 1 and 3, 3/4 beat 1. */
    internal fun strongOffsets(time: TimeSig): List<Int> = if (time.beats == 4) listOf(0, 2 * PPQ) else listOf(0)

    /** The chords at the strong beats a note sounds through (its onset included), or null if none. */
    internal fun strongChords(spec: MelodySpec, onset: Int, dur: Int): List<CI>? {
        val barT = spec.time.barTicks
        val out = mutableListOf<CI>()
        for (bar in onset / barT..(onset + dur - 1) / barT) for (o in strongOffsets(spec.time)) {
            val t = bar * barT + o
            if (t >= onset && t < onset + dur) out += chordAt(spec, t)
        }
        return out.ifEmpty { null }
    }

    /** Every chord the note overlaps. */
    internal fun soundingChords(spec: MelodySpec, onset: Int, dur: Int): List<CI> {
        val step = spec.time.barTicks / 2
        val out = linkedSetOf(chordAt(spec, onset))
        var t = (onset / step + 1) * step
        while (t < onset + dur) { out += chordAt(spec, t); t += step }
        return out.toList()
    }

    /** Rule 5: on a strong beat or longer than one beat → must be a chord tone. */
    internal fun isStructural(spec: MelodySpec, onset: Int, dur: Int): Boolean = dur > PPQ || strongChords(spec, onset, dur) != null

    /** The chords a note must belong to, to count as a chord tone. */
    internal fun ctChords(spec: MelodySpec, onset: Int, dur: Int): List<CI> = strongChords(spec, onset, dur) ?: listOf(chordAt(spec, onset))

    internal fun pc(p: Pitch): Int = Math.floorMod(p.midi, 12)

    internal fun timeline(notes: List<MelNote>): List<TimedNote> {
        val out = mutableListOf<TimedNote>()
        var t = 0; var i = 0
        while (i < notes.size) {
            val n = notes[i]
            if (n.isRest) { t += n.duration.ticks; i++; continue }
            val start = t; var dur = n.duration.ticks; var j = i
            while (notes[j].tie && j + 1 < notes.size && notes[j + 1].pitch == n.pitch) { j++; dur += notes[j].duration.ticks }
            out += TimedNote(n.pitch!!, start, dur, i > 0 && notes[i - 1].isRest, j + 1 < notes.size && notes[j + 1].isRest)
            t = start + dur; i = j + 1
        }
        return out
    }

    /** Problems found, empty when the melody keeps rules 3 and 5–11. */
    fun validate(m: Melody): List<String> {
        val spec = m.spec; val key = KeyCtx(spec); val errs = mutableListOf<String>()
        val barT = spec.time.barTicks
        val total = m.notes.sumOf { it.duration.ticks }
        if (total != spec.bars * barT) errs += "length $total ticks, want ${spec.bars} bars"
        m.notes.forEachIndexed { i, n -> if (n.tie && (n.isRest || m.notes.getOrNull(i + 1)?.pitch != n.pitch)) errs += "bad tie at note $i" }
        val ev = timeline(m.notes)
        if (ev.size < 2) return errs + "fewer than 2 notes"
        val strongTicks = strongOffsets(spec.time).toSet()
        fun ct(i: Int): Boolean = ctChords(spec, ev[i].onset, ev[i].dur).all { pc(ev[i].pitch) in it.pcs }
        val (lo, hi) = range(spec.level, spec.clef)

        ev.forEachIndexed { i, e ->
            val p = e.pitch; val where by lazy { "${p.name} at beat ${e.onset.toDouble() / PPQ + 1}" }
            // 11: spelling
            val sounding = soundingChords(spec, e.onset, e.dur)
            if (!key.inScale(p) && !(key.isRaised7(p) && sounding.all { key.isVType(it) })) errs += "$where not spelled from the key"
            sounding.forEach { c -> if (pc(p) in c.pcs && c.notes.none { it.letter == p.letter && it.alter == p.alter }) errs += "$where misspelled for ${c.name}" }
            // 8: range
            if (p.midi < lo.midi || p.midi > hi.midi) errs += "$where out of range ${lo.name}–${hi.name}"
            // 5 and 6
            if (isStructural(spec, e.onset, e.dur)) {
                if (!ct(i)) errs += "$where (strong or long) not a chord tone"
            } else if (!ct(i)) {
                if (i == 0 || i == ev.size - 1 || e.restBefore || e.restAfter) errs += "$where non-chord tone without neighbours"
                else {
                    val a = ev[i - 1].pitch.diatonic; val b = p.diatonic; val c = ev[i + 1].pitch.diatonic
                    val passing = abs(b - a) == 1 && abs(c - b) == 1 && b - a == c - b
                    val neighbour = abs(b - a) == 1 && a == c
                    if (!passing && !neighbour) errs += "$where non-chord tone not passing/neighbour"
                }
            }
        }
        // 7: motion
        var skipsRow = 0; var leaps = 0; var rep = 1
        for (i in 1 until ev.size) {
            val a = ev[i - 1].pitch; val b = ev[i].pitch
            val d = abs(b.diatonic - a.diatonic); val semis = abs(b.midi - a.midi)
            if (d == 0) { rep++; if (rep > 2) errs += "${b.name} three times in a row" } else rep = 1
            if (d >= 2) {
                skipsRow++
                if (skipsRow > 2) errs += "3 skips in a row ending ${b.name}"
                if (!(ct(i - 1) && ct(i))) errs += "skip ${a.name}→${b.name} not between chord tones"
                if (semis == 6) errs += "tritone leap ${a.name}→${b.name}"
                if (d >= 4) {
                    leaps++
                    if (i + 1 < ev.size) {
                        val nd = ev[i + 1].pitch.diatonic - b.diatonic; val dir = b.diatonic - a.diatonic
                        if (!(abs(nd) == 1 && nd * dir < 0)) errs += "leap ${a.name}→${b.name} not followed by a step back"
                    }
                }
            } else skipsRow = 0
        }
        if (leaps > 1) errs += "more than one leap ≥ 5th"
        // 8: span
        if (ev.maxOf { it.pitch.diatonic } - ev.minOf { it.pitch.diatonic } > 8) errs += "span wider than a 9th"
        // 10: start on 1, 3 or 5 of the first chord
        val first = chordAt(spec, 0)
        if (pc(ev[0].pitch) !in first.triad) errs += "start ${ev[0].pitch.name} not 1, 3 or 5 of ${first.name}"
        // 3 and 9: the ending
        val last = ev.last()
        if (last.dur < 2 * PPQ || (last.onset % barT) !in strongTicks || last.onset + last.dur != total) errs += "last note not long on a strong beat"
        val lastChord = chord(spec.progression.last().last())
        val deg = if (key.inScale(last.pitch) || key.isRaised7(last.pitch)) key.degree(last.pitch) else 0
        when {
            key.isTonic(lastChord) -> if (deg !in setOf(1, 3)) errs += "ends on degree $deg over I, want 1 or 3"
            key.isDominant(lastChord) -> if (deg !in setOf(2, 5, 7)) errs += "ends on degree $deg over V, want 2, 5 or 7"
            else -> if (!ct(ev.size - 1)) errs += "ends off the last chord"
        }
        if (abs(last.pitch.diatonic - ev[ev.size - 2].pitch.diatonic) != 1) errs += "note before last is not a step"
        if (spec.bars == 4) {
            val b2 = ev.lastOrNull { it.onset in barT until 2 * barT }
            if (b2 == null || b2.dur < 2 * PPQ || b2.onset + b2.dur != 2 * barT || key.degree(b2.pitch) == 1)
                errs += "bar 2 doesn't end on a long chord tone other than 1"
        }
        return errs
    }
}

/**
 * Melody generator v2 (CURRICULUM.md rules 1–14): rhythm first from the level's cells (motif A B A C),
 * then pitches left to right with backtracking, reseeding after 50 dead ends. Deterministic per seed;
 * every result passes [MelodyRules.validate].
 */
object MelodyGen {
    /** The progressions drawn from, as Roman numerals. */
    val MAJOR_PROGRESSIONS: List<List<String>> = listOf(
        listOf("I", "IV", "V", "I"), listOf("I", "V", "vi", "IV"), listOf("I", "vi", "IV", "V"),
        listOf("vi", "IV", "I", "V"), listOf("ii", "V", "I", "I"),
    )
    val MINOR_PROGRESSIONS: List<List<String>> = listOf(
        listOf("i", "♭VI", "♭VII", "i"), listOf("i", "iv", "v", "i"), listOf("iiø", "V", "i", "i"),
    )

    private val ROMAN_MAJOR = mapOf("I" to (0 to ChordQuality.MAJOR), "ii" to (1 to ChordQuality.MINOR), "iii" to (2 to ChordQuality.MINOR),
        "IV" to (3 to ChordQuality.MAJOR), "V" to (4 to ChordQuality.MAJOR), "V7" to (4 to ChordQuality.DOM7), "vi" to (5 to ChordQuality.MINOR))
    private val ROMAN_MINOR = mapOf("i" to (0 to ChordQuality.MINOR), "iiø" to (1 to ChordQuality.HALF_DIM7), "iv" to (3 to ChordQuality.MINOR),
        "v" to (4 to ChordQuality.MINOR), "V" to (4 to ChordQuality.MAJOR), "V7" to (4 to ChordQuality.DOM7),
        "♭VI" to (5 to ChordQuality.MAJOR), "♭VII" to (6 to ChordQuality.MAJOR))

    /** A Roman numeral as a spelled chord symbol in the key ("V" in A minor → "E", "iiø" → "Bm7♭5"). */
    fun romanChord(tonic: Pitch, minor: Boolean, roman: String): String {
        val (deg, q) = (if (minor) ROMAN_MINOR else ROMAN_MAJOR)[roman] ?: error("unknown numeral $roman")
        return Chord(scale(tonic, if (minor) Mode.AEOLIAN else Mode.IONIAN)[deg], q).name
    }

    /**
     * A random spec: a key from [keys] (tonic, minor), a progression from the lists. 4 bars = one
     * progression (cycled for longer), 2 bars = its first or last two chords. [twoPerBar] (4/4 only):
     * two chords per bar, progressions joined (a bar whose two chords are the same keeps one).
     */
    fun randomSpec(
        keys: List<Pair<Pitch, Boolean>>, bars: Int, level: Int, random: Random,
        twoPerBar: Boolean = false, time: TimeSig = TimeSig.FOUR_FOUR,
    ): MelodySpec {
        val (tonic, minor) = keys[random.nextInt(keys.size)]
        val pool = if (minor) MINOR_PROGRESSIONS else MAJOR_PROGRESSIONS
        fun pick() = pool[random.nextInt(pool.size)]
        val romans: List<List<String>> = if (twoPerBar && time.beats % 2 == 0) {
            val flat = mutableListOf<String>()
            while (flat.size < bars * 2) flat += pick()
            flat.take(bars * 2).chunked(2).map { if (it[0] == it[1]) listOf(it[0]) else it }
        } else if (bars >= 4) {
            val p = pick(); List(bars) { listOf(p[it % 4]) }
        } else {
            val p = pick(); val from = if (random.nextBoolean()) 0 else 4 - bars
            List(bars) { listOf(p[(from + it) % 4]) }
        }
        return MelodySpec(tonic, minor, romans.map { bar -> bar.map { romanChord(tonic, minor, it) } }, time, level)
    }

    // ---- rhythm (rules 1–4) ----

    private data class Atom(val len: Int, val rest: Boolean = false, val tie: Boolean = false)   // len in eighths

    private enum class Cell(val atoms: List<Atom>, val minLevel: Int, val weight: Double) {
        Q(listOf(Atom(2)), 1, 3.0),
        H(listOf(Atom(4)), 1, 2.0),
        EE(listOf(Atom(1), Atom(1)), 2, 2.0),
        QR(listOf(Atom(2, rest = true)), 3, 0.8),
        ERE(listOf(Atom(1, rest = true), Atom(1)), 3, 0.8),
        DQE(listOf(Atom(3), Atom(1)), 4, 1.5),
        QTEE(listOf(Atom(2, tie = true), Atom(1), Atom(1)), 4, 1.0),
        EQE(listOf(Atom(1), Atom(2), Atom(1)), 5, 1.5);

        val len: Int = atoms.sumOf { it.len }
        val hasRest: Boolean = atoms.any { it.rest }
    }

    private fun <T> weighted(items: List<T>, w: (T) -> Double, random: Random): T {
        var r = random.nextDouble() * items.sumOf(w)
        for (it in items) { r -= w(it); if (r <= 0) return it }
        return items.last()
    }

    /** Cells filling [len] eighths from bar position [start]; 2-beat cells start on a half bar (4/4) or any beat (3/4). */
    private fun fill(start: Int, len: Int, spec: MelodySpec, random: Random, prevRest: Boolean): List<Cell> {
        val out = mutableListOf<Cell>(); var pos = start; var rest = prevRest; var rests = 0
        val align = if (spec.time.beats == 4) 4 else 2
        while (pos < start + len) {
            val ok = Cell.entries.filter { c ->
                c.minLevel <= spec.level && pos + c.len <= start + len && (c.len == 2 || pos % align == 0) &&
                    !(c.hasRest && (rest || rests >= 1 || pos + c.len == start + len))
            }
            val c = weighted(ok, { it.weight }, random)
            out += c; pos += c.len; rest = c.atoms.last().rest; if (c.hasRest) rests++
        }
        return out
    }

    /** A bar ending on a long note (the last bar, and bar 2 of 4). */
    private fun longEnd(spec: MelodySpec, bar: Int, random: Random, prevRest: Boolean, last: Boolean): List<Cell>? = when {
        spec.time.beats == 3 -> if (last || random.nextBoolean()) null else fill(0, 2, spec, random, prevRest) + Cell.H
        spec.progression[bar].size == 1 && random.nextDouble() < 0.25 -> null
        else -> fill(0, 4, spec, random, prevRest) + Cell.H
    }

    private fun atomsOf(cells: List<Cell>?, spec: MelodySpec): List<Atom> =
        cells?.flatMap { it.atoms } ?: listOf(Atom(spec.time.beats * 2))          // null = one note filling the bar (w / dh)

    private fun rhythm(spec: MelodySpec, random: Random): List<List<Atom>> {
        val barLen = spec.time.beats * 2
        val bars = arrayOfNulls<List<Atom>>(spec.bars)
        var cells0: List<Cell>? = null
        var prevRest = false
        for (b in 0 until spec.bars) {
            val last = b == spec.bars - 1
            val atoms: List<Atom> = when {
                spec.bars == 4 && b == 2 -> bars[0]!!
                spec.bars == 2 && b == 1 && spec.time.beats == 4 && random.nextBoolean() -> {
                    // motif: bar 1's rhythm with its last cell lengthened to a half note
                    val prefix = mutableListOf<Cell>(); var pos = 0
                    for (c in cells0!!) { if (pos + c.len > 4) break; prefix += c; pos += c.len }
                    if (pos == 4 && !(prefix.last().atoms.last().rest)) atomsOf(prefix + Cell.H, spec) else atomsOf(null, spec)
                }
                last || (spec.bars == 4 && b == 1) -> atomsOf(longEnd(spec, b, random, prevRest, last), spec)
                else -> fill(0, barLen, spec, random, prevRest).also { if (b == 0) cells0 = it }.flatMap { it.atoms }
            }
            bars[b] = atoms; prevRest = atoms.last().rest
        }
        // L5: a push from bar 1 into bar 2 (the last eighth tied over), never into the last bar
        if (spec.level >= 5 && spec.bars >= 3 && random.nextBoolean()) {
            val b0 = bars[0]!!; val b1 = bars[1]!!
            val lastAtom = b0.last()
            if (!lastAtom.rest && !lastAtom.tie && b1.first().let { !it.rest && !it.tie && it.len in 2 until barLen }) {
                val head = if (lastAtom.len == 2) b0.dropLast(1) else if (lastAtom.len == 1 && b0.size >= 2 && b0[b0.size - 2].let { it.len == 1 && !it.rest && !it.tie }) b0.dropLast(2) else null
                if (head != null) bars[0] = head + Atom(1) + Atom(1, tie = true)
            }
        }
        return bars.map { it!! }
    }

    // ---- pitch search (rules 5–12) ----

    private class Slot(val onset: Int, val dur: Int, val atoms: IntRange, val restBefore: Boolean, val restAfter: Boolean) {
        var structural = false
        var ct = 0            // chord-tone pitch classes as a bit mask
        lateinit var pool: List<Pitch>
        var bar2End = false
    }

    private val DEAD_ENDS = 50

    /** One valid melody for [spec], the same for the same [seed]. */
    fun generate(spec: MelodySpec, seed: Long): Melody {
        val key = KeyCtx(spec)
        val (lo, hi) = MelodyRules.range(spec.level, spec.clef)
        val pools = key.pools(lo, hi)
        repeat(2000) { attempt ->
            val random = Random(seed * 7919 + attempt)
            val atoms = rhythm(spec, random).flatten()
            val pitches = search(spec, key, pools, atoms, random) ?: return@repeat
            val notes = atoms.mapIndexed { i, a ->
                MelNote(if (a.rest) null else pitches[i], DURATIONS.getValue(a.len), a.tie)
            }
            val m = Melody(spec, notes)
            if (MelodyRules.validate(m).isEmpty()) return m
        }
        error("no melody for $spec seed $seed")
    }

    private val DURATIONS = mapOf(1 to Duration.EIGHTH, 2 to Duration.QUARTER, 3 to Duration.DOTTED_QUARTER,
        4 to Duration.HALF, 6 to Duration.DOTTED_HALF, 8 to Duration.WHOLE)

    private fun search(spec: MelodySpec, key: KeyCtx, pools: Pair<List<Pitch>, List<Pitch>>, atoms: List<Atom>, random: Random): Array<Pitch?>? {
        val tick = PPQ / 2
        val slots = mutableListOf<Slot>()
        var t = 0; var i = 0
        while (i < atoms.size) {
            if (atoms[i].rest) { t += atoms[i].len; i++; continue }
            var j = i; var len = atoms[i].len
            while (atoms[j].tie) { j++; len += atoms[j].len }
            slots += Slot(t * tick, len * tick, i..j, i > 0 && atoms[i - 1].rest, j + 1 < atoms.size && atoms[j + 1].rest)
            t += len; i = j + 1
        }
        val barT = spec.time.barTicks
        for (s in slots) {
            s.structural = MelodyRules.isStructural(spec, s.onset, s.dur)
            s.ct = MelodyRules.ctChords(spec, s.onset, s.dur).fold(0xFFF) { m, c -> m and c.mask }
            val overV = spec.minor && MelodyRules.soundingChords(spec, s.onset, s.dur).all { key.isVType(it) }
            s.pool = if (overV) pools.second else pools.first
        }
        if (spec.bars == 4) slots.lastOrNull { it.onset in barT until 2 * barT }?.bar2End = true
        val n = slots.size
        if (n < 2) return null
        val firstTriad = MelodyRules.chordAt(spec, 0).triad
        val lastChord = MelodyRules.chord(spec.progression.last().last())
        val pick = arrayOfNulls<Pitch>(n)
        val minD = IntArray(n); val maxD = IntArray(n)
        fun pc(p: Pitch) = MelodyRules.pc(p)
        fun isCt(k: Int, p: Pitch) = (slots[k].ct shr pc(p)) and 1 == 1

        fun ok(k: Int, p: Pitch): Boolean {
            val s = slots[k]; val ct = isCt(k, p)
            if (k == 0 && pc(p) !in firstTriad) return false
            if (s.structural && !ct) return false
            if (k > 0 && maxOf(maxD[k - 1], p.diatonic) - minOf(minD[k - 1], p.diatonic) > 8) return false
            if (!ct && (k == 0 || k == n - 1 || s.restBefore || s.restAfter)) return false
            if (k >= 1) {
                val q = pick[k - 1]!!; val d = p.diatonic - q.diatonic; val ad = abs(d)
                val prevCt = isCt(k - 1, q)
                if (!ct && ad != 1) return false
                if (!prevCt) {
                    val a = pick[k - 2]!!.diatonic; val b = q.diatonic; val c = p.diatonic
                    if (!((c - b == b - a && abs(c - b) == 1) || a == c)) return false
                }
                if (ad == 0 && k >= 2 && pick[k - 2]!!.diatonic == p.diatonic) return false
                if (ad == 1 && abs(p.midi - q.midi) >= 3) return false            // no augmented 2nd
                if (ad >= 2) {
                    if (!prevCt || !ct || abs(p.midi - q.midi) == 6) return false
                    var run = 0; var x = k - 1
                    while (x >= 1 && abs(pick[x]!!.diatonic - pick[x - 1]!!.diatonic) >= 2) { run++; x-- }
                    if (run >= 2) return false
                    if (ad >= 4 && (1 until k).any { abs(pick[it]!!.diatonic - pick[it - 1]!!.diatonic) >= 4 }) return false
                }
                if (k >= 2) {
                    val pd = q.diatonic - pick[k - 2]!!.diatonic
                    if (abs(pd) >= 4 && !(ad == 1 && d * pd < 0)) return false
                }
                if (k == n - 1) {
                    if (ad != 1) return false
                    val deg = key.degree(p)
                    if (key.isTonic(lastChord) && deg !in setOf(1, 3)) return false
                    if (key.isDominant(lastChord) && deg !in setOf(2, 5, 7)) return false
                }
            }
            if (s.bar2End && key.degree(p) == 1) return false
            return true
        }

        fun weight(k: Int, p: Pitch): Double {
            if (k == 0) return 1.0
            return when (abs(p.diatonic - pick[k - 1]!!.diatonic)) { 0 -> 0.8; 1 -> 5.0; 2 -> 2.5; 3 -> 1.0; else -> 0.4 }
        }

        var deadEnds = 0
        fun dfs(k: Int): Boolean {
            if (k == n) return true
            val order = slots[k].pool.filter { ok(k, it) }.map { it to -ln(1.0 - random.nextDouble()) / weight(k, it) }.sortedBy { it.second }
            for ((p, _) in order) {
                pick[k] = p
                minD[k] = if (k == 0) p.diatonic else minOf(minD[k - 1], p.diatonic)
                maxD[k] = if (k == 0) p.diatonic else maxOf(maxD[k - 1], p.diatonic)
                if (dfs(k + 1)) return true
                if (deadEnds > DEAD_ENDS) return false
            }
            deadEnds++
            return false
        }
        if (!dfs(0)) return null
        val out = arrayOfNulls<Pitch>(atoms.size)
        slots.forEachIndexed { k, s -> s.atoms.forEach { out[it] = pick[k] } }
        return out
    }

    // ---- output ----

    /** ASCII pitch for [Notation] ("F#4", "Bb3"). */
    fun ascii(p: Pitch): String = p.letter.name + (if (p.alter > 0) "#".repeat(p.alter) else "b".repeat(-p.alter)) + p.octave

    private fun token(d: Duration): String = when (d.base) { 1 -> "w"; 2 -> "h"; 4 -> "q"; 8 -> "e"; else -> "s" } + ".".repeat(d.dots)

    /**
     * The melody as [Notation] tokens, "|" between bars, "[Chord]" on the note where a chord starts
     * (when [chords]): draw it with `Notation.score(Figure.Staff(notation(m), clef, m.keyFifths, time))`.
     */
    fun notation(m: Melody, chords: Boolean = true): String {
        val barT = m.spec.time.barTicks; val half = barT / 2
        val sb = StringBuilder(); var t = 0; var lastSym: String? = null
        m.notes.forEachIndexed { i, n ->
            if (i > 0 && t % barT == 0) sb.append(" |")
            if (i > 0) sb.append(' ')
            if (chords) {
                val sym = MelodyRules.symbolAt(m.spec, t)
                val segStart = t % half == 0 || t % barT == 0
                if (sym != lastSym && (segStart || lastSym == null)) { sb.append('[').append(sym).append(']'); lastSym = sym }
            }
            sb.append(n.pitch?.let { ascii(it) } ?: "R").append(':').append(token(n.duration))
            if (n.tie) sb.append('~')
            t += n.duration.ticks
        }
        return sb.toString()
    }

    /** Reads a hand-written line (single pitches, rests, ties; chord symbols ignored) as a [Melody] over [spec]. */
    fun parse(notation: String, spec: MelodySpec): Melody = Melody(spec, Notation.parse(notation).map {
        require(it.pitches.size <= 1) { "one pitch per note" }
        MelNote(it.pitches.firstOrNull(), it.duration, it.tie)
    })

    /**
     * What to play (rule 13): the melody (velocity 96) and, with [backing], the left hand at each
     * chord change: root in C2–B2 plus the chord above G3 ([Lessons.voiceChord]), softer.
     */
    fun phrase(m: Melody, bpm: Double = 80.0, backing: Boolean = true): Phrase {
        val out = mutableListOf<PlayNote>()
        MelodyRules.timeline(m.notes).forEach { out += PlayNote(it.pitch.midi, it.onset.toDouble() / PPQ, it.dur.toDouble() / PPQ * 0.92, 96) }
        if (backing) {
            val beats = m.spec.time.beats.toDouble()
            m.spec.progression.forEachIndexed { bar, chords ->
                val len = beats / chords.size
                chords.forEachIndexed { j, sym ->
                    Lessons.voiceChord(sym).forEach { k -> out += PlayNote(k, bar * beats + j * len, len * 0.95, if (k < 48) 70 else 62) }
                }
            }
        }
        return Phrase(out, bpm)
    }

    /**
     * A CHORD_FOR_MELODY item (rule 14) in the major key of [tonic]: options I IV V; one bar of 4/4
     * over one of them, cut from a validated 3-bar line (that bar, V, I), kept only if its
     * strong-beat and long notes fit exactly that one option.
     */
    fun chordForMelody(tonic: Pitch, random: Random, level: Int = 2): ChordForMelodyItem {
        val options = listOf("I", "IV", "V").map { romanChord(tonic, false, it) }
        val sets = options.map { MelodyRules.chord(it).pcs }
        val barT = TimeSig.FOUR_FOUR.barTicks
        while (true) {
            val answer = random.nextInt(3)
            val spec = MelodySpec(tonic, false, listOf(listOf(options[answer]), listOf(options[2]), listOf(options[0])), level = level)
            val m = generate(spec, random.nextLong())
            val bar = mutableListOf<MelNote>(); var t = 0
            for (n in m.notes) { if (t >= barT) break; bar += n; t += n.duration.ticks }
            if (t != barT || bar.last().tie || bar.last().isRest) continue
            val single = MelodySpec(tonic, false, listOf(listOf(options[answer])), level = level)
            val ev = MelodyRules.timeline(bar)
            if (MelodyRules.pc(ev.last().pitch) !in sets[answer]) continue
            val strong = ev.filter { MelodyRules.isStructural(single, it.onset, it.dur) }.map { MelodyRules.pc(it.pitch) }.toSet()
            val fits = sets.indices.filter { sets[it].containsAll(strong) }
            if (fits != listOf(answer)) continue
            val one = Melody(single, bar)
            return ChordForMelodyItem(notation(one, chords = false), options, answer, single.keyFifths, one)
        }
    }
}
