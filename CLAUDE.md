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
  - `Scheduler.kt` - cards, the review rule (PRODUCT.md), states Mới/Đang học/Vững/Sắp quên, `pick`,
    `record` (one answer into a card list, creating the card if new).
  - `Phrase.kt` - `PlayNote`/`Phrase` (beats at a tempo, optional loop), `schedule` (sample-accurate
    events, offs before ons), `Synth` interface, `PhrasePlayer` (splits blocks at events, loops with an
    all-off at the loop point, `done` after the release tail). Tested with a fake synth.
  - `Sounds.kt` - `ModeUses` (per mode: vamps as degrees, where it's used, how to play; Locrian =
    later in v1; styles only, never song titles) and `Sounds` builders: `voicing` (root C2–B2, the rest
    above G3), `chord`, `scaleOverDrone`, `colourCompare` (reference figure, then the mode's), `vamp`.
  - `StaffLayout.kt` - `StaffNote`/`Score` (clef, key, optional time sig, notes/rests/chords, marks,
    labels, chord symbols) and `Engraver.layout` → `LaidOut` in staff spaces: stems (down from the
    middle line; chord/beam group by average; 7 positions long), accidentals vs key signature and
    earlier ones in the bar (barline resets), beams for 8ths/16ths within one beat, flags otherwise,
    ledger lines, spacing by note value (+ room for an accidental), barlines.
  - `Reading.kt` - the note-reading drill: ranges (treble C4–A5, bass E2–E4 naturals), `next` (never
    the same note twice), landmark hint (`Clef.nearestLandmark`), `score` (ghost landmark + the note),
    `isRightKey` (keyboard answer by pitch class), `cardId` ("note-TREBLE-E4"), `keyboardLow` (C4 / C3).
  - `Pieces.kt` - the six v1 pieces' catalogue (title, style, tonic + mode, meter, what each unlocks).
  - `Theory.kt` - F-4: `TheoryChord` (piece 1's C G Am F at keyboard roots C4 G3 A3 F4: arpeggio,
    up-down + fingers, scale = chord tones 1 3 5 8 + fill-ins, thumb-under, `bridge` modes),
    `changedDegree`, immutable `PlayAlong` (next key lit, wrong keys counted); F-5: `ColourLesson`
    (Lydian/Mixolydian/Dorian/Phrygian on white-key roots F/G/D/E so the reference note is the one
    black key; vamp + reference chords, the vamp chord holding the colour note, card "mode-DORIAN").
- `:app` (`dev.natto.app`) - portrait, light only.
  - `NattoApp.kt` - top bar (title + VI/EN switch, content description "Đổi ngôn ngữ") and the bottom
    navigation `Tab` (Hôm nay · Bài nhạc · Modes · Luyện tai, drawn stroke icons in `res/drawable`).
  - `Strings.kt` - `S` enum with `vi` + `en` side by side (a missing translation is a compile error),
    `LocalLang`, `t(S)`. Switched in-app, not by the phone locale.
  - `Theme.kt` - `Ink` palette, Literata (variable, opsz 24) + Be Vietnam Pro, Material 3 light scheme.
  - `Screens.kt` - Today (5/8/12 picker, current piece + 4 passes, Ôn lại, ear round), Pieces (from
    `Pieces.ALL`), Ear (placeholder).
  - `LadderUi.kt` - Modes tab (F-6) + routing: root picker, Cùng gốc (degree chips: just-darkened note
    persimmon, altered grey, colour note underlined) / Cùng họ (the parent scale's 7 modes, notes);
    state pill from the mode's colour card (Mới / Đang học / Vững / Sắp quên; Locrian Để sau); one
    line per row from 330 dp of row width, chips under the name below. Tap: a Mới colour → F-5, else
    Phòng mode. Shared: `noteName` (Si♭), `DegreeChip`, `StatePill`, `Segmented`, `ROOTS`.
  - `ColourUi.kt` - Mode mới (F-5): Nghe → Đổi nốt (A/B the vamp with the colour vs reference note,
    keyboard with the colour key lit and the reference black key grey, the chord that holds it) →
    Đặt tên → Dùng (improvise, keys tap over the looping vamp, colour hits counted) → Gặp lại (card
    recorded). Each step starts scrolled to the top; "Bỏ qua, vào Phòng mode" before the name.
  - `TheoryUi.kt` - Lý thuyết (F-4), from the piece 1 card (Hôm nay, Bài nhạc): chord tabs (plays
    block then broken), arpeggio on a staff with fingers, keyboard with degree circles (filled = chord,
    dashed = fill-in) + RH fingering, bridge rows (tap = scale over drone), Nghe cả vòng, Chơi theo
    (lights the arpeggio key by key; done = "arp-G" ARPEGGIO card, fast under 6 s).
  - `ModesUi.kt` - Phòng mode (F-7) per mode (root chips; hear it; colour note vs its reference; the 7 chords with an
    orange dot on those holding the colour note, tap to hear; the scale on a staff with its key
    signature, colour note in persimmon, degrees under it; signature chord vs its twin (only the
    chords of the main vamp); where
    it's used, how to play, looping vamps). `PlayButton` toggles play/stop; `LocalSound`.
  - `StaffView.kt` - draws a `LaidOut` on a Canvas with **Bravura** (SMuFL music font, OFL,
    `res/font/bravura.otf`): clefs, key/time signatures, noteheads, accidentals, rests, dots, stems,
    flags, beams, ties, ledger lines, chord symbols, labels; marks coloured (CURRENT/COLOUR
    persimmon, RIGHT green, GHOST faint). Glyphs placed by their baseline (`firstBaseline`).
    `contentDescription` describes the staff for TalkBack.
  - `State.kt` - `NattoState` (language, session minutes, reading clef + hint, scheduler cards;
    enums kept as names) and `StateStore`: Compose state, saved to `filesDir/natto.json` after every
    change on one background thread, atomic (tmp + rename); an unreadable file goes to `.bad` and
    Natto starts fresh. `LocalStore`; `StateStore(null)` = in memory (tests, default).
  - `Keyboard.kt` - `PianoKeyboard` (C to C, 8 white keys filling the width, letters + Đô–Rê–Mi,
    black keys on top, each key a TalkBack button "Đô, C4" / "Đô thăng, C♯4"; `KeyMark` right / wrong /
    LIT / GHOST, `KeyDot` accent / dashed outline / ink dot, `labels` off for F-4's circles).
  - `ReadingUi.kt` - Đọc note (opened from Hôm nay): clef chips, landmark-hint switch (both saved),
    the staff, the keyboard to answer (any octave counts), the note played at its real height after
    answering, then keys just play; each answer is a scheduler card (fast = under Skill.NOTE's 2.5 s).
    Hôm nay's Ôn lại shows how many cards are due and the count per state.
  - `audio/Audio.kt` - `Tsf` (JNI to `cpp/natto_synth.c`: load, noteOn/Off, allOff, render),
    `NativeSynth` (core `Synth`), `Sound` (`nowPlaying`, play/stop/toggle, `tap` = one key over
    whatever plays, a vamp keeps looping), `SilentSound` (tests; records `played` and `taps`),
    `PianoEngine` (copies `assets/sf2/piano.sf2` to filesDir, one render thread + AudioTrack,
    blocks when quiet; `MainActivity.onStop` stops it). Switching tab stops the sound.
  - Piano: FreePats "Upright Piano KW (small)" 2019-07-03, **CC0**, 9.0 MB, one preset; licences in
    `assets/licenses/`. Checked on the laptop with a C harness on the same tsf.h calls: D Dorian
    over a D2 drone peaks at −6.8 dBFS at −4 dB gain, voices end after release. NDK r27d + CMake
    3.22.1 as Miso; ABIs arm64-v8a + x86_64.
  - Vietnamese copy keeps hard-to-picture concepts in English (owner, 2026-12-20): the tab is "Modes",
    not "Bảng màu"; no colour metaphor in VI ("nốt đặc trưng" for the colour note, "Mode mới" for F-5).
  - Fonts in `res/font` (OFL; licences in `assets/licenses/`). Tests: Robolectric `AppTest`
    (`./gradlew :app:testDebugUnitTest`).

## Delivery
APKs go to **GitHub Releases** on the private repo RB-Khang/Natto (owner's choice, 2026-12-19: no
Google Drive, no Obtainium; tell the owner the link when a build is up). `scripts/release-apk.sh`
(clean tree only: pushes, runs the tests, builds the debug APK, creates a pre-release
`build-<date>-<commit>` with `Natto-<version>-<date>-<commit>.apk`). `--no-build` reuses the last APK.

## Look (from the final design)
Manuscript paper: ground #fbfaf7 / #f3f0ea, ink #1d1f24, secondary text #545862, hairlines
#e3dfd6 / #d9d4c9, one persimmon accent #a8401a (dark #7a2e10, tint #fbe6dc) for "what you are
looking at now", green #1f5a3c for done. Fonts: Literata (headings, notation captions) and
Be Vietnam Pro (UI). Touch targets ≥ 44 dp, nothing under 12 sp, no emoji.

## Build order
1. ✅ Core theory + scheduler (18 tests).
2. ✅ App shell: theme, bottom navigation (4 tabs), VI/EN strings, state on disk (0.4.0).
3. ✅ Staff renderer (layout in core, 7 tests; Bravura drawing in app) + the note-reading drill and
   the staff in Phòng mode. Not yet: tuplet brackets (triplets draw as plain notes), grand staff,
   multi-line wrapping. `StaffSnapshotTest` renders PNGs to `app/build/staff-snapshots/` with
   Robolectric native graphics (no device here): look at them after changing the engraving.
4. ✅ Sound (piano, PhrasePlayer, Phòng mode playable) and the on-screen keyboard (0.4.0; used in
   Đọc note; `keyboard-360.png` snapshot).
5. Screens F-1 … F-8 with real drills. Done: F-4 Lý thuyết, F-5 Mode mới, F-6 Modes, F-7 Phòng
   mode (0.5.0); F-2 = single notes only. To do: F-1 session (owner's schedule decides it), F-2 on a
   piece's melody, F-3 Nhịp, F-8 Luyện tai. Snapshots: `f4-theory.png`, `f5-colour.png`, `f6-ladder*.png`.
6. Piece 1 drafted by Claude → owner review; then pieces 2–6.
