package dev.natto.core

import kotlin.random.Random

/**
 * The note-reading drill (F-2): one natural note on a clef, answered by its letter. The hint is
 * C2's landmark: the nearest landmark note drawn faint, and how many steps away the note is.
 * v1 ranges = what piece 1 (treble) and piece 2 (bass, left hand) ask, plus the ledger notes
 * around middle C.
 */
data class ReadingQuestion(val clef: Clef, val pitch: Pitch, val landmark: Pitch, val steps: Int) {
    fun isRight(answer: Letter): Boolean = answer == pitch.letter
    /** Answered on the keyboard: any key with the same pitch class, in any octave, is right. */
    fun isRightKey(midi: Int): Boolean = Math.floorMod(midi, 12) == Math.floorMod(pitch.midi, 12)
    /** The scheduler card for this note on this clef ("note-TREBLE-E4"). */
    val cardId: String get() = "note-${clef.name}-${pitch.name}"
    /** "+1", "−2", "0" (on the landmark itself). */
    val stepsLabel: String get() = when { steps > 0 -> "+$steps"; steps < 0 -> "−${-steps}"; else -> "0" }
}

object Reading {
    val RANGE: Map<Clef, List<Pitch>> = mapOf(
        Clef.TREBLE to naturals("C4", "A5"),
        Clef.BASS to naturals("E2", "E4"),
    )

    /**
     * The lowest key of the on-screen keyboard (C to C, an octave + 1) for each clef: middle C up in
     * the treble, the C below it in the bass. Questions outside the window are still answered by
     * pitch class: the keyboard names the note, the note itself is played at its real height.
     */
    fun keyboardLow(clef: Clef): Int = if (clef == Clef.TREBLE) 60 else 48

    private fun naturals(from: String, to: String): List<Pitch> {
        val a = Pitch.parse(from); val b = Pitch.parse(to)
        return (a.diatonic..b.diatonic).map { Pitch(Letter.entries[it % 7], 0, it / 7) }
    }

    /** A new question on [clef], never the same note as [previous]. */
    fun next(clef: Clef, previous: Pitch? = null, random: Random = Random.Default): ReadingQuestion {
        val pool = RANGE.getValue(clef).filter { it != previous }
        val p = pool[random.nextInt(pool.size)]
        val (landmark, steps) = Clef.nearestLandmark(clef, p)
        return ReadingQuestion(clef, p, landmark, steps)
    }

    /** The staff to show: the landmark first (faint, only with the hint), then the note to read. */
    fun score(q: ReadingQuestion, hint: Boolean, answered: Boolean?): Score {
        val mark = when (answered) { true -> StaffNote.Mark.RIGHT; false -> StaffNote.Mark.WRONG; null -> StaffNote.Mark.CURRENT }
        val notes = buildList {
            if (hint && q.steps != 0) add(StaffNote.note(q.landmark, Duration.QUARTER, StaffNote.Mark.GHOST, q.landmark.pitchClassName))
            add(StaffNote.note(q.pitch, Duration.QUARTER, mark, if (hint && q.steps != 0) q.stepsLabel else null))
        }
        return Score(q.clef, notes = notes)
    }
}
