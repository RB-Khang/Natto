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
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.natto.core.Clef
import dev.natto.core.Letter
import dev.natto.core.Phrase
import dev.natto.core.PlayNote
import dev.natto.core.Reading
import dev.natto.core.ReadingQuestion

/** Solfège names beside the letters: many Vietnamese learners first met notes as Đô–Rê–Mi. */
val SOLFEGE = mapOf(Letter.C to "Đô", Letter.D to "Rê", Letter.E to "Mi", Letter.F to "Fa", Letter.G to "Sol", Letter.A to "La", Letter.B to "Si")

/** Đọc note (F-2): one note, the landmark hint, seven answers, the note played after answering. */
@Composable
fun ReadingScreen(onBack: () -> Unit) {
    val sound = LocalSound.current
    var clefName by rememberSaveable { mutableStateOf(Clef.TREBLE.name) }
    val clef = Clef.valueOf(clefName)
    var hint by rememberSaveable { mutableStateOf(true) }
    var q by remember(clef) { mutableStateOf(Reading.next(clef)) }
    var picked by remember(q) { mutableStateOf<Letter?>(null) }
    var right by rememberSaveable { mutableIntStateOf(0) }
    var total by rememberSaveable { mutableIntStateOf(0) }
    val answered = picked?.let { q.isRight(it) }

    fun answer(l: Letter) {
        if (picked != null) return
        picked = l; total++; if (q.isRight(l)) right++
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
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(t(S.READ_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(Clef.TREBLE to S.TREBLE, Clef.BASS to S.BASS).forEach { (c, label) ->
                    FilterChip(selected = clef == c, onClick = { clefName = c.name }, label = { Text(t(label)) },
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink.persimmonTint, selectedLabelColor = Ink.persimmonDeep))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t(S.HINT), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                Switch(checked = hint, onCheckedChange = { hint = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = Ink.persimmon))
            }
            val shape = RoundedCornerShape(16.dp)
            Box(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(vertical = 12.dp),
                contentAlignment = Alignment.Center) {
                StaffView(Reading.score(q, hint, answered), description = staffDescription(q, hint, picked != null), space = 12.dp)
            }
            Text(t(S.READ_ASK), style = MaterialTheme.typography.titleMedium)
            AnswerGrid(picked, q, ::answer)
            if (picked != null) {
                val name = "${q.pitch.name} (${SOLFEGE.getValue(q.pitch.letter)})"
                Text(if (answered == true) "${t(S.READ_RIGHT)}: $name" else "${t(S.READ_WRONG)} $name, ${t(S.YOU_PICKED)} ${picked!!.name}",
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

@Composable
private fun AnswerGrid(picked: Letter?, q: ReadingQuestion, onPick: (Letter) -> Unit) {
    val rows = listOf(Letter.entries.take(4), Letter.entries.drop(4))
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { l ->
                    val state = when { picked == null -> 0; l == q.pitch.letter -> 1; l == picked -> 2; else -> 0 }
                    OutlinedButton(
                        onClick = { onPick(l) }, modifier = Modifier.weight(1f).heightIn(min = 56.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = when (state) { 1 -> Ink.done.copy(alpha = 0.12f); 2 -> Ink.persimmonTint; else -> Ink.card }),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(l.name, style = MaterialTheme.typography.titleMedium, color = Ink.ink)
                            Text(SOLFEGE.getValue(l), style = MaterialTheme.typography.labelMedium, color = Ink.muted, textAlign = TextAlign.Center)
                        }
                    }
                }
                if (row.size < 4) Box(Modifier.weight(1f))
            }
        }
    }
}
