package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.natto.core.Answer
import dev.natto.core.Chapters
import dev.natto.core.Clef
import dev.natto.core.Duration
import dev.natto.core.GoalProgress
import dev.natto.core.Letter
import dev.natto.core.Phrase
import dev.natto.core.Pitch
import dev.natto.core.PlayNote
import dev.natto.core.Reading
import dev.natto.core.ReadingChapter
import dev.natto.core.ReadingQuestion
import dev.natto.core.Score
import dev.natto.core.StaffNote
import kotlinx.coroutines.delay

/** Solfège names beside the letters: many Vietnamese learners first met notes as Đô–Rê–Mi. */
val SOLFEGE = mapOf(Letter.C to "Đô", Letter.D to "Rê", Letter.E to "Mi", Letter.F to "Fa", Letter.G to "Sol", Letter.A to "La", Letter.B to "Si")

fun ReadingChapter.title(lang: Lang): String {
    val clefName = if (clef == Clef.TREBLE) S.TREBLE.of(lang) else S.BASS.of(lang)
    return when (this) {
        ReadingChapter.TREBLE_LANDMARKS, ReadingChapter.BASS_LANDMARKS -> "${S.LANDMARKS.of(lang)} · $clefName"
        ReadingChapter.TREBLE_GROUPS, ReadingChapter.BASS_GROUPS -> "${S.GROUPS.of(lang)} · $clefName"
        else -> "$clefName ${notes.first()}–${notes.last()}"
    }
}

/** "Xong khi: 20 nốt gần nhất đúng ≥ 90 %, dưới 2,5 giây/nốt." */
fun ReadingChapter.goalText(lang: Lang): String = S.GOAL_TEXT.of(lang)
    .replace("%1", "${goal.window}").replace("%2", "${(goal.accuracy * 100).toInt()}").replace("%3", seconds(goal.avgMs, lang))

private fun seconds(ms: Int, lang: Lang): String {
    val s = "%.1f".format(java.util.Locale.US, ms / 1000.0)
    return if (lang == Lang.VI) s.replace('.', ',') else s
}

/**
 * Đọc: the chapters in order, each with its finish line, the next one to do marked. No schedule:
 * a chapter is done when its goal is met once, and it stays open for practice.
 */
@Composable
fun ReadingHome() {
    val lang = LocalLang.current
    val done = LocalStore.current.state.value.chaptersDone
    var openName by rememberSaveable { mutableStateOf<String?>(null) }
    openName?.let { name ->
        ChapterScreen(ReadingChapter.valueOf(name), onBack = { openName = null },
            onNext = { ReadingChapter.entries.getOrNull(ReadingChapter.valueOf(name).ordinal + 1)?.let { openName = it.name } ?: run { openName = null } })
        return
    }
    val next = ReadingChapter.entries.firstOrNull { it.name !in done }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(t(S.READ_HOME_LEAD), style = MaterialTheme.typography.titleLarge)
        Text(t(S.CHAPTERS_DONE).replace("%1", "${done.count { d -> ReadingChapter.entries.any { it.name == d } }}").replace("%2", "${ReadingChapter.entries.size}"),
            style = MaterialTheme.typography.labelLarge, color = Ink.muted)
        ReadingChapter.entries.forEach { ch ->
            val isDone = ch.name in done
            val isNext = ch == next
            val shape = RoundedCornerShape(14.dp)
            val desc = "${t(S.CHAPTER)} ${ch.number}: ${ch.title(lang)}"
            Row(
                Modifier.fillMaxWidth().background(if (isNext) Ink.persimmonTint else Ink.card, shape)
                    .border(if (isNext) 2.dp else 1.dp, if (isNext) Ink.persimmon else Ink.hairline, shape)
                    .clickable(role = Role.Button) { openName = ch.name }
                    .semantics(mergeDescendants = true) { contentDescription = desc }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(Modifier.size(36.dp).background(if (isDone) Ink.done else if (isNext) Ink.persimmon else Ink.paperDeep, CircleShape),
                    contentAlignment = Alignment.Center) {
                    if (isDone) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = Ink.card, modifier = Modifier.size(18.dp))
                    else Text("${ch.number}", style = MaterialTheme.typography.titleMedium, color = if (isNext) Ink.card else Ink.inkSoft)
                }
                Column(Modifier.weight(1f)) {
                    Text(ch.title(lang), style = MaterialTheme.typography.titleMedium)
                    Text(if (isDone) t(S.CHAPTER_DONE) else ch.goalText(lang), style = MaterialTheme.typography.labelMedium,
                        color = if (isDone) Ink.done else Ink.muted)
                }
                Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Ink.muted)
            }
        }
        Text(t(S.READ_HOME_FOOT), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        Spacer(Modifier.size(8.dp))
    }
}

/**
 * One chapter: the note (or a group of notes, read left to right) on the staff, answered on the
 * keyboard by pitch class, the real note heard after each answer, the goal's progress on top. A
 * right single note moves on by itself; a wrong one waits for "Nốt tiếp" so the answer can be seen.
 */
@Composable
fun ChapterScreen(ch: ReadingChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    val store = LocalStore.current
    val saved by store.state
    val hint = saved.readingHint
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var round by remember(ch) { mutableIntStateOf(0) }                    // a new question each round
    var lastNote by remember(ch) { mutableStateOf<Pitch?>(null) }          // never the same note twice in a row
    val notes = remember(ch, round) {
        if (ch.chunk == 1) listOf(Chapters.nextNote(ch, store.state.value.misses, lastNote))
        else Chapters.nextGroup(ch)
    }
    var index by remember(ch, round) { mutableIntStateOf(0) }              // which note of the group is asked
    var results by remember(ch, round) { mutableStateOf(listOf<Pair<Int, Boolean>>()) }   // (key pressed, right)
    var askedAt by remember(ch, round) { mutableLongStateOf(System.currentTimeMillis()) }
    val progress = GoalProgress.of(ch.goal, answers)
    val finished = results.size == notes.size
    val allRight = finished && results.all { it.second }
    val justPassed = progress.passed && ch.name !in saved.chaptersDone

    LaunchedEffect(justPassed) { if (justPassed) store.update { it.copy(chaptersDone = it.chaptersDone + ch.name) } }
    // A right answer moves on by itself after a beat; a mistake stays on screen until "Nốt tiếp".
    LaunchedEffect(finished, allRight, round) { if (finished && allRight) { delay(if (ch.chunk == 1) 700 else 900); round++ } }

    fun key(midi: Int) {
        if (finished) { sound.tap(midi); return }
        val target = notes[index]
        val right = Math.floorMod(midi, 12) == Math.floorMod(target.midi, 12)
        val now = System.currentTimeMillis()
        answers = answers + Answer(right, (now - askedAt).toInt())
        askedAt = now
        results = results + (midi to right)
        index++
        lastNote = target
        store.update { it.copy(misses = Chapters.updateMisses(it.misses, target, right)) }
        if (ch.chunk == 1) sound.play("read", Phrase(listOf(PlayNote(target.midi, 0.0, 1.5, 92)))) else sound.tap(target.midi)
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { sound.stop(); onBack() }) { Icon(painterResource(R.drawable.ic_back), contentDescription = t(S.BACK), tint = Ink.ink) }
            Column(Modifier.weight(1f)) {
                Text("${t(S.CHAPTER)} ${ch.number}", style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                Text(ch.title(lang), style = MaterialTheme.typography.titleLarge)
            }
        }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GoalBar(ch, progress, passed = ch.name in saved.chaptersDone)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t(S.HINT), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(checked = hint, onCheckedChange = { on -> store.update { it.copy(readingHint = on) } },
                    colors = SwitchDefaults.colors(checkedTrackColor = Ink.persimmon))
            }
            val shape = RoundedCornerShape(16.dp)
            Box(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp),
                contentAlignment = Alignment.Center) {
                Box(Modifier.horizontalScroll(rememberScrollState())) {
                    StaffView(score(ch, notes, index, results, hint), description = staffDescription(ch, notes, finished), space = 12.dp)
                }
            }
            Text(when {
                !finished && ch.chunk > 1 -> t(S.GROUP_ASK).replace("%1", "${index + 1}").replace("%2", "${notes.size}")
                !finished -> t(S.READ_ASK)
                else -> t(S.READ_KEYS_PLAY)
            }, style = MaterialTheme.typography.titleMedium)
            val low = Reading.keyboardLow(ch.clef)
            val marks = buildMap {
                results.lastOrNull()?.let { (k, right) ->
                    val target = notes[results.size - 1]
                    if (!right) put(k, KeyMark.WRONG)
                    (low..low + 12).filter { Math.floorMod(it, 12) == Math.floorMod(target.midi, 12) }.forEach { put(it, KeyMark.RIGHT) }
                }
            }
            PianoKeyboard(low, onKey = ::key, marks = marks)
            if (finished && !allRight) {
                val wrong = notes.zip(results).filter { !it.second.second }
                val picked = t(S.YOU_PICKED)
                Text(t(S.READ_WRONG) + " " + wrong.joinToString(", ") { (p, r) -> "${p.name} (${SOLFEGE.getValue(p.letter)}), $picked ${Pitch.sharpOf(r.first).pitchClassName}" },
                    style = MaterialTheme.typography.bodyLarge, color = Ink.persimmonDeep)
                Button(onClick = { round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_NOTE)) }
            }
            if (ch.name in saved.chaptersDone) {
                Button(onClick = { sound.stop(); onNext() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.done)) {
                    Text(if (ch.ordinal < ReadingChapter.entries.lastIndex) t(S.NEXT_CHAPTER) else t(S.BACK_TO_CHAPTERS))
                }
            }
        }
    }
}

/** The goal on top: "14/20 · đúng 93 % · 2,4 giây/nốt", a bar filling to the window, green when done. */
@Composable
private fun GoalBar(ch: ReadingChapter, p: GoalProgress, passed: Boolean) {
    val lang = LocalLang.current
    val shape = RoundedCornerShape(14.dp)
    Column(Modifier.fillMaxWidth().background(if (passed) Ink.done.copy(alpha = 0.1f) else Ink.paperDeep, shape).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(if (passed) t(S.CHAPTER_DONE_BANNER) else ch.goalText(lang), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (passed) Ink.done else Ink.inkSoft)
        Box(Modifier.fillMaxWidth().height(6.dp).background(Ink.hairline, RoundedCornerShape(3.dp))) {
            Box(Modifier.fillMaxWidth(p.answered.toFloat() / ch.goal.window).height(6.dp)
                .background(if (passed || p.passed) Ink.done else Ink.persimmon, RoundedCornerShape(3.dp)))
        }
        Text(t(S.GOAL_NOW).replace("%1", "${p.answered}").replace("%2", "${ch.goal.window}")
            .replace("%3", "${(p.accuracy * 100).toInt()}").replace("%4", seconds(p.avgMs, lang)),
            style = MaterialTheme.typography.labelMedium, color = Ink.muted)
    }
}

/** The staff: a single note with its landmark hint, or a group with the asked note lit and answered ones marked. */
private fun score(ch: ReadingChapter, notes: List<Pitch>, index: Int, results: List<Pair<Int, Boolean>>, hint: Boolean): Score {
    if (ch.chunk == 1) {
        val (landmark, steps) = Clef.nearestLandmark(ch.clef, notes[0])
        val answered = results.firstOrNull()?.second
        return Reading.score(ReadingQuestion(ch.clef, notes[0], landmark, steps), hint, answered)
    }
    return Score(ch.clef, notes = notes.mapIndexed { i, p ->
        val mark = when {
            i < results.size -> if (results[i].second) StaffNote.Mark.RIGHT else StaffNote.Mark.WRONG
            i == index -> StaffNote.Mark.CURRENT
            else -> StaffNote.Mark.NONE
        }
        val label = when {
            i < results.size && !results[i].second -> SOLFEGE.getValue(p.letter)
            i == index && hint -> Clef.nearestLandmark(ch.clef, p).let { (l, s) -> if (s == 0) l.pitchClassName else "${l.pitchClassName}${if (s > 0) "+" else "−"}${kotlin.math.abs(s)}" }
            else -> null
        }
        StaffNote.note(p, Duration.QUARTER, mark, label)
    })
}

@Composable
private fun staffDescription(ch: ReadingChapter, notes: List<Pitch>, revealed: Boolean): String {
    val clef = if (ch.clef == Clef.TREBLE) t(S.TREBLE) else t(S.BASS)
    return "${t(S.STAFF_NOTE)}, $clef, ${notes.size}" + if (revealed) ": " + notes.joinToString(" ") { it.name } else ""
}
