package dev.natto.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.natto.core.Answer
import dev.natto.core.Ear
import dev.natto.core.EarChapter
import dev.natto.core.EarCourse
import dev.natto.core.EarKind
import dev.natto.core.EarQuestion
import dev.natto.core.GoalProgress
import dev.natto.core.Groove
import dev.natto.core.Inst
import dev.natto.core.Layer
import dev.natto.core.Phrase
import dev.natto.core.Pitch
import dev.natto.core.Tension
import dev.natto.core.modeOn
import dev.natto.core.Texture
import dev.natto.core.VoicingStyle

fun EarChapter.title(lang: Lang): String = when (this) {
    EarChapter.EAR_SEVENTHS -> S.E_SEVENTHS
    EarChapter.EAR_NINTH -> S.E_NINTH
    EarChapter.EAR_THIRTEENTH -> S.E_THIRTEENTH
    EarChapter.EAR_SHARP_ELEVEN -> S.E_SHARP_ELEVEN
    EarChapter.EAR_ELEVEN -> S.E_ELEVEN
    EarChapter.EAR_SMOOTH_PULL -> S.E_SMOOTH_PULL
    EarChapter.EAR_NAME_DOMINANT -> S.E_NAME_DOMINANT
    EarChapter.EAR_MIX_AB -> S.E_MIX_AB
    EarChapter.EAR_MIX_PULL -> S.E_MIX_PULL
    EarChapter.EAR_MIX_NAME -> S.E_MIX_NAME
}.of(lang)

private fun EarChapter.lead(): S = when (this) {
    EarChapter.EAR_SEVENTHS -> S.E_SEVENTHS_LEAD
    EarChapter.EAR_SMOOTH_PULL -> S.E_SMOOTH_PULL_LEAD
    EarChapter.EAR_NAME_DOMINANT -> S.E_NAME_DOMINANT_LEAD
    EarChapter.EAR_MIX_AB -> S.E_MIX_AB_LEAD
    EarChapter.EAR_MIX_PULL -> S.E_MIX_PULL_LEAD
    EarChapter.EAR_MIX_NAME -> S.E_MIX_NAME_LEAD
    else -> S.E_AB_LEAD
}

/** Luyện tai: the tension chapters (piano alone, then the last three inside a band). */
@Composable
fun EarHome() {
    val done = LocalStore.current.state.value.chaptersDone
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    openId?.let { id ->
        EarChapterScreen(EarChapter.valueOf(id), onBack = { openId = null }, onNext = { openId = EarCourse.next(id) })
        return
    }
    val next = EarCourse.ORDER.firstOrNull { it !in done }
    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(t(S.EAR_HOME_LEAD), style = MaterialTheme.typography.titleLarge)
        Text(t(S.CHAPTERS_DONE).replace("%1", "${EarCourse.ORDER.count { it in done }}").replace("%2", "${EarCourse.ORDER.size}"),
            style = MaterialTheme.typography.labelLarge, color = Ink.muted)
        EarCourse.ORDER.forEachIndexed { i, id -> ChapterRow("${i + 1}", id, id in done, id == next) { openId = id } }
        Text(t(S.EAR_HOME_FOOT), style = MaterialTheme.typography.bodyMedium, color = Ink.muted)
        Spacer(Modifier.size(8.dp))
    }
}

/** How the learner reads an option ("Êm (9, 13)" for the smooth/pull pair). */
@Composable
private fun optionLabel(q: EarQuestion, i: Int): String = when (q.chapter.kind) {
    EarKind.SMOOTH_OR_PULL -> if (i == 0) t(S.SMOOTH) else t(S.PULL)
    else -> q.options[i]
}

@Composable
private fun styleName(q: EarQuestion): String = when (q.style) {
    VoicingStyle.TOP -> t(S.STYLE_TOP)
    VoicingStyle.UPPER -> t(S.STYLE_UPPER)
    VoicingStyle.INVERSION -> if (q.rotation == 0) t(S.STYLE_ROOT_POS) else t(S.STYLE_INVERSION).replace("%d", "${q.rotation}")
}

@Composable
private fun layerName(l: Layer): String = t(when (l) { Layer.BASS -> S.LAYER_BASS; Layer.DRUMS -> S.LAYER_DRUMS; Layer.PAD -> S.LAYER_PAD })

/** "Swing · hợp âm trên electric piano". */
@Composable
private fun mixName(q: EarQuestion): String = t(S.MIX_PLAYED)
    .replace("%1", t(when (q.groove!!) { Groove.SWING -> S.GROOVE_SWING; Groove.BALLAD -> S.GROOVE_BALLAD; Groove.STRAIGHT -> S.GROOVE_STRAIGHT }))
    .replace("%2", t(if (q.keysInst == Inst.RHODES) S.INST_RHODES else S.INST_PIANO))

@Composable
private fun textureName(x: Texture): String = t(when (x) { Texture.BLOCK -> S.TEX_BLOCK; Texture.ROLLED -> S.TEX_ROLLED; Texture.BROKEN -> S.TEX_BROKEN; Texture.COMP -> S.TEX_COMP })

/** "9 → 5 của I": where the dominant's top note goes. */
private fun resolution(t: Tension): String = when (t) {
    Tension.NINE -> "9 → 5"; Tension.THIRTEEN -> "13 → 3"; Tension.FLAT_NINE -> "♭9 → 5"
    Tension.SHARP_NINE -> "♯9 → 13"; Tension.FLAT_THIRTEEN -> "♭13 → 9"; else -> t.label
}

/**
 * One ear chapter: the question plays when it appears; replay it (or A / B alone); answer; then
 * see the chord on the keys (tension in persimmon), compare with and without it, where it comes
 * from (a mode) and, in a ii–V–I, where it goes. No timing: listening takes the time it takes.
 */
@Composable
fun EarChapterScreen(ch: EarChapter, onBack: () -> Unit, onNext: () -> Unit) {
    val lang = LocalLang.current
    val sound = LocalSound.current
    var answers by remember(ch) { mutableStateOf(listOf<Answer>()) }
    var round by remember(ch) { mutableStateOf(0) }
    var last by remember(ch) { mutableStateOf<EarQuestion?>(null) }
    val q = remember(ch, round) { Ear.next(ch, last).also { last = it } }
    var picked by remember(ch, round) { mutableStateOf<Int?>(null) }
    val qid = "ear-$round"
    // Band layers switched off by the learner: kept for the whole chapter (names, so it survives rotation).
    var muted by rememberSaveable(ch) { mutableStateOf(listOf<String>()) }
    val mutedChannels = Layer.entries.filter { it.name in muted }.flatMap { it.channels }.toSet()
    fun mix(p: Phrase) = p.without(mutedChannels)
    LaunchedEffect(ch, round) { sound.play(qid, mix(Ear.phrase(q))) }

    ChapterFrame(ch.name, GoalProgress.of(ch.goal, answers), S.UNIT_QUESTION, onBack, onNext) {
        Text(t(ch.lead()), style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft)
        q.groove?.let { g ->
            Text(mixName(q), style = MaterialTheme.typography.labelLarge, color = Ink.muted)
            Text(t(S.LAYERS), style = MaterialTheme.typography.labelLarge, color = Ink.muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                g.layers.forEach { l ->
                    val on = l.name !in muted
                    OutlinedButton(onClick = {
                        muted = if (on) muted + l.name else muted - l.name
                        val now = Layer.entries.filter { it.name in muted }.flatMap { it.channels }.toSet()
                        sound.play(qid, Ear.phrase(q).without(now))
                    }, modifier = Modifier.weight(1f).heightIn(min = 44.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (on) Ink.persimmonTint else Ink.card)) {
                        Text(layerName(l), style = MaterialTheme.typography.labelLarge, color = if (on) Ink.ink else Ink.muted, maxLines = 1)
                    }
                }
            }
        }
        PlayButton(qid, mix(Ear.phrase(q)), if (q.inTwoFive) t(S.HEAR_LOOP_251) else t(S.HEAR_AGAIN), Modifier.fillMaxWidth())
        if (ch.kind == EarKind.AB) Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PlayButton("ear-a-$round", mix(Ear.single(q, q.tensionFirst)), "${t(S.LISTEN)} A", Modifier.weight(1f))
            PlayButton("ear-b-$round", mix(Ear.single(q, !q.tensionFirst)), "${t(S.LISTEN)} B", Modifier.weight(1f))
        }
        Text(t(if (ch.kind == EarKind.AB) S.WHICH_HAS_IT else S.WHAT_IS_IT).replace("%s", q.tension?.label ?: ""),
            style = MaterialTheme.typography.titleMedium)
        // Options: up to 5 in one row (short labels), the two long smooth/pull ones stacked.
        val perRow = if (ch.kind == EarKind.SMOOTH_OR_PULL) 1 else q.options.size
        q.options.indices.chunked(perRow).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { i ->
                    val state = when { picked == null -> 0; i == q.answer -> 1; i == picked -> 2; else -> 0 }
                    OutlinedButton(onClick = { if (picked == null) { picked = i; answers = answers + Answer(i == q.answer, 0) } },
                        modifier = Modifier.weight(1f).heightIn(min = 52.dp), contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = when (state) { 1 -> Ink.done.copy(alpha = 0.14f); 2 -> Ink.persimmonTint; else -> Ink.card })) {
                        Text(optionLabel(q, i), style = MaterialTheme.typography.labelLarge, color = Ink.ink, maxLines = 1)
                    }
                }
            }
        }
        if (picked != null) {
            val right = picked == q.answer
            Text((if (right) t(S.READ_RIGHT) else t(S.NOT_QUITE)) + ": " + q.chordName +
                (if (ch.kind == EarKind.AB) " · " + t(S.TENSION_IN).replace("%s", if (q.tensionFirst) "A" else "B") else ""),
                style = MaterialTheme.typography.bodyLarge, color = if (right) Ink.done else Ink.persimmonDeep)
            Text(if (q.groove != null) t(S.PLAYED_AS).replace("%1", styleName(q)).replace("%2", mixName(q))
                else t(S.PLAYED_AS).replace("%1", styleName(q)).replace("%2", textureName(q.texture)),
                style = MaterialTheme.typography.labelLarge, color = Ink.muted)
            // The chord on the keys by pitch class: chord tones dotted, the tension lit.
            val keys = Ear.keys(q)
            val tensionPc = q.tension?.let { Math.floorMod(q.rootPc + it.semis, 12) }
            val dots = (60..72).filter { k -> keys.any { Math.floorMod(it, 12) == Math.floorMod(k, 12) } }.associateWith { k ->
                if (Math.floorMod(k, 12) == tensionPc) KeyDot(q.tension!!.label, KeyDot.Style.ACCENT)
                else if (Math.floorMod(k, 12) == q.rootPc) KeyDot("1", KeyDot.Style.OUTLINE) else KeyDot()
            }
            PianoKeyboard(60, onKey = sound::tap, dots = dots, marks = tensionPc?.let { pc -> (60..72).filter { Math.floorMod(it, 12) == pc }.associateWith { KeyMark.LIT } } ?: emptyMap())
            q.tension?.let { tn ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PlayButton("ear-with-$round", mix(Ear.single(q, true)), t(S.WITH_TENSION).replace("%s", tn.label), Modifier.weight(1f))
                    PlayButton("ear-without-$round", mix(Ear.single(q, false)), t(S.WITHOUT_TENSION).replace("%s", tn.label), Modifier.weight(1f))
                }
                if (q.style != VoicingStyle.TOP || q.texture != Texture.BLOCK || q.groove != null)
                    PlayButton("ear-clear-$round", Ear.single(q, true, clear = true), t(S.HEAR_CLEAR).replace("%s", tn.label), Modifier.fillMaxWidth())
                val notes = buildList {
                    tn.modeOn(q.quality)?.let { add(t(S.TENSION_FROM_MODE).replace("%1", tn.label).replace("%2", it.label(lang))) }
                    if (tn == Tension.FLAT_NINE) add(t(S.FLAT_NINE_FROM))
                    if (q.inTwoFive) add(t(S.TENSION_GOES).replace("%1", resolution(tn)).replace("%2", Pitch.sharpOrFlatName(q.keyPc)) +
                        " " + if (tn.pulls) t(S.PULL_WHY) else t(S.SMOOTH_WHY))
                }
                notes.forEach { Text(it, style = MaterialTheme.typography.bodyMedium, color = Ink.inkSoft) }
            }
            Button(onClick = { sound.stop(); round++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Ink.persimmon)) { Text(t(S.NEXT_QUESTION)) }
        }
    }
}
