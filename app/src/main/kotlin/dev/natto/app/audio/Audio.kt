package dev.natto.app.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Process
import android.util.Log
import dev.natto.core.Inst
import dev.natto.core.Phrase
import dev.natto.core.PlayNote
import dev.natto.core.PhrasePlayer
import dev.natto.core.Synth
import java.io.File
import java.util.concurrent.LinkedBlockingQueue
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

private const val TAG = "NattoAudio"

/**
 * TinySoundFont through JNI (`src/main/cpp/natto_synth.c`). Compile-checked only: JVM tests never
 * load the library. Check [available] before the first call.
 */
object Tsf {
    val available: Boolean by lazy {
        runCatching { System.loadLibrary("natto_synth") }.onFailure { Log.e(TAG, "no native synth", it) }.isSuccess
    }
    const val GAIN_DB = -4f
    /** The band under the piano (measured with the laptop harness, see CLAUDE.md). */
    const val BAND_GAIN_DB = -8f

    external fun load(path: String, sampleRate: Int, gainDb: Float): Long
    external fun close(handle: Long)
    external fun setPreset(handle: Long, channel: Int, bank: Int, preset: Int): Boolean
    external fun noteOn(handle: Long, channel: Int, key: Int, velocity: Int)
    external fun noteOff(handle: Long, channel: Int, key: Int)
    external fun allOff(handle: Long)
    external fun render(handle: Long, out: FloatArray, frames: Int, mix: Boolean)
    external fun activeVoices(handle: Long): Int
}

/**
 * Core's [Synth] on the two native fonts: channel 0 goes to the piano [h], every other channel to
 * the band [band] (0 = no band font: those notes are dropped). Both render into one buffer, then a
 * soft clip above −1 dBFS keeps a loud bar of the full band from cracking.
 */
internal class NativeSynth(private val h: Long, private val band: Long) : RingingSynth {
    override fun noteOn(midi: Int, velocity: Int, channel: Int) = Tsf.noteOn(if (channel == 0) h else band, channel, midi, velocity)
    override fun noteOff(midi: Int, channel: Int) = Tsf.noteOff(if (channel == 0) h else band, channel, midi)
    override fun allOff() { Tsf.allOff(h); Tsf.allOff(band) }
    override fun render(out: FloatArray, frames: Int) {
        Tsf.render(h, out, frames, false)
        if (band != 0L) { Tsf.render(band, out, frames, true); softClip(out, frames * 2) }
    }
    override fun voices(): Int = Tsf.activeVoices(h) + Tsf.activeVoices(band)
}

/** Leaves samples under [KNEE] alone and bends the rest smoothly towards 1.0. */
internal fun softClip(buf: FloatArray, n: Int) {
    for (i in 0 until n) {
        val x = buf[i]; val a = kotlin.math.abs(x)
        if (a > KNEE) buf[i] = kotlin.math.sign(x) * (KNEE + (1 - KNEE) * kotlin.math.tanh((a - KNEE) / (1 - KNEE)))
    }
}
private const val KNEE = 0.89f

/**
 * What the screens call to make sound. [nowPlaying] is the id of the phrase playing (a button
 * shows it as "stop"), null when quiet. A fake in tests (no native library under Robolectric).
 */
interface Sound {
    val nowPlaying: StateFlow<String?>
    fun play(id: String, phrase: Phrase)
    fun stop()
    /** Play, or stop if this id is already playing (one button toggles). */
    fun toggle(id: String, phrase: Phrase) { if (nowPlaying.value == id) stop() else play(id, phrase) }
    /** One key pressed on the on-screen keyboard (or a drum pad: [channel] 7 = the kit), on top of whatever plays (a vamp keeps looping). */
    fun tap(midi: Int, channel: Int = 0)
}

/** Silent stand-in: records what was asked (tests, or a phone where the synth can't load). */
class SilentSound : Sound {
    override val nowPlaying = MutableStateFlow<String?>(null)
    val played = mutableListOf<String>()
    override fun play(id: String, phrase: Phrase) { played += id; nowPlaying.value = id }
    override fun stop() { nowPlaying.value = null }
    val taps = mutableListOf<Int>()
    override fun tap(midi: Int, channel: Int) { taps += midi }
}

/** The synth the engine plays, with how many voices still sound (a fake in tests). */
internal interface RingingSynth : Synth { fun voices(): Int }

/** Where the sound goes: an [AudioTrack] on the phone, a fake in tests. */
internal interface Output {
    fun play()
    fun pause()
    /** Stereo samples, blocking; under 0 = failed. */
    fun write(buf: FloatArray, size: Int): Int
    fun release()
}

private class TrackOutput(rate: Int) : Output {
    private val track = AudioTrack.Builder()
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build())
        .setAudioFormat(AudioFormat.Builder().setSampleRate(rate).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).setEncoding(AudioFormat.ENCODING_PCM_FLOAT).build())
        .setBufferSizeInBytes(maxOf(AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_STEREO, AudioFormat.ENCODING_PCM_FLOAT), BLOCK * 8 * 4))
        .setTransferMode(AudioTrack.MODE_STREAM).build()
    override fun play() = track.play()
    override fun pause() { track.pause(); track.flush() }
    override fun write(buf: FloatArray, size: Int) = track.write(buf, 0, size, AudioTrack.WRITE_BLOCKING)
    override fun release() = track.release()
}

/**
 * The output, opened when first needed. A write can fail for good (headphones or Bluetooth coming and
 * going can kill a track): then a new one is opened and the block written again. [play] and [write]
 * return false when that didn't help either; the next [play] tries afresh.
 */
internal class Speaker(private val open: () -> Output) {
    private var out: Output? = null

    fun play(): Boolean = runCatching { (out ?: open().also { out = it }).play() }
        .onFailure { Log.e(TAG, "no output", it); drop() }.isSuccess

    fun write(buf: FloatArray, size: Int): Boolean {
        val w = (out ?: return false).write(buf, size)
        if (w >= 0) return true
        Log.e(TAG, "output write failed: $w")
        drop()
        if (play() && out!!.write(buf, size) >= 0) return true
        drop()
        return false
    }

    fun pause() { runCatching { out?.pause() }.onFailure { drop() } }

    private fun drop() { runCatching { out?.release() }; out = null }
}

/**
 * A soundfont from the assets as a file TSF can read, copied out once (again when an update changes it).
 * Outside the phone's backup, which takes 25 MB at most and would otherwise leave out everything,
 * the learner's progress too.
 */
internal fun fontFile(ctx: Context, name: String): File {
    val f = File(ctx.noBackupFilesDir, "sf2/$name")
    val size = ctx.assets.openFd("sf2/$name").use { it.length }
    if (!f.isFile || f.length() != size) {
        f.parentFile!!.mkdirs()
        val tmp = File(f.path + ".tmp")
        ctx.assets.open("sf2/$name").use { i -> tmp.outputStream().use { o -> i.copyTo(o) } }
        check(tmp.renameTo(f)) { "can't store $name" }
    }
    return f
}

/** Up to 0.13.1 the fonts were copied into the backed-up files: those copies go. */
internal fun dropOldFonts(ctx: Context) { File(ctx.filesDir, "sf2").deleteRecursively() }

private const val BLOCK = 256

/**
 * The piano: the CC0 FreePats "Upright Piano KW (small)" soundfont (assets/sf2/piano.sf2, 9 MB,
 * stored uncompressed), and the band (assets/sf2/band.sf2, 6.4 MB, a cut of GeneralUser GS),
 * each a file ([fontFile]) loaded by TSF; one render thread
 * feeding an AudioTrack (float, stereo, the device's native rate). The UI only posts commands;
 * synth and AudioTrack calls happen on the render thread, which blocks when nothing plays.
 * While a phrase plays, [AudioGuard] stops it when another app takes the sound (a single tapped
 * key doesn't ask for the focus).
 */
class PianoEngine internal constructor(
    private val ctx: Context,
    private val makeSynth: ((Int) -> RingingSynth?)?,
    private val open: (Int) -> Output,
) : Sound {
    constructor(ctx: Context) : this(ctx, null, ::TrackOutput)

    private val rate: Int = AudioTrack.getNativeOutputSampleRate(AudioManager.STREAM_MUSIC).takeIf { it in 8_000..192_000 } ?: 48_000
    private sealed interface Cmd
    private class Play(val phrase: Phrase, val number: Int) : Cmd
    private object Stop : Cmd
    private class Tap(val midi: Int, val channel: Int) : Cmd
    private val queue = LinkedBlockingQueue<Cmd>()
    override val nowPlaying = MutableStateFlow<String?>(null)

    private val guard = AudioGuard(ctx) { stop() }
    /** Counts Play and Stop as the UI asks for them: the end of an older phrase must not stop a newer one. */
    private var request = 0

    @Synchronized
    override fun play(id: String, phrase: Phrase) { nowPlaying.value = id; guard.start(); queue.put(Play(phrase, ++request)) }
    @Synchronized
    override fun stop() { request++; nowPlaying.value = null; guard.stop(); queue.put(Stop) }
    override fun tap(midi: Int, channel: Int) { queue.put(Tap(midi, channel)) }

    /** The render thread: phrase [number] is over (or can't be heard). */
    @Synchronized
    private fun ended(number: Int) { if (number == request) { nowPlaying.value = null; guard.stop() } }

    // Last: the thread reads the fields above as soon as it starts.
    private val thread = Thread({
        runCatching { loop() }.onFailure { Log.e(TAG, "audio thread stopped", it) }
        // No sound any more: nothing may show as playing.
        ended(synchronized(this) { request })
        while (true) (queue.take() as? Play)?.let { ended(it.number) }
    }, "natto-audio").apply { isDaemon = true; start() }

    /** The band font with every instrument on its channel; 0 if it won't load (the piano still plays). */
    private fun loadBand(): Long {
        val b = runCatching { Tsf.load(fontFile(ctx, "band.sf2").path, rate, Tsf.BAND_GAIN_DB) }.onFailure { Log.e(TAG, "band font", it) }.getOrDefault(0L)
        if (b == 0L) { Log.e(TAG, "band font did not load"); return 0L }
        Inst.BAND.forEach { Tsf.setPreset(b, it.channel, it.bank, it.preset) }
        return b
    }

    private fun native(): RingingSynth? {
        dropOldFonts(ctx)
        if (!Tsf.available) return null
        val h = Tsf.load(fontFile(ctx, "piano.sf2").path, rate, Tsf.GAIN_DB)
        if (h == 0L) { Log.e(TAG, "piano font did not load"); return null }
        return NativeSynth(h, loadBand())
    }

    private fun loop() {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
        val synth = (if (makeSynth != null) makeSynth.invoke(rate) else native()) ?: return
        val speaker = Speaker { open(rate) }
        val buf = FloatArray(BLOCK * 2)
        var player: PhrasePlayer? = null
        var playing = 0                            // the number of the phrase that plays
        val tapOffs = HashMap<Int, Int>()          // tapped key (channel * 128 + midi) → frames left before its note-off
        while (true) {
            val cmd = if (player == null) queue.take() else queue.poll()
            var heard = true
            when (cmd) {
                is Play -> { synth.allOff(); tapOffs.clear(); player = PhrasePlayer(cmd.phrase, synth, rate); playing = cmd.number; heard = speaker.play() }
                Stop -> player?.stop()
                is Tap -> {
                    if (player == null) {
                        // Nothing playing: the tap is its own one-note phrase (no id, so no button shows "stop").
                        player = PhrasePlayer(Phrase(listOf(PlayNote(cmd.midi, 0.0, TAP_BEATS, TAP_VEL, cmd.channel)), 60.0), synth, rate, rate)
                        heard = speaker.play()
                    } else {
                        synth.noteOff(cmd.midi, cmd.channel); synth.noteOn(cmd.midi, TAP_VEL, cmd.channel); tapOffs[cmd.channel * 128 + cmd.midi] = (rate * TAP_BEATS).toInt()
                    }
                }
                null -> {}
            }
            val p = player ?: continue
            if (tapOffs.isNotEmpty()) {
                val it = tapOffs.entries.iterator()
                while (it.hasNext()) { val e = it.next(); e.setValue(e.value - BLOCK); if (e.value <= 0) { synth.noteOff(e.key % 128, e.key / 128); it.remove() } }
            }
            p.render(buf, BLOCK)
            heard = heard && speaker.write(buf, BLOCK * 2)
            if (!heard) { synth.allOff(); tapOffs.clear() }
            if (!heard || p.done && synth.voices() == 0 && tapOffs.isEmpty() || p.done && cmd == Stop) {
                // Let a stop ring out briefly through the release, then go quiet.
                if (heard) repeat(8) { synth.render(buf, BLOCK); speaker.write(buf, BLOCK * 2) }
                speaker.pause()
                player = null
                ended(playing)
            }
        }
    }

    private companion object { const val TAP_BEATS = 1.2; const val TAP_VEL = 92 }
}
