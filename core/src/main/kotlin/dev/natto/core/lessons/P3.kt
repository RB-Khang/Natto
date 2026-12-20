package dev.natto.core.lessons

import dev.natto.core.*

/** Part 3 of the theory base (docs/design/v2/CURRICULUM.md): intervals and chords. */
object P3 {
    val PART = Part(
        3,
        Txt("Quãng & hợp âm", "Intervals and chords"),
        Txt(
            "Xây và nhận ra hợp âm ba, hợp âm 7 và thế đảo, trên phím và trên khuông.",
            "Build and recognise triads, 7th chords and inversions, on the keys and on the staff.",
        ),
        Band.HARMONY,
    )

    private val L31 = Lesson(
        id = "3.1",
        title = Txt("Quãng", "Intervals"),
        canDo = Txt(
            "Gọi tên quãng 3 thứ, 3 trưởng, 4 đúng, 5 đúng trên phím và trên khuông.",
            "Name minor 3rds, major 3rds, perfect 4ths and perfect 5ths on the keys and on the staff.",
        ),
        steps = listOf(
            Step(
                Txt("Quãng là khoảng cách giữa hai nốt.", "An interval is the distance between two notes."),
                Txt(
                    "Tên quãng = đếm chữ cái, tính cả hai đầu: C → E là C, D, E = 3 chữ → quãng 3. C → G = 5 chữ → quãng 5.",
                    "The interval's name = count the letters, both ends included: C → E is C, D, E = 3 letters → a 3rd. C → G = 5 letters → a 5th.",
                ),
                figure = Figure.Keys(marked = listOf("C4", "E4", "G4"), labels = mapOf("C4" to "1", "E4" to "3", "G4" to "5")),
            ),
            Step(
                Txt("Cùng là quãng 3, có hai cỡ.", "A 3rd comes in two sizes."),
                Txt(
                    "Đếm nửa cung, tính cả phím đen: C → E = 4 nửa cung = 3 trưởng. C → E♭ = 3 nửa cung = 3 thứ. Tên chữ cái giống nhau, số nửa cung khác nhau.",
                    "Count half steps, black keys included: C → E = 4 half steps = a major 3rd. C → E♭ = 3 half steps = a minor 3rd. Same letter names, a different number of half steps.",
                ),
                figure = Figure.Both(
                    Figure.Staff("C4+E4:h C4+Eb4:h | C4:q E4:q C4:q Eb4:q", time = TimeSig.FOUR_FOUR),
                    Figure.Keys(marked = listOf("C4", "E4", "Eb4"), labels = mapOf("E4" to "3", "Eb4" to "♭3")),
                ),
                listen = listOf(
                    Listen(Txt("3 trưởng: C4–E4", "Major 3rd: C4–E4"), melody = "C4+E4:h C4:q E4:q"),
                    Listen(Txt("3 thứ: C4–E♭4", "Minor 3rd: C4–E♭4"), melody = "C4+Eb4:h C4:q Eb4:q"),
                ),
                tryIt = TryIt(
                    Txt("E4 và G4: 3 thứ hay 3 trưởng?", "E4 and G4: minor 3rd or major 3rd?"),
                    options = listOf(Txt("3 thứ", "Minor 3rd"), Txt("3 trưởng", "Major 3rd")),
                    answer = "0",
                    figure = Figure.Keys(marked = listOf("E4", "G4")),
                    explain = Txt(
                        "E → F → F♯ → G là 3 nửa cung, nên là 3 thứ.",
                        "E → F → F♯ → G is 3 half steps, so it is a minor 3rd.",
                    ),
                ),
            ),
            Step(
                Txt("Quãng 4 và 5 \"đúng\".", "4ths and 5ths are \"perfect\"."),
                Txt(
                    "C → F = 5 nửa cung (4 đúng), C → G = 7 nửa cung (5 đúng). Quãng 5 nghe rỗng và vững: đó là khung của hầu hết hợp âm. Ở giữa, 6 nửa cung (như F → B) gọi là tritone, nghe căng; nó quay lại trong hợp âm giảm (3.2) và hợp âm 7 át (5.6).",
                    "C → F = 5 half steps (perfect 4th), C → G = 7 half steps (perfect 5th). A 5th sounds open and steady: it is the frame of most chords. In between, 6 half steps (like F → B) is called a tritone and sounds tense; it comes back in the diminished chord (3.2) and the dominant 7th chord (5.6).",
                ),
                listen = listOf(
                    Listen(Txt("5 đúng: D4–A4", "Perfect 5th: D4–A4"), melody = "D4+A4:h D4:q A4:q"),
                    Listen(Txt("Tritone: F4–B4", "Tritone: F4–B4"), melody = "F4+B4:h F4:q B4:q"),
                ),
            ),
            Step(
                Txt("Trên khuông.", "On the staff."),
                Txt(
                    "Dòng → dòng ngay trên (hay khe → khe) là quãng 3. Dòng → khe ngay trên là quãng 2. Bỏ qua thêm một dòng hay khe là quãng 4, rồi 5.",
                    "Line → the next line up (or space → space) is a 3rd. Line → the space just above is a 2nd. Skip one more line or space for a 4th, then a 5th.",
                ),
                figure = Figure.Staff("E4:q F4:q E4:q G4:q | E4:q A4:q E4:q B4:q", time = TimeSig.FOUR_FOUR),
            ),
        ),
        practice = listOf("INTERVALS", "INTERVALS_STAFF"),
        needs = listOf("1.7"),
        links = listOf("3.2", "4.1"),
    )

    private val L32 = Lesson(
        id = "3.2",
        title = Txt("Hợp âm ba", "Triads: major, minor, diminished"),
        canDo = Txt(
            "Xây hợp âm trưởng, thứ, giảm từ bất kỳ nốt gốc nào.",
            "Build major, minor and diminished chords from any root.",
        ),
        steps = listOf(
            Step(
                Txt("Hợp âm là quãng 3 chồng lên nhau.", "A chord is 3rds stacked on top of each other."),
                Txt(
                    "Lấy một nốt gốc, thêm một quãng 3, thêm một quãng 3 nữa: C – E – G. Ba nốt, gọi là hợp âm ba. Đánh số theo nốt gốc: 1, 3, 5.",
                    "Take a root, add a 3rd, add another 3rd: C – E – G. Three notes, called a triad. Number them from the root: 1, 3, 5.",
                ),
                figure = Figure.Keys(marked = listOf("C4", "E4", "G4"), labels = mapOf("C4" to "1", "E4" to "3", "G4" to "5")),
            ),
            Step(
                Txt("Thứ chỉ khác trưởng đúng một nốt: nốt 3.", "Minor differs from major in exactly one note: the 3."),
                Txt(
                    "Hợp âm trưởng = quãng 3 trưởng ở dưới (4 nửa cung), 3 thứ ở trên (3 nửa cung): C E G = C. Hợp âm thứ đổi chỗ hai quãng: 3 thứ ở dưới, 3 trưởng ở trên: C E♭ G = Cm. Trên phím: hạ nốt giữa nửa cung.",
                    "A major chord = a major 3rd below (4 half steps), a minor 3rd on top (3 half steps): C E G = C. A minor chord swaps the two: minor 3rd below, major 3rd on top: C E♭ G = Cm. On the keys: lower the middle note a half step.",
                ),
                figure = Figure.Both(
                    Figure.Staff("[C]C4+E4+G4:h [Cm]C4+Eb4+G4:h", time = TimeSig.FOUR_FOUR),
                    Figure.Keys(marked = listOf("C4", "Eb4", "G4"), labels = mapOf("Eb4" to "♭3")),
                ),
                listen = listOf(
                    Listen(Txt("C rồi Cm", "C then Cm"), chords = "C | Cm"),
                    Listen(Txt("A: A3 C♯4 E4", "A: A3 C♯4 E4"), melody = "A3+C#4+E4:w"),
                ),
                tryIt = TryIt(
                    Txt("Am có những nốt nào?", "Which notes are in Am?"),
                    options = listOf(Txt("A C E", "A C E"), Txt("A C♯ E", "A C♯ E")),
                    answer = "0",
                    explain = Txt(
                        "Thứ = gốc, +3, +4: A lên 3 nửa cung là C, lên tiếp 4 là E. A C♯ E là A trưởng.",
                        "Minor = root, +3, +4: 3 half steps above A is C, 4 more is E. A C♯ E is A major.",
                    ),
                ),
            ),
            Step(
                Txt("Giảm = hai quãng 3 thứ.", "Diminished = two minor 3rds."),
                Txt(
                    "B D F = Bdim. Từ nốt gốc lên nốt 5 chỉ có 6 nửa cung, tức tritone, nên hợp âm giảm nghe căng, không đứng yên được.",
                    "B D F = Bdim. From the root up to the 5 is only 6 half steps, a tritone, so the diminished chord sounds tense and can't stay put.",
                ),
                figure = Figure.Keys(marked = listOf("B4", "D5", "F5"), labels = mapOf("B4" to "1", "D5" to "3", "F5" to "♭5"), low = "A4"),
                listen = listOf(Listen(Txt("Bdim", "Bdim"), chords = "Bdim")),
            ),
            Step(
                Txt("Cách đếm nhanh.", "The quick count."),
                Txt(
                    "Trưởng = gốc, +4, +3. Thứ = gốc, +3, +4. A trưởng: A, +4 = C♯, +3 = E. Hợp âm trưởng có thể cần phím đen, tuỳ nốt gốc.",
                    "Major = root, +4, +3. Minor = root, +3, +4. A major: A, +4 = C♯, +3 = E. A major chord may need a black key, depending on the root.",
                ),
                figure = Figure.Keys(marked = listOf("A3", "C#4", "E4"), labels = mapOf("A3" to "1", "C#4" to "3", "E4" to "5"), low = "A3"),
            ),
        ),
        practice = listOf("QUALITIES", "FIND_TRIADS"),
        needs = listOf("3.1"),
        links = listOf("3.3", "5.1"),
    )

    private val L33 = Lesson(
        id = "3.3",
        title = Txt("Hợp âm trên khuông", "Chords on the staff"),
        canDo = Txt(
            "Nhìn một hợp âm ba ở thế gốc trên khuông và bấm đúng.",
            "See a root-position triad on the staff and play it right.",
        ),
        steps = listOf(
            Step(
                Txt("Người tuyết.", "The snowman."),
                Txt(
                    "Hợp âm ba ở thế gốc trên khuông là ba nốt chồng sát nhau, cùng nằm trên dòng (dòng – dòng – dòng) hoặc cùng trong khe.",
                    "A root-position triad on the staff is three notes stacked close together, all on lines (line – line – line) or all in spaces.",
                ),
                figure = Figure.Staff("[C]C4+E4+G4:q [F]F4+A4+C5:q [G]G4+B4+D5:h", time = TimeSig.FOUR_FOUR),
                listen = listOf(Listen(Txt("C, F, G", "C, F, G"), melody = "C4+E4+G4:q F4+A4+C5:q G4+B4+D5:h")),
            ),
            Step(
                Txt("Chỉ đọc nốt dưới cùng.", "Read only the bottom note."),
                Txt(
                    "Nốt dưới cùng là nốt gốc. Hai nốt trên chỉ là \"nhảy quãng 3, nhảy quãng 3\": bạn không cần đọc từng nốt.",
                    "The bottom note is the root. The two notes above are just \"skip a 3rd, skip a 3rd\": you don't need to read each one.",
                ),
                figure = Figure.Both(
                    Figure.Staff("F4+A4+C5:w", time = TimeSig.FOUR_FOUR),
                    Figure.Keys(marked = listOf("F4", "A4", "C5"), labels = mapOf("F4" to "1", "A4" to "3", "C5" to "5")),
                ),
                tryIt = TryIt(
                    Txt("Bấm nốt gốc của hợp âm này.", "Tap the root of this chord."),
                    answer = "G4",
                    figure = Figure.Staff("G4+B4+D5:w", time = TimeSig.FOUR_FOUR),
                    explain = Txt(
                        "Nốt dưới cùng, trên dòng 2, là G: đó là nốt gốc.",
                        "The bottom note, on line 2, is G: that is the root.",
                    ),
                ),
            ),
            Step(
                Txt("Ký hiệu hợp âm.", "Chord symbols."),
                Txt(
                    "Phía trên khuông thường có chữ như C, Am, G7: nói cùng một điều, cho người đệm. Trưởng không có chữ kèm (C), thứ thêm \"m\" (Am), giảm thêm \"dim\".",
                    "Above the staff there are often letters like C, Am, G7: they say the same thing, for the player who accompanies. Major has nothing added (C), minor adds \"m\" (Am), diminished adds \"dim\".",
                ),
                figure = Figure.Staff("[C]C4+E4+G4:q [Am]A4+C5+E5:q [Bdim]B4+D5+F5:h", time = TimeSig.FOUR_FOUR),
            ),
        ),
        practice = listOf("CHORD_READ"),
        needs = listOf("3.2", "1.6"),
        links = listOf("5.4"),
    )

    private val L34 = Lesson(
        id = "3.4",
        title = Txt("Hợp âm 7", "Seventh chords"),
        canDo = Txt(
            "Xây Cmaj7, C7, Cm7 và nói chúng khác nhau ở đâu.",
            "Build Cmaj7, C7 and Cm7 and say where they differ.",
        ),
        steps = listOf(
            Step(
                Txt("Thêm một quãng 3 nữa.", "Add one more 3rd."),
                Txt(
                    "Chồng thêm một quãng 3 lên hợp âm ba: nốt thứ tư cách nốt gốc một quãng 7. Hợp âm 7 có bốn nốt: 1, 3, 5, 7.",
                    "Stack one more 3rd on a triad: the fourth note is a 7th above the root. A 7th chord has four notes: 1, 3, 5, 7.",
                ),
                figure = Figure.Keys(marked = listOf("C4", "E4", "G4", "B4"), labels = mapOf("C4" to "1", "E4" to "3", "G4" to "5", "B4" to "7")),
            ),
            Step(
                Txt("Ba loại hay gặp nhất.", "The three most common kinds."),
                Txt(
                    "maj7 = hợp âm trưởng + 7 trưởng (11 nửa cung, ngay dưới nốt gốc cao): Cmaj7 = C E G B. 7 (gọi là 7 át) = hợp âm trưởng + 7 thứ (10 nửa cung): C7 = C E G B♭. m7 = hợp âm thứ + 7 thứ: Cm7 = C E♭ G B♭.",
                    "maj7 = a major chord + a major 7th (11 half steps, just below the high root): Cmaj7 = C E G B. 7 (called dominant 7th) = a major chord + a minor 7th (10 half steps): C7 = C E G B♭. m7 = a minor chord + a minor 7th: Cm7 = C E♭ G B♭.",
                ),
                figure = Figure.Staff("[Cmaj7]C4+E4+G4+B4:q [C7]C4+E4+G4+Bb4:q [Cm7]C4+Eb4+G4+Bb4:h", time = TimeSig.FOUR_FOUR),
                listen = listOf(Listen(Txt("Cmaj7 → C7 → Cm7", "Cmaj7 → C7 → Cm7"), chords = "Cmaj7 | C7 | Cm7")),
            ),
            Step(
                Txt("Nghe.", "Listen."),
                Txt(
                    "maj7 êm và mở; 7 nghe như muốn đi tiếp; m7 là hợp âm thứ dịu hơn. Vì sao 7 \"muốn đi\": Bài 5.6.",
                    "maj7 is smooth and open; 7 sounds like it wants to move on; m7 is a softer minor chord. Why the 7 \"wants to move\": Lesson 5.6.",
                ),
                figure = Figure.Keys(marked = listOf("B4", "Bb4", "E4", "Eb4"), labels = mapOf("B4" to "7", "Bb4" to "♭7", "E4" to "3", "Eb4" to "♭3")),
                listen = listOf(
                    Listen(Txt("Cmaj7", "Cmaj7"), chords = "Cmaj7"),
                    Listen(Txt("C7 rồi Cm7", "C7 then Cm7"), chords = "C7 | Cm7"),
                ),
                tryIt = TryIt(
                    Txt("C E G B♭ là hợp âm nào?", "Which chord is C E G B♭?"),
                    options = listOf(Txt("Cmaj7", "Cmaj7"), Txt("C7", "C7"), Txt("Cm7", "Cm7")),
                    answer = "1",
                    explain = Txt(
                        "Hợp âm trưởng (C E G) cộng 7 thứ (B♭) là 7 át: C7.",
                        "A major chord (C E G) plus a minor 7th (B♭) is the dominant 7th: C7.",
                    ),
                ),
            ),
            Step(
                Txt("Loại thứ tư, chỉ gọi tên.", "A fourth kind, name only."),
                Txt(
                    "m7♭5 (nửa giảm) = hợp âm giảm + 7 thứ: Bm7♭5 = B D F A. Gặp lại ở Bài 5.1.",
                    "m7♭5 (half-diminished) = a diminished chord + a minor 7th: Bm7♭5 = B D F A. It comes back in Lesson 5.1.",
                ),
                listen = listOf(Listen(Txt("Bm7♭5", "Bm7♭5"), chords = "Bm7b5")),
            ),
        ),
        practice = listOf("FIND_SEVENTHS"),
        needs = listOf("3.2"),
        links = listOf("3.6", "5.1", "7.1"),
    )

    private val L35 = Lesson(
        id = "3.5",
        title = Txt("Arpeggio", "Arpeggios"),
        canDo = Txt(
            "Bấm 1-3-5-8 lên rồi xuống của bất kỳ hợp âm ba nào.",
            "Play 1-3-5-8 up and back down for any triad.",
        ),
        steps = listOf(
            Step(
                Txt("Hợp âm chơi từng nốt một.", "A chord played one note at a time."),
                Txt(
                    "Arpeggio = các nốt của hợp âm lần lượt từ dưới lên: 1 – 3 – 5 – 8 (8 = nốt gốc cao hơn một quãng tám), rồi xuống 8 – 5 – 3 – 1.",
                    "Arpeggio = the chord's notes one after another from the bottom up: 1 – 3 – 5 – 8 (8 = the root an octave higher), then down 8 – 5 – 3 – 1.",
                ),
                figure = Figure.Both(
                    Figure.Staff("[Am]A3:e C4:e E4:e A4:e A4:e E4:e C4:e A3:e", time = TimeSig.FOUR_FOUR),
                    Figure.Keys(marked = listOf("A3", "C4", "E4", "A4"), labels = mapOf("A3" to "1", "C4" to "3", "E4" to "5", "A4" to "8"), low = "A3"),
                ),
                listen = listOf(Listen(Txt("Arpeggio Am", "Am arpeggio"), melody = "A3:e C4:e E4:e A4:e A4:e E4:e C4:e A3:e", chords = "Am")),
            ),
            Step(
                Txt("Tay nhớ hình.", "The hand remembers the shape."),
                Txt(
                    "Người chơi bằng tai thường đã có sẵn những hình này; arpeggio chỉ cho nó một cái tên và một chỗ trên khuông: hai lần nhảy quãng 3, rồi một quãng 4 (từ 5 lên 8).",
                    "Ear players often have these shapes already; the arpeggio just gives it a name and a place on the staff: two skips of a 3rd, then a 4th (from 5 up to 8).",
                ),
                tryIt = TryIt(
                    Txt("Arpeggio C: C E G, rồi nốt nào?", "C arpeggio: C E G, then which note?"),
                    answer = "C5",
                    explain = Txt(
                        "Sau 5 là 8: nốt gốc C cao hơn một quãng tám, cách G một quãng 4.",
                        "After 5 comes 8: the root C an octave higher, a 4th above G.",
                    ),
                ),
            ),
        ),
        practice = listOf("ARPEGGIOS"),
        needs = listOf("3.2"),
        links = listOf("4.1"),
        realPiano = Txt(
            "Trên đàn thật (không tính vào bài): tay phải ngón 1-2-3-5 khi lên, 5-3-2-1 khi xuống.",
            "On a real piano (not counted in the lesson): right hand fingers 1-2-3-5 going up, 5-3-2-1 coming down.",
        ),
    )

    private val L36 = Lesson(
        id = "3.6",
        title = Txt("Thế đảo", "Inversions"),
        canDo = Txt(
            "Nói nốt thấp nhất của hợp âm là 1, 3, 5 hay 7, và đọc ký hiệu C/E.",
            "Say whether a chord's lowest note is the 1, 3, 5 or 7, and read the symbol C/E.",
        ),
        steps = listOf(
            Step(
                Txt("Cùng nốt, đổi nốt dưới cùng.", "Same notes, a different bottom note."),
                Txt(
                    "C E G với C dưới cùng = thế gốc. E dưới cùng = thế đảo 1. G dưới cùng = thế đảo 2. Hợp âm 7 có thêm thế đảo 3 (nốt 7 dưới cùng).",
                    "C E G with C at the bottom = root position. E at the bottom = first inversion. G at the bottom = second inversion. A 7th chord also has a third inversion (the 7 at the bottom).",
                ),
                figure = Figure.Staff("C4+E4+G4:q E4+G4+C5:q G4+C5+E5:h", time = TimeSig.FOUR_FOUR),
            ),
            Step(
                Txt("Nốt bass đổi cảm giác.", "The bass note changes the feel."),
                Txt(
                    "Tên hợp âm không đổi, nhưng nốt dưới cùng đổi cảm giác nhiều hơn nốt trên cùng: C/E nghe nhẹ, chưa đứng hẳn; C/G nghe như đang chờ.",
                    "The chord's name doesn't change, but the bottom note changes the feel more than the top note: C/E sounds light, not fully settled; C/G sounds like it is waiting.",
                ),
                figure = Figure.Staff("C3:w | E3:w | G3:w", clef = Clef.BASS, time = TimeSig.FOUR_FOUR),
                listen = listOf(Listen(Txt("C → C/E → C/G", "C → C/E → C/G"), chords = "C | C/E | C/G")),
            ),
            Step(
                Txt("Ký hiệu gạch chéo.", "Slash symbols."),
                Txt(
                    "C/E = hợp âm C, nốt bass E. Trước dấu gạch là hợp âm, sau là nốt tay trái.",
                    "C/E = a C chord with E in the bass. Before the slash is the chord, after it is the left-hand note.",
                ),
                tryIt = TryIt(
                    Txt("C/G: tay trái đánh nốt nào?", "C/G: which note does the left hand play?"),
                    answer = "G3",
                    explain = Txt(
                        "Sau dấu gạch là nốt bass: G.",
                        "After the slash is the bass note: G.",
                    ),
                ),
            ),
            Step(
                Txt("Trên khuông.", "On the staff."),
                Txt(
                    "Thế đảo không còn là \"người tuyết\": trong chồng nốt có một quãng 4. Nốt nằm ở trên quãng 4 đó là nốt gốc.",
                    "An inversion is no longer a \"snowman\": the stack has a 4th in it. The note at the top of that 4th is the root.",
                ),
                figure = Figure.Staff("E4+G4+C5:h G4+C5+E5:h", time = TimeSig.FOUR_FOUR),
            ),
        ),
        practice = listOf("INVERSIONS"),
        needs = listOf("3.4", "1.5"),
        links = listOf("5.5", "7.1"),
    )

    val LESSONS: List<Lesson> = listOf(L31, L32, L33, L34, L35, L36)
}
