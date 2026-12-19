package dev.natto.core

/**
 * The seven modes of the major scale, in Natto's order: brightest to darkest. Walking down the
 * ladder lowers exactly one note each step (Lydian ♯4 → Ionian 4, → Mixolydian ♭7, → Dorian ♭3,
 * → Aeolian ♭6, → Phrygian ♭2, → Locrian ♭5), which is how the app teaches them: two parents
 * (major, minor) and one colour note each.
 *
 * `semis` = semitones above the root for degrees 1..7. `shift` = fifths from the root's own major
 * key to the mode's key signature (D Dorian has C major's signature: D major is 2♯, shift -2 → 0).
 */
enum class Mode(val semis: List<Int>, val shift: Int, val colourDegree: Int?, val reference: String?) {
    LYDIAN(listOf(0, 2, 4, 6, 7, 9, 11), 1, 4, "IONIAN"),
    IONIAN(listOf(0, 2, 4, 5, 7, 9, 11), 0, null, null),
    MIXOLYDIAN(listOf(0, 2, 4, 5, 7, 9, 10), -1, 7, "IONIAN"),
    DORIAN(listOf(0, 2, 3, 5, 7, 9, 10), -2, 6, "AEOLIAN"),
    AEOLIAN(listOf(0, 2, 3, 5, 7, 8, 10), -3, null, null),
    PHRYGIAN(listOf(0, 1, 3, 5, 7, 8, 10), -4, 2, "AEOLIAN"),
    LOCRIAN(listOf(0, 1, 3, 5, 6, 8, 10), -5, 5, "PHRYGIAN");

    /** Major family (major 3rd) or minor family (minor 3rd): the parent the learner compares with. */
    val isMajor: Boolean get() = semis[2] == 4

    /**
     * The mode it is compared with to hear its colour: Lydian and Mixolydian against Ionian,
     * Dorian and Phrygian against Aeolian, Locrian against Phrygian (one note apart, the ♭5).
     * Ionian and Aeolian are the two parents themselves.
     */
    val referenceMode: Mode? get() = reference?.let { valueOf(it) }

    /** The neighbour one step darker on the ladder, and which degree it lowers. */
    val darker: Pair<Mode, Int>? get() = entries.getOrNull(ordinal + 1)?.let { next ->
        next to (0..6).first { semis[it] != next.semis[it] } + 1
    }

    /**
     * Degree labels against the major scale, as musicians write them: "1 2 ♭3 4 5 6 ♭7" for
     * Dorian. The colour degree is the one the UI underlines.
     */
    val degreeLabels: List<String> get() = semis.mapIndexed { i, s ->
        val diff = s - IONIAN.semis[i]
        (if (diff < 0) "♭" else if (diff > 0) "♯" else "") + (i + 1)
    }
}

/** A spelled scale: one of each letter, root first (D Dorian = D E F G A B C). */
fun scale(root: Pitch, mode: Mode): List<Pitch> = mode.semis.mapIndexed { i, s ->
    val letterPitch = root.stepUp(i)                       // the right letter and octave
    val natural = Pitch(letterPitch.letter, 0, letterPitch.octave)
    Pitch(natural.letter, (root.midi + s) - natural.midi, natural.octave)
}

/** A key signature: + sharps / - flats, -7..7. */
data class KeySignature(val fifths: Int) {
    init { require(fifths in -7..7) { "fifths $fifths" } }

    /** The letters it alters, in the order they are written (F C G … or B E A …). */
    val letters: List<Letter> get() = if (fifths >= 0) SHARPS.take(fifths) else FLATS.take(-fifths)

    /** +1 for a sharp, -1 for a flat, 0 when the letter is untouched. */
    fun alterOf(letter: Letter): Int = if (letter in letters) (if (fifths > 0) 1 else -1) else 0

    /**
     * Where each accidental is written on the staff (standard placement), in writing order.
     * The bass clef writes the same pitches two octaves lower, which lands one line (two
     * positions) lower on its staff: treble F♯ on the top line (8), bass F♯ on the 4th line (6).
     */
    fun staffPositions(clef: Clef): List<Int> {
        val treble = (if (fifths >= 0) SHARP_TREBLE.take(fifths) else FLAT_TREBLE.take(-fifths))
            .map { Clef.TREBLE.position(Pitch.parse(it)) }
        return if (clef == Clef.TREBLE) treble else treble.map { it - 2 }
    }

    companion object {
        private val SHARPS = listOf(Letter.F, Letter.C, Letter.G, Letter.D, Letter.A, Letter.E, Letter.B)
        private val FLATS = SHARPS.reversed()
        private val SHARP_TREBLE = listOf("F5", "C5", "G5", "D5", "A4", "E5", "B4")
        private val FLAT_TREBLE = listOf("B4", "E5", "A4", "D5", "G4", "C5", "F4")
        private val LETTER_FIFTHS = mapOf(Letter.F to -1, Letter.C to 0, Letter.G to 1, Letter.D to 2, Letter.A to 3, Letter.E to 4, Letter.B to 5)

        /** The signature for [root] in [mode]: D Dorian → none, E♭ Lydian → 2♭… (null if > 7). */
        fun of(root: Pitch, mode: Mode): KeySignature? {
            val f = LETTER_FIFTHS.getValue(root.letter) + 7 * root.alter + mode.shift
            return if (f in -7..7) KeySignature(f) else null
        }
    }
}

/** Seventh-chord qualities a major-scale mode can produce, with how they are written. */
enum class Quality(val intervals: List<Int>, val symbol: String) {
    MAJ7(listOf(0, 4, 7, 11), "maj7"),
    DOM7(listOf(0, 4, 7, 10), "7"),
    MIN7(listOf(0, 3, 7, 10), "m7"),
    HALF_DIM(listOf(0, 3, 6, 10), "m7♭5");

    val isMinorThird: Boolean get() = intervals[1] == 3

    companion object {
        fun of(intervals: List<Int>): Quality = entries.firstOrNull { it.intervals == intervals }
            ?: error("not a major-scale 7th chord: $intervals")
    }
}

/** A diatonic seventh chord of a mode: its notes, quality and Roman numeral (IV7, ♭VIImaj7, iiø7). */
data class ModeChord(val degree: Int, val notes: List<Pitch>, val quality: Quality, val roman: String) {
    val name: String get() = notes.first().pitchClassName + quality.symbol
    fun contains(letter: Letter): Boolean = notes.any { it.letter == letter }
}

private val ROMANS = listOf("I", "II", "III", "IV", "V", "VI", "VII")

/** The seven 7th chords the mode generates, degree by degree (the "Phòng mode" table). */
fun modeChords(root: Pitch, mode: Mode): List<ModeChord> {
    val sc = scale(root, mode)
    val ext = sc + sc.map { Pitch(it.letter, it.alter, it.octave + 1) }
    return (0..6).map { d ->
        val notes = listOf(ext[d], ext[d + 2], ext[d + 4], ext[d + 6])
        val q = Quality.of(notes.map { it.midi - notes[0].midi })
        val acc = mode.semis[d] - Mode.IONIAN.semis[d]
        val numeral = ROMANS[d].let { if (q.isMinorThird) it.lowercase() else it }
        val suffix = when (q) { Quality.MAJ7 -> "maj7"; Quality.DOM7 -> "7"; Quality.MIN7 -> "7"; Quality.HALF_DIM -> "ø7" }
        ModeChord(d + 1, notes, q, (if (acc < 0) "♭" else if (acc > 0) "♯" else "") + numeral + suffix)
    }
}

/**
 * The mode's characteristic chord set against its "twin": the chords that hold the colour note,
 * each paired with the same-degree chord of the reference mode (C Dorian IV7 = F7 against
 * C Aeolian iv7 = Fm7). Empty for the two parents.
 */
fun characteristicPairs(root: Pitch, mode: Mode): List<Pair<ModeChord, ModeChord>> {
    val ref = mode.referenceMode ?: return emptyList()
    val colour = scale(root, mode)[mode.colourDegree!! - 1].letter
    val mine = modeChords(root, mode); val theirs = modeChords(root, ref)
    return mine.zip(theirs).filter { (a, b) -> a.contains(colour) && a.quality != b.quality }
}
