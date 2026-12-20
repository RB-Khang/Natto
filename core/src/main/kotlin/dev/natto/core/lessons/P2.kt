package dev.natto.core.lessons

import dev.natto.core.*

/** Part 2 of the theory base (docs/design/v2/CURRICULUM.md): rhythm and meter, plus 2.8 swing. */
object P2 {
    private val T44 = TimeSig.FOUR_FOUR
    private val T34 = TimeSig.THREE_FOUR

    val PART = Part(
        2,
        Txt("Nhịp & phách", "Rhythm and meter"),
        Txt(
            "Đếm và gõ mọi ô nhịp có nốt đen, trắng, móc đơn, dấu lặng, chấm dôi, dấu nối và đảo phách đơn giản trong 4/4 và 3/4, rồi đọc cao độ và nhịp cùng lúc.",
            "Count and tap any bar of quarters, halves, eighths, rests, dots, ties and simple syncopation in 4/4 and 3/4, then read pitch and rhythm together.",
        ),
        Band.READING,
        startNote = Txt("Học song song với Phần 1 được", "Can be learned alongside Part 1"),
    )

    val LESSONS: List<Lesson> = listOf(
        Lesson(
            id = "2.1",
            title = Txt("Phách, ô nhịp, số chỉ nhịp", "Beat, bar and time signature"),
            canDo = Txt("Giữ phách đều và gõ đúng nốt tròn, trắng, đen trong 4/4.", "Keep a steady beat and tap whole, half and quarter notes in 4/4."),
            steps = listOf(
                Step(
                    Txt("Phách là nhịp tim của bài.", "The beat is the heartbeat of the music."),
                    Txt(
                        "Khi bạn nhún chân theo nhạc, mỗi cái nhún là một phách. Phách đều, không nhanh dần, không chậm dần.",
                        "When you tap your foot to music, each tap is a beat. The beat is steady: it doesn't speed up or slow down.",
                    ),
                    listen = listOf(Listen(Txt("Nghe phách đều", "Hear a steady beat"), melody = "R:w R:w", clicks = true)),
                ),
                Step(
                    Txt("Ô nhịp gom phách thành nhóm.", "Bars group beats."),
                    Txt(
                        "Vạch dọc trên khuông là vạch nhịp; giữa hai vạch là một ô nhịp. 4/4 ở đầu bài: số trên = 4 phách mỗi ô, số dưới = nốt đen là một phách.",
                        "A vertical line on the staff is a barline; between two barlines is a bar. 4/4 at the start: the top number = 4 beats per bar, the bottom number = a quarter note gets one beat.",
                    ),
                    figure = Figure.Staff("B4:q B4:q B4:q B4:q | B4:q B4:q B4:q B4:q", time = T44),
                ),
                Step(
                    Txt("Ba trường độ đầu tiên.", "The first three note values."),
                    Txt(
                        "Nốt đen = 1 phách. Nốt trắng (đầu rỗng, có đuôi) = 2 phách. Nốt tròn (đầu rỗng, không đuôi) = 4 phách, cả ô. Đếm to \"1 2 3 4\" và gõ khi nốt bắt đầu, giữ cho đến hết.",
                        "A quarter note = 1 beat. A half note (hollow head with a stem) = 2 beats. A whole note (hollow head, no stem) = 4 beats, the whole bar. Count \"1 2 3 4\" aloud and tap when each note starts, holding it to the end.",
                    ),
                    figure = Figure.Staff("B4:q B4:q B4:q B4:q | B4:h B4:h | B4:q B4:q B4:h | B4:w", time = T44),
                    listen = listOf(Listen(Txt("Nghe với máy đếm nhịp", "Hear it with the click"), melody = "B4:q B4:q B4:q B4:q B4:h B4:h B4:q B4:q B4:h B4:w", clicks = true)),
                    tryIt = TryIt(
                        Txt("Ô này (đen, đen, trắng) gõ mấy lần?", "How many taps in this bar (quarter, quarter, half)?"),
                        options = listOf(Txt("2", "2"), Txt("3", "3"), Txt("4", "4")),
                        answer = "1",
                        figure = Figure.Staff("B4:q B4:q B4:h", time = T44),
                        explain = Txt("Gõ khi mỗi nốt bắt đầu: 3 nốt là 3 lần; nốt trắng giữ qua phách 4.", "Tap when each note starts: 3 notes, 3 taps; the half note holds through beat 4."),
                    ),
                ),
            ),
            practice = listOf("TAP_LONG"),
            links = listOf("2.2"),
        ),
        Lesson(
            id = "2.2",
            title = Txt("Móc đơn: chia đôi phách", "Eighth notes"),
            canDo = Txt("Gõ đúng cặp móc đơn và đếm \"1 và 2 và\".", "Tap pairs of eighth notes and count \"1 and 2 and\"."),
            steps = listOf(
                Step(
                    Txt("Chia đôi.", "Split in two."),
                    Txt(
                        "Một phách chia làm hai được hai nốt móc đơn, mỗi nốt nửa phách. Hai móc đơn đứng cạnh nhau được nối bằng một gạch nối cho dễ nhìn.",
                        "One beat split in two gives two eighth notes, half a beat each. Two eighths side by side are joined by a beam so they are easy to see.",
                    ),
                    figure = Figure.Staff("B4:q B4:e B4:e B4:q B4:e B4:e", time = T44),
                ),
                Step(
                    Txt("Đếm \"và\".", "Count \"and\"."),
                    Txt(
                        "Đếm \"1 và 2 và 3 và 4 và\". Phách rơi vào số, nửa sau rơi vào \"và\". Gạch nối không vắt qua giữa phách 2 và 3 trong 4/4, để mắt luôn thấy giữa ô. Ví dụ đếm: 1 | 2 và | 3 | 4 và || 1 và 2 và | 3 4.",
                        "Count \"1 and 2 and 3 and 4 and\". The beat falls on the number, the second half on \"and\". In 4/4 a beam never crosses the middle between beats 2 and 3, so the eye always sees the middle of the bar. The example counts: 1 | 2 and | 3 | 4 and || 1 and 2 and | 3 4.",
                    ),
                    figure = Figure.Staff("B4:q B4:e B4:e B4:q B4:e B4:e | B4:e B4:e B4:e B4:e B4:h", time = T44),
                    listen = listOf(Listen(Txt("Nghe với máy đếm nhịp", "Hear it with the click"), melody = "B4:q B4:e B4:e B4:q B4:e B4:e B4:e B4:e B4:e B4:e B4:h", clicks = true)),
                    tryIt = TryIt(
                        Txt("Nốt móc đơn thứ hai của một cặp rơi vào đâu?", "Where does the second eighth of a pair fall?"),
                        options = listOf(Txt("Vào số phách", "On the beat number"), Txt("Vào \"và\"", "On \"and\""), Txt("Vào phách sau", "On the next beat")),
                        answer = "1",
                        explain = Txt("Cặp móc đơn chia một phách: nốt đầu vào số, nốt sau vào \"và\".", "A pair splits one beat: the first on the number, the second on \"and\"."),
                    ),
                ),
            ),
            practice = listOf("TAP_EIGHTHS"),
            needs = listOf("2.1"),
            links = listOf("2.6"),
        ),
        Lesson(
            id = "2.3",
            title = Txt("Dấu lặng", "Rests"),
            canDo = Txt("Nghỉ đúng độ dài, không gõ, và vẫn giữ phách.", "Rest for the right length, without tapping, and keep the beat."),
            steps = listOf(
                Step(
                    Txt("Im lặng cũng có trường độ.", "Silence has a length too."),
                    Txt(
                        "Mỗi trường độ có một dấu lặng dài bằng nó: lặng tròn (khối treo dưới dòng 4), lặng trắng (khối đặt trên dòng 3), lặng đen (nét gấp khúc), lặng móc đơn (giống số 7).",
                        "Every note value has a rest of the same length: the whole rest (a block hanging from line 4), the half rest (a block sitting on line 3), the quarter rest (a zigzag), the eighth rest (like a 7).",
                    ),
                    figure = Figure.Staff("R:w | R:h R:h | R:q R:q R:e R:e R:q", time = T44),
                ),
                Step(
                    Txt("Vẫn đếm trong đầu.", "Keep counting in your head."),
                    Txt(
                        "Lặng không phải là dừng bài: phách vẫn chạy. Đếm thầm phách lặng, gõ lại đúng phách sau.",
                        "A rest doesn't stop the music: the beat keeps going. Count the rest silently and tap again right on the next beat.",
                    ),
                    figure = Figure.Staff("B4:q R:q B4:q R:q | B4:e B4:e R:q B4:h | R:e B4:e B4:q B4:q R:q", time = T44),
                    listen = listOf(Listen(Txt("Nghe với máy đếm nhịp", "Hear it with the click"), melody = "B4:q R:q B4:q R:q B4:e B4:e R:q B4:h R:e B4:e B4:q B4:q R:q", clicks = true)),
                    tryIt = TryIt(
                        Txt("Ô cuối bắt đầu bằng lặng móc đơn. Nốt đầu tiên rơi vào đâu?", "The last bar starts with an eighth rest. Where does the first note fall?"),
                        options = listOf(Txt("Phách 1", "Beat 1"), Txt("\"Và\" của phách 1", "The \"and\" of beat 1"), Txt("Phách 2", "Beat 2")),
                        answer = "1",
                        figure = Figure.Staff("R:e B4:e B4:q B4:q R:q", time = T44),
                        explain = Txt("Lặng móc đơn chiếm nửa đầu phách 1, nên nốt vào ở \"và\".", "The eighth rest takes the first half of beat 1, so the note comes on \"and\"."),
                    ),
                ),
            ),
            practice = listOf("TAP_RESTS"),
            needs = listOf("2.2"),
            links = listOf("2.6"),
        ),
        Lesson(
            id = "2.4",
            title = Txt("Chấm dôi và dấu nối", "Dots and ties"),
            canDo = Txt(
                "Gõ nốt đen chấm dôi + móc đơn, nốt trắng chấm dôi, và nốt nối qua phách.",
                "Tap a dotted quarter + eighth, a dotted half, and a note tied across a beat.",
            ),
            steps = listOf(
                Step(
                    Txt("Chấm dôi cộng thêm một nửa.", "A dot adds half."),
                    Txt(
                        "Chấm sau nốt = dài thêm nửa chính nó. Trắng chấm dôi = 2 + 1 = 3 phách. Đen chấm dôi = 1 + ½ = 1½ phách, gần như luôn đi với một móc đơn sau để tròn 2 phách.",
                        "A dot after a note makes it half again as long. A dotted half = 2 + 1 = 3 beats. A dotted quarter = 1 + ½ = 1½ beats, almost always followed by an eighth to make 2 beats.",
                    ),
                    figure = Figure.Staff("B4:q. B4:e B4:q B4:q | B4:h. B4:q", time = T44),
                    listen = listOf(Listen(Txt("Nghe với máy đếm nhịp", "Hear it with the click"), melody = "B4:q. B4:e B4:q B4:q B4:h. B4:q", clicks = true)),
                ),
                Step(
                    Txt("Dấu nối gộp hai nốt cùng cao độ.", "A tie joins two notes of the same pitch."),
                    Txt(
                        "Một đường cong nối hai nốt cùng một nốt = bấm một lần, giữ cho cả hai. (Đường cong nối hai nốt khác nhau là luyến, chuyện khác.)",
                        "A curve joining two of the same note = play once, hold for both. (A curve joining two different notes is a slur, another matter.)",
                    ),
                    figure = Figure.Staff("B4:q~ B4:e B4:e B4:h", time = T44),
                    tryIt = TryIt(
                        Txt("Ô này gõ mấy lần?", "How many taps in this bar?"),
                        options = listOf(Txt("2", "2"), Txt("3", "3"), Txt("4", "4")),
                        answer = "1",
                        figure = Figure.Staff("B4:q~ B4:e B4:e B4:h", time = T44),
                        explain = Txt("Hai nốt nối là một lần bấm; thêm móc đơn và nốt trắng: 3 lần.", "The two tied notes are one tap; plus the eighth and the half: 3 taps."),
                    ),
                ),
                Step(
                    Txt("Hai cách viết, một âm thanh.", "Two spellings, one sound."),
                    Txt(
                        "Đen chấm dôi + móc đơn và đen nối móc đơn + móc đơn nghe giống hệt nhau. Dấu nối dùng khi nốt phải vắt qua giữa ô, nơi chấm dôi sẽ che mất phách 3.",
                        "A dotted quarter + eighth and a quarter tied to an eighth + eighth sound exactly the same. A tie is used when a note must cross the middle of the bar, where a dot would hide beat 3.",
                    ),
                    figure = Figure.Staff("B4:q. B4:e B4:q B4:q | B4:q~ B4:e B4:e B4:q B4:q", time = T44),
                    listen = listOf(Listen(Txt("Cùng một âm thanh", "The same sound"), melody = "B4:q. B4:e B4:q B4:q B4:q~ B4:e B4:e B4:q B4:q", clicks = true)),
                ),
            ),
            practice = listOf("TAP_DOTS_TIES", "VALUES"),
            needs = listOf("2.3"),
            links = listOf("2.5", "2.6", "2.7"),
        ),
        Lesson(
            id = "2.5",
            title = Txt("Nhịp 3/4", "Three-four time"),
            canDo = Txt("Đếm và gõ ô 3 phách, nghe được phách 1 nặng.", "Count and tap bars of 3 beats, and hear the heavy beat 1."),
            steps = listOf(
                Step(
                    Txt("Ba phách một ô.", "Three beats a bar."),
                    Txt(
                        "3/4 = ba phách đen mỗi ô, đếm \"1 2 3\". Một nốt kín cả ô là trắng chấm dôi, vì nốt tròn (4 phách) không vừa.",
                        "3/4 = three quarter-note beats per bar, counted \"1 2 3\". A note filling the whole bar is a dotted half, because a whole note (4 beats) doesn't fit.",
                    ),
                    figure = Figure.Staff("E4:q F4:q G4:q | A4:h G4:q | F4:e E4:e D4:q E4:q | C4:h.", time = T34),
                    listen = listOf(Listen(Txt("Nghe giai điệu 3/4", "Hear the 3/4 tune"), melody = "E4:q F4:q G4:q A4:h G4:q F4:e E4:e D4:q E4:q C4:h.")),
                    tryIt = TryIt(
                        Txt("Nốt nào lấp kín một ô 3/4?", "Which note fills a whole 3/4 bar?"),
                        options = listOf(Txt("Nốt tròn", "Whole note"), Txt("Trắng chấm dôi", "Dotted half"), Txt("Nốt trắng", "Half note")),
                        answer = "1",
                        explain = Txt("Trắng chấm dôi = 2 + 1 = 3 phách, vừa đúng một ô.", "A dotted half = 2 + 1 = 3 beats, exactly one bar."),
                    ),
                ),
                Step(
                    Txt("Cảm giác đung đưa.", "A swaying feel."),
                    Txt(
                        "Phách 1 nặng, 2 và 3 nhẹ: nhịp của valse, của nhiều bài ballad 3 phách.",
                        "Beat 1 heavy, 2 and 3 light: the beat of the waltz and of many ballads in three.",
                    ),
                    figure = Figure.Staff("C3:q E3+G3:q E3+G3:q | C3:q E3+G3:q E3+G3:q", clef = Clef.BASS, time = T34),
                    listen = listOf(
                        Listen(
                            Txt("Tay trái \"um-pa-pa\"", "Left hand \"oom-pah-pah\""),
                            melody = "C3:q E3+G3:q E3+G3:q C3:q E3+G3:q E3+G3:q G2:q F3+B3:q F3+B3:q C3:q E3+G3:q E3+G3:q",
                        ),
                    ),
                ),
            ),
            practice = listOf("TAP_THREE"),
            needs = listOf("2.4"),
            links = listOf("5.2"),
        ),
        Lesson(
            id = "2.6",
            title = Txt("Phách mạnh, phách yếu, đảo phách", "Strong and weak beats, syncopation"),
            canDo = Txt(
                "Nói phách nào mạnh trong 4/4, và gõ đúng một nốt \"đẩy\" (vào trước phách).",
                "Say which beats are strong in 4/4, and tap a \"pushed\" note (one that comes before the beat).",
            ),
            steps = listOf(
                Step(
                    Txt("Không phải phách nào cũng bằng nhau.", "Not all beats are equal."),
                    Txt(
                        "Trong 4/4: phách 1 mạnh nhất, phách 3 mạnh vừa, 2 và 4 yếu. Các \"và\" còn yếu hơn. Hợp âm thường đổi trên phách 1 (hay 3), giai điệu đặt nốt quan trọng ở đó (Bài 5.4 dùng điều này).",
                        "In 4/4: beat 1 is the strongest, beat 3 medium, 2 and 4 weak. The \"ands\" are weaker still. Chords usually change on beat 1 (or 3), and the melody puts its important notes there (Lesson 5.4 uses this).",
                    ),
                    tryIt = TryIt(
                        Txt("Phách nào mạnh nhất trong 4/4?", "Which beat is strongest in 4/4?"),
                        options = listOf(Txt("Phách 1", "Beat 1"), Txt("Phách 2", "Beat 2"), Txt("Phách 4", "Beat 4")),
                        answer = "0",
                        explain = Txt("Phách 1 mạnh nhất, phách 3 mạnh vừa, 2 và 4 yếu.", "Beat 1 is strongest, beat 3 medium, 2 and 4 weak."),
                    ),
                ),
                Step(
                    Txt(
                        "Đảo phách là khi nốt bắt đầu ở chỗ yếu rồi giữ qua chỗ mạnh.",
                        "Syncopation is a note that starts on a weak spot and holds through a strong one.",
                    ),
                    Txt(
                        "Hay gặp nhất: nốt vào ở \"và\" của phách 4, nối sang phách 1 ô sau. Tai nghe như hợp âm đến sớm nửa phách, gọi là push.",
                        "The most common: a note comes in on the \"and\" of beat 4 and is tied into beat 1 of the next bar. The ear hears the chord arrive half a beat early; this is called a push.",
                    ),
                    figure = Figure.Staff("[C]E4:q G4:q C5:q G4:e [F]A4:e~ | A4:q G4:q F4:h", time = T44),
                    listen = listOf(
                        Listen(
                            Txt("Nghe push: F đến ở \"và\" của phách 4", "Hear the push: F arrives on the \"and\" of 4"),
                            melody = "C3+G3+E4:q G4:q C5:q G4:e F3+A3+C4+A4:e~ | F3+A3+C4+A4:q G4:q F4:h",
                            clicks = true,
                        ),
                    ),
                ),
                Step(
                    Txt("Nhóm 3-3-2.", "The 3-3-2 group."),
                    Txt(
                        "Tám móc đơn chia 3 + 3 + 2: đen chấm dôi, đen chấm dôi, đen. Nhịp nền của rất nhiều bài pop; nó chỉ là chấm dôi và đảo phách bạn đã biết.",
                        "Eight eighths split 3 + 3 + 2: dotted quarter, dotted quarter, quarter. The groove under a great many pop songs; it is just the dots and syncopation you already know.",
                    ),
                    figure = Figure.Staff("B4:q. B4:q. B4:q | B4:q. B4:q. B4:q", time = T44),
                    listen = listOf(Listen(Txt("Nghe 3-3-2", "Hear 3-3-2"), melody = "B4:q. B4:q. B4:q B4:q. B4:q. B4:q", clicks = true)),
                ),
            ),
            practice = listOf("TAP_SYNC"),
            needs = listOf("2.4"),
            links = listOf("5.4"),
        ),
        Lesson(
            id = "2.7",
            title = Txt("Đọc giai điệu: nốt và nhịp cùng lúc", "Reading melodies"),
            canDo = Txt(
                "Đọc một câu 2 ô có cả cao độ và trường độ, bấm đúng nốt, rồi nghe lại đúng nhịp.",
                "Read a 2-bar phrase with both pitch and rhythm, play the right notes, then hear it back in time.",
            ),
            steps = listOf(
                Step(
                    Txt("Hai việc một lúc.", "Two things at once."),
                    Txt(
                        "Mắt đọc cao độ (dòng hay khe) và trường độ (đầu nốt, đuôi, gạch nối). Đọc trước một nốt: khi tay bấm nốt này, mắt đã nhìn nốt sau.",
                        "The eye reads pitch (line or space) and length (notehead, stem, beam). Read one note ahead: while the hand plays this note, the eye is already on the next.",
                    ),
                    figure = Figure.Staff("E4:q D4:q C4:q E4:q | G4:e F4:e E4:q D4:h", time = T44),
                ),
                Step(
                    Txt("Bắt đầu chậm.", "Start slow."),
                    Txt(
                        "Ở đây bạn bấm theo thứ tự, không bị tính giờ từng phách; ứng dụng chơi lại câu bạn vừa đọc đúng nhịp, để tai nối hình với tiếng.",
                        "Here you play the notes in order, not timed beat by beat; the app then plays back the phrase you read, in time, so your ear links the picture to the sound.",
                    ),
                    tryIt = TryIt(
                        Txt("Nốt đầu tiên của câu này là phím nào? Bấm nó.", "Which key is the first note of this phrase? Tap it."),
                        answer = "E4",
                        figure = Figure.Staff("E4:q D4:q C4:q E4:q | G4:e F4:e E4:q D4:h", time = T44),
                        explain = Txt("Nốt đầu nằm trên dòng dưới cùng khoá Sol: E4.", "The first note is on the bottom line of the treble clef: E4."),
                    ),
                ),
                Step(
                    Txt("Câu hỏi, câu đáp.", "Question and answer."),
                    Txt(
                        "Nhiều câu nhạc đi thành cặp: câu đầu dừng lửng, câu sau về nhà. Nghe ví dụ \"Chiều qua ngõ\": câu đầu dừng ở D, câu sau dừng ở C.",
                        "Many phrases come in pairs: the first stops in the air, the second comes home. Hear the example \"Chiều qua ngõ\": the first phrase stops on D, the second on C.",
                    ),
                    figure = Figure.Staff(
                        "[C]E4:q D4:q C4:q E4:q | [C]G4:e F4:e E4:q [G]D4:h | [C]E4:q G4:q [F]A4:q C5:q | [G]D5:e C5:e B4:q [C]C5:h",
                        time = T44,
                    ),
                    listen = listOf(
                        Listen(Txt("Giai điệu", "The melody"), melody = "E4:q D4:q C4:q E4:q G4:e F4:e E4:q D4:h E4:q G4:q A4:q C5:q D5:e C5:e B4:q C5:h"),
                        Listen(
                            Txt("Giai điệu với hợp âm", "Melody with chords"),
                            melody = "E4:h D4:h C4:h E4:h G4:q F4:q E4:h D4:w E4:h G4:h A4:h C5:h D5:q C5:q B4:h C5:w",
                            chords = "C | C | C | G | C | F | G | C",
                            bpm = 168.0,
                        ),
                    ),
                ),
            ),
            practice = listOf("TREBLE_MELODY", "BASS_MELODY"),
            needs = listOf("2.4", "1.6"),
            links = listOf("4.2", "4.6", "5.4"),
        ),
        Lesson(
            id = "2.8",
            title = Txt("Swing", "Swing eighths"),
            canDo = Txt(
                "Đọc móc đơn ghi thẳng nhưng chơi swing: dài–ngắn, đếm \"1 – và 2 – và\".",
                "Read eighths written straight but played swung: long–short, counted \"1 – and 2 – and\".",
            ),
            steps = listOf(
                Step(
                    Txt("Cặp móc đơn chơi dài–ngắn.", "Pairs of eighths played long–short."),
                    Txt(
                        "Trong swing eighths, mỗi cặp móc đơn không chia đều: nốt đầu dài, nốt sau ngắn, khoảng 2 : 1. Trên giấy vẫn ghi móc đơn thẳng, chỉ có chữ \"Swing\" ở đầu bài, hoặc ký hiệu ♪♪ = ♩³♪ (hai móc đơn = một chùm ba: đen + móc đơn).",
                        "In swing eighths each pair is not split evenly: the first note is long, the second short, about 2 : 1. On paper they are still written as straight eighths, with just \"Swing\" at the top, or the sign ♪♪ = ♩³♪ (two eighths = a triplet quarter + eighth).",
                    ),
                    figure = Figure.Staff("C4:e D4:e E4:e G4:e A4:q G4:q | E4:e D4:e C4:e D4:e C4:h", time = T44),
                    listen = listOf(
                        Listen(Txt("Chơi thẳng", "Played straight"), melody = "C4:e D4:e E4:e G4:e A4:q G4:q E4:e D4:e C4:e D4:e C4:h", bpm = 100.0, clicks = true),
                        Listen(Txt("Chơi swing", "Played swung"), melody = "C4:q3 D4:e3 E4:q3 G4:e3 A4:q G4:q E4:q3 D4:e3 C4:q3 D4:e3 C4:h", bpm = 100.0, clicks = true),
                    ),
                ),
                Step(
                    Txt("Đếm với chữ \"và\" lười.", "Count with a lazy \"and\"."),
                    Txt(
                        "Đếm \"1 – và 2 – và 3 – và 4 – và\": số kéo dài, chữ \"và\" đến muộn, sát phách sau. Phách vẫn đều như cũ; chỉ có \"và\" bị dời.",
                        "Count \"1 – and 2 – and 3 – and 4 – and\": the number stretches, the \"and\" comes late, close to the next beat. The beat stays as steady as before; only the \"and\" moves.",
                    ),
                    tryIt = TryIt(
                        Txt(
                            "Bài ghi móc đơn thẳng, trên đầu có chữ \"Swing\". Chơi mỗi cặp thế nào?",
                            "The music shows straight eighths with \"Swing\" at the top. How do you play each pair?",
                        ),
                        options = listOf(
                            Txt("Hai nốt dài bằng nhau", "Two equal notes"),
                            Txt("Nốt đầu dài, nốt sau ngắn (khoảng 2 : 1)", "First long, second short (about 2 : 1)"),
                            Txt("Nốt đầu ngắn, nốt sau dài", "First short, second long"),
                        ),
                        answer = "1",
                        explain = Txt("\"Swing\" nghĩa là đọc móc đơn thẳng nhưng chơi dài–ngắn.", "\"Swing\" means read straight eighths but play them long–short."),
                    ),
                ),
                Step(
                    Txt("Nghe ở đâu.", "Where you hear it."),
                    Txt(
                        "Swing là nhịp nền của jazz, blues và shuffle. Gặp chữ \"Swing\" hay \"Shuffle\" ở đầu bài là biết cả bài chơi móc đơn dài–ngắn, dù trên giấy trông y như nhạc thẳng.",
                        "Swing is the groove of jazz, blues and shuffle. When you see \"Swing\" or \"Shuffle\" at the top, the whole piece plays its eighths long–short, even though on paper it looks just like straight music.",
                    ),
                ),
            ),
            practice = listOf("TAP_SWING"),
            needs = listOf("2.4"),
            links = listOf("2.6"),
        ),
    )
}
