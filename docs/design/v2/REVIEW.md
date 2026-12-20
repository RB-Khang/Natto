# Natto v2 design: outside review (2026-12-20)

**Verdict: fix then ship.** The structure is right: 7 parts, lessons that each end in practice,
three tabs, lessons built from data and drawn by one renderer. The 3-tab IA serves the goals better
than four axis tabs. But there are real music errors (two in the P1 text the owner will read first),
several hand-written examples break the design's own melody rules, the dependency map has missing
edges, P6 has no finish line, and 33 of 47 lessons are still English outlines, so the owner's
complaint "chưa thấy lý thuyết" is only one-third answered.

Reviewed: `CURRICULUM.md`, `LAYOUT.md`, `canvas/V2-1…V2-7.dc.html` (rendered at 390 wide),
`PRODUCT.md` (refocus + Luyện tai plan), `CLAUDE.md`, and the code it points at (`Chapters.kt`
goals, `Chords.kt` qualities, `Tensions.kt` ii–V–I, `Keyboard.kt`).

---

## Must fix

### Music errors

1. **1.7, example note: the ♮ is required, not a courtesy.** Bar 3 is `F♯4 q G4 q F4 (♮) q E4 q`.
   The F♯ at beat 1 of *the same bar* still holds at beat 3, so without the ♮ the note reads F♯.
   The note "isn't needed after the barline but is shown … a courtesy natural" is wrong, and it
   teaches the opposite of the rule in point 3.
   *Fix:* the note says "dấu ♮ bắt buộc: F♯ ở phách 1 còn hiệu lực đến hết ô". If you want a
   courtesy natural, put it at the start of bar 4 (`| F4 (♮) …`) after a bar 3 that ends on F♯.
2. **1.5, point 3: the clef offset is wrong.** "khoá Fa đọc thấp hơn khoá Sol hai bậc cộng một
   quãng tám (dòng dưới cùng là G2, không phải E4)". E4 → G2 is two octaves *down* and a 3rd *up*
   (an octave and a 6th lower), not "two steps lower plus an octave" (that gives C3).
   *Fix:* drop the arithmetic: "Cùng một vị trí, hai khoá cho hai nốt khác hẳn nhau: dòng dưới
   cùng là E4 ở khoá Sol nhưng G2 ở khoá Fa. Đừng dịch từ khoá Sol, đọc từ mốc riêng."
3. **1.7, point 3: an accidental holds only for the same note in the same octave.** "Dấu đứng trước
   nốt, có hiệu lực hết ô nhịp" lets the learner think F♯4 also sharpens F5. (The engraver already
   resets per bar; check that it is per staff position too.)
   *Fix:* "…có hiệu lực cho nốt ở đúng vị trí đó đến hết ô nhịp."
4. **5.5: the voicing rule rejects the lesson's own answer.** NEAREST_VOICING says "move each note at
   most 2 half steps", but the example F `C4 F4 A4` → G `B3 D4 G4` moves F→D by 3. Under the
   rule the only legal G is `D4 G4 B4`.
   *Fix:* grade "total movement ≤ the minimum + 2 half steps" (or the minimum possible movement)
   instead of a per-note cap. Also give the drill a keyboard window per item: `B3` is below
   the default C4–C5 octave (`PianoKeyboard(lowMidi, whiteCount)` can do it, but the data must
   say so).
5. **7.6 / dependency map: "pulling tensions resolve to minor, so 5.7 first" contradicts the app
   and the lesson.** `Ear.twoFiveOne` resolves into **Imaj7** (major). 7.6's own example is
   `Dm7 | G7♭9 | Cmaj7`. The edge L57→L76 holds back the owner's top ear priority behind the
   whole minor-key part.
   *Fix:* remove 5.7 from 7.6's prerequisites (keep it under "Liên kết"). Rewrite the 5.7 link as
   "♭9 và ♭13 là nốt của giọng thứ (A♭, E♭ khi về C thứ), nên V7♭9 về i rất tự nhiên; về I trưởng
   cũng được."
6. **7.7: the rule given cannot name the three altered tensions.** "by half step = altered;
   stays/steps by whole = natural" only gives the *category*. In the app all three altered
   tensions fall a half step (♭9→5, ♯9→6, ♭13→9 of I), so direction can't tell them apart. The lesson
   promises "gọi tên … ♭9 / ♯9 / ♭13" but doesn't teach how.
   *Fix:* teach naming by **where it lands in I**: ♭9 lands on the 5th (sounds settled, "về nhà"),
   ♯9 lands on the 6 (13 of I), ♭13 lands on the 9 of I. Add one A/B step per pair (♭9 vs ♯9, ♯9 vs
   ♭13) with the landing note lit.

### Things the design promises but can't deliver as written

7. **P6 has no finish line, so "lesson done" is undefined for 6.1, 6.3–6.6.** LAYOUT §6: done =
   "all its chapters' goals met", but Mode mới and Phòng mode have no goal. Also Mode mới Dorian
   is the practice of both 6.1 and 6.4, which breaks LAYOUT §7 ("exactly one lesson").
   *Fix:* done for a Mode mới lesson = "Đặt tên" reached (mode in `modesMet`, already saved), plus
   for 6.2/6.7 the NAME_MODE / MODE_FOR_CHORD goals. Give 6.1 the ladder "Cùng họ" plus NAME_MODE
   (white-key items) instead of Mode mới Dorian.
8. **m7♭5 doesn't exist in the code.** 5.1 (viiø7), 5.7 (`Bm7♭5`, iiø) and FIND_NUMERAL minor items
   need it. `ChordQuality` has only major/minor/dim/maj7/7/m7.
   *Fix:* add `HALF_DIM7(0,3,6,10, "m7♭5", "7 nửa giảm")` to the build step for P5, and add 3.4
   "m7♭5 named only" to FIND_SEVENTHS as a 4th quality *or* state that FIND_NUMERAL never asks it
   before 5.7.
9. **Touch targets under 44 dp** (CLAUDE.md rule). V2-2: all 11 practice chips and the "Phần này
   dẫn tới" links are `height: 36px`. V2-5: the "Lý thuyết · Bài 3.2" chip is 36 px.
   *Fix:* `min-height: 44px` hit area (keep the 36 px pill visual inside it if wanted).
10. **TalkBack reads the wrong note.** V2-3 and V2-6: the black key labelled ♭3 in Cm has
    `aria-label="Rê thăng, D♯4"`. In a Cm figure it is E♭4. The app's own rule is "never derive
    the spelling from a MIDI number".
    *Fix:* `PianoKeyboard` takes an optional spelling per lit key (`Map<Int, Pitch>`). The lesson
    figure passes the chord's spelled notes, and the content description uses them ("Mi giáng, E♭4").
11. **The theory the owner asked for is still mostly missing.** P1–P2 have VI text. P3–P7 (33
    lessons) are English outlines ("VI text to write the same way"). The owner's feedback was
    precisely "chưa thấy lý thuyết".
    *Fix:* before build step 4, write P3 in VI to the P1–P2 standard (it is the part shown in every
    mockup). Write P7's VI next (see Should #1). Owner decision 6 can stay as is.

---

## Should fix

### Music and examples

1. **The hand-written examples break the generator's own rules**, and the doc says fixed
   examples are "checked by the same validator". These would fail:
   - **2.7 "Đường về nhà"**, last bar `B4 e A4 e G4 q C5 h`: G→C is a 4th into the final note.
     Rule 9 says the note before the last moves by step. *Fix:* `D5 e C5 e B4 q C5 h` (D, B chord
     tones of G, C passing, B→C = 7→1; bar 3's C5 → D5 is a step). 4.2 and 4.5 only reuse bars 1–2, so they don't change.
   - **4.5**, A-minor version over `Am F | Am Em`: E5 on beat 4 over F is a non-chord tone left by a
     skip (E5→C5), which breaks rule 6. *Fix:* chords `Am | Am Em` (F5 becomes a neighbour, as A4
     is in the C version).
   - **5.2 "Bến nước"**: `D5 B4 G4 | C5 A4 E4` is 5 skips in a row, which breaks rule 7 ("no more
     than 2 skips in a row"). Every bar is a bare arpeggio, so it doesn't sound like a melody.
     *Fix:* put one passing tone per bar, e.g. bar 2 `D5 q C5 q B4 h`, bar 3 `C5 q B4 q A4 h`.
   This also tempers the answer to the owner's question: generating notes that fit the chords is
   **not a blocker** for a rule-based generator. But Claude's hand-written lines slip on the
   *rules* (3 of ~8 here), so every fixed example must go through `MelodyRules.validate` in a test
   before the owner hears it. Say that in the "Melody generation" section.
2. **5.3: the plagal ending is really V–IV–I.** Phrase `C | F | G | ?` with ending `F | C` gives
   G→F→C (a rock retrogression) and a 5-bar phrase. *Fix:* give the plagal item its own 4-bar
   phrase `C | Am | F | C`, or make the base phrase `C | Am | ? | ?` with endings `G C`, `F C`,
   `G Am`, `F G`.
3. **Generator vs minor-key V7.** Rule 11 ("spelling comes from the key") plus rule 6 ("no non-scale
   notes") makes the iiø–V–i progression impossible: E7 needs G♯, which natural minor doesn't have.
   *Fix:* chord tones are spelled from the chord. In minor, raised 7 is allowed over V/V7 only.
4. **CHORD_FOR_MELODY can produce ambiguous items.** The options are C / F / G, and G is in C and G,
   C is in C and F. A bar whose strong beats are G and C fits C *and* is legal over F/G by the
   passing-tone rules. *Fix:* the generator rejects a bar unless its strong-beat notes fit exactly
   one option (validator test over all seeds).
5. **3.4 / 6.7 gaps.** 3.4 says m7♭5 comes back "ở Locrian, 6.2", but it comes back first at 5.1
   and 5.7. Say "gặp lại ở 5.1". 6.7's "Làm được" lists Imaj7 but the content skips it. Add
   "Imaj7 → Ionian (11 tránh, dùng ♯11 hay không thêm)".
6. **5.7 mixes triad and seventh symbols:** "i iiø ♭III iv v ♭VI ♭VII". *Fix:* "i ii° ♭III iv v
   ♭VI ♭VII", and the 7th version "i7 iiø7 ♭IIImaj7 iv7 v7 ♭VImaj7 ♭VII7".
7. **P7 voicings don't match `Tensions.voicing`.** The doc says "voicings already exact in
   `Tensions.voicing`" (LH root + 7th, RH 3rd/5th, tension on top), but 7.2 gives RH `E4 G4 B4 D5`
   (7th in the RH) and 7.3 `B3 F4 E5`. *Fix:* take the figures from `Tensions.voicing` so the lesson
   sounds like the chapter, or say they are different on purpose.
8. **3.5 promises fingering the phone can't check.** "Làm được: chơi 1-3-5-8 … ngón 1-2-3-5". The
   on-screen keyboard has no fingers and there is no free play. *Fix:* "Làm được: bấm 1-3-5-8 của bất
   kỳ hợp âm ba nào". Move the fingering to a "Trên đàn thật" note, and don't count it towards done.

### Progression and the dependency map

9. **Missing edges in the mermaid map** (the text's "Cần trước" and the graph disagree):
   L15→L36 (3.6 needs the bass clef), L56→L67 (6.7 needs ii–V–I), L53→L76 (7.6 lists 5.3). Without
   the last, **5.3 Cadence is a dead end** on the map. L41→L43 (the map has 4.2→4.3, the text 4.1).
   Re-check "No jumps, checked edge by edge" after fixing.
10. **Tensions, the owner's top ear wish, sit ~40 lessons deep.** 7.2 needs 5.6 *and* 6.7, so
    "Tiếp tục" never reaches P7 before P6 is done. Nothing is locked, but the path hides it.
    *Fix:* 7.1–7.5 need only 3.4 + 3.6 + a 2-step ii–V–I primer inside 7.1. Make 6.3/6.4/6.5 links
    ("this tension is that mode's note"), not prerequisites. Keep 5.6 for 7.6–7.7 only. Move P7
    theory to build step 3 (no new drills needed, all chapters exist).
11. **"bậc" means two things.** 1.3 uses it for staff steps ("lên một bậc", "nhảy một bậc"). 4.2
    uses it for scale degrees ("Bậc 1–7"), and P5 for numerals ("Giọng F · bậc ii"). An ear player
    who learns "bậc" in 1.3 will misread 4.2. *Fix:* in P1 say "bước" (lên một bước = một chữ cái)
    and "nhảy quãng 3" for line→line. Keep "bậc" for scale degrees only. "nhảy một bậc, tức bỏ qua
    một chữ cái" is confusing anyway.
12. **"sáng" means two things.** V2-3 caption "Phím sáng là Cm" and NAME_DEGREE "Nốt sáng là bậc
    mấy?" use sáng for *lit*, while 6.2 is "Thang sáng–tối" (bright/dark). *Fix:* lit = "phím được
    đánh dấu" / "nốt tô đậm". Also ask the owner whether "sáng–tối" counts as the banned colour
    metaphor. The neutral title is "Thang mode: hạ từng nốt một".
13. **2.7 needs 2.6 but practises nothing from it.** TREBLE_/BASS_MELODY use quarters, halves and
    eighth pairs. *Fix:* 2.7 needs 2.4 (or 2.2). The reading axis then finishes without syncopation.
14. **4.1 hard-needs 3.5 (arpeggios).** The step pattern needs only half/whole steps (1.7). Make
    3.5 a "Liên kết" ("chord + fill-ins"), so P4 can start right after 3.1.

### Layout

15. **P6 practice isn't in Luyện.** Luyện groups are Đọc nốt · Nhịp · Hợp âm · Tai. Mode mới lives
    under Tra cứu, and NAME_MODE / MODE_FOR_CHORD are filed under Hợp âm (V2-7 count of 16). The
    owner's second axis is "chords + modes". *Fix:* add a **Modes** group in Luyện (Mode mới ×4,
    NAME_MODE, MODE_FOR_CHORD). Tra cứu keeps the ladder and Phòng mode as tools.
16. **Chapter numbers disagree.** V2-4/V2-5/V2-6 say "Hợp âm · Chương 2" for Trưởng, thứ, giảm and
    "Chương 3" for Tìm hợp âm ba. V2-7 numbers them 3 and 4 (INTERVALS_STAFF was inserted). *Fix:*
    drop per-axis chapter numbers and label chapters by lesson ("Bài 3.2"), as the Luyện rows
    already do.
17. **Where a finished chapter returns to depends on where it was opened.** LAYOUT §5 always offers
    "Về bài 3.2" / "Bài tiếp". From Luyện that sends the learner into Học. *Fix:* opened from Luyện →
    "Chương tiếp trong nhóm" + back to Luyện. Opened from a lesson → as specified.
18. **Luyện rows lost the goal.** LAYOUT says "same rows as today's homes (number, goal, done tick)".
    V2-7 rows show only name + "Bài 3.1". *Fix:* one muted line "Xong khi: 12 câu ≥ 90 %, < 4 s".
19. **V2-3 / V2-6 staff labels overlap.** The degree numbers 5/3/1 are 12 px text on 10 px line
    pitch (`y=75/85/95`) and touch the C4 ledger line. *Fix:* 14 px pitch, offset right of the
    notehead + accidental, or put degrees under the staff.
20. **V2-1 map: the prerequisite lines are inconsistent.** P4 and P5 show "Nên học trước" but P6
    (needs P4, P5) and P7 (needs P3, P5, P6) don't. The 3-line hero ("Từ một nốt nhạc đến tension.
    Bảy phần…") takes ~110 dp on every visit. *Fix:* compute the line for every part. Show the hero
    only before the first lesson. Add bottom padding so the P7 card scrolls clear of the nav bar.
21. **"New drills reuse an existing screen" undercounts the work.** Besides the two prompt
    variants and the new grading: TAP_SYNC needs a 2-bar TapScreen (a tie across the barline; one
    bar on one line today, no line wrapping). MAJOR_MINOR and EAR_CADENCE need a new question type
    in EarChapterScreen, which is built around `EarQuestion` (chord + tension). NEAREST_VOICING
    needs keyboard windows. P5 needs m7♭5 (Must #8). Put these in the build order with honest sizes.

---

## Could

1. **Lead sheet capstone.** Ear players' real target is melody + chord symbols. Add 5.8 "Đọc lead
   sheet" (4.6 + 5.4: read a 4-bar melody with symbols, play the chord roots). Practice: KEY_MELODY
   with symbols shown.
2. **Swing eighths.** P5–P7 lean jazz (ii–V–I, tensions), but rhythm never meets swing. A 2.8
   "Swing: móc đơn không đều" with Patterns' triplets would fit. Alternatively, say it's out of
   scope.
3. **Tritone** (6 half steps) is never named, but it explains the dim triad, V7's pull and Locrian.
   One line in 3.1 ("6 nửa cung = quãng 3 cung, nghe căng") and one in 5.6.
4. **Ký hiệu index in Tra cứu** is extra for v2 and has no mockup. Ship Tra cứu as ladder + Phòng
   mode + "Từ hợp âm sang gam", and add the index later.
5. **FIND_SCALE on a C–C keyboard** shows D major as C♯ D E F♯ G A B and loses "from D up". Start
   the window on the root (`lowMidi` = root, `whiteCount` = 8).
6. VI wording: 6.4 "6 thường trong thứ" → "bậc 6 không giáng". 2.5 "Cảm giác xoay" → "cảm giác
   đung đưa". V2-3 button "Chỉ nốt 3" → "Nghe riêng nốt 3". V2-3 body "3 trưởng (4 nửa cung)" →
   "quãng 3 trưởng" on first use (it sits next to "hợp âm trưởng").
7. V2-5: the wrong chip "trưởng" uses the persimmon "current" tint. Use the existing wrong-answer
   mark so persimmon keeps one meaning. The ~170 dp empty gap above "Câu tiếp" could hold the
   chord on a small staff.
8. V2-6's sheet text is reworded from V2-3 step 2. The data model has one text per step, so use the
   same text or the sheet needs its own strings.
9. 1.2 "Đừng học thuộc 11 vị trí": the count is unclear (C4–G5 is 12). Say "từng vị trí".
10. "Đường về nhà" is close to the dropped piece "Đường về" (PRODUCT.md). Pick a distinct title to
    avoid confusion in old notes.
11. Black keys are 26 px wide (under 44). That's inherent to an 8-white-key keyboard and fine for
    answers, but don't put a primary *Thử* answer on a black key alone without a chip fallback.

---

## What is right (keep)

- Three tabs: the cross-axis links (P4 is reading *and* harmony, 5.4 needs 2.6, P7 needs P6) are
  the real argument, and Luyện keeps the axes visible. Taps to practice are short: Học → Học tiếp
  (2 taps). From a part page a chip goes straight to the chapter.
- No locks, "Nên học trước" only. The bottom-sheet theory over a chapter (goal progress kept).
  The wrong answer → exact step link (V2-5).
- Lesson = data + one renderer. `NattoState` v3 adds only read/step maps.
- Checked correct: interval semitones, triad/7th formulas, A = A C♯ E, Cm = C E♭ G, key-signature
  rules and orders, relative minor = bậc 6, diatonic qualities and numerals, I–V–vi–IV functions
  (chủ / hạ át / át), the 5.6 guide tones (C→B, F→E) and shell voicing, mode/vamp pairings (G
  Mixolydian I–♭VII, Dm7–G7 Dorian, Fmaj7–G/F Lydian, Em–F/E Phrygian), the ladder order, the
  tension–mode links (11 Dorian, 13 Mixolydian, ♯11 Lydian), and every rhythm example's bar sums
  (2.1–2.6). Contrast is fine (secondary #545862 on #fbfaf7 ≈ 7:1, persimmon text ≥ 5:1). No text
  under 12 px.

---

## Designer response (2026-12-20)

**Must fix: all done.**
1–3. 1.7: the ♮ in bar 3 is now stated as required; the rule says an accidental holds "cho nốt ở đúng vị trí đó đến hết ô" (F♯4 doesn't sharpen F5). 1.5: the clef arithmetic is replaced by the reviewer's wording.
4. NEAREST_VOICING grades right when total movement ≤ smallest possible + 2 half steps (F→G accepts `B3 D4 G4` and `D4 G4 B4`, both 6). Each item carries its keyboard window.
5. 5.7 is no longer a prerequisite of 7.6, only a link. Both texts say G7♭9 resolves naturally to Cm and also to C major.
6. 7.7 now teaches naming by where the tension lands in I (♭9 → 5, ♯9 → 6, ♭13 → 9), with A/B steps for ♭9 vs ♯9 and ♯9 vs ♭13.
7. A Mode mới lesson is done when "Đặt tên" is reached (`modesMet`). 6.1 now practises with the "Cùng họ" ladder + new MODE_FROM_HOME, and Mode mới Dorian belongs to 6.4 only.
8. `ChordQuality.HALF_DIM7` added to the P5 build step. FIND_NUMERAL asks viiø7/iiø7 only once it exists.
9. Chips and the "Lý thuyết · Bài 3.2" chip are 36 dp pills inside a 44 dp touch area (V2-2, V2-5).
10. The canvas files read the Cm black key as "Mi giáng, E♭4". LAYOUT and CURRICULUM specify a `Map<Int, Pitch>` spelling for `PianoKeyboard`.
11. P3–P7 now have the full Vietnamese lesson text, at the same depth as P1–P2 (all 48 lessons).

**Should fix: done.**
1. Fixed examples rewritten: the tune is renamed "Chiều qua ngõ", plus "Bến nước", 4.5, and a new 5.8. All run through `validate_examples.py`, a Python version of the generator rules; all pass, and the first draft's three examples fail as the review said. The blocker answer now says hand-written lines must pass the validator. One rule changed while checking: "every note ≥ 1 beat must be a chord tone" became "> 1 beat", otherwise no quarter-note passing tone is ever legal.
2. 5.3 now uses one 4-bar base `C | Am | ? | ?` with four endings (authentic, plagal, half, deceptive).
3. Rule 11: chord tones are spelled from the chord; the raised 7th in minor is allowed over V/V7 only.
4. Rule 14: a CHORD_FOR_MELODY bar is kept only if its strong beats fit exactly one option.
5. 3.4 says "gặp lại ở 5.1". 6.7 covers Imaj7 → Ionian (11 avoided).
6. 5.7 numerals fixed (triads and 7ths separately).
7. P7 figures now come from `Tensions.voicing` (checked against the code).
8. 3.5 "Làm được" is now "bấm 1-3-5-8"; fingering moved to a "Trên đàn thật" note that doesn't count.
9. Mermaid edges added (L15→L36, L56→L67, L53→L76, L56→L76). 4.3 needs 4.2 in both the text and the map. The "no jumps" paragraph was re-checked.
10. Tensions: 7.1–7.5 need only 3.4 + 3.6, and 7.1 contains a short ii–V–I screen. Modes are dotted links. The map shows "Có thể bắt đầu sau Phần 3" on P7 (and "song song với Phần 1" on P2). P7 theory moved to build step 3. No reorder.
11. "bước" for staff steps, "bậc" only for scale degrees.
12. "phím tô đậm" replaces "phím sáng" everywhere. 6.2 is titled "Thang mode: hạ từng nốt một"; the app's "sáng/tối" legend is owner decision 5.
13. 2.7 needs 2.4 + 1.6.
14. 4.1 needs 3.1; 3.5 is a link.
15. Luyện has a Modes group (Mode mới ×4, MODE_FROM_HOME, NAME_MODE, MODE_FOR_CHORD).
16. Chapters are labelled by lesson ("Bài 3.2 · Hợp âm"), not per-axis numbers (V2-4/5/6/7).
17. Where a chapter returns now depends on where it was opened (LAYOUT §5).
18. Luyện rows show their finish line (V2-7).
19. Staff degree labels are spaced 15 px apart and placed clear of the ledger line.
20. "Nên học trước" is computed for every part (P6 now shows it). The hero paragraph shows only before the first lesson, so V2-1 drops it. Bottom padding added.
21. The build order now has honest sizes: TAP_SYNC 2-bar screen M, phrase question type L, NEAREST_VOICING L, HALF_DIM7, generator v2 L.

**Could: done.** 1 (5.8 lead sheet), 3 (tritone in 3.1 and 5.6), 4 (symbol index deferred), 5 (FIND_SCALE window on the root), 6 (wording), 8 (the sheet uses the step's own text), 9 ("từng vị trí"), 10 (renamed), 11 (Thử never needs a black key alone).

**Declined**
- Could 2, swing eighths: not added. It is outside the reading goals the owner set, so it is listed as owner decision 7.
- Could 7, a different wrong-answer mark in V2-5: kept as is. The persimmon tint on a wrong chip is the app's current convention (EarUi, `ear-answered.png`); changing it belongs in an app-wide pass, not this design. The empty gap above "Câu tiếp" stays: in the app the explanation and "how it's built" lines fill it.
