package dev.natto.core

import kotlin.random.Random

/**
 * Luyện tai, tensions first (owner, 2026-12-20): a tension is heard as one colour note on top of a
 * 7th chord the ear already knows, A/B with and without it, then in a ii–V–I where the dominant's
 * tension resolves into I (that pull is how alterations are recognised). Categories before names:
 * smooth (9, 13) or pulling (♭9, ♯9, ♭13). Piano only for now; mixes with more instruments later.
 */
enum class Tension(val semis: Int, val label: String, val pulls: Boolean) {
    NINE(14, "9", false), FLAT_NINE(13, "♭9", true), SHARP_NINE(15, "♯9", true),
    ELEVEN(17, "11", false), SHARP_ELEVEN(18, "♯11", false),
    THIRTEEN(21, "13", false), FLAT_THIRTEEN(20, "♭13", true),
}

/** Where a tension comes from, said in modes (the "what modes are for" link). */
fun Tension.modeOn(q: Quality): Mode? = when {
    this == Tension.SHARP_ELEVEN && q == Quality.MAJ7 -> Mode.LYDIAN
    this == Tension.ELEVEN && q == Quality.MIN7 -> Mode.DORIAN
    this == Tension.THIRTEEN && q == Quality.DOM7 -> Mode.MIXOLYDIAN
    this == Tension.THIRTEEN && q == Quality.MIN7 -> Mode.DORIAN
    this == Tension.FLAT_NINE && q == Quality.DOM7 -> Mode.PHRYGIAN
    else -> null
}

/**
 * A piano voicing near middle C: left hand root (C2–B2) and 7th, right hand 3rd, 5th, then the
 * tension on top (the top voice is the easiest to hear; a tension replaces the note it sits on:
 * 13 drops the 5th, ♭13 the 5th, 11/♯11 keep it). Returns MIDI keys, low to high.
 */
fun voicing(rootPc: Int, q: Quality, t: Tension? = null): List<Int> {
    val bass = 36 + Math.floorMod(rootPc, 12)
    val seventh = bass + q.intervals[3]
    val third = 60 + Math.floorMod(rootPc + q.intervals[1] - 60, 12).let { if (it < 3) it + 12 else it }   // E♭4..D5
    val fifth = (third + (q.intervals[2] - q.intervals[1]))
    val upper = mutableListOf(third)
    if (t != Tension.THIRTEEN && t != Tension.FLAT_THIRTEEN) upper += fifth
    if (t != null) {
        var top = bass + t.semis
        while (top <= upper.max()) top += 12
        upper += top
    }
    return listOf(bass, seventh) + upper
}

/** The kinds of question: name what is heard, pick A or B (which one has the tension), or say smooth/pull. */
enum class EarKind { NAME, AB, SMOOTH_OR_PULL }

enum class EarChapter(val kind: EarKind, val goal: Goal) {
    EAR_SEVENTHS(EarKind.NAME, EAR_GOAL),
    EAR_NINTH(EarKind.AB, EAR_GOAL),
    EAR_THIRTEENTH(EarKind.AB, EAR_GOAL),
    EAR_SHARP_ELEVEN(EarKind.AB, EAR_GOAL),
    EAR_ELEVEN(EarKind.AB, EAR_GOAL),
    EAR_SMOOTH_PULL(EarKind.SMOOTH_OR_PULL, EAR_GOAL),
    EAR_NAME_DOMINANT(EarKind.NAME, Goal(12, accuracy = 0.75, avgMs = Int.MAX_VALUE)),
}

/** Ear chapters are not timed: listening takes the time it takes. */
private val EAR_GOAL = Goal(10, accuracy = 0.9, avgMs = Int.MAX_VALUE)

/**
 * One question. [options] are what the learner picks from, [answer] the right index. [chord] is the
 * chord in question (with [tension] when it has one), [inTwoFive] = heard as ii–V–I in [keyPc].
 * For A/B, [tensionFirst] says whether A or B carries the tension.
 */
data class EarQuestion(
    val chapter: EarChapter,
    val rootPc: Int,
    val quality: Quality,
    val tension: Tension?,
    val options: List<String>,
    val answer: Int,
    val tensionFirst: Boolean = false,
) {
    val inTwoFive: Boolean get() = chapter == EarChapter.EAR_SMOOTH_PULL || chapter == EarChapter.EAR_NAME_DOMINANT
    /** The key of the ii–V–I (the dominant is its V). */
    val keyPc: Int get() = Math.floorMod(rootPc - 7, 12)
    val chordName: String get() = Pitch.sharpOrFlatName(rootPc) + quality.symbol + (tension?.let { "(${it.label})" } ?: "")
}

object Ear {
    private val QUALITIES = listOf(Quality.MAJ7, Quality.DOM7, Quality.MIN7, Quality.HALF_DIM)
    private val DOMINANT_TENSIONS = listOf(Tension.NINE, Tension.THIRTEEN, Tension.FLAT_NINE, Tension.SHARP_NINE, Tension.FLAT_THIRTEEN)

    fun next(ch: EarChapter, previous: EarQuestion?, random: Random = Random.Default): EarQuestion {
        while (true) {
            val q = make(ch, random)
            if (previous == null || q.rootPc != previous.rootPc || q.answer != previous.answer || q.tension != previous.tension) return q
        }
    }

    private fun make(ch: EarChapter, r: Random): EarQuestion {
        val root = r.nextInt(12)
        fun ab(q: Quality, t: Tension): EarQuestion {
            val first = r.nextBoolean()
            return EarQuestion(ch, root, q, t, listOf("A", "B"), if (first) 0 else 1, tensionFirst = first)
        }
        return when (ch) {
            EarChapter.EAR_SEVENTHS -> QUALITIES[r.nextInt(4)].let { q ->
                EarQuestion(ch, root, q, null, QUALITIES.map { it.symbol }, QUALITIES.indexOf(q))
            }
            EarChapter.EAR_NINTH -> ab(listOf(Quality.MAJ7, Quality.MIN7, Quality.DOM7)[r.nextInt(3)], Tension.NINE)
            EarChapter.EAR_THIRTEENTH -> ab(Quality.DOM7, Tension.THIRTEEN)
            EarChapter.EAR_SHARP_ELEVEN -> ab(Quality.MAJ7, Tension.SHARP_ELEVEN)
            EarChapter.EAR_ELEVEN -> ab(Quality.MIN7, Tension.ELEVEN)
            EarChapter.EAR_SMOOTH_PULL -> DOMINANT_TENSIONS[r.nextInt(5)].let { t ->
                EarQuestion(ch, root, Quality.DOM7, t, listOf("smooth", "pull"), if (t.pulls) 1 else 0)
            }
            EarChapter.EAR_NAME_DOMINANT -> DOMINANT_TENSIONS[r.nextInt(5)].let { t ->
                EarQuestion(ch, root, Quality.DOM7, t, DOMINANT_TENSIONS.map { it.label }, DOMINANT_TENSIONS.indexOf(t))
            }
        }
    }

    /** A chord struck and held, then its top note alone (so the ear finds the colour). */
    fun chordPhrase(keys: List<Int>, at: Double = 0.0, beats: Double = 3.0): List<PlayNote> =
        keys.map { PlayNote(it, at, beats, if (it < 48) 78 else 84) }

    /** What the question plays. A/B: A, a gap, B. ii–V–I: one bar each, the tension resolving into I. */
    fun phrase(q: EarQuestion): Phrase = when {
        q.chapter.kind == EarKind.AB -> {
            val plain = voicing(q.rootPc, q.quality); val coloured = voicing(q.rootPc, q.quality, q.tension)
            val (a, b) = if (q.tensionFirst) coloured to plain else plain to coloured
            Phrase(chordPhrase(a, 0.0, 2.6) + chordPhrase(b, 3.5, 2.6), 84.0)
        }
        q.inTwoFive -> twoFiveOne(q)
        else -> Phrase(voicing(q.rootPc, q.quality).let { v ->
            v.mapIndexed { i, k -> PlayNote(k, i * 0.35, 3.0 - i * 0.35, 82) } + chordPhrase(v, 2.2, 2.4)
        }, 92.0)
    }

    /** Just one side of an A/B, or the chord with/without its tension, for replay and comparison. */
    fun single(q: EarQuestion, withTension: Boolean): Phrase =
        Phrase(chordPhrase(voicing(q.rootPc, q.quality, if (withTension) q.tension else null)), 84.0)

    /**
     * ii–V–I with the tension on top of V resolving down by step into I: 9 → 5, 13 → 3 (held),
     * ♭9 → 5, ♯9 → 13 (6), ♭13 → 9. ii and I are voiced close to V so only the top voice moves much.
     */
    fun twoFiveOne(q: EarQuestion): Phrase {
        val key = q.keyPc
        val ii = voicing(key + 2, Quality.MIN7)
        val v = voicing(q.rootPc, Quality.DOM7, q.tension)
        val top = v.last()
        val target = top - when (q.tension) {
            Tension.NINE -> 2; Tension.THIRTEEN -> 0; Tension.FLAT_NINE -> 1; Tension.SHARP_NINE -> 1; Tension.FLAT_THIRTEEN -> 1; else -> 0
        }
        val i = voicing(key, Quality.MAJ7).filter { it < target } + target
        return Phrase(chordPhrase(ii, 0.0, 3.6) + chordPhrase(v, 4.0, 3.6) + chordPhrase(i, 8.0, 4.0), 76.0)
    }
}

/** The ear course in order (ids shared with the "chapters done" set; must not clash with the others). */
object EarCourse {
    val ORDER: List<String> = EarChapter.entries.map { it.name }
    fun number(id: String): Int = ORDER.indexOf(id) + 1
    fun next(id: String): String? = ORDER.getOrNull(ORDER.indexOf(id) + 1)
}
