package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import dev.natto.core.Band
import dev.natto.core.ChordChapter
import dev.natto.core.Clef
import dev.natto.core.Drum
import dev.natto.core.DrumChapter
import dev.natto.core.ColourLesson
import dev.natto.core.Curriculum
import dev.natto.core.Drill
import dev.natto.core.EarChapter
import dev.natto.core.Figure
import dev.natto.core.Lesson
import dev.natto.core.Lessons
import dev.natto.core.Notation
import dev.natto.core.Part
import dev.natto.core.Pitch
import dev.natto.core.ReadingChapter
import dev.natto.core.RhythmChapter
import dev.natto.core.Step
import dev.natto.core.Txt

/** A lesson text in the current language. */
@Composable
fun tx(t: Txt): String = if (LocalLang.current == Lang.VI) t.vi else t.en

// ─── Progress (no schedule: read the theory, meet each built practice chapter's goal) ───────────

fun chapterDone(id: String, s: NattoState): Boolean =
    Curriculum.MODE_NEW[id]?.let { it.name in s.modesMet } ?: (id in s.chaptersDone)

fun lessonDone(l: Lesson, s: NattoState): Boolean =
    l.id in s.lessonsRead && l.practice.filter { it in Curriculum.BUILT }.all { chapterDone(it, s) }

/** Tiếp tục: the first lesson in map order not done whose prerequisites are done; else the one last opened. */
fun nextLesson(s: NattoState): Lesson? {
    val open = Curriculum.LESSONS.filter { !lessonDone(it, s) }
    return open.firstOrNull { l -> l.needs.all { n -> Curriculum.lesson(n)?.let { lessonDone(it, s) } ?: true } }
        ?: s.lastLesson?.let { Curriculum.lesson(it) } ?: open.firstOrNull()
}

/** "Nên học trước: Phần 3": parts this part's lessons need that aren't done yet. */
fun missingParts(p: Part, s: NattoState): List<Int> = Curriculum.lessonsOf(p.number).flatMap { it.needs }
    .mapNotNull { Curriculum.lesson(it) }.filter { it.part != p.number && !lessonDone(it, s) }.map { it.part }.distinct().sorted()

// ─── Opening any chapter by id ───────────────────────────────────────────────────────────────

/** Any practice chapter by id, with where "Tiếp" goes decided by the caller (lesson or Luyện). */
@Composable
fun ChapterHost(id: String, onBack: () -> Unit, onNext: () -> Unit) {
    val rc = RhythmChapter.entries.firstOrNull { it.name == id }
    val cc = ChordChapter.entries.firstOrNull { it.name == id }
    val ec = EarChapter.entries.firstOrNull { it.name == id }
    val rd = ReadingChapter.entries.firstOrNull { it.name == id }
    val mode = Curriculum.MODE_NEW[id]
    val dc = DrumChapter.entries.firstOrNull { it.name == id }
    when {
        dc != null -> DrumTapScreen(dc, onBack, onNext)
        rc == RhythmChapter.VALUES -> ValuesScreen(onBack, onNext)
        rc != null -> TapScreen(rc, onBack, onNext)
        cc != null -> ChordChapterScreen(cc, onBack, onNext)
        ec != null -> EarChapterScreen(ec, onBack, onNext)
        rd != null -> ChapterScreen(rd, onBack, onNext)
        id in DRILL_IDS -> DrillScreen(Drill.valueOf(id), onBack, onNext)
        mode != null -> ColourLessonScreen(ColourLesson(mode), onBack = onBack, onRoom = { _, _ -> onNext() })
        else -> ComingSoon(id, onBack)
    }
}

@Composable
private fun ComingSoon(id: String, onBack: () -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        BackHeader(chapterTitle(id, LocalLang.current), null, onBack)
        Text(t(S.DRILL_SOON), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft, modifier = Modifier.padding(16.dp))
    }
}

@Composable
fun BackHeader(title: String, over: String?, onBack: () -> Unit) {
    val sound = LocalSound.current
    Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { sound.stop(); onBack() }) { Icon(painterResource(R.drawable.ic_back), contentDescription = t(S.BACK), tint = Ink.ink) }
        Column(Modifier.weight(1f)) {
            over?.let { Text(it, style = MaterialTheme.typography.labelMedium, color = Ink.muted) }
            Text(title, style = MaterialTheme.typography.titleLarge)
        }
    }
}

// ─── Học: map → part → lesson → its practice ──────────────────────────────────────────────────

/**
 * Học: the map of parts in three bands with a Tiếp tục card; a part's lessons; a lesson's steps and
 * its Thực hành; a practice chapter opened from a lesson comes back to that lesson.
 * Route: "map", "part:3", "lesson:3.2", "chapter:QUALITIES@3.2".
 */
@Composable
fun LearnHome() {
    var route by rememberSaveable { mutableStateOf("map") }
    val (kind, arg) = route.split(":", limit = 2).let { it[0] to it.getOrElse(1) { "" } }
    when (kind) {
        "part" -> PartScreen(arg.toInt(), onBack = { route = "map" }, onLesson = { route = "lesson:$it" },
            onChapter = { c, l -> route = "chapter:$c@$l" })
        "lesson" -> Curriculum.lesson(arg)?.let { l ->
            LessonScreen(l, onBack = { route = "part:${l.part}" }, onChapter = { route = "chapter:$it@${l.id}" },
                onNextLesson = { next -> route = next?.let { "lesson:${it.id}" } ?: "part:${l.part}" })
        } ?: run { route = "map" }
        "chapter" -> {
            val (c, l) = arg.split("@").let { it[0] to it.getOrElse(1) { "" } }
            val lesson = Curriculum.lesson(l)
            ChapterHost(c, onBack = { route = "lesson:$l" }, onNext = {
                // More practice in the lesson? Go there; else back to the lesson's Thực hành.
                val more = lesson?.practice?.dropWhile { it != c }?.drop(1)?.firstOrNull { it in Curriculum.BUILT }
                route = more?.let { "chapter:$it@$l" } ?: "lesson:$l"
            })
        }
        else -> MapScreen(onPart = { route = "part:$it" }, onLesson = { route = "lesson:$it" })
    }
}

@Composable
private fun MapScreen(onPart: (Int) -> Unit, onLesson: (String) -> Unit) {
    val s = LocalStore.current.state.value
    val next = nextLesson(s)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (s.lessonsRead.isEmpty()) Text(t(S.MAP_INTRO), style = MaterialTheme.typography.titleLarge)
        next?.let { l ->
            val shape = RoundedCornerShape(16.dp)
            val desc = "${t(S.CONTINUE)}: ${t(S.LESSON)} ${l.id} ${tx(l.title)}"
            Column(Modifier.fillMaxWidth().background(Ink.persimmonTint, shape).border(2.dp, Ink.persimmon, shape)
                .clickable(role = Role.Button) { onLesson(l.id) }.semantics(mergeDescendants = true) { contentDescription = desc }.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(t(S.CONTINUE), style = MaterialTheme.typography.labelLarge, color = Ink.persimmonDeep)
                Text("${t(S.LESSON)} ${l.id} · ${tx(l.title)}", style = MaterialTheme.typography.titleLarge)
                Text("${t(S.CAN_DO)}: ${tx(l.canDo)}", style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
                val step = s.lessonStep[l.id]
                if (step != null && l.id !in s.lessonsRead) Text(t(S.STEP_OF).replace("%1", "${step + 1}").replace("%2", "${l.steps.size}"),
                    style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            }
        }
        listOf(Band.READING to S.BAND_READING, Band.HARMONY to S.BAND_HARMONY, Band.EAR to S.BAND_EAR).forEach { (band, label) ->
            Text(t(label).uppercase(), style = MaterialTheme.typography.labelLarge, color = Ink.muted, modifier = Modifier.padding(top = 10.dp))
            Curriculum.PARTS.filter { it.band == band }.forEach { p -> PartRow(p, s, isNext = next?.part == p.number) { onPart(p.number) } }
        }
        Spacer(Modifier.size(16.dp))
    }
}

@Composable
private fun PartRow(p: Part, s: NattoState, isNext: Boolean, onOpen: () -> Unit) {
    val langNow = LocalLang.current
    val lessons = Curriculum.lessonsOf(p.number)
    val done = lessons.count { lessonDone(it, s) }
    val all = lessons.isNotEmpty() && done == lessons.size
    val shape = RoundedCornerShape(14.dp)
    val desc = "${t(S.PART)} ${p.number}: ${tx(p.title)}"
    Row(Modifier.fillMaxWidth().background(Ink.card, shape).border(if (isNext) 2.dp else 1.dp, if (isNext) Ink.persimmon else Ink.hairline, shape)
        .clickable(role = Role.Button, onClick = onOpen).semantics(mergeDescendants = true) { contentDescription = desc }.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(40.dp).background(if (all) Ink.done else Ink.paperDeep, CircleShape), contentAlignment = Alignment.Center) {
            if (all) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = Ink.card, modifier = Modifier.size(18.dp))
            else Text("${p.number}", style = MaterialTheme.typography.titleMedium, color = Ink.inkSoft)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(tx(p.title), style = MaterialTheme.typography.titleMedium)
            Text(tx(p.promise), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            val missing = missingParts(p, s)
            when {
                p.startNote != null && done == 0 -> Text(tx(p.startNote!!), style = MaterialTheme.typography.labelMedium, color = Ink.persimmonDeep)
                missing.isNotEmpty() && done == 0 -> Text(t(S.LEARN_FIRST).replace("%s", missing.joinToString(", ") { "${S.PART.of(langNow)} $it" }),
                    style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f).height(4.dp).background(Ink.hairline, RoundedCornerShape(2.dp))) {
                    if (lessons.isNotEmpty()) Box(Modifier.fillMaxWidth(done.toFloat() / lessons.size).height(4.dp).background(Ink.done, RoundedCornerShape(2.dp)))
                }
                Text("$done/${lessons.size} ${t(S.LESSONS_UNIT)}", style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartScreen(n: Int, onBack: () -> Unit, onLesson: (String) -> Unit, onChapter: (String, String) -> Unit) {
    val langNow = LocalLang.current
    val s = LocalStore.current.state.value
    val lang = LocalLang.current
    val p = Curriculum.PARTS.first { it.number == n }
    val lessons = Curriculum.lessonsOf(n)
    Column(Modifier.fillMaxWidth()) {
        BackHeader(tx(p.title), "${t(S.PART)} $n · ${lessons.count { lessonDone(it, s) }}/${lessons.size} ${t(S.LESSONS_DONE)}", onBack)
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(tx(p.promise), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
            lessons.forEach { l ->
                val done = lessonDone(l, s); val read = l.id in s.lessonsRead
                val shape = RoundedCornerShape(14.dp)
                Column(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val desc = "${t(S.LESSON)} ${l.id}: ${tx(l.title)}"
                    Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).clickable(role = Role.Button) { onLesson(l.id) }
                        .semantics(mergeDescendants = true) { contentDescription = desc },
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(Modifier.size(28.dp).background(when { done -> Ink.done; read -> Ink.persimmonTint; else -> Color.Transparent }, CircleShape)
                            .border(2.dp, if (done) Ink.done else if (read) Ink.persimmon else Ink.rule, CircleShape), contentAlignment = Alignment.Center) {
                            if (done) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = Ink.card, modifier = Modifier.size(14.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text("${l.id} · ${tx(l.title)}", style = MaterialTheme.typography.titleMedium)
                            Text("${t(S.CAN_DO)}: ${tx(l.canDo)}", style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                        }
                        Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Ink.muted)
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        l.practice.forEach { c -> PracticeChip(c, s, lang) { onChapter(c, l.id) } }
                    }
                }
            }
            val leadsTo = lessons.flatMap { Curriculum.dependents(it.id) }.map { it.part }.filter { it != n }.distinct().sorted()
            if (leadsTo.isNotEmpty()) Text(t(S.LEADS_TO).replace("%s", leadsTo.joinToString(", ") { "${S.PART.of(langNow)} $it" }),
                style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
            Spacer(Modifier.size(12.dp))
        }
    }
}

/** A practice chapter as a pill (44 dp touch): its name and a tick when done; planned ones say so. */
@Composable
private fun PracticeChip(id: String, s: NattoState, lang: Lang, onOpen: () -> Unit) {
    val built = id in Curriculum.BUILT
    val done = built && chapterDone(id, s)
    val label = if (built) chapterTitle(id, lang) else "${chapterTitle(id, lang)} · ${t(S.SOON)}"
    Box(Modifier.heightIn(min = 44.dp).clickable(enabled = built, role = Role.Button, onClick = onOpen), contentAlignment = Alignment.Center) {
        Row(Modifier.background(if (done) Ink.done.copy(alpha = 0.12f) else Ink.paperDeep, RoundedCornerShape(50))
            .padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (done) Icon(painterResource(R.drawable.ic_check), contentDescription = null, tint = Ink.done, modifier = Modifier.size(14.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = if (built) Ink.inkSoft else Ink.muted, maxLines = 1)
        }
    }
}

// ─── The lesson screen: its steps, then Thực hành ─────────────────────────────────────────────

/**
 * One lesson: steps one screen at a time (dots + "2 / 4", Trước / Tiếp), each a heading, a few
 * sentences, a figure that plays and an optional Thử; the last screen is Thực hành (what you can
 * now do, the practice chapters with their finish lines, Bài tiếp). Reaching it marks the lesson read.
 */
@Composable
fun LessonScreen(l: Lesson, onBack: () -> Unit, onChapter: (String) -> Unit, onNextLesson: (Lesson?) -> Unit) {
    val store = LocalStore.current
    val sound = LocalSound.current
    val lang = LocalLang.current
    val s = store.state.value
    val last = l.steps.size                                   // index of the Thực hành screen
    var step by remember(l.id) { mutableStateOf((s.lessonStep[l.id] ?: 0).coerceIn(0, last)) }
    LaunchedEffect(l.id) { store.update { it.copy(lastLesson = l.id) } }
    LaunchedEffect(step) {
        store.update { st -> st.copy(lessonStep = st.lessonStep + (l.id to step), lessonsRead = if (step == last) st.lessonsRead + l.id else st.lessonsRead) }
    }
    Column(Modifier.fillMaxWidth()) {
        BackHeader(tx(l.title), "${t(S.LESSON)} ${l.id}", onBack)
        StepDots(step, last + 1)
        val scroll = androidx.compose.runtime.key(step) { rememberScrollState() }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (step < last) StepView(l, step)
            else PracticeStep(l, s, lang, onChapter)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (step > 0) OutlinedButton(onClick = { sound.stop(); step-- }, modifier = Modifier.weight(1f).heightIn(min = 52.dp)) { Text(t(S.PREV), color = Ink.ink) }
            if (step < last) Button(onClick = { sound.stop(); step++ }, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(if (step == last - 1) t(S.TO_PRACTICE) else t(S.NEXT)) }
            else {
                val next = Curriculum.LESSONS.getOrNull(Curriculum.LESSONS.indexOf(l) + 1)
                Button(onClick = { sound.stop(); onNextLesson(next) }, modifier = Modifier.weight(1f).heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.ink)) { Text(if (next != null) "${t(S.NEXT_LESSON)}: ${next.id}" else t(S.BACK)) }
            }
        }
    }
}

@Composable
private fun StepDots(step: Int, count: Int) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        (0 until count).forEach { i ->
            Box(Modifier.weight(1f).height(4.dp).background(when { i < step -> Ink.done; i == step -> Ink.persimmon; else -> Ink.hairline }, RoundedCornerShape(2.dp)))
        }
        Text("${step + 1} / $count", style = MaterialTheme.typography.labelMedium, color = Ink.muted, modifier = Modifier.padding(start = 6.dp))
    }
}

/** One theory step: heading, text, the figure, its play buttons, and the Thử. Also used in the chapter's sheet. */
@Composable
fun StepView(l: Lesson, index: Int) {
    val st: Step = l.steps[index]
    val sound = LocalSound.current
    Text(tx(st.heading), style = MaterialTheme.typography.titleLarge)
    Text(tx(st.body), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
    st.figure?.let { FigureView(it) }
    st.listen.forEachIndexed { i, ls -> PlayButton("lesson-${l.id}-$index-$i", Lessons.phrase(ls), tx(ls.label), Modifier.fillMaxWidth()) }
    st.tryIt?.let { tr ->
        var picked by remember(l.id, index) { mutableStateOf<String?>(null) }
        val panel = RoundedCornerShape(16.dp)
        Column(Modifier.fillMaxWidth().background(Ink.paperDeep, panel).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("${t(S.TRY)}: ${tx(tr.prompt)}", style = MaterialTheme.typography.titleMedium)
            tr.figure?.let { FigureView(it) }
            val right = picked?.let { p -> if (tr.isKey) Math.floorMod(p.toInt(), 12) == Math.floorMod(Pitch.parse(tr.answer).midi, 12) else p == tr.answer }
            if (tr.isKey) {
                val ans = Pitch.parse(tr.answer)
                val low = if (ans.midi in 60..71) 60 else 48 + 12 * ((ans.midi - 48) / 12).coerceIn(0, 2)
                PianoKeyboard(low, onKey = { k -> sound.tap(k); if (picked == null) picked = "$k" },
                    marks = picked?.let { p -> buildMap {
                        (low..low + 12).filter { Math.floorMod(it, 12) == Math.floorMod(ans.midi, 12) }.forEach { put(it, KeyMark.RIGHT) }
                        if (right == false) put(p.toInt(), KeyMark.WRONG)
                    } } ?: emptyMap())
            } else {
                tr.options.forEachIndexed { i, o ->
                    val state = when { picked == null -> 0; "$i" == tr.answer -> 1; "$i" == picked -> 2; else -> 0 }
                    OutlinedButton(onClick = { if (picked == null) picked = "$i" }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = when (state) { 1 -> Ink.done.copy(alpha = 0.14f); 2 -> Ink.persimmonTint; else -> Ink.card })) {
                        Text(tx(o), color = Ink.ink)
                    }
                }
            }
            if (picked != null) {
                Text((if (right == true) t(S.READ_RIGHT) else t(S.NOT_QUITE)) + (tr.explain?.let { ". " + tx(it) } ?: ""),
                    style = MaterialTheme.typography.bodyMedium, color = if (right == true) Ink.done else Ink.persimmonDeep)
                if (right == false) OutlinedButton(onClick = { picked = null }, modifier = Modifier.heightIn(min = 44.dp)) { Text(t(S.TRY_AGAIN), color = Ink.ink) }
            }
        }
    }
}

/** A lesson figure: a staff (scrolls sideways when long), the keyboard with marked keys, or both. */
@Composable
fun FigureView(f: Figure) {
    val shape = RoundedCornerShape(16.dp)
    when (f) {
        is Figure.Staff -> Box(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 10.dp),
            contentAlignment = Alignment.Center) {
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                val lang = LocalLang.current
                StaffView(Notation.score(f), description = t(S.STAFF_NOTE) + ": " + Notation.parse(f.notes).joinToString(" ") {
                    it.pitches.joinToString("+") { p -> if (f.clef == Clef.PERCUSSION) Drum.of(p)?.let { d -> if (lang == Lang.VI) d.vi else d.en } ?: p.name else p.name }.ifEmpty { "–" }
                })
            }
        }
        is Figure.Keys -> {
            val sound = LocalSound.current
            val low = Pitch.parse(f.low).midi.let { if (isBlackKey(it)) it - 1 else it }
            val marked = f.marked.map { Pitch.parse(it) }
            val spelling = (marked + f.labels.keys.map { Pitch.parse(it) }).associateBy { it.midi }
            PianoKeyboard(low, onKey = sound::tap, marks = marked.associate { it.midi to KeyMark.LIT },
                dots = f.labels.entries.associate { (p, lab) -> Pitch.parse(p).midi to KeyDot(lab, KeyDot.Style.ACCENT) }, spelling = spelling)
        }
        is Figure.Both -> { FigureView(f.staff); FigureView(f.keys) }
    }
}

@Composable
private fun PracticeStep(l: Lesson, s: NattoState, lang: Lang, onChapter: (String) -> Unit) {
    val langNow = lang
    Text(t(S.PRACTICE), style = MaterialTheme.typography.titleLarge)
    Text("${t(S.CAN_DO)}: ${tx(l.canDo)}", style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
    l.practice.forEachIndexed { i, c ->
        val built = c in Curriculum.BUILT
        val done = built && chapterDone(c, s)
        val shape = RoundedCornerShape(14.dp)
        Column(Modifier.fillMaxWidth().background(if (i == 0 && !done) Ink.persimmonTint else Ink.card, shape)
            .border(if (i == 0 && !done) 2.dp else 1.dp, if (i == 0 && !done) Ink.persimmon else Ink.hairline, shape).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (i > 0) Text(t(S.THEN), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            Text(chapterTitle(c, lang), style = MaterialTheme.typography.titleMedium)
            Text(if (!built) t(S.DRILL_SOON) else if (done) t(S.CHAPTER_DONE) else chapterGoal(c, lang),
                style = MaterialTheme.typography.labelMedium, color = if (done) Ink.done else Ink.muted)
            if (built) Button(onClick = { onChapter(c) }, modifier = Modifier.heightIn(min = 48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (done) Ink.done else Ink.persimmon)) { Text(if (done) t(S.PRACTISE_AGAIN) else t(S.START_PRACTICE)) }
        }
    }
    l.realPiano?.let { Text("${t(S.ON_REAL_PIANO)}: ${tx(it)}", style = MaterialTheme.typography.bodyMedium, color = Ink.muted) }
    if (l.links.isNotEmpty()) Text(t(S.SEE_ALSO) + ": " + l.links.mapNotNull { Curriculum.lesson(it) }.joinToString(" · ") { "${it.id} ${if (langNow == Lang.VI) it.title.vi else it.title.en}" },
        style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
}

// ─── Luyện: every chapter in six groups ──────────────────────────────────────────────────────

/** Luyện: all practice chapters, grouped Đọc nốt · Nhịp · Trống · Hợp âm · Modes · Tai; each labelled by its lesson. */
@Composable
fun PracticeHome() {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val groups = remember {
        listOf(S.GROUP_NOTES, S.GROUP_RHYTHM, S.GROUP_DRUMS, S.GROUP_CHORDS, S.GROUP_MODES, S.GROUP_EAR)
            .map { g -> g to Curriculum.PRACTICE_ORDER.filter { practiceGroup(it) == g } }
    }
    open?.let { id ->
        val group = groups.first { id in it.second }.second
        ChapterHost(id, onBack = { open = null }, onNext = { open = group.getOrNull(group.indexOf(id) + 1) })
        return
    }
    val s = LocalStore.current.state.value
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(t(S.PRACTICE_LEAD), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
        groups.forEach { (label, ids) ->
            Text(t(label).uppercase(), style = MaterialTheme.typography.labelLarge, color = Ink.muted, modifier = Modifier.padding(top = 8.dp))
            val next = ids.firstOrNull { !chapterDone(it, s) }
            ids.forEach { id ->
                val lesson = Curriculum.lessonOfChapter(id)
                ChapterRow(lesson?.id ?: "·", id, chapterDone(id, s), id == next) { open = id }
            }
        }
        Spacer(Modifier.size(16.dp))
    }
}

private val DRILL_IDS = Drill.entries.map { it.name }.toSet()

/** Luyện's six groups: notes (reading, keys, lead sheets), rhythm, drums, chords, modes, ear. */
fun practiceGroup(id: String): S = when {
    id.startsWith("DRUM_") -> S.GROUP_DRUMS
    RhythmChapter.entries.any { it.name == id } -> S.GROUP_RHYTHM
    EarChapter.entries.any { it.name == id } || id == "EAR_CADENCE" || id == "MAJOR_MINOR" -> S.GROUP_EAR
    id.startsWith("MODE_") || id == "NAME_MODE" -> S.GROUP_MODES
    ReadingChapter.entries.any { it.name == id } || id in setOf("KEY_NAMES", "KEY_MELODY", "LEAD_SHEET") -> S.GROUP_NOTES
    else -> S.GROUP_CHORDS
}

// ─── Tra cứu: the tools you consult ────────────────────────────────────────────────────────────

/** Tra cứu: the Modes ladder (→ Phòng mode, Mode mới) and "Từ hợp âm sang gam". */
@Composable
fun LookupHome() {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    when (open) {
        "modes" -> Column(Modifier.fillMaxWidth()) { BackHeader(t(S.TAB_MODES), null) { open = null }; Box(Modifier.weight(1f)) { ModesScreen() } }
        "scale" -> TheoryScreen(onBack = { open = null })
        else -> Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(t(S.LOOKUP_LEAD), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
            LookupCard(t(S.TAB_MODES), t(S.LOOKUP_MODES)) { open = "modes" }
            LookupCard(t(S.EXPLORE_SCALE), t(S.THEORY_SUB)) { open = "scale" }
        }
    }
}

@Composable
private fun LookupCard(title: String, sub: String, onOpen: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Row(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).clickable(role = Role.Button, onClick = onOpen)
        .semantics(mergeDescendants = true) { contentDescription = title }.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(sub, style = MaterialTheme.typography.labelMedium, color = Ink.muted)
        }
        Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Ink.muted)
    }
}

