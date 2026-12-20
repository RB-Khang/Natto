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
    TAB_MODES("Modes", "Modes"),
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

    MODES_TITLE("Các mode", "Mode colours"),
    MODES_LEAD("Từ sáng đến tối, mỗi bậc chỉ hạ đúng một nốt.", "Bright to dark: each step lowers exactly one note."),
    COLOUR_NOTE("nốt đặc trưng", "colour note"),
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
    HEAR_COLOUR("Nghe nốt đặc trưng: so với", "Hear the colour note against"),
    COLOUR_IS("Nốt đặc trưng", "Colour note"),
    PARENT_ITSELF("Đây là mode gốc: các mode khác được nghe bằng cách so với nó.", "This is a parent: the other modes are heard against it."),
    CHORDS_TITLE("7 hợp âm mode này sinh ra", "The 7 chords this mode makes"),
    CHORDS_LEAD("Chạm để nghe. Chấm cam = hợp âm có nốt đặc trưng.", "Tap to hear. Orange dot = holds the colour note."),
    SIGNATURE_TITLE("Hợp âm đặc trưng, so với cặp song sinh", "Signature chord against its twin"),
    SIGNATURE_LEAD("Cùng bậc, khác đúng một nốt: nốt đặc trưng.", "Same degree, one note apart: the colour note."),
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

    // Modes (F-6)
    ROOT_SHORT("Gốc", "Root"),
    LADDER_LEAD_SAME("Bảy mode trên cùng nốt %s. Mỗi hàng xuống, đúng một nốt hạ nửa cung.", "Seven colours on the same %s. Each row down, exactly one note gets a half step darker."),
    LADDER_LEAD_FAMILY("Một thang %s trưởng, bảy nốt làm gốc. Cùng bảy nốt, bắt đầu từ nốt khác là ra mode khác.", "One %s major scale, seven starting notes. Same seven notes; start somewhere else and the colour changes."),
    VIEW_SAME_ROOT("Cùng gốc: so sánh", "Same root: compare"),
    VIEW_FAMILY("Cùng họ: thang mẹ", "Same family: parent scale"),
    LEGEND_DARKENED("nốt vừa hạ", "note just darkened"),
    LEGEND_COLOUR("nốt đặc trưng", "its colour note"),
    LEGEND_ORDER("trên sáng, dưới tối", "bright on top, dark below"),
    LADDER_FOOT("Trạng thái do lịch ôn tính: trả lời đúng và nhanh thì lên Vững, lâu không gặp thì thành Sắp quên. Chạm một hàng: mode Mới thì nghe trước, mode đã gặp thì vào Phòng mode.",
        "States come from the review schedule: right and fast moves a mode to Solid, a long gap makes it About to forget. Tap a row: a New colour is heard first, one you've met opens its mode room."),
    FAMILY_FOOT("Ô đen là nốt gốc của mode. Gạch dưới là nốt đặc trưng của nó.", "The dark box is the mode's root. The underline marks its colour note."),
    FROM_DEGREE("bắt đầu từ bậc", "starts on degree"),

    // Mode mới (F-5)
    COLOUR_NEW("Mode mới", "New colour"),
    STEP_LISTEN("Nghe", "Listen"),
    STEP_COLOUR("Đổi nốt", "Colour"),
    STEP_NAME("Đặt tên", "Name"),
    STEP_USE("Dùng", "Use"),
    STEP_AGAIN("Gặp lại", "Again"),
    COLOUR_LISTEN_HEAD("Nghe vamp này vài vòng. Chưa cần biết tên.", "Listen to this vamp for a few rounds. No name yet."),
    COLOUR_LISTEN_LEAD("Bấm phím chơi theo bằng tai nếu muốn: tiếng phím chồng lên vamp.", "Play along by ear if you like: the keys sound over the vamp."),
    COLOUR_HEAD("Cùng một vamp, đổi đúng một nốt. Nghe khác chỗ nào?", "Same vamp, exactly one note changed. What sounds different?"),
    WITH("Với", "With"),
    COLOUR_KEYS_NOTE("Phím cam: nốt đặc trưng. Phím đen xám: %s của bản thường.", "Orange key: the colour note. Grey black key: the plain version's %s."),
    COLOUR_FOUND_HEAD("Nốt %s đó bạn đã chơi từ đầu", "You've been playing that %s all along"),
    COLOUR_FOUND_A("Hợp âm %s trong vamp là ", "The %s chord in the vamp is "),
    COLOUR_FOUND_B("Trên nền %s, chính hợp âm này tạo ra sắc thái bạn vừa nghe.", "Over %s, this very chord carries the colour you just heard."),
    SEE_NAME("Xem tên của mode này", "See this colour's name"),
    NAME_IS("Mode này tên là", "This colour is called"),
    NAME_LEAD("Nó giống %1 ở mọi nốt, trừ bậc %2: %3 thay cho %4.", "It matches %1 in every note but degree %2: %3 instead of %4."),
    NAME_LADDER("Trên bảng Modes: dưới %1, trên %2.", "On the colour ladder: below %1, above %2."),
    HEARD_IN("Hay gặp trong", "Heard in"),
    USE_HEAD("Ứng tác trên vamp, nhấn vào nốt %s", "Improvise on the vamp, lean on %s"),
    USE_HITS("Bạn đã nhấn nốt %s %d lần.", "You have landed on %s %d times."),
    AGAIN_HEAD("Gặp lại ngày mai, ở giọng khác.", "See you tomorrow, in another key."),
    AGAIN_LEAD("%s đã vào lịch ôn. Lần sau, tab Modes mở thẳng Phòng mode của nó: các hợp âm, vamp, cách dùng.", "%s is in your reviews now. The colour ladder opens its mode room directly: chords, vamps, how to use it."),
    NEXT_CHANGE_ONE("Tiếp: đổi một nốt", "Next: change one note"),
    DONE("Xong", "Done"),
    SKIP_TO_ROOM("Bỏ qua, vào Phòng mode", "Skip to the mode room"),
    VAMP_LOOPS("Nền %s ngân dưới, lặp mãi", "%s held below, loops"),
    DRONE("Nền", "Drone"),

    // Lý thuyết (F-4)
    THEORY_OPEN("Mở Lý thuyết", "Open Theory"),
    THEORY_SUB("Hợp âm rải → gam → cầu sang mode", "Arpeggio → scale → bridge to modes"),
    THEORY_HEAD("Bấm cả khối thành chơi từng nốt.", "Turn the block chord into one note at a time."),
    FINGERS_UNDER("Số dưới nốt là ngón tay phải: 1 ngón cái, 5 ngón út.", "Numbers under the notes are right-hand fingers: 1 thumb, 5 little finger."),
    HEAR_BLOCK_BROKEN("Nghe: cả khối rồi rải", "Hear: block, then broken"),
    SCALE_IS("Thang âm = hợp âm rải + nốt lấp chỗ trống", "Scale = arpeggio + notes filling the gaps"),
    ALONG_PROGRESS("Chơi theo: %1/%2 nốt · bấm nhầm %3", "Play along: %1/%2 notes · %3 wrong"),
    ALONG_CLEAN("Xong, không nhầm nốt nào.", "Done, not one wrong key."),
    ALONG_MISSES("Xong, nhầm %d lần. Chơi lại cho trơn tay.", "Done, %d wrong. Play it again until it flows."),
    HEAR_SCALE("Nghe gam", "Hear the scale"),
    BRIDGE_HEAD("Cầu sang mode: giữ hợp âm, đổi nốt lấp", "Bridge to modes: keep the chord, change a fill-in"),
    ONE_FILL_CHANGED("đổi 1 nốt lấp", "1 fill-in changed"),
    BRIDGE_FOOT("Trong một họ (trưởng, hay thứ: Dorian, Aeolian, Phrygian), mode chỉ khác nhau ở nốt lấp. Riêng Locrian hạ cả bậc 5, một nốt của hợp âm, nên nghe chông chênh. Chạm một hàng để nghe.",
        "Within a family (major, or minor: Dorian, Aeolian, Phrygian), modes differ only in the fill-ins. Only Locrian lowers the 5th, a chord tone, so it sounds unsteady. Tap a row to hear it."),
    HEAR_LOOP("Nghe cả vòng", "Hear the loop"),
    PLAY_ALONG("Chơi theo, tay phải", "Play along, right hand"),
    RIGHT_HAND("Tay phải", "Right hand"),
    THUMB_UNDER("ngón cái luồn dưới sang %s", "thumb passes under to %s"),
    PIECES_LEAD("Sáu bài nhạc ngắn. Mỗi bài: nghe & chơi, nhịp, đọc, lý thuyết.", "Six short pieces. Each: listen & play, rhythm, read, theory."),
    EAR_LEAD("Mode hay gam gốc, vòng hợp âm, loại hợp âm, nốt bass.", "Mode or parent, progressions, chord quality, bass note.");

    fun of(lang: Lang): String = if (lang == Lang.VI) vi else en
}

val LocalLang = staticCompositionLocalOf { Lang.VI }

@Composable
fun t(s: S): String = s.of(LocalLang.current)
