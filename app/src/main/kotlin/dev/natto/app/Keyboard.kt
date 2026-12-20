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

/** How a key is coloured: the right answer (green), the wrong pick (persimmon), or plain. */
enum class KeyMark { NONE, RIGHT, WRONG }

private val BLACK_PCS = setOf(1, 3, 6, 8, 10)
fun isBlackKey(midi: Int) = Math.floorMod(midi, 12) in BLACK_PCS

/** "Đô, C4" / "Đô thăng, C♯4" (VI), "C4" / "C♯4" (EN): what TalkBack reads for a key. */
fun keyLabel(midi: Int, lang: Lang): String {
    val p = Pitch.sharpOf(midi)
    if (lang == Lang.EN) return p.name
    val solfege = SOLFEGE.getValue(p.letter) + if (p.alter == 1) " thăng" else ""
    return "$solfege, ${p.name}"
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
    height: Dp = 168.dp,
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
            Key(midi, lang, onKey, Modifier.offset(x = w * i).width(w).height(height)
                .background(when (mark) { KeyMark.RIGHT -> doneTint; KeyMark.WRONG -> Ink.persimmonTint; else -> Ink.card }, shape)
                .border(1.dp, Ink.rule, shape)) {
                Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(0.dp)) {
                    val c = when (mark) { KeyMark.RIGHT -> Ink.done; KeyMark.WRONG -> Ink.persimmonDeep; else -> Ink.ink }
                    Text(p.letter.name, style = MaterialTheme.typography.titleMedium, color = c)
                    Text(SOLFEGE.getValue(p.letter), style = MaterialTheme.typography.labelMedium, color = if (mark == KeyMark.NONE) Ink.muted else c)
                }
            }
        }
        // Black keys after the white ones: drawn on top and hit first.
        val bw = w * 0.62f
        whites.dropLast(1).forEachIndexed { i, white ->
            val midi = white + 1
            if (!isBlackKey(midi)) return@forEachIndexed
            val mark = marks[midi] ?: KeyMark.NONE
            Key(midi, lang, onKey, Modifier.offset(x = w * (i + 1) - bw / 2).width(bw).height(height * 0.6f)
                .background(when (mark) { KeyMark.RIGHT -> Ink.done; KeyMark.WRONG -> Ink.persimmon; else -> Ink.ink }, shape)) {}
        }
    }
}

@Composable
private fun Key(midi: Int, lang: Lang, onKey: (Int) -> Unit, modifier: Modifier, content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit) {
    val label = keyLabel(midi, lang)
    Box(modifier.semantics(mergeDescendants = true) { contentDescription = label }
        .clickable(role = Role.Button) { onKey(midi) }, content = content)
}

private val doneTint = Ink.done.copy(alpha = 0.14f)
