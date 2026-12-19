package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import dev.natto.core.Mode
import dev.natto.core.Pieces
import dev.natto.core.Pitch
import dev.natto.core.Scheduler
import dev.natto.core.scale

private val cardShape = RoundedCornerShape(16.dp)

@Composable
private fun Page(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) { content() }
}

@Composable
private fun Card(content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Ink.card, cardShape).border(1.dp, Ink.hairline, cardShape).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) { content() }
}

@Composable
private fun Caption(text: String) = Text(text, style = MaterialTheme.typography.labelMedium, color = Ink.muted)

// ─── Hôm nay (F-1) ─────────────────────────────────────────────────────────────

@Composable
fun TodayScreen() {
    var minutes by rememberSaveable { mutableIntStateOf(8) }
    val lang = LocalLang.current
    val piece = Pieces.ALL.first()
    Page {
        Text(t(S.SESSION_LENGTH), style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 8, 12).forEach { m ->
                FilterChip(
                    selected = minutes == m, onClick = { minutes = m },
                    label = { Text("$m ${t(S.MINUTES)}") },
                    modifier = Modifier.heightIn(min = 44.dp),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Ink.persimmonTint, selectedLabelColor = Ink.persimmonDeep),
                )
            }
        }
        Card {
            Caption(t(S.CURRENT_PIECE))
            Text("${piece.number}. ${piece.title}", style = MaterialTheme.typography.titleLarge)
            Text(if (lang == Lang.VI) piece.unlocksVi else piece.unlocksEn, style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(S.PASS_LISTEN, S.PASS_RHYTHM, S.PASS_READ, S.PASS_THEORY).forEachIndexed { i, s ->
                    val on = i == 0
                    Text(
                        t(s), style = MaterialTheme.typography.labelMedium,
                        color = if (on) Ink.persimmonDeep else Ink.inkSoft,
                        modifier = Modifier.background(if (on) Ink.persimmonTint else Ink.paperDeep, RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
        }
        Card {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(t(S.REVIEW), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Caption("≤ ${Scheduler.reviewSlots(minutes)}")
            }
            Text(t(S.NO_REVIEW_YET), style = MaterialTheme.typography.bodyMedium)
            Text(t(S.REVIEW_RULE), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        }
        Card {
            Text(t(S.EAR_ROUND), style = MaterialTheme.typography.titleMedium)
            Text(t(S.EAR_LEAD), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        }
        Button(
            onClick = { }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon),
        ) { Text("${t(S.START)} · $minutes ${t(S.MINUTES)}") }
    }
}

// ─── Bài nhạc ───────────────────────────────────────────────────────────────────

@Composable
fun PiecesScreen() {
    val lang = LocalLang.current
    Page {
        Text(t(S.PIECES_LEAD), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
        Pieces.ALL.forEach { p ->
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${p.number}", style = MaterialTheme.typography.headlineMedium, color = Ink.persimmon, modifier = Modifier.width(36.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.title, style = MaterialTheme.typography.titleLarge)
                        Caption("${if (lang == Lang.VI) p.styleVi else p.styleEn} · ${p.tonic.pitchClassName} ${p.mode.label(lang)} · ${p.time.beats}/${p.time.unit}")
                    }
                }
                Text(if (lang == Lang.VI) p.unlocksVi else p.unlocksEn, style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
            }
        }
    }
}

// ─── Bảng màu (F-6, the ladder; real data from core) ─────────────────────────────

fun Mode.label(lang: Lang): String = when (this) {
    Mode.IONIAN -> if (lang == Lang.VI) "trưởng (Ionian)" else "major (Ionian)"
    Mode.AEOLIAN -> if (lang == Lang.VI) "thứ (Aeolian)" else "minor (Aeolian)"
    else -> name.lowercase().replaceFirstChar { it.uppercase() }
}

@Composable
fun ModesScreen() {
    val lang = LocalLang.current
    val root = Pitch.parse("C4")
    Page {
        Text(t(S.MODES_LEAD), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
        Mode.entries.forEach { m ->
            val later = m == Mode.LOCRIAN
            Card {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("C ${m.label(lang)}", style = MaterialTheme.typography.titleMedium, color = if (later) Ink.muted else Ink.ink)
                        Caption(if (m.isMajor) t(S.PARENT_MAJOR) else t(S.PARENT_MINOR))
                    }
                    if (later) Caption(t(S.LATER))
                }
                // Degrees, the colour degree underlined in persimmon (the one note that makes the mode).
                Text(buildAnnotatedString {
                    m.degreeLabels.forEachIndexed { i, d ->
                        if (i > 0) append("  ")
                        if (m.colourDegree == i + 1) withStyle(SpanStyle(color = Ink.persimmon, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline)) { append(d) }
                        else append(d)
                    }
                }, style = MaterialTheme.typography.bodyLarge)
                Caption(scale(root, m).joinToString(" ") { it.pitchClassName } +
                    (m.colourDegree?.let { "   · ${t(S.COLOUR_NOTE)}: ${scale(root, m)[it - 1].pitchClassName}" } ?: ""))
            }
        }
        Spacer(Modifier.size(8.dp))
    }
}

// ─── Luyện tai ──────────────────────────────────────────────────────────────────

@Composable
fun EarScreen() {
    Page {
        Text(t(S.EAR_LEAD), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
        Card { Text(t(S.SOON), style = MaterialTheme.typography.bodyMedium, color = Ink.muted) }
    }
}
