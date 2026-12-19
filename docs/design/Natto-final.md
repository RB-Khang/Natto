# Natto: final design

**Natto** is an Android app (Kotlin + Compose, light theme only, VI + EN) for people who play piano by ear
and cannot read notes yet. Every lesson starts from a sound the learner already plays, then shows how it is
written and named. Look: A's "manuscript paper" (warm paper, ink notation, one persimmon accent for
what the learner is looking at now). Grafts: B's scheduler and map states, C's landmark hint, Phòng
mode and A/B replay.

## Structure

Bottom navigation: **Hôm nay · Bài nhạc · Bảng màu · Luyện tai**.

- **Hôm nay (F-1):** 5 / 8 / 12-minute picker; one piece pass, an **Ôn lại** card from the scheduler,
  one ear round. Stop after any part.
- **Bài nhạc:** six pieces, four passes each: *Nghe & chơi* → *Nhịp* (F-3: tap → dots → ties) →
  *Đọc* (F-2: the piece's melody, landmark hint) → *Lý thuyết* (F-4: arpeggio → "chord + fill-in notes"
  → bridge to modes).
- **Bảng màu:** F-5 hear first (vamp + drone, toggle one note, find it in a chord you play, then
  the name); F-6 bright-to-dark ladder with Mới / Đang học / Vững / Sắp quên per row; F-7 Phòng mode
  (7 chords, dots on chords holding the colour note, characteristic chord vs. twin, 3 vamps, "left
  hand holds the vamp, right hand lands the colour note").
- **Luyện tai (F-8):** mode-or-parent (two-choice entry step), progressions, chord quality, bass.
  Wrong answer → A/B replay, back tomorrow in another key. "Chỉ bass" / "chậm lại". Hints never name
  a piece.

## Scheduler rule

Every drillable item is a card with an interval. A correct, fast answer (under that skill's target time) multiplies the interval by about
2.5. A correct but slow answer multiplies it by about 1.2. A wrong answer resets it to the next day and
switches the item to another key or register. The learner never rates themselves, and there are no
streaks or points.

A card is **Vững** (solid) when its interval is 14 days or more. It is **Sắp quên** (about to be
forgotten) when it is overdue by more than half its interval. Sắp quên cards are picked first for Ôn lại.

## v1 pieces

Original, 8–16 bars, with backing. **Decided (owner):** Claude drafts all six as notation + MIDI from
a brief (style, key, meter, required skills); the owner reviews, fixes and approves each.

| # | Title | Style | Key / meter | Unlocks |
|---|---|---|---|---|
| 1 | Ô cửa sổ tầng ba | Pop ballad | C major, 4/4 | Treble notes C4–A4, quarter and half notes, the 3-3-2 groove, dots and ties, the C/G/Am/F arpeggios, I–V–vi–IV by ear, Ionian |
| 2 | Mưa tháng Sáu | Pop | A minor, 4/4 | Bass clef for the left hand, eighth notes, rests, i–♭VI–♭VII, Aeolian |
| 3 | Đèn đường | Rock | G (1♯), 4/4 | Key signatures: the ♯ is the F♯ you play. The F♮ accidental is the Mixolydian colour note. Rock eighths, I–♭VII–IV |
| 4 | Chiều thứ bảy | Soul vamp | D Dorian (no key signature), 4/4 | 16th notes and syncopation, Dorian, entry to Phòng mode |
| 5 | Valse cho bà | Waltz | F (1♭), 3/4 | 3/4 meter, dotted half notes, B♭ in the key signature, inversions and the bass note under a chord |
| 6 | Đường về | Half-time ballad | D (2♯), 4/4 half-time | Two-hand reading, ledger lines in both clefs, triplets, half-time feel, ii–V |

Lydian and Phrygian have no piece in v1. They open as vamps in Phòng mode (state Mới) once piece 4 (Dorian) has started.
Locrian is shown on the ladder but stays "Để sau" (later).

## v1 vs. later

- **v1:** on-screen keyboard (octave + 1, keys ≥ 44 px), speaker/headphones, portrait. A real piano is
  optional, unconnected. No Miso link, shared module or export.
- **Later:** MIDI input (Android MIDI API), landscape for two-hand reading, melodic/harmonic-minor
  modes, gospel and 6/8 pieces, a Miso link if ever.

## New engines

All of these live in Natto's own repo. Miso code is copied and adapted, never shared.

1. **Staff renderer** (Compose Canvas): both clefs, grand staff, ledger lines, key signatures,
   accidentals, values, dots, ties, beams, rests, triplets, chord symbols, fingering, highlight and
   ghost-note states. Biggest new work; Miso has no notation.
2. **Scale/mode table:** 7 modes as degree sets, colour note, brightness order, each mode's 7th chords
   with numerals, twins, stock vamps.
3. **Scheduler:** cards + the rule above, local (Room), tap-latency calibration.
4. **Synth + theory, copied:** Pitch, Chord, Qualities, Roman, Voicing (close, Drop 2, shell), Bass,
   and the SoundFont player (in Miso's `app` module, not `core`). New drum patterns (3-3-2, gospel,
   6/8). A piece player: backing, follows the bar, 60% speed, bass solo.

## Open questions for the owner

1. **Soundfont size.** GeneralUser GS is about 30 MB in the file and about 60 MB in RAM. A single
   piano + bass + small kit could be 5–10 MB. Smaller APK or fuller sound?
2. Should ear rounds use voices other than piano (bass, pad) in v1, or piano only?
3. How should the Vietnamese terms be fixed? For example, the app uses "nốt đen chấm dôi" (dotted
   quarter note), "móc nối" for a tie, and Đô–Rê–Mi alongside C–D–E.
