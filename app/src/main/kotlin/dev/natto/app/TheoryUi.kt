package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import dev.natto.core.Clef
import dev.natto.core.Duration
import dev.natto.core.PlayAlong
import dev.natto.core.Scheduler
import dev.natto.core.Score
import dev.natto.core.Skill
import dev.natto.core.Sounds
import dev.natto.core.StaffNote
import dev.natto.core.Theory
import dev.natto.core.TheoryChord
import dev.natto.core.TimeSig
import dev.natto.core.changedDegree
import java.time.LocalDate

/**
 * Lý thuyết (F-4) for piece 1: pick a chord → its arpeggio on the staff with right-hand fingers →
 * the scale as "arpeggio + fill-in notes" on the keyboard → the bridge to modes (keep the chord,
 * change one fill-in). "Chơi theo" lights the arpeggio key by key; finishing it is an ARPEGGIO card.
 */
@Composable
fun TheoryScreen(pieceTitle: String, onBack: () -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    val store = LocalStore.current
    var chordIndex by rememberSaveable { mutableIntStateOf(0) }
    val chord = Theory.PIECE1[chordIndex]
    var along by remember(chord) { mutableStateOf<PlayAlong?>(null) }
    var startedAt by remember(chord) { mutableLongStateOf(0L) }
    var result by remember(chord) { mutableStateOf<String?>(null) }

    fun startAlong() {
        sound.stop()
        along = PlayAlong(chord.upDown.map { it.midi }); startedAt = System.currentTimeMillis(); result = null
    }
    fun key(midi: Int) {
        sound.tap(midi)
        val a = (along ?: return).press(midi)
        along = a
        if (a.done) {
            val ok = a.mistakes == 0
            val fast = Scheduler.isFast(Skill.ARPEGGIO, (System.currentTimeMillis() - startedAt).toInt())
            val today = LocalDate.now().toEpochDay()
            store.update { it.copy(cards = Scheduler.record(it.cards, "arp-${chord.name}", Skill.ARPEGGIO, ok, fast, today)) }
            result = if (ok) t(S.ALONG_CLEAN, lang) else t(S.ALONG_MISSES, lang).replace("%d", "${a.mistakes}")
            along = null
        }
    }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { sound.stop(); onBack() }) { Icon(painterResource(R.drawable.ic_back), contentDescription = t(S.BACK), tint = Ink.ink) }
            Column(Modifier.weight(1f)) {
                Text("${t(S.PASS_THEORY)} · $pieceTitle", style = MaterialTheme.typography.titleMedium)
                Text(t(S.THEORY_SUB), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            }
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(t(S.THEORY_HEAD), style = MaterialTheme.typography.titleLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Theory.PIECE1.forEachIndexed { i, c ->
                    val on = i == chordIndex
                    val shape = RoundedCornerShape(12.dp)
                    Box(Modifier.weight(1f).heightIn(min = 48.dp).background(if (on) Ink.ink else Ink.card, shape)
                        .border(1.dp, if (on) Ink.ink else Ink.rule, shape)
                        .clickable(role = Role.Tab) { chordIndex = i; sound.play("theory-block-${c.name}", Sounds.blockThenBroken(c)) }
                        .semantics { selected = on; contentDescription = "${c.name}, ${c.roman}" },
                        contentAlignment = Alignment.Center) {
                        Text(c.name, style = MaterialTheme.typography.titleMedium, color = if (on) Ink.card else Ink.ink)
                    }
                }
            }

            // The arpeggio on the staff, fingers under the notes.
            Panel {
                val score = Score(Clef.TREBLE, time = TimeSig.FOUR_FOUR, notes = chord.upDown.mapIndexed { i, p ->
                    StaffNote(listOf(p), Duration.QUARTER, chord = if (i == 0) chord.name else null, label = "${chord.upDownFingers[i]}",
                        mark = if (along?.index == i) StaffNote.Mark.CURRENT else StaffNote.Mark.NONE)
                })
                Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), contentAlignment = Alignment.Center) {
                    StaffView(score, description = "${t(S.STAFF_NOTE)}: ${chord.name}, " + chord.upDown.joinToString(" ") { it.name })
                }
                Text(t(S.FINGERS_UNDER), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                PlayButton("theory-block-${chord.name}", Sounds.blockThenBroken(chord), t(S.HEAR_BLOCK_BROKEN))
            }

            // Scale = arpeggio + fill-ins; the same keyboard runs "Chơi theo".
            Panel {
                Text(t(S.SCALE_IS), style = MaterialTheme.typography.titleMedium)
                val a = along
                val notes = chord.scaleNotes
                val dots = if (a == null) notes.mapIndexed { i, p ->
                    p.midi to KeyDot("${i + 1}", if (chord.isChordTone(i)) KeyDot.Style.ACCENT else KeyDot.Style.OUTLINE)
                }.toMap() else a.next?.let { mapOf(it to KeyDot("${chord.upDownFingers[a.index]}", KeyDot.Style.ACCENT)) } ?: emptyMap()
                val marks = a?.next?.let { mapOf(it to KeyMark.LIT) } ?: emptyMap()
                PianoKeyboard(chord.root.midi, onKey = ::key, dots = dots, marks = marks, labels = a != null)
                if (a != null) {
                    Text(t(S.ALONG_PROGRESS).replace("%1", "${a.index}").replace("%2", "${a.targets.size}").replace("%3", "${a.mistakes}"),
                        style = MaterialTheme.typography.bodyMedium, color = Ink.persimmonDeep)
                } else {
                    Text(fingeringText(chord, lang), style = MaterialTheme.typography.bodyMedium)
                    result?.let { Text(it, style = MaterialTheme.typography.bodyMedium, color = Ink.done) }
                    PlayButton("theory-scale-${chord.name}", Sounds.line(notes), t(S.HEAR_SCALE))
                }
            }

            // Bridge to modes.
            Panel {
                Text(t(S.BRIDGE_HEAD), style = MaterialTheme.typography.titleMedium)
                chord.bridge.forEach { m ->
                    val sc = dev.natto.core.scale(chord.root, m)
                    val changed = changedDegree(m, chord.home)
                    val id = "theory-mode-${chord.name}-${m.name}"
                    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .clickable(role = Role.Button) { sound.toggle(id, Sounds.scaleOverDrone(chord.root, m)) }
                        .semantics(mergeDescendants = true) { contentDescription = "${chord.root.pitchClassName} ${m.label(lang)}: " + sc.joinToString(" ") { it.pitchClassName } },
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.width(104.dp)) {
                            Text(m.plainName, style = MaterialTheme.typography.labelLarge)
                            Text(if (changed == null) (if (chord.minor) t(S.PARENT_MINOR) else t(S.PARENT_MAJOR)) else t(S.ONE_FILL_CHANGED),
                                style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            sc.forEachIndexed { i, p ->
                                val tone = chord.isChordTone(i)
                                val isChanged = changed == i + 1
                                DegreeChip(p.pitchClassName, fill = when { isChanged -> Ink.persimmon; tone -> Ink.ink; else -> Ink.card },
                                    fg = if (isChanged || tone) Ink.card else Ink.inkSoft, dashed = !tone && !isChanged)
                            }
                        }
                    }
                }
                Text(t(S.BRIDGE_FOOT), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlayButton("theory-loop", Sounds.arpeggioLoop(Theory.PIECE1), t(S.HEAR_LOOP), Modifier.weight(1f).heightIn(min = 52.dp))
            Button(onClick = { if (along == null) startAlong() else along = null }, modifier = Modifier.weight(1.25f).heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.ink),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)) {
                Text(if (along == null) t(S.PLAY_ALONG) else t(S.STOP), maxLines = 1)
            }
        }
    }
}

/** "Tay phải: 1 2 3, ngón cái luồn dưới sang Fa, 1 2 3 4 5." */
private fun fingeringText(c: TheoryChord, lang: Lang) = buildAnnotatedString {
    val f = c.scaleFingers; val k = c.thumbUnder
    append(S.RIGHT_HAND.of(lang) + ": ")
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(f.take(k).joinToString(" ")) }
    append(", " + S.THUMB_UNDER.of(lang).replace("%s", noteName(c.scaleNotes[k], lang)) + ", ")
    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(f.drop(k).joinToString(" ")) }
    append(".")
}

private fun t(s: S, lang: Lang) = s.of(lang)

@Composable
private fun Panel(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)) { content() }
}
