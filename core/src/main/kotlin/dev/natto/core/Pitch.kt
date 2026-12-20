package dev.natto.core

import kotlinx.serialization.Serializable

/** The seven note letters, in order from C. `semis` = semitones above C in the same octave. */
enum class Letter(val semis: Int) {
    C(0), D(2), E(4), F(5), G(7), A(9), B(11);

    /** The letter [steps] letters above (negative = below), wrapping round. */
    fun plus(steps: Int): Letter = entries[Math.floorMod(ordinal + steps, 7)]
}

/**
 * A spelled pitch: letter + alteration + octave (scientific: C4 = middle C = MIDI 60).
 * Notation needs the spelling, not just the key number: F♯4 and G♭4 sound the same but sit on
 * different staff positions and are read differently. `alter`: -2 = 𝄫, -1 = ♭, 0 = natural,
 * 1 = ♯, 2 = 𝄪.
 */
@Serializable
data class Pitch(val letter: Letter, val alter: Int = 0, val octave: Int = 4) {
    init { require(alter in -2..2) { "alter $alter" } }

    /** MIDI key number (C4 = 60). B♯3 is 60 and C♭4 is 59, as in real notation. */
    val midi: Int get() = (octave + 1) * 12 + letter.semis + alter

    /** Letters counted up from C0: the vertical position on any staff, accidentals ignored. */
    val diatonic: Int get() = octave * 7 + letter.ordinal

    /** The pitch [steps] letters above with the given alteration (no spelling rule applied). */
    fun stepUp(steps: Int, alter: Int = 0): Pitch {
        val d = diatonic + steps
        return Pitch(Letter.entries[Math.floorMod(d, 7)], alter, Math.floorDiv(d, 7))
    }

    /** "F♯4" (Unicode accidentals; the UI may draw its own glyphs). */
    val name: String get() = "${letter.name}${accidental(alter)}$octave"

    /** "F♯" without the octave. */
    val pitchClassName: String get() = "${letter.name}${accidental(alter)}"

    companion object {
        fun accidental(alter: Int): String = when (alter) {
            -2 -> "𝄫"; -1 -> "♭"; 0 -> ""; 1 -> "♯"; 2 -> "𝄪"
            else -> error("alter $alter")
        }

        /** "C4", "F#3", "Bb2", "Ebb5": ASCII input for tests and data files. */
        fun parse(text: String): Pitch {
            val m = Regex("""^([A-Ga-g])(##|#|bb|b)?(-?\d)$""").matchEntire(text.trim())
                ?: throw IllegalArgumentException("not a pitch: $text")
            val alter = when (m.groupValues[2]) { "##" -> 2; "#" -> 1; "b" -> -1; "bb" -> -2; else -> 0 }
            return Pitch(Letter.valueOf(m.groupValues[1].uppercase()), alter, m.groupValues[3].toInt())
        }

        /** A root name for a pitch class as chord charts write it: C D♭ D E♭ E F F♯ G A♭ A B♭ B. */
        fun sharpOrFlatName(pc: Int): String =
            listOf("C", "D♭", "D", "E♭", "E", "F", "F♯", "G", "A♭", "A", "B♭", "B")[Math.floorMod(pc, 12)]

        /** The plain spelling of a MIDI key: naturals and sharps (C, C♯, D … B). */
        fun sharpOf(midi: Int): Pitch {
            val pc = Math.floorMod(midi, 12); val octave = Math.floorDiv(midi, 12) - 1
            val natural = Letter.entries.lastOrNull { it.semis <= pc }!!
            return Pitch(natural, pc - natural.semis, octave)
        }
    }
}
