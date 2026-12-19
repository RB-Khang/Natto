# Verdict: three music-reading app concepts

Read: brief, concepts, all 21 screens (staff/keyboard SVGs checked by coordinates), Miso `core` + `app/synth`.

## Scores (1–5; Modes counted ×2)

| # | Criterion | A Natto | B Mỗi ngày một ít | C Mè |
|---|---|---|---|---|
| 1 | Fit for the by-ear player | 5 | 4 | 4 |
| 2 | **Modes (×2)** | 5 (10) | 4 (8) | 5 (10) |
| 3 | Note reading + rhythm | 4 | 4 | 5 |
| 4 | Arpeggios/scales, easiest | 4 | 5 | 4 |
| 5 | Ear training + honest Miso reuse | 4 | 4 | 4 |
| 6 | Phone-only / MIDI bonus | 5 | 5 | 3 |
| 7 | Buildability (1 dev + Claude) | 3 | 4 | 2 |
| 8 | Screen design quality | 5 | 4 | 3 |
| | **Total (max 45)** | **40** | **38** | **35** |

**Evidence**
1. A starts every lesson from a sound the user already plays; reading has a reason. B is generic fluency drills. C's explorer can feel aimless.
2. A: vamp first, then toggle B♭/B over a drone, then "the colour note is the 3rd of the G chord you already play" (A-5), then the name, then the ladder with parent-scale view as a second lens (A-6). C has the same ladder (C-5) plus **Phòng mode** (C-6): the mode's seven 7th chords, the characteristic chord against its twin (F7 vs Fm), vamps. That is the only design that answers "modes generate so many things". B: solid hear/find/play cards, but modes stay isolated cards.
3. C: landmark-note method (G/F/middle C, "+2 bậc" arrow, C-2), key signatures through scales (C-4), both rhythm spellings plus a timing line. A's dots-then-ties (A-3) is good but only inside pieces; B's speed drills lack context.
4. A and B both use "scale = chord + fill-in notes". B goes on into modes (Am7 + B D F = Aeolian, F→F♯ = Dorian, B-4). C uses the standard W-W-½ pattern.
5. All three cite real Miso APIs. B is most precise (exact presets; shared module). Only C lists new code. A's "open" voicing isn't a Miso preset (use Drop 2). Miso has **no MIDI input** (no `android.media.midi`), **no mode/scale table**, **no staff renderer**, and Drums has only straight/half-time/waltz (no tresillo, gospel or 6/8). The synth is in Miso's `app` module, not `core`. C's "Send to Miso" assumes users have Miso, but Miso is a personal app, so it doesn't fit a public product. C's A/B listen on a wrong answer (C-7) is the best ear-training UX.
6. A, B: one-octave keyboard, ~44 px keys, MIDI optional. C: two octaves with **24 px keys**, plus 36–40 px chips (C-3, C-6, C-7).
7. B: generated cards, single-note staff, small SRS. A: 6 original pieces, multi-bar engraving, piece player. C: most scope (playground, grand staff, map, weekly theme, Phòng mode, 12 grooves).
8. A: nameable manuscript look, one persimmon accent for "what you're looking at", targets ≥ 44 px. B clean but plainer. C dense, undersized targets.

## Winner: **A (Natto)**

## Grafts into A
1. **C-6 Phòng mode as a third mode screen** after A-5/A-6: seven chords per mode, a dot on chords that contain the colour note, characteristic chord vs. its twin, 2–3 vamps, "LH holds the vamp, RH lands the colour note". Drop "Send to Miso"; offer a `.mid` export at most.
2. **B's scheduler and map state**: correctness + speed sets the interval, no self-rating. This drives A's "Ôn lại" card. Show B-7 states (Mới / Đang học / Vững / Sắp quên) on A-6 ladder rows. Add B's 5/8/12-minute picker on Home.
3. **C-7 wrong-answer A/B** ("Nghe với A / với A♭") plus "returns tomorrow in another key" in every A-7 ear round. Add B-5's **two-choice mode-vs-parent** drill as the entry step.
4. Smaller: C-2 landmark hint in A-2; C-4 "the ♯ is the F♯ you just played" for piece 4; B's "Hai tay" deck; B's "chỉ bass / chậm lại" in A-7.

## Notation and correctness spot-check
No pitch errors: every note matches its clef (A-2, A-4, B-2 bass, B-4, B-5, C-2 grand staff, C-4 F♯ key signature). Every rhythm bar adds up (1.5+1.5+1; tied 1+½+½+1+1). All keyboards and highlights correct; C-6's Dorian chords correct. Issues:
- **C-7**: the vamp chips show "i7 IV7", which gives away Dorian before the user answers; hide until answered.
- **A-7**: the hint names the piece the progression came from (C-G-Am-F, shown on Home): a leak.
- **B-1**: skill strips add up to 20 cards, but the header says 18 due + 4 new = 22 (other screens show /22).
- **A-6**: Lydian and Phrygian are listed as "Bài 6", but v1's piece 6 is the half-time ballad in D. Top-row "just darkened" orange on ♯4 is meaningless.
- **C-3** aria-label says "móc đen chấm dôi"; it should be "nốt đen chấm dôi" ("móc" is a flag).
- **B-4** says "these three fill notes are where modes differ". That holds only for the minor family; Locrian changes the 5th, a chord tone.
- B-2/B-4/B-5/C-4: no meter or final barline (OK for drills).

## Owner decisions
- **Name**: A "Natto", C "Mè" (sesame, not soy), B none.
- **Miso link**: Miso is personal. Should this public app share a `core` module with Miso (that means work in the Miso repo) or copy it? Drop any "open in Miso" features?
- **Who writes the original pieces** (A's lifeblood), and how many for v1.
- **MIDI input**: v1 or later. It is new code (Android MIDI API).
- ~30 MB GeneralUser GS vs a smaller piano soundfont.
- Optional landscape for two-hand reading?
