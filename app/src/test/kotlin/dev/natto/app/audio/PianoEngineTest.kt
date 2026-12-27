package dev.natto.app.audio

import android.app.Application
import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import dev.natto.core.Phrase
import dev.natto.core.PlayNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

/** The render thread with a silent synth: a dead output, other apps' sound, where the fonts are kept. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PianoEngineTest {
    private val app: Application get() = ApplicationProvider.getApplicationContext()
    private val audio get() = shadowOf(app.getSystemService(Context.AUDIO_SERVICE) as AudioManager)
    private val vamp = Phrase(listOf(PlayNote(48, 0.0, 1.0)), loopBeats = 2.0)
    private val once = Phrase(listOf(PlayNote(48, 0.0, 0.1)))

    private class Quiet : RingingSynth {
        override fun noteOn(midi: Int, velocity: Int, channel: Int) {}
        override fun noteOff(midi: Int, channel: Int) {}
        override fun allOff() {}
        override fun render(out: FloatArray, frames: Int) { out.fill(0f, 0, frames * 2) }
        override fun voices() = 0
    }

    /** Takes [good] blocks, then fails for good, as a dead AudioTrack does. */
    private class Fake(private val good: Int, val written: AtomicInteger = AtomicInteger()) : Output {
        @Volatile var released = false
        override fun play() {}
        override fun pause() {}
        override fun write(buf: FloatArray, size: Int): Int {
            if (written.get() >= good) return AudioManager.ERROR_DEAD_OBJECT
            Thread.sleep(0, 50_000)
            written.incrementAndGet()
            return size
        }
        override fun release() { released = true }
    }

    private fun engine(vararg outputs: Fake): Pair<PianoEngine, AtomicInteger> {
        val opened = AtomicInteger()
        return PianoEngine(app, { Quiet() }) { outputs.getOrElse(opened.getAndIncrement()) { Fake(0) } } to opened
    }

    private fun until(what: String, done: () -> Boolean) {
        val end = System.currentTimeMillis() + 5_000
        while (!done()) { assertTrue(what, System.currentTimeMillis() < end); Thread.sleep(2) }
    }

    @Test fun aDeadOutputIsOpenedAgainAndTheVampGoesOn() {
        val dead = Fake(20); val next = Fake(Int.MAX_VALUE)
        val (e, opened) = engine(dead, next)
        e.play("vamp", vamp)
        until("the second output plays") { next.written.get() > 50 }
        assertEquals("vamp", e.nowPlaying.value)
        assertTrue(dead.released)
        assertEquals(2, opened.get())
        e.stop()
    }

    @Test fun whenNoOutputWorksTheVampShowsAsStopped() {
        val (e, opened) = engine(Fake(20), Fake(0), Fake(Int.MAX_VALUE))
        e.play("vamp", vamp)
        until("shown as stopped") { e.nowPlaying.value == null }
        assertNotNull(audio.lastAbandonedAudioFocusRequest)
        e.play("vamp", vamp)                               // the next Play tries afresh
        until("a third output") { opened.get() == 3 }
        assertEquals("vamp", e.nowPlaying.value)
        e.stop()
    }

    @Test fun withoutASynthNothingShowsAsPlaying() {
        val e = PianoEngine(app, { error("no font") }) { Fake(0) }
        e.play("a", once)
        until("shown as stopped") { e.nowPlaying.value == null }
    }

    @Test fun anotherAppOrTheHeadphonesOutStopTheVamp() {
        val (e, _) = engine(Fake(Int.MAX_VALUE))
        e.tap(60)
        assertNull("a tapped key leaves other apps' music alone", audio.lastAudioFocusRequest)
        fun focus(change: Int) {
            audio.lastAudioFocusRequest.listener.onAudioFocusChange(change)
            shadowOf(Looper.getMainLooper()).idle()
        }
        e.play("vamp", vamp)
        focus(AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK)
        assertEquals("vamp", e.nowPlaying.value)
        focus(AudioManager.AUDIOFOCUS_LOSS)
        assertNull(e.nowPlaying.value)
        e.play("vamp", vamp)
        app.sendBroadcast(Intent(AudioManager.ACTION_AUDIO_BECOMING_NOISY))
        shadowOf(Looper.getMainLooper()).idle()
        assertNull(e.nowPlaying.value)
    }

    @Test fun aPhraseThatEndsGivesTheSoundBack() {
        val (e, _) = engine(Fake(Int.MAX_VALUE))
        e.play("chord", once)
        until("ended") { e.nowPlaying.value == null && audio.lastAbandonedAudioFocusRequest != null }
    }

    @Test fun theFontsStayOutOfTheBackupAndTheOldCopyGoes() {
        val old = File(app.filesDir, "sf2/piano.sf2").apply { parentFile!!.mkdirs(); writeText("old") }
        dropOldFonts(app)
        assertFalse(old.exists())
        val f = fontFile(app, "band.sf2")
        assertTrue(f.path, f.startsWith(app.noBackupFilesDir))
        assertTrue(f.length() > 1_000_000)
        assertFalse(File(app.filesDir, "sf2").exists())
    }
}
