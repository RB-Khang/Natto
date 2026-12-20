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

    @Test fun modesTabShowsTheLadderWithStatesAndTheParentScaleView() {
        rule.setContent { NattoApp() }
        rule.onNodeWithText("Bảng màu").performClick()
        rule.onNodeWithText("Bảy màu trên cùng nốt Đô", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Lydian").assertIsDisplayed()
        rule.onNodeWithText("♯4").assertIsDisplayed()
        rule.onNodeWithText("i → IV").performScrollTo().assertIsDisplayed()          // Dorian's move
        rule.onAllNodesWithText("Mới").onFirst().performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Để sau").performScrollTo().assertIsDisplayed()          // Locrian
        rule.onNodeWithText("Cùng họ: thang mẹ").performScrollTo().performClick()
        rule.onNodeWithText("Rê Dorian").performScrollTo().assertIsDisplayed()       // C major's 2nd degree
        rule.onNodeWithText("Gốc: Đô (C)").performScrollTo().performClick()
        rule.onNodeWithText("Sol (G)").performClick()
        rule.onNodeWithText("La Dorian").performScrollTo().assertIsDisplayed()       // G major's 2nd degree
    }

    @Test fun switchesToEnglish() {
        rule.setContent { NattoApp() }
        rule.onNodeWithContentDescription("Đổi ngôn ngữ").performClick()
        rule.onNodeWithText("How long today?").assertIsDisplayed()
        rule.onNodeWithText("Modes").performClick()
        rule.onNodeWithText("Seven colours on the same C", substring = true).assertIsDisplayed()
    }

    @Test fun piecesTabListsTheSixPieces() {
        rule.setContent { NattoApp() }
        rule.onNodeWithText("Bài nhạc").performClick()
        rule.onNodeWithText("Chiều thứ bảy").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Đường về").performScrollTo().assertIsDisplayed()
    }

    @Test fun aNewColourIsHeardFirstThenNamedThenUsed() {
        val sound = SilentSound()
        val store = StateStore(null)
        rule.setContent { NattoApp(sound, store) }
        rule.onNodeWithText("Bảng màu").performClick()
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("Màu mới").assertIsDisplayed()                          // F-5, not the room
        rule.onNodeWithText("Dorian", substring = true).assertDoesNotExist()        // no name before hearing it
        rule.onNodeWithContentDescription("Nghe").performClick()
        assertEquals("colour-vamp", sound.played.last())
        rule.onNodeWithText("Tiếp: đổi một nốt").performClick()
        rule.onNodeWithText("Với Si♭").performScrollTo().performClick()
        rule.onNodeWithText("Dm7 → Gm7").performScrollTo().assertIsDisplayed()                         // the plain-minor version plays
        rule.onNodeWithText("Nốt Si đó bạn đã chơi từ đầu").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Xem tên của màu này").performClick()
        rule.onNodeWithText("Màu này tên là Dorian.").assertIsDisplayed()
        rule.onNodeWithText("Ứng tác trên vamp, nhấn vào nốt Si").performClick()
        repeat(3) { rule.onNodeWithContentDescription("Si, B4").performScrollTo().performClick() }
        assertEquals(listOf(71, 71, 71), sound.taps)
        rule.onNodeWithText("Bạn đã nhấn nốt Si 3 lần.").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Xong").performClick()
        assertEquals(listOf("mode-DORIAN"), store.state.value.cards.map { it.id })
        rule.onNodeWithText("Mở Phòng mode: Dorian").performClick()
        rule.onNodeWithText("D Dorian").assertIsDisplayed()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithText("Đang học").performScrollTo().assertIsDisplayed()       // the ladder shows its state
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("Phòng mode").assertIsDisplayed()                       // met before: straight to the room
    }

    @Test fun theoryTurnsAChordIntoAnArpeggioAScaleAndModes() {
        val sound = SilentSound()
        val store = StateStore(null)
        rule.setContent { NattoApp(sound, store) }
        rule.onNodeWithText("Mở Lý thuyết").performScrollTo().performClick()
        rule.onNodeWithText("Bấm cả khối thành chơi từng nốt.").assertIsDisplayed()
        rule.onNodeWithContentDescription("G, V").performClick()
        assertEquals("theory-block-G", sound.played.last())
        rule.onNodeWithText("ngón cái luồn dưới sang Đô", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Chơi theo, tay phải").performClick()
        listOf("Sol, G3", "Si, B3", "Đô, C4", "Rê, D4", "Sol, G4", "Sol, G4", "Rê, D4", "Si, B3", "Sol, G3").forEach {
            rule.onNodeWithContentDescription(it).performScrollTo().performClick()     // C4 is one wrong key
        }
        rule.onNodeWithText("Xong, nhầm 1 lần. Chơi lại cho trơn tay.").performScrollTo().assertIsDisplayed()
        val card = store.state.value.cards.single()
        assertEquals("arp-G", card.id); assertEquals(1, card.lapses)
        rule.onNodeWithContentDescription("G Mixolydian: G A B C D E F").performScrollTo().performClick()
        assertEquals("theory-mode-G-MIXOLYDIAN", sound.played.last())
    }

    @Test fun modeRoomShowsChordsSignatureAndVamps() {
        val sound = SilentSound()
        rule.setContent { NattoApp(sound) }
        rule.onNodeWithText("Bảng màu").performClick()
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("Bỏ qua, vào Phòng mode").performClick()               // a New colour starts with F-5
        rule.onNodeWithText("D Dorian").assertIsDisplayed()                       // Dorian opens on D
        rule.onNodeWithText("Nốt màu: B (6)  ·  thứ (Aeolian): B♭").performScrollTo().assertIsDisplayed()
        rule.onAllNodesWithContentDescription("IV7 G7").onFirst().performScrollTo().performClick()
        assertEquals("room-chord-D Dorian-4", sound.played.last())
        rule.onNodeWithContentDescription("iv7 Gm7 · Aeolian").performScrollTo().assertIsDisplayed()   // the twin
        rule.onNodeWithText("i7 – IV7   (Dm7 – G7)").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithText("Lydian").assertIsDisplayed()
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
        assertEquals(listOf(63), sound.taps)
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
        rule.onNodeWithText("Bỏ qua, vào Phòng mode").performClick()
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
