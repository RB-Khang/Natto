package dev.natto.core

/**
 * A clef = which pitch sits on the bottom line of the five-line staff.
 * Treble: E4 on the bottom line (G4 on the 2nd line, where the clef curls).
 * Bass: G2 on the bottom line (F3 on the 4th line, between the clef's dots).
 * Percussion: no pitch; drums by position (see [Drum]), spelled as treble so notation tokens work.
 */
enum class Clef(val bottomLine: Pitch) {
    TREBLE(Pitch(Letter.E, 0, 4)),
    BASS(Pitch(Letter.G, 0, 2)),
    PERCUSSION(Pitch(Letter.E, 0, 4));

    /**
     * Staff position counted in half-spaces up from the bottom line: 0 = bottom line, 1 = the
     * space above it, 2 = second line … 8 = top line. Negative = below the staff.
     */
    fun position(p: Pitch): Int = p.diatonic - bottomLine.diatonic

    /** The pitch at a staff position (natural; the key signature or an accidental alters it). */
    fun pitchAt(position: Int): Pitch = bottomLine.stepUp(position)

    /** True when the position is on a line (even), false for a space. */
    fun onLine(position: Int): Boolean = Math.floorMod(position, 2) == 0

    /**
     * Ledger lines a note at [position] needs, as staff positions: below the staff -2, -4 …
     * down to the note; above it 10, 12 … up to the note. Middle C in treble (position -2)
     * needs one ledger line at -2; B3 (-3) needs the same one.
     */
    fun ledgerLines(position: Int): List<Int> = when {
        position <= -2 -> (-2 downTo position step 2).toList()
        position >= 10 -> (10..position step 2).toList()
        else -> emptyList()
    }

    companion object {
        const val TOP_LINE = 8

        /** The landmark notes a reader anchors on (the C2 "landmark" hint counts steps from these). */
        val LANDMARKS: Map<Clef, List<Pitch>> = mapOf(
            TREBLE to listOf(Pitch.parse("C4"), Pitch.parse("G4"), Pitch.parse("C5"), Pitch.parse("G5")),
            BASS to listOf(Pitch.parse("F2"), Pitch.parse("C3"), Pitch.parse("F3"), Pitch.parse("C4")),
        )

        /** The landmark nearest to [p] on this clef, and the steps from it (+ = above). */
        fun nearestLandmark(clef: Clef, p: Pitch): Pair<Pitch, Int> =
            LANDMARKS.getValue(clef).map { it to (p.diatonic - it.diatonic) }.minBy { kotlin.math.abs(it.second) }
    }
}
