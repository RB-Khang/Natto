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
import androidx.compose.material3.OutlinedButton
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
import dev.natto.core.ChordChapter
import dev.natto.core.ChordCourse
import dev.natto.core.Clef
import dev.natto.core.Curriculum
import dev.natto.core.Lesson
import dev.natto.core.EarChapter
import dev.natto.core.EarCourse
import dev.natto.core.Course
import dev.natto.core.Melodies
import dev.natto.core.MelodyGen
import dev.natto.core.Notation
import dev.natto.core.RhythmChapter
import dev.natto.core.TimeSig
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
import dev.natto.core.spell
import kotlinx.coroutines.delay

/** Solfège names beside the letters: many Vietnamese learners first met notes as Đô–Rê–Mi. */
val SOLFEGE = mapOf(Letter.C to "Đô", Letter.D to "Rê", Letter.E to "Mi", Letter.F to "Fa", Letter.G to "Sol", Letter.A to "La", Letter.B to "Si")

fun ReadingChapter.title(lang: Lang): String {
    val clefName = if (clef == Clef.TREBLE) S.TREBLE.of(lang) else S.BASS.of(lang)
    return when (this) {
        ReadingChapter.TREBLE_LANDMARKS, ReadingChapter.BASS_LANDMARKS -> "${S.LANDMARKS.of(lang)} · $clefName"
        ReadingChapter.TREBLE_GROUPS, ReadingChapter.BASS_GROUPS -> "${S.GROUPS.of(lang)} · $clefName"
        ReadingChapter.TREBLE_MELODY, ReadingChapter.BASS_MELODY -> "${S.MELODY.of(lang)} · $clefName"
        ReadingChapter.ACCIDENTALS, ReadingChapter.KEY_READING, ReadingChapter.KEY_MELODY, ReadingChapter.LEAD_SHEET -> DRILL_TITLES.getValue(name).let { if (lang == Lang.VI) it.first else it.second }
        else -> "$clefName ${notes.first()}–${notes.last()}"
    }
}

fun RhythmChapter.title(lang: Lang): String = when (this) {
    RhythmChapter.VALUES -> S.R_VALUES
    RhythmChapter.TAP_LONG -> S.R_TAP_LONG
    RhythmChapter.TAP_EIGHTHS -> S.R_TAP_EIGHTHS
    RhythmChapter.TAP_RESTS -> S.R_TAP_RESTS
    RhythmChapter.TAP_DOTS_TIES -> S.R_TAP_DOTS
    RhythmChapter.TAP_THREE -> S.R_TAP_THREE
    RhythmChapter.TAP_SYNC -> S.R_TAP_SYNC
    RhythmChapter.TAP_SWING -> S.R_TAP_SWING
}.of(lang)

/** A chapter id (Đọc or Hợp âm) → its title, finish line, number in its course and the next one. */
fun chapterTitle(id: String, lang: Lang): String =
    ReadingChapter.entries.firstOrNull { it.name == id }?.title(lang) ?: RhythmChapter.entries.firstOrNull { it.name == id }?.title(lang)
        ?: ChordChapter.entries.firstOrNull { it.name == id }?.title(lang) ?: EarChapter.entries.firstOrNull { it.name == id }?.title(lang)
        ?: Curriculum.MODE_NEW[id]?.let { "${S.COLOUR_NEW.of(lang)} · ${it.label(lang)}" }
        ?: DRILL_TITLES[id]?.let { if (lang == Lang.VI) it.first else it.second } ?: id

/** Names of the v2 drills (those still planned show "Đang làm"). */
val DRILL_TITLES: Map<String, Pair<String, String>> = mapOf(
    "KEY_NAMES" to ("Tên phím" to "Key names"), "ACCIDENTALS" to ("Dấu thăng, giáng" to "Sharps and flats"),
    "INTERVALS_STAFF" to ("Quãng trên khuông" to "Intervals on the staff"), "CHORD_READ" to ("Đọc hợp âm trên khuông" to "Read chords on the staff"),
    "NAME_KEY" to ("Gọi tên giọng" to "Name the key"), "CHORD_FOR_MELODY" to ("Hợp âm cho giai điệu" to "A chord for the melody"),
    "INVERSIONS" to ("Thế đảo" to "Inversions"), "NAME_DEGREE" to ("Gọi tên bậc" to "Name the degree"),
    "MODE_FROM_HOME" to ("Mode từ một gam mẹ" to "Modes from a parent scale"), "NAME_MODE" to ("Gọi tên mode" to "Name the mode"),
    "MODE_FOR_CHORD" to ("Mode cho hợp âm" to "A mode for the chord"), "FIND_SCALE" to ("Tìm gam trên phím" to "Find the scale"),
    "KEY_READING" to ("Đọc có hoá biểu" to "Read with a key signature"), "KEY_MELODY" to ("Giai điệu trong giọng" to "Melodies in a key"),
    "FIND_NUMERAL" to ("Tìm hợp âm theo số La Mã" to "Find chords by numeral"), "PROG_PLAY" to ("Chơi vòng hợp âm" to "Play a progression"),
    "LEAD_SHEET" to ("Đọc lead sheet" to "Read a lead sheet"), "EAR_CADENCE" to ("Nghe cadence" to "Hear the cadence"),
    "MAJOR_MINOR" to ("Trưởng hay thứ" to "Major or minor"), "NEAREST_VOICING" to ("Voicing gần nhất" to "Nearest voicing"),
    "DRUM_MAP" to ("Khuông trống" to "The drum staff"), "DRUM_COUNT" to ("Kick, snare ở đâu" to "Where the kick and snare play"),
    "DRUM_BACKBEAT" to ("Gõ groove: backbeat" to "Tap a groove: backbeat"), "DRUM_OFFBEAT" to ("Gõ groove: lệch phách, half-time" to "Tap a groove: off-beats, half-time"),
)

fun chapterNumber(id: String): Int = when (id) {
    in ChordCourse.ORDER -> ChordCourse.number(id); in EarCourse.ORDER -> EarCourse.number(id); else -> Course.number(id)
}
fun chapterNext(id: String): String? = when (id) {
    in ChordCourse.ORDER -> ChordCourse.next(id); in EarCourse.ORDER -> EarCourse.next(id); else -> Course.next(id)
}

fun chapterGoal(id: String, lang: Lang): String {
    if (id in Curriculum.MODE_NEW) return S.GOAL_MODE_NEW.of(lang)
    if (id in Curriculum.PLANNED) return S.DRILL_SOON.of(lang)
    dev.natto.core.Drill.entries.firstOrNull { it.name == id }?.let { d ->
        return (if (d.timed) S.GOAL_TEXT_Q else S.GOAL_TEXT_EAR).of(lang).replace("%1", "${d.goal.window}").replace("%2", "${(d.goal.accuracy * 100).toInt()}")
            .replace("%3", seconds(d.goal.avgMs, lang))
    }
    val rc = RhythmChapter.entries.firstOrNull { it.name == id }
    val cc = ChordChapter.entries.firstOrNull { it.name == id }
    val ec = EarChapter.entries.firstOrNull { it.name == id }
    val dc = dev.natto.core.DrumChapter.entries.firstOrNull { it.name == id }
    val g = rc?.goal ?: cc?.goal ?: ec?.goal ?: dc?.goal ?: ReadingChapter.valueOf(id).goal
    val template = when { dc != null -> S.GOAL_TEXT_TAP; ec != null -> S.GOAL_TEXT_EAR; cc != null -> S.GOAL_TEXT_Q; rc == null -> S.GOAL_TEXT; rc.isTap -> S.GOAL_TEXT_TAP; else -> S.GOAL_TEXT_Q }
    return template.of(lang).replace("%1", "${g.window}").replace("%2", "${(g.accuracy * 100).toInt()}")
        .replace("%3", seconds(g.avgMs, lang)).replace("%4", "${Math.round(g.window * g.accuracy)}")
}

fun seconds(ms: Int, lang: Lang): String {
    val s = "%.1f".format(java.util.Locale.US, ms / 1000.0)
    return if (lang == Lang.VI) s.replace('.', ',') else s
}

/** The section a chapter opens: notes, rhythm or melodies (a heading in the list). */
private fun sectionOf(id: String): S = when {
    RhythmChapter.entries.any { it.name == id } -> S.SECTION_RHYTHM
    ReadingChapter.valueOf(id).melody -> S.SECTION_MELODY
    else -> S.SECTION_NOTES
}

/**
 * Đọc: the chapters in order, each with its finish line, the next one to do marked. No schedule:
 * a chapter is done when its goal is met once, and it stays open for practice.
 */
@Composable
fun ReadingHome() {
    val lang = LocalLang.current
    val done = LocalStore.current.state.value.chaptersDone
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    openId?.let { id ->
        val back = { openId = null }
        val next = { openId = Course.next(id) }
        val rc = RhythmChapter.entries.firstOrNull { it.name == id }
        when {
            rc == RhythmChapter.VALUES -> ValuesScreen(onBack = back, onNext = next)
            rc != null -> TapScreen(rc, onBack = back, onNext = next)
            else -> ChapterScreen(ReadingChapter.valueOf(id), onBack = back, onNext = next)
        }
        return
    }
    val next = Course.ORDER.firstOrNull { it !in done }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(t(S.READ_HOME_LEAD), style = MaterialTheme.typography.titleLarge)
        Text(t(S.CHAPTERS_DONE).replace("%1", "${Course.ORDER.count { it in done }}").replace("%2", "${Course.ORDER.size}"),
            style = MaterialTheme.typography.labelLarge, color = Ink.muted)
        Course.ORDER.forEachIndexed { i, id ->
            if (i == 0 || sectionOf(id) != sectionOf(Course.ORDER[i - 1]))
                Text(t(sectionOf(id)), style = MaterialTheme.typography.titleMedium, color = Ink.inkSoft, modifier = Modifier.padding(top = 8.dp))
            ChapterRow("${i + 1}", id, id in done, id == next) { openId = id }
        }
        Text(t(S.READ_HOME_FOOT), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        Spacer(Modifier.size(8.dp))
    }
}

/** One chapter in a list: its number (a tick when done), title and finish line; the next one outlined. */
@Composable
fun ChapterRow(number: String, id: String, isDone: Boolean, isNext: Boolean, onOpen: () -> Unit) {
    val lang = LocalLang.current
    val shape = RoundedCornerShape(14.dp)
    val title = chapterTitle(id, lang)
    val desc = "${t(S.CHAPTER)} $number: $title"
    Row(
        Modifier.fillMaxWidth().background(if (isNext) Ink.persimmonTint else Ink.card, shape)
            .border(if (isNext) 2.dp else 1.dp, if (isNext) Ink.persimmon else Ink.hairline, shape)
            .clickable(role = Role.Button, onClick = onOpen)
            .semantics(mergeDescendants = true) { contentDescription = desc }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.size(36.dp).background(if (isDone) Ink.done else if (isNext) Ink.persimmon else Ink.paperDeep, CircleShape),
            contentAlignment = Alignment.Center) {
            if (isDone) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = Ink.card, modifier = Modifier.size(18.dp))
            else Text("$number", style = MaterialTheme.typography.titleMedium, color = if (isNext) Ink.card else Ink.inkSoft)
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(if (isDone) t(S.CHAPTER_DONE) else chapterGoal(id, lang), style = MaterialTheme.typography.labelMedium,
                color = if (isDone) Ink.done else Ink.muted)
        }
        Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Ink.muted)
    }
}

/**
 * "Lý thuyết · Bài 3.2" under a chapter's title: opens the lesson in a bottom sheet over the
 * chapter (the goal progress stays), one step at a time with the same text and figures.
 */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun LessonChip(l: Lesson) {
    var open by remember { mutableStateOf(false) }
    var step by remember { mutableStateOf(0) }
    val label = "${t(S.THEORY)} · ${t(S.LESSON)} ${l.id}"
    Box(Modifier.padding(start = 56.dp).heightIn(min = 44.dp).clickable(role = Role.Button) { open = true }
        .semantics { contentDescription = label }, contentAlignment = Alignment.CenterStart) {
        Row(Modifier.background(Ink.paperDeep, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(painterResource(R.drawable.ic_book), contentDescription = null, tint = Ink.persimmonDeep, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = Ink.persimmonDeep)
        }
    }
    if (open) androidx.compose.material3.ModalBottomSheet(onDismissRequest = { open = false }, containerColor = Ink.paper) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${t(S.LESSON)} ${l.id} · ${tx(l.title)}  (${step + 1}/${l.steps.size})", style = MaterialTheme.typography.labelLarge, color = Ink.muted)
            StepView(l, step)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { step-- }, enabled = step > 0, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text(t(S.PREV), color = Ink.ink) }
                OutlinedButton(onClick = { step++ }, enabled = step < l.steps.size - 1, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text(t(S.NEXT), color = Ink.ink) }
            }
        }
    }
}

/**
 * What every chapter screen shares: back + "Chương N" + title, the goal bar (saving "done" the
 * moment the goal is met), the chapter's own content, and "Sang chương tiếp" once it is done.
 */
@Composable
fun ChapterFrame(id: String, progress: GoalProgress, unit: S, onBack: () -> Unit, onNext: () -> Unit, content: @Composable () -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    val store = LocalStore.current
    val done = chapterDone(id, store.state.value)
    LaunchedEffect(progress.passed) { if (progress.passed && id !in store.state.value.chaptersDone) store.update { it.copy(chaptersDone = it.chaptersDone + id) } }
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { sound.stop(); onBack() }) { Icon(painterResource(R.drawable.ic_back), contentDescription = t(S.BACK), tint = Ink.ink) }
            Column(Modifier.weight(1f)) {
                val lesson = Curriculum.lessonOfChapter(id)
                Text(lesson?.let { "${t(S.LESSON)} ${it.id}" } ?: "${t(S.CHAPTER)} ${chapterNumber(id)}", style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                Text(chapterTitle(id, lang), style = MaterialTheme.typography.titleLarge)
            }
        }
        Curriculum.lessonOfChapter(id)?.let { LessonChip(it) }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            GoalBar(chapterGoal(id, lang), progress, unit, done)
            content()
            if (done) {
                Button(onClick = { sound.stop(); onNext() }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.done)) {
                    Text(t(S.NEXT_CHAPTER))
                }
            }
        }
    }
}

/**
 * One chapter: the note (or a group of notes, read left to right) on the staff, answered on the
 * keyboard by pitch class, the real note heard after each answer, the goal's progress on top. A
 * right single note moves on by itself; a wrong one waits for "Nốt tiếp" so the answer can be seen.
 */
@Composable
fun ChapterScreen(ch: ReadingChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val sound = LocalSound.current
    val store = LocalStore.current
    val hint = store.state.value.readingHint
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var round by remember(ch) { mutableIntStateOf(0) }                    // a new question each round
    var lastNote by remember(ch) { mutableStateOf<Pitch?>(null) }          // never the same note twice in a row
    // v2 melodies (4.6, 5.8): from the generator, in a key, over chords
    val gen = remember(ch, round) {
        if (!ch.generated) null else {
            val tonic = KEY_TONICS.getValue(ch.keys.random())
            val spec = MelodyGen.randomSpec(listOf(tonic to false), if (ch == ReadingChapter.LEAD_SHEET) 4 else 2, 2, kotlin.random.Random.Default)
            MelodyGen.generate(spec, kotlin.random.Random.nextLong())
        }
    }
    val key = remember(ch, round) { dev.natto.core.KeySignature(gen?.keyFifths ?: ch.keys.random()) }
    // Lead sheet: the chord symbol over the note where it changes, and the roots to press after the melody.
    val chords = remember(ch, round) { if (ch == ReadingChapter.LEAD_SHEET && gen != null) Notation.parse(MelodyGen.notation(gen)).map { it.chord } else null }
    val roots = chords?.filterNotNull()?.map { dev.natto.core.Lessons.parseChord(it).first.root } ?: emptyList()
    var rootIndex by remember(ch, round) { mutableIntStateOf(0) }
    var rootWrong by remember(ch, round) { mutableStateOf<Int?>(null) }
    // Notes with their written value: quarters for single notes and groups, real rhythm for melodies.
    val written = remember(ch, round) {
        when {
            gen != null -> gen.notes.map { it.pitch!! to it.duration }
            ch.melody -> Melodies.next(ch.pitches)
            ch.chunk == 1 -> listOf(Chapters.nextNote(ch, store.state.value.misses, lastNote) to Duration.QUARTER)
            else -> Chapters.nextGroup(ch).map { key.spell(it) to Duration.QUARTER }
        }
    }
    val notes = written.map { it.first }
    var index by remember(ch, round) { mutableIntStateOf(0) }              // which note of the group is asked
    var results by remember(ch, round) { mutableStateOf(listOf<Pair<Int, Boolean>>()) }   // (key pressed, right)
    var askedAt by remember(ch, round) { mutableLongStateOf(System.currentTimeMillis()) }
    val progress = GoalProgress.of(ch.goal, answers)
    val melodyRead = results.size == notes.size
    val finished = melodyRead && rootIndex >= roots.size
    val allRight = finished && results.all { it.second }
    val heard = gen?.let { MelodyGen.phrase(it) } ?: Melodies.phrase(written)

    // A right answer moves on by itself after a beat (a melody waits: it is played back first);
    // a mistake stays on screen until "Nốt tiếp".
    LaunchedEffect(finished, allRight, round) {
        if (finished && ch.melody) sound.play("melody", heard)
        else if (finished && allRight) { delay(if (ch.chunk == 1) 700 else 900); round++ }
    }

    fun key(midi: Int) {
        if (finished) { sound.tap(midi); return }
        if (melodyRead) {                          // lead sheet: the chord roots, in order
            val right = Math.floorMod(midi, 12) == Math.floorMod(roots[rootIndex].midi, 12)
            val now = System.currentTimeMillis()
            answers = answers + Answer(right, (now - askedAt).toInt()); askedAt = now
            sound.tap(midi)
            if (right) { rootIndex++; rootWrong = null } else rootWrong = midi
            return
        }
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

    ChapterFrame(ch.name, progress, S.UNIT_NOTE, onBack, onNext) {
        if (ch.keys != listOf(0)) KEY_TONICS[key.fifths]?.let { tonic ->
            Text("${t(S.IN_KEY)} ${tx(dev.natto.core.Names.key(tonic, false))}", style = MaterialTheme.typography.titleMedium, color = Ink.persimmonDeep)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(t(S.HINT), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            Switch(checked = hint, onCheckedChange = { on -> store.update { it.copy(readingHint = on) } },
                colors = SwitchDefaults.colors(checkedTrackColor = Ink.persimmon))
        }
        val shape = RoundedCornerShape(16.dp)
        Box(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp),
            contentAlignment = Alignment.Center) {
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                StaffView(score(ch, written, index, results, hint).let { sc -> sc.copy(key = key,
                    notes = if (chords == null) sc.notes else sc.notes.mapIndexed { i, n -> n.copy(chord = chords.getOrNull(i)) }) }, description = staffDescription(ch, notes, finished), space = 12.dp)
            }
        }
        Text(when {
            melodyRead && !finished -> t(S.LEAD_ROOTS).replace("%1", chords!!.filterNotNull()[rootIndex]).replace("%2", "${rootIndex + 1}").replace("%3", "${roots.size}")
            !finished && ch.chunk != 1 -> t(S.GROUP_ASK).replace("%1", "${index + 1}").replace("%2", "${notes.size}")
            !finished -> t(S.READ_ASK)
            ch.melody -> t(S.MELODY_HEARD)
            else -> t(S.READ_KEYS_PLAY)
        }, style = MaterialTheme.typography.titleMedium)
        val low = Reading.keyboardLow(ch.clef)
        val marks = if (melodyRead && !finished) buildMap { rootWrong?.let { put(it, KeyMark.WRONG) } } else buildMap {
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
        }
        if (finished && (ch.melody || !allRight)) {
            if (ch.melody) PlayButton("melody", heard, t(S.HEAR_AGAIN))
            Button(onClick = { sound.stop(); round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(if (ch.melody) S.NEXT_MELODY else S.NEXT_NOTE)) }
        }
    }
}

/** Major keys by signature, for "Giọng Sol trưởng" over a staff. */
val KEY_TONICS: Map<Int, Pitch> = mapOf(-3 to "Eb4", -2 to "Bb4", -1 to "F4", 0 to "C4", 1 to "G4", 2 to "D4", 3 to "A4").mapValues { Pitch.parse(it.value) }

/** The goal on top: "14/20 nốt · đúng 93% · 2,4 giây/nốt", a bar filling to the window, green when done. */
@Composable
fun GoalBar(goalText: String, p: GoalProgress, unit: S, done: Boolean) {
    val lang = LocalLang.current
    val shape = RoundedCornerShape(14.dp)
    Column(Modifier.fillMaxWidth().background(if (done) Ink.done.copy(alpha = 0.1f) else Ink.paperDeep, shape).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(if (done) t(S.CHAPTER_DONE_BANNER) else goalText, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = if (done) Ink.done else Ink.inkSoft)
        Box(Modifier.fillMaxWidth().height(6.dp).background(Ink.hairline, RoundedCornerShape(3.dp))) {
            Box(Modifier.fillMaxWidth(p.answered.toFloat() / p.goal.window).height(6.dp)
                .background(if (done || p.passed) Ink.done else Ink.persimmon, RoundedCornerShape(3.dp)))
        }
        val timed = p.goal.avgMs < Int.MAX_VALUE
        Text(S.GOAL_NOW.of(lang).replace("%1", "${p.answered}").replace("%2", "${p.goal.window}").replace("%u", unit.of(lang))
            .replace("%3", "${(p.accuracy * 100).toInt()}") + if (timed) " · " + S.GOAL_NOW_TIME.of(lang).replace("%4", seconds(p.avgMs, lang)).replace("%u", unit.of(lang)) else "",
            style = MaterialTheme.typography.labelMedium, color = Ink.muted)
    }
}

/** The staff: a single note with its landmark hint, or a group/melody with the asked note lit and answered ones marked. */
private fun score(ch: ReadingChapter, written: List<Pair<Pitch, Duration>>, index: Int, results: List<Pair<Int, Boolean>>, hint: Boolean): Score {
    val notes = written.map { it.first }
    if (ch.chunk == 1) {
        val (landmark, steps) = Clef.nearestLandmark(ch.clef, notes[0])
        val answered = results.firstOrNull()?.second
        return Reading.score(ReadingQuestion(ch.clef, notes[0], landmark, steps), hint, answered)
    }
    return Score(ch.clef, time = if (ch.melody) TimeSig.FOUR_FOUR else null, notes = written.mapIndexed { i, (p, d) ->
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
        StaffNote.note(p, d, mark, label)
    })
}

@Composable
private fun staffDescription(ch: ReadingChapter, notes: List<Pitch>, revealed: Boolean): String {
    val clef = if (ch.clef == Clef.TREBLE) t(S.TREBLE) else t(S.BASS)
    return "${t(S.STAFF_NOTE)}, $clef, ${notes.size}" + if (revealed) ": " + notes.joinToString(" ") { it.name } else ""
}
