package dev.natto.app

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.natto.core.Answer
import dev.natto.core.Drum
import dev.natto.core.DrumBar
import dev.natto.core.DrumChapter
import dev.natto.core.DrumGrade
import dev.natto.core.Drums
import dev.natto.core.Engraver
import dev.natto.core.GoalProgress
import dev.natto.core.Score
import dev.natto.core.StaffNote
import dev.natto.core.TapGrade
import dev.natto.core.TapScore
import kotlinx.coroutines.delay

private const val TIMES = 2     // the bar is played twice in a row

/**
 * Gõ groove (Part 8): a one-bar groove on the drum staff; Start → four stick clicks, then the
 * app plays the hi-hat twice through the bar while you tap the kick (left pad) and snare (right
 * pad). Each pad sounds its drum when touched. Graded per pad with the phone's output delay taken
 * out (one delay for both). "Xem đáp án" plays the whole groove with a playhead.
 */
@Composable
fun DrumTapScreen(ch: DrumChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val sound = LocalSound.current
    val bpm = Drums.BPM
    val beatMs = 60_000.0 / bpm
    val countIn = 4
    val beats = 4 * TIMES
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var bar by remember(ch) { mutableStateOf(Drums.next(ch, null)) }
    var run by remember(ch, bar) { mutableStateOf<DrumRun?>(null) }
    var nowBeat by remember(ch, bar) { mutableStateOf(-99.0) }
    var kickTaps by remember(ch, bar) { mutableStateOf(listOf<Int>()) }
    var snareTaps by remember(ch, bar) { mutableStateOf(listOf<Int>()) }
    var grade by remember(ch, bar) { mutableStateOf<DrumGrade?>(null) }

    fun go(tapping: Boolean) {
        if (tapping) { kickTaps = emptyList(); snareTaps = emptyList(); grade = null }
        sound.play(if (tapping) "drum-tap" else "drum-heard",
            Drums.phrase(bar, bpm, TIMES, countIn, only = if (tapping) setOf(Drum.HIHAT) else null))
        run = DrumRun(tapping, SystemClock.uptimeMillis() + (countIn * beatMs).toLong())
    }
    LaunchedEffect(run) {
        val r = run ?: return@LaunchedEffect
        val end = r.t0 + (beats * beatMs).toLong() + 450
        val cap = (countIn + beats) * beatMs + 600
        var waited = 0
        while (SystemClock.uptimeMillis() < end && waited < cap) {
            nowBeat = (SystemClock.uptimeMillis() - r.t0) / beatMs
            delay(16); waited += 16
        }
        if (r.tapping) {
            val g = Drums.grade(bar, bpm, TIMES, kickTaps, snareTaps)
            grade = g; answers = answers + Answer(g.clean, 0)
        }
        nowBeat = -99.0; run = null
    }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_BAR, onBack, onNext) {
        Text(t(S.DRUM_LEAD).replace("%d", "${bpm.toInt()}"), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        val slot = run?.takeIf { !it.tapping && nowBeat >= 0 }?.let { ((nowBeat * 4).toInt() % 16) }
        val shape = RoundedCornerShape(16.dp)
        BoxWithConstraints(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            val score = drumScore(bar, grade, slot)
            val space = minOf(12.dp, (maxWidth - 16.dp) / Engraver.layout(score).width.toFloat())
            StaffView(score, description = t(S.STAFF_NOTE) + ": " + drumDescription(bar, LocalLang.current), space = space)
        }
        val r = run
        val tapping = r?.tapping == true
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(Drum.KICK to S.PAD_KICK, Drum.SNARE to S.PAD_SNARE).forEach { (drum, label) ->
                val name = t(label)
                Box(Modifier.weight(1f).height(150.dp)
                    .background(if (tapping && nowBeat >= 0) Ink.persimmonTint else Ink.paperDeep, RoundedCornerShape(20.dp))
                    .border(2.dp, if (tapping) Ink.persimmon else Ink.rule, RoundedCornerShape(20.dp))
                    .semantics { contentDescription = name; role = Role.Button }
                    .pointerInput(r) {
                        awaitEachGesture {
                            val down = awaitFirstDown()
                            sound.tap(drum.key, Drums.CHANNEL)
                            val at = r?.let { (down.uptimeMillis - it.t0).toInt() }
                            if (r?.tapping == true && at != null && at > -beatMs / 2) {
                                if (drum == Drum.KICK) kickTaps = kickTaps + at else snareTaps = snareTaps + at
                            }
                        }
                    }, contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(name, style = MaterialTheme.typography.titleLarge, color = if (tapping) Ink.persimmonDeep else Ink.ink)
                        when {
                            r != null && nowBeat < 0 -> Text("${kotlin.math.ceil(-nowBeat).toInt().coerceIn(1, countIn)}",
                                style = MaterialTheme.typography.headlineMedium.copy(fontSize = 40.sp), color = Ink.ink)
                            r != null -> Text("${nowBeat.toInt().coerceIn(0, beats - 1) % 4 + 1}", style = MaterialTheme.typography.titleLarge, color = Ink.muted)
                        }
                    }
                }
            }
        }
        grade?.let { g ->
            Text((if (g.clean) t(S.TAP_CLEAN) else t(S.TAP_RESULT).replace("%1", "${g.onTime}").replace("%2", "${g.hits}")) +
                (g.kick.extraTaps + g.snare.extraTaps).let { if (it > 0) " · " + t(S.TAP_EXTRA).replace("%d", "$it") else "" },
                style = MaterialTheme.typography.bodyLarge, color = if (g.clean) Ink.done else Ink.persimmonDeep)
            DrumTimeline(beats, bpm, listOf(t(S.PAD_KICK) to (g.kick to kickTaps), t(S.PAD_SNARE) to (g.snare to snareTaps)), g.latencyMs)
        }
        if (r == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { go(false) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(t(S.SHOW_ANSWER), color = Ink.ink) }
                Button(onClick = { go(true) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(if (grade == null) t(S.TAP_START) else t(S.TAP_AGAIN)) }
            }
            if (grade != null) OutlinedButton(onClick = { sound.stop(); bar = Drums.next(ch, bar) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(t(S.NEXT_BAR), color = Ink.persimmonDeep)
            }
        }
    }
}

private data class DrumRun(val tapping: Boolean, val t0: Long)

/** "Kick 1 · 3; Snare 2 · 4" for TalkBack. */
private fun drumDescription(bar: DrumBar, lang: Lang): String =
    listOf(Drum.HIHAT, Drum.KICK, Drum.SNARE).joinToString("; ") { d -> (if (lang == Lang.VI) d.vi else d.en) + " " + Drums.countOf(bar, d) }

/**
 * The groove with "×2" above it; after a try each kick and snare head is green if both of its hits
 * (one per time through) were on time, else persimmon; the hi-hat stays ink. [slot] = the playhead.
 */
private fun drumScore(bar: DrumBar, grade: DrumGrade?, slot: Int?): Score {
    val base = bar.score()
    val slots = bar.noteSlots()
    val playing = slot?.let { s -> slots.indexOfLast { it <= s } }
    fun ok(d: Drum, s: Int, score: TapScore): Boolean {
        val i = bar.slots(d).indexOf(s); val n = bar.slots(d).size
        return (0 until TIMES).all { rep -> score.results.getOrNull(rep * n + i)?.grade == TapGrade.ON_TIME }
    }
    return base.copy(notes = base.notes.mapIndexed { i, note ->
        val s = slots[i]
        val marks = if (grade == null || note.rest) emptyMap() else buildMap {
            if (Drum.KICK.pitch in note.pitches) put(Drum.KICK.pitch, if (ok(Drum.KICK, s, grade.kick)) StaffNote.Mark.RIGHT else StaffNote.Mark.WRONG)
            if (Drum.SNARE.pitch in note.pitches) put(Drum.SNARE.pitch, if (ok(Drum.SNARE, s, grade.snare)) StaffNote.Mark.RIGHT else StaffNote.Mark.WRONG)
        }
        note.copy(headMarks = marks, chord = if (i == 0) "×2" else null, mark = if (playing == i) StaffNote.Mark.CURRENT else StaffNote.Mark.NONE)
    })
}

/**
 * One lane per pad over the [beats]: the right hits as dots (green on time, persimmon early/late,
 * hollow missed), your taps as ticks (delay taken out; grey = an extra tap).
 */
@Composable
private fun DrumTimeline(beats: Int, bpm: Double, lanes: List<Pair<String, Pair<TapScore, List<Int>>>>, latencyMs: Int) {
    val measurer = rememberTextMeasurer()
    val label = MaterialTheme.typography.labelMedium
    val desc = lanes.joinToString(" / ") { it.first }
    Canvas(Modifier.fillMaxWidth().height((24 + 36 * lanes.size).dp).semantics { contentDescription = desc }) {
        val beatMs = 60_000.0 / bpm
        val left = 52.dp.toPx(); val right = size.width - 8.dp.toPx()
        val from = -beatMs / 2; val to = beats * beatMs + beatMs / 2
        fun x(ms: Double) = (left + (ms - from) / (to - from) * (right - left)).toFloat()
        for (b in 0..beats) {
            val bx = x(b * beatMs)
            drawLine(if (b % 4 == 0) Ink.rule else Ink.hairline, Offset(bx, 16.dp.toPx()), Offset(bx, size.height), 1.dp.toPx())
            if (b < beats) drawText(measurer.measure("${b % 4 + 1}", label.copy(color = Ink.muted)), topLeft = Offset(bx + 3.dp.toPx(), 0f))
        }
        lanes.forEachIndexed { li, (name, pair) ->
            val (score, taps) = pair
            val y = (24 + 36 * li + 18).dp.toPx()
            drawText(measurer.measure(name, label.copy(color = Ink.inkSoft)), topLeft = Offset(0f, y - 9.dp.toPx()))
            val used = mutableSetOf<Int>()
            score.results.forEach { res ->
                val c = if (res.grade == TapGrade.ON_TIME) Ink.done else Ink.persimmon
                val cx = x(res.expectedMs.toDouble())
                if (res.grade == TapGrade.MISSED) drawCircle(c, 6.dp.toPx(), Offset(cx, y), style = Stroke(2.dp.toPx()))
                else drawCircle(c.copy(alpha = 0.3f), 6.dp.toPx(), Offset(cx, y))
                res.tappedMs?.let { tm -> used += tm; val tx = x(tm.toDouble()); drawLine(c, Offset(tx, y - 11.dp.toPx()), Offset(tx, y + 11.dp.toPx()), 3.dp.toPx()) }
            }
            taps.map { it - latencyMs }.filter { it !in used && it >= from && it <= to }.forEach { tm ->
                val tx = x(tm.toDouble()); drawLine(Ink.muted, Offset(tx, y - 11.dp.toPx()), Offset(tx, y + 11.dp.toPx()), 3.dp.toPx())
            }
        }
    }
}
