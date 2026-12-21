package dev.natto.core.lessons

import dev.natto.core.*

/**
 * Part 8 (added 2026-12-21, owner: "quất phần trống"): reading drum notation. The percussion clef,
 * which line is which drum, reading a groove down each beat, then off-beat kicks, half-time and fills.
 * Figures are on [Clef.PERCUSSION]; Listen plays them on the drum kit ([Listen.drums]).
 */
object P8 {
    private val T44 = TimeSig.FOUR_FOUR
    private val P = Clef.PERCUSSION

    private fun groove(kick: List<Int>, snare: List<Int> = listOf(2, 6)) = DrumBar.groove(kick, snare).notation()
    private fun twice(n: String) = "$n | $n"

    private val ROCK = groove(listOf(0, 4))
    private val ROCK_PUSH = groove(listOf(0, 4, 5))
    private val FLOOR = groove(listOf(0, 2, 4, 6))
    private val OFF = groove(listOf(0, 3, 4))
    private val HALF = groove(listOf(0, 5), listOf(4))
    private const val FILL = "G5+F4:e G5:e G5+C5:e G5:e C5:s C5:s E5:s E5:s D5:s D5:s A4:s A4:s | A5+F4:h R:h"

    val PART = Part(
        8,
        Txt("Đọc trống", "Reading drums"),
        Txt(
            "Đọc khuông trống: món nào ở dòng nào, đọc một groove theo từng phách, gõ kick và snare đúng lúc, nhận ra half-time và fill.",
            "Read drum notation: which drum sits where, read a groove beat by beat, tap the kick and snare in time, spot half-time and fills.",
        ),
        Band.READING,
    )

    val LESSONS: List<Lesson> = listOf(
        Lesson(
            id = "8.1",
            title = Txt("Khuông trống", "The drum staff"),
            canDo = Txt("Nhìn một nốt trên khuông trống là biết trống nào.", "See a note on the drum staff and know which drum it is."),
            steps = listOf(
                Step(
                    Txt("Vị trí thay cho cao độ.", "Position instead of pitch."),
                    Txt(
                        "Trống không có Đô Rê Mi. Khuông trống mở đầu bằng khoá trống (hai vạch đứng), mỗi dòng hay khe là một món trong bộ trống. Ba món chính: kick (trống bass, đạp bằng chân) ở khe dưới cùng, snare ở khe thứ ba, hi-hat là dấu x ngay trên khuông.",
                        "Drums have no do-re-mi. The drum staff starts with the percussion clef (two thick bars), and each line or space is one piece of the kit. The main three: the kick (bass drum, played with the foot) in the bottom space, the snare in the third space, the hi-hat as an x just above the staff.",
                    ),
                    figure = Figure.Staff("F4:q C5:q G5:q R:q", clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe kick, snare, hi-hat", "Hear kick, snare, hi-hat"), drums = "F4:q C5:q G5:q R:q", bpm = 72.0)),
                ),
                Step(
                    Txt("Dấu x là cymbal.", "An x is a cymbal."),
                    Txt(
                        "Món nào bằng kim loại thì đầu nốt là dấu x: hi-hat ngay trên khuông, ride trên dòng kẻ trên cùng, crash cao nhất, trên một dòng kẻ phụ. Hi-hat và ride giữ nhịp đều; crash đánh để mở đầu một đoạn mới.",
                        "Metal pieces get an x for a notehead: the hi-hat just above the staff, the ride on the top line, the crash highest, on a ledger line. Hi-hat and ride keep time; the crash marks the start of a new section.",
                    ),
                    figure = Figure.Staff("G5:q F5:q A5:h", clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe hi-hat, ride, crash", "Hear hi-hat, ride, crash"), drums = "G5:q F5:q A5:h", bpm = 72.0)),
                    tryIt = TryIt(
                        Txt("Dấu x nằm trên dòng kẻ trên cùng là gì?", "What is the x on the top line?"),
                        options = listOf(Txt("Hi-hat", "Hi-hat"), Txt("Ride", "Ride"), Txt("Crash", "Crash")),
                        answer = "1",
                        figure = Figure.Staff("F5:q", clef = P),
                        explain = Txt("Ride nằm trên dòng kẻ trên cùng; hi-hat cao hơn nửa khe, ngay trên khuông.", "The ride sits on the top line; the hi-hat is a step higher, just above the staff."),
                    ),
                ),
                Step(
                    Txt("Tom: cao xuống thấp.", "Toms: high to low."),
                    Txt(
                        "Ba trống tom xếp theo tiếng thật của chúng: tom cao ở khe trên cùng, tom giữa ở dòng thứ tư, tom sàn ở khe thứ hai. Khi đánh fill, tay thường đi từ tom cao xuống tom sàn, và trên khuông nốt cũng đi xuống.",
                        "The three toms sit by how high they really sound: the high tom in the top space, the mid tom on the fourth line, the floor tom in the second space. A fill usually runs from the high tom down to the floor tom, and on the staff the notes go down too.",
                    ),
                    figure = Figure.Staff("E5:q D5:q A4:q R:q", clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe ba tom", "Hear the three toms"), drums = "E5:q D5:q A4:q R:q", bpm = 72.0)),
                ),
            ),
            practice = listOf("DRUM_MAP"),
            needs = listOf("2.2"),
            links = listOf("8.2"),
        ),
        Lesson(
            id = "8.2",
            title = Txt("Groove: hi-hat, kick, snare", "A groove: hi-hat, kick, snare"),
            canDo = Txt("Đọc một groove một ô và gõ kick, snare đúng lúc.", "Read a one-bar groove and tap the kick and snare in time."),
            steps = listOf(
                Step(
                    Txt("Đọc dọc.", "Read downwards."),
                    Txt(
                        "Các nốt chồng nhau trên cùng một thân nốt là đánh cùng lúc. Groove cơ bản nhất: hi-hat đều móc đơn, kick ở 1 và 3, snare ở 2 và 4. Đếm \"1 và 2 và 3 và 4 và\": hi-hat đánh ở mọi số và mọi \"và\".",
                        "Notes stacked on one stem are played together. The most basic groove: hi-hat in steady eighths, kick on 1 and 3, snare on 2 and 4. Count \"1 and 2 and 3 and 4 and\": the hi-hat plays on every number and every \"and\".",
                    ),
                    figure = Figure.Staff(ROCK, clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe groove", "Hear the groove"), drums = twice(ROCK), bpm = 90.0)),
                ),
                Step(
                    Txt("Snare giữ 2 và 4, kick thay đổi.", "The snare stays on 2 and 4, the kick moves."),
                    Txt(
                        "Snare ở phách 2 và 4 gọi là backbeat, xương sống của pop, rock và ballad. Kick là phần đổi từ bài này sang bài khác: thêm một cú ở \"và\" của phách 3 là groove đã khác hẳn.",
                        "The snare on beats 2 and 4 is the backbeat, the spine of pop, rock and ballads. The kick is what changes from song to song: one more hit on the \"and\" of 3 and the groove feels different.",
                    ),
                    figure = Figure.Staff(ROCK_PUSH, clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe kick thêm ở 3 và", "Hear the extra kick on 3 and"), drums = twice(ROCK_PUSH), bpm = 90.0)),
                    tryIt = TryIt(
                        Txt("Kick đánh ở đâu trong ô này?", "Where does the kick play in this bar?"),
                        options = listOf(Txt("1 · 3", "1 · 3"), Txt("1 · 3 · 3&", "1 · 3 · 3&"), Txt("1 · 1& · 3", "1 · 1& · 3")),
                        answer = "1",
                        figure = Figure.Staff(ROCK_PUSH, clef = P, time = T44),
                        explain = Txt("Nốt ở khe dưới cùng nằm dưới hi-hat 1, 3 và \"và\" ngay sau 3.", "The note in the bottom space sits under the hi-hat on 1, 3 and the \"and\" right after 3."),
                    ),
                ),
                Step(
                    Txt("Four on the floor.", "Four on the floor."),
                    Txt(
                        "Kick đều cả 4 phách, snare (hay tiếng clap) ở 2 và 4: nền của nhạc dance, disco và nhiều bài K-pop. Ở phách 2 và 4, kick và snare chung một thân nốt.",
                        "The kick on all four beats, the snare (or a clap) on 2 and 4: the floor under dance, disco and a lot of K-pop. On beats 2 and 4 the kick and snare share a stem.",
                    ),
                    figure = Figure.Staff(FLOOR, clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe four on the floor", "Hear four on the floor"), drums = twice(FLOOR), bpm = 112.0)),
                ),
                Step(
                    Txt("Gõ bằng hai pad.", "Tap with two pads."),
                    Txt(
                        "Trong bài tập, app đánh hi-hat; bạn gõ kick ở pad trái, snare ở pad phải. Đọc cả ô trước, đếm to, rồi mới bấm Bắt đầu. Ô được chơi hai lần liền.",
                        "In the practice the app plays the hi-hat; you tap the kick on the left pad and the snare on the right. Read the whole bar first, count aloud, then press Start. The bar is played twice in a row.",
                    ),
                ),
            ),
            practice = listOf("DRUM_COUNT", "DRUM_BACKBEAT"),
            needs = listOf("8.1"),
            links = listOf("8.3"),
        ),
        Lesson(
            id = "8.3",
            title = Txt("Lệch phách, half-time, fill", "Off-beats, half-time, fills"),
            canDo = Txt("Gõ groove có kick lệch phách và half-time; nhận ra fill trên khuông.", "Tap grooves with off-beat kicks and half-time; spot a fill on the staff."),
            steps = listOf(
                Step(
                    Txt("Kick ở \"và\".", "A kick on the \"and\"."),
                    Txt(
                        "Kick đánh ngay trước snare, ở \"và\" của phách 2, làm groove nảy về phía trước. Trên khuông: nốt kick nằm dưới hi-hat thứ tư, không dưới con số nào.",
                        "A kick just before the snare, on the \"and\" of 2, makes the groove bounce forward. On the staff: the kick note sits under the fourth hi-hat, under no number.",
                    ),
                    figure = Figure.Staff(OFF, clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe kick ở 2 và", "Hear the kick on 2 and"), drums = twice(OFF), bpm = 90.0)),
                ),
                Step(
                    Txt("Half-time.", "Half-time."),
                    Txt(
                        "Snare chỉ đánh ở phách 3, mỗi ô một lần. Cùng tốc độ mà nghe chậm gấp đôi, rộng ra: hay gặp ở ballad, R&B, trap và đoạn bridge của K-pop.",
                        "The snare plays only on beat 3, once a bar. Same tempo, but it feels twice as slow and wide: common in ballads, R&B, trap and K-pop bridges.",
                    ),
                    figure = Figure.Staff(HALF, clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe half-time", "Hear half-time"), drums = twice(HALF), bpm = 90.0)),
                    tryIt = TryIt(
                        Txt("Snare đánh mấy lần trong ô này?", "How many snare hits in this bar?"),
                        options = listOf(Txt("1", "1"), Txt("2", "2"), Txt("4", "4")),
                        answer = "0",
                        figure = Figure.Staff(HALF, clef = P, time = T44),
                        explain = Txt("Chỉ một nốt ở khe giữa, ở phách 3: đó là half-time.", "Only one note in the middle space, on beat 3: that is half-time."),
                    ),
                ),
                Step(
                    Txt("Fill dẫn vào đoạn mới.", "A fill leads into a new section."),
                    Txt(
                        "Cuối một đoạn, tay bỏ hi-hat, chạy móc kép (4 nốt một phách) trên snare và tom, đi từ cao xuống thấp, rồi crash cùng kick ở phách 1 ô sau. Thấy crash là biết một đoạn mới bắt đầu.",
                        "At the end of a section the hands leave the hi-hat and run sixteenths (4 to a beat) over the snare and toms, high to low, then crash with the kick on beat 1 of the next bar. A crash tells you a new section starts.",
                    ),
                    figure = Figure.Staff(FILL, clef = P, time = T44),
                    listen = listOf(Listen(Txt("Nghe fill và crash", "Hear the fill and the crash"), drums = "$ROCK | $FILL", bpm = 90.0)),
                ),
            ),
            practice = listOf("DRUM_OFFBEAT"),
            needs = listOf("8.2", "2.6"),
        ),
    )
}
