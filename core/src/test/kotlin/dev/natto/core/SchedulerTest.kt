package dev.natto.core

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class SchedulerTest {
    private val today = 20_000L
    private val new = Card("note:A4", Skill.NOTE)

    @Test fun `first correct answer starts at one day, then fast grows faster than slow`() {
        val c1 = Scheduler.review(new, correct = true, fast = true, today = today)
        assertEquals(1.0, c1.intervalDays); assertEquals(today + 1, c1.dueDay)
        val fast = Scheduler.review(c1, true, fast = true, today = today + 1)
        val slow = Scheduler.review(c1, true, fast = false, today = today + 1)
        assertEquals(2.5, fast.intervalDays, 1e-9); assertEquals(1.2, slow.intervalDays, 1e-9)
        assertEquals(today + 1 + 3, fast.dueDay)     // 2.5 days rounds to 3
    }

    @Test fun `wrong answer resets to tomorrow and changes the key`() {
        val grown = new.copy(intervalDays = 20.0, dueDay = today, reviews = 5)
        val wrong = Scheduler.review(grown, correct = false, fast = true, today = today)
        assertEquals(1.0, wrong.intervalDays); assertEquals(today + 1, wrong.dueDay)
        assertEquals(1, wrong.variant); assertEquals(1, wrong.lapses)
    }

    @Test fun `states follow the interval and how overdue a card is`() {
        assertEquals(CardState.NEW, Scheduler.state(new, today))
        val learning = new.copy(intervalDays = 4.0, dueDay = today, reviews = 2)
        assertEquals(CardState.LEARNING, Scheduler.state(learning, today))
        assertEquals(CardState.LEARNING, Scheduler.state(learning, today + 2))   // overdue by exactly half: not yet
        assertEquals(CardState.FADING, Scheduler.state(learning, today + 3))
        val solid = new.copy(intervalDays = 14.0, dueDay = today + 5, reviews = 6)
        assertEquals(CardState.SOLID, Scheduler.state(solid, today))
        assertEquals("Sắp quên", CardState.FADING.vi)
    }

    @Test fun `pick takes fading cards first and never new ones`() {
        val a = Card("a", Skill.NOTE, intervalDays = 10.0, dueDay = today - 1, reviews = 3)     // due, not fading
        val b = Card("b", Skill.NOTE, intervalDays = 2.0, dueDay = today - 3, reviews = 3)      // fading
        val c = Card("c", Skill.NOTE, intervalDays = 3.0, dueDay = today + 2, reviews = 3)      // not due
        val picked = Scheduler.pick(listOf(a, b, c, new), today, limit = 5)
        assertEquals(listOf("b", "a"), picked.map { it.id })
        assertEquals(1, Scheduler.pick(listOf(a, b), today, 1).size)
    }

    @Test fun `speed against the skill target`() {
        assertTrue(Scheduler.isFast(Skill.NOTE, 1800)); assertFalse(Scheduler.isFast(Skill.NOTE, 4000))
        assertTrue(Scheduler.isFast(Skill.RHYTHM, 99_999))     // rhythm: speed comes from timing, not answer time
        assertEquals(4, Scheduler.reviewSlots(5)); assertEquals(10, Scheduler.reviewSlots(12))
    }

    @Test fun `interval is capped`() {
        val long = new.copy(intervalDays = 150.0, dueDay = today, reviews = 9)
        assertEquals(Scheduler.MAX_DAYS, Scheduler.review(long, true, true, today).intervalDays)
    }

    @Test fun `record creates a new card, then reviews the same one in place`() {
        val one = Scheduler.record(emptyList(), "note-TREBLE-E4", Skill.NOTE, correct = true, fast = true, today = today)
        assertEquals(listOf("note-TREBLE-E4"), one.map { it.id })
        assertEquals(1, one[0].reviews)
        val two = Scheduler.record(one + new, "note-TREBLE-E4", Skill.NOTE, correct = false, fast = false, today = today + 1)
        assertEquals(listOf("note-TREBLE-E4", "note:A4"), two.map { it.id })
        assertEquals(1, two[0].lapses)
        assertEquals(today + 2, two[0].dueDay)
    }
}
