package dev.natto.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
}
