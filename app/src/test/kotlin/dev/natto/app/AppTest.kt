package dev.natto.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onFirst
import dev.natto.app.audio.SilentSound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppTest {
    @get:Rule val rule = createComposeRule()

    @Test fun opensOnTodayInVietnamese() {
        rule.setContent { NattoApp() }
        rule.onNodeWithText("Hôm nay học bao lâu?").assertIsDisplayed()
        rule.onNodeWithText("1. Ô cửa sổ tầng ba").assertIsDisplayed()
    }

    @Test fun modesTabShowsTheLadderWithColourNotes() {
        rule.setContent { NattoApp() }
        rule.onNodeWithText("Bảng màu").performClick()
        rule.onNodeWithText("C Lydian").assertIsDisplayed()
        rule.onNodeWithText("C D E F♯ G A B   · nốt màu: F♯").assertIsDisplayed()
        rule.onNodeWithText("C D E♭ F G A B♭   · nốt màu: A").performScrollTo().assertIsDisplayed()   // Dorian ♮6
    }

    @Test fun switchesToEnglish() {
        rule.setContent { NattoApp() }
        rule.onNodeWithContentDescription("Đổi ngôn ngữ").performClick()
        rule.onNodeWithText("How long today?").assertIsDisplayed()
        rule.onNodeWithText("Modes").performClick()
        rule.onNodeWithText("Bright to dark: each step lowers exactly one note.").assertIsDisplayed()
    }

    @Test fun piecesTabListsTheSixPieces() {
        rule.setContent { NattoApp() }
        rule.onNodeWithText("Bài nhạc").performClick()
        rule.onNodeWithText("Chiều thứ bảy").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Đường về").performScrollTo().assertIsDisplayed()
    }

    @Test fun listenPlaysTheScaleOverADrone() {
        val sound = SilentSound()
        rule.setContent { NattoApp(sound) }
        rule.onNodeWithText("Bảng màu").performClick()
        rule.onAllNodesWithText("Nghe").onFirst().performClick()
        assertEquals(listOf("ladder-LYDIAN"), sound.played)
        rule.onNodeWithText("Dừng").assertIsDisplayed()          // the same button now stops it
        rule.onNodeWithText("Dừng").performClick()
        assertEquals(null, sound.nowPlaying.value)
    }

    @Test fun modeRoomShowsChordsSignatureAndVamps() {
        val sound = SilentSound()
        rule.setContent { NattoApp(sound) }
        rule.onNodeWithText("Bảng màu").performClick()
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("D Dorian").assertIsDisplayed()                       // Dorian opens on D
        rule.onNodeWithText("Nốt màu: B (6)  ·  thứ (Aeolian): B♭").performScrollTo().assertIsDisplayed()
        rule.onAllNodesWithContentDescription("IV7 G7").onFirst().performScrollTo().performClick()
        assertEquals("room-chord-D Dorian-4", sound.played.last())
        rule.onNodeWithContentDescription("iv7 Gm7 · Aeolian").performScrollTo().assertIsDisplayed()   // the twin
        rule.onNodeWithText("i7 – IV7   (Dm7 – G7)").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithText("C Lydian").assertIsDisplayed()
    }

    @Test fun readingDrillAnswersPlaysTheNoteAndMovesOn() {
        val sound = SilentSound()
        rule.setContent { NattoApp(sound) }
        rule.onNodeWithText("Luyện đọc note").performScrollTo().performClick()
        rule.onNodeWithText("0/0 đúng").assertIsDisplayed()
        rule.onNodeWithText("Nốt này là nốt gì?").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Đô, C4").performScrollTo().performClick()   // whatever the note: an answer is graded
        assertEquals(listOf("read"), sound.played)               // the note is heard after answering
        rule.onNodeWithText("/1 đúng", substring = true).assertIsDisplayed()   // one answer counted
        rule.onNodeWithContentDescription("Rê thăng, D♯4").performScrollTo().performClick()   // after answering, keys just play
        assertEquals(listOf("read", "key"), sound.played)
        rule.onNodeWithText("/1 đúng", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Nốt tiếp").performScrollTo().performClick()
        rule.onNodeWithText("Khoá Fa").performScrollTo().performClick()
        rule.onNodeWithContentDescription("Khuông nhạc, Khoá Fa", substring = true).assertExists()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithText("Hôm nay học bao lâu?").assertIsDisplayed()
    }

    @Test fun modeRoomDrawsTheScaleOnAStaff() {
        rule.setContent { NattoApp() }
        rule.onNodeWithText("Bảng màu").performClick()
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        // Nested in a horizontal scroller inside the vertical one: the small test screen can't scroll it
        // into view, so check it is there and has a real size.
        val n = rule.onNodeWithContentDescription("Khuông nhạc: D Dorian, D E F G A B C").fetchSemanticsNode()
        assertTrue(n.size.width > 100 && n.size.height > 50)
    }

    @Test fun answersLanguageAndSessionLengthAreSavedAndComeBack() {
        val dir = java.nio.file.Files.createTempDirectory("natto").toFile()
        val file = java.io.File(dir, "natto.json")
        val now = java.util.concurrent.Executor { it.run() }
        val store = StateStore(file, now)
        rule.setContent { NattoApp(store = store) }
        rule.onNodeWithText("12 phút").performClick()
        rule.onNodeWithText("Luyện đọc note").performScrollTo().performClick()
        rule.onNodeWithText("Khoá Fa").performScrollTo().performClick()
        rule.onNodeWithContentDescription("Mi, E3").performScrollTo().performClick()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithText("Đang học 1", substring = true).performScrollTo().assertIsDisplayed()   // one card, due later
        rule.onNodeWithContentDescription("Đổi ngôn ngữ").performClick()

        val again = StateStore(file, now).state.value                 // what the next launch reads
        assertEquals(Lang.EN, again.language)
        assertEquals(12, again.minutes)
        assertEquals(dev.natto.core.Clef.BASS, again.clef)
        assertEquals(1, again.cards.size)
        assertTrue(again.cards[0].id.startsWith("note-BASS-"))
    }
}
