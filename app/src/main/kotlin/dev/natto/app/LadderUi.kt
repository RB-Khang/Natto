package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.natto.core.CardState
import dev.natto.core.ColourLesson
import dev.natto.core.Mode
import dev.natto.core.ModeUses
import dev.natto.core.Pitch
import dev.natto.core.Scheduler
import dev.natto.core.scale
import java.time.LocalDate

/** The roots Modes tab and Phòng mode offer (the white keys + B♭, in a comfortable octave). */
val ROOTS = listOf("C4", "D4", "E4", "F4", "G3", "A3", "Bb3")

/** "Si♭" (VI) or "B♭" (EN): a note's name as the learner says it. */
fun noteName(p: Pitch, lang: Lang): String =
    if (lang == Lang.VI) SOLFEGE.getValue(p.letter) + Pitch.accidental(p.alter) else p.pitchClassName

/** "Đô (C)" / "C". */
fun rootLabel(p: Pitch, lang: Lang): String = if (lang == Lang.VI) "${noteName(p, lang)} (${p.pitchClassName})" else p.pitchClassName

/** Each mode's signature move, as the design writes it under the name. */
fun Mode.move(lang: Lang): String = when (this) {
    Mode.LYDIAN -> "I → II"
    Mode.IONIAN -> "I – IV – V"
    Mode.MIXOLYDIAN -> "I → ♭VII"
    Mode.DORIAN -> "i → IV"
    Mode.AEOLIAN -> "i – ♭VI – ♭VII"
    Mode.PHRYGIAN -> "i → ♭II"
    Mode.LOCRIAN -> if (lang == Lang.VI) "gặp ở m7♭5" else "heard over m7♭5"
}

/** Where a mode sits for this learner: Để sau (Locrian in v1), else the state of its colour card. */
@Composable
fun modeState(m: Mode): CardState? {
    if (ModeUses.ALL.getValue(m).laterInV1) return null
    val cards = LocalStore.current.state.value.cards
    val card = cards.firstOrNull { it.id == ColourLesson.cardId(m) } ?: return CardState.NEW
    return Scheduler.state(card, LocalDate.now().toEpochDay())
}

@Composable
fun StatePill(state: CardState?) {
    val lang = LocalLang.current
    val (bg, fg) = when (state) {
        null -> Ink.paperDeep to Ink.muted
        CardState.NEW -> Color(0xFFDCEBF6) to Color(0xFF1D4F73)
        CardState.LEARNING -> Color.Transparent to Ink.persimmonDeep
        CardState.SOLID -> Ink.done.copy(alpha = 0.14f) to Ink.done
        CardState.FADING -> Ink.highlight to Color(0xFF6B4A00)
    }
    val text = state?.let { if (lang == Lang.VI) it.vi else it.en } ?: t(S.LATER)
    Text(text, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = fg,
        modifier = Modifier.background(bg, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp))
}

/** One small degree or note box of a ladder row. */
@Composable
fun DegreeChip(text: String, fill: Color, fg: Color, underline: Boolean = false, dashed: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val shape = RoundedCornerShape(5.dp)
        Box(Modifier.widthIn(min = 20.dp).height(24.dp).background(fill, shape)
            .then(if (dashed) Modifier.border(1.dp, Ink.muted.copy(alpha = 0.6f), shape) else Modifier)
            .padding(horizontal = 3.dp), contentAlignment = Alignment.Center) {
            Text(text, style = MaterialTheme.typography.labelMedium, color = fg)
        }
        Spacer(Modifier.height(3.dp))
        Box(Modifier.width(14.dp).height(2.dp).background(if (underline) Ink.ink else Color.Transparent))
    }
}

/** Modes tab: the ladder (F-6), F-5 for a colour not met yet, Phòng mode (F-7) for the rest. */
@Composable
fun ModesScreen() {
    // "room:DORIAN:D4" or "colour:DORIAN" (saveable as one string).
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val sound = LocalSound.current
    val back = { sound.stop(); open = null }
    val parts = open?.split(":")
    when (parts?.first()) {
        "room" -> ModeRoom(Mode.valueOf(parts[1]), onBack = back, initialRoot = parts[2])
        "colour" -> ColourLessonScreen(ColourLesson(Mode.valueOf(parts[1])), onBack = back,
            onRoom = { m, root -> sound.stop(); open = "room:${m.name}:$root" })
        else -> ModeLadder(onOpen = { m, root, fresh ->
            open = if (fresh && ColourLesson.has(m)) "colour:${m.name}" else "room:${m.name}:$root"
        })
    }
}

private enum class LadderView { SAME_ROOT, FAMILY }

@Composable
private fun ModeLadder(onOpen: (Mode, String, Boolean) -> Unit) {
    val lang = LocalLang.current
    var rootName by rememberSaveable { mutableStateOf("C4") }
    var viewName by rememberSaveable { mutableStateOf(LadderView.SAME_ROOT.name) }
    val view = LadderView.valueOf(viewName)
    val root = Pitch.parse(rootName)
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            RootPicker(rootName) { rootName = it }
        }
        val rootWord = noteName(root, lang)
        Text(if (view == LadderView.SAME_ROOT) t(S.LADDER_LEAD_SAME).replace("%s", rootWord) else t(S.LADDER_LEAD_FAMILY).replace("%s", rootWord),
            style = MaterialTheme.typography.titleLarge)
        Segmented(listOf(t(S.VIEW_SAME_ROOT), t(S.VIEW_FAMILY)), view.ordinal) { viewName = LadderView.entries[it].name }
        if (view == LadderView.SAME_ROOT) {
            Legend()
            Mode.entries.forEach { m ->
                val state = modeState(m)
                LadderRow(m.plainName, m.move(lang), state, "${t(S.OPEN_ROOM)}: ${root.pitchClassName} ${m.label(lang)}",
                    onClick = { onOpen(m, rootName, state == CardState.NEW) }) {
                    val darkened = Mode.entries.getOrNull(m.ordinal - 1)?.darker?.second
                    m.degreeLabels.forEachIndexed { i, d ->
                        val altered = d.length > 1
                        val isDark = darkened == i + 1
                        DegreeChip(d, fill = when { isDark -> Ink.persimmon; altered -> Ink.hairline; else -> Ink.paperDeep },
                            fg = if (isDark) Ink.card else if (altered) Ink.ink else Ink.muted, underline = m.colourDegree == i + 1)
                    }
                }
            }
            Text(t(S.LADDER_FOOT), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        } else {
            // One parent scale, seven starting notes: Ionian on 1, Dorian on 2 … in the parent's order.
            val parent = scale(root, Mode.IONIAN)
            FAMILY_ORDER.forEachIndexed { i, m ->
                val tonic = parent[i]
                val notes = scale(tonic, m)
                val state = modeState(m)
                LadderRow("${noteName(tonic, lang)} ${m.plainName}", "${t(S.FROM_DEGREE)} ${i + 1}", state,
                    "${t(S.OPEN_ROOM)}: ${tonic.pitchClassName} ${m.label(lang)}",
                    onClick = { onOpen(m, tonic.name, state == CardState.NEW) }) {
                    notes.forEachIndexed { j, p ->
                        DegreeChip(p.pitchClassName, fill = if (j == 0) Ink.ink else Ink.paperDeep, fg = if (j == 0) Ink.card else Ink.inkSoft,
                            underline = m.colourDegree == j + 1)
                    }
                }
            }
            Text(t(S.FAMILY_FOOT), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        }
        Spacer(Modifier.size(8.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Legend() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.size(12.dp).background(Ink.persimmon, RoundedCornerShape(3.dp)))
            Text(t(S.LEGEND_DARKENED), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.width(12.dp).height(2.dp).background(Ink.ink))
            Text(t(S.LEGEND_COLOUR), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
        }
        Text(t(S.LEGEND_ORDER), style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold), color = Ink.inkSoft)
    }
}

private val FAMILY_ORDER = listOf(Mode.IONIAN, Mode.DORIAN, Mode.PHRYGIAN, Mode.LYDIAN, Mode.MIXOLYDIAN, Mode.AEOLIAN, Mode.LOCRIAN)

/** "Dorian", "Ionian": the ladder names modes as musicians do (the design's rows). */
val Mode.plainName: String get() = name.lowercase().replaceFirstChar { it.uppercase() }

/**
 * One ladder row: name + move, the seven chips, the state. On phones ≥ 380 dp wide it is one line as
 * in the design; narrower, the chips go under the name so the name never gets squeezed.
 */
@Composable
private fun LadderRow(title: String, sub: String, state: CardState?, desc: String, onClick: () -> Unit, chips: @Composable () -> Unit) {
    val shape = RoundedCornerShape(14.dp)
    BoxWithConstraints(
        Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape)
            .clickable(role = Role.Button, onClickLabel = desc, onClick = onClick)
            .semantics(mergeDescendants = true) { contentDescription = desc }
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        val name = @Composable { m: Modifier ->
            Column(m) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = if (state == null) Ink.muted else Ink.ink, maxLines = 1)
                Text(sub, style = MaterialTheme.typography.labelMedium, color = Ink.muted, maxLines = 1)
            }
        }
        if (maxWidth >= 330.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                name(Modifier.weight(1f))
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) { chips() }
                // A fixed slot keeps the chip columns aligned down the ladder whatever the state's word.
                Box(Modifier.width(80.dp), contentAlignment = Alignment.CenterEnd) { StatePill(state) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) { name(Modifier.weight(1f)); StatePill(state) }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) { chips() }
            }
        }
    }
}

/** Two-way switch drawn as the design's segmented control. */
@Composable
fun Segmented(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    val outer = RoundedCornerShape(14.dp)
    Row(Modifier.fillMaxWidth().background(Ink.paperDeep, outer).padding(4.dp)) {
        options.forEachIndexed { i, o ->
            val on = i == selected
            val inner = RoundedCornerShape(10.dp)
            Box(Modifier.weight(1f).heightIn(min = 44.dp).background(if (on) Ink.card else Color.Transparent, inner)
                .clickable(role = Role.Tab) { onSelect(i) }.semantics { this.selected = on },
                contentAlignment = Alignment.Center) {
                Text(o, style = MaterialTheme.typography.labelLarge, color = if (on) Ink.ink else Ink.inkSoft)
            }
        }
    }
}

@Composable
private fun RootPicker(rootName: String, onPick: (String) -> Unit) {
    val lang = LocalLang.current
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.heightIn(min = 44.dp)) {
            Text("${t(S.ROOT_SHORT)}: ${rootLabel(Pitch.parse(rootName), lang)}", color = Ink.ink)
            Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Ink.muted, modifier = Modifier.padding(start = 4.dp).size(18.dp).rotate(90f))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            ROOTS.forEach { r ->
                DropdownMenuItem(text = { Text(rootLabel(Pitch.parse(r), lang)) }, onClick = { onPick(r); expanded = false })
            }
        }
    }
}
