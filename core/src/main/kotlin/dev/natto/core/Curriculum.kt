package dev.natto.core

import dev.natto.core.lessons.P1
import dev.natto.core.lessons.P2
import dev.natto.core.lessons.P3
import dev.natto.core.lessons.P4
import dev.natto.core.lessons.P5
import dev.natto.core.lessons.P6
import dev.natto.core.lessons.P7

/** The whole theory base in map order, and the links between lessons and practice chapters. */
object Curriculum {
    val PARTS: List<Part> = listOf(P1.PART, P2.PART, P3.PART, P4.PART, P5.PART, P6.PART, P7.PART)
    val LESSONS: List<Lesson> = P1.LESSONS + P2.LESSONS + P3.LESSONS + P4.LESSONS + P5.LESSONS + P6.LESSONS + P7.LESSONS

    fun lesson(id: String): Lesson? = LESSONS.firstOrNull { it.id == id }
    fun lessonsOf(part: Int): List<Lesson> = LESSONS.filter { it.part == part }
    /** The lesson a chapter is the practice of ("Lý thuyết · Bài 3.2" in the chapter header). */
    fun lessonOfChapter(chapterId: String): Lesson? = LESSONS.firstOrNull { chapterId in it.practice }
    /** The lessons that list [id] as a prerequisite ("Phần này dẫn tới", "dẫn tới"). */
    fun dependents(id: String): List<Lesson> = LESSONS.filter { id in it.needs }

    /** The four Mode mới lessons as chapter ids (the practice of P6's hear-first lessons). */
    val MODE_NEW: Map<String, Mode> = listOf(Mode.LYDIAN, Mode.MIXOLYDIAN, Mode.DORIAN, Mode.PHRYGIAN).associateBy { "MODE_NEW_${it.name}" }

    /** Practice chapters planned in v2 but not built yet: the lesson shows them as "Đang làm". */
    val PLANNED: Set<String> = setOf(
        "KEY_NAMES", "ACCIDENTALS", "INTERVALS_STAFF", "CHORD_READ", "NAME_KEY", "CHORD_FOR_MELODY",
        "INVERSIONS", "NAME_DEGREE", "MODE_FROM_HOME", "NAME_MODE", "MODE_FOR_CHORD", "FIND_SCALE", "KEY_READING",
        "KEY_MELODY", "FIND_NUMERAL", "PROG_PLAY", "LEAD_SHEET", "EAR_CADENCE", "MAJOR_MINOR", "NEAREST_VOICING",
    ) - Drill.entries.map { it.name }.toSet() - Course.V2_ONLY.map { it.name }.toSet()

    /** Drills several lessons practise on purpose (minor items in 4.5 and 5.7, ii–V–I in 5.6). */
    val SHARED: Set<String> = setOf("FIND_SCALE", "FIND_NUMERAL", "PROG_PLAY")

    /** Every chapter id that exists today (the practice a lesson can open now). */
    val BUILT: Set<String> = (Course.ORDER + Course.V2_ONLY.map { it.name } + ChordCourse.ORDER + EarCourse.ORDER + MODE_NEW.keys + Drill.entries.map { it.name }).toSet()

    /** Every built chapter in lesson order (Luyện lists them so). */
    val PRACTICE_ORDER: List<String> = LESSONS.flatMap { it.practice }.distinct().filter { it in BUILT }
}
