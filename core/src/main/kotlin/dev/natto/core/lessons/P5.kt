package dev.natto.core.lessons

import dev.natto.core.*

/** Part 5 of the theory base (docs/design/v2/CURRICULUM.md): harmony in a key. */
object P5 {
    val PART = Part(
        5,
        Txt("Hợp âm trong giọng", "Harmony in a key"),
        Txt(
            "Gọi tên mọi hợp âm của một giọng, chơi các vòng hay gặp, nghe cadence, đọc lead sheet.",
            "Name every chord of a key, play the common progressions, hear cadences, read a lead sheet.",
        ),
        Band.HARMONY,
        null,
    )

    private val T44 = TimeSig.FOUR_FOUR

    private val L51 = Lesson(
        id = "5.1",
        title = Txt("Hợp âm trên từng bậc", "Diatonic chords and Roman numerals"),
        canDo = Txt(
            "Nói hợp âm của bất kỳ bậc nào trong giọng trưởng, bản ba nốt và bản 7.",
            "Name the chord on any degree of a major key, as a triad and as a 7th chord.",
        ),
        steps = listOf(
            Step(
                Txt("Chỉ dùng nốt của gam.", "Use only the notes of the scale."),
                Txt(
                    "Dựng hợp âm ba trên mỗi bậc của Đô trưởng: C E G, D F A, E G B, F A C, G B D, A C E, B D F.",
                    "Build a triad on each degree of C major: C E G, D F A, E G B, F A C, G B D, A C E, B D F.",
                ),
                figure = Figure.Staff(
                    "[C]C4+E4+G4:w [Dm]D4+F4+A4:w [Em]E4+G4+B4:w [F]F4+A4+C5:w [G]G4+B4+D5:w [Am]A4+C5+E5:w [Bdim]B4+D5+F5:w",
                ),
                listen = listOf(Listen(Txt("Nghe 7 hợp âm của Đô trưởng", "Hear the 7 chords of C major"), chords = "C | Dm | Em | F | G | Am | Bdim")),
            ),
            Step(
                Txt("Loại hợp âm tự hiện ra.", "The chord types appear by themselves."),
                Txt(
                    "Trưởng ở bậc 1, 4, 5; thứ ở bậc 2, 3, 6; giảm ở bậc 7. Đúng cho mọi giọng trưởng.",
                    "Major on degrees 1, 4, 5; minor on 2, 3, 6; diminished on 7. True in every major key.",
                ),
            ),
            Step(
                Txt("Số La Mã.", "Roman numerals."),
                Txt(
                    "Gọi hợp âm theo bậc: chữ hoa = trưởng (I IV V), chữ thường = thứ (ii iii vi), vii° = giảm. Người chơi bằng tai nói \"hợp âm 4\": đó là IV.",
                    "Name chords by degree: capitals = major (I IV V), lower case = minor (ii iii vi), vii° = diminished. When an ear player says \"the 4 chord\", that is IV.",
                ),
                figure = Figure.Staff(
                    "[I]C4+E4+G4:w [ii]D4+F4+A4:w [iii]E4+G4+B4:w [IV]F4+A4+C5:w [V]G4+B4+D5:w [vi]A4+C5+E5:w [vii°]B4+D5+F5:w",
                ),
                tryIt = TryIt(
                    Txt("Ở Đô trưởng, Am là hợp âm số mấy?", "In C major, which numeral is Am?"),
                    options = listOf(Txt("IV", "IV"), Txt("vi", "vi"), Txt("VI", "VI")),
                    answer = "1",
                    explain = Txt("A là bậc 6 và hợp âm thứ nên viết chữ thường: vi.", "A is degree 6 and the chord is minor, so it is written in lower case: vi."),
                ),
            ),
            Step(
                Txt("Bản 7.", "The 7th versions."),
                Txt(
                    "Thêm nốt 7, vẫn trong gam: Imaj7 ii7 iii7 IVmaj7 V7 vi7 viiø7 (ø = m7♭5). Trong Đô: Cmaj7 Dm7 Em7 Fmaj7 G7 Am7 Bm7♭5. Chỉ bậc 5 cho hợp âm 7 át.",
                    "Add the 7th, still from the scale: Imaj7 ii7 iii7 IVmaj7 V7 vi7 viiø7 (ø = m7♭5). In C: Cmaj7 Dm7 Em7 Fmaj7 G7 Am7 Bm7♭5. Only degree 5 gives a dominant 7th.",
                ),
                listen = listOf(Listen(Txt("Nghe 7 hợp âm 7 của Đô", "Hear the 7 seventh chords of C"), chords = "Cmaj7 | Dm7 | Em7 | Fmaj7 | G7 | Am7 | Bm7b5")),
            ),
        ),
        practice = listOf("FIND_NUMERAL"),
        needs = listOf("4.2", "3.4"),
        links = listOf("5.2", "6.1"),
    )

    private const val BEN_NUOC_C = "[C]E4:q G4:q C5:h | [G]D5:q C5:q B4:h | [Am]C5:q B4:q A4:h | [F]A4:q G4:q F4:h"
    private const val BEN_NUOC_G = "[G]B3:q D4:q G4:h | [D]A4:q G4:q F#4:h | [Em]G4:q F#4:q E4:h | [C]E4:q D4:q C4:h"

    private val L52 = Lesson(
        id = "5.2",
        title = Txt("Vòng I–V–vi–IV", "The I–V–vi–IV progression"),
        canDo = Txt(
            "Chơi I–V–vi–IV và I–vi–IV–V ở C, G, F và gọi tên từng hợp âm.",
            "Play I–V–vi–IV and I–vi–IV–V in C, G and F and name each chord.",
        ),
        steps = listOf(
            Step(
                Txt("Vòng hợp âm", "A progression"),
                Txt(
                    "là các hợp âm nối nhau theo thứ tự, thường mỗi hợp âm một ô, lặp lại.",
                    "is a set of chords played in order, usually one chord per bar, repeated.",
                ),
            ),
            Step(
                Txt("Vòng hay gặp nhất trong pop:", "The most common progression in pop:"),
                Txt(
                    "I–V–vi–IV (ở C: C G Am F). Họ hàng của nó: I–vi–IV–V (C Am F G).",
                    "I–V–vi–IV (in C: C G Am F). Its relative: I–vi–IV–V (C Am F G).",
                ),
                figure = Figure.Staff(BEN_NUOC_C, time = T44),
                listen = listOf(
                    Listen(Txt("\"Bến nước\" ở C", "\"Bến nước\" in C"), melody = BEN_NUOC_C, chords = "C | G | Am | F"),
                    Listen(Txt("I–vi–IV–V ở C", "I–vi–IV–V in C"), chords = "C | Am | F | G"),
                ),
            ),
            Step(
                Txt("Mỗi hợp âm có một việc.", "Each chord has a job."),
                Txt(
                    "I và vi là nhà (chủ). IV và ii là rời nhà (hạ át). V là muốn quay về (át).",
                    "I and vi are home (tonic). IV and ii leave home (subdominant). V wants to go back (dominant).",
                ),
            ),
            Step(
                Txt("Vì dùng số, vòng chơi được ở mọi giọng.", "Because it uses numbers, the progression works in every key."),
                Txt("Ở G: G D Em C.", "In G: G D Em C."),
                figure = Figure.Staff(BEN_NUOC_G, key = 1, time = T44),
                listen = listOf(Listen(Txt("\"Bến nước\" ở G", "\"Bến nước\" in G"), melody = BEN_NUOC_G, chords = "G | D | Em | C")),
            ),
        ),
        practice = listOf("PROG_PLAY"),
        needs = listOf("5.1"),
        links = listOf("5.3", "5.4", "5.5"),
        realPiano = Txt(
            "Chơi cả hai vòng ở C, G và F trên đàn thật, vừa chơi vừa gọi tên số.",
            "Play both progressions in C, G and F on a real piano, saying the numerals as you go.",
        ),
    )

    private val L53 = Lesson(
        id = "5.3",
        title = Txt("Câu kết (cadence)", "Cadences"),
        canDo = Txt(
            "Nghe một câu kết và nói: về nhà, kết nhẹ, lơ lửng, hay bất ngờ.",
            "Hear a cadence and say whether it goes home, ends softly, hangs, or surprises.",
        ),
        steps = listOf(
            Step(
                Txt("Hai hợp âm cuối quyết định.", "The last two chords decide."),
                Txt(
                    "Cadence (câu kết) là hai hợp âm cuối của một câu: chúng làm câu nghe xong hẳn hay còn tiếp.",
                    "A cadence is the last two chords of a phrase: they make it sound finished or still going.",
                ),
            ),
            Step(
                Txt("Về nhà.", "Going home."),
                Txt(
                    "V → I: xong hẳn (authentic). IV → I: kết nhẹ, như thở ra (plagal).",
                    "V → I: fully finished (authentic). IV → I: a soft ending, like breathing out (plagal).",
                ),
                figure = Figure.Staff("[C]E5:w [Am]E5:w [G]D5:w [C]C5:w", time = T44),
                listen = listOf(
                    Listen(Txt("Authentic: G → C", "Authentic: G → C"), melody = "E5:w E5:w D5:w C5:w", chords = "C | Am | G | C"),
                    Listen(Txt("Plagal: F → C", "Plagal: F → C"), melody = "E5:w E5:w F5:w E5:w", chords = "C | Am | F | C"),
                ),
            ),
            Step(
                Txt("Chưa về.", "Not home yet."),
                Txt(
                    "Dừng ở V: lơ lửng, câu còn tiếp (half). V → vi: tưởng về mà không, bất ngờ (deceptive).",
                    "Stopping on V: it hangs, the phrase goes on (half). V → vi: it seems to go home but doesn't, a surprise (deceptive).",
                ),
                listen = listOf(
                    Listen(Txt("Half: F → G", "Half: F → G"), melody = "E5:w E5:w F5:w D5:w", chords = "C | Am | F | G"),
                    Listen(Txt("Deceptive: G → Am", "Deceptive: G → Am"), melody = "E5:w E5:w D5:w C5:w", chords = "C | Am | G | Am"),
                ),
                tryIt = TryIt(
                    Txt("Câu dừng ở V. Đó là câu kết gì?", "The phrase stops on V. Which cadence is it?"),
                    options = listOf(Txt("Authentic", "Authentic"), Txt("Plagal", "Plagal"), Txt("Half", "Half"), Txt("Deceptive", "Deceptive")),
                    answer = "2",
                    explain = Txt("Dừng ở V là chưa về nhà: câu lơ lửng, đó là half cadence.", "Stopping on V means not home yet: the phrase hangs, a half cadence."),
                ),
            ),
            Step(
                Txt("Nghe bass.", "Listen to the bass."),
                Txt(
                    "V → I: bass xuống quãng 5 (G → C). V → vi: bass lên một bước (G → A). Authentic và deceptive ở trên có cùng giai điệu: chỉ bass phân biệt chúng.",
                    "V → I: the bass falls a 5th (G → C). V → vi: the bass rises one step (G → A). The authentic and deceptive endings above share the same top line: only the bass tells them apart.",
                ),
                figure = Figure.Staff("[G]G2:h [C]C2:h | [G]G2:h [Am]A2:h", clef = Clef.BASS, time = T44),
                listen = listOf(
                    Listen(Txt("Bass G → C", "Bass G → C"), melody = "G2:h C2:h"),
                    Listen(Txt("Bass G → A", "Bass G → A"), melody = "G2:h A2:h"),
                ),
            ),
        ),
        practice = listOf("EAR_CADENCE"),
        needs = listOf("5.2"),
        links = listOf("5.6", "7.6"),
    )

    private val L54 = Lesson(
        id = "5.4",
        title = Txt("Giai điệu và hợp âm", "Melody over chords"),
        canDo = Txt(
            "Nói một ô giai điệu hợp với hợp âm nào, nhìn nốt ở phách mạnh.",
            "Say which chord fits a bar of melody by looking at the notes on the strong beats.",
        ),
        steps = listOf(
            Step(
                Txt("Phách mạnh mang nốt hợp âm.", "Strong beats carry chord tones."),
                Txt(
                    "Ở phách 1 và 3, giai điệu gần như luôn đặt nốt của hợp âm đang vang (Bài 2.6).",
                    "On beats 1 and 3, the melody almost always puts a note of the chord that is sounding (Lesson 2.6).",
                ),
                figure = Figure.Staff("[C]E4:q F4:q G4:q E4:q", time = T44),
                listen = listOf(Listen(Txt("Giai điệu trên C", "Melody over C"), melody = "E4:q F4:q G4:q E4:q", chords = "C")),
            ),
            Step(
                Txt("Nốt giữa.", "Notes in between."),
                Txt(
                    "Nốt ở phách yếu có thể là nốt hợp âm, nốt lướt (đi bước giữa hai nốt hợp âm, cùng hướng) hay nốt thêu (bước ra rồi bước về đúng nốt cũ). Ở ô trên: E và G ở phách 1, 3 là nốt hợp âm, F là nốt lướt.",
                    "A note on a weak beat can be a chord tone, a passing note (a step between two chord tones, in the same direction) or a neighbour note (a step away and back to the same note). In the bar above: E and G on beats 1 and 3 are chord tones, F is a passing note.",
                ),
            ),
            Step(
                Txt("Cách nhận.", "How to tell."),
                Txt(
                    "Muốn biết một ô hợp với hợp âm nào: nhìn nốt ở phách 1 và 3, chúng gần như đánh vần hợp âm.",
                    "To find which chord fits a bar: look at the notes on beats 1 and 3, they almost spell the chord.",
                ),
                figure = Figure.Staff("[F]F4:q G4:q A4:q C5:q", time = T44),
                listen = listOf(Listen(Txt("Cùng nhịp, trên F", "Same rhythm, over F"), melody = "F4:q G4:q A4:q C5:q", chords = "F")),
                tryIt = TryIt(
                    Txt("Ô này hợp với hợp âm nào?", "Which chord fits this bar?"),
                    options = listOf(Txt("C", "C"), Txt("G", "G"), Txt("Am", "Am")),
                    answer = "1",
                    figure = Figure.Staff("G4:q A4:q B4:q G4:q", time = T44),
                    explain = Txt("Phách 1 và 3 là G và B, nốt của G; A là nốt lướt.", "Beats 1 and 3 are G and B, notes of G; A is a passing note."),
                ),
            ),
        ),
        practice = listOf("CHORD_FOR_MELODY"),
        needs = listOf("5.2", "2.6"),
        links = listOf("5.8"),
    )

    private val L55 = Lesson(
        id = "5.5",
        title = Txt("Nối hợp âm mượt (voice leading)", "Voice leading"),
        canDo = Txt(
            "Chuyển C → Am → F → G mà tay dời ít nhất.",
            "Move through C → Am → F → G with the least hand movement.",
        ),
        steps = listOf(
            Step(
                Txt("Tay không cần nhảy.", "The hand doesn't need to jump."),
                Txt(
                    "Khi đổi hợp âm: giữ lại nốt chung, các nốt khác đi tới nốt gần nhất. Cách nối như vậy gọi là voice leading.",
                    "When the chord changes: keep the common notes, move the others to the nearest note. Connecting chords this way is called voice leading.",
                ),
            ),
            Step(
                Txt("Từng bước.", "Step by step."),
                Txt(
                    "C (C E G) → Am (C E A): giữ C và E, chỉ G lên A. Am → F (C F A): giữ C và A, E lên F. F → G: không có nốt chung, mỗi nốt đi tới nốt gần nhất: B D G.",
                    "C (C E G) → Am (C E A): keep C and E, only G moves up to A. Am → F (C F A): keep C and A, E moves up to F. F → G: no common notes, each note goes to the nearest one: B D G.",
                ),
                figure = Figure.Staff("[C]C4+E4+G4:w [Am]C4+E4+A4:w [F]C4+F4+A4:w [G]B3+D4+G4:w", time = T44),
                listen = listOf(Listen(Txt("Tay phải nối mượt", "Smooth right hand"), melody = "C4+E4+G4:w C4+E4+A4:w C4+F4+A4:w B3+D4+G4:w")),
            ),
            Step(
                Txt("Thế đảo làm việc này.", "Inversions do this job."),
                Txt(
                    "Các hợp âm sau không còn ở thế gốc (Bài 3.6) nhưng nghe liền mạch.",
                    "The later chords are no longer in root position (Lesson 3.6) but they sound connected.",
                ),
            ),
            Step(
                Txt("Bass cũng đi liền.", "The bass moves smoothly too."),
                Txt(
                    "C | G/B | Am | F: bass đi bước C B A, rồi xuống quãng 3 tới F.",
                    "C | G/B | Am | F: the bass steps down C B A, then drops a 3rd to F.",
                ),
                figure = Figure.Staff("[C]C3:w [G/B]B2:w [Am]A2:w [F]F2:w", clef = Clef.BASS, time = T44),
                listen = listOf(Listen(Txt("Bass C B A F", "Bass C B A F"), chords = "C | G/B | Am | F")),
            ),
        ),
        practice = listOf("NEAREST_VOICING"),
        needs = listOf("5.2", "3.6"),
        links = listOf("5.6", "7.7"),
        realPiano = Txt(
            "Trên đàn thật, chơi C → Am → F → G và để ý ngón nào đứng yên.",
            "On a real piano, play C → Am → F → G and notice which fingers stay still.",
        ),
    )

    private val L56 = Lesson(
        id = "5.6",
        title = Txt("ii–V–I", "The ii–V–I"),
        canDo = Txt(
            "Chơi Dm7 – G7 – Cmaj7 ở C, F, B♭, G và chỉ ra nốt 3, 7 dịch nửa cung.",
            "Play Dm7 – G7 – Cmaj7 in C, F, B♭ and G and point out the 3rds and 7ths moving by a half step.",
        ),
        steps = listOf(
            Step(
                Txt("Câu kết của jazz.", "The jazz cadence."),
                Txt(
                    "ii7 → V7 → Imaj7 (Dm7 → G7 → Cmaj7): rời nhà, muốn về, về nhà.",
                    "ii7 → V7 → Imaj7 (Dm7 → G7 → Cmaj7): leave home, want to go back, home.",
                ),
                listen = listOf(Listen(Txt("Nghe ii–V–I ở C", "Hear ii–V–I in C"), chords = "Dm7 | G7 | Cmaj7 | Cmaj7")),
            ),
            Step(
                Txt("Guide tones.", "Guide tones."),
                Txt(
                    "Nốt 3 và 7 của mỗi hợp âm nói lên loại hợp âm. Nghe chúng nối nhau: 7 của Dm7 (C) xuống nửa cung thành 3 của G7 (B); 7 của G7 (F) xuống nửa cung thành 3 của Cmaj7 (E).",
                    "The 3rd and 7th of each chord tell its type. Hear them connect: the 7th of Dm7 (C) falls a half step to the 3rd of G7 (B); the 7th of G7 (F) falls a half step to the 3rd of Cmaj7 (E).",
                ),
                figure = Figure.Staff("[Dm7]F4+C5:w [G7]F4+B4:w [Cmaj7]E4+B4:w [Cmaj7]E4+B4:w", time = T44),
                listen = listOf(Listen(Txt("Chỉ guide tones", "Guide tones only"), melody = "F4+C5:w F4+B4:w E4+B4:w E4+B4:w")),
            ),
            Step(
                Txt("Vì sao V7 muốn về.", "Why V7 wants to go home."),
                Txt(
                    "B và F trong G7 cách nhau một tritone (Bài 3.1). Tritone này tan ra khi B lên C và F xuống E.",
                    "B and F in G7 are a tritone apart (Lesson 3.1). The tritone resolves when B rises to C and F falls to E.",
                ),
                figure = Figure.Keys(marked = listOf("F4", "B4"), labels = mapOf("F4" to "7", "B4" to "3"), low = "C4"),
                listen = listOf(Listen(Txt("Tritone tan ra", "The tritone resolves"), melody = "F4+B4:h E4+C5:h")),
            ),
            Step(
                Txt("Bấm gọn (shell).", "Shell voicings."),
                Txt(
                    "Tay trái nốt gốc, tay phải chỉ 3 và 7.",
                    "Left hand plays the root, right hand only the 3rd and 7th.",
                ),
                figure = Figure.Staff("[Dm7]D3:w [G7]G2:w [Cmaj7]C3:w [Cmaj7]C3:w", clef = Clef.BASS, time = T44),
                listen = listOf(Listen(Txt("Shell hai tay", "Shells, both hands"), melody = "D3+F4+C5:w G2+F4+B4:w C3+E4+B4:w C3+E4+B4:w")),
            ),
        ),
        practice = listOf("PROG_PLAY"),
        needs = listOf("5.5"),
        links = listOf("6.7", "7.6", "7.7"),
        realPiano = Txt(
            "Chơi shell ii–V–I ở C, F, B♭ và G trên đàn thật.",
            "Play the ii–V–I shells in C, F, B♭ and G on a real piano.",
        ),
    )

    private val L57 = Lesson(
        id = "5.7",
        title = Txt("Vòng giọng thứ", "Minor-key progressions"),
        canDo = Txt(
            "Chơi i–♭VI–♭VII–i và iiø7–V7–i ở La thứ và Rê thứ.",
            "Play i–♭VI–♭VII–i and iiø7–V7–i in A minor and D minor.",
        ),
        steps = listOf(
            Step(
                Txt("Hợp âm của gam thứ.", "The chords of the minor scale."),
                Txt(
                    "Trên La thứ tự nhiên: i ii° ♭III iv v ♭VI ♭VII (Am Bdim C Dm Em F G). Bản 7: i7 iiø7 ♭IIImaj7 iv7 v7 ♭VImaj7 ♭VII7.",
                    "On A natural minor: i ii° ♭III iv v ♭VI ♭VII (Am Bdim C Dm Em F G). As 7ths: i7 iiø7 ♭IIImaj7 iv7 v7 ♭VImaj7 ♭VII7.",
                ),
                figure = Figure.Staff(
                    "[Am]A3+C4+E4:w [Bdim]B3+D4+F4:w [C]C4+E4+G4:w [Dm]D4+F4+A4:w [Em]E4+G4+B4:w [F]F4+A4+C5:w [G]G4+B4+D5:w",
                ),
                listen = listOf(Listen(Txt("Nghe 7 hợp âm của La thứ", "Hear the 7 chords of A minor"), chords = "Am | Bdim | C | Dm | Em | F | G")),
            ),
            Step(
                Txt("Vòng thứ hay gặp:", "A common minor progression:"),
                Txt("i–♭VI–♭VII–i (Am F G Am).", "i–♭VI–♭VII–i (Am F G Am)."),
                listen = listOf(Listen(Txt("i–♭VI–♭VII–i ở La thứ", "i–♭VI–♭VII–i in A minor"), chords = "Am | F | G | Am")),
            ),
            Step(
                Txt("Mượn V7.", "Borrowing V7."),
                Txt(
                    "Hợp âm v (Em) yếu, không kéo về nhà. Người ta nâng bậc 7 (G thành G♯) để có V7 = E7: iiø7–V7–i (Bm7♭5 E7 Am) là ii–V–I của giọng thứ. Gam có bậc 7 nâng gọi là thứ hoà âm (harmonic minor); ở đây chỉ cần biết nó tồn tại.",
                    "The v chord (Em) is weak and doesn't pull home. So degree 7 is raised (G becomes G♯) to get V7 = E7: iiø7–V7–i (Bm7♭5 E7 Am) is the minor-key ii–V–I. The scale with a raised 7th is called harmonic minor; for now it is enough to know it exists.",
                ),
                figure = Figure.Keys(marked = listOf("E4", "G#4", "B4", "D5"), labels = mapOf("E4" to "1", "G#4" to "3", "B4" to "5", "D5" to "7"), low = "C4"),
                listen = listOf(Listen(Txt("iiø7–V7–i ở La thứ", "iiø7–V7–i in A minor"), chords = "Bm7b5 | E7 | Am | Am")),
                tryIt = TryIt(
                    Txt("Trong E7 của La thứ, nốt 3 là gì?", "In A minor's E7, what is the 3rd?"),
                    answer = "G#4",
                    figure = Figure.Keys(low = "C4"),
                    explain = Txt("Bậc 7 G được nâng thành G♯, nên E7 là E G♯ B D.", "Degree 7, G, is raised to G♯, so E7 is E G♯ B D."),
                ),
            ),
            Step(
                Txt("Liên kết với tension.", "The link to tensions."),
                Txt(
                    "♭9 và ♭13 của G7 (A♭, E♭) là nốt của Đô thứ, nên G7♭9 về Cm rất tự nhiên; về C trưởng cũng được (Bài 7.6).",
                    "The ♭9 and ♭13 of G7 (A♭, E♭) are notes of C minor, so G7♭9 resolves to Cm very naturally; it can resolve to C major too (Lesson 7.6).",
                ),
                listen = listOf(Listen(Txt("G7♭9 → Cm", "G7♭9 → Cm"), melody = "G2+B3+D4+F4+Ab4:w C3+Eb4+G4+C5:w")),
            ),
        ),
        practice = listOf("FIND_NUMERAL", "PROG_PLAY"),
        needs = listOf("5.6", "4.5"),
        links = listOf("6.6", "7.6"),
        realPiano = Txt(
            "Chơi cả hai vòng ở La thứ và Rê thứ trên đàn thật (Rê thứ: Dm B♭ C Dm; Em7♭5 A7 Dm).",
            "Play both progressions in A minor and D minor on a real piano (D minor: Dm B♭ C Dm; Em7♭5 A7 Dm).",
        ),
    )

    private const val LEAD = "[F]A4:q G4:q F4:q A4:q | [Dm]A4:q Bb4:q A4:h | [Bb]D5:q C5:q Bb4:q D5:q | [C]C5:q Bb4:q [F]A4:h"

    private val L58 = Lesson(
        id = "5.8",
        title = Txt("Đọc lead sheet", "Reading a lead sheet"),
        canDo = Txt(
            "Đọc một câu 4 ô có ký hiệu hợp âm: bấm giai điệu và nốt gốc của từng hợp âm.",
            "Read a 4-bar phrase with chord symbols: play the melody and the root of each chord.",
        ),
        steps = listOf(
            Step(
                Txt("Lead sheet", "A lead sheet"),
                Txt(
                    "= một dòng giai điệu + ký hiệu hợp âm phía trên. Đây là thứ người chơi thật hay đọc nhất.",
                    "= one line of melody + chord symbols above it. It is what real players read most.",
                ),
                figure = Figure.Staff(LEAD, key = -1, time = T44),
                listen = listOf(Listen(Txt("Nghe giai điệu", "Hear the melody"), melody = LEAD)),
            ),
            Step(
                Txt("Thứ tự đọc.", "The reading order."),
                Txt(
                    "Hoá biểu → giọng. Nhìn hợp âm từng ô. Đọc giai điệu, nhớ nốt ở phách mạnh là nốt hợp âm.",
                    "Key signature → key. Look at each bar's chord. Read the melody, remembering that strong-beat notes are chord tones.",
                ),
                tryIt = TryIt(
                    Txt("Một giáng ở hoá biểu: giọng gì?", "One flat in the key signature: which key?"),
                    options = listOf(Txt("Đô trưởng", "C major"), Txt("Fa trưởng", "F major"), Txt("Sol trưởng", "G major")),
                    answer = "1",
                    explain = Txt("Một giáng (B♭) là hoá biểu của Fa trưởng.", "One flat (B♭) is the key signature of F major."),
                ),
            ),
            Step(
                Txt("Hai tay.", "Two hands."),
                Txt(
                    "Tay trái chỉ cần nốt gốc mỗi khi hợp âm đổi; tay phải đọc giai điệu.",
                    "The left hand only needs the root each time the chord changes; the right hand reads the melody.",
                ),
                figure = Figure.Staff("[F]F3:w | [Dm]D3:w | [Bb]Bb2:w | [C]C3:h [F]F3:h", clef = Clef.BASS, key = -1, time = T44),
                listen = listOf(
                    Listen(
                        Txt("Hai tay: giai điệu + nốt gốc", "Both hands: melody + roots"),
                        melody = "F3+A4:q G4:q F4:q A4:q | D3+A4:q Bb4:q A4:h | Bb2+D5:q C5:q Bb4:q D5:q | C3+C5:q Bb4:q F3+A4:h",
                    ),
                ),
            ),
        ),
        practice = listOf("LEAD_SHEET"),
        needs = listOf("5.4", "4.6"),
        links = listOf("5.2"),
        realPiano = Txt(
            "Đọc câu này hai tay trên đàn thật.",
            "Read this phrase with both hands on a real piano.",
        ),
    )

    val LESSONS: List<Lesson> = listOf(L51, L52, L53, L54, L55, L56, L57, L58)
}
