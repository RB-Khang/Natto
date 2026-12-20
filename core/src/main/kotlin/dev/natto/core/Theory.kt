package dev.natto.core

/**
 * F-4 (Lý thuyết): a chord becomes an arpeggio, the arpeggio plus "fill-in" notes becomes a scale,
 * and changing one fill-in while keeping the chord becomes a mode. One per chord of piece 1.
 *
 * [root] is where it sits on the keyboard (a white key, so the octave + 1 keyboard starts on it);
 * [scaleFingers] = right-hand fingers for degrees 1..8, the thumb passing under where a 1 follows a
 * bigger number.
 */
data class TheoryChord(val name: String, val root: Pitch, val minor: Boolean, val roman: String, val scaleFingers: List<Int>) {
    val home: Mode get() = if (minor) Mode.AEOLIAN else Mode.IONIAN

    /** 1 3 5 8 of the chord. */
    val arpeggio: List<Pitch> get() = scaleNotes.let { listOf(it[0], it[2], it[4], it[7]) }

    /** Up and back down, as the staff shows it: 1 3 5 8 | 8 5 3 1, with right-hand fingers 1 2 3 5 | 5 3 2 1. */
    val upDown: List<Pitch> get() = arpeggio + arpeggio.reversed()
    val upDownFingers: List<Int> get() = listOf(1, 2, 3, 5, 5, 3, 2, 1)

    /** The scale from the root to its octave (8 notes). */
    val scaleNotes: List<Pitch> get() = scale(root, home).let { it + Pitch(it[0].letter, it[0].alter, it[0].octave + 1) }

    /** Index into [scaleNotes]: 1, 3, 5 and 8 are the chord; 2, 4, 6 and 7 fill the gaps. */
    fun isChordTone(index: Int): Boolean = index == 0 || index == 2 || index == 4 || index == 7

    /** The scale degree (0-based) where the thumb passes under: the first 1 after another finger. */
    val thumbUnder: Int get() = (1 until scaleFingers.size).first { scaleFingers[it] == 1 }

    /** The bridge to modes: the parent and its two neighbours on the ladder that keep this chord. */
    val bridge: List<Mode> get() = if (minor) listOf(Mode.AEOLIAN, Mode.DORIAN, Mode.PHRYGIAN) else listOf(Mode.IONIAN, Mode.LYDIAN, Mode.MIXOLYDIAN)
}

/** The degree (1..7) where [mode] differs from [parent], null when they are the same. */
fun changedDegree(mode: Mode, parent: Mode): Int? = (0..6).firstOrNull { mode.semis[it] != parent.semis[it] }?.plus(1)

object Theory {
    private fun p(s: String) = Pitch.parse(s)

    /** Piece 1's chords, I–V–vi–IV in C, in the octave the keyboard shows them. */
    val PIECE1: List<TheoryChord> = listOf(
        TheoryChord("C", p("C4"), minor = false, roman = "I", scaleFingers = listOf(1, 2, 3, 1, 2, 3, 4, 5)),
        TheoryChord("G", p("G3"), minor = false, roman = "V", scaleFingers = listOf(1, 2, 3, 1, 2, 3, 4, 5)),
        TheoryChord("Am", p("A3"), minor = true, roman = "vi", scaleFingers = listOf(1, 2, 3, 1, 2, 3, 4, 5)),
        TheoryChord("F", p("F4"), minor = false, roman = "IV", scaleFingers = listOf(1, 2, 3, 4, 1, 2, 3, 4)),
    )
}

/**
 * "Chơi theo": the learner plays a sequence of keys on the on-screen keyboard; the next one is lit.
 * A wrong key is counted and does not advance, so the learner finds the right one by ear and eye.
 * Immutable: [press] returns the next state (Compose state holds it).
 */
data class PlayAlong(val targets: List<Int>, val index: Int = 0, val mistakes: Int = 0) {
    val done: Boolean get() = index >= targets.size
    val next: Int? get() = targets.getOrNull(index)
    fun isRight(midi: Int): Boolean = !done && midi == targets[index]
    fun press(midi: Int): PlayAlong = when {
        done -> this
        isRight(midi) -> copy(index = index + 1)
        else -> copy(mistakes = mistakes + 1)
    }
}

/**
 * F-5 (Mode mới, hear it first): one vamp, played with the colour note and with its reference note,
 * the colour note found inside a chord of the vamp, then the name. The root makes the mode all
 * white keys (F Lydian, G Mixolydian, D Dorian, E Phrygian), so the reference note is the one black
 * key: the design's dashed B♭ against D Dorian's B.
 */
data class ColourLesson(val mode: Mode) {
    init { require(mode.colourDegree != null && !ModeUses.ALL.getValue(mode).laterInV1) { "no colour lesson for $mode" } }

    val root: Pitch get() = Pitch.parse(WHITE_ROOT.getValue(mode))
    val reference: Mode get() = mode.referenceMode!!
    val degree: Int get() = mode.colourDegree!!
    val colour: Pitch get() = scale(root, mode)[degree - 1]
    val referenceNote: Pitch get() = scale(root, reference)[degree - 1]
    val vamp: List<Int> get() = ModeUses.ALL.getValue(mode).vamps.first()

    /** The vamp's chords in this mode and, note for note the same but the colour, in the reference mode. */
    val chords: List<ModeChord> get() = modeChords(root, mode).let { all -> vamp.map { all[it - 1] } }
    val referenceChords: List<ModeChord> get() = modeChords(root, reference).let { all -> vamp.map { all[it - 1] } }

    /** The chord of the vamp that holds the colour note (Dorian: G7, whose 3rd is B). */
    val colourChord: ModeChord get() = chords.first { it.contains(colour.letter) }

    /** The keyboard window: root to its octave, all white keys for the mode. */
    val keyboardLow: Int get() = root.midi
    val scaleKeys: List<Int> get() = scale(root, mode).map { it.midi } + (root.midi + 12)

    val cardId: String get() = cardId(mode)

    companion object {
        private val WHITE_ROOT = mapOf(Mode.LYDIAN to "F4", Mode.MIXOLYDIAN to "G3", Mode.DORIAN to "D4", Mode.PHRYGIAN to "E4")
        fun has(mode: Mode): Boolean = mode in WHITE_ROOT
        /** The scheduler card of a mode's colour ("mode-DORIAN"): Modes tab shows its state. */
        fun cardId(mode: Mode): String = "mode-${mode.name}"
    }
}
