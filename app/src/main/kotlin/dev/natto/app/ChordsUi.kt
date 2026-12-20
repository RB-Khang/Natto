package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.natto.core.Answer
import dev.natto.core.Chord
import dev.natto.core.ChordChapter
import dev.natto.core.ChordCourse
import dev.natto.core.ChordQuality
import dev.natto.core.Chords
import dev.natto.core.GoalProgress
import dev.natto.core.Interval
import dev.natto.core.Pitch
import kotlinx.coroutines.delay

fun ChordChapter.title(lang: Lang): String = when (this) {
    ChordChapter.INTERVALS -> S.C_INTERVALS
    ChordChapter.QUALITIES -> S.C_QUALITIES
    ChordChapter.FIND_TRIADS -> S.C_FIND_TRIADS
    ChordChapter.FIND_SEVENTHS -> S.C_FIND_SEVENTHS
    ChordChapter.ARPEGGIOS -> S.C_ARPEGGIOS
}.of(lang)

private val pc = { midi: Int -> Math.floorMod(midi, 12) }

/** The keyboard window that shows a root and what stacks on it: from the root (or the white key below a black root). */
private fun lowFor(root: Pitch) = if (isBlackKey(root.midi)) root.midi - 1 else root.midi

/** Hợp âm: the chord chapters, then the "chord → scale" page to explore (no goal). */
@Composable
fun ChordsHome() {
    val done = LocalStore.current.state.value.chaptersDone
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    openId?.let { id ->
        val back = { openId = null }
        val next = { openId = ChordCourse.next(id) }
        if (id == "explore") { TheoryScreen(onBack = back); return }
        when (val ch = ChordChapter.valueOf(id)) {
            ChordChapter.INTERVALS, ChordChapter.QUALITIES -> NameItScreen(ch, back, next)
            ChordChapter.FIND_TRIADS, ChordChapter.FIND_SEVENTHS -> FindChordScreen(ch, back, next)
            ChordChapter.ARPEGGIOS -> ArpeggioScreen(back, next)
        }
        return
    }
    val next = ChordCourse.ORDER.firstOrNull { it !in done }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(t(S.CHORDS_HOME_LEAD), style = MaterialTheme.typography.titleLarge)
        Text(t(S.CHAPTERS_DONE).replace("%1", "${ChordCourse.ORDER.count { it in done }}").replace("%2", "${ChordCourse.ORDER.size}"),
            style = MaterialTheme.typography.labelLarge, color = Ink.muted)
        ChordCourse.ORDER.forEachIndexed { i, id -> ChapterRow("${i + 1}", id, id in done, id == next) { openId = id } }
        Text(t(S.EXPLORE), style = MaterialTheme.typography.titleMedium, color = Ink.inkSoft, modifier = Modifier.padding(top = 8.dp))
        val shape = RoundedCornerShape(14.dp)
        val desc = t(S.EXPLORE_SCALE)
        Row(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape)
            .clickable(role = Role.Button) { openId = "explore" }.semantics(mergeDescendants = true) { contentDescription = desc }.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t(S.EXPLORE_SCALE), style = MaterialTheme.typography.titleMedium)
                Text(t(S.THEORY_SUB), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            }
            Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Ink.muted)
        }
        Spacer(Modifier.size(8.dp))
    }
}

/** Any Hợp âm chapter by id (Học and Luyện open chapters through this). */
@Composable
fun ChordChapterScreen(ch: ChordChapter, onBack: () -> Unit, onNext: () -> Unit) = when (ch) {
    ChordChapter.INTERVALS, ChordChapter.QUALITIES -> NameItScreen(ch, onBack, onNext)
    ChordChapter.FIND_TRIADS, ChordChapter.FIND_SEVENTHS -> FindChordScreen(ch, onBack, onNext)
    ChordChapter.ARPEGGIOS -> ArpeggioScreen(onBack, onNext)
}

/** The chord name, large, as the "question" of a finding chapter. */
@Composable
private fun BigName(text: String, sub: String? = null) {
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 44.sp))
        sub?.let { Text(it, style = MaterialTheme.typography.labelLarge, color = Ink.muted) }
    }
}

/**
 * Chapters 1–2: keys lit on the keyboard and heard (an interval, or a triad), answered by name;
 * the answer explains how it is built ("3 trưởng = 4 nửa cung", "3 trưởng + 3 thứ").
 */
@Composable
private fun NameItScreen(ch: ChordChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var round by remember(ch) { mutableStateOf(0) }
    var lastIv by remember(ch) { mutableStateOf<Pair<Pitch, Interval>?>(null) }
    var lastChord by remember(ch) { mutableStateOf<Chord?>(null) }
    val iv = remember(ch, round) { if (ch == ChordChapter.INTERVALS) Chords.nextInterval(lastIv).also { lastIv = it } else null }
    val chord = remember(ch, round) { if (ch == ChordChapter.QUALITIES) Chords.nextChord(ch, lastChord).also { lastChord = it } else null }
    val root = iv?.first ?: chord!!.root
    val keys = iv?.let { listOf(it.first.midi, it.first.midi + it.second.semis) } ?: chord!!.notes.map { it.midi }
    val choices: List<Pair<String, Boolean>> = if (iv != null) Interval.entries.map { (if (lang == Lang.VI) it.vi else it.en) to (it == iv.second) }
        else listOf(ChordQuality.MAJOR, ChordQuality.MINOR, ChordQuality.DIMINISHED).map { (if (lang == Lang.VI) it.vi else it.en) to (it == chord!!.quality) }
    var picked by remember(ch, round) { mutableStateOf<Int?>(null) }
    val askedAt = remember(ch, round) { System.currentTimeMillis() }
    val heardId = "nameit-$round"
    LaunchedEffect(ch, round) { sound.play(heardId, if (iv != null) Chords.phrase(iv.first, iv.second) else Chords.phrase(chord!!)) }
    val right = picked?.let { choices[it].second }
    LaunchedEffect(right) { if (right == true) { delay(1100); round++ } }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_QUESTION, onBack, onNext) {
        Text(t(if (iv != null) S.INTERVALS_LEAD else S.QUALITIES_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        PianoKeyboard(lowFor(root), onKey = sound::tap, marks = keys.associateWith { KeyMark.LIT },
            dots = mapOf(keys.first() to KeyDot("1", KeyDot.Style.ACCENT)))
        PlayButton(heardId, if (iv != null) Chords.phrase(iv.first, iv.second) else Chords.phrase(chord!!), t(S.HEAR_AGAIN))
        Text(t(S.WHAT_IS_IT), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            choices.forEachIndexed { i, (label, ok) ->
                val state = when { picked == null -> 0; ok -> 1; i == picked -> 2; else -> 0 }
                OutlinedButton(onClick = {
                    if (picked == null) { picked = i; answers = answers + Answer(ok, (System.currentTimeMillis() - askedAt).toInt()) }
                }, modifier = Modifier.weight(1f).heightIn(min = 52.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = when (state) { 1 -> Ink.done.copy(alpha = 0.14f); 2 -> Ink.persimmonTint; else -> Ink.card })) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = Ink.ink, maxLines = 1)
                }
            }
        }
        if (picked != null) {
            val why = if (iv != null) "${if (lang == Lang.VI) iv.second.vi else iv.second.en} = ${iv.second.semis} ${t(S.SEMITONES)}"
                else "${chord!!.name}: ${chord.notes.joinToString(" – ") { noteName(it, lang) }} · ${buildOf(chord.quality, lang)}"
            Text(why, style = MaterialTheme.typography.bodyLarge, color = if (right == true) Ink.done else Ink.persimmonDeep)
            if (right == false) Button(onClick = { round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_QUESTION)) }
        }
    }
}

/** "3 trưởng + 3 thứ": a triad as the two 3rds stacked in it. */
private fun buildOf(q: ChordQuality, lang: Lang): String {
    val major = if (lang == Lang.VI) Interval.MAJOR_THIRD.vi else Interval.MAJOR_THIRD.en
    val minor = if (lang == Lang.VI) Interval.MINOR_THIRD.vi else Interval.MINOR_THIRD.en
    return when (q) {
        ChordQuality.MAJOR -> "$major + $minor"
        ChordQuality.MINOR -> "$minor + $major"
        else -> "$minor + $minor"
    }
}

/**
 * Chapters 3–4: a chord name; press its keys (any octave, any order: each press toggles a key and
 * sounds it), then Kiểm tra. Right keys go green, extra ones orange, missing ones are shown.
 */
@Composable
private fun FindChordScreen(ch: ChordChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var round by remember(ch) { mutableStateOf(0) }
    var last by remember(ch) { mutableStateOf<Chord?>(null) }
    val chord = remember(ch, round) { Chords.nextChord(ch, last).also { last = it } }
    var selected by remember(ch, round) { mutableStateOf(setOf<Int>()) }
    var checked by remember(ch, round) { mutableStateOf<Boolean?>(null) }
    val askedAt = remember(ch, round) { System.currentTimeMillis() }
    val low = 60
    LaunchedEffect(checked) { if (checked == true) { delay(1200); round++ } }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_QUESTION, onBack, onNext) {
        Text(t(S.FIND_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        BigName(chord.name, "${chord.root.pitchClassName} ${if (lang == Lang.VI) chord.quality.vi else chord.quality.en}")
        val marks: Map<Int, KeyMark> = if (checked == null) selected.associateWith { KeyMark.LIT } else buildMap {
            (low..low + 12).forEach { k ->
                val inChord = pc(k) in chord.pitchClasses
                when {
                    k in selected && inChord -> put(k, KeyMark.RIGHT)
                    k in selected -> put(k, KeyMark.WRONG)
                    inChord && selected.none { pc(it) == pc(k) } && k < low + 12 -> put(k, KeyMark.RIGHT)
                }
            }
        }
        PianoKeyboard(low, onKey = { k ->
            sound.tap(k)
            if (checked == null) selected = if (k in selected) selected - k else selected + k
        }, marks = marks)
        Text(t(S.SELECTED).replace("%s", if (selected.isEmpty()) "–" else selected.sorted().joinToString(" ") { Pitch.sharpOf(it).pitchClassName }),
            style = MaterialTheme.typography.labelLarge, color = Ink.muted)
        if (checked == null) {
            Button(onClick = {
                val ok = selected.map(pc).toSet() == chord.pitchClasses && selected.size == chord.pitchClasses.size
                checked = ok
                answers = answers + Answer(ok, (System.currentTimeMillis() - askedAt).toInt())
                sound.play("find-${chord.name}", Chords.phrase(chord))
            }, enabled = selected.isNotEmpty(), modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.CHECK)) }
        } else {
            Text("${chord.name} = ${chord.notes.joinToString(" – ") { noteName(it, lang) }}", style = MaterialTheme.typography.bodyLarge,
                color = if (checked == true) Ink.done else Ink.persimmonDeep)
            if (checked == false) Button(onClick = { round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_QUESTION)) }
        }
    }
}

/**
 * Chapter 5: a chord name; play its arpeggio 1-3-5-8 (7ths: 1-3-5-7-8) key by key, no keys lit.
 * A wrong key is shown and counted but does not move on; clean = no wrong key.
 */
@Composable
private fun ArpeggioScreen(onBack: () -> Unit, onNext: () -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    val ch = ChordChapter.ARPEGGIOS
    var answers by remember { mutableStateOf(listOf<Answer>()) }
    var round by remember { mutableStateOf(0) }
    var last by remember { mutableStateOf<Chord?>(null) }
    val chord = remember(round) { Chords.nextChord(ChordChapter.FIND_TRIADS, last).also { last = it } }
    var index by remember(round) { mutableStateOf(0) }
    var mistakes by remember(round) { mutableStateOf(0) }
    var wrongKey by remember(round) { mutableStateOf<Int?>(null) }
    var played by remember(round) { mutableStateOf(listOf<Int>()) }
    val askedAt = remember(round) { System.currentTimeMillis() }
    val targets = chord.arpeggioClasses
    val done = index >= targets.size
    LaunchedEffect(done) {
        if (done) {
            answers = answers + Answer(mistakes == 0, (System.currentTimeMillis() - askedAt).toInt())
            sound.play("arp-${chord.name}", dev.natto.core.Sounds.line(chord.notes + Pitch(chord.root.letter, chord.root.alter, chord.root.octave + 1)))
            if (mistakes == 0) { delay(1300); round++ }
        }
    }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_QUESTION, onBack, onNext) {
        Text(t(S.ARP_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        BigName(chord.name, listOf("1", "3", "5", "8").take(targets.size).mapIndexed { i, d -> if (i < index) "✓" else d }.joinToString("  "))
        val marks = buildMap {
            played.forEach { put(it, KeyMark.RIGHT) }
            wrongKey?.let { put(it, KeyMark.WRONG) }
        }
        PianoKeyboard(60, onKey = { k ->
            sound.tap(k)
            if (done) return@PianoKeyboard
            if (pc(k) == targets[index]) { index++; played = played + k; wrongKey = null }
            else { mistakes++; wrongKey = k }
        }, marks = marks)
        Text(t(S.ARP_PROGRESS).replace("%1", "$index").replace("%2", "${targets.size}").replace("%3", "$mistakes"),
            style = MaterialTheme.typography.labelLarge, color = Ink.muted)
        if (done) {
            Text("${chord.name}: ${(chord.notes + chord.root).joinToString(" – ") { noteName(it, lang) }}", style = MaterialTheme.typography.bodyLarge,
                color = if (mistakes == 0) Ink.done else Ink.persimmonDeep)
            if (mistakes > 0) Button(onClick = { round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_QUESTION)) }
        }
    }
}
