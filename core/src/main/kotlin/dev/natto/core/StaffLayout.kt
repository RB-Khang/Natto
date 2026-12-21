package dev.natto.core

/**
 * What to write on one staff: a clef, a key signature, an optional time signature and a run of
 * notes/rests. A note with several pitches is a chord (one stem). `chord` = a chord symbol written
 * above; `mark` = a highlight state the renderer colours (current note, colour note, ghost …).
 */
data class StaffNote(
    val pitches: List<Pitch>,
    val duration: Duration,
    val rest: Boolean = false,
    val tieToNext: Boolean = false,
    val chord: String? = null,
    val mark: Mark = Mark.NONE,
    val label: String? = null,          // a small word under the note (degree, finger, "+1")
    /** A mark for single heads of a chord (a drum chord: kick and snare graded, the hi-hat not). */
    val headMarks: Map<Pitch, Mark> = emptyMap(),
) {
    enum class Mark { NONE, CURRENT, COLOUR, GHOST, RIGHT, WRONG }
    companion object {
        fun note(p: Pitch, d: Duration = Duration.QUARTER, mark: Mark = Mark.NONE, label: String? = null) = StaffNote(listOf(p), d, mark = mark, label = label)
        fun rest(d: Duration) = StaffNote(emptyList(), d, rest = true)
    }
}

data class Score(val clef: Clef, val key: KeySignature = KeySignature(0), val time: TimeSig? = null, val notes: List<StaffNote>)

/** Where each part of the score goes. x in staff spaces from the left edge; y as staff positions (0 = bottom line). */
data class LaidOut(
    val clef: Clef,
    val keyAccidentals: List<Pair<Double, Int>>,        // (x, staff position)
    val keySharp: Boolean,
    val time: TimeSig?, val timeX: Double,
    val notes: List<LaidNote>,
    val barlines: List<Double>,
    val width: Double,
    val lowest: Int, val highest: Int,                  // staff positions used (for the view's height)
)

/** [cross] = an x notehead (cymbals on the percussion clef); [mark] overrides the note's mark for this head. */
data class LaidHead(val position: Int, val accidental: Int?, val accidentalX: Double, val cross: Boolean = false, val mark: StaffNote.Mark? = null)

data class LaidNote(
    val index: Int,
    val x: Double,                     // the notehead's left edge
    val heads: List<LaidHead>,
    val ledgers: List<Int>,
    val rest: Boolean,
    val duration: Duration,
    val stemUp: Boolean,
    val stemEnd: Double,               // staff position where the stem ends (beam height for a group)
    val beamGroup: Int?,               // notes sharing a beam have the same id
    val beams: Int,                    // 1 for eighths, 2 for sixteenths (0 = none)
    val flags: Int,                    // flags when not beamed
    val tieToNext: Boolean,
    val chord: String?,
    val mark: StaffNote.Mark,
    val label: String?,
)

/**
 * Engraving rules, simplified for teaching (one voice, one staff):
 * - stems: down from the middle line up, else up; a chord or beam group goes by its average;
 *   a stem is 3.5 spaces (7 positions) long, beams sit at the group's extreme note ± 7;
 * - accidentals: shown when a note differs from what the key signature (or an earlier
 *   accidental on the same letter and octave in this bar) says; barlines reset them;
 * - beams: consecutive eighths/sixteenths inside one beat (one quarter) share a beam;
 * - spacing grows with the note value; an accidental takes extra room in front;
 * - percussion clef: one voice, every stem up, no accidentals, cymbals as x heads.
 */
object Engraver {
    const val HEAD_W = 1.18                 // a black notehead's width in staff spaces (Bravura)
    private const val STEM = 7

    fun spacing(d: Duration): Double = when (d.base) {
        1 -> 4.6; 2 -> 3.6; 4 -> 2.7; 8 -> 2.1; else -> 1.7
    } + if (d.dots > 0) 0.6 else 0.0

    fun layout(score: Score): LaidOut {
        val clefW = 3.4
        val sig = score.key
        val keyPos = sig.staffPositions(score.clef)
        val keyX = keyPos.indices.map { clefW + it * 1.0 }
        var x = clefW + keyPos.size * 1.0 + 0.6
        val timeX = x
        if (score.time != null) x += 2.4
        x += 0.6

        val notes = mutableListOf<LaidNote>()
        val barlines = mutableListOf<Double>()
        val inBar = HashMap<Pair<Letter, Int>, Int>()     // (letter, octave) -> alteration shown this bar
        var tick = 0
        val barTicks = score.time?.barTicks
        var lo = 0; var hi = 8

        // Beam groups: consecutive 8th/16th notes (not rests) within the same beat.
        val groupOf = IntArray(score.notes.size) { -1 }
        run {
            fun beamable(n: StaffNote) = !n.rest && n.duration.base >= 8 && !n.duration.triplet
            var t = 0; var gid = 0; var i = 0
            val ns = score.notes
            while (i < ns.size) {
                if (!beamable(ns[i])) { t += ns[i].duration.ticks; i++; continue }
                val beat = t / PPQ
                var j = i
                while (j < ns.size && beamable(ns[j]) && t / PPQ == beat) { t += ns[j].duration.ticks; j++ }
                if (j - i >= 2) { for (k in i until j) groupOf[k] = gid; gid++ }
                i = j                                   // j > i: ns[i] is beamable and starts in `beat`
            }
        }

        val drums = score.clef == Clef.PERCUSSION
        score.notes.forEachIndexed { i, n ->
            val heads = n.pitches.sortedBy { it.diatonic }.map { p ->
                val pos = score.clef.position(p)
                if (drums) return@map LaidHead(pos, null, 0.0, cross = Drum.at(pos)?.cross == true, mark = n.headMarks[p])
                val expected = inBar[p.letter to p.octave] ?: sig.alterOf(p.letter)
                val acc = if (p.alter != expected) p.alter else null
                if (acc != null) inBar[p.letter to p.octave] = p.alter
                LaidHead(pos, acc, 0.0, mark = n.headMarks[p])
            }
            val accRoom = if (heads.any { it.accidental != null }) 1.1 else 0.0
            val headX = x + accRoom
            val laidHeads = heads.map { it.copy(accidentalX = headX - 1.05) }
            val positions = heads.map { it.position }
            positions.forEach { lo = minOf(lo, it); hi = maxOf(hi, it) }
            val ledgers = positions.flatMap { score.clef.ledgerLines(it) }.distinct().sorted()
            val avg = if (positions.isEmpty()) 4.0 else positions.average()
            val stemUp = drums || avg < 4
            notes += LaidNote(i, headX, laidHeads, ledgers, n.rest, n.duration, stemUp,
                stemEnd = if (positions.isEmpty()) 4.0 else if (stemUp) (positions.max() + STEM).toDouble() else (positions.min() - STEM).toDouble(),
                beamGroup = groupOf[i].takeIf { it >= 0 },
                beams = if (n.duration.base == 8) 1 else if (n.duration.base >= 16) 2 else 0,
                flags = if (groupOf[i] < 0 && !n.rest) when (n.duration.base) { 8 -> 1; 16 -> 2; else -> 0 } else 0,
                tieToNext = n.tieToNext, chord = n.chord, mark = n.mark, label = n.label)
            x = headX + spacing(n.duration)
            tick += n.duration.ticks
            if (barTicks != null && tick % barTicks == 0 && i < score.notes.lastIndex) {
                barlines += x - 0.4; x += 0.8; inBar.clear()
            }
        }

        // One stem direction and one beam height per beam group.
        val byGroup = notes.filter { it.beamGroup != null }.groupBy { it.beamGroup!! }
        val fixed = notes.map { n ->
            val g = n.beamGroup?.let { byGroup.getValue(it) } ?: return@map n
            val all = g.flatMap { m -> m.heads.map { it.position } }
            val up = drums || all.average() < 4
            n.copy(stemUp = up, stemEnd = if (up) (all.max() + STEM).toDouble() else (all.min() - STEM).toDouble())
        }
        fixed.forEach { lo = minOf(lo, it.stemEnd.toInt()); hi = maxOf(hi, it.stemEnd.toInt()) }
        return LaidOut(score.clef, keyX.zip(keyPos), sig.fifths > 0, score.time, timeX, fixed, barlines, x + 0.4, lo, hi)
    }
}
