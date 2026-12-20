package dev.natto.core

import kotlin.random.Random

/**
 * When a chapter is done: the last [window] answers, at least [accuracy] right, on average under
 * [avgMs] per note. A rolling window, so an early slow start doesn't count against the learner
 * forever, and a finish line they can see coming (owner, 2026-12-20: chapters with an end, no
 * daily schedule).
 */
data class Goal(val window: Int, val accuracy: Double = 0.9, val avgMs: Int)

/** One answer: right or not, and how long it took. */
data class Answer(val right: Boolean, val ms: Int)

/** Where a learner stands against a [Goal] (the last `window` answers). */
data class GoalProgress(val goal: Goal, val answered: Int, val right: Int, val avgMs: Int) {
    val accuracy: Double get() = if (answered == 0) 0.0 else right.toDouble() / answered
    val passed: Boolean get() = answered >= goal.window && accuracy >= goal.accuracy && avgMs <= goal.avgMs

    companion object {
        fun of(goal: Goal, answers: List<Answer>): GoalProgress {
            val last = answers.takeLast(goal.window)
            return GoalProgress(goal, last.size, last.count { it.right }, if (last.isEmpty()) 0 else last.sumOf { it.ms } / last.size)
        }
    }
}

/**
 * The Đọc chapters, in order: landmarks first, then the treble clef widening, the bass clef, then
 * short groups of notes read left to right (the step from single notes to melodies), and last
 * two-bar melodies with rhythm. [Course] puts the rhythm chapters before the melodies.
 */
enum class ReadingChapter(val clef: Clef, val notes: List<String>, val chunk: Int, val goal: Goal, val melody: Boolean = false,
                          /** Key signatures a question is drawn in (fifths); notes take the signature's ♯/♭ (KEY_READING, 4.3). */
                          val keys: List<Int> = listOf(0)) {
    TREBLE_LANDMARKS(Clef.TREBLE, listOf("C4", "G4", "C5"), 1, Goal(10, avgMs = 3000)),
    TREBLE_LOW(Clef.TREBLE, range("C4", "G4"), 1, Goal(20, avgMs = 2500)),
    TREBLE_OCTAVE(Clef.TREBLE, range("C4", "C5"), 1, Goal(20, avgMs = 2500)),
    TREBLE_HIGH(Clef.TREBLE, range("C4", "A5"), 1, Goal(20, avgMs = 2500)),
    BASS_LANDMARKS(Clef.BASS, listOf("F3", "C3", "C4"), 1, Goal(10, avgMs = 3000)),
    BASS(Clef.BASS, range("E2", "E4"), 1, Goal(20, avgMs = 2500)),
    TREBLE_GROUPS(Clef.TREBLE, range("C4", "C5"), 4, Goal(32, avgMs = 2000)),
    BASS_GROUPS(Clef.BASS, range("G2", "G3"), 4, Goal(32, avgMs = 2000)),
    /** Câu giai điệu: two bars with rhythm (see [Melodies]); they come after the rhythm chapters in [Course]. */
    /** 1.7: sharps and flats on the staff, treble C4–C5 (no E♯/B♯/C♭/F♭), mixed with naturals. */
    ACCIDENTALS(Clef.TREBLE, range("C4", "C5") + listOf("C#4", "Db4", "D#4", "Eb4", "F#4", "Gb4", "G#4", "Ab4", "A#4", "Bb4", "C#5"), 1, Goal(20, avgMs = 3000)),
    /** 4.3: groups of 4 read in G, D, F or B♭; the signature changes the notes, not the staff. */
    KEY_READING(Clef.TREBLE, range("C4", "C5"), 4, Goal(32, avgMs = 2500), keys = listOf(1, 2, -1, -2)),
    TREBLE_MELODY(Clef.TREBLE, range("C4", "C5"), 0, Goal(32, avgMs = 2000), melody = true),
    BASS_MELODY(Clef.BASS, range("G2", "G3"), 0, Goal(32, avgMs = 2000), melody = true),
    /** 4.6: two bars from [MelodyGen] in G or F (fits its chords, heard over them once read). */
    KEY_MELODY(Clef.TREBLE, range("C4", "C5"), 0, Goal(32, avgMs = 2000), melody = true, keys = listOf(1, -1)),
    /** 5.8: four bars with chord symbols in C, G or F; after the melody, the root of each chord. */
    LEAD_SHEET(Clef.TREBLE, range("C4", "C5"), 0, Goal(40, avgMs = 2500), melody = true, keys = listOf(0, 1, -1));

    /** Made by the melody generator v2 (keys + chords), not [Melodies]. */
    val generated: Boolean get() = this == KEY_MELODY || this == LEAD_SHEET

    val pitches: List<Pitch> get() = notes.map { Pitch.parse(it) }
}

/** The naturals from [from] to [to] ("C4".."G4" → C4 D4 E4 F4 G4). Top level: enum entries can't call their companion. */
private fun range(from: String, to: String): List<String> {
    val a = Pitch.parse(from).diatonic; val b = Pitch.parse(to).diatonic
    return (a..b).map { Pitch(Letter.entries[it % 7], 0, it / 7).name }
}

/** A natural as the key signature writes it (F → F♯ in G). */
fun KeySignature.spell(p: Pitch): Pitch = Pitch(p.letter, alterOf(p.letter), p.octave)

object Chapters {
    /**
     * The next note of a single-note chapter: never the previous one, and notes the learner has
     * missed more often come up more (weight 1 + 2 × misses, capped): the only "review" left.
     */
    fun nextNote(ch: ReadingChapter, misses: Map<String, Int>, previous: Pitch? = null, random: Random = Random.Default): Pitch {
        val pool = ch.pitches.filter { it != previous }.ifEmpty { ch.pitches }
        val weights = pool.map { 1 + 2 * (misses[it.name] ?: 0).coerceAtMost(5) }
        var r = random.nextInt(weights.sum())
        pool.forEachIndexed { i, p -> r -= weights[i]; if (r < 0) return p }
        return pool.last()
    }

    /**
     * A group of [ReadingChapter.chunk] notes to read left to right, made up on the spot (no borrowed
     * melodies): mostly steps and small skips (a 2nd or 3rd, sometimes a 4th), staying in range,
     * never the same note twice in a row, the way short melodic figures move.
     */
    fun nextGroup(ch: ReadingChapter, random: Random = Random.Default): List<Pitch> {
        val pool = ch.pitches
        var i = random.nextInt(pool.size)
        val out = mutableListOf(pool[i])
        while (out.size < ch.chunk) {
            val size = listOf(1, 1, 1, 2, 2, 3)[random.nextInt(6)]
            val up = if (i - size < 0) true else if (i + size >= pool.size) false else random.nextBoolean()
            i += if (up) size else -size
            out += pool[i]
        }
        return out
    }

    /** Misses after one answer: +1 when wrong, −1 (down to 0) when right, so a fixed note stops coming up more. */
    fun updateMisses(misses: Map<String, Int>, note: Pitch, right: Boolean): Map<String, Int> {
        val n = (misses[note.name] ?: 0) + if (right) -1 else 1
        return if (n <= 0) misses - note.name else misses + (note.name to n)
    }
}
