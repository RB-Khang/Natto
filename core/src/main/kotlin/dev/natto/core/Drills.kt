package dev.natto.core

import kotlin.math.abs
import kotlin.random.Random

/**
 * The v2 practice drills that fit two shapes (CURRICULUM.md "New drills"): a **choice** (a prompt,
 * a staff or keys, maybe a sound; answer with chips) or **keys** (press keys on the keyboard). One
 * screen in the app draws every item; each drill only makes items. Items carry their explanation in
 * both languages, shown after the answer.
 */
enum class Drill(val goal: Goal) {
    KEY_NAMES(Goal(15, avgMs = 3000)),
    INTERVALS_STAFF(Goal(12, avgMs = 5000)),
    CHORD_READ(Goal(10, avgMs = 9000)),
    INVERSIONS(Goal(12, avgMs = 7000)),
    FIND_SCALE(Goal(8, avgMs = 25000)),
    NAME_DEGREE(Goal(12, avgMs = 6000)),
    NAME_KEY(Goal(12, avgMs = 6000)),
    MAJOR_MINOR(Goal(10, accuracy = 0.8, avgMs = Int.MAX_VALUE)),
    FIND_NUMERAL(Goal(10, avgMs = 12000)),
    PROG_PLAY(Goal(6, accuracy = 0.8, avgMs = Int.MAX_VALUE)),
    EAR_CADENCE(Goal(12, accuracy = 0.8, avgMs = Int.MAX_VALUE)),
    CHORD_FOR_MELODY(Goal(10, avgMs = 8000)),
    NEAREST_VOICING(Goal(8, accuracy = 0.8, avgMs = Int.MAX_VALUE)),
    MODE_FROM_HOME(Goal(12, avgMs = 6000)),
    NAME_MODE(Goal(12, avgMs = 7000)),
    MODE_FOR_CHORD(Goal(12, avgMs = 7000)),
    DRUM_MAP(Goal(16, avgMs = 3000)),
    DRUM_COUNT(Goal(10, avgMs = 8000));

    /** Untimed drills (ear and multi-step ones) show no seconds in their goal line. */
    val timed: Boolean get() = goal.avgMs < Int.MAX_VALUE
}

sealed interface DrillItem {
    val prompt: Txt
    /** A big word on a card (the chord name, the numeral, "F"), with a smaller line under it. */
    val big: String?
    val sub: Txt?
    val figure: Figure?
    val listen: Phrase?
    val explain: Txt
}

/** Chips; [answer] = the right index. [autoPlay]: the sound is the question (ear drills). */
data class ChoiceItem(
    override val prompt: Txt,
    val options: List<Txt>,
    val answer: Int,
    override val explain: Txt,
    override val big: String? = null,
    override val sub: Txt? = null,
    override val figure: Figure? = null,
    override val listen: Phrase? = null,
    val autoPlay: Boolean = false,
) : DrillItem

enum class KeyMode {
    /** One press, graded at once by pitch class ("Bấm F"). */
    ONE,
    /** Each step: toggle keys, then Kiểm tra; right = exactly the step's pitch classes. */
    CLASSES,
    /** Press the step pitches one after another (a scale); a wrong key is counted, not advanced. */
    SEQUENCE,
    /** Exact keys: the chord [KeysItem.steps] (one step) voiced with the least hand movement from [KeysItem.from]. */
    NEAREST,
}

/**
 * Press keys. [steps]: what each step needs (CLASSES: one chord per step, PROG_PLAY has 4; SEQUENCE:
 * one pitch per step). [labels] = the big word per step (PROG_PLAY's numerals). [low] = the first
 * white key of the window, [whites] its width. [after] plays when the item is finished.
 */
data class KeysItem(
    override val prompt: Txt,
    val mode: KeyMode,
    val steps: List<List<Pitch>>,
    override val explain: Txt,
    override val big: String? = null,
    override val sub: Txt? = null,
    override val figure: Figure? = null,
    override val listen: Phrase? = null,
    val labels: List<String> = emptyList(),
    val low: Int = 60,
    val whites: Int = 8,
    val from: List<Int> = emptyList(),
    val after: Phrase? = null,
) : DrillItem

/** Names the app needs in both languages. */
object Names {
    private val SOLFEGE = mapOf(Letter.C to "Đô", Letter.D to "Rê", Letter.E to "Mi", Letter.F to "Fa", Letter.G to "Sol", Letter.A to "La", Letter.B to "Si")
    fun solfege(l: Letter): String = SOLFEGE.getValue(l)

    /** "Sol trưởng" / "G major", "Si giáng trưởng" / "B♭ major", "La thứ" / "A minor". */
    fun key(tonic: Pitch, minor: Boolean): Txt {
        val acc = when (tonic.alter) { 1 -> " thăng"; -1 -> " giáng"; else -> "" }
        return Txt("${solfege(tonic.letter)}$acc ${if (minor) "thứ" else "trưởng"}", "${tonic.pitchClassName} ${if (minor) "minor" else "major"}")
    }

    fun mode(m: Mode): String = m.name.lowercase().replaceFirstChar { it.uppercase() }

    /** A pitch as a [Notation] token ("F#4", "Bb3"). */
    fun ascii(p: Pitch): String = p.letter.name + when (p.alter) { 1 -> "#"; -1 -> "b"; 2 -> "##"; -2 -> "bb"; else -> "" } + p.octave

    fun octave(p: Pitch, by: Int) = Pitch(p.letter, p.alter, p.octave + by)
}

/** Chords of a key by degree, as Roman numerals (5.1, 5.7). */
object Diatonic {
    private val MAJOR_TRIADS = listOf(ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.MINOR, ChordQuality.MAJOR, ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.DIMINISHED)
    private val MAJOR_7THS = listOf(ChordQuality.MAJ7, ChordQuality.MIN7, ChordQuality.MIN7, ChordQuality.MAJ7, ChordQuality.DOM7, ChordQuality.MIN7, ChordQuality.HALF_DIM7)
    private val MINOR_TRIADS = listOf(ChordQuality.MINOR, ChordQuality.DIMINISHED, ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.MINOR, ChordQuality.MAJOR, ChordQuality.MAJOR)
    val MAJOR_NUMERALS = listOf("I", "ii", "iii", "IV", "V", "vi", "vii°")
    val MAJOR_7TH_NUMERALS = listOf("Imaj7", "ii7", "iii7", "IVmaj7", "V7", "vi7", "viiø7")
    val MINOR_NUMERALS = listOf("i", "ii°", "♭III", "iv", "v", "♭VI", "♭VII")

    fun root(tonic: Pitch, minor: Boolean, degree: Int): Pitch = scale(tonic, if (minor) Mode.AEOLIAN else Mode.IONIAN)[degree - 1]

    /** The chord on [degree] (1..7). In minor, "V7" is the borrowed dominant (E7 in A minor, 5.7). */
    fun chord(tonic: Pitch, minor: Boolean, degree: Int, seventh: Boolean): Chord {
        val r = root(tonic, minor, degree)
        val q = when {
            minor && seventh && degree == 5 -> ChordQuality.DOM7
            minor && seventh && degree == 2 -> ChordQuality.HALF_DIM7
            minor -> MINOR_TRIADS[degree - 1]
            seventh -> MAJOR_7THS[degree - 1]
            else -> MAJOR_TRIADS[degree - 1]
        }
        return Chord(r, q)
    }

    fun numeral(minor: Boolean, degree: Int, seventh: Boolean): String = when {
        minor && seventh && degree == 5 -> "V7"
        minor && seventh && degree == 2 -> "iiø7"
        minor -> MINOR_NUMERALS[degree - 1]
        seventh -> MAJOR_7TH_NUMERALS[degree - 1]
        else -> MAJOR_NUMERALS[degree - 1]
    }

    fun fifths(tonic: Pitch, minor: Boolean): Int = KeySignature.of(tonic, if (minor) Mode.AEOLIAN else Mode.IONIAN)!!.fifths
}

object Drills {
    private val MAJOR_KEYS = listOf("C4", "G4", "D4", "F4", "Bb4", "A4", "Eb4").map { Pitch.parse(it) }
    private val MINOR_KEYS = listOf("A4", "E4", "D4").map { Pitch.parse(it) }

    fun next(d: Drill, previous: DrillItem?, random: Random = Random.Default): DrillItem {
        repeat(30) {
            val item = make(d, random)
            if (item != previous) return item
        }
        return make(d, random)
    }

    fun make(d: Drill, r: Random): DrillItem = when (d) {
        Drill.KEY_NAMES -> keyName(r)
        Drill.INTERVALS_STAFF -> intervalOnStaff(r)
        Drill.CHORD_READ -> chordRead(r)
        Drill.INVERSIONS -> inversion(r)
        Drill.FIND_SCALE -> findScale(r)
        Drill.NAME_DEGREE -> nameDegree(r)
        Drill.NAME_KEY -> nameKey(r)
        Drill.MAJOR_MINOR -> majorMinor(r)
        Drill.FIND_NUMERAL -> findNumeral(r)
        Drill.PROG_PLAY -> progPlay(r)
        Drill.EAR_CADENCE -> cadence(r)
        Drill.CHORD_FOR_MELODY -> chordForMelody(r)
        Drill.NEAREST_VOICING -> nearest(r)
        Drill.MODE_FROM_HOME -> modeFromHome(r)
        Drill.NAME_MODE -> nameMode(r)
        Drill.MODE_FOR_CHORD -> modeForChord(r)
        Drill.DRUM_MAP -> drumMap(r)
        Drill.DRUM_COUNT -> drumCount(r)
    }

    // ── P8 ─────────────────────────────────────────────────────────────────────────────────────

    private fun drumWhere(d: Drum): Txt = when (d) {
        Drum.KICK -> Txt("Kick: khe dưới cùng, đạp bằng chân.", "Kick: the bottom space, played with the foot.")
        Drum.FLOOR_TOM -> Txt("Tom sàn: khe thứ hai, ngay dưới snare.", "Floor tom: the second space, just below the snare.")
        Drum.SNARE -> Txt("Snare: khe thứ ba, giữa khuông.", "Snare: the third space, the middle of the staff.")
        Drum.MID_TOM -> Txt("Tom giữa: dòng thứ tư, ngay trên snare.", "Mid tom: the fourth line, just above the snare.")
        Drum.HIGH_TOM -> Txt("Tom cao: khe trên cùng.", "High tom: the top space.")
        Drum.RIDE -> Txt("Ride: dấu x nằm trên dòng kẻ trên cùng.", "Ride: an x on the top line.")
        Drum.HIHAT -> Txt("Hi-hat: dấu x ngay trên khuông.", "Hi-hat: an x just above the staff.")
        Drum.CRASH -> Txt("Crash: dấu x trên một dòng kẻ phụ, cao nhất.", "Crash: an x on a ledger line, the highest.")
    }

    /** 8.1: one drum on the staff → which is it (4 chips, the neighbours on the staff first). */
    private fun drumMap(r: Random): ChoiceItem {
        val d = Drum.entries.pick(r)
        val near = Drum.entries.filter { it != d }.sortedBy { abs(it.position - d.position) + r.nextDouble() }.take(3)
        val opts = Drum.entries.filter { it == d || it in near }
        val right = opts.indexOf(d)
        return ChoiceItem(Txt("Nốt này là trống nào?", "Which drum is this?"), opts.map { it.txt }, right,
            figure = Figure.Staff("${Names.ascii(d.pitch)}:q", clef = Clef.PERCUSSION), listen = Drums.hit(d), explain = drumWhere(d))
    }

    /** 8.2: a groove on the staff → where does the kick (or snare) fall, counted in eighths. */
    private fun drumCount(r: Random): ChoiceItem {
        val pool = (DrumChapter.DRUM_BACKBEAT.bars() + DrumChapter.DRUM_OFFBEAT.bars()).distinct()
        val bar = pool.pick(r)
        val d = if (r.nextInt(3) == 0) Drum.SNARE else Drum.KICK
        val right = Drums.countOf(bar, d)
        val others = pool.map { Drums.countOf(it, d) }.distinct().filter { it != right }.shuffled(r).take(3)
        val opts = (others + right).sortedBy { it }
        val name = d.txt
        return ChoiceItem(Txt("${name.vi} đánh ở những phách nào?", "Where does the ${name.en.lowercase()} play?"), opts.map { Txt(it, it) }, opts.indexOf(right),
            figure = Figure.Staff(bar.notation(), clef = Clef.PERCUSSION, time = TimeSig.FOUR_FOUR), listen = Drums.phrase(bar, times = 2),
            explain = Txt("Đọc dọc theo từng phách: nốt ${if (d == Drum.KICK) "ở khe dưới cùng" else "ở khe giữa"} nằm dưới $right (\"&\" = \"và\", nửa sau của phách).",
                "Read down each beat: the note ${if (d == Drum.KICK) "in the bottom space" else "in the middle space"} sits under $right (\"&\" = the second half of the beat)."))
    }

    private fun <T> List<T>.pick(r: Random): T = this[r.nextInt(size)]

    /** [right] among [count] options drawn from [all], in [all]'s order; returns options + right index. */
    private fun <T> options(all: List<T>, right: T, count: Int, r: Random): Pair<List<T>, Int> {
        val others = (all - right).shuffled(r).take(count - 1)
        val chosen = all.filter { it == right || it in others }
        return chosen to chosen.indexOf(right)
    }

    private fun chordTokens(ps: List<Pitch>, dur: String = "w", symbol: String? = null) =
        (symbol?.let { "[$it]" } ?: "") + ps.joinToString("+") { Names.ascii(it) } + ":$dur"

    private fun blockAndBroken(ps: List<Pitch>): Phrase {
        val keys = ps.map { it.midi }
        return Phrase(keys.mapIndexed { i, k -> PlayNote(k, i * 0.5, 0.5, 86) } + keys.map { PlayNote(it, keys.size * 0.5 + 0.25, 2.0, 84) }, 96.0)
    }

    // ── P1 ─────────────────────────────────────────────────────────────────────────────────────

    private fun keyName(r: Random): KeysItem {
        val l = Letter.entries.pick(r)
        return KeysItem(Txt("Bấm phím này, ở quãng tám nào cũng được.", "Press this key, in any octave."), KeyMode.ONE,
            listOf(listOf(Pitch(l, 0, 4))), big = l.name, sub = Txt(Names.solfege(l), Names.solfege(l)),
            explain = when (l) {
                Letter.C -> Txt("C nằm ngay bên trái nhóm 2 phím đen.", "C sits just left of the group of 2 black keys.")
                Letter.F -> Txt("F nằm ngay bên trái nhóm 3 phím đen.", "F sits just left of the group of 3 black keys.")
                else -> Txt("Đếm từ C (trái nhóm 2 phím đen) hoặc F (trái nhóm 3): ${l.name} = ${Names.solfege(l)}.",
                    "Count from C (left of the 2 black keys) or F (left of the 3): ${l.name} = ${Names.solfege(l)}.")
            })
    }

    // ── P3 ─────────────────────────────────────────────────────────────────────────────────────

    private fun intervalOnStaff(r: Random): ChoiceItem {
        val iv = Interval.entries.pick(r)
        val roots = listOf("C4", "D4", "E4", "F4", "G4", "A4", "Bb4", "Eb4", "C5").map { Pitch.parse(it) }
        val root = roots.pick(r)
        val top = spelled(root, iv.steps, iv.semis)
        val together = r.nextBoolean()
        val notes = if (together) chordTokens(listOf(root, top)) else "${Names.ascii(root)}:h ${Names.ascii(top)}:h"
        val letters = (0..iv.steps).joinToString(", ") { root.stepUp(it).letter.name }
        return ChoiceItem(Txt("Quãng nào?", "Which interval?"), Interval.entries.map { Txt(it.vi, it.en) }, Interval.entries.indexOf(iv),
            figure = Figure.Staff(notes), listen = Chords.phrase(root, iv),
            explain = Txt("${root.pitchClassName} → ${top.pitchClassName}: ${iv.steps + 1} chữ cái ($letters), ${iv.semis} nửa cung = ${iv.vi}.",
                "${root.pitchClassName} → ${top.pitchClassName}: ${iv.steps + 1} letters ($letters), ${iv.semis} half steps = ${iv.en}."))
    }

    private val READ_ROOTS = listOf("C4", "D4", "E4", "F4", "G4", "A4", "Bb4", "Eb4").map { Pitch.parse(it) }

    private fun chordRead(r: Random): KeysItem {
        val q = listOf(ChordQuality.MAJOR, ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.MINOR, ChordQuality.DIMINISHED).pick(r)
        val roots = if (q == ChordQuality.DIMINISHED) READ_ROOTS.filter { it.alter == 0 } else READ_ROOTS
        val c = Chord(roots.pick(r), q)
        val names = c.notes.joinToString(" – ") { it.pitchClassName }
        return KeysItem(Txt("Đọc hợp âm trên khuông rồi bấm các nốt của nó (quãng tám nào cũng được).", "Read the chord on the staff, then press its notes (any octave)."),
            KeyMode.CLASSES, listOf(c.notes), figure = Figure.Staff(chordTokens(c.notes)), after = blockAndBroken(c.notes),
            explain = Txt("Nốt dưới cùng ${c.root.pitchClassName} là nốt gốc, rồi nhảy quãng 3, quãng 3: $names = ${c.name}.",
                "The bottom note ${c.root.pitchClassName} is the root, then a 3rd and a 3rd: $names = ${c.name}."))
    }

    private fun inversion(r: Random): ChoiceItem {
        val seventh = r.nextInt(3) == 0
        val q = if (seventh) listOf(ChordQuality.MAJ7, ChordQuality.DOM7, ChordQuality.MIN7).pick(r) else listOf(ChordQuality.MAJOR, ChordQuality.MINOR).pick(r)
        val c = Chord(READ_ROOTS.pick(r), q)
        val inv = r.nextInt(c.notes.size)
        var stack = c.notes.drop(inv) + c.notes.take(inv).map { Names.octave(it, 1) }
        if (stack.first().midi > Pitch.parse("G4").midi) stack = stack.map { Names.octave(it, -1) }
        val degrees = if (seventh) listOf("1", "3", "5", "7") else listOf("1", "3", "5")
        val invVi = listOf("thế gốc", "thế đảo 1", "thế đảo 2", "thế đảo 3")[inv]
        val invEn = listOf("root position", "1st inversion", "2nd inversion", "3rd inversion")[inv]
        val bass = c.notes[inv].pitchClassName
        val slash = if (inv == 0) c.name else "${c.name}/$bass"
        return ChoiceItem(Txt("Nốt thấp nhất là nốt mấy của hợp âm ${c.name}?", "Which note of ${c.name} is the lowest?"),
            degrees.map { Txt(it, it) }, inv, figure = Figure.Staff(chordTokens(stack, symbol = c.name)), listen = blockAndBroken(stack),
            explain = Txt("$bass là nốt ${degrees[inv]} của ${c.name} (${c.notes.joinToString(" ") { it.pitchClassName }}): $invVi, viết $slash.",
                "$bass is the ${degrees[inv]} of ${c.name} (${c.notes.joinToString(" ") { it.pitchClassName }}): $invEn, written $slash."))
    }

    // ── P4 ─────────────────────────────────────────────────────────────────────────────────────

    private fun findScale(r: Random): KeysItem {
        val minor = r.nextInt(3) == 0
        val tonic = (if (minor) MINOR_KEYS else MAJOR_KEYS).pick(r).let { if (it.midi > 67) Names.octave(it, -1) else it }
        val sc = scale(tonic, if (minor) Mode.AEOLIAN else Mode.IONIAN)
        val notes = sc + Names.octave(tonic, 1)
        val black = tonic.alter != 0
        val low = if (black) tonic.midi - 1 else tonic.midi
        val formula = if (minor) Txt("cung – nửa – cung – cung – nửa – cung – cung", "whole – half – whole – whole – half – whole – whole")
            else Txt("cung – cung – nửa – cung – cung – cung – nửa", "whole – whole – half – whole – whole – whole – half")
        val name = Names.key(tonic, minor)
        return KeysItem(Txt("Bấm gam ${name.vi} đi lên, từ nốt chủ đến nốt chủ cao.", "Play the ${name.en} scale up, tonic to tonic."),
            KeyMode.SEQUENCE, notes.map { listOf(it) }, big = tonic.pitchClassName + if (minor) "m" else "",
            sub = name, low = low, whites = if (black) 9 else 8, after = Sounds.line(notes, 0.5, 100.0),
            explain = Txt("${name.vi}: ${notes.joinToString(" ") { it.pitchClassName }} (${formula.vi}).",
                "${name.en}: ${notes.joinToString(" ") { it.pitchClassName }} (${formula.en})."))
    }

    private fun nameDegree(r: Random): ChoiceItem {
        val tonic = MAJOR_KEYS.pick(r)
        val sc = scale(tonic, Mode.IONIAN)
        val deg = r.nextInt(7)
        var p = sc[deg]
        while (p.midi < Pitch.parse("D4").midi) p = Names.octave(p, 1)
        while (p.midi > Pitch.parse("G5").midi) p = Names.octave(p, -1)
        val name = Names.key(tonic, false)
        val line = sc.joinToString(" ") { it.pitchClassName }
        return ChoiceItem(Txt("Giọng ${name.vi}. Nốt này là bậc mấy?", "Key of ${name.en}. Which degree is this note?"),
            (1..7).map { Txt("$it", "$it") }, deg, figure = Figure.Staff("${Names.ascii(p)}:w", key = Diatonic.fifths(tonic, false)),
            listen = Phrase(listOf(PlayNote(36 + Math.floorMod(tonic.midi, 12), 0.0, 3.0, 60), PlayNote(p.midi, 0.0, 2.5, 88)), 84.0),
            explain = Txt("$line: ${p.pitchClassName} là bậc ${deg + 1}.", "$line: ${p.pitchClassName} is degree ${deg + 1}."))
    }

    private val KEY_NAMES_BY_FIFTHS = mapOf(-3 to "Eb4", -2 to "Bb4", -1 to "F4", 0 to "C4", 1 to "G4", 2 to "D4", 3 to "A4").mapValues { Pitch.parse(it.value) }

    private fun nameKey(r: Random): ChoiceItem {
        val f = (-3..3).toList().pick(r)
        val tonic = KEY_NAMES_BY_FIFTHS.getValue(f)
        val all = KEY_NAMES_BY_FIFTHS.toSortedMap().values.toList()
        val (opts, ans) = options(all, tonic, 4, r)
        val sig = KeySignature(f)
        val list = sig.letters.joinToString(" ") { it.name + if (f > 0) "♯" else "♭" }
        val why = when {
            f == 0 -> Txt("Không có dấu nào: Đô trưởng.", "No sharps or flats: C major.")
            f > 0 -> Txt("$list: dấu ♯ cuối (${sig.letters.last().name}♯) là bậc 7, nốt chủ cao hơn nửa cung: ${tonic.pitchClassName}.",
                "$list: the last sharp (${sig.letters.last().name}♯) is degree 7, the tonic is a half step up: ${tonic.pitchClassName}.")
            f == -1 -> Txt("Một dấu ♭ (B♭): giọng F, nhớ thuộc.", "One flat (B♭): F major, learnt by heart.")
            else -> Txt("$list: dấu ♭ áp chót là nốt chủ: ${tonic.pitchClassName}.", "$list: the second-to-last flat is the tonic: ${tonic.pitchClassName}.")
        }
        return ChoiceItem(Txt("Hoá biểu này là giọng trưởng nào?", "Which major key has this signature?"),
            opts.map { Names.key(it, false) }, ans, figure = Figure.Staff("", key = f), explain = why)
    }

    private val RELATIVES = listOf("C4" to "A3", "G4" to "E4", "F4" to "D4", "D4" to "B3").map { Pitch.parse(it.first) to Pitch.parse(it.second) }

    private fun majorMinor(r: Random): ChoiceItem {
        val (maj, min) = RELATIVES.pick(r)
        val minor = r.nextBoolean()
        val tonic = if (minor) min else maj
        val degrees = if (minor) listOf(listOf(1, 4, 5, 1), listOf(1, 6, 7, 1), listOf(1, 4, 1, 5, 1)).pick(r)
            else listOf(listOf(1, 4, 5, 1), listOf(1, 6, 4, 5, 1), listOf(1, 5, 6, 4, 1)).pick(r)
        val chords = degrees.map { Diatonic.chord(tonic, minor, it, false).let { c -> if (minor && it == 5) Chord(c.root, ChordQuality.MAJOR) else c } }
        val notes = mutableListOf<PlayNote>()
        var top = 0
        chords.forEachIndexed { bar, c ->
            val keys = Lessons.voiceChord(c.name)
            keys.forEach { k -> notes += PlayNote(k, bar * 2.0, 1.9, if (k < 48) 72 else 66) }
            // a top line of chord tones above the chord, moving to the nearest tone, ending on the tonic
            val pcs = c.pitchClasses
            val want = if (bar == chords.lastIndex) Math.floorMod(tonic.midi, 12) else null
            val cand = (67..79).filter { Math.floorMod(it, 12) in pcs && (want == null || Math.floorMod(it, 12) == want) }
            top = if (top == 0) cand.first { Math.floorMod(it, 12) != Math.floorMod(c.root.midi, 12) || cand.size == 1 } else cand.minBy { abs(it - top) }
            notes += PlayNote(top, bar * 2.0, 0.9, 92)
            notes += PlayNote((cand.filter { it != top }.minByOrNull { abs(it - top) } ?: top), bar * 2.0 + 1.0, 0.9, 88)
        }
        val numerals = degrees.joinToString(" – ") { Diatonic.numeral(minor, it, false).let { n -> if (minor && it == 5) "V" else n } }
        val relName = Names.key(maj, false); val minName = Names.key(min, true)
        return ChoiceItem(Txt("Nghe câu nhạc: trưởng hay thứ?", "Listen: major or minor?"),
            listOf(Txt("Trưởng", "Major"), Txt("Thứ", "Minor")), if (minor) 1 else 0, autoPlay = true,
            listen = Phrase(notes, 84.0), figure = Figure.Staff("", key = Diatonic.fifths(maj, false)),
            explain = if (minor) Txt("Nhà là ${min.pitchClassName}, hợp âm đầu và cuối ${min.pitchClassName}m: ${minName.vi} ($numerals), chung hoá biểu với ${relName.vi}.",
                "Home is ${min.pitchClassName}, first and last chord ${min.pitchClassName}m: ${minName.en} ($numerals), same signature as ${relName.en}.")
            else Txt("Nhà là ${maj.pitchClassName}, hợp âm đầu và cuối ${maj.pitchClassName}: ${relName.vi} ($numerals). Cùng hoá biểu với ${minName.vi}.",
                "Home is ${maj.pitchClassName}, first and last chord ${maj.pitchClassName}: ${relName.en} ($numerals). Same signature as ${minName.en}."))
    }

    // ── P5 ─────────────────────────────────────────────────────────────────────────────────────

    private fun keyLine(tonic: Pitch, minor: Boolean) = Names.key(tonic, minor).let { Txt("Giọng ${it.vi}", "Key of ${it.en}") }

    private fun findNumeral(r: Random): KeysItem {
        val minor = r.nextInt(4) == 0
        val tonic = (if (minor) MINOR_KEYS else MAJOR_KEYS.take(5)).pick(r)
        val seventh = r.nextBoolean()
        val degree = if (minor && seventh) listOf(1, 2, 4, 5).pick(r) else (1..7).toList().pick(r)
        val c = Diatonic.chord(tonic, minor, degree, seventh)
        val num = Diatonic.numeral(minor, degree, seventh)
        val sc = scale(tonic, if (minor) Mode.AEOLIAN else Mode.IONIAN)
        val note = if (minor && seventh && degree == 5) Txt(" Bậc 7 được nâng (${c.notes[1].pitchClassName}) để có V7.", " Degree 7 is raised (${c.notes[1].pitchClassName}) to get V7.") else Txt("", "")
        return KeysItem(Txt("Bấm hợp âm của số La Mã này (quãng tám nào cũng được).", "Press the chord of this numeral (any octave)."),
            KeyMode.CLASSES, listOf(c.notes), big = num, sub = keyLine(tonic, minor), after = Chords.phrase(c),
            explain = Txt("Gam: ${sc.joinToString(" ") { it.pitchClassName }}. Bậc $degree = ${c.root.pitchClassName} → $num = ${c.name} (${c.notes.joinToString(" ") { it.pitchClassName }}).${note.vi}",
                "Scale: ${sc.joinToString(" ") { it.pitchClassName }}. Degree $degree = ${c.root.pitchClassName} → $num = ${c.name} (${c.notes.joinToString(" ") { it.pitchClassName }}).${note.en}"))
    }

    private data class Prog(val degrees: List<Int>, val seventh: Boolean, val minor: Boolean)
    private val PROGS = listOf(
        Prog(listOf(1, 5, 6, 4), false, false), Prog(listOf(1, 6, 4, 5), false, false),
        Prog(listOf(2, 5, 1, 1), true, false),
        Prog(listOf(1, 6, 7, 1), false, true), Prog(listOf(2, 5, 1, 1), true, true),
    )

    /** A progression as played: each chord one bar, bass + close voicing, looped once more. */
    fun progPhrase(chords: List<Chord>, bpm: Double = 88.0): Phrase = Phrase(chords.flatMapIndexed { bar, c ->
        Lessons.voiceChord(c.name).map { k -> PlayNote(k, bar * 4.0, 3.8, if (k < 48) 74 else 70) }
    }, bpm)

    private fun progPlay(r: Random): KeysItem {
        val p = PROGS.pick(r)
        val tonic = if (p.minor) MINOR_KEYS.pick(r) else (if (p.seventh) listOf("C4", "F4", "Bb4", "G4") else listOf("C4", "G4", "F4", "D4")).map { Pitch.parse(it) }.pick(r)
        val chords = p.degrees.map { d ->
            if (p.minor && p.seventh && d == 1) Chord(Diatonic.root(tonic, true, 1), ChordQuality.MIN7) else Diatonic.chord(tonic, p.minor, d, p.seventh)
        }
        val nums = p.degrees.map { d -> if (p.minor && p.seventh && d == 1) "i7" else Diatonic.numeral(p.minor, d, p.seventh) }
        return KeysItem(Txt("Bấm lần lượt từng hợp âm của vòng, rồi nghe cả vòng.", "Press each chord of the progression in turn, then hear the loop."),
            KeyMode.CLASSES, chords.map { it.notes }, labels = nums, sub = keyLine(tonic, p.minor), after = progPhrase(chords),
            explain = Txt("${nums.joinToString(" – ")} trong ${Names.key(tonic, p.minor).vi} = ${chords.joinToString(" – ") { it.name }}.",
                "${nums.joinToString(" – ")} in ${Names.key(tonic, p.minor).en} = ${chords.joinToString(" – ") { it.name }}."))
    }

    enum class Cadence(val last2: Pair<Int, Int>, val vi: String, val en: String) {
        AUTHENTIC(5 to 1, "Về nhà", "Home"),
        PLAGAL(4 to 1, "Kết nhẹ", "Soft close"),
        HALF(4 to 5, "Lơ lửng", "Hanging"),
        DECEPTIVE(5 to 6, "Bất ngờ", "Surprise"),
    }

    private fun cadence(r: Random): ChoiceItem {
        val k = Cadence.entries.pick(r)
        val tonic = listOf("C4", "G4", "F4", "D4", "Bb4", "A4").map { Pitch.parse(it) }.pick(r)
        val degrees = listOf(1, 6, k.last2.first, k.last2.second)
        val chords = degrees.map { Diatonic.chord(tonic, false, it, false) }
        val (a, b) = chords[2] to chords[3]
        val why = when (k) {
            Cadence.AUTHENTIC -> Txt("V → I (${a.name} → ${b.name}): xong hẳn. Bass xuống quãng 5.", "V → I (${a.name} → ${b.name}): fully closed. The bass falls a 5th.")
            Cadence.PLAGAL -> Txt("IV → I (${a.name} → ${b.name}): kết nhẹ, như thở ra.", "IV → I (${a.name} → ${b.name}): a soft close, like breathing out.")
            Cadence.HALF -> Txt("Dừng ở V (${b.name}): câu còn tiếp.", "Stops on V (${b.name}): the phrase goes on.")
            Cadence.DECEPTIVE -> Txt("V → vi (${a.name} → ${b.name}): tưởng về mà không. Bass lên một bước.", "V → vi (${a.name} → ${b.name}): seems to go home but doesn't. The bass steps up.")
        }
        val notes = chords.flatMapIndexed { bar, c -> Lessons.voiceChord(c.name).map { kk -> PlayNote(kk, bar * 2.0, if (bar == 3) 3.5 else 1.9, if (kk < 48) 76 else 70) } }
        return ChoiceItem(Txt("Nghe hai hợp âm cuối: câu kết kiểu gì?", "Listen to the last two chords: which cadence?"),
            Cadence.entries.map { Txt(it.vi, it.en) }, k.ordinal, autoPlay = true, listen = Phrase(notes, 84.0), explain = why)
    }

    private fun chordForMelody(r: Random): ChoiceItem {
        val tonic = listOf("C4", "G4", "F4").map { Pitch.parse(it) }.pick(r)
        val it = MelodyGen.chordForMelody(tonic, r)
        // the notes on beats 1 and 3, and any note longer than a beat: they spell the chord
        var t = 0
        val strong = mutableListOf<Pitch>()
        it.melody.notes.forEach { n -> n.pitch?.let { p -> if (t % (2 * PPQ) == 0 || n.duration.ticks > PPQ) strong += p }; t += n.duration.ticks }
        val names = strong.map { p -> p.pitchClassName }.distinct().joinToString(", ")
        val right = it.options[it.answer]
        val nums = listOf("I", "IV", "V")
        val notesOf = Lessons.parseChord(right).first.notes.joinToString(" ") { p -> p.pitchClassName }
        return ChoiceItem(Txt("Ô nhịp này hợp với hợp âm nào? Nhìn nốt ở phách 1 và 3.", "Which chord fits this bar? Look at beats 1 and 3."),
            it.options.mapIndexed { i, o -> Txt("$o (${nums[i]})", "$o (${nums[i]})") }, it.answer,
            figure = Figure.Staff(it.notation, key = it.keyFifths, time = TimeSig.FOUR_FOUR), listen = MelodyGen.phrase(it.melody, backing = false),
            sub = keyLine(tonic, false),
            explain = Txt("Phách mạnh: $names. Chỉ $right ($notesOf) có đủ: các nốt khác là nốt lướt hoặc nốt thêu.",
                "Strong beats: $names. Only $right ($notesOf) holds them all; the other notes are passing or neighbour notes."))
    }

    /** Total hand movement between two voicings with the same number of notes (voices matched low to high). */
    fun movement(from: List<Int>, to: List<Int>): Int = from.sorted().zip(to.sorted()).sumOf { (a, b) -> abs(a - b) }

    /** The smallest movement from [from] to any voicing of [pcs] (each class at least once) in [window]. */
    fun leastMovement(from: List<Int>, pcs: Set<Int>, window: IntRange): Int {
        val keys = window.filter { Math.floorMod(it, 12) in pcs }
        var best = Int.MAX_VALUE
        fun go(start: Int, chosen: List<Int>) {
            if (chosen.size == from.size) {
                if (chosen.map { Math.floorMod(it, 12) }.toSet() == pcs) best = minOf(best, movement(from, chosen))
                return
            }
            for (i in start until keys.size) go(i + 1, chosen + keys[i])
        }
        go(0, emptyList())
        return best
    }

    /** NEAREST_VOICING grading: the right classes, as many keys as before, movement ≤ the least + 2 (CURRICULUM.md). */
    fun nearestOk(from: List<Int>, pcs: Set<Int>, pressed: Collection<Int>, window: IntRange): Boolean =
        pressed.size == from.size && pressed.map { Math.floorMod(it, 12) }.toSet() == pcs &&
            movement(from, pressed.toList()) <= leastMovement(from, pcs, window) + 2

    private fun nearest(r: Random): KeysItem {
        val tonic = listOf("C4", "G4", "F4").map { Pitch.parse(it) }.pick(r)
        val (d1, d2) = listOf(1 to 6, 6 to 4, 4 to 5, 1 to 4, 1 to 5, 5 to 1, 2 to 5, 4 to 1, 5 to 6).pick(r)
        val a = Diatonic.chord(tonic, false, d1, false); val b = Diatonic.chord(tonic, false, d2, false)
        // the first chord: a close position with its lowest note between G3 and E4
        val inv = r.nextInt(3)
        var start = (a.notes.drop(inv) + a.notes.take(inv).map { Names.octave(it, 1) }).map { it.midi }
        while (start.first() > 64) start = start.map { it - 12 }
        while (start.first() < 55) start = start.map { it + 12 }
        val lowWhite = (start.first() - 3).let { if (Math.floorMod(it, 12) in setOf(1, 3, 6, 8, 10)) it - 1 else it }
        val window = lowWhite..(lowWhite + 17)
        val target = b.pitchClasses
        val best = leastMovement(start, target, window)
        val answer = run {
            val keys = window.filter { Math.floorMod(it, 12) in target }
            var found = emptyList<Int>()
            fun go(s: Int, ch: List<Int>) {
                if (found.isNotEmpty()) return
                if (ch.size == start.size) { if (ch.map { Math.floorMod(it, 12) }.toSet() == target && movement(start, ch) == best) found = ch; return }
                for (i in s until keys.size) go(i + 1, ch + keys[i])
            }
            go(0, emptyList()); found
        }
        val nm = { k: Int -> spellIn(k, b) }
        return KeysItem(Txt("Đang giữ ${a.name} (phím có chấm). Chuyển sang ${b.name} mà tay dời ít nhất: giữ nốt chung, nốt khác đi tới nốt gần nhất.",
            "You hold ${a.name} (the dotted keys). Move to ${b.name} with the least movement: keep common notes, move the others to the nearest."),
            KeyMode.NEAREST, listOf(b.notes), big = "${a.name} → ${b.name}", sub = keyLine(tonic, false), low = lowWhite, whites = 11, from = start,
            after = Phrase(start.map { PlayNote(it, 0.0, 1.8, 80) } + answer.map { PlayNote(it, 2.0, 2.5, 80) }, 84.0),
            explain = Txt("Gần nhất: ${answer.joinToString(" ") { nm(it) }} (dời tổng $best nửa cung; được tính đúng đến ${best + 2}).",
                "Nearest: ${answer.joinToString(" ") { nm(it) }} (moves $best half steps in all; up to ${best + 2} counts as right)."))
    }

    /** A key's name spelled as a tone of [c] ("B3" for G's 3rd), else plain sharps. */
    fun spellIn(midi: Int, c: Chord): String {
        val n = c.notes.firstOrNull { Math.floorMod(it.midi - midi, 12) == 0 } ?: return Pitch.sharpOf(midi).name
        return Pitch(n.letter, n.alter, n.octave + Math.floorDiv(midi - n.midi, 12)).name
    }

    // ── P6 ─────────────────────────────────────────────────────────────────────────────────────

    private val MODES_6 = Mode.entries.filter { it != Mode.LOCRIAN }
    private val WHITE_HOME = mapOf(Mode.IONIAN to Letter.C, Mode.DORIAN to Letter.D, Mode.PHRYGIAN to Letter.E, Mode.LYDIAN to Letter.F,
        Mode.MIXOLYDIAN to Letter.G, Mode.AEOLIAN to Letter.A, Mode.LOCRIAN to Letter.B)
    private val LETTER_ORDER = Mode.entries.sortedBy { WHITE_HOME.getValue(it).ordinal }

    private fun modeFromHome(r: Random): ChoiceItem {
        val m = MODES_6.pick(r)
        val home = Pitch(WHITE_HOME.getValue(m), 0, 4).let { if (it.midi > 65) Names.octave(it, -1) else it }
        val (opts, ans) = options(LETTER_ORDER.filter { it != Mode.LOCRIAN }, m, 4, r)
        val line = scale(home, m).joinToString(" ") { it.pitchClassName }
        return ChoiceItem(Txt("Chỉ dùng phím trắng, nhà là ${home.letter.name}. Mode nào?", "White keys only, home on ${home.letter.name}. Which mode?"),
            opts.map { Txt(Names.mode(it), Names.mode(it)) }, ans, big = home.letter.name, sub = Txt("nhà · chỉ phím trắng", "home · white keys only"),
            listen = Sounds.scaleOverDrone(home, m),
            explain = Txt("$line trên nhà ${home.letter.name} = ${Names.mode(m)}. Thứ tự: C Ionian, D Dorian, E Phrygian, F Lydian, G Mixolydian, A Aeolian.",
                "$line with home ${home.letter.name} = ${Names.mode(m)}. In order: C Ionian, D Dorian, E Phrygian, F Lydian, G Mixolydian, A Aeolian."))
    }

    private fun nameMode(r: Random): ChoiceItem {
        val m = MODES_6.pick(r)
        val root = Pitch.parse("C4")
        val sc = scale(root, m)
        val (opts, ans) = options(MODES_6, m, 4, r)
        val colour = m.colourDegree?.let { d -> Txt("Nốt đặc trưng: ${m.degreeLabels[d - 1]}.", "Its colour note: ${m.degreeLabels[d - 1]}.") }
            ?: if (m == Mode.IONIAN) Txt("Đây là gam trưởng.", "This is the major scale.") else Txt("Đây là gam thứ tự nhiên.", "This is the natural minor scale.")
        return ChoiceItem(Txt("Gam này trên nhà C là mode nào?", "Which mode is this scale on C?"),
            opts.map { Txt(Names.mode(it), Names.mode(it)) }, ans, big = m.degreeLabels.joinToString(" "),
            figure = Figure.Keys(marked = (sc + Pitch.parse("C5")).map { Names.ascii(it) }), listen = Sounds.scaleOverDrone(root, m),
            explain = Txt("${m.degreeLabels.joinToString(" ")} = ${Names.mode(m)}. ${colour.vi}", "${m.degreeLabels.joinToString(" ")} = ${Names.mode(m)}. ${colour.en}"))
    }

    private fun modeForChord(r: Random): ChoiceItem {
        val tonic = listOf("C4", "F4", "G4", "Bb4", "D4").map { Pitch.parse(it) }.pick(r)
        val degree = listOf(1, 2, 4, 5).pick(r)
        val c = Diatonic.chord(tonic, false, degree, true)
        val mode = when (degree) { 1 -> Mode.IONIAN; 2 -> Mode.DORIAN; 4 -> Mode.LYDIAN; else -> Mode.MIXOLYDIAN }
        val choices = listOf(Mode.IONIAN, Mode.DORIAN, Mode.LYDIAN, Mode.MIXOLYDIAN)
        val num = Diatonic.numeral(false, degree, true)
        val line = scale(c.root, mode).joinToString(" ") { it.pitchClassName }
        return ChoiceItem(Txt("Hợp âm này dùng mode nào?", "Which mode goes over this chord?"),
            choices.map { Txt(Names.mode(it), Names.mode(it)) }, choices.indexOf(mode), big = c.name,
            sub = Txt("${keyLine(tonic, false).vi} · $num", "${keyLine(tonic, false).en} · $num"), listen = Chords.phrase(c),
            explain = Txt("$num: mode bắt đầu từ bậc $degree của gam = ${c.root.pitchClassName} ${Names.mode(mode)} ($line).",
                "$num: the mode starting on degree $degree of the scale = ${c.root.pitchClassName} ${Names.mode(mode)} ($line)."))
    }
}
