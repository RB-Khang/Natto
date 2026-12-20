package dev.natto.core

/**
 * How each mode is used in real music: its stock vamp (degrees into [modeChords]), where it is
 * heard, and how to play it. Original descriptions by style, never song titles (no answer leaks
 * in ear rounds, no copyright questions). Shown in Phòng mode with a play button per vamp.
 */
data class ModeUse(
    val mode: Mode,
    val vamps: List<List<Int>>,          // each vamp = chord degrees 1..7, one bar each
    val styleVi: String, val styleEn: String,
    val tipVi: String, val tipEn: String,
    val laterInV1: Boolean = false,
)

object ModeUses {
    val ALL: Map<Mode, ModeUse> = listOf(
        ModeUse(Mode.LYDIAN, listOf(listOf(1, 2), listOf(1, 2, 7, 2)),
            "Nhạc phim, mở đầu bay bổng, ballad mơ màng", "Film scores, floating intros, dreamy ballads",
            "Giữ hợp âm I rồi lên II trưởng: nốt ♯4 nằm ngay trong hợp âm II.", "Hold I, then move to a major II: the ♯4 sits inside that II chord."),
        ModeUse(Mode.IONIAN, listOf(listOf(1, 5, 6, 4), listOf(1, 4)),
            "Pop, ballad, nhạc thiếu nhi, thánh ca", "Pop, ballads, children's songs, hymns",
            "Gam trưởng gốc: mọi mode khác được nghe bằng cách so với nó.", "The plain major scale: every other mode is heard against it."),
        ModeUse(Mode.MIXOLYDIAN, listOf(listOf(1, 7, 4, 1), listOf(1, 7)),
            "Rock, blues-rock, funk, folk", "Rock, blues-rock, funk, folk",
            "Hợp âm I là hợp âm 7 (I7) và có ♭VII: nốt ♭7 làm câu nhạc 'bụi' hơn trưởng.", "The I chord is a dominant 7 and there is a ♭VII: the ♭7 makes it grittier than major."),
        ModeUse(Mode.DORIAN, listOf(listOf(1, 4), listOf(1, 2)),
            "Soul, funk, jazz modal, R&B vamp", "Soul, funk, modal jazz, R&B vamps",
            "Tay trái giữ i7 – IV7, tay phải chạm nốt đặc trưng ♮6: nó là nốt 3 của hợp âm IV7.", "Left hand holds i7 – IV7, right hand lands on the colour note ♮6: it is the 3rd of IV7."),
        ModeUse(Mode.AEOLIAN, listOf(listOf(1, 6, 7, 1), listOf(1, 4, 6, 7)),
            "Pop buồn, rock, ballad thứ", "Sad pop, rock, minor ballads",
            "Gam thứ tự nhiên: ♭6 cho cảm giác buồn, ♭VI – ♭VII – i là đường về quen thuộc.", "The natural minor: ♭6 gives the sad colour, ♭VI – ♭VII – i is the familiar way home."),
        ModeUse(Mode.PHRYGIAN, listOf(listOf(1, 2), listOf(1, 2, 3, 2)),
            "Flamenco, metal, nhạc phim căng thẳng", "Flamenco, metal, tense film music",
            "Nửa cung ♭2 ngay trên chủ âm: i – ♭II là âm thanh của mode này.", "The half step ♭2 right above the tonic: i – ♭II is this mode's sound."),
        ModeUse(Mode.LOCRIAN, listOf(listOf(1, 2)),
            "Hiếm: metal, jazz (trên hợp âm m7♭5)", "Rare: metal, jazz (over m7♭5 chords)",
            "Chủ âm là hợp âm giảm (ø7) vì có ♭5: khó làm 'nhà', nên ít bài dùng trọn.", "The tonic chord is half-diminished (♭5), so it hardly feels like home: few pieces stay in it.",
            laterInV1 = true),
    ).associateBy { it.mode }
}

/** Builders for everything Natto plays. Ranges suit a phone speaker: bass from C2, melody around C4–C5. */
object Sounds {
    private const val DRONE_VEL = 60

    /** A chord laid out for the piano: the root low (C2–B2), the other tones close above G3. */
    fun voicing(chord: ModeChord): List<Int> {
        val root = 36 + Math.floorMod(chord.notes[0].midi, 12)
        val upper = chord.notes.drop(1).map { 55 + Math.floorMod(it.midi - 55, 12) }.sorted()
        return listOf(root) + upper
    }

    /** One chord, struck once and held [beats]. */
    fun chord(chord: ModeChord, beats: Double = 3.0): Phrase =
        Phrase(voicing(chord).map { PlayNote(it, 0.0, beats, 84) })

    /** The mode's scale up and down over a drone of the root + fifth: how a mode is first heard. */
    fun scaleOverDrone(root: Pitch, mode: Mode, bpm: Double = 100.0): Phrase {
        val sc = scale(root, mode).map { it.midi }
        val melody = sc + (sc[0] + 12) + sc.reversed()            // 1..7, 8, 7..1
        val drone = listOf(PlayNote(36 + Math.floorMod(sc[0], 12), 0.0, melody.size * 0.5 + 2.5, DRONE_VEL),
            PlayNote(43 + Math.floorMod(sc[0] + 7 - 43, 12), 0.0, melody.size * 0.5 + 2.5, DRONE_VEL))
        val notes = melody.mapIndexed { i, m -> PlayNote(m, 1.0 + i * 0.5, if (i == melody.lastIndex) 2.0 else 0.5, 88) }
        return Phrase(drone + notes, bpm)
    }

    /**
     * The colour note heard against its reference: over the drone, a short figure through the
     * colour degree in the reference mode, then the same figure in this mode (D Dorian: … B♭ …
     * then … B …). Empty for the two parents.
     */
    fun colourCompare(root: Pitch, mode: Mode, bpm: Double = 92.0): Phrase {
        val ref = mode.referenceMode ?: return Phrase(emptyList(), bpm)
        val d = mode.colourDegree!! - 1
        fun figure(m: Mode): List<Int> {
            val sc = scale(root, m).map { it.midi } + (scale(root, m)[0].midi + 12)
            val around = listOf(d - 1, d, d + 1, d).map { sc[it.coerceIn(0, 7)] }
            return around + sc[0]
        }
        val a = figure(ref); val b = figure(mode)
        val total = (a.size + b.size + 2).toDouble()
        val drone = PlayNote(36 + Math.floorMod(root.midi, 12), 0.0, total + 1, DRONE_VEL)
        val first = a.mapIndexed { i, m -> PlayNote(m, 0.5 + i, if (i == a.lastIndex) 1.5 else 1.0, 86) }
        val second = b.mapIndexed { i, m -> PlayNote(m, a.size + 1.5 + i, if (i == b.lastIndex) 1.5 else 1.0, if (i == 1) 100 else 86) }
        return Phrase(listOf(drone) + first + second, bpm)
    }

    /** A vamp, one bar per chord, looping: left hand root on 1, right hand comping on 1 and the "and" of 2. */
    fun vamp(root: Pitch, mode: Mode, degrees: List<Int>, bpm: Double = 88.0, drone: Boolean = false): Phrase {
        val chords = modeChords(root, mode)
        val beats = degrees.size * 4.0
        // F-5's "Nền": the root held low under the whole loop, so the colour is heard against home.
        val droneNotes = if (drone) listOf(PlayNote(36 + Math.floorMod(root.midi, 12), 0.0, beats, DRONE_VEL)) else emptyList()
        val notes = droneNotes + degrees.flatMapIndexed { bar, deg ->
            val v = voicing(chords[deg - 1]); val t = bar * 4.0
            listOf(PlayNote(v[0], t, 3.5, 82)) +
                v.drop(1).map { PlayNote(it, t, 1.4, 78) } +
                v.drop(1).map { PlayNote(it, t + 1.5, 2.3, 70) }
        }
        return Phrase(notes, bpm, loopBeats = beats)
    }

    /** Notes one after another, [beats] each, the last one held: an arpeggio or a scale as written. */
    fun line(pitches: List<Pitch>, beats: Double = 0.5, bpm: Double = 92.0): Phrase =
        Phrase(pitches.mapIndexed { i, p -> PlayNote(p.midi, i * beats, if (i == pitches.lastIndex) 1.5 else beats, 88) }, bpm)

    /** F-4's "Bấm cả khối thành chơi từng nốt": the chord struck as a block, then broken up and down. */
    fun blockThenBroken(c: TheoryChord, bpm: Double = 84.0): Phrase {
        val block = c.arpeggio.dropLast(1).map { PlayNote(it.midi, 0.0, 1.8, 84) }
        val broken = c.upDown.mapIndexed { i, p -> PlayNote(p.midi, 2.0 + i, if (i == 7) 2.0 else 1.0, 86) }
        return Phrase(block + broken, bpm)
    }

    /** F-4's "Nghe cả vòng": each chord of the loop as a bass note plus its arpeggio, one bar each. */
    fun arpeggioLoop(chords: List<TheoryChord>, bpm: Double = 76.0): Phrase = Phrase(chords.flatMapIndexed { bar, c ->
        val t = bar * 4.0
        listOf(PlayNote(36 + Math.floorMod(c.root.midi, 12), t, 3.8, 76)) +
            c.upDown.take(4).mapIndexed { i, p -> PlayNote(p.midi, t + i, 1.0, 84) }
    }, bpm)
}
