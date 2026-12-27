# Natto

Android app that teaches ear players to read music: notes, rhythm, chords/arpeggios, modes,
sight-singing, on piano. For a common audience, not just the owner. Read PRODUCT.md for the owner's
decisions, **starting with the 2026-12-20 refocus** (no schedule, chapters with a finish line, no
pieces, no free play). `docs/design/` (F-*.dc.html, Natto-final.md) is the earlier design: its look
still holds, its structure (pieces, daily session, scheduler) does not. **v2 (2026-12-20):** the
theory base and layout in `docs/design/v2/` (CURRICULUM.md, LAYOUT.md, REVIEW.md; screens on the
design canvas page "V2"): 7 parts, 48 lessons, tabs Học · Luyện · Tra cứu. Part 8 (drums, 3 lessons)
added 2026-12-21, not in CURRICULUM.md.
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
  - `Chapters.kt` - `ReadingChapter` (8: landmarks treble, C4–G4, C4–C5, C4–A5, landmarks bass,
    E2–E4, groups of 4 treble/bass) with a `Goal` (rolling window, accuracy, avg ms), `GoalProgress`,
    `Chapters.nextNote` (weighted by misses, never the previous note), `nextGroup` (made-up figures:
    steps and small skips in range), `updateMisses`. Also TREBLE_/BASS_MELODY (`melody = true`).
  - `RhythmChapters.kt` - `RhythmChapter` (VALUES quiz, then 5 tapping chapters, each adding one
    thing: long notes → eighths → rests → dots/ties → 3/4; bars built from beat-sized cells),
    `Rhythms` (value questions + beat choices, `nextBar`, `metronome` with count-in (C7/G6 piano
    clicks), `barPhrase` = the bar as written), `gradeTapsWithLatency` (median offset of the taps,
    clamped −60..300 ms, taken out before grading: phone output delay is not a mistake), `Melodies`
    (two made-up bars, quarters/halves/eighth pairs, steps and small skips; `phrase` plays it back),
    `Course.ORDER` (16 chapter ids: notes, rhythm, melodies; `number`, `next`).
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
    `isRightKey` (keyboard answer by pitch class), `keyboardLow` (C4 / C3).
  - `Chords.kt` - `spelled` (letter steps + semitones), `Interval` (3 thứ/trưởng, 4, 5), `ChordQuality`
    (major/minor/dim, maj7/7/m7), `Chord` (spelled stacked 3rds, pitch classes, arpeggio classes),
    `ChordChapter` (5: intervals, qualities, find triads, find 7ths, arpeggios) + goals, `Chords`
    (roots C–B + B♭ E♭, `nextInterval`, `nextChord` per chapter, phrases), `ChordCourse.ORDER`.
  - `Tensions.kt` - `Tension` (9 ♭9 ♯9 11 ♯11 13 ♭13, `pulls`, `modeOn`), `voicing` (LH root + 7th,
    RH 3rd/5th, tension on top; 13/♭13 drop the 5th), `EarChapter` (10: sevenths, 9, 13, ♯11, 11 by
    A/B, smooth-or-pull and name-the-tension in a ii–V–I) untimed goals, `Ear` (questions, phrases,
    `twoFiveOne` with the top voice resolving by step), `EarCourse.ORDER`. `VoicingStyle` (TOP,
    UPPER = right hand rotated so the tension may sit inside, INVERSION = the 4 inversions) and
    `Texture` (block, rolled, broken, comp) per question: sevenths hear inversions, A/B mixes TOP and
    UPPER with any texture, ii–V–I keeps the tension on top (it must resolve) and varies the touch.
    Three `mix` chapters (EAR_MIX_AB / _PULL / _NAME, lesson 7.8) ask the same inside a band: the
    question carries a `Groove` and `keysInst` (piano or Rhodes); the keys go rootless (the bass has
    the root); A/B = 2 bars each (1 in the ballad), ii–V–I = 1+1+2 bars.
  - `Combo.kt` - the band: `Inst` (fixed channel per instrument, bank/preset in band.sf2; 0 = piano),
    `Layer` (BASS / DRUMS / PAD, switched off by channel with `Phrase.without`), `Groove` (SWING:
    walking bass + ride + comp on 1 and the swung "and" of 2; BALLAD 70 BPM: bass in halves,
    brushes, pad, rolled; STRAIGHT: electric bass, hat + side stick, pad, comp), `Combo.backing`
    (bass, drums, pad: guide tones 3 + 7 only, never the tension), `Combo.keysPart`.
  - `Drums.kt` - Part 8: `Drum` (kit piece → percussion-clef position, GM key, x head for cymbals:
    kick F4, floor tom A4, snare C5, toms D5/E5, ride F5, hi-hat G5, crash A5), `DrumBar` (one 4/4 bar
    on a 16th grid, written per beat at the coarsest value; `groove(kick, snare)` in eighths over hat
    eighths), `DrumChapter` (DRUM_BACKBEAT, DRUM_OFFBEAT: fixed groove lists), `Drums` (`phrase` on the
    standard kit, channel 7, count-in = side stick, `only` = what sounds; `grade` = per pad, one
    latency for both; `countOf` "1 · 3 · 3&"). `Clef.PERCUSSION` engraves with every stem up, no
    accidentals, x heads; `StaffNote.headMarks` colours single heads. Drills DRUM_MAP (8.1) and
    DRUM_COUNT (8.2) in `Drills.kt`; `Listen.drums` plays percussion notation on the kit.
  - `Lessons.kt` - the lesson model (`Txt` VI+EN, `Part`, `Band`, `Figure.Staff/Keys/Both`, `Listen`,
    `TryIt`, `Step`, `Lesson`), `Notation` (compact note tokens "[Am]A3+C4:h", "E4:q.~", "R:e", triplets
    "e3"; parse, score, play), `Lessons.parseChord`/`voiceChord`/`phrase`.
  - `lessons/P1.kt` … `P7.kt` - the lesson content as data (from CURRICULUM.md; written by agents,
    checked by `CurriculumTest`: both languages, 2–5 steps, links real, figures parse, whole bars,
    every built chapter the practice of exactly one lesson). `Curriculum.kt` = registry, `BUILT` and
    `PLANNED` chapter ids (planned drills show "Đang làm"), `MODE_NEW_*` ids for the Mode mới lessons.
  - `Theory.kt` - F-4: `TheoryChord` (piece 1's C G Am F at keyboard roots C4 G3 A3 F4: arpeggio,
    up-down + fingers, scale = chord tones 1 3 5 8 + fill-ins, thumb-under, `bridge` modes),
    `changedDegree`, immutable `PlayAlong` (next key lit, wrong keys counted); F-5: `ColourLesson`
    (Lydian/Mixolydian/Dorian/Phrygian on white-key roots F/G/D/E so the reference note is the one
    black key; vamp + reference chords, the vamp chord holding the colour note).
- `:app` (`dev.natto.app`) - portrait, light only.
  - `NattoApp.kt` - top bar (title + VI/EN switch, content description "Đổi ngôn ngữ") and the bottom
    navigation `Tab` (Học · Luyện · Tra cứu, drawn stroke icons in `res/drawable`).
  - `LearnUi.kt` - v2: `LearnHome` (route map → part → lesson → chapter), `MapScreen` (Tiếp tục card,
    parts in bands, "Nên học trước", start notes), `PartScreen` (lesson cards with practice chips,
    "dẫn tới"), `LessonScreen` (step dots, `StepView`: heading, text, `FigureView`, play buttons, Thử;
    last screen Thực hành; reaching it marks the lesson read), `ChapterHost` (any chapter by id),
    `PracticeHome` (Luyện: 5 groups, rows labelled by lesson), `LookupHome` (Modes ladder, chord → scale),
    `lessonDone` / `nextLesson` / `chapterDone`. The old per-axis homes (`ReadingHome`, `ChordsHome`,
    `EarHome`) are no longer tabs; `ChapterFrame` shows "Bài 3.2" and a "Lý thuyết · Bài 3.2" chip that
    opens the lesson in a bottom sheet.
  - `Strings.kt` - `S` enum with `vi` + `en` side by side (a missing translation is a compile error),
    `LocalLang`, `t(S)`. Switched in-app, not by the phone locale.
  - `Theme.kt` - `Ink` palette, Literata (variable, opsz 24) + Be Vietnam Pro, Material 3 light scheme.
  - `Screens.kt` - `Mode.label`.
  - `EarUi.kt` - Luyện tai: `EarHome` (7 chapters) and `EarChapterScreen` (plays on appear; replay,
    A / B alone; answer; how it was played; the chord on the keys with the tension lit; with/without;
    "Nghe rõ" = block with the tension on top; mode and resolution).
  - `LadderUi.kt` - Modes tab (F-6) + routing: root picker, Cùng gốc (degree chips: just-darkened note
    persimmon, altered grey, colour note underlined) / Cùng họ (the parent scale's 7 modes, notes);
    `ModeState` pill: Mới (has a Mode mới lesson, not heard yet) / Đã nghe / Để sau (Locrian); one
    line per row from 330 dp of row width, chips under the name below. Tap: a Mới colour → F-5, else
    Phòng mode. Shared: `noteName` (Si♭), `DegreeChip`, `StatePill`, `Segmented`, `ROOTS`.
  - `ColourUi.kt` - Mode mới (F-5): Nghe → Đổi nốt (A/B the vamp with the colour vs reference note,
    keyboard with the colour key lit and the reference black key grey, the chord that holds it) →
    Đặt tên (marks the mode met) → Phòng mode. No improvising. Each step starts at the top.
  - `ChordsUi.kt` - Hợp âm tab: `ChordsHome` (5 chapters via `ChapterRow`, then the explore page),
    `NameItScreen` (lit keys + heard → name the interval / quality, how it's built), `FindChordScreen`
    (chord name → toggle keys by pitch class → Kiểm tra), `ArpeggioScreen` (name → 1-3-5-8 unlit).
  - `TheoryUi.kt` - "Từ hợp âm sang gam" explore page (old F-4, no goal): chord tabs, arpeggio staff
    with fingers, scale = chord + fill-ins on the keyboard, bridge to modes, Chơi theo.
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
  - `State.kt` - `NattoState` v3 (language, landmark hint, chapters done, misses per note, modes met,
    lessons read, step per lesson, last lesson;
    a v1 file keeps its language/hint and turns "mode-X" cards into modes met) and `StateStore`:
    Compose state, saved to `filesDir/natto.json` after every change on one background thread, atomic
    (tmp + fsync + rename); an unreadable file goes to `.bad`. `LocalStore`; `StateStore(null)` = in memory.
  - `Keyboard.kt` - `PianoKeyboard` (C to C, 8 white keys filling the width, letters + Đô–Rê–Mi,
    black keys on top, each key a TalkBack button "Đô, C4" / "Đô thăng, C♯4"; `KeyMark` right / wrong /
    LIT / GHOST, `KeyDot` accent / dashed outline / ink dot, `labels` off for F-4's circles).
  - `ReadingUi.kt` - Đọc tab: `ReadingHome` (the 16 chapters of `Course` in three sections, done
    ticked, the next outlined), `ChapterFrame` (header, `GoalBar`, saves done once the goal is met,
    "Sang chương tiếp"), `ChapterScreen` (single notes auto-advance when right, a mistake waits for
    Nốt tiếp; groups and melodies read left to right, the real note tapped after each key; a melody
    is played back in time once read).
  - `DrumUi.kt` - `DrumTapScreen`: groove on the drum staff ("×2"), Kick pad left / Snare pad right
    (each sounds its drum via `Sound.tap(key, channel)`), app plays the hi-hat twice through at 80 BPM,
    heads green/persimmon per pad after a try, `DrumTimeline` lanes per pad. Luyện group "Trống".
  - `RhythmUi.kt` - `ValuesScreen` (a note/rest → 4 3 2 1½ 1 ½ beats, its name after answering) and
    `TapScreen` (bar on the middle line; Start → the pad counts down 4-3-2-1 with the clicks, then
    "Gõ!" with the beat number; taps timed by the touch event's uptime; graded per hit on the staff;
    Xem đáp án = count under the notes (`Rhythms.countLabels`, `StaffView(alignLabels)`) + the bar
    played with a playhead; `TapTimeline` = right hits vs your taps on a beat grid; Gõ lại, Ô tiếp).
  - `audio/Audio.kt` - `Tsf` (JNI to `cpp/natto_synth.c`: load, setPreset, noteOn/Off per channel,
    allOff, render with a mix flag), `NativeSynth` (core `Synth` on two fonts: channel 0 → piano,
    others → band; band rendered on top, then a soft clip above −1 dBFS), `Sound` (`nowPlaying`, play/stop/toggle, `tap` = one key over
    whatever plays, a vamp keeps looping), `SilentSound` (tests; records `played` and `taps`),
    `PianoEngine` (one render thread + AudioTrack, blocks when quiet; `MainActivity.onStop` stops it).
    Switching tab stops the sound. `Speaker` opens a new AudioTrack when a write fails, else the phrase
    shows as stopped. `fontFile` copies the fonts to **`noBackupFilesDir`: nothing big in `filesDir`**, as
    Android's backup (25 MB at most) then silently saves nothing, progress included.
  - `audio/AudioGuard.kt` (the same file in Miso: change both) - audio focus while a phrase plays; another
    app taking it or the headphones coming out = `stop()`. A single tapped key doesn't ask for it.
  - `CrashLog.kt` - as Miso's: `NattoApplication` writes the last crash to `noBackupFilesDir/last_crash.txt`;
    the next launch shows a banner (Chia sẻ / Bỏ qua). A native crash leaves no file.
  - Piano: FreePats "Upright Piano KW (small)" 2019-07-03, **CC0**, 9.0 MB, one preset; licences in
    `assets/licenses/`. Checked on the laptop with a C harness on the same tsf.h calls: D Dorian
    over a D2 drone peaks at −6.8 dBFS at −4 dB gain, voices end after release. NDK r27d + CMake
    3.22.1 as Miso; ABIs arm64-v8a + x86_64.
  - Band: `assets/sf2/band.sf2`, 6.0 MB, cut from Miso's GeneralUser GS v2.0.3 by
    `scripts/sf2_subset.py` (presets 0:4 Tine EP, 0:32 acoustic bass, 0:33 finger bass, 0:89 Warm
    Pad, kits 128:0 / 32 / 40; licence + README in `assets/licenses/`). Piano −4 dB, band −8 dB.
    Laptop harness (same tsf.h, both fonts, all 18 chapter × groove × keys cases): peaks −0.7 to
    −7.7 dBFS, keys and band about equal RMS (straight band ~3 dB over the Rhodes). APK 18.3 → 24.3 MB.
  - Vietnamese copy keeps hard-to-picture concepts in English (owner, 2026-12-20): the tab is "Modes",
    not "Bảng màu"; no colour metaphor in VI ("nốt đặc trưng" for the colour note, "Mode mới" for F-5).
  - Fonts in `res/font` (OFL; licences in `assets/licenses/`). Tests: Robolectric `AppTest`
    (`./gradlew :app:testDebugUnitTest`).

## Delivery
APKs go to **GitHub Releases** on the private repo RB-Khang/Natto (owner's choice, 2026-12-19: no
Google Drive, no Obtainium; tell the owner the link when a build is up). `scripts/release-apk.sh`
(clean tree only: pushes, runs the tests, builds the debug APK (memory-capped), creates a pre-release
`build-<date>-<commit>` with `Natto-<version>-<date>-<commit>.apk`). `--no-build` reuses the last APK.

## Look (from the final design)
Manuscript paper: ground #fbfaf7 / #f3f0ea, ink #1d1f24, secondary text #545862, hairlines
#e3dfd6 / #d9d4c9, one persimmon accent #a8401a (dark #7a2e10, tint #fbe6dc) for "what you are
looking at now", green #1f5a3c for done. Fonts: Literata (headings, notation captions) and
Be Vietnam Pro (UI). Touch targets ≥ 44 dp, nothing under 12 sp, no emoji.

## v2 build status (docs/design/v2/LAYOUT.md §8)
0.10.0: lesson engine, all 48 lessons as data (agents transcribed CURRICULUM.md + EN), map, part
pages, lesson screen with Thử and Thực hành, Luyện, Tra cứu, chapter ↔ lesson chip/sheet, State v3.
0.11.0: all 22 planned drills built (`Curriculum.PLANNED` is empty; the "Đang làm" path stays):
- `core/Drills.kt` - `Drill` (16: KEY_NAMES, INTERVALS_STAFF, CHORD_READ, INVERSIONS, FIND_SCALE,
  NAME_DEGREE, NAME_KEY, MAJOR_MINOR, FIND_NUMERAL, PROG_PLAY, EAR_CADENCE, CHORD_FOR_MELODY,
  NEAREST_VOICING, MODE_FROM_HOME, NAME_MODE, MODE_FOR_CHORD) making `ChoiceItem`s (chips, optional
  staff/keys figure and sound; `autoPlay` for ear drills) or `KeysItem`s (`KeyMode` ONE / CLASSES
  (multi-step for PROG_PLAY) / SEQUENCE (scales) / NEAREST (exact keys, movement ≤ least + 2)),
  `Diatonic` (chords + Roman numerals, major and minor incl. borrowed V7), `Names`. One app screen
  draws them all: `app/DrillUi.kt` `DrillScreen`. FIND_SCALE, FIND_NUMERAL, PROG_PLAY are shared by
  several lessons (`Curriculum.SHARED`).
- `ReadingChapter` adds ACCIDENTALS (1.7), KEY_READING (4.3, `keys` = signatures, `KeySignature.spell`),
  KEY_MELODY (4.6) and LEAD_SHEET (5.8: chord symbols, then the roots) from `MelodyGen`; these four are
  `Course.V2_ONLY` (not in the old Đọc list, so `Course.ORDER` stays 18).
- `RhythmChapter` adds TAP_SYNC (2 bars, a push tied over the barline) and TAP_SWING (swung
  off-beats at 2/3, demo swung, graded at the swung time): `bars`, `swing`, `gradeTapsAt`.
- `core/MelodyGen.kt` - melody generator v2 + `MelodyRules.validate` (CURRICULUM.md rules 1–14;
  10 000 seeds per level and every fixed lesson example validated in `MelodyGenTest`),
  `chordForMelody` (a bar whose strong beats fit exactly one of I / IV / V).
- Luyện lists every built chapter in lesson order (`Curriculum.PRACTICE_ORDER`, `practiceGroup`).
Snapshots: `drill-*.png`, `tap-sync.png`, `tap-swing.png`. Not phone-tested yet.
Owner decisions 2026-12-20: 3 tabs, no locks, English for terms without a good VI word, no
bright/dark metaphor, keep 5.7, add swing (2.8). Fixed Đô = C unanswered: kept.

## Build order (refocus 2026-12-20)
1. ✅ Core theory, staff engraving (Bravura), piano sound, on-screen keyboard, state on disk.
2. ✅ Đọc chapters 1–8 with finish lines (0.6.0). Snapshots: `read-home.png`, `read-groups.png`.
3. ✅ Rhythm chapters (values, tapping ×5) and melody chapters (0.7.0). Snapshots: `rhythm-tap.png`,
   `rhythm-values.png`, `read-melody.png`. Tap grading not yet tried on a phone. Not yet: tempo
   choice, tuplet brackets, grand staff, line wrapping.
4. ✅ Hợp âm chapters (0.8.0): intervals → qualities → find triads → find 7ths → arpeggios.
5. ✅ Luyện tai, tensions (0.9.0), piano only; ✅ inside a band (0.12.0: bass, drums, pad, Rhodes;
   layer switches). Dictation dropped (owner, 2026-12-21). No mic singing (owner).
6. Modes: ✅ ladder (F-6), Mode mới (F-5), Phòng mode (F-7); later "other scales exist" page.
7. ✅ Drums (0.13.0, Part 8): drum staff, read a groove, tap kick + snare on two pads, off-beats,
   half-time, fills. Snapshots `drum-tap.png`, `v2-lesson-8-3.png`, `drill-drum_*.png`. Not phone-tested.
`StaffSnapshotTest` renders PNGs to `app/build/staff-snapshots/` with Robolectric native graphics
(no device here): look at them after changing a screen or the engraving.
