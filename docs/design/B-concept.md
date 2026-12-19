# B — "A few minutes a day, every skill a little" (Mỗi ngày một ít)

**For:** people who play or write by ear (chords, pop progressions, comping) but can't read the staff or name what they hear. Phone first, piano-centred, light theme, VI primary with EN switch.

**Idea:** one short daily session (5 / 8 / 12 min) that interleaves all six skills as spaced-repetition cards, plus a map showing what is solid, learning, or about to be forgotten. Fluency over explanation: reading speed, tapping accuracy, naming a mode by ear in seconds.

## Structure

Six decks, each unlocking in order:
1. **Đọc note** – treble, then bass, ledger lines, key signatures.
2. **Nhịp điệu** – patterns they already play (straight 8ths, 3-3-2, ballad, half-time, 3/4, gospel stabs, ties, rests, triplets): read, then tap.
3. **Arpeggio & gam** – start from known chords (Am7 = A C E G) and *fill the gaps* to get the scale. A scale is "chord + in-between notes", which leads straight into modes.
4. **Mode** – below.
5. **Hai tay** – grand-staff LH/RH: bass note + chord, shells, simple ballad bars.
6. **Luyện tai** – chord quality → I–IV–V → pop loops → borrowed chords.

**Session:** due cards (each returns just before it would be forgotten) plus a few new ones, interleaved so the same skill rarely appears twice in a row. No self-rating: the next interval comes from correctness *and* speed. No streaks or points; the reward is the map filling in. **Bản đồ** has one tab per skill (Mới / Đang học / Vững / Sắp quên); **Tự tập** drills any deck freely.

## How modes are taught

A mode = **a scale you already know + one colour note**, heard over a tonic that stays put.

1. **Two homes first:** Ionian (major) and Aeolian (natural minor), built by filling gaps in I and i, played over a drone until solid.
2. **One neighbour at a time** on the brightness ladder (Lydian ♯4 · Ionian · Mixolydian ♭7 · Dorian ♮6 · Aeolian · Phrygian ♭2 · Locrian ♭2♭5); each step changes one note. Unlock: Mixolydian and Dorian (most common in pop/rock/ballads) → Lydian, Phrygian → Locrian, framed as "the scale over m7♭5", not a home.
3. **Every mode is a three-step drill**, each step its own spaced card:
   - **Hear it** over a drone: mode vs. its parent (Dorian vs. Aeolian). Two choices at first. Afterwards the phrase appears on the staff with the colour note marked by degree.
   - **Find the colour note** on the keyboard ("the 6th of D Dorian": tap B).
   - **Play it over the drone/vamp**; a MIDI keyboard lets the app check the colour note was played.
4. **The vamp links to songs they know:** Dorian = i–IV (Dm–G), Mixolydian = I–♭VII (C–B♭), Lydian = I–II (C–D), Phrygian = i–♭II (Em–F), Aeolian = i–♭VI–♭VII, rendered by Miso's band engine so modes are heard in a groove.
5. **Transpose late:** once solid on one tonic, cards move to other keys, which also drills key signatures.
6. **Later:** harmonic/melodic-minor modes the same way, tied to chords (V7♭9, 7♯11, 7alt).

## Ear training and Miso

Miso's `core` holds Clark's ported engine: chord parsing and qualities (`Chord.kt`, `Qualities.kt`), Roman numerals (`Roman.kt`), voicing presets with voice-leading (`Voicing.kt`: Close, Shells, Drop 2, Rootless, Quartal, UST), bass lines (`Bass.kt`), comping (`Comping.kt`), drum grooves (`Drums.kt`) and a SoundFont synth. Ear cards are generated from it: **chord quality** (Close first, then Shells, Drop 2), **Roman-numeral progressions** filled slot by slot with "bass only" and "slower", **mode vamps**, and **drum grooves** behind rhythm cards. Move theory + synth into a shared module rather than copying it.

## No piano vs. MIDI keyboard

- **Phone only (default):** one-octave on-screen answer keyboard (any octave accepted), a big tap pad, speaker/headphones. Every card works this way.
- **MIDI (USB/Bluetooth):** same cards; answers from real keys, taps timed from note-on, two-hand cards check both hands, mode cards accept free playing over the drone.

## v1 vs. later; risks

**v1:** treble + bass reading (key signatures to 2♯/2♭), 8 rhythm patterns in 4/4 and 3/4, triad and 7th arpeggios, Ionian/Aeolian/Dorian/Mixolydian, ear: chord quality + diatonic numerals in major, map, VI/EN.
**Later:** all keys, triplets/swing, the other modes, minor-scale modes, borrowed chords, MIDI two-hand cards, short ballad sight-reading.
**Risks:** spaced repetition can feel like chores (keep sessions short, no penalties); speed-based scheduling needs latency calibration; mode-by-ear is hard, so audio and two-choice design must be very good; interleaving slows early progress in any single skill and must be explained once.

## Screens

1. **B-1-hom-nay** – Today: session as six skill strips (review vs. new), length picker, Start, cards about to be forgotten, next mode unlock.
2. **B-2-doc-note** – Bass-clef speed reading (C3, F3, A2 lit, D3), per-note times, tip, answer keyboard.
3. **B-3-nhip** – 3-3-2 in 4/4 with counts, last tap round, ballad drums, tap pad.
4. **B-4-arpeggio-gam** – Am7 arpeggio A4–A5, fingering 1-2-3-4-1, keyboard with gap notes B, D, F → A Aeolian; F♯ → Dorian.
5. **B-5-mode-nghe-mau** – Mode "hear the colour": drone D, Dorian vs. Aeolian, phrase revealed with B (degree 6) marked, i–IV vamp.
6. **B-6-luyen-tai** – Four-chord loop in C, slots I · V · ? · ?, numeral pad, ear ladder.
7. **B-7-ban-do-mode** – Map, Mode tab: bright→dark ladder with colour note, vamp, and state.
