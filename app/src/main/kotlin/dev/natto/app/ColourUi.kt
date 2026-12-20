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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import dev.natto.core.ColourLesson
import dev.natto.core.Mode
import dev.natto.core.ModeUses
import dev.natto.core.Scheduler
import dev.natto.core.Skill
import dev.natto.core.Sounds
import java.time.LocalDate

/** The five steps of F-5, shown as the design's progress segments. */
private enum class ColourStep(val label: S) { LISTEN(S.STEP_LISTEN), COLOUR(S.STEP_COLOUR), NAME(S.STEP_NAME), USE(S.STEP_USE), AGAIN(S.STEP_AGAIN) }

/** How each version sounds, in words a player would use (the design's "buồn, khép lại" / "ấm, mở ra"). */
private fun feel(mode: Mode, colour: Boolean, lang: Lang): String {
    val vi = when (mode) {
        Mode.DORIAN -> if (colour) "Vẫn thứ, nhưng ấm, mở ra" else "Thứ thường: buồn, khép lại"
        Mode.PHRYGIAN -> if (colour) "Tối hơn, căng, như sắp có chuyện" else "Thứ thường: buồn nhưng yên"
        Mode.LYDIAN -> if (colour) "Sáng hơn nữa, lơ lửng, mơ màng" else "Trưởng thường: sáng, vững chân"
        Mode.MIXOLYDIAN -> if (colour) "Vẫn trưởng, nhưng bụi, thả lỏng" else "Trưởng thường: sáng, ngay ngắn"
        else -> ""
    }
    val en = when (mode) {
        Mode.DORIAN -> if (colour) "Still minor, but warm and open" else "Plain minor: sad, closed in"
        Mode.PHRYGIAN -> if (colour) "Darker, tense, something is coming" else "Plain minor: sad but calm"
        Mode.LYDIAN -> if (colour) "Even brighter, floating, dreamy" else "Plain major: bright, grounded"
        Mode.MIXOLYDIAN -> if (colour) "Still major, but gritty, relaxed" else "Plain major: bright, tidy"
        else -> ""
    }
    return if (lang == Lang.VI) vi else en
}

/**
 * Mode mới (F-5): hear a vamp, hear it with one note changed, find that note inside a chord you
 * already play, and only then see the name; then improvise on it. Finishing makes the mode's
 * colour card (state Đang học), so Modes tab opens Phòng mode for it next time.
 */
@Composable
fun ColourLessonScreen(lesson: ColourLesson, onBack: () -> Unit, onRoom: (Mode, String) -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    val store = LocalStore.current
    val now by sound.nowPlaying.collectAsState()
    var stepName by rememberSaveable(lesson) { mutableStateOf(ColourStep.LISTEN.name) }
    val step = ColourStep.valueOf(stepName)
    var withColour by rememberSaveable(lesson) { mutableStateOf(true) }
    var drone by rememberSaveable(lesson) { mutableStateOf(true) }
    var colourHits by rememberSaveable(lesson) { mutableIntStateOf(0) }
    val mode = lesson.mode
    val colourName = noteName(lesson.colour, lang)
    val refName = noteName(lesson.referenceNote, lang)
    val rootName = noteName(lesson.root, lang)

    val vampId = "colour-vamp"
    fun vampPhrase(colour: Boolean, d: Boolean = drone) =
        Sounds.vamp(lesson.root, if (colour) mode else lesson.reference, lesson.vamp, drone = d)
    fun playVamp(colour: Boolean, d: Boolean = drone) = sound.play(vampId, vampPhrase(colour, d))
    fun go(s: ColourStep) { stepName = s.name }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), contentDescription = t(S.BACK), tint = Ink.ink) }
            Column(Modifier.weight(1f)) {
                Text(t(S.COLOUR_NEW), style = MaterialTheme.typography.titleLarge)
                Text(lesson.chords.joinToString(" → ") { it.name } + " · " + (if (lang == Lang.VI) ModeUses.ALL.getValue(mode).styleVi else ModeUses.ALL.getValue(mode).styleEn),
                    style = MaterialTheme.typography.labelMedium, color = Ink.muted, maxLines = 1)
            }
        }
        Progress(step)
        // A new step starts at the top (its own scroll state).
        val scroll = androidx.compose.runtime.key(step) { rememberScrollState() }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            when (step) {
                ColourStep.LISTEN -> {
                    Text(t(S.COLOUR_LISTEN_HEAD), style = MaterialTheme.typography.titleLarge)
                    VampCard(lesson.chords.joinToString(" → ") { it.name }, rootName, drone, playing = now == vampId,
                        onPlay = { if (now == vampId) sound.stop() else playVamp(true) },
                        onDrone = { drone = it; if (now == vampId) playVamp(true, it) })
                    Text(t(S.COLOUR_LISTEN_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
                    PianoKeyboard(lesson.keyboardLow, onKey = sound::tap)
                }
                ColourStep.COLOUR -> {
                    Text(t(S.COLOUR_HEAD), style = MaterialTheme.typography.titleLarge)
                    VampCard((if (withColour) lesson.chords else lesson.referenceChords).joinToString(" → ") { it.name }, rootName, drone,
                        playing = now == vampId, onPlay = { if (now == vampId) sound.stop() else playVamp(withColour) },
                        onDrone = { drone = it; if (now == vampId) playVamp(withColour, it) })
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf(false, true).forEach { c ->
                            Choice("${t(S.WITH)} ${if (c) colourName else refName}", feel(mode, c, lang), selected = withColour == c,
                                modifier = Modifier.weight(1f)) { withColour = c; playVamp(c) }
                        }
                    }
                    val dots = lesson.scaleKeys.associateWith { KeyDot() } + (lesson.colour.midi to KeyDot(style = KeyDot.Style.ACCENT)) +
                        (lesson.referenceNote.midi to KeyDot(dashMark(lesson.referenceNote.alter), KeyDot.Style.OUTLINE))
                    PianoKeyboard(lesson.keyboardLow, onKey = sound::tap, dots = dots,
                        marks = mapOf(lesson.colour.midi to KeyMark.LIT, lesson.referenceNote.midi to KeyMark.GHOST))
                    Text(t(S.COLOUR_KEYS_NOTE).replace("%s", refName), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                    Panel {
                        Text(t(S.COLOUR_FOUND_HEAD).replace("%s", colourName), style = MaterialTheme.typography.titleMedium)
                        val ch = lesson.colourChord
                        Text(buildAnnotatedString {
                            append(t(S.COLOUR_FOUND_A).replace("%s", ch.name))
                            ch.notes.forEachIndexed { i, p ->
                                if (i > 0) append(" – ")
                                val isColour = p.letter == lesson.colour.letter
                                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = if (isColour) Ink.persimmon else Ink.ink)) { append(noteName(p, lang)) }
                            }
                            append(". ")
                            append(t(S.COLOUR_FOUND_B).replace("%s", rootName))
                        }, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                ColourStep.NAME -> {
                    val ref = lesson.reference
                    Text("${t(S.NAME_IS)} ${mode.label(lang)}.", style = MaterialTheme.typography.headlineMedium)
                    Text(t(S.NAME_LEAD).replace("%1", ref.label(lang)).replace("%2", mode.degreeLabels[lesson.degree - 1])
                        .replace("%3", colourName).replace("%4", refName), style = MaterialTheme.typography.bodyLarge)
                    Panel {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            mode.degreeLabels.forEachIndexed { i, d ->
                                val c = i + 1 == lesson.degree
                                DegreeChip(d, fill = if (c) Ink.persimmon else Ink.paperDeep, fg = if (c) Ink.card else Ink.inkSoft, underline = c)
                            }
                        }
                        val up = Mode.entries.getOrNull(mode.ordinal - 1)?.label(lang)
                        val down = Mode.entries.getOrNull(mode.ordinal + 1)?.label(lang)
                        Text(t(S.NAME_LADDER).replace("%1", up ?: "-").replace("%2", down ?: "-"), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
                        Text("${t(S.HEARD_IN)}: ${if (lang == Lang.VI) ModeUses.ALL.getValue(mode).styleVi else ModeUses.ALL.getValue(mode).styleEn}",
                            style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
                    }
                }
                ColourStep.USE -> {
                    Text(t(S.USE_HEAD).replace("%s", colourName), style = MaterialTheme.typography.titleLarge)
                    VampCard(lesson.chords.joinToString(" → ") { it.name }, rootName, drone, playing = now == vampId,
                        onPlay = { if (now == vampId) sound.stop() else playVamp(true) },
                        onDrone = { drone = it; if (now == vampId) playVamp(true, it) })
                    PianoKeyboard(lesson.keyboardLow, onKey = { k ->
                        sound.tap(k)
                        if (k % 12 == lesson.colour.midi % 12) colourHits++
                    }, marks = mapOf(lesson.colour.midi to KeyMark.LIT), dots = mapOf(lesson.colour.midi to KeyDot(style = KeyDot.Style.ACCENT)))
                    Text(t(S.USE_HITS).replace("%s", colourName).replace("%d", "$colourHits"), style = MaterialTheme.typography.bodyMedium,
                        color = if (colourHits >= 3) Ink.done else Ink.inkSoft)
                    Text("${t(S.HOW_TO_PLAY)}: ${if (lang == Lang.VI) ModeUses.ALL.getValue(mode).tipVi else ModeUses.ALL.getValue(mode).tipEn}",
                        style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
                }
                ColourStep.AGAIN -> {
                    Text(t(S.AGAIN_HEAD), style = MaterialTheme.typography.titleLarge)
                    Text(t(S.AGAIN_LEAD).replace("%s", mode.label(lang)), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(mode.label(lang), style = MaterialTheme.typography.titleMedium)
                        StatePill(modeState(mode))
                    }
                }
            }
        }
        // The step's one main action, pinned at the bottom as in the design.
        val (label, action) = when (step) {
            ColourStep.LISTEN -> t(S.NEXT_CHANGE_ONE) to { go(ColourStep.COLOUR) }
            ColourStep.COLOUR -> t(S.SEE_NAME) to { go(ColourStep.NAME) }
            ColourStep.NAME -> t(S.USE_HEAD).replace("%s", colourName) to { go(ColourStep.USE); playVamp(true) }
            ColourStep.USE -> t(S.DONE) to {
                sound.stop()
                val today = LocalDate.now().toEpochDay()
                store.update { it.copy(cards = Scheduler.record(it.cards, lesson.cardId, Skill.MODE_COLOUR, correct = true, fast = false, today = today)) }
                go(ColourStep.AGAIN)
            }
            ColourStep.AGAIN -> "${t(S.OPEN_ROOM)}: ${mode.label(lang)}" to { onRoom(mode, lesson.root.name) }
        }
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
            Button(onClick = action, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(label) }
            if (step < ColourStep.NAME) {
                TextButton(onClick = { onRoom(mode, lesson.root.name) }, modifier = Modifier.align(Alignment.CenterHorizontally).heightIn(min = 44.dp)) {
                    Text(t(S.SKIP_TO_ROOM), color = Ink.muted)
                }
            }
        }
    }
}

private fun dashMark(alter: Int) = if (alter < 0) "♭" else "♯"

@Composable
private fun Progress(step: ColourStep) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        ColourStep.entries.forEach { s ->
            val c = when { s < step -> Ink.done; s == step -> Ink.persimmon; else -> Ink.hairline }
            Column(Modifier.weight(1f)) {
                Box(Modifier.fillMaxWidth().height(3.dp).background(c, RoundedCornerShape(2.dp)))
                Spacer(Modifier.height(4.dp))
                Text(t(s.label), style = MaterialTheme.typography.labelMedium.copy(fontWeight = if (s == step) FontWeight.SemiBold else FontWeight.Medium),
                    color = when { s < step -> Ink.done; s == step -> Ink.persimmonDeep; else -> Ink.muted }, maxLines = 1)
            }
        }
    }
}

@Composable
private fun Panel(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
}

/** The vamp: big play/stop, its chords, and the drone switch ("Nền Rê"). */
@Composable
private fun VampCard(chords: String, rootName: String, drone: Boolean, playing: Boolean, onPlay: () -> Unit, onDrone: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val desc = if (playing) t(S.STOP) else t(S.LISTEN)
        Box(Modifier.size(52.dp).background(Ink.ink, CircleShape).clickable(role = Role.Button, onClick = onPlay)
            .semantics { contentDescription = desc }, contentAlignment = Alignment.Center) {
            Icon(painterResource(if (playing) R.drawable.ic_stop else R.drawable.ic_play), contentDescription = null, tint = Ink.card, modifier = Modifier.size(22.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(chords, style = MaterialTheme.typography.titleMedium)
            Text(t(S.VAMP_LOOPS).replace("%s", rootName), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(role = Role.Checkbox) { onDrone(!drone) }) {
            Checkbox(checked = drone, onCheckedChange = onDrone, colors = CheckboxDefaults.colors(checkedColor = Ink.persimmon))
            Text("${t(S.DRONE)} $rootName", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
private fun Choice(title: String, sub: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    Column(modifier.heightIn(min = 76.dp).background(if (selected) Ink.persimmonTint else Ink.card, shape)
        .border(if (selected) 2.dp else 1.dp, if (selected) Ink.persimmon else Ink.hairline, shape)
        .clickable(role = Role.RadioButton, onClick = onClick).semantics { this.selected = selected }.padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = if (selected) Ink.persimmonDeep else Ink.ink)
        Text(sub, style = MaterialTheme.typography.labelMedium, color = Ink.inkSoft)
    }
}
