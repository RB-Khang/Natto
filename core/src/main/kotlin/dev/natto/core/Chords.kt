package dev.natto.core

import kotlin.random.Random

/** The pitch [steps] letters above [root] that is [semis] semitones above it (spelled: a 3rd of E♭ is G, of E is G♯). */
fun spelled(root: Pitch, steps: Int, semis: Int): Pitch {
    val natural = root.stepUp(steps).let { Pitch(it.letter, 0, it.octave) }
    return Pitch(natural.letter, root.midi + semis - natural.midi, natural.octave)
}

/** The intervals chords are built from (chapter 1): two 3rds, then the 4th and 5th that frame them. */
enum class Interval(val steps: Int, val semis: Int, val vi: String, val en: String) {
    MINOR_THIRD(2, 3, "3 thứ", "minor 3rd"),
    MAJOR_THIRD(2, 4, "3 trưởng", "major 3rd"),
    FOURTH(3, 5, "4 đúng", "perfect 4th"),
    FIFTH(4, 7, "5 đúng", "perfect 5th"),
}

/** Chord qualities, as stacked intervals above the root (semitones) and how the name is written. */
enum class ChordQuality(val semis: List<Int>, val symbol: String, val vi: String, val en: String) {
    MAJOR(listOf(0, 4, 7), "", "trưởng", "major"),
    MINOR(listOf(0, 3, 7), "m", "thứ", "minor"),
    DIMINISHED(listOf(0, 3, 6), "dim", "giảm", "diminished"),
    MAJ7(listOf(0, 4, 7, 11), "maj7", "7 trưởng", "major 7th"),
    DOM7(listOf(0, 4, 7, 10), "7", "7 (át)", "dominant 7th"),
    MIN7(listOf(0, 3, 7, 10), "m7", "7 thứ", "minor 7th"),
    HALF_DIM7(listOf(0, 3, 6, 10), "m7♭5", "7 nửa giảm", "half-diminished 7th");

    val isSeventh: Boolean get() = semis.size == 4
}

/** A chord: a spelled root and a quality. Notes are stacked 3rds, spelled from the root. */
data class Chord(val root: Pitch, val quality: ChordQuality) {
    val notes: List<Pitch> get() = quality.semis.mapIndexed { i, s -> spelled(root, i * 2, s) }
    val name: String get() = root.pitchClassName + quality.symbol
    val pitchClasses: Set<Int> get() = notes.map { Math.floorMod(it.midi, 12) }.toSet()
    /** The arpeggio as played: 1 3 5 (7) 8, as pitch classes in order. */
    val arpeggioClasses: List<Int> get() = notes.map { Math.floorMod(it.midi, 12) } + Math.floorMod(root.midi, 12)
}

/**
 * Hợp âm chapters: the intervals, telling chord qualities apart, finding a chord on the keyboard
 * from its name (triads, then 7ths), and playing its arpeggio. Keys are answered by pitch class, so
 * the one-octave keyboard holds every chord (G B D can be G4 B4 D4 or D4 G4 B4).
 */
enum class ChordChapter(val goal: Goal) {
    INTERVALS(Goal(12, avgMs = 4000)),
    QUALITIES(Goal(12, avgMs = 4000)),
    FIND_TRIADS(Goal(10, avgMs = 8000)),
    FIND_SEVENTHS(Goal(10, avgMs = 10000)),
    ARPEGGIOS(Goal(10, avgMs = 6000)),
}

object Chords {
    /** Roots used everywhere: the white keys and the two flats most songs meet first. */
    val ROOTS: List<Pitch> = listOf("C4", "D4", "E4", "F4", "G4", "A4", "B4", "Bb4", "Eb4").map { Pitch.parse(it) }
    private val TRIADS = listOf(ChordQuality.MAJOR, ChordQuality.MINOR)

    /** An interval above a root in the keyboard octave (root C4..B4 so the top stays playable). */
    fun nextInterval(previous: Pair<Pitch, Interval>?, random: Random = Random.Default): Pair<Pitch, Interval> {
        while (true) {
            val root = ROOTS[random.nextInt(ROOTS.size)].let { Pitch(it.letter, it.alter, 4) }
            val iv = Interval.entries[random.nextInt(Interval.entries.size)]
            if (root to iv != previous) return root to iv
        }
    }

    /** A chord for a chapter: qualities mixes in diminished (the vii° of a key); finding uses major/minor or the three 7ths. */
    fun nextChord(ch: ChordChapter, previous: Chord?, random: Random = Random.Default): Chord {
        val qualities = when (ch) {
            ChordChapter.QUALITIES -> listOf(ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.DIMINISHED)
            ChordChapter.FIND_SEVENTHS -> listOf(ChordQuality.MAJ7, ChordQuality.DOM7, ChordQuality.MIN7)
            else -> TRIADS
        }
        while (true) {
            val q = qualities[random.nextInt(qualities.size)]
            // B dim and E♭ dim are real but awkward to spell for a beginner; keep diminished on white-key roots.
            val roots = if (q == ChordQuality.DIMINISHED) ROOTS.filter { it.alter == 0 } else ROOTS
            val c = Chord(roots[random.nextInt(roots.size)], q)
            if (c != previous && c.notes.all { it.alter in -1..1 }) return c
        }
    }

    /** The chord as heard: broken up, then together (the voicing lives near middle C). */
    fun phrase(c: Chord, bpm: Double = 96.0): Phrase {
        val keys = c.notes.map { it.midi }
        val broken = keys.mapIndexed { i, k -> PlayNote(k, i * 0.5, 0.5, 86) }
        val block = keys.map { PlayNote(it, keys.size * 0.5 + 0.25, 2.0, 84) }
        return Phrase(broken + block, bpm)
    }

    /** Two notes of an interval: one after the other, then together. */
    fun phrase(root: Pitch, iv: Interval, bpm: Double = 96.0): Phrase {
        val top = root.midi + iv.semis
        return Phrase(listOf(PlayNote(root.midi, 0.0, 0.9, 86), PlayNote(top, 1.0, 0.9, 86),
            PlayNote(root.midi, 2.2, 1.8, 82), PlayNote(top, 2.2, 1.8, 82)), bpm)
    }
}

/** The Hợp âm chapters in order, as ids (they share the "chapters done" set with the Đọc course). */
object ChordCourse {
    val ORDER: List<String> = ChordChapter.entries.map { it.name }
    fun number(id: String): Int = ORDER.indexOf(id) + 1
    fun next(id: String): String? = ORDER.getOrNull(ORDER.indexOf(id) + 1)
}
