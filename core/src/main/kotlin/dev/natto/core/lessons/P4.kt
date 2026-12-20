package dev.natto.core.lessons

import dev.natto.core.*

/** Part 4 of the theory base (docs/design/v2/CURRICULUM.md): scales and keys. */
object P4 {
    val PART = Part(
        4,
        Txt("Gam & giọng", "Scales and keys"),
        Txt(
            "Xây gam trưởng và gam thứ, nghĩ theo bậc, đọc nhạc có hoá biểu.",
            "Build major and minor scales, think in degrees, read in a key signature.",
        ),
        Band.HARMONY,
    )

    private const val C_SCALE = "C4:e D4:e E4:e F4:e G4:e A4:e B4:e C5:e"
    private const val G_SCALE = "G4:e A4:e B4:e C5:e D5:e E5:e F#5:e G5:e"

    private val L41 = Lesson(
        id = "4.1",
        title = Txt("Gam trưởng", "The major scale"),
        canDo = Txt(
            "Xây gam trưởng từ bất kỳ nốt nào bằng công thức cung – cung – nửa – cung – cung – cung – nửa.",
            "Build a major scale from any note with the formula whole – whole – half – whole – whole – whole – half.",
        ),
        steps = listOf(
            Step(
                Txt("Gam là các nốt của một giọng xếp theo thứ tự,", "A scale is the notes of a key in order,"),
                Txt(
                    "từ nốt chủ lên nốt chủ cao hơn. Gam Đô trưởng = các phím trắng từ C đến C.",
                    "from the home note up to the higher home note. The C major scale = the white keys from C to C.",
                ),
                figure = Figure.Both(
                    Figure.Staff(C_SCALE, time = TimeSig.FOUR_FOUR),
                    Figure.Keys(marked = listOf("C4", "D4", "E4", "F4", "G4", "A4", "B4", "C5")),
                ),
                listen = listOf(Listen(Txt("Gam Đô trưởng", "C major scale"), melody = C_SCALE)),
            ),
            Step(
                Txt("Khoảng cách làm nên \"trưởng\".", "The distances make it \"major\"."),
                Txt(
                    "Nhìn từng cặp nốt kề nhau: cung, cung, nửa, cung, cung, cung, nửa. Hai chỗ nửa cung là E–F và B–C.",
                    "Look at each pair of neighbouring notes: whole, whole, half, whole, whole, whole, half. The two half steps are E–F and B–C.",
                ),
                figure = Figure.Keys(
                    marked = listOf("E4", "F4", "B4", "C5"),
                    labels = mapOf("E4" to "3", "F4" to "4", "B4" to "7", "C5" to "8"),
                ),
            ),
            Step(
                Txt("Đổi nốt bắt đầu, giữ công thức.", "Change the starting note, keep the formula."),
                Txt(
                    "Sol trưởng = G A B C D E F♯ G. Phải là F♯: từ E lên nốt kế cần một cung, rồi từ đó lên G chỉ nửa cung.",
                    "G major = G A B C D E F♯ G. It has to be F♯: from E to the next note needs a whole step, and from there to G only a half step.",
                ),
                figure = Figure.Both(
                    Figure.Staff(G_SCALE, time = TimeSig.FOUR_FOUR),
                    Figure.Keys(marked = listOf("G4", "A4", "B4", "C5", "D5", "E5", "F#5", "G5"), labels = mapOf("F#5" to "7"), low = "G4"),
                ),
                listen = listOf(Listen(Txt("Gam Sol trưởng", "G major scale"), melody = G_SCALE)),
                tryIt = TryIt(
                    Txt("Gam Fa trưởng: F G A, rồi nốt nào?", "F major scale: F G A, then which note?"),
                    answer = "Bb4",
                    explain = Txt(
                        "Sau hai cung là nửa cung: A lên nửa cung là B♭.",
                        "After two whole steps comes a half step: a half step above A is B♭.",
                    ),
                ),
            ),
            Step(
                Txt("Từ arpeggio đến gam.", "From arpeggio to scale."),
                Txt(
                    "Arpeggio 1-3-5-8 (Bài 3.5) cộng các nốt lấp chỗ trống 2, 4, 6, 7 chính là gam.",
                    "The 1-3-5-8 arpeggio (Lesson 3.5) plus the fill-in notes 2, 4, 6, 7 is the scale.",
                ),
                figure = Figure.Keys(
                    marked = listOf("C4", "E4", "G4", "C5"),
                    labels = mapOf("C4" to "1", "D4" to "2", "E4" to "3", "F4" to "4", "G4" to "5", "A4" to "6", "B4" to "7", "C5" to "8"),
                ),
            ),
        ),
        practice = listOf("FIND_SCALE"),
        needs = listOf("3.1"),
        links = listOf("3.5", "4.2", "6.1"),
    )

    private const val TUNE_C = "[C]E4:q D4:q C4:q E4:q | [C]G4:e F4:e E4:q [G]D4:h"
    private const val TUNE_G = "[G]B4:q A4:q G4:q B4:q | [G]D5:e C5:e B4:q [D]A4:h"

    private val L42 = Lesson(
        id = "4.2",
        title = Txt("Bậc 1–7", "Scale degrees"),
        canDo = Txt(
            "Nói một nốt là bậc mấy trong giọng (E là bậc 3 của C, bậc 6 của G).",
            "Say which degree a note is in a key (E is degree 3 of C, degree 6 of G).",
        ),
        steps = listOf(
            Step(
                Txt("Đánh số các nốt của gam.", "Number the notes of the scale."),
                Txt(
                    "Nốt chủ là bậc 1, rồi 2, 3 … 7. Trong Đô trưởng E là bậc 3; trong Sol trưởng E là bậc 6.",
                    "The home note is degree 1, then 2, 3 … 7. In C major E is degree 3; in G major E is degree 6.",
                ),
                figure = Figure.Keys(
                    marked = listOf("E4"),
                    labels = mapOf("C4" to "1", "D4" to "2", "E4" to "3", "F4" to "4", "G4" to "5", "A4" to "6", "B4" to "7"),
                ),
                tryIt = TryIt(
                    Txt("Trong Sol trưởng, bấm bậc 5.", "In G major, tap degree 5."),
                    answer = "D4",
                    explain = Txt(
                        "G A B C D: đếm từ G, nốt thứ năm là D.",
                        "G A B C D: counting from G, the fifth note is D.",
                    ),
                ),
            ),
            Step(
                Txt("Đổi giọng, giữ số.", "Change key, keep the numbers."),
                Txt(
                    "Một giai điệu chuyển sang giọng khác thì đổi tên nốt nhưng giữ nguyên số bậc. Người chơi bằng tai vẫn nghĩ như vậy: \"câu này bắt đầu từ nốt 3\".",
                    "A melody moved to another key changes its note names but keeps its degree numbers. Ear players already think this way: \"this phrase starts on the 3\".",
                ),
                figure = Figure.Staff(TUNE_C, time = TimeSig.FOUR_FOUR),
                listen = listOf(
                    Listen(Txt("\"Chiều qua ngõ\" giọng C: 3 2 1 3 | 5 4 3 2", "\"Chiều qua ngõ\" in C: 3 2 1 3 | 5 4 3 2"), melody = TUNE_C),
                    Listen(Txt("Cùng câu, giọng G", "Same tune in G"), melody = TUNE_G),
                ),
            ),
            Step(
                Txt("Bậc 1 là nhà.", "Degree 1 is home."),
                Txt(
                    "Câu nhạc dừng ở bậc 1 nghe xong hẳn. Bậc 7 nằm ngay dưới bậc 1 và muốn đi lên về nhà.",
                    "A phrase that stops on degree 1 sounds fully finished. Degree 7 sits just below degree 1 and wants to go up home.",
                ),
                listen = listOf(
                    Listen(Txt("Dừng ở bậc 1", "Stops on 1"), melody = "E4:q D4:q B3:q C4:q"),
                    Listen(Txt("Dừng ở bậc 7", "Stops on 7"), melody = "E4:q D4:q C4:q B3:q"),
                ),
            ),
            Step(
                Txt("Đô–Rê–Mi trong ứng dụng là cố định:", "Do–Re–Mi in the app is fixed:"),
                Txt(
                    "Đô luôn là C. Để nói vị trí trong giọng, dùng số bậc.",
                    "Do is always C. To say a note's place in the key, use the degree number.",
                ),
            ),
        ),
        practice = listOf("NAME_DEGREE"),
        needs = listOf("4.1"),
        links = listOf("4.3", "5.1", "6.2"),
    )

    private const val G_LINE = "[G]B4:q A4:q G4:q B4:q | [D]A4:q F#4:q [G]G4:h"

    private val L43 = Lesson(
        id = "4.3",
        title = Txt("Hoá biểu", "Key signatures"),
        canDo = Txt(
            "Đọc nốt trong giọng G, D, F, B♭ mà không cần dấu trước từng nốt.",
            "Read notes in G, D, F and B♭ without an accidental before each note.",
        ),
        steps = listOf(
            Step(
                Txt("Viết một lần cho cả bài.", "Written once for the whole piece."),
                Txt(
                    "Giọng Sol trưởng luôn cần F♯ (bậc 7). Thay vì viết ♯ trước mọi nốt F, người ta đặt một dấu ♯ trên dòng F ở đầu mỗi dòng nhạc, ngay sau khoá: đó là hoá biểu.",
                    "G major always needs F♯ (degree 7). Instead of writing ♯ before every F, one ♯ is placed on the F line at the start of each line of music, right after the clef: that is the key signature.",
                ),
                figure = Figure.Staff(G_LINE, time = TimeSig.FOUR_FOUR),
                listen = listOf(Listen(Txt("Cùng một bài", "The same piece"), melody = G_LINE, chords = "G | D")),
            ),
            Step(
                Txt("Áp dụng cho mọi F.", "It applies to every F."),
                Txt(
                    "Dấu ♯ trong hoá biểu áp dụng cho mọi nốt F, ở mọi quãng tám, suốt bài, trừ khi có dấu ♮ đứng trước nốt (dấu ♮ đó cũng chỉ có hiệu lực đến hết ô).",
                    "The ♯ in the key signature applies to every F, in every octave, for the whole piece, unless a ♮ stands before the note (and that ♮ also lasts only to the end of the bar).",
                ),
                figure = Figure.Staff(G_LINE, key = 1, time = TimeSig.FOUR_FOUR),
            ),
            Step(
                Txt("Đọc trong giọng.", "Reading in a key."),
                Txt(
                    "Đọc tên nốt như bình thường (F), rồi nhớ \"giọng này F là F♯\". Nốt cần để ý là nốt hoá biểu đổi.",
                    "Read the note name as usual (F), then remember \"in this key F is F♯\". The notes to watch are the ones the key signature changes.",
                ),
                tryIt = TryIt(
                    Txt("Hoá biểu 1♯. Bấm nốt này.", "Key signature with 1♯. Tap this note."),
                    answer = "F#4",
                    figure = Figure.Staff("F#4:w", key = 1),
                    explain = Txt(
                        "Nốt nằm ở khe F, và hoá biểu biến mọi F thành F♯.",
                        "The note sits in the F space, and the key signature makes every F an F♯.",
                    ),
                ),
            ),
            Step(
                Txt("Bốn hoá biểu đầu tiên.", "The first four key signatures."),
                Txt(
                    "G: 1♯ (F♯). D: 2♯ (F♯ C♯). F: 1♭ (B♭). B♭: 2♭ (B♭ E♭).",
                    "G: 1♯ (F♯). D: 2♯ (F♯ C♯). F: 1♭ (B♭). B♭: 2♭ (B♭ E♭).",
                ),
                figure = Figure.Staff("D4:w", key = 2),
            ),
        ),
        practice = listOf("KEY_READING"),
        needs = listOf("4.2", "1.7"),
        links = listOf("4.4", "4.6", "6.3"),
    )

    private val L44 = Lesson(
        id = "4.4",
        title = Txt("Nhận giọng từ hoá biểu", "Telling the key from the signature"),
        canDo = Txt(
            "Nhìn hoá biểu (đến 3♯ / 3♭) và nói giọng trưởng của nó.",
            "Look at a key signature (up to 3♯ / 3♭) and name its major key.",
        ),
        steps = listOf(
            Step(
                Txt("Thứ tự cố định.", "A fixed order."),
                Txt(
                    "Dấu thăng luôn thêm theo thứ tự F C G D A E B; dấu giáng theo thứ tự ngược lại B E A D G C F. Hoá biểu 2♯ luôn là F♯ C♯.",
                    "Sharps are always added in the order F C G D A E B; flats in the reverse order B E A D G C F. A 2♯ signature is always F♯ C♯.",
                ),
            ),
            Step(
                Txt("Với dấu thăng:", "With sharps:"),
                Txt(
                    "dấu ♯ cuối cùng là bậc 7, nốt chủ cao hơn nó nửa cung. F♯ C♯ → C♯ là bậc 7 → giọng D.",
                    "the last ♯ is degree 7, and the home note is a half step above it. F♯ C♯ → C♯ is degree 7 → key of D.",
                ),
                figure = Figure.Staff("A4:w", key = 3),
                tryIt = TryIt(
                    Txt("Hoá biểu 3♯ (F♯ C♯ G♯): giọng gì?", "Signature 3♯ (F♯ C♯ G♯): which key?"),
                    options = listOf(Txt("G", "G"), Txt("D", "D"), Txt("A", "A")),
                    answer = "2",
                    explain = Txt(
                        "G♯ là dấu cuối, là bậc 7; cao hơn nửa cung là A.",
                        "G♯ is the last sharp, degree 7; a half step above is A.",
                    ),
                ),
            ),
            Step(
                Txt("Với dấu giáng:", "With flats:"),
                Txt(
                    "dấu ♭ áp chót là nốt chủ. B♭ E♭ → giọng B♭. Riêng 1♭ (chỉ B♭) là giọng F: nhớ thuộc.",
                    "the second-to-last ♭ is the home note. B♭ E♭ → key of B♭. Only 1♭ (just B♭) is the key of F: learn it by heart.",
                ),
                figure = Figure.Staff("Eb4:w", key = -3),
                tryIt = TryIt(
                    Txt("Hoá biểu 3♭ (B♭ E♭ A♭): giọng gì?", "Signature 3♭ (B♭ E♭ A♭): which key?"),
                    options = listOf(Txt("B♭", "B♭"), Txt("E♭", "E♭"), Txt("A♭", "A♭")),
                    answer = "1",
                    explain = Txt(
                        "Dấu áp chót là E♭, nên giọng E♭.",
                        "The second-to-last flat is E♭, so the key is E♭.",
                    ),
                ),
            ),
            Step(
                Txt("Không có dấu nào:", "No sharps or flats:"),
                Txt(
                    "Đô trưởng (hoặc La thứ, Bài 4.5).",
                    "C major (or A minor, Lesson 4.5).",
                ),
                figure = Figure.Staff("C4:w"),
            ),
        ),
        practice = listOf("NAME_KEY"),
        needs = listOf("4.3"),
        links = listOf("4.5"),
    )

    private const val TUNE_AM = "[Am]C5:q B4:q A4:q C5:q | [Am]E5:e D5:e C5:q [Em]B4:h"
    private const val A_MINOR = "A3:e B3:e C4:e D4:e E4:e F4:e G4:e A4:e"

    private val L45 = Lesson(
        id = "4.5",
        title = Txt("Giọng thứ và giọng song song", "Minor keys and the relative minor"),
        canDo = Txt(
            "Xây gam thứ tự nhiên, và biết Am dùng chung hoá biểu với C.",
            "Build the natural minor scale, and know Am shares its key signature with C.",
        ),
        steps = listOf(
            Step(
                Txt("Công thức thứ.", "The minor formula."),
                Txt(
                    "Gam thứ tự nhiên: 1 2 ♭3 4 5 ♭6 ♭7. La thứ = các phím trắng từ A: A B C D E F G A.",
                    "The natural minor scale: 1 2 ♭3 4 5 ♭6 ♭7. A minor = the white keys from A: A B C D E F G A.",
                ),
                figure = Figure.Both(
                    Figure.Staff(A_MINOR, time = TimeSig.FOUR_FOUR),
                    Figure.Keys(
                        marked = listOf("A3", "B3", "C4", "D4", "E4", "F4", "G4", "A4"),
                        labels = mapOf("A3" to "1", "B3" to "2", "C4" to "♭3", "D4" to "4", "E4" to "5", "F4" to "♭6", "G4" to "♭7", "A4" to "8"),
                        low = "A3",
                    ),
                ),
                listen = listOf(Listen(Txt("Gam La thứ", "A minor scale"), melody = A_MINOR)),
            ),
            Step(
                Txt("Giọng song song.", "The relative minor."),
                Txt(
                    "La thứ dùng chung các nốt và chung hoá biểu (không dấu) với Đô trưởng. Giọng thứ song song nằm ở bậc 6 của giọng trưởng: Sol trưởng ↔ Mi thứ, Fa trưởng ↔ Rê thứ.",
                    "A minor shares its notes and its key signature (no sharps or flats) with C major. The relative minor sits on degree 6 of the major key: G major ↔ E minor, F major ↔ D minor.",
                ),
                tryIt = TryIt(
                    Txt("Giọng thứ song song của Fa trưởng: bấm nốt chủ.", "The relative minor of F major: tap its home note."),
                    answer = "D4",
                    explain = Txt(
                        "Bậc 6 của Fa trưởng (F G A B♭ C D) là D: Rê thứ.",
                        "Degree 6 of F major (F G A B♭ C D) is D: D minor.",
                    ),
                ),
            ),
            Step(
                Txt("Cùng hoá biểu, sao biết trưởng hay thứ?", "Same key signature: how do you tell major from minor?"),
                Txt(
                    "Nghe nốt nhà: câu dừng ở đâu, hợp âm đầu và cuối là gì. Dừng ở A, hợp âm Am → La thứ.",
                    "Listen for the home note: where the phrase stops, and what the first and last chords are. Stops on A, chord Am → A minor.",
                ),
                figure = Figure.Staff(TUNE_AM, time = TimeSig.FOUR_FOUR),
                listen = listOf(
                    Listen(Txt("\"Chiều qua ngõ\" giọng C", "\"Chiều qua ngõ\" in C"), melody = TUNE_C),
                    Listen(Txt("Cùng hình, La thứ", "Same shape, A minor"), melody = TUNE_AM),
                ),
            ),
            Step(
                Txt("Gam này cũng là một mode tên Aeolian.", "This scale is also a mode called Aeolian."),
                Txt("Phần 6 gặp lại.", "Part 6 comes back to it."),
            ),
        ),
        practice = listOf("FIND_SCALE", "MAJOR_MINOR"),
        needs = listOf("4.2"),
        links = listOf("4.4", "5.7", "6.1"),
    )

    private val L46 = Lesson(
        id = "4.6",
        title = Txt("Giai điệu có hoá biểu", "Melodies in a key"),
        canDo = Txt(
            "Đọc câu 2 ô trong giọng G hoặc F.",
            "Read a 2-bar phrase in G or F.",
        ),
        steps = listOf(
            Step(
                Txt("Thói quen trước khi đọc.", "A habit before reading."),
                Txt(
                    "Nhìn hoá biểu, nói tên giọng, nhớ nốt bị đổi: giọng G, mọi F là F♯; giọng F, mọi B là B♭.",
                    "Look at the key signature, say the key, remember the changed note: in G, every F is F♯; in F, every B is B♭.",
                ),
                figure = Figure.Staff(G_LINE, key = 1, time = TimeSig.FOUR_FOUR),
                listen = listOf(Listen(Txt("Nghe câu", "Hear the line"), melody = G_LINE)),
            ),
            Step(
                Txt("Rồi đọc như Bài 2.7.", "Then read as in Lesson 2.7."),
                Txt(
                    "Mắt đi trước tay một nốt. Khi gặp dòng hay khe của nốt bị đổi, tay tự sang phím đen.",
                    "Your eyes stay one note ahead of your hand. When you meet the line or space of the changed note, your hand moves to the black key.",
                ),
                tryIt = TryIt(
                    Txt("Giọng F. Bấm nốt này.", "Key of F. Tap this note."),
                    answer = "Bb4",
                    figure = Figure.Staff("Bb4:w", key = -1),
                    explain = Txt(
                        "Nốt trên dòng B, và giọng F mọi B là B♭.",
                        "The note is on the B line, and in F every B is B♭.",
                    ),
                ),
            ),
        ),
        practice = listOf("KEY_MELODY"),
        needs = listOf("4.3", "2.7"),
        links = listOf("5.4", "5.8"),
    )

    val LESSONS: List<Lesson> = listOf(L41, L42, L43, L44, L45, L46)
}
