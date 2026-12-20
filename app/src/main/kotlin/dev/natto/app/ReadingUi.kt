package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.natto.core.Clef
import dev.natto.core.Letter
import dev.natto.core.Phrase
import dev.natto.core.Pitch
import dev.natto.core.Scheduler
import dev.natto.core.Skill
import java.time.LocalDate
import dev.natto.core.PlayNote
import dev.natto.core.Reading
import dev.natto.core.ReadingQuestion

/** Solfège names beside the letters: many Vietnamese learners first met notes as Đô–Rê–Mi. */
val SOLFEGE = mapOf(Letter.C to "Đô", Letter.D to "Rê", Letter.E to "Mi", Letter.F to "Fa", Letter.G to "Sol", Letter.A to "La", Letter.B to "Si")

/**
 * Đọc note (F-2): one note, the landmark hint, the on-screen keyboard to answer, the note played
 * (at its real height) after answering. Each answer is a scheduler card ("note-TREBLE-E4"): right
 * within the skill's target time counts as fast. After answering, the keys just play.
 */
@Composable
fun ReadingScreen(onBack: () -> Unit) {
    val sound = LocalSound.current
    val store = LocalStore.current
    val saved by store.state
    val clef = saved.clef
    val hint = saved.readingHint
    var q by remember(clef) { mutableStateOf(Reading.next(clef)) }
    var picked by remember(q) { mutableStateOf<Int?>(null) }
    val shownAt = remember(q) { System.currentTimeMillis() }
    var right by rememberSaveable { mutableIntStateOf(0) }
    var total by rememberSaveable { mutableIntStateOf(0) }
    val answered = picked?.let { q.isRightKey(it) }

    fun key(midi: Int) {
        if (picked != null) { sound.play("key", Phrase(listOf(PlayNote(midi, 0.0, 1.5, 92)))); return }
        val ok = q.isRightKey(midi)
        picked = midi; total++; if (ok) right++
        val fast = Scheduler.isFast(Skill.NOTE, (System.currentTimeMillis() - shownAt).toInt())
        val today = LocalDate.now().toEpochDay()
        store.update { it.copy(cards = Scheduler.record(it.cards, q.cardId, Skill.NOTE, ok, fast, today)) }
        sound.play("read", Phrase(listOf(PlayNote(q.pitch.midi, 0.0, 1.5, 92))))
    }
    fun next() { q = Reading.next(clef, q.pitch); sound.stop() }

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), contentDescription = t(S.BACK), tint = Ink.ink) }
            Text(t(S.READ_TITLE), style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            Text("$right/$total ${t(S.SCORE_SO_FAR)}", style = MaterialTheme.typography.labelMedium, color = Ink.muted, modifier = Modifier.padding(end = 12.dp))
        }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(t(S.READ_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(Clef.TREBLE to S.TREBLE, Clef.BASS to S.BASS).forEach { (c, label) ->
                    FilterChip(selected = clef == c, onClick = { store.update { it.copy(readingClef = c.name) } }, label = { Text(t(label)) },
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink.persimmonTint, selectedLabelColor = Ink.persimmonDeep))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t(S.HINT), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(checked = hint, onCheckedChange = { on -> store.update { it.copy(readingHint = on) } },
                    colors = SwitchDefaults.colors(checkedTrackColor = Ink.persimmon))
            }
            val shape = RoundedCornerShape(16.dp)
            Box(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp),
                contentAlignment = Alignment.Center) {
                StaffView(Reading.score(q, hint, answered), description = staffDescription(q, hint, picked != null), space = 12.dp)
            }
            Text(t(if (picked == null) S.READ_ASK else S.READ_KEYS_PLAY), style = MaterialTheme.typography.titleMedium)
            val low = Reading.keyboardLow(clef)
            val marks = picked?.let { p ->
                buildMap {
                    if (!q.isRightKey(p)) put(p, KeyMark.WRONG)
                    (low..low + 12).filter { q.isRightKey(it) }.forEach { put(it, KeyMark.RIGHT) }
                }
            } ?: emptyMap()
            PianoKeyboard(low, onKey = ::key, marks = marks)
            if (picked != null) {
                val name = "${q.pitch.name} (${SOLFEGE.getValue(q.pitch.letter)})"
                Text(if (answered == true) "${t(S.READ_RIGHT)}: $name" else "${t(S.READ_WRONG)} $name, ${t(S.YOU_PICKED)} ${Pitch.sharpOf(picked!!).pitchClassName}",
                    style = MaterialTheme.typography.bodyLarge, color = if (answered == true) Ink.done else Ink.persimmonDeep)
                Button(onClick = ::next, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_NOTE)) }
            }
        }
    }
}

@Composable
private fun staffDescription(q: ReadingQuestion, hint: Boolean, revealed: Boolean): String {
    val clef = if (q.clef == Clef.TREBLE) t(S.TREBLE) else t(S.BASS)
    val h = if (hint && q.steps != 0) ", ${t(S.HINT)}: ${q.landmark.pitchClassName} ${q.stepsLabel}" else ""
    return "${t(S.STAFF_NOTE)}, $clef$h" + if (revealed) ", ${q.pitch.name}" else ""
}
