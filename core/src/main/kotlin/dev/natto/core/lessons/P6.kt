package dev.natto.core.lessons

import dev.natto.core.*

/** Part 6 of the theory base (docs/design/v2/CURRICULUM.md): Modes. */
object P6 {
    val PART = Part(
        6,
        Txt("Modes", "Modes"),
        Txt(
            "Cảm nhận được Modes có thật và dùng để làm gì, không cần học hết mọi gam.",
            "A feel for what modes are and what they're for, without learning every scale.",
        ),
        Band.HARMONY,
    )

    /** A scale in quarter notes over a repeated bass note (2 bars of 4/4). */
    private fun overBass(bass: String, notes: String) = notes.split(" ").joinToString(" ") { "$bass+$it:q" }

    /** A scale written as eighth notes (one bar of 4/4). */
    private fun eighths(notes: String) = notes.split(" ").joinToString(" ") { "$it:e" }

    private val FOUR = TimeSig.FOUR_FOUR

    val LESSONS: List<Lesson> = listOf(
        Lesson(
            id = "6.1",
            title = Txt("Mode là gì", "What a mode is"),
            canDo = Txt(
                "Nói tên mode khi biết nốt nhà và chỉ dùng phím trắng.",
                "Name the mode when you know the home note and only white keys are used.",
            ),
            steps = listOf(
                Step(
                    Txt("Cùng bảy nốt, nhà khác.", "Same seven notes, a different home."),
                    Txt(
                        "Lấy bảy phím trắng của Đô trưởng nhưng đặt nhà ở D: tay trái giữ D, tay phải đi D E F G A B C D. Nghe khác hẳn Đô trưởng, dù không có nốt nào mới.",
                        "Take the seven white keys of C major but put home on D: the left hand holds D, the right hand plays D E F G A B C D. It sounds clearly different from C major, though there is no new note.",
                    ),
                    figure = Figure.Keys(
                        marked = listOf("D4", "E4", "F4", "G4", "A4", "B4", "C5", "D5"),
                        labels = mapOf("D4" to "1", "D5" to "1"),
                        low = "D4",
                    ),
                    listen = listOf(
                        Listen(Txt("Phím trắng trên bass C", "White keys over a C bass"), melody = overBass("C3", "C4 D4 E4 F4 G4 A4 B4 C5")),
                        Listen(Txt("Phím trắng trên bass D", "White keys over a D bass"), melody = overBass("D3", "D4 E4 F4 G4 A4 B4 C5 D5")),
                    ),
                ),
                Step(
                    Txt("Mode là gam nhìn từ một nhà khác.", "A mode is a scale seen from a different home."),
                    Txt(
                        "Bảy nốt của Đô trưởng cho bảy mode, mỗi mode bắt đầu từ một phím trắng: C Ionian, D Dorian, E Phrygian, F Lydian, G Mixolydian, A Aeolian, B Locrian.",
                        "The seven notes of C major give seven modes, each starting on a white key: C Ionian, D Dorian, E Phrygian, F Lydian, G Mixolydian, A Aeolian, B Locrian.",
                    ),
                    figure = Figure.Keys(
                        marked = listOf("C4", "D4", "E4", "F4", "G4", "A4", "B4"),
                        labels = mapOf("C4" to "Ion", "D4" to "Dor", "E4" to "Phr", "F4" to "Lyd", "G4" to "Mix", "A4" to "Aeo", "B4" to "Loc"),
                    ),
                    tryIt = TryIt(
                        Txt("Chỉ phím trắng, nhà ở G. Mode nào?", "White keys only, home on G. Which mode?"),
                        options = listOf("Dorian", "Lydian", "Mixolydian", "Aeolian").map { Txt(it, it) },
                        answer = "2",
                        explain = Txt(
                            "Bắt đầu từ G trên phím trắng là G Mixolydian.",
                            "Starting on G with white keys is G Mixolydian.",
                        ),
                    ),
                ),
                Step(
                    Txt("Nhà do bass quyết định.", "The bass decides home."),
                    Txt(
                        "Nhà được quyết định bởi nốt bass và hợp âm lặp lại (vamp), không phải bởi danh sách nốt.",
                        "Home is decided by the bass note and the repeated chord (the vamp), not by the list of notes.",
                    ),
                ),
                Step(
                    Txt("Bạn đã biết hai mode.", "You already know two modes."),
                    Txt(
                        "Ionian = gam trưởng (Bài 4.1). Aeolian = gam thứ tự nhiên (Bài 4.5).",
                        "Ionian = the major scale (lesson 4.1). Aeolian = the natural minor scale (lesson 4.5).",
                    ),
                    listen = listOf(
                        Listen(Txt("C Ionian", "C Ionian"), melody = overBass("C3", "C4 D4 E4 F4 G4 A4 B4 C5")),
                        Listen(Txt("A Aeolian", "A Aeolian"), melody = overBass("A2", "A3 B3 C4 D4 E4 F4 G4 A4")),
                    ),
                ),
            ),
            practice = listOf("MODE_FROM_HOME"),
            needs = listOf("4.5", "5.1"),
            links = listOf("6.2"),
        ),

        Lesson(
            id = "6.2",
            title = Txt("Thang mode: hạ từng nốt một", "The mode ladder"),
            canDo = Txt(
                "Xếp 7 mode trên cùng một nốt nhà, mỗi hàng hạ một nốt, và chỉ ra nốt đặc trưng.",
                "Line up the 7 modes on one home note, each row lowering one note, and point out the characteristic note.",
            ),
            steps = listOf(
                Step(
                    Txt("Giữ nhà cố định.", "Keep home fixed."),
                    Txt(
                        "Giờ giữ nhà ở C và so bảy mode. Xếp chúng sao cho mỗi hàng xuống, đúng một nốt hạ nửa cung.",
                        "Now keep home on C and compare the seven modes. Line them up so that each row down lowers exactly one note by a half step.",
                    ),
                    listen = listOf(
                        Listen(Txt("C Ionian", "C Ionian"), melody = overBass("C3", "C4 D4 E4 F4 G4 A4 B4 C5")),
                        Listen(Txt("C Mixolydian (hạ 7)", "C Mixolydian (7 lowered)"), melody = overBass("C3", "C4 D4 E4 F4 G4 A4 Bb4 C5")),
                    ),
                ),
                Step(
                    Txt("Thứ tự.", "The order."),
                    Txt(
                        "Lydian (♯4) → Ionian (hạ 4) → Mixolydian (hạ 7) → Dorian (hạ 3) → Aeolian (hạ 6) → Phrygian (hạ 2) → Locrian (hạ 5).",
                        "Lydian (♯4) → Ionian (4 lowered) → Mixolydian (7 lowered) → Dorian (3 lowered) → Aeolian (6 lowered) → Phrygian (2 lowered) → Locrian (5 lowered).",
                    ),
                    figure = Figure.Staff(
                        eighths("C4 D4 E4 F#4 G4 A4 B4 C5") + " | " + eighths("C4 D4 E4 F4 G4 A4 B4 C5") + " | " + eighths("C4 D4 E4 F4 G4 A4 Bb4 C5"),
                        time = FOUR,
                    ),
                    tryIt = TryIt(
                        Txt("Từ Mixolydian xuống Dorian, nốt nào hạ?", "From Mixolydian down to Dorian, which note is lowered?"),
                        options = listOf(Txt("Bậc 3", "The 3rd"), Txt("Bậc 6", "The 6th"), Txt("Bậc 2", "The 2nd")),
                        answer = "0",
                        explain = Txt(
                            "Dorian = Mixolydian với bậc 3 hạ: E thành E♭ trên C.",
                            "Dorian = Mixolydian with the 3rd lowered: E becomes E♭ on C.",
                        ),
                    ),
                ),
                Step(
                    Txt("Nốt đặc trưng.", "The characteristic note."),
                    Txt(
                        "Mỗi mode có một nốt làm nó khác mode gần nhất cùng loại (trưởng hay thứ): Mixolydian ♭7, Dorian 6 (không giáng), Lydian ♯4, Phrygian ♭2.",
                        "Each mode has one note that sets it apart from the nearest mode of the same kind (major or minor): Mixolydian ♭7, Dorian 6 (not flat), Lydian ♯4, Phrygian ♭2.",
                    ),
                    figure = Figure.Keys(
                        marked = listOf("C4", "D4", "Eb4", "F4", "G4", "A4", "Bb4"),
                        labels = mapOf("A4" to "6"),
                    ),
                    listen = listOf(
                        Listen(Txt("C Dorian", "C Dorian"), melody = overBass("C3", "C4 D4 Eb4 F4 G4 A4 Bb4 C5")),
                        Listen(Txt("C Aeolian", "C Aeolian"), melody = overBass("C3", "C4 D4 Eb4 F4 G4 Ab4 Bb4 C5")),
                    ),
                ),
                Step(
                    Txt("Locrian.", "Locrian."),
                    Txt(
                        "Locrian có bậc 5 giáng; hợp âm nhà là m7♭5. Hiếm khi làm nhà, ứng dụng để sau.",
                        "Locrian has a flat 5th; its home chord is m7♭5. It is rarely used as home; its uses come later.",
                    ),
                    figure = Figure.Staff(eighths("C4 Db4 Eb4 F4 Gb4 Ab4 Bb4 C5"), time = FOUR),
                    listen = listOf(
                        Listen(Txt("C Locrian", "C Locrian"), melody = overBass("C3", "C4 Db4 Eb4 F4 Gb4 Ab4 Bb4 C5")),
                        Listen(Txt("Hợp âm Cm7♭5", "The Cm7♭5 chord"), chords = "Cm7b5"),
                    ),
                ),
            ),
            practice = listOf("NAME_MODE"),
            needs = listOf("6.1"),
            links = listOf("6.3", "6.4", "6.5", "6.6"),
        ),

        Lesson(
            id = "6.3",
            title = Txt("Mixolydian", "Mixolydian"),
            canDo = Txt(
                "Nghe ♭7 và vòng I–♭VII, và biết Mixolydian là gam của hợp âm 7 át.",
                "Hear the ♭7 and the I–♭VII vamp, and know Mixolydian is the scale of the dominant 7th chord.",
            ),
            steps = listOf(
                Step(
                    Txt("Mixolydian = gam trưởng với bậc 7 hạ (♭7).", "Mixolydian = the major scale with the 7th lowered (♭7)."),
                    Txt(
                        "Trên G: G A B C D E F G, chỉ phím trắng, nhà G.",
                        "On G: G A B C D E F G, white keys only, home on G.",
                    ),
                    figure = Figure.Both(
                        Figure.Staff(eighths("G4 A4 B4 C5 D5 E5 F5 G5"), time = FOUR),
                        Figure.Keys(marked = listOf("G4", "A4", "B4", "C5", "D5", "E5", "F5", "G5"), labels = mapOf("G4" to "1", "F5" to "♭7"), low = "G4"),
                    ),
                    listen = listOf(Listen(Txt("G Mixolydian", "G Mixolydian"), melody = overBass("G2", "G3 A3 B3 C4 D4 E4 F4 G4"))),
                ),
                Step(
                    Txt("Nốt ♭7 cho hợp âm ♭VII trưởng.", "The ♭7 gives a major ♭VII chord."),
                    Txt(
                        "Vamp I–♭VII (G – F) là âm thanh của rock và blues-rock.",
                        "The I–♭VII vamp (G – F) is the sound of rock and blues-rock.",
                    ),
                    listen = listOf(Listen(Txt("Vamp G – F", "Vamp G – F"), chords = "G | F | G | F")),
                ),
                Step(
                    Txt("Gam của hợp âm 7 át.", "The scale of the dominant 7th."),
                    Txt(
                        "G7 = G B D F: cả bốn nốt nằm trong G Mixolydian. Vì thế Mixolydian là gam của hợp âm 7 át.",
                        "G7 = G B D F: all four notes are in G Mixolydian. That is why Mixolydian is the scale of the dominant 7th chord.",
                    ),
                    figure = Figure.Keys(marked = listOf("G4", "B4", "D5", "F5"), labels = mapOf("G4" to "1", "B4" to "3", "D5" to "5", "F5" to "♭7"), low = "G4"),
                    listen = listOf(Listen(Txt("G7", "G7"), chords = "G7")),
                ),
            ),
            practice = listOf("MODE_NEW_MIXOLYDIAN"),
            needs = listOf("6.2"),
            links = listOf("7.3"),
        ),

        Lesson(
            id = "6.4",
            title = Txt("Dorian", "Dorian"),
            canDo = Txt(
                "Nghe bậc 6 không giáng trong một nhà thứ, và vòng i–IV.",
                "Hear the unflattened 6th in a minor home, and the i–IV vamp.",
            ),
            steps = listOf(
                Step(
                    Txt("Dorian = gam thứ với bậc 6 không giáng.", "Dorian = the minor scale with the 6th not flattened."),
                    Txt("Trên D: D E F G A B C D.", "On D: D E F G A B C D."),
                    figure = Figure.Both(
                        Figure.Staff(eighths("D4 E4 F4 G4 A4 B4 C5 D5"), time = FOUR),
                        Figure.Keys(marked = listOf("D4", "E4", "F4", "G4", "A4", "B4", "C5", "D5"), labels = mapOf("D4" to "1", "B4" to "6"), low = "D4"),
                    ),
                    listen = listOf(Listen(Txt("D Dorian", "D Dorian"), melody = overBass("D3", "D4 E4 F4 G4 A4 B4 C5 D5"))),
                ),
                Step(
                    Txt("Bậc 6 (B) làm hợp âm IV thành trưởng.", "The 6th (B) makes the IV chord major."),
                    Txt(
                        "Vamp i–IV (Dm7 – G7) nghe thứ nhưng bớt buồn hơn Aeolian. Hay gặp trong soul, funk, R&B.",
                        "The i–IV vamp (Dm7 – G7) sounds minor but less sad than Aeolian. Common in soul, funk and R&B.",
                    ),
                    listen = listOf(Listen(Txt("Vamp Dm7 – G7", "Vamp Dm7 – G7"), chords = "Dm7 | G7 | Dm7 | G7")),
                ),
                Step(
                    Txt("Gam của ii7.", "The scale of ii7."),
                    Txt(
                        "Dorian là gam của ii7 trong giọng trưởng: Dm7 trong Đô trưởng.",
                        "Dorian is the scale of ii7 in a major key: Dm7 in C major.",
                    ),
                    figure = Figure.Keys(marked = listOf("D4", "F4", "A4", "C5"), labels = mapOf("D4" to "1", "F4" to "♭3", "A4" to "5", "C5" to "♭7"), low = "D4"),
                    listen = listOf(Listen(Txt("Dm7", "Dm7"), chords = "Dm7")),
                ),
            ),
            practice = listOf("MODE_NEW_DORIAN"),
            needs = listOf("6.3"),
            links = listOf("7.5"),
        ),

        Lesson(
            id = "6.5",
            title = Txt("Lydian", "Lydian"),
            canDo = Txt("Nghe ♯4 và vòng I–II.", "Hear the ♯4 and the I–II vamp."),
            steps = listOf(
                Step(
                    Txt("Lydian = gam trưởng với bậc 4 nâng (♯4).", "Lydian = the major scale with the 4th raised (♯4)."),
                    Txt("Trên F: F G A B C D E F.", "On F: F G A B C D E F."),
                    figure = Figure.Both(
                        Figure.Staff(eighths("F4 G4 A4 B4 C5 D5 E5 F5"), time = FOUR),
                        Figure.Keys(marked = listOf("F4", "G4", "A4", "B4", "C5", "D5", "E5", "F5"), labels = mapOf("F4" to "1", "B4" to "♯4"), low = "F4"),
                    ),
                    listen = listOf(Listen(Txt("F Lydian", "F Lydian"), melody = overBass("F2", "F3 G3 A3 B3 C4 D4 E4 F4"))),
                ),
                Step(
                    Txt("♯4 (B) làm hợp âm II thành trưởng.", "The ♯4 (B) makes the II chord major."),
                    Txt(
                        "Vamp I–II (Fmaj7 – G/F) nghe lơ lửng, hay dùng trong nhạc phim.",
                        "The I–II vamp (Fmaj7 – G/F) sounds floating; it is common in film music.",
                    ),
                    listen = listOf(Listen(Txt("Vamp Fmaj7 – G/F", "Vamp Fmaj7 – G/F"), chords = "Fmaj7 | G/F | Fmaj7 | G/F")),
                ),
                Step(
                    Txt("Gam của IVmaj7.", "The scale of IVmaj7."),
                    Txt(
                        "Lydian là gam của IVmaj7: Fmaj7 trong Đô trưởng.",
                        "Lydian is the scale of IVmaj7: Fmaj7 in C major.",
                    ),
                    figure = Figure.Keys(marked = listOf("F4", "A4", "C5", "E5"), labels = mapOf("F4" to "1", "A4" to "3", "C5" to "5", "E5" to "7"), low = "F4"),
                    listen = listOf(Listen(Txt("Fmaj7", "Fmaj7"), chords = "Fmaj7")),
                ),
            ),
            practice = listOf("MODE_NEW_LYDIAN"),
            needs = listOf("6.4"),
            links = listOf("7.4"),
        ),

        Lesson(
            id = "6.6",
            title = Txt("Phrygian", "Phrygian"),
            canDo = Txt("Nghe ♭2 ngay trên nốt nhà, và vòng i–♭II.", "Hear the ♭2 right above the home note, and the i–♭II vamp."),
            steps = listOf(
                Step(
                    Txt("Phrygian = gam thứ với bậc 2 hạ (♭2).", "Phrygian = the minor scale with the 2nd lowered (♭2)."),
                    Txt("Trên E: E F G A B C D E.", "On E: E F G A B C D E."),
                    figure = Figure.Both(
                        Figure.Staff(eighths("E4 F4 G4 A4 B4 C5 D5 E5"), time = FOUR),
                        Figure.Keys(marked = listOf("E4", "F4", "G4", "A4", "B4", "C5", "D5", "E5"), labels = mapOf("E4" to "1", "F4" to "♭2"), low = "E4"),
                    ),
                    listen = listOf(Listen(Txt("E Phrygian", "E Phrygian"), melody = overBass("E3", "E4 F4 G4 A4 B4 C5 D5 E5"))),
                ),
                Step(
                    Txt("♭2 nằm sát trên nốt nhà.", "The ♭2 sits right above the home note."),
                    Txt(
                        "Vamp i–♭II (Em – F/E) là âm thanh của flamenco và metal.",
                        "The i–♭II vamp (Em – F/E) is the sound of flamenco and metal.",
                    ),
                    listen = listOf(Listen(Txt("Vamp Em – F/E", "Vamp Em – F/E"), chords = "Em | F/E | Em | F/E")),
                ),
                Step(
                    Txt("Cùng nốt, nhìn từ V.", "The same note, seen from V."),
                    Txt(
                        "♭9 trên hợp âm 7 át cũng là nốt này nhìn từ V (Bài 7.6): trên E7, ♭9 là F.",
                        "The ♭9 on a dominant 7th chord is this same note seen from V (lesson 7.6): on E7, the ♭9 is F.",
                    ),
                    figure = Figure.Keys(marked = listOf("E4", "F4"), labels = mapOf("E4" to "1", "F4" to "♭9"), low = "E4"),
                    listen = listOf(Listen(Txt("E7(♭9)", "E7(♭9)"), melody = "E2+D3+G#4+B4+F5:w")),
                ),
            ),
            practice = listOf("MODE_NEW_PHRYGIAN"),
            needs = listOf("6.5"),
            links = listOf("5.7", "7.6"),
        ),

        Lesson(
            id = "6.7",
            title = Txt("Mode cho hợp âm", "Which mode over which chord"),
            canDo = Txt(
                "Chọn mode cho Imaj7, ii7, IVmaj7, V7 trong một giọng trưởng.",
                "Choose the mode for Imaj7, ii7, IVmaj7 and V7 in a major key.",
            ),
            steps = listOf(
                Step(
                    Txt("Mỗi hợp âm mượn mode bắt đầu từ bậc của nó.", "Each chord borrows the mode that starts on its degree."),
                    Txt(
                        "Trong Đô trưởng: Cmaj7 (I) → C Ionian, Dm7 (ii) → D Dorian, Fmaj7 (IV) → F Lydian, G7 (V) → G Mixolydian.",
                        "In C major: Cmaj7 (I) → C Ionian, Dm7 (ii) → D Dorian, Fmaj7 (IV) → F Lydian, G7 (V) → G Mixolydian.",
                    ),
                    figure = Figure.Keys(
                        marked = listOf("D4", "E4", "F4", "G4", "A4", "B4", "C5", "D5"),
                        labels = mapOf("D4" to "Dm7", "F4" to "3", "A4" to "5", "C5" to "7"),
                        low = "D4",
                    ),
                    listen = listOf(Listen(Txt("Dm7 – G7 – Cmaj7 – Fmaj7", "Dm7 – G7 – Cmaj7 – Fmaj7"), chords = "Dm7 | G7 | Cmaj7 | Fmaj7")),
                    tryIt = TryIt(
                        Txt("Trong Đô trưởng, Fmaj7 dùng mode nào?", "In C major, which mode goes over Fmaj7?"),
                        options = listOf("Ionian", "Dorian", "Lydian", "Mixolydian").map { Txt(it, it) },
                        answer = "2",
                        explain = Txt(
                            "Fmaj7 là IV; mode bắt đầu từ F trên phím trắng là F Lydian.",
                            "Fmaj7 is IV; the mode starting on F with white keys is F Lydian.",
                        ),
                    ),
                ),
                Step(
                    Txt("Không đổi nốt, đổi nhà.", "Same notes, a new home."),
                    Txt(
                        "Cả bốn mode dùng chung các phím trắng; bạn chỉ đổi nốt nhà theo hợp âm.",
                        "All four modes share the white keys; you only move the home note with the chord.",
                    ),
                    figure = Figure.Keys(
                        marked = listOf("G4", "A4", "B4", "C5", "D5", "E5", "F5", "G5"),
                        labels = mapOf("G4" to "G7", "B4" to "3", "D5" to "5", "F5" to "7"),
                        low = "G4",
                    ),
                ),
                Step(
                    Txt("Tension sinh ra ở đây.", "This is where tensions come from."),
                    Txt(
                        "11 trên m7 đến từ Dorian, 13 trên 7 át từ Mixolydian, ♯11 trên maj7 từ Lydian. Trên Imaj7 (Ionian), bậc 4 (11) va với nốt 3 nên thường tránh: dùng ♯11, hoặc không thêm.",
                        "The 11 on m7 comes from Dorian, the 13 on a dominant 7th from Mixolydian, the ♯11 on maj7 from Lydian. On Imaj7 (Ionian), the 4th (11) clashes with the 3rd, so it is usually avoided: use ♯11, or add nothing.",
                    ),
                    figure = Figure.Keys(
                        marked = listOf("F4", "G4", "A4", "B4", "C5", "D5", "E5", "F5"),
                        labels = mapOf("F4" to "Fmaj7", "B4" to "♯11"),
                        low = "F4",
                    ),
                ),
            ),
            practice = listOf("MODE_FOR_CHORD"),
            needs = listOf("6.6", "5.6"),
            links = listOf("7.2"),
        ),
    )
}
