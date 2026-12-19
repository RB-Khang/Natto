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

    MODES_TITLE("Bảng màu mode", "Mode colours"),
    MODES_LEAD("Từ sáng đến tối, mỗi bậc chỉ hạ đúng một nốt.", "Bright to dark: each step lowers exactly one note."),
    COLOUR_NOTE("nốt màu", "colour note"),
    PARENT_MAJOR("họ trưởng", "major family"),
    PARENT_MINOR("họ thứ", "minor family"),
    LATER("Để sau", "Later"),

    SOON("Đang làm", "Coming soon"),
    PIECES_LEAD("Sáu bài nhạc ngắn. Mỗi bài: nghe & chơi, nhịp, đọc, lý thuyết.", "Six short pieces. Each: listen & play, rhythm, read, theory."),
    EAR_LEAD("Mode hay gam gốc, vòng hợp âm, loại hợp âm, nốt bass.", "Mode or parent, progressions, chord quality, bass note.");

    fun of(lang: Lang): String = if (lang == Lang.VI) vi else en
}

val LocalLang = staticCompositionLocalOf { Lang.VI }

@Composable
fun t(s: S): String = s.of(LocalLang.current)
