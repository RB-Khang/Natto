package dev.natto.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.natto.core.Mode

/** "Dorian"; the two parents keep their everyday names beside the mode name. */
fun Mode.label(lang: Lang): String = when (this) {
    Mode.IONIAN -> if (lang == Lang.VI) "trưởng (Ionian)" else "major (Ionian)"
    Mode.AEOLIAN -> if (lang == Lang.VI) "thứ (Aeolian)" else "minor (Aeolian)"
    else -> name.lowercase().replaceFirstChar { it.uppercase() }
}

/** Luyện tai (xướng âm): next step of the plan; a placeholder until then. */
@Composable
fun EarScreen() {
    val shape = RoundedCornerShape(16.dp)
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(t(S.EAR_LEAD), style = MaterialTheme.typography.bodyLarge, color = Ink.inkSoft)
        Column(Modifier.fillMaxWidth().background(Ink.card, shape).border(1.dp, Ink.hairline, shape).padding(16.dp)) {
            Text(t(S.SOON), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        }
    }
}
