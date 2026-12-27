package dev.natto.core

import kotlin.math.roundToLong

/**
 * One note to play: MIDI key, start and length in beats (quarter notes), velocity 1..127, and the
 * instrument's [channel] (0 = piano; the band's channels are [Inst]).
 */
data class PlayNote(val midi: Int, val start: Double, val length: Double, val velocity: Int = 90, val channel: Int = 0)

/**
 * Something the app plays: notes in beats at a tempo. [loopBeats] > 0 = loop the phrase every that
 * many beats (a vamp), else play once. Built by [Sounds]; turned into sample-accurate events by
 * [schedule] and played by [PhrasePlayer].
 */
data class Phrase(val notes: List<PlayNote>, val bpm: Double = 92.0, val loopBeats: Double = 0.0) {
    val endBeats: Double get() = notes.maxOfOrNull { it.start + it.length } ?: 0.0
    /** The same phrase with some instruments silent (the mix's layer switches). */
    fun without(channels: Set<Int>): Phrase = if (channels.isEmpty()) this else copy(notes = notes.filter { it.channel !in channels })
}

/** A synth event at a sample position. `on` false = note off. */
data class NoteEvent(val sample: Long, val on: Boolean, val midi: Int, val velocity: Int, val channel: Int = 0)

/**
 * The phrase's events in samples at [sampleRate], time-ordered; at one sample note-offs come before
 * note-ons (a repeated key restarts cleanly). Note-offs past a loop's end are kept at the end.
 */
fun schedule(p: Phrase, sampleRate: Int): List<NoteEvent> {
    val perBeat = sampleRate * 60.0 / p.bpm
    fun at(beats: Double) = (beats * perBeat).roundToLong()
    return p.notes.flatMap { n ->
        listOf(NoteEvent(at(n.start), true, n.midi, n.velocity, n.channel), NoteEvent(at(n.start + n.length), false, n.midi, 0, n.channel))
    }.sortedWith(compareBy<NoteEvent> { it.sample }.thenBy { it.on })
}

/** The synth the player drives (native TinySoundFont on the phone, a fake in tests). */
interface Synth {
    fun noteOn(midi: Int, velocity: Int, channel: Int = 0)
    fun noteOff(midi: Int, channel: Int = 0)
    fun allOff()
    /** Render [frames] stereo frames into out[0 until 2*frames] (overwrite). */
    fun render(out: FloatArray, frames: Int)
}

/**
 * Plays one phrase on a [Synth], sample-accurately: each block is split at every event, so note
 * timing never depends on the block size. A looping phrase restarts at [Phrase.loopBeats]
 * (all voices released first). After the last note-off it keeps rendering the release tail;
 * [done] turns true once [tailFrames] of tail have played.
 */
class PhrasePlayer(phrase: Phrase, private val synth: Synth, private val sampleRate: Int, private val tailFrames: Int = sampleRate * 2) {
    private val events = schedule(phrase, sampleRate)
    private val loopLen: Long = if (phrase.loopBeats > 0) (phrase.loopBeats * sampleRate * 60.0 / phrase.bpm).roundToLong() else 0L
    private val end: Long = events.lastOrNull()?.sample ?: 0L
    private var pos = 0L
    private var next = 0
    private var tail = 0
    private var tmp = FloatArray(0)            // kept between blocks: the audio thread shouldn't allocate

    var done = false; private set

    fun render(out: FloatArray, frames: Int) {
        var written = 0
        if (tmp.size < frames * 2) tmp = FloatArray(frames * 2)
        while (written < frames) {
            if (loopLen > 0 && pos >= loopLen) { synth.allOff(); pos = 0; next = 0 }
            while (next < events.size && events[next].sample <= pos && (loopLen == 0L || events[next].sample < loopLen)) {
                val e = events[next++]
                if (e.on) synth.noteOn(e.midi, e.velocity, e.channel) else synth.noteOff(e.midi, e.channel)
            }
            val nextAt = events.getOrNull(next)?.sample?.let { if (loopLen > 0) minOf(it, loopLen) else it }
                ?: if (loopLen > 0) loopLen else Long.MAX_VALUE
            val n = minOf((frames - written).toLong(), (nextAt - pos).coerceAtLeast(1)).toInt()
            synth.render(tmp, n)
            System.arraycopy(tmp, 0, out, written * 2, n * 2)
            written += n; pos += n
            if (loopLen == 0L && pos > end) { tail += n; if (tail >= tailFrames) done = true }
        }
    }

    fun stop() { synth.allOff(); done = true }
}
