package dev.natto.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.natto.core.Clef
import dev.natto.core.Engraver
import dev.natto.core.LaidNote
import dev.natto.core.Score
import dev.natto.core.StaffNote

/** Bravura (SMuFL, OFL): the reference music font, so clefs, noteheads and rests are engraved, not hand-drawn. */
val Bravura = FontFamily(Font(R.font.bravura))

/** SMuFL code points used here (https://w3c.github.io/smufl/latest/). */
private object G {
    const val G_CLEF = "\uE050"; const val F_CLEF = "\uE062"; const val PERC_CLEF = "\uE069"
    const val X_WHOLE = "\uE0A7"; const val X_HALF = "\uE0A8"; const val X_BLACK = "\uE0A9"
    const val HEAD_WHOLE = "\uE0A2"; const val HEAD_HALF = "\uE0A3"; const val HEAD_BLACK = "\uE0A4"
    const val FLAT = "\uE260"; const val NATURAL = "\uE261"; const val SHARP = "\uE262"; const val DSHARP = "\uE263"; const val DFLAT = "\uE264"
    const val REST_WHOLE = "\uE4E3"; const val REST_HALF = "\uE4E4"; const val REST_QUARTER = "\uE4E5"; const val REST_8 = "\uE4E6"; const val REST_16 = "\uE4E7"
    const val FLAG_8_UP = "\uE240"; const val FLAG_8_DOWN = "\uE241"; const val FLAG_16_UP = "\uE242"; const val FLAG_16_DOWN = "\uE243"
    const val DOT = "\uE1E7"
    fun timeDigit(d: Int) = (0xE080 + d).toChar().toString()
    fun accidental(a: Int) = when (a) { 1 -> SHARP; -1 -> FLAT; 0 -> NATURAL; 2 -> DSHARP; -2 -> DFLAT; else -> "" }
}

/**
 * One staff, engraved from core's [Engraver] layout. [space] = the gap between two staff lines;
 * everything scales with it. Marks: CURRENT / COLOUR in persimmon, RIGHT in green, WRONG in deep
 * persimmon, GHOST faint (the landmark note of the reading hint). [description] is read by TalkBack
 * (the drawing itself says nothing to a screen reader).
 */
@Composable
fun StaffView(score: Score, description: String, modifier: Modifier = Modifier, space: Dp = 9.dp, alignLabels: Boolean = false) {
    val laid = remember(score) { Engraver.layout(score) }
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val sp = with(density) { space.toPx() }
    // Vertical room: chord symbols above, labels below, ledger notes either side.
    val top = maxOf(laid.highest, 8) + 6
    val bottom = minOf(laid.lowest, 0) - 6
    val heightPx = (top - bottom) * sp / 2
    val widthPx = laid.width.toFloat() * sp
    val musicStyle = TextStyle(fontFamily = Bravura, fontSize = with(density) { (4 * sp).toSp() })
    val wordStyle = TextStyle(fontFamily = BeVietnam, fontSize = 13.sp, color = Ink.inkSoft)
    val chordStyle = TextStyle(fontFamily = Literata, fontSize = 15.sp, color = Ink.ink)

    Canvas(
        modifier.width(with(density) { widthPx.toDp() }).height(with(density) { heightPx.toDp() })
            .semantics { contentDescription = description },
    ) {
        fun y(pos: Double) = ((top - pos) * sp / 2).toFloat()
        fun y(pos: Int) = y(pos.toDouble())
        fun x(v: Double) = (v * sp).toFloat()
        fun glyph(s: String, gx: Float, gy: Float, color: Color = Ink.ink) {
            val r = measurer.measure(s, musicStyle.copy(color = color))
            drawText(r, topLeft = Offset(gx, gy - r.firstBaseline))
        }
        val lineW = sp * 0.13f

        for (pos in 0..8 step 2) drawLine(Ink.inkSoft, Offset(0f, y(pos)), Offset(size.width, y(pos)), lineW)
        when (laid.clef) {
            Clef.TREBLE -> glyph(G.G_CLEF, x(0.4), y(2))
            Clef.BASS -> glyph(G.F_CLEF, x(0.4), y(6))
            Clef.PERCUSSION -> glyph(G.PERC_CLEF, x(0.8), y(4))
        }
        laid.keyAccidentals.forEach { (kx, pos) -> glyph(if (laid.keySharp) G.SHARP else G.FLAT, x(kx), y(pos)) }
        laid.time?.let { t ->
            glyph(G.timeDigit(t.beats), x(laid.timeX), y(6)); glyph(G.timeDigit(t.unit), x(laid.timeX), y(2))
        }
        laid.barlines.forEach { bx -> drawLine(Ink.inkSoft, Offset(x(bx), y(0)), Offset(x(bx), y(8)), lineW * 1.3f) }

        val byGroup = laid.notes.filter { it.beamGroup != null }.groupBy { it.beamGroup }
        // alignLabels: every label on one line under the lowest note or stem (a count under a rhythm).
        val labelAt = if (alignLabels) laid.notes.minOf { labelLow(it) } else null
        laid.notes.forEachIndexed { i, n -> drawNote(n, laid.notes.getOrNull(i + 1), ::y, ::x, ::glyph, sp, measurer, chordStyle, wordStyle, labelAt) }
        byGroup.values.forEach { g ->
            val first = g.first(); val last = g.last()
            val color = colorOf(StaffNote.Mark.NONE)
            val sx1 = stemX(first, ::x, sp); val sx2 = stemX(last, ::x, sp)
            val by = y(first.stemEnd); val thick = sp * 0.5f
            val dir = if (first.stemUp) 1f else -1f
            drawRect(color, Offset(sx1, if (first.stemUp) by else by - thick), Size(sx2 - sx1 + lineW, thick))
            if (g.all { it.beams >= 2 }) {
                val by2 = by + dir * sp * 0.75f
                drawRect(color, Offset(sx1, if (first.stemUp) by2 else by2 - thick), Size(sx2 - sx1 + lineW, thick))
            }
        }
    }
}

private fun colorOf(m: StaffNote.Mark): Color = when (m) {
    StaffNote.Mark.CURRENT, StaffNote.Mark.COLOUR -> Ink.persimmon
    StaffNote.Mark.RIGHT -> Ink.done
    StaffNote.Mark.WRONG -> Ink.persimmonDeep
    StaffNote.Mark.GHOST -> Ink.muted.copy(alpha = 0.55f)
    StaffNote.Mark.NONE -> Ink.ink
}

/** The lowest point of a note (head, a down stem, or the bottom line): its label goes under it. */
private fun labelLow(n: LaidNote): Int = minOf(n.heads.minOfOrNull { h -> h.position } ?: 0, if (n.stemUp || n.rest) 0 else n.stemEnd.toInt(), 0)

private fun stemX(n: LaidNote, x: (Double) -> Float, sp: Float): Float =
    if (n.stemUp) x(n.x + Engraver.HEAD_W) - sp * 0.12f else x(n.x)

private fun DrawScope.drawNote(
    n: LaidNote, next: LaidNote?,
    y: (Double) -> Float, x: (Double) -> Float,
    glyph: (String, Float, Float, Color) -> Unit,
    sp: Float, measurer: TextMeasurer, chordStyle: TextStyle, wordStyle: TextStyle, labelAt: Int? = null,
) {
    val color = colorOf(n.mark)
    val lineW = sp * 0.13f
    if (n.rest) {
        val (g, pos) = when (n.duration.base) { 1 -> G.REST_WHOLE to 6.0; 2 -> G.REST_HALF to 4.0; 4 -> G.REST_QUARTER to 4.0; 8 -> G.REST_8 to 4.0; else -> G.REST_16 to 4.0 }
        glyph(g, x(n.x), y(pos), color)
    } else {
        n.ledgers.forEach { pos -> drawLine(Ink.inkSoft, Offset(x(n.x - 0.4), y(pos.toDouble())), Offset(x(n.x + Engraver.HEAD_W + 0.4), y(pos.toDouble())), lineW * 1.2f) }
        val head = when (n.duration.base) { 1 -> G.HEAD_WHOLE; 2 -> G.HEAD_HALF; else -> G.HEAD_BLACK }
        n.heads.forEach { h ->
            val hc = h.mark?.let { colorOf(it) } ?: color
            val g = if (!h.cross) head else when (n.duration.base) { 1 -> G.X_WHOLE; 2 -> G.X_HALF; else -> G.X_BLACK }
            glyph(g, x(n.x), y(h.position.toDouble()), hc)
            h.accidental?.let { glyph(G.accidental(it), x(h.accidentalX), y(h.position.toDouble()), color) }
            if (n.duration.dots > 0) {
                val dotPos = if (h.position % 2 == 0) h.position + 1 else h.position   // a dot sits in a space
                glyph(G.DOT, x(n.x + Engraver.HEAD_W + 0.35), y(dotPos.toDouble()), color)
            }
        }
        if (n.duration.base >= 2) {
            val positions = n.heads.map { it.position }
            val from = if (n.stemUp) positions.min() else positions.max()
            val sx = stemX(n, x, sp)
            drawLine(color, Offset(sx, y(from.toDouble())), Offset(sx, y(n.stemEnd)), sp * 0.12f)
            if (n.flags > 0) {
                val f = if (n.stemUp) (if (n.flags == 1) G.FLAG_8_UP else G.FLAG_16_UP) else (if (n.flags == 1) G.FLAG_8_DOWN else G.FLAG_16_DOWN)
                glyph(f, sx - sp * 0.02f, y(n.stemEnd), color)
            }
        }
        if (n.tieToNext && next != null && !next.rest) {
            val pos = n.heads.first().position
            val up = !n.stemUp
            val ty = y(pos + if (up) 1.2 else -1.2)
            val x1 = x(n.x + Engraver.HEAD_W); val x2 = x(next.x)
            val path = Path().apply { moveTo(x1, ty); quadraticTo((x1 + x2) / 2, ty + (if (up) -1 else 1) * sp * 0.9f, x2, ty) }
            drawPath(path, color, style = Stroke(width = sp * 0.16f))
        }
    }
    n.chord?.let {
        val r = measurer.measure(it, chordStyle)
        drawText(r, topLeft = Offset(x(n.x), y(maxOf(10.0, n.stemEnd + 1.5) + 3.0) - r.size.height / 2f))
    }
    n.label?.let {
        val r = measurer.measure(it, wordStyle.copy(color = if (n.mark == StaffNote.Mark.NONE) Ink.inkSoft else color))
        val low = labelAt ?: labelLow(n)
        drawText(r, topLeft = Offset(x(n.x + Engraver.HEAD_W / 2) - r.size.width / 2f, y((low - 3).toDouble())))
    }
}
