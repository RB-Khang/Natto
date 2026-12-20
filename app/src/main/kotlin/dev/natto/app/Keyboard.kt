package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.natto.core.Pitch

/**
 * How a key is coloured: the right answer (green), the wrong pick (persimmon), LIT = "look here"
 * (the next key to play, the colour note: persimmon tint and outline), GHOST = a black key shown
 * for comparison only (grey: the reference note of F-5), or plain.
 */
enum class KeyMark { NONE, RIGHT, WRONG, LIT, GHOST }

/** A mark on a key (F-4's degree circles, F-5's scale dots). */
data class KeyDot(val text: String? = null, val style: Style = Style.INK) {
    /** ACCENT = filled persimmon (chord tones, the colour note); OUTLINE = dashed ring (fill-ins); INK = a small dot (in the scale). */
    enum class Style { ACCENT, OUTLINE, INK }
}

private val BLACK_PCS = setOf(1, 3, 6, 8, 10)
fun isBlackKey(midi: Int) = Math.floorMod(midi, 12) in BLACK_PCS

/** "Đô, C4" / "Đô thăng, C♯4" (VI), "C4" / "C♯4" (EN): what TalkBack reads for a key. */
fun keyLabel(midi: Int, lang: Lang): String {
    val p = Pitch.sharpOf(midi)
    if (lang == Lang.EN) return p.name
    val solfege = SOLFEGE.getValue(p.letter) + if (p.alter == 1) " thăng" else ""
    return "$solfege, ${p.name}"
}

/** "Mi giáng, E♭4" / "E♭4": a spelled pitch as TalkBack reads it. */
fun spokenName(p: Pitch, lang: Lang): String {
    if (lang == Lang.EN) return p.name
    val acc = when (p.alter) { 1 -> " thăng"; -1 -> " giáng"; 2 -> " thăng kép"; -2 -> " giáng kép"; else -> "" }
    return "${SOLFEGE.getValue(p.letter)}$acc, ${p.name}"
}

/**
 * The on-screen piano (final design: an octave + 1, C to C): [whiteCount] white keys from [lowMidi]
 * (a white key), letters and Đô–Rê–Mi on the white keys, the black keys over them. Keys fill the
 * width: 8 white keys on a 360 dp phone with 16 dp margins are ~41 dp wide (most phones: ≥ 44 dp)
 * and 168 dp tall; black keys are 62 % as wide and 60 % as tall, each its own button for TalkBack.
 */
@Composable
fun PianoKeyboard(
    lowMidi: Int,
    onKey: (Int) -> Unit,
    modifier: Modifier = Modifier,
    whiteCount: Int = 8,
    marks: Map<Int, KeyMark> = emptyMap(),
    dots: Map<Int, KeyDot> = emptyMap(),
    labels: Boolean = true,
    height: Dp = 168.dp,
    /** How keys are spelled for TalkBack where it matters (E♭4, not D♯4); others: sharps. */
    spelling: Map<Int, Pitch> = emptyMap(),
) {
    require(!isBlackKey(lowMidi)) { "the keyboard starts on a white key" }
    val lang = LocalLang.current
    val whites = generateSequence(lowMidi) { it + 1 }.filter { !isBlackKey(it) }.take(whiteCount).toList()
    BoxWithConstraints(modifier.fillMaxWidth().height(height)) {
        val w = maxWidth / whiteCount
        val shape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
        whites.forEachIndexed { i, midi ->
            val mark = marks[midi] ?: KeyMark.NONE
            val p = Pitch.sharpOf(midi)
            Key(midi, lang, spelling[midi], onKey, Modifier.offset(x = w * i).width(w).height(height)
                .background(when (mark) { KeyMark.RIGHT -> doneTint; KeyMark.WRONG, KeyMark.LIT -> Ink.persimmonTint; else -> Ink.card }, shape)
                .border(if (mark == KeyMark.LIT) 2.dp else 1.dp, if (mark == KeyMark.LIT) Ink.persimmon else Ink.rule, shape)) {
                Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    dots[midi]?.let { Dot(it) }
                    if (labels) {
                        val c = when (mark) { KeyMark.RIGHT -> Ink.done; KeyMark.WRONG, KeyMark.LIT -> Ink.persimmonDeep; else -> Ink.ink }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(p.letter.name, style = MaterialTheme.typography.titleMedium, color = c)
                            Text(SOLFEGE.getValue(p.letter), style = MaterialTheme.typography.labelMedium, color = if (mark == KeyMark.NONE) Ink.muted else c)
                        }
                    }
                }
            }
        }
        // Black keys after the white ones: drawn on top and hit first.
        val bw = w * 0.62f
        whites.dropLast(1).forEachIndexed { i, white ->
            val midi = white + 1
            if (!isBlackKey(midi)) return@forEachIndexed
            val mark = marks[midi] ?: KeyMark.NONE
            Key(midi, lang, spelling[midi], onKey, Modifier.offset(x = w * (i + 1) - bw / 2).width(bw).height(height * 0.6f)
                .background(when (mark) { KeyMark.RIGHT -> Ink.done; KeyMark.WRONG, KeyMark.LIT -> Ink.persimmon; KeyMark.GHOST -> Ink.muted.copy(alpha = 0.55f); else -> Ink.ink }, shape)) {
                Box(Modifier.align(Alignment.BottomCenter).padding(bottom = 6.dp)) { dots[midi]?.let { Dot(it, onBlack = true) } }
            }
        }
    }
}

@Composable
private fun Dot(d: KeyDot, onBlack: Boolean = false) {
    when (d.style) {
        KeyDot.Style.INK -> Box(Modifier.size(8.dp).background(if (onBlack) Ink.card else Ink.ink, CircleShape))
        KeyDot.Style.ACCENT -> Box(Modifier.size(24.dp).background(Ink.persimmon, CircleShape), contentAlignment = Alignment.Center) {
            d.text?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = Ink.card) }
        }
        KeyDot.Style.OUTLINE -> Box(Modifier.size(24.dp).drawBehind {
            drawCircle(Ink.muted, radius = size.minDimension / 2 - 1.dp.toPx(),
                style = Stroke(1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 2.5.dp.toPx()))))
        }, contentAlignment = Alignment.Center) {
            d.text?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = if (onBlack) Ink.card else Ink.inkSoft) }
        }
    }
}

@Composable
private fun Key(midi: Int, lang: Lang, spelled: Pitch?, onKey: (Int) -> Unit, modifier: Modifier, content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    val label = spelled?.let { spokenName(it, lang) } ?: keyLabel(midi, lang)
    Box(modifier.semantics(mergeDescendants = true) { contentDescription = label }
        .clickable(role = Role.Button) { onKey(midi) }, content = content)
}

private val doneTint = Ink.done.copy(alpha = 0.14f)
