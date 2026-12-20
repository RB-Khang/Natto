package dev.natto.app

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import dev.natto.core.PPQ
import dev.natto.core.TimeSig
import dev.natto.core.Answer
import dev.natto.core.Clef
import dev.natto.core.Engraver
import dev.natto.core.Event
import dev.natto.core.GoalProgress
import dev.natto.core.LatencyGrade
import dev.natto.core.Pitch
import dev.natto.core.RhythmChapter
import dev.natto.core.Rhythms
import dev.natto.core.Score
import dev.natto.core.StaffNote
import dev.natto.core.TapGrade
import dev.natto.core.ValueQuestion
import dev.natto.core.gradeTapsWithLatency
import dev.natto.core.onsets
import kotlinx.coroutines.delay

private val B4 = Pitch.parse("B4")   // rhythms sit on the middle line: only the length is read

/** "1½" / "½" / "2": beats as a musician says them. */
fun beatsLabel(b: Double): String = when (b) { 0.5 -> "½"; 1.5 -> "1½"; else -> "${b.toInt()}" }

/** The Vietnamese/English name of a note value or rest ("Nốt trắng chấm dôi", "Dấu lặng đơn"). */
fun valueName(q: ValueQuestion, lang: Lang): String {
    val d = q.duration
    val vi = if (q.rest) when (d.base) { 1 -> "Dấu lặng tròn"; 2 -> "Dấu lặng trắng"; 4 -> "Dấu lặng đen"; else -> "Dấu lặng đơn" }
        else when (d.base) { 1 -> "Nốt tròn"; 2 -> "Nốt trắng"; 4 -> "Nốt đen"; else -> "Nốt móc đơn" } + if (d.dots > 0) " chấm dôi" else ""
    val en = if (q.rest) when (d.base) { 1 -> "Whole rest"; 2 -> "Half rest"; 4 -> "Quarter rest"; else -> "Eighth rest" }
        else (if (d.dots > 0) "Dotted " else "") + when (d.base) { 1 -> "whole note"; 2 -> "half note"; 4 -> "quarter note"; else -> "eighth note" }.let { if (d.dots > 0) it else it.replaceFirstChar { c -> c.uppercase() } }
    return if (lang == Lang.VI) vi else en
}

/** Trường độ: a note or rest on the staff, "how many beats?" (in 4/4, a quarter = one beat). */
@Composable
fun ValuesScreen(onBack: () -> Unit, onNext: () -> Unit) {
    val lang = LocalLang.current
    val ch = RhythmChapter.VALUES
    var answers by remember { mutableStateOf(listOf<Answer>()) }
    var q by remember { mutableStateOf(Rhythms.nextValue(null)) }
    var picked by remember(q) { mutableStateOf<Double?>(null) }
    val askedAt = remember(q) { System.currentTimeMillis() }
    val right = picked?.let { it == q.beats }
    LaunchedEffect(right) { if (right == true) { delay(800); q = Rhythms.nextValue(q) } }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_QUESTION, onBack, onNext) {
        Text(t(S.VALUES_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        val shape = RoundedCornerShape(16.dp)
        Box(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            val n = if (q.rest) StaffNote.rest(q.duration) else StaffNote.note(B4, q.duration,
                when (right) { true -> StaffNote.Mark.RIGHT; false -> StaffNote.Mark.WRONG; null -> StaffNote.Mark.NONE })
            StaffView(Score(Clef.TREBLE, notes = listOf(n)), description = if (picked != null) valueName(q, lang) else t(S.STAFF_NOTE), space = 14.dp)
        }
        Text(t(S.VALUES_ASK), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Rhythms.BEAT_CHOICES.forEach { b ->
                val state = when { picked == null -> 0; b == q.beats -> 1; b == picked -> 2; else -> 0 }
                OutlinedButton(onClick = {
                    if (picked == null) { picked = b; answers = answers + Answer(b == q.beats, (System.currentTimeMillis() - askedAt).toInt()) }
                }, modifier = Modifier.weight(1f).heightIn(min = 52.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = when (state) { 1 -> Ink.done.copy(alpha = 0.14f); 2 -> Ink.persimmonTint; else -> Ink.card })) {
                    Text(beatsLabel(b), style = MaterialTheme.typography.titleMedium, color = Ink.ink)
                }
            }
        }
        if (picked != null) {
            Text("${valueName(q, lang)} = ${beatsLabel(q.beats)} ${t(S.BEATS)}", style = MaterialTheme.typography.bodyLarge,
                color = if (right == true) Ink.done else Ink.persimmonDeep)
            if (right == false) Button(onClick = { q = Rhythms.nextValue(q) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_QUESTION)) }
        }
    }
}

/** A run of the clock: the learner tapping (graded at the end) or the answer being played (watched). */
private data class TapRun(val tapping: Boolean, val t0: Long)

/**
 * Gõ nhịp: read a one-bar rhythm, press Start: the pad counts down 4-3-2-1 with the clicks, then
 * says "Gõ!" while the metronome keeps the beat. "Xem đáp án" writes the count under the notes and
 * plays the bar with a playhead. After a try, a timeline sets the right hits against your taps.
 * Graded with the phone's output delay taken out; taps are timed from the touch events (uptime ms).
 */
@Composable
fun TapScreen(ch: RhythmChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val sound = LocalSound.current
    val bpm = 72.0
    val beatMs = 60_000.0 / bpm
    val countIn = ch.time.beats
    val beats = ch.bars * ch.time.beats                                   // the whole item (TAP_SYNC: two bars)
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var bar by remember(ch) { mutableStateOf(Rhythms.nextBar(ch)) }
    var run by remember(ch, bar) { mutableStateOf<TapRun?>(null) }
    var nowBeat by remember(ch, bar) { mutableStateOf(-99.0) }            // beats since the downbeat (< 0 = counting in)
    var taps by remember(ch, bar) { mutableStateOf(listOf<Int>()) }
    var grade by remember(ch, bar) { mutableStateOf<LatencyGrade?>(null) }
    var showAnswer by remember(ch, bar) { mutableStateOf(false) }

    fun go(tapping: Boolean) {
        if (tapping) { taps = emptyList(); grade = null }
        else showAnswer = true
        sound.play(if (tapping) "metronome" else "bar-heard",
            if (tapping) Rhythms.metronome(ch.time, ch.bars, countIn, bpm) else Rhythms.barPhrase(bar, ch.time, bpm, swing = ch.swing))
        run = TapRun(tapping, SystemClock.uptimeMillis() + (countIn * beatMs).toLong())
    }
    LaunchedEffect(run) {
        val r = run ?: return@LaunchedEffect
        val end = r.t0 + (beats * beatMs).toLong() + 450
        // Also capped by its own elapsed time, so it ends even where the clocks disagree (tests).
        val cap = (countIn + beats) * beatMs + 600
        var waited = 0
        while (SystemClock.uptimeMillis() < end && waited < cap) {
            nowBeat = (SystemClock.uptimeMillis() - r.t0) / beatMs
            delay(16); waited += 16
        }
        if (r.tapping) {
            val g = gradeTapsWithLatency(bar, ch.time, bpm, taps, swing = ch.swing)
            grade = g; answers = answers + Answer(g.clean, 0); showAnswer = true
        }
        nowBeat = -99.0; run = null
    }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_BAR, onBack, onNext) {
        Text(t(S.TAP_LEAD).replace("%d", "${bpm.toInt()}"), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        if (ch.swing) Text(t(S.TAP_SWING_NOTE), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        val playhead = run?.takeIf { !it.tapping && nowBeat >= 0 }?.let { Rhythms.eventAt(bar, (nowBeat * PPQ).toInt(), ch.swing) }
        val labels = Rhythms.countLabels(bar, ch.time)
        val shape = RoundedCornerShape(16.dp)
        BoxWithConstraints(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            val score = barScore(ch, bar, grade, if (showAnswer) labels else null, playhead)
            // Two bars on one line: the staff shrinks to fit the card (never above 12 dp a space).
            val space = minOf(12.dp, (maxWidth - 16.dp) / Engraver.layout(score).width.toFloat())
            StaffView(score, description = t(S.STAFF_NOTE) + if (showAnswer) ": " + labels.joinToString(" ") else "", space = space, alignLabels = true)
        }
        // The pad: counts down during the count-in, says "Gõ!" during the bar; a press counts the moment the finger lands.
        val r = run
        val tapping = r?.tapping == true
        val padDesc = t(S.TAP_PAD)
        Box(Modifier.fillMaxWidth().height(150.dp)
            .background(if (tapping && nowBeat >= 0) Ink.persimmonTint else Ink.paperDeep, RoundedCornerShape(20.dp))
            .border(2.dp, if (tapping) Ink.persimmon else Ink.rule, RoundedCornerShape(20.dp))
            .semantics { contentDescription = padDesc; role = Role.Button }
            .pointerInput(r) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val at = r?.let { (down.uptimeMillis - it.t0).toInt() }
                    if (r?.tapping == true && at != null && at > -beatMs / 2) taps = taps + at
                }
            }, contentAlignment = Alignment.Center) {
            when {
                r != null && nowBeat < 0 -> Text("${kotlin.math.ceil(-nowBeat).toInt().coerceIn(1, countIn)}",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 56.sp), color = Ink.ink)
                r != null -> androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (tapping) t(S.TAP_NOW) else t(S.DEMO_PLAYING), style = MaterialTheme.typography.headlineMedium,
                        color = if (tapping) Ink.persimmonDeep else Ink.inkSoft)
                    Text("${nowBeat.toInt().coerceIn(0, beats - 1) % ch.time.beats + 1}", style = MaterialTheme.typography.titleLarge, color = Ink.muted)
                }
                else -> Text(t(S.TAP_PAD), style = MaterialTheme.typography.titleLarge, color = Ink.muted)
            }
        }
        grade?.let { g ->
            Text((if (g.clean) t(S.TAP_CLEAN) else t(S.TAP_RESULT).replace("%1", "${g.score.onTime}").replace("%2", "${g.score.results.size}")) +
                (if (g.score.extraTaps > 0) " · " + t(S.TAP_EXTRA).replace("%d", "${g.score.extraTaps}") else "") +
                (if (g.score.results.any { it.grade == TapGrade.EARLY }) " · " + t(S.TAP_EARLY) else "") +
                (if (g.score.results.any { it.grade == TapGrade.LATE }) " · " + t(S.TAP_LATE) else ""),
                style = MaterialTheme.typography.bodyLarge, color = if (g.clean) Ink.done else Ink.persimmonDeep)
            TapTimeline(ch.time, beats, bpm, g, taps)
        }
        if (r == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { go(false) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(t(S.SHOW_ANSWER), color = Ink.ink) }
                Button(onClick = { go(true) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(if (grade == null) t(S.TAP_START) else t(S.TAP_AGAIN)) }
            }
            if (grade != null) OutlinedButton(onClick = { sound.stop(); bar = Rhythms.nextBar(ch, bar) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                Text(t(S.NEXT_BAR), color = Ink.persimmonDeep)
            }
        }
    }
}

/**
 * The answer against the try, over the item's [beats] (one or two bars): beat lines 1..4 per bar, the right hits on top (green on
 * time, orange early/late, hollow missed), your taps below (delay taken out; grey = an extra tap).
 */
@Composable
private fun TapTimeline(time: TimeSig, beats: Int, bpm: Double, g: LatencyGrade, taps: List<Int>) {
    val measurer = rememberTextMeasurer()
    val label = MaterialTheme.typography.labelMedium
    val rowRight = t(S.ROW_RIGHT); val rowYou = t(S.ROW_YOU)
    val desc = "$rowRight / $rowYou"
    Canvas(Modifier.fillMaxWidth().height(96.dp).semantics { contentDescription = desc }) {
        val beatMs = 60_000.0 / bpm
        val left = 44.dp.toPx(); val right = size.width - 8.dp.toPx()
        val from = -beatMs / 2; val to = beats * beatMs + beatMs / 2
        fun x(ms: Double) = (left + (ms - from) / (to - from) * (right - left)).toFloat()
        val yTop = 30.dp.toPx(); val yBottom = 70.dp.toPx()
        for (b in 0..beats) {
            val bx = x(b * beatMs)
            drawLine(if (b % time.beats == 0) Ink.rule else Ink.hairline, Offset(bx, 14.dp.toPx()), Offset(bx, size.height - 6.dp.toPx()), 1.dp.toPx())
            if (b < beats) drawText(measurer.measure("${b % time.beats + 1}", label.copy(color = Ink.muted)), topLeft = Offset(bx + 3.dp.toPx(), 0f))
        }
        drawText(measurer.measure(rowRight, label.copy(color = Ink.inkSoft)), topLeft = Offset(0f, yTop - 8.dp.toPx()))
        drawText(measurer.measure(rowYou, label.copy(color = Ink.inkSoft)), topLeft = Offset(0f, yBottom - 8.dp.toPx()))
        val used = mutableSetOf<Int>()
        g.score.results.forEach { res ->
            val c = when (res.grade) { TapGrade.ON_TIME -> Ink.done; TapGrade.MISSED -> Ink.persimmon; else -> Ink.persimmon }
            val cx = x(res.expectedMs.toDouble())
            if (res.grade == TapGrade.MISSED) drawCircle(c, 7.dp.toPx(), Offset(cx, yTop), style = Stroke(2.dp.toPx()))
            else drawCircle(c, 7.dp.toPx(), Offset(cx, yTop))
            res.tappedMs?.let { tm ->
                used += tm
                val tx = x(tm.toDouble())
                drawLine(c, Offset(tx, yBottom - 10.dp.toPx()), Offset(tx, yBottom + 10.dp.toPx()), 3.dp.toPx())
                drawLine(c.copy(alpha = 0.35f), Offset(cx, yTop + 7.dp.toPx()), Offset(tx, yBottom - 10.dp.toPx()), 1.dp.toPx())
            }
        }
        // Extra taps (not matched to any hit), with the same delay taken out.
        taps.map { it - g.latencyMs }.filter { it !in used && it >= from && it <= to }.forEach { tm ->
            val tx = x(tm.toDouble())
            drawLine(Ink.muted, Offset(tx, yBottom - 10.dp.toPx()), Offset(tx, yBottom + 10.dp.toPx()), 3.dp.toPx())
        }
    }
}

/** The bar on the middle line, with each hit green/orange after grading (a tied continuation follows its hit); "Swing" written above a swing item. */
private fun barScore(ch: RhythmChapter, bar: List<Event>, grade: LatencyGrade?, labels: List<String>?, playhead: Int?): Score {
    val hitIndex = HashMap<Int, Int>()      // event index → hit number
    var tiedIn = false; var h = 0
    bar.forEachIndexed { i, e ->
        if (!e.rest && !tiedIn) hitIndex[i] = h++ else if (!e.rest && tiedIn) hitIndex[i] = h - 1
        tiedIn = !e.rest && e.tiedToNext
    }
    check(h == onsets(bar).size)
    return Score(Clef.TREBLE, time = ch.time, notes = bar.mapIndexed { i, e ->
        val label = labels?.getOrNull(i)
        if (e.rest) StaffNote(emptyList(), e.duration, rest = true, label = label, mark = if (playhead == i) StaffNote.Mark.CURRENT else StaffNote.Mark.NONE) else {
            val r = grade?.score?.results?.getOrNull(hitIndex.getValue(i))
            val mark = when {
                playhead == i -> StaffNote.Mark.CURRENT
                r == null -> StaffNote.Mark.NONE
                r.grade == TapGrade.ON_TIME -> StaffNote.Mark.RIGHT
                else -> StaffNote.Mark.WRONG
            }
            StaffNote(listOf(B4), e.duration, tieToNext = e.tiedToNext, chord = if (ch.swing && i == 0) "Swing" else null, mark = mark, label = label)
        }
    })
}

