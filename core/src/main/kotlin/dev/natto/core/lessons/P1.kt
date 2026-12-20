package dev.natto.core.lessons

import dev.natto.core.*

/** Part 1 of the theory base (docs/design/v2/CURRICULUM.md): notes and the staff. */
object P1 {
    private val T44 = TimeSig.FOUR_FOUR

    val PART = Part(
        1,
        Txt("Nốt & khuông", "Notes and the staff"),
        Txt(
            "Đọc mọi nốt tự nhiên trên cả hai khoá, và ♯/♭ trên khoá Sol, từng nốt hay bốn nốt một lúc.",
            "Read any natural note in both clefs, and sharps and flats in the treble, one at a time or four at a time.",
        ),
        Band.READING,
    )

    val LESSONS: List<Lesson> = listOf(
        Lesson(
            id = "1.1",
            title = Txt("Phím đàn và tên nốt", "Keys and note names"),
            canDo = Txt(
                "Gọi tên bất kỳ phím trắng nào, cả tên chữ (C–B) và Đô–Rê–Mi, và biết đâu là C4.",
                "Name any white key, by letter (C–B) and by Do–Re–Mi, and know where C4 is.",
            ),
            steps = listOf(
                Step(
                    Txt("Bảy chữ cái lặp lại.", "Seven letters that repeat."),
                    Txt(
                        "Phím trắng có 7 tên, lặp lại suốt cây đàn: C D E F G A B, tức Đô Rê Mi Fa Sol La Si. Sau B lại là C.",
                        "The white keys have 7 names, repeating along the whole keyboard: C D E F G A B, that is Do Re Mi Fa Sol La Si. After B comes C again.",
                    ),
                    figure = Figure.Keys(
                        labels = mapOf("C4" to "C", "D4" to "D", "E4" to "E", "F4" to "F", "G4" to "G", "A4" to "A", "B4" to "B", "C5" to "C"),
                    ),
                    listen = listOf(Listen(Txt("Nghe C đến C", "Hear C up to C"), melody = "C4:q D4:q E4:q F4:q G4:q A4:q B4:q C5:q")),
                ),
                Step(
                    Txt("Tìm C bằng phím đen.", "Find C by the black keys."),
                    Txt(
                        "Phím đen đi theo nhóm 2 và 3. C luôn nằm ngay bên trái nhóm 2 phím đen. F nằm ngay bên trái nhóm 3.",
                        "The black keys come in groups of 2 and 3. C is always just left of the group of 2 black keys. F is just left of the group of 3.",
                    ),
                    figure = Figure.Keys(marked = listOf("C4", "C#4", "D#4"), labels = mapOf("C4" to "C")),
                    tryIt = TryIt(
                        Txt("Bấm F.", "Tap F."),
                        answer = "F4",
                        explain = Txt("F là phím trắng ngay bên trái nhóm 3 phím đen.", "F is the white key just left of the group of 3 black keys."),
                    ),
                ),
                Step(
                    Txt("Quãng tám và số.", "Octaves and numbers."),
                    Txt(
                        "Từ một C lên C kế tiếp là một quãng tám. Mỗi quãng tám mang một số: C nằm giữa đàn là C4 (Đô giữa). C cao hơn một quãng tám là C5, thấp hơn là C3. Nốt bạn vẫn bấm bằng tai đều có một tên như thế.",
                        "From one C up to the next C is an octave. Each octave has a number: the C in the middle of the piano is C4 (middle C). One octave higher is C5, one lower is C3. Every note you already play by ear has a name like this.",
                    ),
                    figure = Figure.Keys(marked = listOf("C4"), labels = mapOf("C4" to "C4 · Đô giữa")),
                    listen = listOf(Listen(Txt("C4 → C5 → C3: cùng tên, khác độ cao", "C4 → C5 → C3: same name, different height"), melody = "C4:h C5:h C3:w")),
                ),
            ),
            practice = listOf("KEY_NAMES"),
            links = listOf("1.2", "1.7"),
        ),
        Lesson(
            id = "1.2",
            title = Txt("Khuông nhạc và khoá Sol", "The staff and the treble clef"),
            canDo = Txt("Chỉ ra C4, G4, C5 trên khoá Sol ngay khi nhìn thấy.", "Spot C4, G4 and C5 on the treble clef at a glance."),
            steps = listOf(
                Step(
                    Txt("Năm dòng kẻ.", "Five lines."),
                    Txt(
                        "Khuông nhạc có 5 dòng kẻ và 4 khe giữa chúng. Nốt nằm trên dòng (dòng kẻ đi xuyên qua) hoặc trong khe. Càng lên cao trên khuông, nốt càng cao trên đàn.",
                        "The staff has 5 lines and 4 spaces between them. A note sits on a line (the line runs through it) or in a space. The higher on the staff, the higher on the piano.",
                    ),
                    figure = Figure.Staff("E4:q F4:q G4:q A4:q B4:q C5:q D5:q E5:q F5:q"),
                ),
                Step(
                    Txt("Khoá Sol.", "The treble clef."),
                    Txt(
                        "Ký hiệu đầu khuông cho biết dòng nào là nốt gì. Khoá Sol cuộn quanh dòng thứ 2 từ dưới lên: đó là G4. Khoá Sol dùng cho tay phải, phần giai điệu.",
                        "The sign at the start of the staff tells which line is which note. The treble clef curls around the 2nd line from the bottom: that is G4. The treble clef is for the right hand, the melody.",
                    ),
                    figure = Figure.Both(Figure.Staff("G4:w"), Figure.Keys(marked = listOf("G4"), labels = mapOf("G4" to "G4"))),
                    tryIt = TryIt(
                        Txt("Nốt này là phím nào? Bấm nó.", "Which key is this note? Tap it."),
                        answer = "G4",
                        figure = Figure.Staff("G4:w"),
                        explain = Txt("Nốt nằm trên dòng 2, dòng khoá Sol cuộn quanh: G4.", "It sits on the 2nd line, the one the treble clef curls around: G4."),
                    ),
                ),
                Step(
                    Txt("Ba nốt mốc.", "Three landmark notes."),
                    Txt(
                        "Đừng học thuộc từng vị trí. Nhớ ba nốt: C4 (một dòng kẻ phụ nhỏ dưới khuông), G4 (dòng khoá Sol cuộn quanh), C5 (khe thứ 3). Mọi nốt khác đọc ra từ nốt mốc gần nhất.",
                        "Don't memorise every position. Remember three notes: C4 (a small ledger line below the staff), G4 (the line the clef curls around), C5 (the 3rd space). Read every other note from the nearest landmark.",
                    ),
                    figure = Figure.Both(
                        Figure.Staff("C4:w G4:w C5:w", time = T44),
                        Figure.Keys(marked = listOf("C4", "G4", "C5"), labels = mapOf("C4" to "C4", "G4" to "G4", "C5" to "C5")),
                    ),
                    listen = listOf(Listen(Txt("Nghe ba nốt mốc", "Hear the three landmarks"), melody = "C4:w G4:w C5:w")),
                ),
            ),
            practice = listOf("TREBLE_LANDMARKS"),
            needs = listOf("1.1"),
            links = listOf("1.3", "1.5"),
        ),
        Lesson(
            id = "1.3",
            title = Txt("Đọc theo bước", "Reading by steps"),
            canDo = Txt("Đọc mọi nốt C4–C5 bằng cách đếm bước từ nốt mốc.", "Read every note from C4 to C5 by counting steps from a landmark."),
            steps = listOf(
                Step(
                    Txt("Dòng – khe – dòng.", "Line, space, line."),
                    Txt(
                        "Từ một dòng lên khe ngay trên là lên một bước (sang chữ cái kế tiếp): E4 dòng dưới cùng, F4 khe đầu, G4 dòng 2. Từ một dòng lên dòng ngay trên là nhảy quãng 3: E4 lên G4.",
                        "From a line up to the space just above is one step up (the next letter): E4 is the bottom line, F4 the first space, G4 the 2nd line. From a line up to the next line is a skip of a 3rd: E4 up to G4.",
                    ),
                    figure = Figure.Staff("E4:q F4:q G4:q R:q | E4:h G4:h", time = T44),
                ),
                Step(
                    Txt("Đếm từ mốc.", "Count from a landmark."),
                    Txt(
                        "Thấy một nốt lạ, tìm nốt mốc gần nhất rồi đếm bước: \"trên G4 một bước → A4\". Lúc đầu đếm, dần dần mắt sẽ tự nhận. Nút \"Tìm từ nốt mốc\" hiện nốt mốc mờ cạnh nốt hỏi.",
                        "When you see an unfamiliar note, find the nearest landmark and count steps: \"one step above G4 → A4\". Count at first; your eye will soon know it. The \"Find from a landmark\" button shows the landmark faintly beside the note.",
                    ),
                    figure = Figure.Staff("C4:q D4:q E4:q F4:q | G4:h G4:h | F4:q E4:q D4:h | C4:w", time = T44),
                    listen = listOf(Listen(Txt("Bước lên rồi xuống", "Step up, then down"), melody = "C4:q D4:q E4:q F4:q G4:h G4:h F4:q E4:q D4:h C4:w")),
                    tryIt = TryIt(
                        Txt("Nốt này là phím nào? Bấm nó.", "Which key is this note? Tap it."),
                        answer = "A4",
                        figure = Figure.Staff("G4:h A4:h"),
                        explain = Txt("Từ mốc G4 lên một bước (dòng sang khe) là A4.", "One step up from the landmark G4 (line to space) is A4."),
                    ),
                ),
                Step(
                    Txt("Tốc độ là đích.", "Speed is the goal."),
                    Txt(
                        "Chương xong khi bạn đọc đúng và nhanh dưới 2,5 giây một nốt: đó là lúc bạn không còn phải đếm nữa.",
                        "The chapter is done when you read right in under 2.5 seconds a note: that is when you no longer need to count.",
                    ),
                ),
            ),
            practice = listOf("TREBLE_LOW", "TREBLE_OCTAVE"),
            needs = listOf("1.2"),
            links = listOf("1.4", "1.6"),
        ),
        Lesson(
            id = "1.4",
            title = Txt("Dòng kẻ phụ và vùng cao", "Ledger lines and the high range"),
            canDo = Txt("Đọc D5–A5 và hiểu dòng kẻ phụ.", "Read D5 to A5 and understand ledger lines."),
            steps = listOf(
                Step(
                    Txt("Khuông có thể nối dài.", "The staff can be extended."),
                    Txt(
                        "Khi nốt cao hơn hay thấp hơn 5 dòng, người ta vẽ thêm dòng kẻ phụ ngắn chỉ cho nốt đó. C4 là dòng kẻ phụ đầu tiên bên dưới; A5 là dòng kẻ phụ đầu tiên bên trên.",
                        "When a note is above or below the 5 lines, a short ledger line is drawn just for that note. C4 is on the first ledger line below; A5 is on the first ledger line above.",
                    ),
                    figure = Figure.Staff("C4:w A5:w"),
                ),
                Step(
                    Txt("Mốc thứ tư.", "A fourth landmark."),
                    Txt(
                        "F5 là dòng trên cùng. Từ F5 đếm bước lên: G5 ngay trên khuông, A5 trên dòng kẻ phụ.",
                        "F5 is the top line. Count steps up from F5: G5 sits just above the staff, A5 on the ledger line.",
                    ),
                    figure = Figure.Staff("C5:q E5:q G5:q A5:q | G5:q E5:e D5:e C5:h", time = T44),
                    listen = listOf(Listen(Txt("Nghe câu vùng cao", "Hear the high phrase"), melody = "C5:q E5:q G5:q A5:q G5:q E5:e D5:e C5:h")),
                    tryIt = TryIt(
                        Txt("Nốt trên dòng kẻ phụ phía trên là phím nào? Bấm nó.", "Which key is the note on the ledger line above? Tap it."),
                        answer = "A5",
                        figure = Figure.Staff("F5:h A5:h"),
                        explain = Txt("F5 là dòng trên cùng; lên hai bước (G5, A5) là dòng kẻ phụ đầu tiên.", "F5 is the top line; two steps up (G5, A5) is the first ledger line."),
                    ),
                ),
            ),
            practice = listOf("TREBLE_HIGH"),
            needs = listOf("1.3"),
            links = listOf("1.6"),
        ),
        Lesson(
            id = "1.5",
            title = Txt("Khoá Fa", "The bass clef"),
            canDo = Txt("Đọc E2–E4 trên khoá Fa, bắt đầu từ F3, C3, C4.", "Read E2 to E4 on the bass clef, starting from F3, C3 and C4."),
            steps = listOf(
                Step(
                    Txt("Khoá cho tay trái.", "The clef for the left hand."),
                    Txt(
                        "Khoá Fa có hai chấm kẹp dòng thứ 2 từ trên xuống: đó là F3. Khoá Fa ghi phần trầm: bass, tay trái.",
                        "The bass clef has two dots around the 2nd line from the top: that is F3. The bass clef holds the low part: the bass, the left hand.",
                    ),
                    figure = Figure.Both(Figure.Staff("F3:w", clef = Clef.BASS), Figure.Keys(marked = listOf("F3"), labels = mapOf("F3" to "F3"), low = "C3")),
                ),
                Step(
                    Txt("Cùng một C4.", "The same C4."),
                    Txt(
                        "C4 trên khoá Sol (dòng phụ dưới) và C4 trên khoá Fa (dòng phụ trên) là cùng một phím. Hai khuông gặp nhau ở Đô giữa.",
                        "C4 on the treble clef (ledger line below) and C4 on the bass clef (ledger line above) are the same key. The two staves meet at middle C.",
                    ),
                    figure = Figure.Staff("C4:w", clef = Clef.BASS),
                ),
                Step(
                    Txt("Mốc khoá Fa.", "Bass clef landmarks."),
                    Txt(
                        "F3 (giữa hai chấm), C3 (khe thứ 2), C4 (dòng phụ trên). Cùng một vị trí, hai khoá cho hai nốt khác hẳn nhau: dòng dưới cùng là E4 ở khoá Sol nhưng G2 ở khoá Fa. Đừng dịch từ khoá Sol, hãy đọc từ mốc riêng.",
                        "F3 (between the dots), C3 (the 2nd space), C4 (the ledger line above). The same position means different notes in the two clefs: the bottom line is E4 in treble but G2 in bass. Don't translate from the treble clef; read from the bass landmarks.",
                    ),
                    figure = Figure.Staff("C3:h G2:h | A2:h F2:h | C3:h G2:h | C3:w", clef = Clef.BASS, time = T44),
                    listen = listOf(
                        Listen(Txt("Tay trái dưới hợp âm", "The left hand under its chords"), chords = "C | G | Am | F | C | G | C | C", bpm = 168.0),
                        Listen(Txt("Chỉ dòng bass", "The bass line alone"), melody = "C3:h G2:h A2:h F2:h C3:h G2:h C3:w"),
                    ),
                    tryIt = TryIt(
                        Txt("Nốt ở khe thứ 2 khoá Fa là phím nào? Bấm nó.", "Which key is the note in the 2nd space of the bass clef? Tap it."),
                        answer = "C3",
                        figure = Figure.Staff("C3:w", clef = Clef.BASS),
                        explain = Txt("Khe thứ 2 khoá Fa là mốc C3.", "The 2nd space of the bass clef is the landmark C3."),
                    ),
                ),
            ),
            practice = listOf("BASS_LANDMARKS", "BASS"),
            needs = listOf("1.3"),
            links = listOf("3.6", "5.2"),
        ),
        Lesson(
            id = "1.6",
            title = Txt("Đọc cụm nốt", "Reading groups by shape"),
            canDo = Txt("Đọc 4 nốt liền nhau bằng hình dáng: đi bước, nhảy, lặp lại.", "Read 4 notes in a row by their shape: step, skip, repeat."),
            steps = listOf(
                Step(
                    Txt("Đọc như đọc chữ.", "Read like you read words."),
                    Txt(
                        "Không ai đánh vần từng chữ cái khi đọc. Với nốt nhạc cũng thế: đọc nốt đầu, rồi nhìn hướng và khoảng cách: lên một bước, xuống một bước, nhảy quãng 3.",
                        "Nobody spells out every letter when reading. Notes work the same way: read the first note, then look at direction and distance: one step up, one step down, a skip of a 3rd.",
                    ),
                    figure = Figure.Staff("E4:q F4:q G4:q E4:q"),
                    listen = listOf(Listen(Txt("Bước, bước, nhảy về", "Step, step, skip back"), melody = "E4:q F4:q G4:q E4:q")),
                ),
                Step(
                    Txt("Ba hình hay gặp.", "Three common shapes."),
                    Txt(
                        "Đi bước (dòng → khe → dòng), nhảy quãng 3 (dòng → dòng ngay trên, hay khe → khe), lặp lại (cùng chỗ). Ứng dụng tạo cụm 4 nốt chỉ từ ba hình này.",
                        "Steps (line → space → line), skips of a 3rd (line → next line, or space → space), repeats (same place). The app builds its groups of 4 from these three shapes only.",
                    ),
                    figure = Figure.Staff("E4:q F4:q G4:q E4:q | G4:q E4:q C4:q E4:q | D4:q D4:q E4:q F4:q", time = T44),
                    listen = listOf(Listen(Txt("Nghe ba cụm", "Hear the three groups"), melody = "E4:q F4:q G4:q E4:q G4:q E4:q C4:q E4:q D4:q D4:q E4:q F4:q")),
                    tryIt = TryIt(
                        Txt("Cụm G4 E4 C4 E4 đi theo hình nào?", "What shape is the group G4 E4 C4 E4?"),
                        options = listOf(Txt("Đi bước", "Steps"), Txt("Nhảy quãng 3", "Skips of a 3rd"), Txt("Lặp lại", "Repeats")),
                        answer = "1",
                        figure = Figure.Staff("G4:q E4:q C4:q E4:q"),
                        explain = Txt("Mỗi nốt đi từ dòng sang dòng kế tiếp: nhảy quãng 3.", "Each note moves line to next line: skips of a 3rd."),
                    ),
                ),
            ),
            practice = listOf("TREBLE_GROUPS", "BASS_GROUPS"),
            needs = listOf("1.4", "1.5"),
            links = listOf("2.7", "3.3"),
        ),
        Lesson(
            id = "1.7",
            title = Txt("Thăng, giáng, bình", "Sharps, flats, naturals"),
            canDo = Txt(
                "Đọc và bấm một nốt có ♯ hoặc ♭ trên khuông, và biết nửa cung là gì.",
                "Read and play a note with a ♯ or ♭ on the staff, and know what a half step is.",
            ),
            steps = listOf(
                Step(
                    Txt("Nửa cung.", "Half steps."),
                    Txt(
                        "Hai phím sát nhau (tính cả phím đen) cách nhau nửa cung. Hai nửa cung là một cung. E–F và B–C không có phím đen ở giữa: chúng chỉ cách nhau nửa cung.",
                        "Two neighbouring keys (black keys included) are a half step apart. Two half steps make a whole step. E–F and B–C have no black key between them: they are only a half step apart.",
                    ),
                    figure = Figure.Keys(marked = listOf("E4", "F4", "B4", "C5"), labels = mapOf("E4" to "E", "F4" to "F", "B4" to "B", "C5" to "C")),
                ),
                Step(
                    Txt("Dấu thăng ♯ nâng nốt lên nửa cung.", "A sharp ♯ raises a note a half step."),
                    Txt(
                        "F♯ = phím đen ngay bên phải F. Dấu giáng ♭ hạ nửa cung (B♭ = phím đen ngay bên trái B). Một phím đen có hai tên: F♯ cũng là G♭. Tên nào dùng là tuỳ giọng (Phần 4).",
                        "F♯ is the black key just right of F. A flat ♭ lowers a half step (B♭ is the black key just left of B). A black key has two names: F♯ is also G♭. Which name is used depends on the key (Part 4).",
                    ),
                    figure = Figure.Both(
                        Figure.Staff("F#4:h Bb4:h"),
                        Figure.Keys(marked = listOf("F#4", "Bb4"), labels = mapOf("F#4" to "F♯", "Bb4" to "B♭")),
                    ),
                    tryIt = TryIt(
                        Txt("Nốt này là phím nào? Bấm nó.", "Which key is this note? Tap it."),
                        answer = "Bb4",
                        figure = Figure.Staff("Bb4:w"),
                        explain = Txt("B♭ hạ B nửa cung: phím đen ngay bên trái B.", "B♭ lowers B a half step: the black key just left of B."),
                    ),
                ),
                Step(
                    Txt(
                        "Dấu đứng trước nốt, có hiệu lực cho nốt ở đúng vị trí đó đến hết ô nhịp.",
                        "An accidental stands before the note and holds for that exact position until the end of the bar.",
                    ),
                    Txt(
                        "F♯4 không làm F5 thăng. Dấu bình ♮ huỷ ♯/♭ trước đó. Qua vạch nhịp, dấu tự hết. Dấu ♮ ở ô 3 là bắt buộc: F♯ ở phách 1 còn hiệu lực đến hết ô, không có ♮ thì nốt này vẫn là F♯.",
                        "F♯4 does not make F5 sharp. A natural ♮ cancels an earlier ♯ or ♭. After the barline the accidental is gone. The ♮ in bar 3 is required: the F♯ on beat 1 holds to the end of the bar, so without ♮ this note would still be F♯.",
                    ),
                    figure = Figure.Staff("F4:q F#4:q G4:h | B4:q Bb4:q A4:h | F#4:q G4:q F4:q E4:q", time = T44),
                    listen = listOf(Listen(Txt("Nghe ba ô", "Hear the three bars"), melody = "F4:q F#4:q G4:h B4:q Bb4:q A4:h F#4:q G4:q F4:q E4:q")),
                ),
            ),
            practice = listOf("ACCIDENTALS"),
            needs = listOf("1.1", "1.3"),
            links = listOf("3.1", "4.3"),
        ),
    )
}
