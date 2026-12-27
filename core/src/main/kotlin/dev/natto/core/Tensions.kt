package dev.natto.core

import kotlin.random.Random

/**
 * Luyện tai, tensions first (owner, 2026-12-20): a tension is heard as one colour note on top of a
 * 7th chord the ear already knows, A/B with and without it, then in a ii–V–I where the dominant's
 * tension resolves into I (that pull is how alterations are recognised). Categories before names:
 * smooth (9, 13) or pulling (♭9, ♯9, ♭13). The last three chapters ask the same inside a band
 * ([Combo]: bass, drums, pad around a piano or electric piano).
 */
enum class Tension(val semis: Int, val label: String, val pulls: Boolean) {
    NINE(14, "9", false), FLAT_NINE(13, "♭9", true), SHARP_NINE(15, "♯9", true),
    ELEVEN(17, "11", false), SHARP_ELEVEN(18, "♯11", false),
    THIRTEEN(21, "13", false), FLAT_THIRTEEN(20, "♭13", true),
}

/**
 * Where a tension comes from, said in modes (the "what modes are for" link): the mode holds the whole
 * chord too. ♭9 on a dominant has none (Phrygian has no major 3rd): the app says so in words.
 */
fun Tension.modeOn(q: Quality): Mode? = when {
    this == Tension.SHARP_ELEVEN && q == Quality.MAJ7 -> Mode.LYDIAN
    this == Tension.ELEVEN && q == Quality.MIN7 -> Mode.DORIAN
    this == Tension.THIRTEEN && q == Quality.DOM7 -> Mode.MIXOLYDIAN
    this == Tension.THIRTEEN && q == Quality.MIN7 -> Mode.DORIAN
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

/**
 * How the chord is laid out. TOP: the voicing above (tension on top, easiest). UPPER: same left
 * hand, the right-hand notes (3rd, 5th, 7th, tension) in close position from a random rotation, so
 * the tension may sit inside the chord. INVERSION: the whole 7th chord in close position with its
 * 1st/2nd/3rd inversion in the bass (no separate root): the four inversions of chapter 1.
 */
enum class VoicingStyle { TOP, UPPER, INVERSION }

/** How it is played: struck together, rolled (a quick strum), broken upwards, or comped (Charleston: on 1 and the "and" of 2). */
enum class Texture { BLOCK, ROLLED, BROKEN, COMP }

/** The chord's keys for a style; [rotation] picks the inversion / where the right hand starts. */
fun voiced(rootPc: Int, q: Quality, t: Tension?, style: VoicingStyle, rotation: Int): List<Int> = when (style) {
    VoicingStyle.TOP -> voicing(rootPc, q, t)
    VoicingStyle.INVERSION -> {
        val pcs = q.intervals.map { Math.floorMod(rootPc + it, 12) }
        val r = Math.floorMod(rotation, pcs.size)
        closeFrom(pcs.drop(r) + pcs.take(r), 48)                  // bass from C3 up
    }
    VoicingStyle.UPPER -> {
        val bass = 36 + Math.floorMod(rootPc, 12)
        val pcs = buildList {
            add(rootPc + q.intervals[1]); if (t != Tension.THIRTEEN && t != Tension.FLAT_THIRTEEN) add(rootPc + q.intervals[2])
            add(rootPc + q.intervals[3]); t?.let { add(rootPc + it.semis) }
        }.map { Math.floorMod(it, 12) }
        val r = Math.floorMod(rotation, pcs.size)
        listOf(bass) + closeFrom(pcs.drop(r) + pcs.take(r), 55)  // right hand from G3 up
    }
}

/** Stack pitch classes upwards in close position, the first at or above [from]. */
private fun closeFrom(pcs: List<Int>, from: Int): List<Int> {
    val out = mutableListOf<Int>()
    pcs.forEach { pc ->
        var k = (out.lastOrNull() ?: (from - 1)) + 1
        while (Math.floorMod(k, 12) != pc) k++
        out += k
    }
    return out
}

/** The notes of one chord played with a texture, from [at] for [beats]. */
fun textured(keys: List<Int>, texture: Texture, at: Double, beats: Double): List<PlayNote> {
    fun vel(k: Int) = if (k < 48) 78 else 84
    return when (texture) {
        Texture.BLOCK -> keys.map { PlayNote(it, at, beats, vel(it)) }
        Texture.ROLLED -> keys.mapIndexed { i, k -> PlayNote(k, at + i * 0.06, beats - i * 0.06, vel(k)) }
        Texture.BROKEN -> keys.mapIndexed { i, k -> PlayNote(k, at + i * 0.3, (beats - i * 0.3).coerceAtLeast(0.6), vel(k)) }
        Texture.COMP -> {
            val bass = keys.filter { it < 48 }; val hands = keys.filter { it >= 48 }.ifEmpty { keys }
            bass.map { PlayNote(it, at, beats, 76) } + hands.map { PlayNote(it, at, 1.1, 82) } +
                hands.map { PlayNote(it, at + 1.5, (beats - 1.5).coerceAtLeast(0.5), 78) }
        }
    }
}

/** The kinds of question: name what is heard, pick A or B (which one has the tension), or say smooth/pull. */
enum class EarKind { NAME, AB, SMOOTH_OR_PULL }

/** [mix] = heard inside the band (a [Groove]), not on a piano alone. */
enum class EarChapter(val kind: EarKind, val goal: Goal, val mix: Boolean = false) {
    EAR_SEVENTHS(EarKind.NAME, EAR_GOAL),
    EAR_NINTH(EarKind.AB, EAR_GOAL),
    EAR_THIRTEENTH(EarKind.AB, EAR_GOAL),
    EAR_SHARP_ELEVEN(EarKind.AB, EAR_GOAL),
    EAR_ELEVEN(EarKind.AB, EAR_GOAL),
    EAR_SMOOTH_PULL(EarKind.SMOOTH_OR_PULL, EAR_GOAL),
    EAR_NAME_DOMINANT(EarKind.NAME, Goal(12, accuracy = 0.75, avgMs = Int.MAX_VALUE)),
    EAR_MIX_AB(EarKind.AB, EAR_GOAL, mix = true),
    EAR_MIX_PULL(EarKind.SMOOTH_OR_PULL, EAR_GOAL, mix = true),
    EAR_MIX_NAME(EarKind.NAME, Goal(12, accuracy = 0.75, avgMs = Int.MAX_VALUE), mix = true),
}

/** Ear chapters are not timed: listening takes the time it takes. */
private val EAR_GOAL = Goal(10, accuracy = 0.9, avgMs = Int.MAX_VALUE)

/**
 * One question. [options] are what the learner picks from, [answer] the right index. [chord] is the
 * chord in question (with [tension] when it has one), [inTwoFive] = heard as ii–V–I in [keyPc].
 * For A/B, [tensionFirst] says whether A or B carries the tension. In a mix chapter [groove] is the
 * band's style and [keysInst] the instrument playing the chord (piano or electric piano).
 */
data class EarQuestion(
    val chapter: EarChapter,
    val rootPc: Int,
    val quality: Quality,
    val tension: Tension?,
    val options: List<String>,
    val answer: Int,
    val tensionFirst: Boolean = false,
    val style: VoicingStyle = VoicingStyle.TOP,
    val rotation: Int = 0,
    val texture: Texture = Texture.BLOCK,
    val groove: Groove? = null,
    val keysInst: Inst = Inst.PIANO,
) {
    val inTwoFive: Boolean get() = chapter.kind != EarKind.AB && chapter != EarChapter.EAR_SEVENTHS
    /** The key of the ii–V–I (the dominant is its V). */
    val keyPc: Int get() = Math.floorMod(rootPc - 7, 12)
    val chordName: String get() = Pitch.sharpOrFlatName(rootPc) + quality.symbol + (tension?.let { "(${it.label})" } ?: "")
}

object Ear {
    private val QUALITIES = listOf(Quality.MAJ7, Quality.DOM7, Quality.MIN7, Quality.HALF_DIM)
    /** The A/B pairs of chapters 2–5, mixed, for the band. */
    private val MIX_AB = listOf(Quality.MAJ7 to Tension.NINE, Quality.MIN7 to Tension.NINE, Quality.DOM7 to Tension.NINE,
        Quality.DOM7 to Tension.THIRTEEN, Quality.MAJ7 to Tension.SHARP_ELEVEN, Quality.MIN7 to Tension.ELEVEN)
    private val DOMINANT_TENSIONS = listOf(Tension.NINE, Tension.THIRTEEN, Tension.FLAT_NINE, Tension.SHARP_NINE, Tension.FLAT_THIRTEEN)

    fun next(ch: EarChapter, previous: EarQuestion?, random: Random = Random.Default): EarQuestion {
        while (true) {
            val q = make(ch, random)
            if (previous == null || q.rootPc != previous.rootPc || q.answer != previous.answer || q.tension != previous.tension) return q
        }
    }

    /** Each chapter's playing: chapter 1 hears all four inversions; A/B mixes tension-on-top with inner positions; ii–V–I keeps the tension on top (it has to resolve) and varies only the touch. */
    private fun dress(q: EarQuestion, r: Random): EarQuestion = if (q.chapter.mix) {
        // In the band the groove decides the touch; the A/B chord may still have the tension inside.
        val g = Groove.entries[r.nextInt(Groove.entries.size)]
        q.copy(groove = g, texture = g.texture, keysInst = if (r.nextBoolean()) Inst.PIANO else Inst.RHODES,
            style = if (q.chapter.kind == EarKind.AB && r.nextBoolean()) VoicingStyle.UPPER else VoicingStyle.TOP, rotation = r.nextInt(4))
    } else when (q.chapter.kind) {
        EarKind.NAME -> if (q.chapter == EarChapter.EAR_SEVENTHS)
            q.copy(style = VoicingStyle.INVERSION, rotation = r.nextInt(4), texture = listOf(Texture.BLOCK, Texture.ROLLED, Texture.BROKEN)[r.nextInt(3)])
            else q.copy(texture = listOf(Texture.BLOCK, Texture.ROLLED, Texture.COMP)[r.nextInt(3)])
        EarKind.AB -> q.copy(style = if (r.nextBoolean()) VoicingStyle.TOP else VoicingStyle.UPPER, rotation = r.nextInt(4), texture = Texture.entries[r.nextInt(4)])
        EarKind.SMOOTH_OR_PULL -> q.copy(texture = listOf(Texture.BLOCK, Texture.ROLLED, Texture.COMP)[r.nextInt(3)])
    }

    private fun make(ch: EarChapter, r: Random): EarQuestion = dress(makeBare(ch, r), r)

    private fun makeBare(ch: EarChapter, r: Random): EarQuestion {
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
            EarChapter.EAR_MIX_AB -> MIX_AB[r.nextInt(MIX_AB.size)].let { (q, t) -> ab(q, t) }
            EarChapter.EAR_SMOOTH_PULL, EarChapter.EAR_MIX_PULL -> DOMINANT_TENSIONS[r.nextInt(5)].let { t ->
                EarQuestion(ch, root, Quality.DOM7, t, listOf("smooth", "pull"), if (t.pulls) 1 else 0)
            }
            EarChapter.EAR_NAME_DOMINANT, EarChapter.EAR_MIX_NAME -> DOMINANT_TENSIONS[r.nextInt(5)].let { t ->
                EarQuestion(ch, root, Quality.DOM7, t, DOMINANT_TENSIONS.map { it.label }, DOMINANT_TENSIONS.indexOf(t))
            }
        }
    }

    /** A chord struck and held. */
    fun chordPhrase(keys: List<Int>, at: Double = 0.0, beats: Double = 3.0): List<PlayNote> = textured(keys, Texture.BLOCK, at, beats)

    /** The question's chord as played in it (with or without its tension). */
    fun keys(q: EarQuestion, withTension: Boolean = true): List<Int> =
        voiced(q.rootPc, q.quality, if (withTension) q.tension else null, q.style, q.rotation)

    /** What the question plays. A/B: A, a gap, B (same voicing and touch, only the tension differs). ii–V–I: one bar each. */
    fun phrase(q: EarQuestion): Phrase = when {
        q.groove != null -> mixPhrase(q, q.groove)
        q.chapter.kind == EarKind.AB -> {
            val plain = keys(q, false); val coloured = keys(q, true)
            val (a, b) = if (q.tensionFirst) coloured to plain else plain to coloured
            Phrase(textured(a, q.texture, 0.0, 3.0) + textured(b, q.texture, 4.0, 3.0), 84.0)
        }
        q.inTwoFive -> twoFiveOne(q)
        else -> Phrase(textured(keys(q), q.texture, 0.0, 3.2), 84.0)
    }

    /** One side for replay and comparison, as played in the question; [clear] = block with the tension on top (the easy way to hear it). */
    fun single(q: EarQuestion, withTension: Boolean, clear: Boolean = false): Phrase =
        if (q.groove != null && !clear) mixSide(q, q.groove, withTension) else Phrase(
        if (clear) textured(voicing(q.rootPc, q.quality, if (withTension) q.tension else null), Texture.BLOCK, 0.0, 3.0)
        else textured(keys(q, withTension), q.texture, 0.0, 3.0), 84.0)

    /**
     * ii–V–I with the tension on top of V resolving down by step into I: 9 → 5, 13 → 3 (held),
     * ♭9 → 5, ♯9 → 13 (6), ♭13 → 9. ii and I are voiced close to V so only the top voice moves much.
     */
    fun twoFiveOne(q: EarQuestion): Phrase {
        val (ii, v, i) = twoFiveOneKeys(q)
        return Phrase(textured(ii, q.texture, 0.0, 3.6) + textured(v, q.texture, 4.0, 3.6) + textured(i, q.texture, 8.0, 4.0), 76.0)
    }

    /** The three voicings of [twoFiveOne]: ii, V (with the tension on top), I (with the landing note on top). */
    fun twoFiveOneKeys(q: EarQuestion): List<List<Int>> {
        val key = q.keyPc
        val ii = voicing(key + 2, Quality.MIN7)
        val v = voicing(q.rootPc, Quality.DOM7, q.tension)
        val top = v.last()
        val target = top - when (q.tension) {
            Tension.NINE -> 2; Tension.THIRTEEN -> 0; Tension.FLAT_NINE -> 1; Tension.SHARP_NINE -> 1; Tension.FLAT_THIRTEEN -> 1; else -> 0
        }
        val i = voicing(key, Quality.MAJ7).filter { it < target } + target
        return listOf(ii, v, i)
    }

    /** Bars per A or B side in the band: one in the slow ballad, two otherwise (about the same time). */
    private fun sideBars(g: Groove) = if (g == Groove.BALLAD) 1 else 2

    /** In the band the bass has the root, so the chord instrument leaves it out (rootless, as players do). */
    private fun rootless(keys: List<Int>): List<Int> = if (keys.size >= 3 && keys[0] < 48) keys.drop(1) else keys

    /** The band's question: A then B over the same chord, or ii–V–I with I held for two bars. */
    private fun mixPhrase(q: EarQuestion, g: Groove): Phrase {
        if (q.chapter.kind == EarKind.AB) {
            val n = sideBars(g)
            val plain = rootless(keys(q, false)); val coloured = rootless(keys(q, true))
            val (a, b) = if (q.tensionFirst) coloured to plain else plain to coloured
            return Phrase(Combo.backing(listOf(BandChord(q.rootPc, q.quality, 2 * n)), g, Random(q.rootPc)) +
                Combo.keysPart(a, g, q.keysInst, 0.0, n) + Combo.keysPart(b, g, q.keysInst, n * 4.0, n), g.bpm)
        }
        val (ii, v, i) = twoFiveOneKeys(q).map(::rootless)
        val chords = listOf(BandChord(q.keyPc + 2, Quality.MIN7), BandChord(q.rootPc, Quality.DOM7), BandChord(q.keyPc, Quality.MAJ7, 2))
        return Phrase(Combo.backing(chords, g, Random(q.rootPc)) + Combo.keysPart(ii, g, q.keysInst, 0.0, 1) +
            Combo.keysPart(v, g, q.keysInst, 4.0, 1) + Combo.keysPart(i, g, q.keysInst, 8.0, 2), g.bpm)
    }

    /** One side (with or without the tension) in the band: the question's chord over its groove. */
    private fun mixSide(q: EarQuestion, g: Groove, withTension: Boolean): Phrase {
        val n = sideBars(g)
        return Phrase(Combo.backing(listOf(BandChord(q.rootPc, q.quality, n)), g, Random(q.rootPc)) +
            Combo.keysPart(rootless(keys(q, withTension)), g, q.keysInst, 0.0, n), g.bpm)
    }
}

/** The ear course in order (ids shared with the "chapters done" set; must not clash with the others). */
object EarCourse {
    val ORDER: List<String> = EarChapter.entries.map { it.name }
    fun number(id: String): Int = ORDER.indexOf(id) + 1
    fun next(id: String): String? = ORDER.getOrNull(ORDER.indexOf(id) + 1)
}
