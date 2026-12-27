package dev.natto.core.lessons

import dev.natto.core.*

/**
 * Part 7 of the theory base (docs/design/v2/CURRICULUM.md): tensions and the ear.
 * Every chord is written as `Tensions.voicing` plays it (LH root + 7th, RH 3rd, 5th, tension on top;
 * 13/♭13 drop the 5th), so the lesson sounds like its chapter.
 */
object P7 {
    val PART = Part(
        7,
        Txt("Tension & tai nghe", "Tensions and the ear"),
        Txt(
            "Nghe và gọi tên tension trên hợp âm 7: trước là nhóm (êm hay kéo), sau là tên.",
            "Hear and name tensions on 7th chords: first the category (smooth or pulling), then the name.",
        ),
        Band.EAR,
        startNote = Txt("Có thể bắt đầu sau Phần 3", "Can start after Part 3"),
    )

    // Voicings as Tensions.voicing() plays them.
    private const val CMAJ7 = "C2+B2+E4+G4:w"
    private const val DM7 = "D2+C3+F4+A4:w"
    private const val G7 = "G2+F3+B4+D5:w"

    val LESSONS: List<Lesson> = listOf(
        Lesson(
            id = "7.1",
            title = Txt("Nghe ba loại hợp âm 7", "Hearing 7th chords"),
            canDo = Txt(
                "Nghe và gọi tên maj7 / 7 / m7, ở bất kỳ thế đảo nào.",
                "Hear and name maj7 / 7 / m7, in any inversion.",
            ),
            steps = listOf(
                Step(
                    Txt("Ôn ba loại.", "The three kinds again."),
                    Txt(
                        "maj7 (C E G B), 7 (C E G B♭), m7 (C E♭ G B♭). Nghe: maj7 êm, 7 muốn đi tiếp, m7 dịu.",
                        "maj7 (C E G B), 7 (C E G B♭), m7 (C E♭ G B♭). Listen: maj7 is smooth, 7 wants to move on, m7 is soft.",
                    ),
                    figure = Figure.Staff("C4+E4+G4+B4:h C4+E4+G4+Bb4:h C4+Eb4+G4+Bb4:h"),
                    listen = listOf(
                        Listen(Txt("Cmaj7: gốc, đảo 1", "Cmaj7: root, 1st inversion"), melody = "C4+E4+G4+B4:h E4+G4+B4+C5:h"),
                        Listen(Txt("C7: gốc, đảo 1", "C7: root, 1st inversion"), melody = "C4+E4+G4+Bb4:h E4+G4+Bb4+C5:h"),
                        Listen(Txt("Cm7: gốc, đảo 1", "Cm7: root, 1st inversion"), melody = "C4+Eb4+G4+Bb4:h Eb4+G4+Bb4+C5:h"),
                    ),
                ),
                Step(
                    Txt("Đảo không đổi tên.", "Inverting doesn't change the name."),
                    Txt(
                        "Chương này chơi cả bốn thế đảo (Bài 3.6): tai phải nhận ra loại hợp âm, không phải nốt bass.",
                        "This chapter plays all four inversions (lesson 3.6): your ear has to recognise the kind of chord, not the bass note.",
                    ),
                    figure = Figure.Staff("C4+E4+G4+Bb4:q E4+G4+Bb4+C5:q G4+Bb4+C5+E5:q Bb3+C4+E4+G4:q"),
                    listen = listOf(
                        Listen(Txt("C7 ở bốn thế đảo", "C7 in four inversions"), melody = "C4+E4+G4+Bb4:h E4+G4+Bb4+C5:h G4+Bb4+C5+E5:h Bb3+C4+E4+G4:h"),
                    ),
                ),
                Step(
                    Txt("ii–V–I trong một màn.", "The ii–V–I in one screen."),
                    Txt(
                        "Dm7 → G7 → Cmaj7: rời nhà → muốn về → về nhà. Mọi chương tension sau đặt tension lên hợp âm 7 át ở giữa và nghe nó đi về. Chi tiết ở Bài 5.6, không bắt buộc trước.",
                        "Dm7 → G7 → Cmaj7: leaving home → wanting to return → home. Every later tension chapter puts the tension on the dominant 7th in the middle and listens to it resolve. Details in lesson 5.6, not required first.",
                    ),
                    listen = listOf(Listen(Txt("ii–V–I trong Đô trưởng", "ii–V–I in C major"), melody = "$DM7 $G7 $CMAJ7")),
                ),
            ),
            practice = listOf("EAR_SEVENTHS"),
            needs = listOf("3.4", "3.6"),
            links = listOf("5.6"),
        ),

        Lesson(
            id = "7.2",
            title = Txt("Tension là gì: 9", "What a tension is: the 9"),
            canDo = Txt("Nghe một hợp âm 7 có hay không có 9.", "Hear whether a 7th chord has a 9 or not."),
            steps = listOf(
                Step(
                    Txt("Tension là nốt của gam thêm lên trên hợp âm 7.", "A tension is a scale note added on top of a 7th chord."),
                    Txt(
                        "Cao hơn một quãng tám: 9 = bậc 2, 11 = bậc 4, 13 = bậc 6. Hợp âm giữ tên và việc của nó; tension chỉ thêm một lớp.",
                        "An octave higher: 9 = the 2nd, 11 = the 4th, 13 = the 6th. The chord keeps its name and its job; the tension only adds a layer.",
                    ),
                    figure = Figure.Staff("C4+E4+G4+B4+D5:w"),
                ),
                Step(
                    Txt("Lúc đầu, tension nằm trên cùng.", "At first, the tension is on top."),
                    Txt(
                        "Vì tai nghe nốt trên cùng rõ nhất. Sau đó nó sẽ nằm lẫn bên trong.",
                        "Because the ear hears the top note most clearly. Later it will sit hidden inside.",
                    ),
                ),
                Step(
                    Txt("9 là tension êm nhất.", "The 9 is the smoothest tension."),
                    Txt("Cmaj7 thêm D: không cần đi đâu.", "Cmaj7 plus D: it doesn't need to go anywhere."),
                    listen = listOf(
                        Listen(Txt("A: Cmaj7", "A: Cmaj7"), melody = CMAJ7),
                        Listen(Txt("B: Cmaj7(9)", "B: Cmaj7(9)"), melody = "C2+B2+E4+G4+D5:w"),
                    ),
                ),
            ),
            practice = listOf("EAR_NINTH"),
            needs = listOf("7.1"),
            links = listOf("6.7"),
        ),

        Lesson(
            id = "7.3",
            title = Txt("13 trên hợp âm 7 át", "The 13"),
            canDo = Txt("Nghe một hợp âm 7 át có hay không có 13.", "Hear whether a dominant 7th chord has a 13 or not."),
            steps = listOf(
                Step(
                    Txt("13 = bậc 6, cao một quãng tám.", "13 = the 6th, an octave up."),
                    Txt(
                        "Trên G7 là E: G7(13) bỏ nốt 5 để 13 nghe rõ.",
                        "On G7 it is E: G7(13) leaves out the 5th so the 13 is heard clearly.",
                    ),
                    figure = Figure.Staff("G3+F4+B4+E5:w"),
                    listen = listOf(
                        Listen(Txt("A: G7", "A: G7"), melody = G7),
                        Listen(Txt("B: G7(13)", "B: G7(13)"), melody = "G2+F3+B4+E5:w"),
                    ),
                ),
                Step(
                    Txt("13 đến từ Mixolydian.", "The 13 comes from Mixolydian."),
                    Txt("G Mixolydian có E (Bài 6.3).", "G Mixolydian contains E (lesson 6.3)."),
                    figure = Figure.Keys(
                        marked = listOf("G4", "A4", "B4", "C5", "D5", "E5", "F5", "G5"),
                        labels = mapOf("G4" to "1", "E5" to "13"),
                        low = "G4",
                    ),
                ),
                Step(
                    Txt("Trong ii–V–I, 13 đứng yên.", "In a ii–V–I, the 13 stays put."),
                    Txt(
                        "13 (E) đứng yên và thành nốt 3 của Cmaj7: êm.",
                        "The 13 (E) stays where it is and becomes the 3rd of Cmaj7: smooth.",
                    ),
                    listen = listOf(Listen(Txt("Dm7 – G7(13) – Cmaj7", "Dm7 – G7(13) – Cmaj7"), melody = "$DM7 G2+F3+B4+E5:w C2+B2+G4+E5:w")),
                ),
            ),
            practice = listOf("EAR_THIRTEENTH"),
            needs = listOf("7.2"),
            links = listOf("6.3"),
        ),

        Lesson(
            id = "7.4",
            title = Txt("♯11", "The ♯11 (Lydian)"),
            canDo = Txt("Nghe một hợp âm maj7 có hay không có ♯11.", "Hear whether a maj7 chord has a ♯11 or not."),
            steps = listOf(
                Step(
                    Txt("Vì sao không phải 11.", "Why not the 11."),
                    Txt(
                        "Trên hợp âm trưởng, 11 thường (F trên Cmaj7) đứng ngay trên nốt 3 (E) nửa cung và va với nó. Người ta nâng nó lên: ♯11.",
                        "On a major chord, the plain 11 (F on Cmaj7) sits a half step right above the 3rd (E) and clashes with it. So it is raised: ♯11.",
                    ),
                    figure = Figure.Keys(marked = listOf("E4", "F4", "F#4"), labels = mapOf("E4" to "3", "F4" to "11", "F#4" to "♯11")),
                    listen = listOf(
                        Listen(Txt("Cmaj7 thêm 11 (va)", "Cmaj7 with 11 (clash)"), melody = "C2+B2+E4+G4+F5:w"),
                        Listen(Txt("Cmaj7 thêm ♯11", "Cmaj7 with ♯11"), melody = "C2+B2+E4+G4+F#5:w"),
                    ),
                ),
                Step(
                    Txt("♯11 là nốt đặc trưng của Lydian.", "The ♯11 is Lydian's characteristic note."),
                    Txt("Bài 6.5. Fmaj7♯11: ♯11 = B.", "Lesson 6.5. Fmaj7♯11: the ♯11 is B."),
                    figure = Figure.Keys(
                        marked = listOf("F4", "G4", "A4", "B4", "C5", "D5", "E5", "F5"),
                        labels = mapOf("F4" to "1", "B4" to "♯11"),
                        low = "F4",
                    ),
                ),
                Step(
                    Txt("Nghe: lơ lửng.", "Listen: floating."),
                    Txt("Không muốn đi đâu.", "It doesn't want to go anywhere."),
                    listen = listOf(
                        Listen(Txt("A: Fmaj7", "A: Fmaj7"), melody = "F2+E3+A4+C5:w"),
                        Listen(Txt("B: Fmaj7♯11", "B: Fmaj7♯11"), melody = "F2+E3+A4+C5+B5:w"),
                    ),
                ),
            ),
            practice = listOf("EAR_SHARP_ELEVEN"),
            needs = listOf("7.3"),
            links = listOf("6.5"),
        ),

        Lesson(
            id = "7.5",
            title = Txt("11 trên m7", "The 11 on a minor 7th"),
            canDo = Txt("Nghe một hợp âm m7 có hay không có 11.", "Hear whether an m7 chord has an 11 or not."),
            steps = listOf(
                Step(
                    Txt("Trên hợp âm thứ, 11 không va.", "On a minor chord, the 11 doesn't clash."),
                    Txt(
                        "Nốt 3 là ♭3, cách 11 một cung. Dm7 thêm G = Dm7(11).",
                        "The 3rd is a ♭3, a whole step from the 11. Dm7 plus G = Dm7(11).",
                    ),
                    figure = Figure.Keys(marked = listOf("D4", "F4", "G4", "A4"), labels = mapOf("F4" to "♭3", "G4" to "11"), low = "D4"),
                    listen = listOf(
                        Listen(Txt("A: Dm7", "A: Dm7"), melody = DM7),
                        Listen(Txt("B: Dm7(11)", "B: Dm7(11)"), melody = "D2+C3+F4+A4+G5:w"),
                    ),
                ),
                Step(
                    Txt("11 trên m7 đến từ Dorian.", "The 11 on m7 comes from Dorian."),
                    Txt("Bài 6.4: D Dorian có G.", "Lesson 6.4: D Dorian contains G."),
                ),
                Step(
                    Txt("Âm thanh \"mở\".", "An \"open\" sound."),
                    Txt("Của nhiều vamp soul/funk.", "The sound of many soul and funk vamps."),
                    listen = listOf(Listen(Txt("Vamp Dm7(11) – G7(13)", "Vamp Dm7(11) – G7(13)"), melody = "D2+C3+F4+A4+G5:w G2+F3+B4+E5:w D2+C3+F4+A4+G5:w G2+F3+B4+E5:w")),
                ),
            ),
            practice = listOf("EAR_ELEVEN"),
            needs = listOf("7.4"),
            links = listOf("6.4"),
        ),

        Lesson(
            id = "7.6",
            title = Txt("Tension kéo", "Pulling tensions"),
            canDo = Txt(
                "Nghe tension trên hợp âm 7 át và nói: êm hay kéo.",
                "Hear a tension on a dominant 7th chord and say: smooth or pulling.",
            ),
            steps = listOf(
                Step(
                    Txt("Hai nhóm.", "Two groups."),
                    Txt(
                        "Êm: 9, 13 (nốt của gam, không cần đi đâu). Kéo: ♭9, ♯9, ♭13 (nốt ngoài gam, đứng cách một nốt của hợp âm sau nửa cung).",
                        "Smooth: 9, 13 (scale notes, no need to go anywhere). Pulling: ♭9, ♯9, ♭13 (notes outside the scale, a half step from a note of the next chord).",
                    ),
                    tryIt = TryIt(
                        Txt("♭13 trên G7 là êm hay kéo?", "Is the ♭13 on G7 smooth or pulling?"),
                        options = listOf(Txt("Êm", "Smooth"), Txt("Kéo", "Pulling")),
                        answer = "1",
                        explain = Txt(
                            "♭13 (E♭) nằm ngoài gam Đô trưởng và cách E của Cmaj7 nửa cung.",
                            "The ♭13 (E♭) is outside C major and a half step from the E of Cmaj7.",
                        ),
                    ),
                ),
                Step(
                    Txt("Chỉ trên 7 át.", "Only on the dominant 7th."),
                    Txt(
                        "Tension kéo hay gặp trên V7 ngay trước khi về I: chúng làm V muốn về hơn nữa.",
                        "Pulling tensions usually appear on V7 right before it resolves to I: they make V want to resolve even more.",
                    ),
                ),
                Step(
                    Txt("Nghe nốt trên cùng.", "Listen to the top note."),
                    Txt(
                        "Tension êm đi một cung hoặc đứng yên; tension kéo trượt nửa cung vào hợp âm sau. G7(9): A → G. G7(♭9): A♭ → G.",
                        "A smooth tension moves a whole step or stays put; a pulling tension slides a half step into the next chord. G7(9): A → G. G7(♭9): A♭ → G.",
                    ),
                    figure = Figure.Staff("A5:h G5:h Ab5:h G5:h"),
                    listen = listOf(
                        Listen(Txt("Dm7 – G7(9) – Cmaj7", "Dm7 – G7(9) – Cmaj7"), melody = "$DM7 G2+F3+B4+D5+A5:w C2+B2+E4+G4+G5:w"),
                        Listen(Txt("Dm7 – G7(♭9) – Cmaj7", "Dm7 – G7(♭9) – Cmaj7"), melody = "$DM7 G2+F3+B4+D5+Ab5:w C2+B2+E4+G4+G5:w"),
                    ),
                ),
                Step(
                    Txt("Về trưởng hay thứ đều được.", "Major or minor, both work."),
                    Txt(
                        "♭9 và ♭13 cũng là nốt của giọng thứ (Bài 5.7), nên chúng về i rất tự nhiên; ứng dụng cho chúng về Imaj7.",
                        "♭9 and ♭13 are also notes of the minor key (lesson 5.7), so they resolve to i very naturally; the app resolves them to Imaj7.",
                    ),
                    listen = listOf(
                        Listen(Txt("G7(♭9) – Cm7", "G7(♭9) – Cm7"), melody = "G2+F3+B4+D5+Ab5:w C2+Bb2+Eb4+G4+G5:w"),
                        Listen(Txt("G7(♭9) – Cmaj7", "G7(♭9) – Cmaj7"), melody = "G2+F3+B4+D5+Ab5:w C2+B2+E4+G4+G5:w"),
                    ),
                ),
            ),
            practice = listOf("EAR_SMOOTH_PULL"),
            needs = listOf("7.5", "5.3", "5.6"),
            links = listOf("5.7", "6.6"),
        ),

        Lesson(
            id = "7.7",
            title = Txt("Gọi tên tension trong ii–V–I", "Naming tensions in a ii–V–I"),
            canDo = Txt("Gọi tên 9 / 13 / ♭9 / ♯9 / ♭13 trên hợp âm V.", "Name 9 / 13 / ♭9 / ♯9 / ♭13 on the V chord."),
            steps = listOf(
                Step(
                    Txt("Bước 1: êm hay kéo.", "Step 1: smooth or pulling."),
                    Txt(
                        "Như Bài 7.6. Ví dụ ở giọng Fa trưởng: Gm7 – C7(x) – Fmaj7.",
                        "As in lesson 7.6. The examples are in F major: Gm7 – C7(x) – Fmaj7.",
                    ),
                    listen = listOf(Listen(Txt("Gm7 – C7 – Fmaj7", "Gm7 – C7 – Fmaj7"), melody = "G2+F3+Bb4+D5:w C2+Bb2+E4+G4:w F2+E3+A4+C5:w")),
                ),
                Step(
                    Txt("Nếu êm:", "If smooth:"),
                    Txt(
                        "13 đứng yên và thành nốt 3 của I. 9 xuống một cung, về nốt 5 của I. Trên C7: 13 A → A, 9 D → C.",
                        "The 13 stays put and becomes the 3rd of I. The 9 steps down a whole step to the 5th of I. On C7: 13 A → A, 9 D → C.",
                    ),
                    listen = listOf(
                        Listen(Txt("C7(9) → Fmaj7", "C7(9) → Fmaj7"), melody = "G2+F3+Bb4+D5:w C2+Bb2+E4+G4+D5:w F2+E3+A4+C5:w"),
                        Listen(Txt("C7(13) → Fmaj7", "C7(13) → Fmaj7"), melody = "G2+F3+Bb4+D5:w C2+Bb2+E4+A4:w F2+E3+C4+A4:w"),
                    ),
                ),
                Step(
                    Txt("Nếu kéo, nghe nó rơi vào đâu trong I.", "If pulling, hear where it lands in I."),
                    Txt(
                        "♭9 rơi vào nốt 5 (nghe yên, về nhà). ♯9 rơi vào nốt 6 (13 của I). ♭13 rơi vào nốt 9 của I (nghe vẫn còn mở). Trên C7: ♭9 D♭ → C, ♯9 D♯ → D, ♭13 A♭ → G.",
                        "♭9 lands on the 5th (settled, home). ♯9 lands on the 6th (the 13 of I). ♭13 lands on the 9 of I (still sounds open). On C7: ♭9 D♭ → C, ♯9 D♯ → D, ♭13 A♭ → G.",
                    ),
                    figure = Figure.Keys(
                        marked = listOf("F4", "A4", "C5", "E5"),
                        labels = mapOf("C5" to "♭9→5", "D5" to "♯9→6", "G4" to "♭13→9"),
                        low = "F4",
                    ),
                    listen = listOf(
                        Listen(Txt("C7(♭9) → Fmaj7", "C7(♭9) → Fmaj7"), melody = "G2+F3+Bb4+D5:w C2+Bb2+E4+G4+Db5:w F2+E3+A4+C5:w"),
                        Listen(Txt("C7(♯9) → Fmaj7(13)", "C7(♯9) → Fmaj7(13)"), melody = "G2+F3+Bb4+D5:w C2+Bb2+E4+G4+D#5:w F2+E3+A4+C5+D5:w"),
                        Listen(Txt("C7(♭13) → Fmaj7(9)", "C7(♭13) → Fmaj7(9)"), melody = "G2+F3+Bb4+D5:w C2+Bb2+E4+Ab4:w F2+E3+C4+E4+G4:w"),
                    ),
                ),
                Step(
                    Txt("Hai cặp hay lẫn.", "Two pairs that get mixed up."),
                    Txt(
                        "Có màn A/B riêng: ♭9 vs ♯9, rồi ♯9 vs ♭13. Nốt đến được tô đậm trên phím.",
                        "They get their own A/B steps: ♭9 vs ♯9, then ♯9 vs ♭13. The landing note is highlighted on the keys.",
                    ),
                    tryIt = TryIt(
                        Txt("Tension kéo rơi vào nốt 6 của I (13). Đó là tension nào?", "A pulling tension lands on the 6th of I (the 13). Which tension is it?"),
                        options = listOf(Txt("♭9", "♭9"), Txt("♯9", "♯9"), Txt("♭13", "♭13")),
                        answer = "1",
                        explain = Txt(
                            "♯9 (D♯ trên C7) trượt xuống nửa cung vào D, nốt 6 của Fmaj7.",
                            "The ♯9 (D♯ on C7) slides down a half step to D, the 6th of Fmaj7.",
                        ),
                    ),
                ),
            ),
            practice = listOf("EAR_NAME_DOMINANT"),
            needs = listOf("7.6"),
            links = listOf("5.5"),
        ),

        Lesson(
            id = "7.8",
            title = Txt("Tension trong ban nhạc", "Tensions inside a band"),
            canDo = Txt(
                "Nghe ra 9 / 11 / ♯11 / 13 và tension kéo khi có bass, trống, pad chơi cùng.",
                "Hear 9 / 11 / ♯11 / 13 and the pulling tensions with bass, drums and a pad playing along.",
            ),
            steps = listOf(
                Step(
                    Txt("Ai chơi gì.", "Who plays what."),
                    Txt(
                        "Bass giữ nốt gốc, nên piano (hoặc electric piano) bỏ nốt gốc và chơi 3, 7 và tension. Pad chỉ giữ 3 và 7, không bao giờ chơi tension. Trống giữ nhịp. Tension chỉ nằm ở tay piano.",
                        "The bass has the root, so the piano (or electric piano) leaves it out and plays the 3rd, 7th and tension. The pad only holds the 3rd and 7th, never the tension. The drums keep time. The tension lives only in the keys.",
                    ),
                    listen = listOf(Listen(Txt("C7 không gốc: E, B♭, D (9)", "C7 rootless: E, B♭, D (the 9)"), melody = "E4+Bb4+D5:w")),
                ),
                Step(
                    Txt("Ba kiểu nhạc.", "Three grooves."),
                    Txt(
                        "Swing: bass đi bộ từng phách, ride, piano đệm ngắn. Ballad: chậm, chổi, pad, hợp âm rải nhẹ. Straight: bass điện, hi-hat, đệm nhấn. Kiểu đổi theo từng câu, như nghe nhạc thật.",
                        "Swing: walking bass on every beat, ride, short comping. Ballad: slow, brushes, a pad, rolled chords. Straight: electric bass, hi-hat, pushed comping. The groove changes from question to question, as in real music.",
                    ),
                ),
                Step(
                    Txt("Nghe không ra thì tắt bớt.", "Can't hear it? Switch layers off."),
                    Txt(
                        "Tắt trống, rồi bass, rồi pad: còn lại hợp âm như các chương trước. Rồi bật lại từng lớp và nghe tension vẫn còn đó. Mục tiêu là nghe được khi tất cả cùng chơi.",
                        "Turn off the drums, then the bass, then the pad: what's left is the chord as in the earlier chapters. Then bring the layers back one by one and hear the tension still there. The goal is hearing it with everything playing.",
                    ),
                    tryIt = TryIt(
                        Txt("Trong ban nhạc, tension nằm ở đâu?", "In the band, where is the tension?"),
                        options = listOf(Txt("Bass", "Bass"), Txt("Pad", "Pad"), Txt("Piano / electric piano", "Piano / electric piano")),
                        answer = "2",
                        explain = Txt(
                            "Bass giữ gốc, pad giữ 3 và 7. Chỉ tay piano chơi tension.",
                            "The bass holds the root, the pad the 3rd and 7th. Only the keys play the tension.",
                        ),
                    ),
                ),
            ),
            practice = listOf("EAR_MIX_AB", "EAR_MIX_PULL", "EAR_MIX_NAME"),
            needs = listOf("7.7"),
        ),
    )
}
