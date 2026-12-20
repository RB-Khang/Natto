package dev.natto.core

import kotlinx.serialization.Serializable

/** The skills a card can drill. Each has its own target answer time (fast vs slow). */
enum class Skill(val targetMs: Int) {
    NOTE(2500), RHYTHM(0), ARPEGGIO(6000), MODE_COLOUR(5000), PROGRESSION(8000), CHORD_QUALITY(4000), BASS_NOTE(4000)
}

/**
 * One drillable item: a note on the staff, a rhythm bar, an arpeggio, a mode's colour, a progression.
 * Days are epoch days (the app passes LocalDate.toEpochDay()). `variant` moves the item to another
 * key or register after a wrong answer, so the learner can't remember the answer instead of reading it.
 */
@Serializable
data class Card(
    val id: String,
    val skill: Skill,
    val intervalDays: Double = 0.0,
    val dueDay: Long = 0,
    val reviews: Int = 0,
    val lapses: Int = 0,
    val variant: Int = 0,
)

/** What the map shows for a card (B's states): Mới / Đang học / Vững / Sắp quên. */
enum class CardState(val vi: String, val en: String) {
    NEW("Mới", "New"), LEARNING("Đang học", "Learning"), SOLID("Vững", "Solid"), FADING("Sắp quên", "About to forget")
}

/**
 * Natto's review rule (no self-rating, no streaks or points):
 * - correct and fast (under the skill's target time; rhythm counts as fast when it was on time)
 *   multiplies the interval by 2.5; correct but slow by 1.2; a first correct answer starts at 1 day;
 * - wrong resets it to tomorrow and moves the item to another key or register (`variant`);
 * - SOLID at an interval of 14 days or more; FADING when overdue by more than half its interval;
 *   FADING cards are picked first for "Ôn lại".
 */
object Scheduler {
    const val FAST = 2.5
    const val SLOW = 1.2
    const val SOLID_DAYS = 14.0
    const val MAX_DAYS = 180.0

    fun review(card: Card, correct: Boolean, fast: Boolean, today: Long): Card {
        if (!correct) return card.copy(intervalDays = 1.0, dueDay = today + 1, reviews = card.reviews + 1,
            lapses = card.lapses + 1, variant = card.variant + 1)
        val next = if (card.intervalDays <= 0.0) 1.0
            else (card.intervalDays * (if (fast) FAST else SLOW)).coerceAtMost(MAX_DAYS)
        return card.copy(intervalDays = next, dueDay = today + Math.round(next).coerceAtLeast(1), reviews = card.reviews + 1)
    }

    /**
     * Records one answer in a card list: the card with [id] is reviewed (created first if it is new),
     * the others are kept in order. This is what the drills call; the app saves the list.
     */
    fun record(cards: List<Card>, id: String, skill: Skill, correct: Boolean, fast: Boolean, today: Long): List<Card> {
        val old = cards.firstOrNull { it.id == id }
        val next = review(old ?: Card(id, skill), correct, fast, today)
        return if (old == null) cards + next else cards.map { if (it.id == id) next else it }
    }

    /** `fast` from a measured answer time against the skill's target. */
    fun isFast(skill: Skill, answerMs: Int): Boolean = skill.targetMs <= 0 || answerMs <= skill.targetMs

    fun state(card: Card, today: Long): CardState {
        if (card.reviews == 0) return CardState.NEW
        val overdue = today - card.dueDay
        return when {
            overdue > card.intervalDays / 2 -> CardState.FADING
            card.intervalDays >= SOLID_DAYS -> CardState.SOLID
            else -> CardState.LEARNING
        }
    }

    /**
     * The cards for today's "Ôn lại": due cards only, FADING first, then the most overdue
     * (relative to its interval), at most [limit]. New cards are not reviews: the lesson adds them.
     */
    fun pick(cards: List<Card>, today: Long, limit: Int): List<Card> = cards
        .filter { it.reviews > 0 && it.dueDay <= today }
        .sortedWith(compareByDescending<Card> { state(it, today) == CardState.FADING }
            .thenByDescending { (today - it.dueDay) / it.intervalDays.coerceAtLeast(1.0) })
        .take(limit)

    /** How many review cards fit a session of 5 / 8 / 12 minutes (the rest goes to the piece and the ear round). */
    fun reviewSlots(minutes: Int): Int = when { minutes <= 5 -> 4; minutes <= 8 -> 6; else -> 10 }
}
