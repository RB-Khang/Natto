package dev.natto.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf

/** The two languages (PRODUCT.md: VI + EN from the start; VI first). */
enum class Lang { VI, EN }

/**
 * Natto's strings, both languages side by side so a missing translation is a compile error, not a
 * blank. Switched in-app (top bar), not by the phone's locale: a learner may want Vietnamese copy
 * on an English phone. Music names (C, D♭, Dorian, I–V–vi–IV) are the same in both.
 */
enum class S(val vi: String, val en: String) {
    APP("Natto", "Natto"),
    TAB_TODAY("Hôm nay", "Today"),
    TAB_PIECES("Bài nhạc", "Pieces"),
    TAB_MODES("Bảng màu", "Modes"),
    TAB_EAR("Luyện tai", "Ear"),
    LANG_SWITCH("Đổi ngôn ngữ", "Change language"),

    SESSION_LENGTH("Hôm nay học bao lâu?", "How long today?"),
    MINUTES("phút", "min"),
    START("Bắt đầu", "Start"),
    CURRENT_PIECE("Bài đang học", "Current piece"),
    PASS_LISTEN("Nghe & chơi", "Listen & play"),
    PASS_RHYTHM("Nhịp", "Rhythm"),
    PASS_READ("Đọc", "Read"),
    PASS_THEORY("Lý thuyết", "Theory"),
    REVIEW("Ôn lại", "Review"),
    REVIEW_RULE("Thẻ sắp quên đi trước. Đúng và nhanh thì lâu mới gặp lại; sai thì mai gặp lại, ở giọng khác.",
        "Cards about to fade come first. Right and fast: you'll see it much later. Wrong: tomorrow, in another key."),
    EAR_ROUND("Vòng luyện tai", "Ear round"),
    NO_REVIEW_YET("Chưa có thẻ nào cần ôn.", "Nothing to review yet."),
    DUE_TODAY("cần ôn hôm nay", "due today"),
    NONE_DUE("Hôm nay không có thẻ nào đến hạn.", "Nothing is due today."),

    MODES_TITLE("Bảng màu mode", "Mode colours"),
    MODES_LEAD("Từ sáng đến tối, mỗi bậc chỉ hạ đúng một nốt.", "Bright to dark: each step lowers exactly one note."),
    COLOUR_NOTE("nốt màu", "colour note"),
    PARENT_MAJOR("họ trưởng", "major family"),
    PARENT_MINOR("họ thứ", "minor family"),
    LATER("Để sau", "Later"),

    LISTEN("Nghe", "Listen"),
    STOP("Dừng", "Stop"),
    BACK("Quay lại", "Back"),
    OPEN_ROOM("Mở Phòng mode", "Open the mode room"),
    ROOM_TITLE("Phòng mode", "Mode room"),
    ROOT("Chủ âm", "Root"),
    HEAR_OVER_DRONE("Nghe gam trên nốt ngân", "Hear the scale over a drone"),
    HEAR_COLOUR("Nghe nốt màu: so với", "Hear the colour note against"),
    COLOUR_IS("Nốt màu", "Colour note"),
    PARENT_ITSELF("Đây là mode gốc: các mode khác được nghe bằng cách so với nó.", "This is a parent: the other modes are heard against it."),
    CHORDS_TITLE("7 hợp âm mode này sinh ra", "The 7 chords this mode makes"),
    CHORDS_LEAD("Chạm để nghe. Chấm cam = hợp âm có nốt màu.", "Tap to hear. Orange dot = holds the colour note."),
    SIGNATURE_TITLE("Hợp âm đặc trưng, so với cặp song sinh", "Signature chord against its twin"),
    SIGNATURE_LEAD("Cùng bậc, khác đúng một nốt: nốt màu.", "Same degree, one note apart: the colour note."),
    USES_TITLE("Dùng ở đâu", "Where it's used"),
    VAMPS_TITLE("Vamp để tập (lặp lại)", "Vamps to practise (looping)"),
    HOW_TO_PLAY("Cách chơi", "How to play"),
    LOCRIAN_LATER("Locrian để sau trong bản đầu: chủ âm là hợp âm giảm nên hiếm khi làm 'nhà'.", "Locrian comes later: its tonic chord is half-diminished, so it rarely feels like home."),
    READ_TITLE("Đọc note", "Read notes"),
    READ_OPEN("Luyện đọc note", "Practise reading notes"),
    READ_LEAD("Đọc trên khuông, bấm phím đúng. Gợi ý: tìm từ nốt mốc gần nhất.", "Read it on the staff, press the right key. Hint: count from the nearest landmark."),
    READ_KEYS_PLAY("Bấm phím để nghe thử", "Press keys to try them"),
    TREBLE("Khoá Sol", "Treble clef"),
    BASS("Khoá Fa", "Bass clef"),
    HINT("Gợi ý nốt mốc", "Landmark hint"),
    READ_ASK("Nốt này là nốt gì?", "Which note is this?"),
    READ_RIGHT("Đúng", "Right"),
    READ_WRONG("Chưa đúng: đây là", "Not quite: this is"),
    YOU_PICKED("bạn chọn", "you picked"),
    NEXT_NOTE("Nốt tiếp", "Next note"),
    SCORE_SO_FAR("đúng", "right"),
    STAFF_NOTE("Khuông nhạc", "Staff"),
    ON_STAFF("Trên khuông nhạc", "On the staff"),
    SOON("Đang làm", "Coming soon"),
    PIECES_LEAD("Sáu bài nhạc ngắn. Mỗi bài: nghe & chơi, nhịp, đọc, lý thuyết.", "Six short pieces. Each: listen & play, rhythm, read, theory."),
    EAR_LEAD("Mode hay gam gốc, vòng hợp âm, loại hợp âm, nốt bass.", "Mode or parent, progressions, chord quality, bass note.");

    fun of(lang: Lang): String = if (lang == Lang.VI) vi else en
}

val LocalLang = staticCompositionLocalOf { Lang.VI }

@Composable
fun t(s: S): String = s.of(LocalLang.current)
