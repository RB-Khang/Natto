# A — Natto: "From your ears to the page"

**One line:** a piano app for people who already play songs by ear: every lesson starts from a sound
they already play or hear, then shows how it is written and what it is called.

**Name:** *Natto* (a soybean sibling of Tofu and Miso). **Look:** "manuscript paper": a warm paper
ground (#fbfaf7), ink-black notation, white cards with a thin warm border, and one persimmon "pencil"
accent (#a8401a) used only for what the learner is looking at right now (the current note, the colour
note of a mode, the beat being counted). Literata for titles (book feel, full Vietnamese support),
Be Vietnam Pro for UI. Light only, no streak flames, no confetti.

**For:** players and producers who know chords and songs, feel a pop progression, but cannot read the
staff and do not know the names (rhythm values, modes) for what they already hear.

## Structure: pieces, not chapters

The app is a shelf of short **original pieces** (8–16 bars, written for the app, never copyrighted
songs), each in a real style: a I–V–vi–IV ballad, a Dorian soul vamp, a Mixolydian rock groove, a 3/4
waltz, a gospel 6/8 feel. Each piece is taught in the same four passes, always **ear first**:

1. **Nghe & chơi (hear and play):** play it by ear on the on-screen keyboard (chords given as symbols
   they already know).
2. **Nhịp (rhythm):** tap the groove first, then see it written (grid → notation → the tie/dot trick).
3. **Đọc (reading):** read the melody and the left hand of *this* piece, note by note, with the sound.
4. **Lý thuyết (why it sounds like that):** arpeggios, the scale, and for some pieces the mode.

A piece unlocks skills, and skills are interleaved: piece 1 (C major ballad) teaches treble notes
C4–A4, quarter/half notes, the 3-3-2 syncopation, C/G/Am/F arpeggios. Piece 3 brings the bass clef
for the left hand; piece 4 brings key signatures because the piece is in G and D. Reading always has
a reason: the notes on the page are the notes of the riff in your ear.

**Daily session (~8 minutes):** "Hôm nay" offers three cards: one pass of the current piece
(3–4 min), one spaced-review drill pulled from earlier pieces (notes, a rhythm, an arpeggio; 2 min),
and one ear-training round (2 min). Everything can stop after any card.

## How modes are taught (the heart)

Modes come **after** the learner already owns major/minor pieces, and always as *a sound of a vamp
they know* before a name.

1. **The vamp:** the piece "Chiều thứ bảy" is a Dm7 → G vamp. They have heard this a hundred times
   in soul/funk. They play it by ear.
2. **Drone + one note:** a D drone plays; they improvise with D minor notes. Then the app toggles one
   note: B♭ (plain minor, Aeolian) vs B (Dorian). They hear the difference before any name.
3. **Find the colour note in a chord they know:** that B is the third of the G chord in the vamp.
   "The IV chord is major, that is the whole Dorian sound." This is the key move: each mode's colour
   note lives inside a familiar chord (Mixolydian = the ♭VII chord, Lydian = the II major chord,
   Phrygian = the ♭II chord).
4. **Name it:** only now: "Dorian = minor with a major 6th." One formula, relative to major or minor,
   never "start on the 2nd degree of C" as the first idea.
5. **Use it:** play a short melody over the vamp that leans on the colour note; read it on the staff.
6. **The colour map:** each learned mode takes its place on the **brightness ladder on one root**
   (Lydian → Ionian → Mixolydian → Dorian → Aeolian → Phrygian → Locrian), where each step darkens
   exactly one note. A second view shows the parent-scale family ("same white keys, different home"),
   offered as the *second* way of seeing it, for transposing and for reading key signatures.
7. **Spaced review by ear:** "Which colour is this vamp?" rounds over drones and vamps in all keys.

Later (v2): melodic-minor modes (Lydian dominant, altered) and harmonic minor (Phrygian dominant),
introduced the same way, each with its own vamp piece.

## Ear training on top of Miso

Ear rounds reuse Miso's core directly: `Roman.parse` to build progressions from numerals in any key,
`Qualities`/`Chord` for chord quality drills, `Voicing` presets (close, open, shell) so the same
progression can be heard in different voicings, `Bass.walkingLine` / bass roles for "follow the bass
line" drills, the `Drums` straight/half-time/waltz grooves as a backing, and the SoundFont synth +
`Scheduler` for playback. Drills: chord quality (maj/min/7/maj7/sus), progression in numerals (pick
from I ii iii IV V vi ♭VII), bass note under a chord (inversions), and mode colour over a vamp.
Every progression drill shows which piece it came from.

## No piano vs. MIDI keyboard

**Phone only (default):** an on-screen keyboard of one octave plus a note (keys ≥ 44 px wide),
headphones or speaker, tap-to-answer, a tap pad for rhythm (latency-calibrated once). Landscape is
optional for two-hand reading. **MIDI keyboard (USB/Bluetooth):** the same screens accept real notes;
reading drills become "play what you see" with both hands, rhythm is graded on key presses, and
the keyboard bar collapses to give the staff more room. Nothing is locked behind a keyboard.

## v1 vs. later, risks

**v1:** 6 pieces (C ballad, Am pop, G rock/Mixolydian, Dm7–G Dorian vamp, F waltz 3/4, half-time
ballad in D), treble + bass clef to two ledger lines, keys to 2 sharps/flats, rhythms to 16ths, ties,
dotted notes, triplets; the 7 major modes; ear drills for quality, numerals, bass. VI/EN.
**Later:** more pieces (gospel, 6/8), melodic/harmonic minor modes, sight-reading of full pieces,
importing a chord chart from Miso.
**Risks:** writing good original pieces is real content work (the app lives or dies on them);
tap-rhythm latency on Android; a pieces-first path can feel slow to someone who wants pure note
drills (mitigated by the review card, which is pure drill); keeping the copy friendly in two languages.

## Screens

1. `A-1-home` — Hôm nay: today's three cards, the current piece with its four passes, the shelf.
2. `A-2-reading` — reading the melody of "Ô cửa sổ tầng ba": staff with chords, tap the key for the
   highlighted note.
3. `A-3-rhythm` — the 3-3-2 groove: tap grid → notation with dots → the same with ties.
4. `A-4-arpeggio` — the chords you play become arpeggios, fingering 1-2-3-5, the scale as "arpeggio +
   fill-in notes".
5. `A-5-mode-hear` — Dorian from the Dm7 → G vamp: drone, toggle B♭/B, colour note found in the G chord.
6. `A-6-mode-map` — the colour map: brightness ladder on one root, one note changes per step,
   with the vamp and piece for each mode; toggle to the parent-scale view.
7. `A-7-ear` — ear training: hear a progression (Miso engine), fill in the Roman numerals.
