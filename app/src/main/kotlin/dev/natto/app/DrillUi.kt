package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.natto.core.Answer
import dev.natto.core.ChoiceItem
import dev.natto.core.Drill
import dev.natto.core.DrillItem
import dev.natto.core.Drills
import dev.natto.core.GoalProgress
import dev.natto.core.KeyMode
import dev.natto.core.KeysItem
import dev.natto.core.Pitch
import kotlinx.coroutines.delay

private val pcOf = { midi: Int -> Math.floorMod(midi, 12) }

/**
 * Every v2 drill made of [ChoiceItem]s and [KeysItem]s (core `Drills`): the prompt, a big word or a
 * staff/keys figure, a play button (or the sound plays by itself when it is the question), then
 * chips or the keyboard. After the answer, the explanation; a right answer moves on by itself, a
 * wrong one waits for "Câu tiếp".
 */
@Composable
fun DrillScreen(d: Drill, onBack: () -> Unit, onNext: () -> Unit) {
    val sound = LocalSound.current
    var answers by remember(d) { mutableStateOf(listOf<Answer>()) }
    var round by remember(d) { mutableIntStateOf(0) }
    var last by remember(d) { mutableStateOf<DrillItem?>(null) }
    val item = remember(d, round) { Drills.next(d, last).also { last = it } }
    val askedAt = remember(d, round) { System.currentTimeMillis() }
    var result by remember(d, round) { mutableStateOf<Boolean?>(null) }
    val listenId = "drill-$round"
    LaunchedEffect(d, round) { if (item is ChoiceItem && item.autoPlay) item.listen?.let { sound.play(listenId, it) } }
    LaunchedEffect(result) {
        val r = result ?: return@LaunchedEffect
        answers = answers + Answer(r, (System.currentTimeMillis() - askedAt).toInt())
        (item as? KeysItem)?.after?.let { sound.play("drill-after-$round", it) }
        if (r) { delay(if (item is KeysItem && item.after != null) 2600 else 1700); round++ }
    }

    ChapterFrame(d.name, GoalProgress.of(d.goal, answers), S.UNIT_QUESTION, onBack, onNext) {
        Text(tx(item.prompt), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
        if (item is KeysItem && item.labels.isNotEmpty()) Unit
        else if (item.big != null) BigCard(item.big!!, item.sub?.let { s -> tx(s) })
        else item.sub?.let { Text(tx(it), style = MaterialTheme.typography.titleMedium, color = Ink.persimmonDeep) }
        item.figure?.let { FigureView(it) }
        item.listen?.let { PlayButton(listenId, it, t(if (item is ChoiceItem && item.autoPlay) S.HEAR_AGAIN else S.LISTEN)) }
        when (item) {
            is ChoiceItem -> Choices(item, result) { ok -> result = ok }
            is KeysItem -> key(round) { KeysAnswer(item, result) { ok -> result = ok } }
        }
        if (result != null) {
            Text(tx(item.explain), style = MaterialTheme.typography.bodyLarge, color = if (result == true) Ink.done else Ink.persimmonDeep)
            if (result == false) Button(onClick = { sound.stop(); round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_QUESTION)) }
        }
    }
}

@Composable
private fun <T> key(k: T, content: @Composable () -> Unit) = androidx.compose.runtime.key(k) { content() }

@Composable
private fun BigCard(text: String, sub: String?) {
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 14.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text, style = MaterialTheme.typography.headlineMedium.copy(fontSize = if (text.length > 10) 28.sp else 40.sp), textAlign = TextAlign.Center)
        sub?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = Ink.muted) }
    }
}

/** Answer chips, four to a row; the right one goes green, a wrong pick persimmon. */
@Composable
private fun Choices(item: ChoiceItem, result: Boolean?, onAnswer: (Boolean) -> Unit) {
    var picked by remember(item) { mutableStateOf<Int?>(null) }
    Text(t(S.WHAT_IS_IT), style = MaterialTheme.typography.titleMedium)
    val lang = LocalLang.current
    val longest = item.options.maxOf { (if (lang == Lang.VI) it.vi else it.en).length }
    val perRow = when { longest > 9 -> 2; item.options.size > 4 -> 4; else -> item.options.size }
    item.options.indices.chunked(perRow).forEach { row ->
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            row.forEach { i ->
                val state = when { result == null -> 0; i == item.answer -> 1; i == picked -> 2; else -> 0 }
                OutlinedButton(onClick = { if (result == null) { picked = i; onAnswer(i == item.answer) } },
                    modifier = Modifier.weight(1f).heightIn(min = 52.dp), contentPadding = PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = when (state) { 1 -> Ink.done.copy(alpha = 0.14f); 2 -> Ink.persimmonTint; else -> Ink.card })) {
                    Text(tx(item.options[i]), style = MaterialTheme.typography.labelLarge, color = Ink.ink, maxLines = 2, textAlign = TextAlign.Center)
                }
            }
            repeat(perRow - row.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}

/** The keyboard answer, per [KeyMode]. Calls [onDone] once with right or not. */
@Composable
private fun KeysAnswer(item: KeysItem, result: Boolean?, onDone: (Boolean) -> Unit) {
    val sound = LocalSound.current
    val whites = generateSequence(item.low) { it + 1 }.filter { !isBlackKey(it) }.take(item.whites).toList()
    val window = item.low..whites.last()
    val stepPitches = item.steps.flatten()
    val spelling = window.mapNotNull { k -> stepPitches.firstOrNull { pcOf(it.midi) == pcOf(k) }?.let { p -> k to Pitch(p.letter, p.alter, p.octave + Math.floorDiv(k - p.midi, 12)) } }.toMap()
    fun name(k: Int) = spelling[k]?.pitchClassName ?: Pitch.sharpOf(k).pitchClassName

    var step by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var checked by remember { mutableStateOf<Boolean?>(null) }    // this step's check
    var allFirst by remember { mutableStateOf(true) }
    var mistakes by remember { mutableIntStateOf(0) }
    var wrongKey by remember { mutableStateOf<Int?>(null) }
    var played by remember { mutableStateOf(listOf<Int>()) }
    val target = item.steps.getOrNull(step)?.map { pcOf(it.midi) }?.toSet() ?: emptySet()

    if (item.labels.isNotEmpty()) {
        // PROG_PLAY: the numerals in a row, the current one large
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item.labels.forEachIndexed { i, l ->
                val shape = RoundedCornerShape(12.dp)
                val now = i == step && result == null
                Column(Modifier.weight(1f).background(if (now) Ink.persimmonTint else Ink.card, shape)
                    .border(if (now) 2.dp else 1.dp, if (now) Ink.persimmon else Ink.hairline, shape).padding(vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(l, style = MaterialTheme.typography.titleLarge, color = if (i < step || result != null) Ink.muted else Ink.ink)
                }
            }
        }
        item.sub?.let { Text("${tx(it)} · ${t(S.PROG_STEP).replace("%1", "${(step + 1).coerceAtMost(item.steps.size)}").replace("%2", "${item.steps.size}")}",
            style = MaterialTheme.typography.labelLarge, color = Ink.muted) }
    }

    val marks: Map<Int, KeyMark> = when (item.mode) {
        KeyMode.SEQUENCE -> buildMap { played.forEach { put(it, KeyMark.RIGHT) }; wrongKey?.let { put(it, KeyMark.WRONG) } }
        KeyMode.ONE -> if (result == null) emptyMap() else buildMap {
            selected.forEach { put(it, if (pcOf(it) in target) KeyMark.RIGHT else KeyMark.WRONG) }
            window.filter { pcOf(it) in target }.forEach { put(it, KeyMark.RIGHT) }
        }
        else -> if (checked == null) selected.associateWith { KeyMark.LIT } else buildMap {
            selected.forEach { put(it, if (pcOf(it) in target) KeyMark.RIGHT else KeyMark.WRONG) }
            if (checked == false && item.mode == KeyMode.CLASSES) window.filter { k -> pcOf(k) in target && selected.none { pcOf(it) == pcOf(k) } }
                .take(target.size).forEach { put(it, KeyMark.RIGHT) }
        }
    }
    val dots = item.from.associateWith { KeyDot(null, KeyDot.Style.OUTLINE) }

    fun finishStep(ok: Boolean) {
        if (!ok) allFirst = false
        if (step == item.steps.lastIndex) onDone(allFirst)
    }

    PianoKeyboard(item.low, whiteCount = item.whites, marks = marks, dots = dots, spelling = spelling, onKey = { k ->
        sound.tap(k)
        if (result != null) return@PianoKeyboard
        when (item.mode) {
            KeyMode.ONE -> { selected = setOf(k); onDone(pcOf(k) in target) }
            KeyMode.SEQUENCE -> {
                if (pcOf(k) == pcOf(item.steps[step][0].midi)) {
                    played = played + k; wrongKey = null; step++
                    if (step == item.steps.size) onDone(mistakes == 0)
                } else { mistakes++; wrongKey = k }
            }
            else -> if (checked == null) selected = if (k in selected) selected - k else selected + k
        }
    })

    when (item.mode) {
        KeyMode.SEQUENCE -> Text(t(S.ARP_PROGRESS).replace("%1", "$step").replace("%2", "${item.steps.size}").replace("%3", "$mistakes"),
            style = MaterialTheme.typography.labelLarge, color = Ink.muted)
        KeyMode.CLASSES, KeyMode.NEAREST -> {
            Text(t(S.SELECTED).replace("%s", if (selected.isEmpty()) "–" else selected.sorted().joinToString(" ") { name(it) }),
                style = MaterialTheme.typography.labelLarge, color = Ink.muted)
            if (checked == false && item.mode == KeyMode.NEAREST && selected.size == item.from.size)
                Text(t(S.MOVED).replace("%1", "${Drills.movement(item.from, selected.toList())}"), style = MaterialTheme.typography.labelLarge, color = Ink.muted)
            if (result == null) {
                if (checked == null) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(onClick = { selected = emptySet() }, enabled = selected.isNotEmpty(), modifier = Modifier.weight(1f).heightIn(min = 52.dp)) {
                        Text(t(S.CLEAR_KEYS), color = Ink.ink)
                    }
                    Button(onClick = {
                        val ok = if (item.mode == KeyMode.NEAREST) Drills.nearestOk(item.from, target, selected, window)
                            else selected.map(pcOf).toSet() == target && selected.size == target.size
                        checked = ok
                        val pitches = item.steps[step]
                        if (item.steps.size > 1) sound.play("drill-step", dev.natto.core.Phrase(dev.natto.core.Lessons.voiceChord(chordName(pitches)).map {
                            dev.natto.core.PlayNote(it, 0.0, 1.6, 80) }, 90.0))
                        finishStep(ok)
                    }, enabled = selected.isNotEmpty(), modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.CHECK)) }
                }
                else if (step < item.steps.lastIndex) {
                    LaunchedEffect(step, checked) { if (checked == true) { delay(900); step++; selected = emptySet(); checked = null } }
                    if (checked == false) Button(onClick = { step++; selected = emptySet(); checked = null }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_CHORD)) }
                }
            }
        }
        KeyMode.ONE -> Unit
    }
    if (result != null && item.after != null && item.mode != KeyMode.ONE)
        PlayButton("drill-after", item.after!!, t(S.HEAR_RESULT))
}

/** A chord's name from its spelled notes (root first), for playing one step of a progression. */
private fun chordName(notes: List<Pitch>): String {
    val root = notes[0]
    val semis = notes.map { Math.floorMod(it.midi - root.midi, 12) }
    val q = dev.natto.core.ChordQuality.entries.first { it.semis == semis }
    return root.pitchClassName + q.symbol
}
