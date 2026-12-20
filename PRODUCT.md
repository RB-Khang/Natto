# Natto: product decisions

Natto teaches people who **play piano by ear but cannot read notes** to read notation, play common
rhythm patterns, understand arpeggios, scales and modes, and train their ear. Every lesson starts
from a sound the learner can already play; how it is written and what it is called come after.
It is a sibling of Tofu (vocal editor) and Miso (band arranger), but **not a personal app**: it is for
a common audience.

## Decided by the owner (2026-12-19)

- **Android native**: Kotlin + Jetpack Compose, light theme only, portrait.
- **Audience**: ear players who can't read yet. Teach from what they know; never childish.
- **Bilingual**: Vietnamese + English from the start (VI is the primary language of the design).
- **Design**: three independent designs were compared (canvas
  https://claude.ai/artifact/QwiVGahr1r8pKbYSynRpRZ). Design A, "from your ears to the page", won
  and was merged with B's scheduler and map states and C's landmark hint, Phòng mode and A/B replay.
  Final screens and notes: `docs/design/` (F-1 … F-8 `.dc.html`, `Natto-final.md`, `VERDICT.md`).
- **Name**: Natto.
- **No link to Miso for now**: no "send to Miso", no shared module, no export. Code Natto needs from
  Miso (chords, voicings, bass, the SoundFont player) is copied and adapted.
- **MIDI keyboard input: later** (device hassle). v1 = the on-screen keyboard and the phone's
  speaker/headphones; a real piano is optional and needs no connection.
- **Small soundfont** (owner, 2026-12-19): a redistributable piano + bass + small drum kit, ~5–10 MB,
  not Miso's 32 MB GeneralUser GS.
- **The six v1 pieces are original: Claude drafts them** (notation + MIDI from a short brief), and the
  owner, a working musician, reviews and approves each one.

## Structure (from `docs/design/Natto-final.md`)

Bottom navigation: **Hôm nay · Bài nhạc · Modes · Luyện tai**.
- Hôm nay: 5 / 8 / 12-minute session = one pass of the current piece + Ôn lại (scheduler) + an ear round.
- Bài nhạc: six pieces, each in four passes, ear first: Nghe & chơi → Nhịp → Đọc → Lý thuyết.
- Modes: hear it first → the bright-to-dark ladder with states → Phòng mode (the chords a
  mode makes, the characteristic chord against its twin, vamps).
- Luyện tai: mode-or-parent, progressions (Roman numerals), chord quality, bass note; A/B replay
  after a wrong answer; hints never give the answer away.

## Scheduler

Correct + fast ×2.5, correct + slow ×1.2, first correct = 1 day, wrong = tomorrow in another key.
Vững at ≥ 14 days, Sắp quên when overdue by more than half the interval (picked first). No
self-rating, no streaks, no points. Implemented in `core/Scheduler.kt`.

## v1 pieces

| # | Title | Style | Key / meter | Unlocks |
|---|---|---|---|---|
| 1 | Ô cửa sổ tầng ba | Pop ballad | C major, 4/4 | Treble C4–A4, quarters/halves, 3-3-2, dots + ties, C/G/Am/F arpeggios, I–V–vi–IV, Ionian |
| 2 | Mưa tháng Sáu | Pop | A minor, 4/4 | Bass clef LH, eighths, rests, i–♭VI–♭VII, Aeolian |
| 3 | Đèn đường | Rock | G, 4/4 | Key signature (F♯), F♮ as the Mixolydian colour, I–♭VII–IV |
| 4 | Chiều thứ bảy | Soul vamp | D Dorian, 4/4 | 16ths, syncopation, Dorian, entry to Phòng mode |
| 5 | Valse cho bà | Waltz | F, 3/4 | 3/4, dotted halves, B♭, inversions, the bass note under a chord |
| 6 | Đường về | Half-time ballad | D, 4/4 | Two hands, ledger lines in both clefs, triplets, half-time, ii–V |

Lydian and Phrygian open as vamps in Phòng mode once piece 4 starts; Locrian is "Để sau" in v1.

## Refocus (owner, 2026-12-20): supersedes the structure, scheduler and pieces below

- **No schedule.** Music becomes instinct through long listening, not a little each day; daily
  doses with no end make learners give up. Chapters with a clear finish line instead (a rolling
  window: e.g. last 20 notes ≥ 90 % right, under 2.5 s a note). The only "review" left: notes the
  learner misses come up more often. No session length, no due cards, no Mới/Đang học/Vững/Sắp quên.
- **Three things only:** (1) reading: single notes → groups → melodies, rhythm and beat structure,
  drums later (optional); (2) chord construction → arpeggios, then modes and what they're for: the
  aim is a *feeling* that they exist, not every scale; (3) ear training = sight-singing (xướng âm).
- **No free play on the phone.** The keyboard answers and shows where a chord's notes are; that is
  enough. Focus on arpeggios. F-5's improvise step is gone.
- **The six original pieces are dropped.** Copyright limits make real repertoire pointless, and
  made-up examples inside each lesson go straight to the point.
- Tabs: **Đọc · Hợp âm · Modes · Luyện tai**. Build order: reading chapters (0.6.0) → rhythm and
  melodies → chords (construction, find on the keyboard, arpeggio) → sight-singing → drums.

## Luyện tai plan (owner, 2026-12-20)

- **No singing into the mic.** The goal is hearing right and understanding, not vocal pitch.
- **Tensions first** (9, 11, 13, alt: what many players want and no resource teaches well). Each is
  heard as one colour note on a known 7th chord: A/B with and without it, then in a ii–V–I where
  the dominant's tension resolves (the pull is how alterations are recognised); linked to modes
  (♯11 Lydian, 11 Dorian, 13 Mixolydian). Categories (smooth 9/13 vs pulling ♭9/♯9/♭13) before names.
- **Later:** the same questions inside a mix (bass, e-piano/pad, drums, layers that can be muted):
  a bigger soundfont is fine if playback stays smooth. Then basic dictation (hear → pick the staff).

## Decided 2026-12-20

- **Vietnamese copy keeps hard-to-picture concepts in English.** The modes tab is "Modes" (not
  "Bảng màu": a beginner reads the colour metaphor literally). No colour metaphor in VI: the colour
  note is "nốt đặc trưng", F-5 is "Mode mới".

## Still open (ask the owner)

1. Ear rounds: piano only in v1, or also bass/pad?
2. Vietnamese terms: "nốt đen chấm dôi", "móc nối" (tie), Đô–Rê–Mi beside C–D–E?

## Later

MIDI input, landscape two-hand reading, melodic/harmonic-minor modes, gospel and 6/8 pieces,
a Miso link if ever.
