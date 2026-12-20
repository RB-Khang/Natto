package dev.natto.app

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import dev.natto.core.Answer
import dev.natto.core.Clef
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

private enum class TapPhase { READY, RUNNING, GRADED }

/**
 * Gõ nhịp: read a one-bar rhythm, press Start, hear four count-in clicks, then tap the rhythm on the
 * pad while the metronome keeps the beat. Graded with the phone's output delay taken out; the bar
 * then shows each hit right or wrong and can be heard as written. Taps are timed from the touch
 * events themselves (uptime ms), not from when the app gets round to them.
 */
@Composable
fun TapScreen(ch: RhythmChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val sound = LocalSound.current
    val bpm = 72.0
    val beatMs = 60_000.0 / bpm
    val countIn = ch.time.beats
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var bar by remember(ch) { mutableStateOf(Rhythms.nextBar(ch)) }
    var phase by remember(ch, bar) { mutableStateOf(TapPhase.READY) }
    var t0 by remember(ch, bar) { mutableLongStateOf(0L) }                // uptime of the bar's downbeat
    var taps by remember(ch, bar) { mutableStateOf(listOf<Int>()) }
    var grade by remember(ch, bar) { mutableStateOf<LatencyGrade?>(null) }
    var beat by remember(ch, bar) { mutableIntStateOf(-1) }                // the beat lit while running

    fun start() {
        taps = emptyList(); grade = null
        sound.play("metronome", Rhythms.metronome(ch.time, 1, countIn, bpm))
        t0 = SystemClock.uptimeMillis() + (countIn * beatMs).toLong()
        phase = TapPhase.RUNNING
    }
    LaunchedEffect(phase, t0) {
        if (phase != TapPhase.RUNNING) return@LaunchedEffect
        val end = t0 + (ch.time.beats * beatMs).toLong() + 450
        // Also capped by its own elapsed time, so it ends even where the clocks disagree (tests).
        val cap = (countIn + ch.time.beats) * beatMs + 600
        var waited = 0
        while (SystemClock.uptimeMillis() < end && waited < cap) {
            beat = ((SystemClock.uptimeMillis() - t0 + countIn * beatMs) / beatMs).toInt()
            delay(16); waited += 16
        }
        val g = gradeTapsWithLatency(bar, ch.time, bpm, taps)
        grade = g; answers = answers + Answer(g.clean, 0); phase = TapPhase.GRADED; beat = -1
    }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_BAR, onBack, onNext) {
        Text(t(S.TAP_LEAD).replace("%d", "${bpm.toInt()}"), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        val shape = RoundedCornerShape(16.dp)
        Box(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            StaffView(barScore(ch, bar, grade), description = t(S.STAFF_NOTE), space = 12.dp)
        }
        // Count: the four (or three) beats, lit as they pass; the count-in beats in grey.
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            (0 until countIn + ch.time.beats).forEach { b ->
                val lit = b == beat
                val inBar = b >= countIn
                Box(Modifier.padding(horizontal = 4.dp).size(if (lit) 16.dp else 12.dp)
                    .background(when { lit && inBar -> Ink.persimmon; lit -> Ink.ink; inBar -> Ink.hairline; else -> Ink.paperDeep }, CircleShape)
                    .border(1.dp, if (inBar) Ink.rule else Ink.hairline, CircleShape))
            }
        }
        // The pad: a press counts the moment the finger lands.
        val running = phase == TapPhase.RUNNING
        val padDesc = t(S.TAP_PAD)
        Box(Modifier.fillMaxWidth().height(150.dp)
            .background(if (running) Ink.persimmonTint else Ink.paperDeep, RoundedCornerShape(20.dp))
            .border(2.dp, if (running) Ink.persimmon else Ink.rule, RoundedCornerShape(20.dp))
            .semantics { contentDescription = padDesc; role = Role.Button }
            .pointerInput(running, t0) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    if (running) taps = taps + (down.uptimeMillis - t0).toInt()
                }
            }, contentAlignment = Alignment.Center) {
            Text(if (running) t(S.TAP_NOW) else t(S.TAP_PAD), style = MaterialTheme.typography.titleLarge, color = if (running) Ink.persimmonDeep else Ink.muted)
        }
        grade?.let { g ->
            val ok = g.score.onTime
            Text((if (g.clean) t(S.TAP_CLEAN) else t(S.TAP_RESULT).replace("%1", "$ok").replace("%2", "${g.score.results.size}")) +
                (if (g.score.extraTaps > 0) " · " + t(S.TAP_EXTRA).replace("%d", "${g.score.extraTaps}") else "") +
                (if (g.score.results.any { it.grade == TapGrade.EARLY }) " · " + t(S.TAP_EARLY) else "") +
                (if (g.score.results.any { it.grade == TapGrade.LATE }) " · " + t(S.TAP_LATE) else ""),
                style = MaterialTheme.typography.bodyLarge, color = if (g.clean) Ink.done else Ink.persimmonDeep)
            PlayButton("bar-heard", Rhythms.barPhrase(bar, ch.time, bpm), t(S.HEAR_AS_WRITTEN))
        }
        when (phase) {
            TapPhase.READY -> Button(onClick = ::start, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.TAP_START)) }
            TapPhase.RUNNING -> {}
            TapPhase.GRADED -> Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = ::start, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(t(S.TAP_AGAIN), color = Ink.ink) }
                Button(onClick = { sound.stop(); bar = Rhythms.nextBar(ch, bar) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_BAR)) }
            }
        }
    }
}

/** The bar on the middle line, with each hit green/orange after grading (a tied continuation follows its hit). */
private fun barScore(ch: RhythmChapter, bar: List<Event>, grade: LatencyGrade?): Score {
    val hitIndex = HashMap<Int, Int>()      // event index → hit number
    var tiedIn = false; var h = 0
    bar.forEachIndexed { i, e ->
        if (!e.rest && !tiedIn) hitIndex[i] = h++ else if (!e.rest && tiedIn) hitIndex[i] = h - 1
        tiedIn = !e.rest && e.tiedToNext
    }
    check(h == onsets(bar).size)
    return Score(Clef.TREBLE, time = ch.time, notes = bar.mapIndexed { i, e ->
        if (e.rest) StaffNote.rest(e.duration) else {
            val r = grade?.score?.results?.getOrNull(hitIndex.getValue(i))
            val mark = when (r?.grade) { null -> StaffNote.Mark.NONE; TapGrade.ON_TIME -> StaffNote.Mark.RIGHT; else -> StaffNote.Mark.WRONG }
            StaffNote(listOf(B4), e.duration, tieToNext = e.tiedToNext, mark = mark)
        }
    })
}

