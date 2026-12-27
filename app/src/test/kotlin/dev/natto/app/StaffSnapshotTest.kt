package dev.natto.app

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import dev.natto.core.Clef
import dev.natto.core.Duration
import dev.natto.core.KeySignature
import dev.natto.core.Pitch
import dev.natto.core.Score
import dev.natto.core.StaffNote
import dev.natto.core.TimeSig
import java.io.File
import org.junit.Rule
import androidx.compose.runtime.Composable
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Renders engraved staves to PNG (build/staff-snapshots/) with Robolectric's native graphics, so the
 * glyph placement can be looked at on the laptop (no device here). Not an assertion test.
 */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w600dp-h900dp-xhdpi")
class StaffSnapshotTest {
    @get:Rule val rule = createAndroidComposeRule<ComponentActivity>()
    private fun p(s: String) = Pitch.parse(s)

    @Test fun snapshot() {
        val melody = Score(Clef.TREBLE, KeySignature(0), TimeSig.FOUR_FOUR, listOf(
            StaffNote(listOf(p("E4")), Duration.QUARTER, chord = "C"), StaffNote.note(p("G4")), StaffNote.note(p("A4"), mark = StaffNote.Mark.CURRENT), StaffNote.note(p("G4")),
            StaffNote(listOf(p("D4")), Duration.QUARTER, chord = "G"), StaffNote.note(p("E4")), StaffNote.note(p("D4"), Duration.HALF),
        ))
        val rhythm = Score(Clef.TREBLE, KeySignature(1), TimeSig.FOUR_FOUR, listOf(
            StaffNote.note(p("B4"), Duration.DOTTED_QUARTER), StaffNote.note(p("B4"), Duration.DOTTED_QUARTER), StaffNote.note(p("B4")),
            StaffNote.note(p("C5"), Duration.EIGHTH), StaffNote.note(p("D5"), Duration.EIGHTH), StaffNote.note(p("F4"), Duration.EIGHTH), StaffNote.note(p("F#4"), Duration.EIGHTH),
            StaffNote.rest(Duration.QUARTER), StaffNote.note(p("C4"), Duration.EIGHTH), StaffNote.rest(Duration.EIGHTH),
        ))
        val bass = Score(Clef.BASS, KeySignature(-2), TimeSig.THREE_FOUR, listOf(
            StaffNote(listOf(p("Bb2"), p("D3"), p("F3")), Duration.DOTTED_HALF), StaffNote.note(p("F2"), Duration.HALF, label = "+1"), StaffNote.note(p("C4")),
            StaffNote.note(p("E2"), Duration.WHOLE.copy(base = 2, dots = 1), mark = StaffNote.Mark.COLOUR, label = "♭7"),
        ))
        rule.setContent {
            Column(Modifier.background(Ink.paper).padding(12.dp)) {
                StaffView(melody, "m"); StaffView(rhythm, "r"); StaffView(bass, "b")
            }
        }
        val out = File("build/staff-snapshots").apply { mkdirs() }
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        bmp.compress(Bitmap.CompressFormat.PNG, 100, File(out, "staves.png").outputStream())
    }

    private fun save(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        bmp.compress(Bitmap.CompressFormat.PNG, 100, File(File("build/staff-snapshots").apply { mkdirs() }, name).outputStream())
    }

    @Config(qualifiers = "w390dp-h844dp-xhdpi")
    @Test fun readingScreen() {
        rule.setContent { NattoTheme { androidx.compose.material3.Surface(color = Ink.paper) { ChapterScreen(dev.natto.core.ReadingChapter.TREBLE_OCTAVE, onBack = {}, onNext = {}) } } }
        save("reading.png")
    }

    @Composable private fun Screen(content: @Composable () -> Unit) =
        NattoTheme { androidx.compose.material3.Surface(color = Ink.paper) { content() } }

    @Config(qualifiers = "w390dp-h1100dp-xhdpi")
    @Test fun readingHome() { rule.setContent { Screen { ReadingHome() } }; save("read-home.png") }

    @Config(qualifiers = "w390dp-h900dp-xhdpi")
    @Test fun groups() { rule.setContent { Screen { ChapterScreen(dev.natto.core.ReadingChapter.TREBLE_GROUPS, onBack = {}, onNext = {}) } }; save("read-groups.png") }

    @Config(qualifiers = "w390dp-h1000dp-xhdpi")
    @Test fun tap() {
        rule.setContent { Screen { TapScreen(dev.natto.core.RhythmChapter.TAP_DOTS_TIES, onBack = {}, onNext = {}) } }
        rule.onNodeWithText("Bắt đầu").performClick()
        rule.mainClock.advanceTimeBy(9_000)                  // graded with no taps: the timeline shows every hit missed
        rule.onNodeWithText("Xem đáp án").performClick()
        rule.mainClock.advanceTimeBy(5_000)                  // mid-bar: the playhead and the count
        save("rhythm-tap.png")
    }

    /** Part 8: the drum tap screen after a silent try (all missed: persimmon heads, hollow dots), and lesson 8.3's fill. */
    @Config(qualifiers = "w390dp-h1100dp-xhdpi")
    @Test fun drumTap() {
        rule.setContent { Screen { DrumTapScreen(dev.natto.core.DrumChapter.DRUM_OFFBEAT, onBack = {}, onNext = {}) } }
        rule.onNodeWithText("Bắt đầu").performClick()
        rule.mainClock.advanceTimeBy(10_000)
        save("drum-tap.png")
    }

    @Config(qualifiers = "w390dp-h1400dp-xhdpi")
    @Test fun lesson83() {
        rule.setContent { Screen { LessonScreen(dev.natto.core.Curriculum.lesson("8.3")!!, onBack = {}, onChapter = {}, onNextLesson = {}) } }
        repeat(2) { rule.onNodeWithText("Tiếp").performClick() }
        save("v2-lesson-8-3.png")
    }

    @Config(qualifiers = "w390dp-h1000dp-xhdpi")
    @Test fun tapSync() {
        rule.setContent { Screen { TapScreen(dev.natto.core.RhythmChapter.TAP_SYNC, onBack = {}, onNext = {}) } }
        rule.onNodeWithText("Bắt đầu").performClick()
        rule.mainClock.advanceTimeBy(13_000)                 // two bars: the timeline runs over 8 beats
        rule.onNodeWithText("Xem đáp án").performClick()
        rule.mainClock.advanceTimeBy(7_000)
        save("rhythm-tap-sync.png")
    }

    @Config(qualifiers = "w390dp-h1000dp-xhdpi")
    @Test fun tapSwing() {
        rule.setContent { Screen { TapScreen(dev.natto.core.RhythmChapter.TAP_SWING, onBack = {}, onNext = {}) } }
        rule.onNodeWithText("Xem đáp án").performClick()
        rule.mainClock.advanceTimeBy(5_000)
        save("rhythm-tap-swing.png")
    }

    @Config(qualifiers = "w390dp-h900dp-xhdpi")
    @Test fun values() { rule.setContent { Screen { ValuesScreen(onBack = {}, onNext = {}) } }; save("rhythm-values.png") }

    @Config(qualifiers = "w390dp-h1000dp-xhdpi")
    @Test fun melody() { rule.setContent { Screen { ChapterScreen(dev.natto.core.ReadingChapter.TREBLE_MELODY, onBack = {}, onNext = {}) } }; save("read-melody.png") }

    @Config(qualifiers = "w390dp-h1000dp-xhdpi")
    @Test fun chordsHome() { rule.setContent { Screen { ChordsHome() } }; save("chords-home.png") }

    @Config(qualifiers = "w390dp-h1000dp-xhdpi")
    @Test fun chordQuality() {
        rule.setContent { Screen { ChordsHome() } }
        rule.onNodeWithText("Hợp âm ba: trưởng, thứ, giảm").performClick()
        save("chords-quality.png")
    }

    @Config(qualifiers = "w390dp-h1300dp-xhdpi")
    @Test fun earAnswered() {
        rule.setContent { Screen { EarChapterScreen(dev.natto.core.EarChapter.EAR_NAME_DOMINANT, onBack = {}, onNext = {}) } }
        rule.onNodeWithText("♭9").performClick()
        save("ear-answered.png")
    }

    /** ♭9 on a dominant: what its note says about the scale (the other tensions name a mode). */
    @Config(qualifiers = "w390dp-h1300dp-xhdpi")
    @Test fun earFlatNine() {
        val q = androidx.compose.runtime.mutableStateOf(0)
        rule.setContent { Screen { androidx.compose.runtime.key(q.value) { EarChapterScreen(dev.natto.core.EarChapter.EAR_NAME_DOMINANT, onBack = {}, onNext = {}) } } }
        repeat(200) {                                        // the question is random: until it is a ♭9
            rule.onNodeWithText("♭9").performClick(); rule.waitForIdle()
            if (rule.onAllNodesWithText("Phrygian dominant", substring = true).fetchSemanticsNodes().isNotEmpty()) { save("ear-flat-nine.png"); return }
            q.value++; rule.waitForIdle()
        }
        error("no ♭9 in 200 questions")
    }

    @Config(qualifiers = "w390dp-h1500dp-xhdpi")
    @Test fun learnMap() { rule.setContent { Screen { LearnHome() } }; save("v2-map.png") }

    @Config(qualifiers = "w390dp-h1400dp-xhdpi")
    @Test fun lesson32() {
        rule.setContent { Screen { LessonScreen(dev.natto.core.Curriculum.lesson("3.2")!!, onBack = {}, onChapter = {}, onNextLesson = {}) } }
        rule.onNodeWithText("Tiếp").performClick()
        save("v2-lesson-3-2.png")
    }

    @Config(qualifiers = "w390dp-h1400dp-xhdpi")
    @Test fun lesson17() {
        rule.setContent { Screen { LessonScreen(dev.natto.core.Curriculum.lesson("1.7")!!, onBack = {}, onChapter = {}, onNextLesson = {}) } }
        repeat(2) { rule.onNodeWithText("Tiếp").performClick() }
        save("v2-lesson-1-7.png")
    }

    /** One snapshot per v2 drill (random item; look at them after changing a drill). */
    @Config(qualifiers = "w390dp-h1300dp-xhdpi")
    @Test fun drills() {
        val now = androidx.compose.runtime.mutableStateOf(dev.natto.core.Drill.entries.first())
        rule.setContent { Screen { androidx.compose.runtime.key(now.value) { ChapterHost(now.value.name, onBack = {}, onNext = {}) } } }
        dev.natto.core.Drill.entries.forEach { d ->
            now.value = d; rule.waitForIdle()
            save("drill-${d.name.lowercase()}.png")
        }
    }

    @Config(qualifiers = "w390dp-h1300dp-xhdpi")
    @Test fun keyReading() { rule.setContent { Screen { ChapterHost("KEY_READING", onBack = {}, onNext = {}) } }; save("drill-key_reading.png") }

    @Config(qualifiers = "w390dp-h1300dp-xhdpi")
    @Test fun keyMelody() { rule.setContent { Screen { ChapterHost("KEY_MELODY", onBack = {}, onNext = {}) } }; save("drill-key_melody.png") }

    @Config(qualifiers = "w390dp-h1300dp-xhdpi")
    @Test fun leadSheet() { rule.setContent { Screen { ChapterHost("LEAD_SHEET", onBack = {}, onNext = {}) } }; save("drill-lead_sheet.png") }

    @Config(qualifiers = "w390dp-h1300dp-xhdpi")
    @Test fun accidentals() { rule.setContent { Screen { ChapterHost("ACCIDENTALS", onBack = {}, onNext = {}) } }; save("drill-accidentals.png") }

    @Config(qualifiers = "w390dp-h1100dp-xhdpi")
    @Test fun ladder() { rule.setContent { Screen { ModesScreen() } }; save("f6-ladder.png") }

    @Config(qualifiers = "w360dp-h1100dp-xhdpi")
    @Test fun ladderNarrow() { rule.setContent { Screen { ModesScreen() } }; save("f6-ladder-360.png") }

    @Config(qualifiers = "w390dp-h1500dp-xhdpi")
    @Test fun theory() { rule.setContent { Screen { TheoryScreen() } }; save("f4-theory.png") }

    @Config(qualifiers = "w390dp-h1100dp-xhdpi")
    @Test fun colourLesson() {
        rule.setContent { Screen { ColourLessonScreen(dev.natto.core.ColourLesson(dev.natto.core.Mode.DORIAN), onBack = {}, onRoom = { _, _ -> }) } }
        rule.onNodeWithText("Tiếp: đổi một nốt").performClick()
        save("f5-colour.png")
    }

    /** The narrowest common phone, with an answer marked: right (E, both octaves) and a wrong pick (F♯). */
    @Config(qualifiers = "w360dp-h400dp-xhdpi")
    @Test fun keyboardNarrow() {
        rule.setContent { NattoTheme { androidx.compose.material3.Surface(color = Ink.paper) {
            PianoKeyboard(60, onKey = {}, modifier = Modifier.padding(16.dp), marks = mapOf(64 to KeyMark.RIGHT, 76 to KeyMark.RIGHT, 66 to KeyMark.WRONG))
        } } }
        save("keyboard-360.png")
    }

    @Config(qualifiers = "w390dp-h1800dp-xhdpi")
    @Test fun modeRoom() {
        rule.setContent { NattoTheme { androidx.compose.material3.Surface(color = Ink.paper) { ModeRoom(dev.natto.core.Mode.DORIAN, onBack = {}) } } }
        save("moderoom.png")
    }
}
