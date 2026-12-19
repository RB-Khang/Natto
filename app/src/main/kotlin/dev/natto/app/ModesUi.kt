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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import dev.natto.app.audio.SilentSound
import dev.natto.app.audio.Sound
import dev.natto.core.Clef
import dev.natto.core.Duration
import dev.natto.core.KeySignature
import dev.natto.core.Mode
import dev.natto.core.Score
import dev.natto.core.StaffNote
import dev.natto.core.ModeChord
import dev.natto.core.ModeUses
import dev.natto.core.Phrase
import dev.natto.core.Pitch
import dev.natto.core.Sounds
import dev.natto.core.characteristicPairs
import dev.natto.core.modeChords
import dev.natto.core.scale

val LocalSound = staticCompositionLocalOf<Sound> { SilentSound() }

private val shape = RoundedCornerShape(16.dp)

@Composable
private fun Panel(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
}

/** A play/stop toggle: shows Stop while its own phrase plays. */
@Composable
fun PlayButton(id: String, phrase: Phrase, label: String, modifier: Modifier = Modifier) {
    val sound = LocalSound.current
    val now by sound.nowPlaying.collectAsState()
    val on = now == id
    OutlinedButton(onClick = { sound.toggle(id, phrase) }, modifier = modifier.heightIn(min = 44.dp)) {
        Icon(painterResource(if (on) R.drawable.ic_stop else R.drawable.ic_play), contentDescription = null,
            tint = Ink.persimmon, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(if (on) t(S.STOP) else label, color = Ink.persimmonDeep)
    }
}

private fun degreesText(m: Mode) = buildAnnotatedString {
    m.degreeLabels.forEachIndexed { i, d ->
        if (i > 0) append("  ")
        if (m.colourDegree == i + 1) withStyle(SpanStyle(color = Ink.persimmon, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) { append(d) }
        else append(d)
    }
}

/** Bảng màu: the ladder (F-6), each mode with Listen, and a way into its room (F-7). */
@Composable
fun ModesScreen() {
    var open by rememberSaveable { mutableStateOf<String?>(null) }
    val mode = open?.let { Mode.valueOf(it) }
    if (mode != null) ModeRoom(mode, onBack = { open = null }) else ModeLadder(onOpen = { open = it.name })
}

@Composable
private fun ModeLadder(onOpen: (Mode) -> Unit) {
    val lang = LocalLang.current
    val root = Pitch.parse("C4")
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(t(S.MODES_LEAD), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
        Mode.entries.forEach { m ->
            val later = ModeUses.ALL.getValue(m).laterInV1
            val openDesc = "${t(S.OPEN_ROOM)}: C ${m.label(lang)}"
            Panel {
                Row(
                    Modifier.fillMaxWidth().clickable(role = Role.Button, onClickLabel = openDesc) { onOpen(m) }
                        .semantics { contentDescription = openDesc },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("C ${m.label(lang)}", style = MaterialTheme.typography.titleMedium, color = if (later) Ink.muted else Ink.ink)
                        Text(if (m.isMajor) t(S.PARENT_MAJOR) else t(S.PARENT_MINOR), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                    }
                    if (later) Text(t(S.LATER), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                    Icon(painterResource(R.drawable.ic_chevron), contentDescription = null, tint = Ink.muted)
                }
                Text(degreesText(m), style = MaterialTheme.typography.bodyLarge)
                Text(scale(root, m).joinToString(" ") { it.pitchClassName } +
                    (m.colourDegree?.let { "   · ${t(S.COLOUR_NOTE)}: ${scale(root, m)[it - 1].pitchClassName}" } ?: ""),
                    style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                PlayButton("ladder-${m.name}", Sounds.scaleOverDrone(root, m), t(S.LISTEN))
            }
        }
        Spacer(Modifier.size(8.dp))
    }
}

private val ROOTS = listOf("C4", "D4", "E4", "F4", "G3", "A3", "Bb3")

/** Phòng mode (F-7): hear it, its colour note, the chords it makes, its signature chord, where it is used. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModeRoom(mode: Mode, onBack: () -> Unit) {
    val lang = LocalLang.current
    var rootName by rememberSaveable(mode) { mutableStateOf(if (mode == Mode.DORIAN) "D4" else "C4") }
    val root = Pitch.parse(rootName)
    val use = ModeUses.ALL.getValue(mode)
    val sc = scale(root, mode)
    val colour = mode.colourDegree?.let { sc[it - 1] }
    val chords = modeChords(root, mode)
    // The signature chord(s): those in the mode's main vamp (Dorian i7 – IV7 → IV7 vs iv7), not every
    // chord that happens to hold the colour note.
    val mainVamp = use.vamps.first().toSet()
    val pairs = characteristicPairs(root, mode).let { all -> all.filter { it.first.degree in mainVamp }.ifEmpty { all } }
    val title = "${root.pitchClassName} ${mode.label(lang)}"

    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(painterResource(R.drawable.ic_back), contentDescription = t(S.BACK), tint = Ink.ink) }
            Column {
                Text(t(S.ROOM_TITLE), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                Text(title, style = MaterialTheme.typography.titleLarge)
            }
        }
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Root
            Text(t(S.ROOT), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ROOTS.forEach { r ->
                    val pc = Pitch.parse(r).pitchClassName
                    FilterChip(selected = rootName == r, onClick = { rootName = r }, label = { Text(pc) },
                        modifier = Modifier.heightIn(min = 44.dp),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink.persimmonTint, selectedLabelColor = Ink.persimmonDeep))
                }
            }

            // Hear it
            Panel {
                Text(degreesText(mode), style = MaterialTheme.typography.titleMedium)
                Text(sc.joinToString(" ") { it.pitchClassName }, style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
                PlayButton("room-scale-$title", Sounds.scaleOverDrone(root, mode), t(S.HEAR_OVER_DRONE))
                val ref = mode.referenceMode
                val cd = mode.colourDegree
                if (ref != null && colour != null && cd != null) {
                    val refNote = scale(root, ref)[cd - 1]
                    Text("${t(S.COLOUR_IS)}: ${colour.pitchClassName} (${mode.degreeLabels[cd - 1]})  ·  ${ref.label(lang)}: ${refNote.pitchClassName}",
                        style = MaterialTheme.typography.bodyMedium)
                    PlayButton("room-colour-$title", Sounds.colourCompare(root, mode), "${t(S.HEAR_COLOUR)} ${ref.label(lang)}")
                } else {
                    Text(t(S.PARENT_ITSELF), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
                }
            }

            // On the staff: the scale with its key signature, the colour note in persimmon, degrees under it.
            Panel {
                Text(t(S.ON_STAFF), style = MaterialTheme.typography.titleMedium)
                val staffScore = Score(Clef.TREBLE, KeySignature.of(root, mode) ?: KeySignature(0), null,
                    (sc + Pitch(sc[0].letter, sc[0].alter, sc[0].octave + 1)).mapIndexed { i, p ->
                        val deg = i % 7
                        StaffNote.note(p, Duration.QUARTER,
                            if (mode.colourDegree == deg + 1) StaffNote.Mark.COLOUR else StaffNote.Mark.NONE,
                            if (i < 7) mode.degreeLabels[deg] else "8")
                    })
                Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                    StaffView(staffScore, description = "${t(S.STAFF_NOTE)}: $title, " + sc.joinToString(" ") { it.pitchClassName })
                }
            }

            // The 7 chords
            Panel {
                Text(t(S.CHORDS_TITLE), style = MaterialTheme.typography.titleMedium)
                Text(t(S.CHORDS_LEAD), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    chords.forEach { c -> ChordTile(c, colourLetter = colour?.letter?.let { l -> c.contains(l) } == true, id = "room-chord-$title-${c.degree}") }
                }
            }

            // Signature chord vs twin
            if (pairs.isNotEmpty()) {
                Panel {
                    Text(t(S.SIGNATURE_TITLE), style = MaterialTheme.typography.titleMedium)
                    Text(t(S.SIGNATURE_LEAD), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                    pairs.forEach { (mine, twin) ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            ChordTile(mine, colourLetter = true, id = "room-sig-$title-${mine.degree}")
                            Text("↔", style = MaterialTheme.typography.titleMedium, color = Ink.muted)
                            ChordTile(twin, colourLetter = false, id = "room-twin-$title-${twin.degree}", caption = mode.referenceMode!!.name.lowercase().replaceFirstChar { it.uppercase() })
                        }
                    }
                }
            }

            // Where it's used + vamps
            Panel {
                Text(t(S.USES_TITLE), style = MaterialTheme.typography.titleMedium)
                Text(if (lang == Lang.VI) use.styleVi else use.styleEn, style = MaterialTheme.typography.bodyLarge)
                Text("${t(S.HOW_TO_PLAY)}: ${if (lang == Lang.VI) use.tipVi else use.tipEn}", style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
                if (use.laterInV1) Text(t(S.LOCRIAN_LATER), style = MaterialTheme.typography.labelMedium, color = Ink.muted)
                Text(t(S.VAMPS_TITLE), style = MaterialTheme.typography.labelLarge, color = Ink.muted)
                use.vamps.forEachIndexed { i, v ->
                    val label = v.joinToString(" – ") { chords[it - 1].roman } + "   (" + v.joinToString(" – ") { chords[it - 1].name } + ")"
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        PlayButton("room-vamp-$title-$i", Sounds.vamp(root, mode, v), t(S.LISTEN))
                    }
                }
            }
            Spacer(Modifier.size(8.dp))
        }
    }
}

/** One chord: Roman numeral + name, tap to hear; an orange dot when it holds the colour note. */
@Composable
private fun ChordTile(c: ModeChord, colourLetter: Boolean, id: String, caption: String? = null) {
    val sound = LocalSound.current
    val now by sound.nowPlaying.collectAsState()
    val on = now == id
    val tileShape = RoundedCornerShape(10.dp)
    val desc = c.roman + " " + c.name + (caption?.let { " · $it" } ?: "")
    Box(
        Modifier.width(88.dp).heightIn(min = 56.dp)
            .background(if (on) Ink.persimmonTint else Ink.paperDeep, tileShape)
            .border(1.dp, if (on) Ink.persimmon else Ink.hairline, tileShape)
            .clickable(role = Role.Button) { sound.toggle(id, Sounds.chord(c)) }
            .semantics { contentDescription = desc }
            .padding(start = 8.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Column {
            Text(c.roman, style = MaterialTheme.typography.labelLarge, color = Ink.ink)
            Text(c.name, style = MaterialTheme.typography.labelMedium, color = Ink.muted)
            if (caption != null) Text(caption, style = MaterialTheme.typography.labelMedium, color = Ink.muted)
        }
        if (colourLetter) Box(Modifier.align(Alignment.TopEnd).offset(x = 8.dp).size(8.dp).background(Ink.persimmon, CircleShape))
    }
}
