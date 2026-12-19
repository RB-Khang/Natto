# C — "Mè": see the system, play with it

**One line:** an instrument-first explorer where keyboard, staff and sound are always linked, and theory is a map you can poke at, with guided daily sessions for people who want structure.

**For:** people who play piano by ear, know chords and how a progression *feels*, but can't read the staff and have no names for what they hear. Every idea starts from "you already play this".

**Look:** Mè (sesame), beside Tofu and Miso. Paper ground, ink lines, one ink-blue accent, and **seven mode colours** (Tofu's pastel pairs), each mode keeping its colour everywhere, always with text.

## Structure and a daily session

The **Bản đồ** (map) has five parallel tracks: Đọc note, Nhịp, Gam · Arpeggio, Mode, Luyện tai, plus a locked capstone, "Đọc lead sheet" (melody + chord symbols: the real editing/teaching need).

A **daily session (~12 min)** takes one step from four tracks, tied to a **weekly theme and key** so they reinforce each other. - **Reading:** landmark notes (treble G, bass F, middle C) → count steps line/space → ledger lines → key signatures, introduced through scales ("the # at the start is the F# you just played") → two hands.
- **Rhythm:** grooves they already play (pop 8ths, tresillo, half-time, 3/4, triplets/shuffle, ties, rests), each shown as notation + a count grid + tap-along with a timing line.
- **Scales** as step shapes (cung cung ½ …) on the keys; **arpeggios** as "the chord you know, one note at a time", with fingering.

**Sân chơi** (playground): keyboard + grand staff + sound. Tap a key, it lands on the staff; pick a mode, its notes light up; drone or vamp underneath. Every lesson can open there.

## How modes are taught

1. **Same notes, new home.** White keys over a D drone vs a C drone: the notes didn't change, the home did. Only the hook.
2. **The brightness ladder** (same root C): Lydian → Ionian → Mixolydian → Dorian → Aeolian → Phrygian → Locrian. Each row down lowers **exactly one note** a half step (♯4→4, 7→♭7, 3→♭3, 6→♭6, 2→♭2, 5→♭5). Tap neighbouring rows over the drone and hear only that note change.
3. **Colour note:** each mode = major or minor + one note (Lydian ♯4, Mixolydian ♭7, Dorian ♮6, Phrygian ♭2, Locrian ♭5). Learn two parents and five colours.
4. **Drone, then vamp:** each mode over its tonic drone, then its vamp (Dorian i7–IV7, Mixolydian I–♭VII, Lydian I–II, Phrygian i–♭II). Left hand holds the vamp, right hand lands the colour note on the chord that contains it.
5. **Modes generate chords (Phòng mode):** the mode's seven 7th chords in Roman numerals (Miso's convention: i7, ii7, ♭IIImaj7, IV7…). Chords containing the colour note get a dot; the **characteristic chord** (IV7 in Dorian, ♭VII in Mixolydian, II in Lydian, ♭II in Phrygian) is compared with its usual twin (F7 vs Fm). Progressions built from it play, and can be **sent to Miso** as a chord chart.
6. **Song anchors** (Oye Como Va, Scarborough Fair) as Roman progressions.
7. **Later:** melodic/harmonic-minor modes, using the same trick: one note away from a mode you know.

## Ear training on Miso

Miso's `core` already has chord parsing, the quality table, voicing presets with voice leading, Roman parsing (♭III, ♭VII), bass lines, comping and the SoundFont synth. Mè uses it to generate and voice questions:
- **Chord quality** (maj7, m7, 7, ø7, sus) in close / drop 2 / shell voicings.
- **Roman progressions** (I–V–vi–IV, ii–V–I, i–♭VII–♭VI), voice-led so they sound like a band.
- **Bass degree** (inversions, slash chords).
- **Colour note over a vamp:** a Miso chart plus a short melody; pick the mode. A wrong answer gets an A/B ("with A / with A♭"); missed items return later in another key.

New code: mode table, staff renderer, scheduler.

## Phone-only vs MIDI

**Phone (default):** docked two-octave keyboard with octave arrows and optional note names; speaker or headphones; tap-anywhere for rhythm. **MIDI (USB/Bluetooth):** the app-bar chip switches input; answers and timing come from the real keys, and two-hand reading and voicings open up. Nothing requires MIDI.

## v1, later, risks

**v1:** map + daily session; treble/bass to 2 ledger lines, key signatures to 3 ♯/♭; 12 grooves; major/minor scales, triad arpeggios; the 7 modes (ladder, colour notes, drone/vamp, Phòng mode); ear training on quality, Roman progressions, colour note; VI/EN.
**Later:** lead-sheet capstone, two-hand reading, minor-family modes, MIDI scoring, opening a Miso song in Mè to read it.
**Risks:** freedom can feel aimless (the session leads); engraving on a small screen is the biggest build item; relative and parallel views confuse if shown too early together.

## Screens

1. **C-1 Hôm nay** — four-step session, territory tiles, last Sân chơi item.
2. **C-2 Đọc note** — find B4 from landmark G on the grand staff, answer on the docked keyboard.
3. **C-3 Nhịp** — tresillo as dotted notes, the same rhythm with ties, a count grid, last tap timing.
4. **C-4 Gam · Arpeggio** — G major step shape with fingering; F# key signature linked to the one black key; arpeggio.
5. **C-5 Họ bảy mode** — the brightness ladder on C, one lowered note per row, colour notes, Dorian selected.
6. **C-6 Phòng mode** — C Dorian with A♭→A vs Aeolian, its seven chords, IV7 characteristic, vamps, send to Miso.
7. **C-7 Luyện tai** — colour note over a Miso-voiced vamp; wrong pick explained with an A/B listen.
