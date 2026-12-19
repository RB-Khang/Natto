# Brief: a music-reading learning app (design exploration)

You are one of three designers working independently. Do NOT look at the other designers' files.
Your output is a product concept plus phone screens, which the owner will compare and pick from.

## The owner and the product

- The owner writes and produces music (mostly ballads, full band; piano and guitar) and plays a lot
  by ear, but rarely had to read or write notation correctly. They want to relearn it so that editing
  (in their own apps) and teaching get easier. But the app is NOT for them alone: it is for a common
  group of people.
- **Target user: people who already play or make music by ear but cannot read notes.** They know
  chords, songs, how a pop progression feels; they do not know the staff, note values, rhythm
  notation, or the theory names (modes!) for what they already hear. Teach from what they already
  know, never as if they were children starting from zero. This group is large and few apps serve it.
- Main instrument: **piano**.
- Platform: **Android native** app (Kotlin + Jetpack Compose), in the same family as the owner's
  apps Tofu (vocal editor) and Miso (MIDI/chord band arranger): **light theme only**, calm, practical,
  no gamified noise for its own sake. Bilingual **Vietnamese + English** (Vietnamese is the primary
  language of the screens you draw; the app has a VI/EN switch).
- Phone-first: lessons must work in a few minutes on a phone; a piano is often NOT at hand, so the
  phone's on-screen keyboard and the phone speaker/headphones are the default instrument. With a
  real piano or a USB/Bluetooth MIDI keyboard it can be better, but never required.

## What it must teach (the owner's words, in order)

1. **Đọc note**: read notes on the staff (treble + bass clef, ledger lines, key signatures, note values).
2. **Rhythm patterns** that come up all the time (pop/ballad/rock/gospel grooves, syncopation,
   ties, rests, triplets, 3/4 vs 4/4 vs half-time feel).
3. **Arpeggios and scales/modes "theo cách dễ hiểu nhất"** (the easiest possible way to understand).
4. **Modes** — the owner stresses this: modes are extremely hard because they generate so many
   things. They are not "basic", but without consolidating them you can never become fluent.
   How you make modes understandable and *usable* (not just memorised names) is the heart of
   the design. Think about: parent-scale vs. "colour note" thinking, hearing the mode over a drone or
   a vamp, where modes show up in real songs and chord progressions, modes of melodic/harmonic
   minor later, practising them on the keyboard.
5. **Piano** as the main instrument throughout (keyboard visuals, fingerings where useful,
   left-hand/right-hand reading).
6. **Ear training if possible.** The owner notes their app **Miso already has a very good chord
   system** — read it and build ear training on top of it (chords by quality, progressions in Roman
   numerals, voicings, bass lines). Files:
   - `/home/khang/Documents/ai-learn/miso/PRODUCT.md` (what Miso is)
   - `/home/khang/Documents/ai-learn/miso/core/src/main/` (Kotlin: chord engine ported from the
     owner's PWA Clark: chord-symbol parsing, voicings, Roman numerals, comping, bass lines, MIDI,
     and a SoundFont synth exists in the app module) — skim enough to know what can be reused.
   - Optional for the family look: `/home/khang/Documents/ai-learn/vocal-app/DESIGN.md` (Tofu).
   Read only; never edit anything in those repos.

## Your deliverable

Write files ONLY under the paths given in your task (never anywhere else, never in the repos):

1. `<X>-concept.md` (in the scratchpad folder given): your concept in 400–900 words, in English:
   - one-line name of the idea, and who it is for
   - the learning path / structure (how the 6 topics are ordered and interleaved; what a daily
     session looks like)
   - **how modes are taught** (the most important section: concrete, step by step)
   - how ear training works and what it reuses from Miso
   - how a no-piano phone user vs. a MIDI-keyboard user experiences it
   - v1 scope vs. later; the main risks
   - list of your screens and what each shows
2. **6 or 7 phone screens** as Design Component files (`.dc.html`), each 390×844, named
   `<X>-1-<slug>.dc.html` … in the canvas folder given. Cover at least: home / learning path,
   a note-reading exercise, a rhythm pattern screen, an arpeggio or scale screen, the mode screen(s)
   (you may spend two screens on modes), and an ear-training screen. Real Vietnamese copy (no lorem
   ipsum, no invented stats). Draw music notation (staff, clefs, notes, rhythms) and keyboards as
   inline SVG inside the screen, carefully and correctly (a wrong note on a staff in a reading app is
   a real defect: check pitches against clef positions).

Design quality: a distinct, nameable look in the Tofu/Miso family (light). Touch targets ≥ 44 px,
text contrast ≥ 4.5:1, nothing smaller than 12 px, no emoji (inline stroke SVG icons), no fake
phone status bar, no gradient washes or left-border cards. Make each screen feel like a real Android
app screen (top app bar, content, bottom navigation or actions as your concept needs).

## The .dc.html format (follow exactly; violations fail silently)

Each screen is one self-contained file:

```html
<!doctype html>
<html lang="vi">
<head>
<meta charset="utf-8">
<title>Short screen name</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&display=swap" rel="stylesheet">
<style>
body{margin:0}
a{color:#3a5a8c}a:hover{color:#26406a}
</style>
</helmet>
<div style="width: 390px; height: 844px; box-sizing: border-box; overflow: hidden; display: flex; flex-direction: column; font-family: 'Be Vietnam Pro', system-ui, sans-serif; background: #fbfaf7; color: #1d1f24">
  ... the screen ...
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{"$preview":{"width":390,"height":844}}'>
class Component extends DCLogic {
renderVals() {
return {};
}
}
</script>
</body>
</html>
```

Rules that bite:
- Keep `<script src="./support.js"></script>` EXACTLY. Close every non-void element; quote every attribute.
- Root fixed at 390×844. Lay out with flex/grid + `gap`, styles INLINE (`style="…"`); `<helmet><style>` only for
  `body{margin:0}` and link colors. Any Google Font is fine (one `css2` link in `<helmet>`); pick your own look.
- All UI is markup inside `<x-dc>`; never build DOM in script (`innerHTML`, `appendChild`).
- `{{hole}}` is only a dotted lookup into `renderVals()`, never an expression. You may keep screens
  static (simplest, recommended); if you add interaction, handlers come from `renderVals()`
  (`onClick="{{ pick }}"`), state via `this.state`/`this.setState`, loops `<sc-for list="{{ items }}" as="item" hint-placeholder-count="3">`,
  conditionals `<sc-if value="{{ cond }}" hint-placeholder-val="{{ true }}">`.
- `data-props` is a single-quoted JSON attribute; keep it to `$preview` unless a real tweak helps.
- No network except the Google Fonts link. No `<iframe>`, no emoji, no images: draw with inline `<svg>`
  (decorative ones `aria-hidden="true"`, meaningful ones `role="img" aria-label="…"`).
- Real `<button>`, `<a href>`, `<input>`+`<label>` even in a static mockup; `aria-label` on icon-only buttons.
- About 12,000 characters per screen is plenty; never cut required content to hit it.
- Write one file at a time with your Write tool. Do not run, render or open them in a browser.

When done, reply with: your concept's one-line name, the list of files you wrote, and 3 sentences on
what makes your design different.
