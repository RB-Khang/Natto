package dev.natto.core

/**
 * Natto v2's theory base (docs/design/v2/CURRICULUM.md): 7 parts, each an ordered list of lessons;
 * a lesson is 2–5 short steps and ends in practice (chapters of the existing drills). The content
 * lives in `lessons/P1.kt` … `P7.kt` as data; one renderer in the app draws every lesson.
 * Text is Vietnamese + English side by side (a missing English line fails a test).
 */
data class Txt(val vi: String, val en: String)

/** The three bands of the map. */
enum class Band { READING, HARMONY, EAR }

data class Part(
    val number: Int,
    val title: Txt,
    val promise: Txt,
    val band: Band,
    /** A start marker instead of "learn first" (P2 alongside P1, P7 after P3). */
    val startNote: Txt? = null,
)

/**
 * What a step shows and plays. Notes are written in [Notation]; chord sequences as symbols
 * separated by spaces or "|" ("C | Am | F | G7").
 */
sealed interface Figure {
    /** A staff: clef, key signature (sharps > 0, flats < 0), optional meter, the notes. */
    data class Staff(
        val notes: String,
        val clef: Clef = Clef.TREBLE,
        val key: Int = 0,
        val time: TimeSig? = null,
    ) : Figure

    /**
     * The keyboard from [low] (a white key, 8 white keys), [marked] keys tinted, [labels] shown on keys
     * (pitch → short label such as "1", "3", "C4"). Pitches are spelled ("Eb4"), so TalkBack names them right.
     */
    data class Keys(
        val marked: List<String> = emptyList(),
        val labels: Map<String, String> = emptyMap(),
        val low: String = "C4",
    ) : Figure

    /** A staff with the keyboard under it. */
    data class Both(val staff: Staff, val keys: Keys) : Figure
}

/**
 * A play button: a melody in [Notation], chords as symbols (one per bar of 4 beats, voiced by
 * [Lessons.voiceChord]), or both together (melody over its chords).
 */
data class Listen(
    val label: Txt,
    val melody: String? = null,
    val chords: String? = null,
    val bpm: Double = 84.0,
    val clicks: Boolean = false,
    /** Notes on the percussion clef ([Drum] positions) played on the drum kit. */
    val drums: String? = null,
)

/**
 * One inline question ("Thử"), not graded: a wrong answer shows the right one and "Thử lại".
 * KEY: tap a key (any octave); [answer] = a pitch ("F4"). CHOICE: chips; [answer] = the right index.
 */
data class TryIt(
    val prompt: Txt,
    val options: List<Txt> = emptyList(),
    val answer: String = "0",
    val figure: Figure? = null,
    val explain: Txt? = null,
) {
    val isKey: Boolean get() = options.isEmpty()
}

data class Step(
    val heading: Txt,
    val body: Txt,
    val figure: Figure? = null,
    val listen: List<Listen> = emptyList(),
    val tryIt: TryIt? = null,
)

data class Lesson(
    val id: String,                     // "3.2"
    val title: Txt,
    val canDo: Txt,
    val steps: List<Step>,
    val practice: List<String>,         // chapter ids (existing or new drills; see Lessons.isBuilt)
    val needs: List<String> = emptyList(),
    val links: List<String> = emptyList(),
    /** Things the phone can't check (fingering, playing on a real piano): shown, never counted. */
    val realPiano: Txt? = null,
) {
    val part: Int get() = id.substringBefore('.').toInt()
}

/**
 * The compact notation lesson data uses: tokens separated by spaces, "|" for a barline (ignored:
 * the engraver draws bars from the meter). A token is an optional chord symbol in brackets, then a
 * pitch ("C4", "F#4", "Bb3"), a chord of pitches joined by "+" ("C4+E4+G4") or "R" (rest), a colon
 * and a duration: w h q e s, each "." adds a dot, "3" makes it a triplet; "~" at the end ties to the
 * next note. Examples: "C4:q", "[Am]A3+C4+E4:h", "R:e", "E4:q.~".
 */
object Notation {
    data class Item(val pitches: List<Pitch>, val duration: Duration, val rest: Boolean, val tie: Boolean, val chord: String?)

    fun parse(text: String): List<Item> = text.split(Regex("\\s+")).filter { it.isNotBlank() && it != "|" }.map { token(it) }

    private fun token(raw: String): Item {
        var t = raw
        var chord: String? = null
        if (t.startsWith("[")) { chord = t.substring(1, t.indexOf(']')); t = t.substring(t.indexOf(']') + 1) }
        val tie = t.endsWith("~"); if (tie) t = t.dropLast(1)
        val parts = t.split(":")
        require(parts.size == 2) { "bad token $raw" }
        val d = parts[1]
        val base = when (d.first()) { 'w' -> 1; 'h' -> 2; 'q' -> 4; 'e' -> 8; 's' -> 16; else -> error("bad duration $raw") }
        val dur = Duration(base, d.count { it == '.' }, triplet = '3' in d)
        val rest = parts[0] == "R"
        val pitches = if (rest) emptyList() else parts[0].split("+").map { Pitch.parse(it) }
        return Item(pitches, dur, rest, tie, chord)
    }

    /** The notes as a staff score (marks and labels added by the caller). */
    fun score(f: Figure.Staff): Score = Score(f.clef, KeySignature(f.key), f.time, parse(f.notes).map {
        if (it.rest) StaffNote(emptyList(), it.duration, rest = true, chord = it.chord)
        else StaffNote(it.pitches, it.duration, tieToNext = it.tie, chord = it.chord)
    })

    /** The notes in time (ties joined, rests silent), from [start] beats. */
    fun playNotes(text: String, start: Double = 0.0, velocity: Int = 88): List<PlayNote> {
        val out = mutableListOf<PlayNote>()
        var t = start
        var tiedIn = false
        for (it in parse(text)) {
            val beats = it.duration.ticks.toDouble() / PPQ
            if (!it.rest) {
                if (tiedIn) {
                    // lengthen the notes this one continues
                    it.pitches.forEach { p ->
                        val i = out.indexOfLast { n -> n.midi == p.midi }
                        if (i >= 0) out[i] = out[i].copy(length = out[i].length + beats)
                    }
                } else it.pitches.forEach { p -> out += PlayNote(p.midi, t, beats * 0.92, velocity) }
            }
            tiedIn = !it.rest && it.tie
            t += beats
        }
        return out
    }

    fun beats(text: String): Double = parse(text).sumOf { it.duration.ticks.toDouble() / PPQ }
}

object Lessons {
    /** "Am", "G7", "Cmaj7", "Bm7b5", "Bdim", "F/A" (a bass note after "/"), with ♭/♯ or b/#. */
    fun parseChord(symbol: String): Pair<Chord, Pitch?> {
        val s = symbol.replace("♭", "b").replace("♯", "#")
        val (main, bass) = s.split("/").let { it[0] to it.getOrNull(1) }
        val m = Regex("^([A-G][b#]?)(.*)$").matchEntire(main) ?: error("bad chord $symbol")
        val root = Pitch.parse(m.groupValues[1] + "4")
        val q = when (m.groupValues[2]) {
            "" -> ChordQuality.MAJOR; "m" -> ChordQuality.MINOR; "dim", "°" -> ChordQuality.DIMINISHED
            "maj7" -> ChordQuality.MAJ7; "7" -> ChordQuality.DOM7; "m7" -> ChordQuality.MIN7
            "m7b5", "ø7", "ø" -> ChordQuality.HALF_DIM7
            else -> error("unknown chord quality in $symbol")
        }
        return Chord(root, q) to bass?.let { Pitch.parse(it + "3") }
    }

    /** A chord for the piano: bass (root, or the slash bass) in C2–B2, the rest close above G3. */
    fun voiceChord(symbol: String): List<Int> {
        val (c, bass) = parseChord(symbol)
        val low = 36 + Math.floorMod((bass ?: c.root).midi, 12)
        val upper = c.notes.map { 55 + Math.floorMod(it.midi - 55, 12) }.sorted()
        return listOf(low) + upper
    }

    /** What a Listen plays: chords one bar (4 beats) each, the melody over them, clicks if asked. */
    fun phrase(l: Listen): Phrase {
        val notes = mutableListOf<PlayNote>()
        l.chords?.let { cs ->
            cs.split(Regex("[\\s|]+")).filter { it.isNotBlank() }.forEachIndexed { bar, sym ->
                voiceChord(sym).forEach { k -> notes += PlayNote(k, bar * 4.0, 3.8, if (k < 48) 74 else 70) }
            }
        }
        l.melody?.let { notes += Notation.playNotes(it, 0.0, 92) }
        l.drums?.let { notes += Drums.playNotation(it) }
        if (l.clicks) {
            val beats = maxOf(l.melody?.let { Notation.beats(it) } ?: l.drums?.let { Notation.beats(it) } ?: 0.0, (l.chords?.split(Regex("[\\s|]+"))?.count { it.isNotBlank() } ?: 0) * 4.0)
            (0 until beats.toInt()).forEach { b -> notes += PlayNote(if (b % 4 == 0) Rhythms.CLICK_HIGH else Rhythms.CLICK_LOW, b.toDouble(), 0.1, 55) }
        }
        return Phrase(notes, l.bpm)
    }
}
