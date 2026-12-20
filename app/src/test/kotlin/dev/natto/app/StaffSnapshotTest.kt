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
        rule.setContent { NattoTheme { androidx.compose.material3.Surface(color = Ink.paper) { ReadingScreen(onBack = {}) } } }
        save("reading.png")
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
