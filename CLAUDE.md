# Natto

Android app that teaches ear players to read music: notes, rhythm, arpeggios/scales/modes, ear
training, on piano. For a common audience, not just the owner. Read PRODUCT.md for the owner's
decisions and `docs/design/` for the final screens (`F-*.dc.html`) and `Natto-final.md`.
Vibe-coded like Tofu and Miso: keep it clean and tested, don't over-engineer.

## Stack
Same as Miso (`../miso`): Kotlin 2.0.21, AGP 8.7.3, Gradle 8.11.1 wrapper, Jetpack Compose
(BOM 2024.10.01, Material 3), compileSdk/targetSdk 35, minSdk 26, JVM 17, kotlinx-serialization.
Build with `export JAVA_HOME=$HOME/.local/opt/jdk-17.0.21+9` (as Tofu/Miso). No emulator or device
here: the app is compile-checked and unit-tested on the JVM; the owner tries APKs on the phone.

## Modules
- `:core` (`dev.natto.core`, pure Kotlin/JVM, tests run in seconds: `./gradlew :core:test`)
  - `Pitch.kt` - spelled pitches (letter + alter + octave; C4 = MIDI 60). Notation needs the
    spelling (F♯ vs G♭), never derive it from a MIDI number except `Pitch.sharpOf` for input.
  - `Staff.kt` - `Clef` (treble E4 / bass G2 on the bottom line), staff positions in half-spaces
    (0 = bottom line, 8 = top line), ledger lines, landmark notes for the "Tìm từ nốt mốc" hint.
  - `Modes.kt` - the 7 major-scale modes in ladder order (brightest → darkest, one note lowered per
    step), colour degree + reference mode, spelled `scale()`, `KeySignature` (incl. staff positions
    per clef), `modeChords()` (7th chords + Roman numerals), `characteristicPairs()` (Phòng mode:
    chord with the colour note vs its twin, e.g. Dorian IV7 F7 vs Aeolian iv7 Fm7).
  - `Rhythm.kt` - PPQ 48, `Duration` (dots, triplets), `TimeSig`, `Event` (rest, tie), `onsets`,
    `Patterns` (3-3-2 written plain and with ties, push, half-time, waltz, triplets), `gradeTaps`.
  - `Scheduler.kt` - cards, the review rule (PRODUCT.md), states Mới/Đang học/Vững/Sắp quên, `pick`.
- `:app` - not created yet (see build order).

## Look (from the final design)
Manuscript paper: ground #fbfaf7 / #f3f0ea, ink #1d1f24, secondary text #545862, hairlines
#e3dfd6 / #d9d4c9, one persimmon accent #a8401a (dark #7a2e10, tint #fbe6dc) for "what you are
looking at now", green #1f5a3c for done. Fonts: Literata (headings, notation captions) and
Be Vietnam Pro (UI). Touch targets ≥ 44 dp, nothing under 12 sp, no emoji.

## Build order
1. ✅ Core theory + scheduler (18 tests).
2. App shell: theme, bottom navigation (4 tabs), VI/EN strings, state on disk (JSON like Miso).
3. Staff renderer (Compose Canvas): clefs, notes, ledger lines, key signature, accidentals, rests,
   dots, ties, beams, triplets, chord symbols, highlight states. Biggest new piece; unit-test the
   layout maths in core (positions, spacing), draw in app.
4. On-screen keyboard (one octave + one, keys ≥ 44 dp) + sound: copy Miso's TinySoundFont JNI +
   AudioTrack engine (soundfont choice is an open question).
5. Screens F-1 … F-8 with real drills (note reading, tap rhythm, arpeggio, modes, ear rounds).
6. Piece 1 drafted by Claude → owner review; then pieces 2–6.
