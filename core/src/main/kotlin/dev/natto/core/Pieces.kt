package dev.natto.core

/**
 * The six v1 pieces (PRODUCT.md): original, 8–16 bars, drafted by Claude and approved by the owner.
 * This is the catalogue only; the notes themselves come with each piece once drafted and reviewed.
 */
data class PieceInfo(
    val number: Int,
    val title: String,           // Vietnamese titles in both languages (they are names)
    val styleVi: String, val styleEn: String,
    val tonic: Pitch, val mode: Mode, val time: TimeSig, val halfTime: Boolean = false,
    val unlocksVi: String, val unlocksEn: String,
) {
    val key: KeySignature get() = KeySignature.of(tonic, mode)!!
}

object Pieces {
    private fun p(s: String) = Pitch.parse(s)
    val ALL = listOf(
        PieceInfo(1, "Ô cửa sổ tầng ba", "Pop ballad", "Pop ballad", p("C4"), Mode.IONIAN, TimeSig.FOUR_FOUR,
            unlocksVi = "Khoá Sol C4–A4, nốt đen và nốt trắng, nhịp 3-3-2, I–V–vi–IV",
            unlocksEn = "Treble C4–A4, quarters and halves, 3-3-2, I–V–vi–IV"),
        PieceInfo(2, "Mưa tháng Sáu", "Pop", "Pop", p("A3"), Mode.AEOLIAN, TimeSig.FOUR_FOUR,
            unlocksVi = "Khoá Fa cho tay trái, móc đơn, dấu lặng, i–♭VI–♭VII",
            unlocksEn = "Bass clef for the left hand, eighths, rests, i–♭VI–♭VII"),
        PieceInfo(3, "Đèn đường", "Rock", "Rock", p("G3"), Mode.MIXOLYDIAN, TimeSig.FOUR_FOUR,
            unlocksVi = "Hoá biểu (F♯), F♮ là nốt đặc trưng Mixolydian, I–♭VII–IV",
            unlocksEn = "Key signature (F♯), F♮ as the Mixolydian colour, I–♭VII–IV"),
        PieceInfo(4, "Chiều thứ bảy", "Soul vamp", "Soul vamp", p("D4"), Mode.DORIAN, TimeSig.FOUR_FOUR,
            unlocksVi = "Móc kép, đảo phách, Dorian, vào Phòng mode",
            unlocksEn = "Sixteenths, syncopation, Dorian, into Phòng mode"),
        PieceInfo(5, "Valse cho bà", "Valse", "Waltz", p("F3"), Mode.IONIAN, TimeSig.THREE_FOUR,
            unlocksVi = "Nhịp 3/4, nốt trắng chấm dôi, B♭, thế đảo hợp âm",
            unlocksEn = "3/4, dotted halves, B♭, chord inversions"),
        PieceInfo(6, "Đường về", "Ballad half-time", "Half-time ballad", p("D4"), Mode.IONIAN, TimeSig.FOUR_FOUR, halfTime = true,
            unlocksVi = "Đọc hai tay, dòng kẻ phụ cả hai khoá, chùm ba, ii–V",
            unlocksEn = "Two hands, ledger lines in both clefs, triplets, ii–V"),
    )
}
