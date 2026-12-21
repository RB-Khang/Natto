package dev.natto.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.assertCountEquals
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

    /** One tab's content with the app's locals (the old per-axis homes are still the chapter lists). */
    private fun host(sound: dev.natto.app.audio.Sound = SilentSound(), store: StateStore = StateStore(null), content: @androidx.compose.runtime.Composable () -> Unit) =
        rule.setContent {
            NattoTheme {
                androidx.compose.runtime.CompositionLocalProvider(LocalLang provides store.state.value.language, LocalSound provides sound, LocalStore provides store) { content() }
            }
        }

    @Test fun modesTabShowsTheLadderWithStatesAndTheParentScaleView() {
        host() { ModesScreen() }
        rule.onNodeWithText("Bảy mode trên cùng nốt Đô", substring = true).assertIsDisplayed()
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
        rule.onNodeWithText("Continue").assertIsDisplayed()
        rule.onNodeWithText("Look up").performClick()
        rule.onNodeWithText("Things to look up when you need them.").assertIsDisplayed()
    }

    @Test fun modeRoomShowsChordsSignatureAndVamps() {
        val sound = SilentSound()
        host(sound) { ModesScreen() }
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("Bỏ qua, vào Phòng mode").performClick()               // a New colour starts with F-5
        rule.onNodeWithText("D Dorian").assertIsDisplayed()                       // Dorian opens on D
        rule.onNodeWithText("Nốt đặc trưng: B (6)  ·  thứ (Aeolian): B♭").performScrollTo().assertIsDisplayed()
        rule.onAllNodesWithContentDescription("IV7 G7").onFirst().performScrollTo().performClick()
        assertEquals("room-chord-D Dorian-4", sound.played.last())
        rule.onNodeWithContentDescription("iv7 Gm7 · Aeolian").performScrollTo().assertIsDisplayed()   // the twin
        rule.onNodeWithText("i7 – IV7   (Dm7 – G7)").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithText("Lydian").assertIsDisplayed()
    }

    @Test fun modeRoomDrawsTheScaleOnAStaff() {
        host() { ModesScreen() }
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("Bỏ qua, vào Phòng mode").performClick()
        // Nested in a horizontal scroller inside the vertical one: the small test screen can't scroll it
        // into view, so check it is there and has a real size.
        val n = rule.onNodeWithContentDescription("Khuông nhạc: D Dorian, D E F G A B C").fetchSemanticsNode()
        assertTrue(n.size.width > 100 && n.size.height > 50)
    }

    @Test fun opensOnReadWithTheChapters() {
        host() { ReadingHome() }
        rule.onNodeWithText("Đọc nhạc: nốt, nhịp phách", substring = true).assertIsDisplayed()
        rule.onNodeWithText("Đã xong 0/18 chương").assertIsDisplayed()
        rule.onNodeWithText("Nốt mốc · Khoá Sol").assertIsDisplayed()
        rule.onNodeWithText("Cụm 4 nốt · Khoá Fa").performScrollTo().assertIsDisplayed()
    }

    @Test fun aChapterCountsEachAnswerAgainstItsGoal() {
        val sound = SilentSound()
        host(sound) { ReadingHome() }
        rule.onNodeWithText("Nốt mốc · Khoá Sol").performClick()
        rule.onNodeWithText("Xong khi: 10 nốt gần nhất đúng ≥ 90%, dưới 3,0 giây/nốt").assertIsDisplayed()
        rule.onNodeWithText("0/10 nốt", substring = true).assertIsDisplayed()
        rule.onNodeWithContentDescription("Đô, C4").performScrollTo().performClick()   // right or wrong, it counts
        assertEquals(listOf("read"), sound.played)
        rule.onNodeWithText("1/10 nốt", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithText("Đã xong 0/18 chương").assertIsDisplayed()
    }

    @Test fun aDoneChapterIsTickedAndLeadsToTheNext() {
        val store = StateStore(null).apply { update { it.copy(chaptersDone = setOf("TREBLE_LANDMARKS")) } }
        host(store = store) { ReadingHome() }
        rule.onNodeWithText("Đã xong 1/18 chương").assertIsDisplayed()
        rule.onNodeWithText("Nốt mốc · Khoá Sol").performClick()
        rule.onNodeWithText("Xong chương này.").assertIsDisplayed()
        rule.onNodeWithText("Tiếp tục").performScrollTo().performClick()
        rule.onNodeWithText("Khoá Sol C4–G4").assertIsDisplayed()
    }

    @Test fun groupsAreReadLeftToRightOneKeyPerNote() {
        val sound = SilentSound()
        host(sound) { ReadingHome() }
        rule.onNodeWithText("Cụm 4 nốt · Khoá Sol").performScrollTo().performClick()
        rule.onNodeWithText("Đọc từ trái sang: nốt 1/4").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Mi, E4").performScrollTo().performClick()
        rule.onNodeWithText("Đọc từ trái sang: nốt 2/4").performScrollTo().assertIsDisplayed()
        assertEquals(1, sound.taps.size)                         // the real note is heard, the melody unfolds
    }

    @Test fun aNewModeIsHeardFirstThenNamed() {
        val sound = SilentSound()
        val store = StateStore(null)
        host(sound, store) { ModesScreen() }
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("Mode mới").assertIsDisplayed()                          // F-5, not the room
        rule.onNodeWithText("Dorian", substring = true).assertDoesNotExist()        // no name before hearing it
        rule.onNodeWithContentDescription("Nghe").performClick()
        assertEquals("colour-vamp", sound.played.last())
        rule.onNodeWithText("Tiếp: đổi một nốt").performClick()
        rule.onNodeWithText("Với Si♭").performScrollTo().performClick()
        rule.onNodeWithText("Dm7 → Gm7").performScrollTo().assertIsDisplayed()       // the plain-minor version plays
        rule.onNodeWithText("Nốt Si đó bạn đã chơi từ đầu").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Xem tên của mode này").performClick()
        rule.onNodeWithText("Mode này tên là Dorian.").assertIsDisplayed()
        assertEquals(setOf("DORIAN"), store.state.value.modesMet)
        rule.onNodeWithText("Mở Phòng mode: Dorian").performClick()
        rule.onNodeWithText("D Dorian").assertIsDisplayed()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithContentDescription("Mở Phòng mode: C Dorian").performScrollTo().performClick()
        rule.onNodeWithText("Phòng mode").assertIsDisplayed()                       // heard before: straight to the room
    }

    @Test fun chordsTabTurnsAChordIntoAnArpeggioAScaleAndModes() {
        val sound = SilentSound()
        host(sound) { ChordsHome() }
        rule.onNodeWithText("Từ hợp âm sang gam").performScrollTo().performClick()
        rule.onNodeWithText("Bấm cả khối thành chơi từng nốt.").assertIsDisplayed()
        rule.onNodeWithContentDescription("G, V").performClick()
        assertEquals("theory-block-G", sound.played.last())
        rule.onNodeWithText("ngón cái luồn dưới sang Đô", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Chơi theo, tay phải").performClick()
        listOf("Sol, G3", "Si, B3", "Đô, C4", "Rê, D4", "Sol, G4", "Sol, G4", "Rê, D4", "Si, B3", "Sol, G3").forEach {
            rule.onNodeWithContentDescription(it).performScrollTo().performClick()     // C4 is one wrong key
        }
        rule.onNodeWithText("Xong, nhầm 1 lần. Chơi lại cho trơn tay.").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("G Mixolydian: G A B C D E F").performScrollTo().performClick()
        assertEquals("theory-mode-G-MIXOLYDIAN", sound.played.last())
    }

    @Test fun languageHintAndProgressAreSavedAndComeBack() {
        val dir = java.nio.file.Files.createTempDirectory("natto").toFile()
        val file = java.io.File(dir, "natto.json")
        val now = java.util.concurrent.Executor { it.run() }
        val store = StateStore(file, now)
        rule.setContent { NattoApp(store = store) }
        rule.onNodeWithText("Luyện").performClick()
        rule.onNodeWithText("Khoá Sol C4–G4").performScrollTo().performClick()
        rule.onNodeWithText("Gợi ý nốt mốc").performClick()        // the switch row
        rule.onNodeWithContentDescription("Đô, C4").performScrollTo().performClick()
        rule.onNodeWithContentDescription("Quay lại").performClick()
        rule.onNodeWithContentDescription("Đổi ngôn ngữ").performClick()
        val again = StateStore(file, now).state.value                 // what the next launch reads
        assertEquals(Lang.EN, again.language)
        assertEquals(store.state.value, again)
    }

    @Test fun noteValuesAreAnsweredInBeats() {
        host() { ReadingHome() }
        rule.onNodeWithText("Nhịp phách").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Trường độ: nốt và dấu lặng").performScrollTo().performClick()
        rule.onNodeWithText("Bài 2.4").assertIsDisplayed()                            // labelled by its lesson
        rule.onNodeWithText("Mấy phách?").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("½").performScrollTo().performClick()
        rule.onNodeWithText("1/12 câu", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(" = ", substring = true).performScrollTo().assertIsDisplayed()       // "Nốt … = N phách"
    }

    @Test fun tappingCountsDownThenGradesTheBarAgainstTheAnswer() {
        val sound = SilentSound()
        host(sound) { ReadingHome() }
        rule.onNodeWithText("Gõ nhịp: nốt tròn, trắng, đen").performScrollTo().performClick()
        rule.onNodeWithText("Xem đáp án").performScrollTo().performClick()           // count under the notes + the bar played
        assertEquals("bar-heard", sound.played.last())
        rule.onNodeWithContentDescription("Khuông nhạc: 1", substring = true).assertExists()
        rule.mainClock.advanceTimeBy(9_000)
        rule.onNodeWithText("Bắt đầu").performScrollTo().performClick()
        assertEquals("metronome", sound.played.last())
        rule.onNodeWithText("4").assertExists()                                      // the pad counts down
        rule.mainClock.advanceTimeBy(9_000)                      // count-in + bar at 72 BPM, no taps
        rule.onNodeWithText("nốt đúng nhịp", substring = true).performScrollTo().assertIsDisplayed()   // every hit missed
        rule.onNodeWithContentDescription("Đúng / Bạn").assertExists()               // the timeline
        rule.onNodeWithText("1/6 ô nhịp", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Ô tiếp").performScrollTo().performClick()
        rule.onNodeWithText("Bắt đầu").performScrollTo().assertIsDisplayed()
    }

    @Test fun aMelodyIsReadThenPlayedBackInTime() {
        val sound = SilentSound()
        host(sound) { ReadingHome() }
        rule.onNodeWithText("Câu giai điệu · Khoá Sol").performScrollTo().performClick()
        rule.onNodeWithText("Đọc từ trái sang: nốt 1/", substring = true).performScrollTo().assertIsDisplayed()
        var guard = 0
        while (rule.onAllNodesWithText("Đọc từ trái sang", substring = true).fetchSemanticsNodes().isNotEmpty() && guard++ < 20)
            rule.onNodeWithContentDescription("Đô, C4").performScrollTo().performClick()
        assertEquals("melody", sound.played.last())               // played back once read
        rule.onNodeWithText("Câu tiếp").performScrollTo().assertIsDisplayed()
    }

    @Test fun chordChaptersListAndIntervalsAreNamed() {
        val sound = SilentSound()
        host(sound) { ChordsHome() }
        rule.onNodeWithText("Đã xong 0/5 chương").assertIsDisplayed()
        rule.onNodeWithText("Quãng 3 và 5").performClick()
        rule.waitForIdle()
        assertTrue(sound.played.last().startsWith("nameit"))                         // heard as it appears
        rule.onNodeWithText("5 đúng").performScrollTo().performClick()
        rule.onNodeWithText("1/12 câu", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("nửa cung", substring = true).performScrollTo().assertIsDisplayed()   // how it's built
    }

    @Test fun aChordIsFoundKeyByKeyThenChecked() {
        val sound = SilentSound()
        host(sound) { ChordsHome() }
        rule.onNodeWithText("Tìm hợp âm ba trên phím").performClick()
        rule.onNodeWithContentDescription("Đô, C4").performScrollTo().performClick()
        rule.onNodeWithContentDescription("Mi, E4").performScrollTo().performClick()
        rule.onNodeWithContentDescription("Mi, E4").performScrollTo().performClick()     // unselect
        rule.onNodeWithText("Đang chọn: C").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Kiểm tra").performScrollTo().performClick()
        rule.onNodeWithText("1/10 câu", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(" = ", substring = true).performScrollTo().assertIsDisplayed()   // "F = Fa – La – Đô"
    }

    @Test fun anArpeggioIsPlayedFromTheName() {
        host() { ChordsHome() }
        rule.onNodeWithText("Arpeggio từ tên hợp âm").performScrollTo().performClick()
        rule.onNodeWithText("0/4 nốt · bấm nhầm 0").performScrollTo().assertIsDisplayed()
        rule.onNodeWithContentDescription("Đô thăng, C♯4").performScrollTo().performClick()   // no triad here starts on C♯
        rule.onNodeWithText("0/4 nốt · bấm nhầm 1").performScrollTo().assertIsDisplayed()
    }

    @Test fun earAbChapterPlaysTheQuestionAndExplainsTheTension() {
        val sound = SilentSound()
        host(sound) { EarHome() }
        rule.onNodeWithText("Đã xong 0/10 chương").assertIsDisplayed()
        rule.onNodeWithText("♯11 trên maj7").performScrollTo().performClick()
        rule.waitForIdle()
        assertTrue(sound.played.last().startsWith("ear-"))
        rule.onNodeWithText("Bản nào có ♯11?").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("A").performScrollTo().performClick()
        rule.onNodeWithText("tension ở", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("♯11 ở đây là màu của Lydian.").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("1/10 câu", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Câu tiếp").performScrollTo().performClick()
        rule.onNodeWithText("0/10", substring = true).assertDoesNotExist()
    }

    @Test fun bandChapterSwitchesLayersAndReplays() {
        val sound = SilentSound()
        host(sound) { EarHome() }
        rule.onNodeWithText("A/B trong ban nhạc").performScrollTo().performClick()
        rule.waitForIdle()
        val before = sound.played.size
        rule.onNodeWithText("Lớp đang chơi", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Trống").performScrollTo().performClick()
        rule.waitForIdle()
        assertTrue(sound.played.size > before)
        rule.onNodeWithText("hợp âm trên", substring = true).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("B").performScrollTo().performClick()
        rule.onNodeWithText("tension ở", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test fun smoothOrPullingIsHeardInATwoFiveOne() {
        host() { EarHome() }
        rule.onNodeWithText("Êm hay kéo (ii–V–I)").performScrollTo().performClick()
        rule.onNodeWithText("Kéo (♭9, ♯9, ♭13)").performScrollTo().performClick()
        rule.onNodeWithText("Nốt trên cùng:", substring = true).performScrollTo().assertIsDisplayed()
    }

    @Test fun learnMapLeadsThroughALessonToItsPracticeAndBack() {
        val store = StateStore(null)
        rule.setContent { NattoApp(store = store) }
        rule.onNodeWithText("Tiếp tục").assertIsDisplayed()
        rule.onNodeWithText("Bài 1.1 ·", substring = true).performClick()
        rule.onNodeWithText("1 / ", substring = true).assertIsDisplayed()
        var guard = 0
        while (rule.onAllNodesWithText("Sang thực hành").fetchSemanticsNodes().isEmpty() && guard++ < 6) rule.onNodeWithText("Tiếp").performClick()
        rule.onNodeWithText("Sang thực hành").performClick()
        rule.onNodeWithText("Thực hành").assertIsDisplayed()
        assertTrue("1.1" in store.state.value.lessonsRead)
        rule.onNodeWithText("Bài tiếp: 1.2").performClick()
        guard = 0
        while (rule.onAllNodesWithText("Sang thực hành").fetchSemanticsNodes().isEmpty() && guard++ < 6) rule.onNodeWithText("Tiếp").performClick()
        rule.onNodeWithText("Sang thực hành").performClick()
        rule.onAllNodesWithText("Bắt đầu").onFirst().performScrollTo().performClick()      // TREBLE_LANDMARKS
        rule.onNodeWithText("Nốt mốc · Khoá Sol").assertIsDisplayed()
        rule.onNodeWithContentDescription("Lý thuyết · Bài 1.2").performClick()          // the lesson as a sheet
        rule.onNodeWithText("Bài 1.2 ·", substring = true).assertExists()
    }

    @Test fun practiceTabGroupsEveryChapterByItsLesson() {
        rule.setContent { NattoApp() }
        rule.onNodeWithText("Luyện").performClick()
        rule.onNodeWithText("ĐỌC NỐT").assertIsDisplayed()
        rule.onNodeWithText("TAI").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Mode mới · Dorian").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Tra cứu").performClick()
        rule.onNodeWithText("Modes").performClick()
        rule.onNodeWithText("Lydian").assertIsDisplayed()
    }

    @Test fun aChoiceDrillCountsAnAnswerAndExplainsIt() {
        host() { ChapterHost("NAME_DEGREE", onBack = {}, onNext = {}) }
        rule.onNodeWithText("Bài 4.2").assertIsDisplayed()
        rule.onNodeWithText("1").performScrollTo().performClick()
        rule.onNodeWithText("1/12 câu", substring = true).assertExists()
        rule.onAllNodesWithText("là bậc", substring = true).assertCountEquals(2)
    }

    @Test fun aKeysDrillChecksTheChordPressed() {
        val sound = SilentSound()
        host(sound) { ChapterHost("FIND_NUMERAL", onBack = {}, onNext = {}) }
        rule.onNodeWithText("Bấm hợp âm của số La Mã", substring = true).assertIsDisplayed()
        rule.onNodeWithContentDescription("Đô, C4").performScrollTo().performClick()
        rule.onNodeWithText("Kiểm tra").performScrollTo().performClick()
        rule.onNodeWithText("1/10 câu", substring = true).assertExists()
        rule.onNodeWithText("Gam:", substring = true).performScrollTo().assertIsDisplayed()
    }
}
