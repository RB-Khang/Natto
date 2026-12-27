package dev.natto.app

import android.app.Application
import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import android.content.Intent
import java.io.File

/** A crash report left by the last run shows a banner, in the app's language; Dismiss deletes it. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [34], qualifiers = "w360dp-h800dp-xhdpi")
class CrashBannerTest {
    private val app get() = ApplicationProvider.getApplicationContext<Application>()
    private val rule = createAndroidComposeRule<MainActivity>()

    @get:Rule val chain: RuleChain = RuleChain.outerRule(object : ExternalResource() {
        override fun before() = CrashLog.write(CrashLog.dir(app), "Natto test", "main", IllegalStateException("boom"))
    }).around(rule)

    private fun save(name: String) {
        rule.waitForIdle()
        val view = rule.activity.window.decorView
        val bmp = Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888)
        view.draw(android.graphics.Canvas(bmp))
        bmp.compress(Bitmap.CompressFormat.PNG, 100, File(File("build/staff-snapshots").apply { mkdirs() }, name).outputStream())
    }

    @Test fun shareAndDismiss() {
        rule.onNodeWithText("Lần trước Natto bị dừng đột ngột.").assertIsDisplayed()
        save("crash-banner-vi.png")
        rule.onNodeWithContentDescription("Đổi ngôn ngữ").performClick()
        rule.onNodeWithText("Natto stopped unexpectedly last time.").assertIsDisplayed()
        save("crash-banner-en.png")
        rule.onNodeWithText("Share").performClick()
        val sent = shadowOf(app).nextStartedActivity.getParcelableExtra(Intent.EXTRA_INTENT, Intent::class.java)!!
        assertTrue(sent.getStringExtra(Intent.EXTRA_TEXT)!!.contains("IllegalStateException: boom"))
        rule.onNodeWithText("Dismiss").performClick()
        rule.onNodeWithText("Natto stopped unexpectedly last time.").assertDoesNotExist()
        assertNull(CrashLog.pending(CrashLog.dir(app)))
        assertEquals(NattoApplication::class.java, app.javaClass)
        assertFalse(CrashLog.dir(app).startsWith(app.filesDir))      // not in the backup
    }
}
