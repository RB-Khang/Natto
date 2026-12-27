# Natto v2: curriculum (the theory base)

Answers the owner's feedback of 2026-12-20: "sound and exercises are fine, there is no theory". The
theory is split into **7 parts, 48 lessons**. Every lesson teaches one thing the learner can *do*
afterwards, is a few phone screens long, uses made-up examples only, and **ends in practice**: an
existing chapter (ids from `core`) or a new drill that reuses an existing drill screen.

Every lesson below has its **Vietnamese text as it will appear** (one numbered point = one screen
or one paragraph of a screen). The English text is written from it at build time.

Two axes stay as the owner wants them, plus the ear on top:

| Axis | Parts |
|---|---|
| (1) Reading: notes + rhythm/beat | P1 Nốt & khuông · P2 Nhịp & phách |
| (2) Harmony: chords + modes | P3 Quãng & hợp âm · P4 Gam & giọng · P5 Hợp âm trong giọng · P6 Modes |
| Ear, built on both | P7 Tension & tai nghe (can start right after P3) |

Missing today and now placed: **accidentals** (1.7), **syncopation / strong-weak beats** (2.6),
**inversions** (3.6), **major scale + degrees** (4.1–4.2), **keys and key signatures** (4.3–4.4, 4.6),
**minor key / relative minor** (4.5), **diatonic chords + Roman numerals** (5.1), **I–V–vi–IV** (5.2),
**cadences** (5.3), **melody over chords** (5.4), **voice leading** (5.5), **ii–V–I** (5.6), **minor-key
progressions** (5.7), **lead sheets** (5.8), **which mode over which chord** (6.7).

Conventions
- Lesson id `P.n`. Title VI · EN. "Làm được" = the one thing the learner can do afterwards.
- Durations: `w` whole, `h` half, `dh` dotted half, `q` quarter, `dq` dotted quarter, `e` eighth,
  `qr`/`er` rests, `~` tie. `|` = barline. Pitches in scientific notation (C4 = middle C).
- "Thử" = one ungraded inline question inside the lesson (same widget as the drill, one item).
- Practice ids in `CODE` exist today; ids in **NEW_ID** are new drills (table at the end).
- Words (owner rules + review): "bước" = one letter step on the staff; **"bậc" only for scale
  degrees**. A marked key is "phím tô đậm", never "phím sáng". English kept for: arpeggio, tension,
  mode, voice leading, cadence ("câu kết" beside it once), guide tones, lead sheet, vamp. No colour
  metaphors.
- Every hand-written melody was checked against the generator rules (see "Checked examples").

## Dependency map

Solid arrow = "Cần trước" (shown as "Nên học trước", never locked). Every arrow matches the lesson's
own "Cần trước" line.

```mermaid
flowchart TD
  subgraph P1[P1 Nốt & khuông]
    L11[1.1 Phím đàn] --> L12[1.2 Khuông + khoá Sol] --> L13[1.3 Đọc theo bước] --> L14[1.4 Dòng kẻ phụ]
    L13 --> L15[1.5 Khoá Fa]
    L14 --> L16[1.6 Cụm nốt]
    L15 --> L16
    L11 --> L17[1.7 Thăng giáng]
    L13 --> L17
  end
  subgraph P2[P2 Nhịp & phách]
    L21[2.1 Phách, ô nhịp] --> L22[2.2 Móc đơn] --> L23[2.3 Dấu lặng] --> L24[2.4 Chấm dôi, dấu nối]
    L24 --> L25[2.5 Nhịp 3/4]
    L24 --> L26[2.6 Phách mạnh, đảo phách]
    L24 --> L27[2.7 Đọc giai điệu]
  end
  L16 --> L27
  subgraph P3[P3 Quãng & hợp âm]
    L31[3.1 Quãng] --> L32[3.2 Hợp âm ba] --> L33[3.3 Hợp âm trên khuông]
    L32 --> L34[3.4 Hợp âm 7]
    L32 --> L35[3.5 Arpeggio]
    L34 --> L36[3.6 Thế đảo]
  end
  L17 --> L31
  L16 --> L33
  L15 --> L36
  subgraph P4[P4 Gam & giọng]
    L41[4.1 Gam trưởng] --> L42[4.2 Bậc 1–7] --> L43[4.3 Hoá biểu] --> L44[4.4 Nhận giọng]
    L42 --> L45[4.5 Giọng thứ]
    L43 --> L46[4.6 Giai điệu có hoá biểu]
  end
  L31 --> L41
  L27 --> L46
  subgraph P5[P5 Hợp âm trong giọng]
    L51[5.1 Hợp âm trên từng bậc] --> L52[5.2 I–V–vi–IV] --> L53[5.3 Cadence]
    L52 --> L54[5.4 Giai điệu + hợp âm]
    L52 --> L55[5.5 Voice leading] --> L56[5.6 ii–V–I] --> L57[5.7 Vòng giọng thứ]
    L54 --> L58[5.8 Lead sheet]
  end
  L42 --> L51
  L34 --> L51
  L26 --> L54
  L36 --> L55
  L45 --> L57
  L46 --> L58
  subgraph P6[P6 Modes]
    L61[6.1 Mode là gì] --> L62[6.2 Thang mode] --> L63[6.3 Mixolydian] --> L64[6.4 Dorian] --> L65[6.5 Lydian] --> L66[6.6 Phrygian] --> L67[6.7 Mode cho hợp âm]
  end
  L45 --> L61
  L51 --> L61
  L56 --> L67
  subgraph P7[P7 Tension & tai nghe]
    L71[7.1 Hợp âm 7 + ii–V–I] --> L72[7.2 Tension 9] --> L73[7.3 13] --> L74[7.4 ♯11] --> L75[7.5 11] --> L76[7.6 Tension kéo] --> L77[7.7 Gọi tên]
  end
  L34 --> L71
  L36 --> L71
  L53 --> L76
  L56 --> L76
  L63 -.-> L73
  L65 -.-> L74
  L64 -.-> L75
  L67 -.-> L72
  L57 -.-> L76
```

Dotted = "Liên kết" only (a link shown in the lesson, not a prerequisite). The tension lessons
7.1–7.5 need only P3 (7th chords and inversions): the mode each tension comes from is a link, so
the owner's top ear wish is reachable right after Part 3. The map marks it ("Có thể bắt đầu sau
Phần 3", LAYOUT §2).

No jumps, re-checked edge by edge after the review: reading a note needs the keyboard (1.1);
melodies need values up to dots/ties (2.4) and groups (1.6); intervals need half steps (1.7); the
major scale needs intervals and half/whole steps (3.1), arpeggios are a link; key signatures need
degrees (4.2: "bậc 7 là F♯"); numerals need degrees and 7th chords; voice leading needs inversions
(3.6, which needs the bass clef 1.5); modes need the relative minor and numerals; 6.7 needs ii–V–I;
tensions need 7th chords and inversions, pulling tensions also need cadences (5.3) and ii–V–I (5.6).
No dead ends: 5.3 leads to 7.6, 5.8 and 5.7 are endpoints of P5 with links onward.

---

## P1 · Nốt & khuông · Notes and the staff

Goal of the part: read any natural note in both clefs and ♯/♭ in the treble, alone or four at a time.

### 1.1 Phím đàn và tên nốt · Keys and note names
- **Làm được:** gọi tên bất kỳ phím trắng nào, cả tên chữ (C–B) và Đô–Rê–Mi, và biết đâu là C4.
- **Lý thuyết:**
  1. *Bảy chữ cái lặp lại.* Phím trắng có 7 tên, lặp lại suốt cây đàn: **C D E F G A B**, tức Đô Rê Mi
     Fa Sol La Si. Sau B lại là C.
  2. *Tìm C bằng phím đen.* Phím đen đi theo nhóm 2 và 3. **C luôn nằm ngay bên trái nhóm 2 phím đen.**
     F nằm ngay bên trái nhóm 3.
  3. *Quãng tám và số.* Từ một C lên C kế tiếp là một **quãng tám**. Mỗi quãng tám mang một số:
     C nằm giữa đàn là **C4** (Đô giữa). C cao hơn một quãng tám là C5, thấp hơn là C3. Nốt bạn vẫn
     bấm bằng tai đều có một tên như thế.
- **Ví dụ (cố định):** keyboard C4–C5, C4 marked, label "C4 · Đô giữa"; then the 2-black-key group
  outlined with C under it. Play C4 → C5 → C3: "cùng tên, khác độ cao".
- **Thử:** "Bấm F".
- **Thực hành:** **KEY_NAMES**.
- **Cần trước:** none. **Liên kết:** 1.2 (the same C4 on the staff), 1.7 (black keys get names).

### 1.2 Khuông nhạc và khoá Sol · The staff and the treble clef
- **Làm được:** chỉ ra C4, G4, C5 trên khoá Sol ngay khi nhìn thấy.
- **Lý thuyết:**
  1. *Năm dòng kẻ.* Khuông nhạc có 5 dòng kẻ và 4 khe giữa chúng. Nốt nằm **trên dòng** (dòng kẻ đi
     xuyên qua) hoặc **trong khe**. Càng lên cao trên khuông, nốt càng cao trên đàn.
  2. *Khoá Sol.* Ký hiệu đầu khuông cho biết dòng nào là nốt gì. Khoá Sol cuộn quanh **dòng thứ 2 từ
     dưới lên: đó là G4**. Khoá Sol dùng cho tay phải, phần giai điệu.
  3. *Ba nốt mốc.* Đừng học thuộc từng vị trí. Nhớ ba nốt: **C4** (một dòng kẻ phụ nhỏ dưới khuông),
     **G4** (dòng khoá Sol cuộn quanh), **C5** (khe thứ 3). Mọi nốt khác đọc ra từ nốt mốc gần nhất.
- **Ví dụ (cố định):** treble staff, whole notes C4 G4 C5, each labelled; tap each to hear it.
- **Thử:** G4 on the staff → tap the key.
- **Thực hành:** `TREBLE_LANDMARKS`.
- **Cần trước:** 1.1. **Liên kết:** 1.3, 1.5 (khoá Fa dùng cùng cách).

### 1.3 Đọc theo bước · Reading by steps
- **Làm được:** đọc mọi nốt C4–C5 bằng cách đếm bước từ nốt mốc.
- **Lý thuyết:**
  1. *Dòng – khe – dòng.* Từ một dòng lên khe ngay trên là **lên một bước** (sang chữ cái kế tiếp):
     E4 dòng dưới cùng, F4 khe đầu, G4 dòng 2. Từ một dòng lên dòng ngay trên là **nhảy quãng 3**:
     E4 lên G4.
  2. *Đếm từ mốc.* Thấy một nốt lạ, tìm nốt mốc gần nhất rồi đếm bước: "trên G4 một bước → A4".
     Lúc đầu đếm, dần dần mắt sẽ tự nhận. Nút "Tìm từ nốt mốc" hiện nốt mốc mờ cạnh nốt hỏi.
  3. *Tốc độ là đích.* Chương xong khi bạn đọc đúng và nhanh dưới 2,5 giây một nốt: đó là lúc bạn
     không còn phải đếm nữa.
- **Ví dụ (cố định):** "Bước lên rồi xuống" 4/4: `C4 q D4 q E4 q F4 q | G4 h G4 h | F4 q E4 q D4 h | C4 w`,
  each step marked +1/−1, the landmark G4 ghosted.
- **Thử:** A4 with the landmark ghost on.
- **Thực hành:** `TREBLE_LOW`, then `TREBLE_OCTAVE`.
- **Cần trước:** 1.2. **Liên kết:** 1.4, 1.6 (đọc hình dáng thay vì từng nốt).

### 1.4 Dòng kẻ phụ và vùng cao · Ledger lines and the high range
- **Làm được:** đọc D5–A5 và hiểu dòng kẻ phụ.
- **Lý thuyết:**
  1. *Khuông có thể nối dài.* Khi nốt cao hơn hay thấp hơn 5 dòng, người ta vẽ thêm **dòng kẻ phụ**
     ngắn chỉ cho nốt đó. C4 là dòng kẻ phụ đầu tiên bên dưới; A5 là dòng kẻ phụ đầu tiên bên trên.
  2. *Mốc thứ tư.* F5 là dòng trên cùng. Từ F5 đếm bước lên: G5 ngay trên khuông, A5 trên dòng kẻ phụ.
- **Ví dụ (cố định):** `C5 q E5 q G5 q A5 q | G5 q E5 e D5 e C5 h`.
- **Thực hành:** `TREBLE_HIGH`.
- **Cần trước:** 1.3. **Liên kết:** 1.6.

### 1.5 Khoá Fa · The bass clef
- **Làm được:** đọc E2–E4 trên khoá Fa, bắt đầu từ F3, C3, C4.
- **Lý thuyết:**
  1. *Khoá cho tay trái.* Khoá Fa có hai chấm kẹp **dòng thứ 2 từ trên xuống: đó là F3**. Khoá Fa ghi
     phần trầm: bass, tay trái.
  2. *Cùng một C4.* C4 trên khoá Sol (dòng phụ dưới) và C4 trên khoá Fa (dòng phụ trên) là **cùng một
     phím**. Hai khuông gặp nhau ở Đô giữa.
  3. *Mốc khoá Fa.* **F3** (giữa hai chấm), **C3** (khe thứ 2), **C4** (dòng phụ trên). Cùng một vị trí,
     hai khoá cho hai nốt khác hẳn nhau: dòng dưới cùng là E4 ở khoá Sol nhưng G2 ở khoá Fa. Đừng
     dịch từ khoá Sol, hãy đọc từ mốc riêng.
- **Ví dụ (cố định):** root bass line `C3 h G2 h | A2 h F2 h | C3 h G2 h | C3 w` heard under its chords
  (C G | Am F | C G | C), so the learner hears it as "tay trái".
- **Thực hành:** `BASS_LANDMARKS`, then `BASS`.
- **Cần trước:** 1.3. **Liên kết:** 3.6 (nốt bass quyết định thế đảo), 5.2.

### 1.6 Đọc cụm nốt · Reading groups by shape
- **Làm được:** đọc 4 nốt liền nhau bằng hình dáng: đi bước, nhảy, lặp lại.
- **Lý thuyết:**
  1. *Đọc như đọc chữ.* Không ai đánh vần từng chữ cái khi đọc. Với nốt nhạc cũng thế: đọc nốt đầu,
     rồi nhìn **hướng và khoảng cách**: lên một bước, xuống một bước, nhảy quãng 3.
  2. *Ba hình hay gặp.* Đi bước (dòng → khe → dòng), nhảy quãng 3 (dòng → dòng ngay trên, hay khe →
     khe), lặp lại (cùng chỗ). Ứng dụng tạo cụm 4 nốt chỉ từ ba hình này.
- **Ví dụ (cố định):** `E4 F4 G4 E4` (bước-bước-nhảy về), `G4 E4 C4 E4` (nhảy), `D4 D4 E4 F4`.
- **Thực hành:** `TREBLE_GROUPS`, `BASS_GROUPS`.
- **Cần trước:** 1.4, 1.5. **Liên kết:** 2.7, 3.3 (hợp âm là các bước nhảy quãng 3 chồng lên nhau).

### 1.7 Thăng, giáng, bình · Sharps, flats, naturals
- **Làm được:** đọc và bấm một nốt có ♯ hoặc ♭ trên khuông, và biết nửa cung là gì.
- **Lý thuyết:**
  1. *Nửa cung.* Hai phím sát nhau (tính cả phím đen) cách nhau **nửa cung**. Hai nửa cung là **một
     cung**. E–F và B–C không có phím đen ở giữa: chúng chỉ cách nhau nửa cung.
  2. *Dấu thăng ♯* nâng nốt lên nửa cung (F♯ = phím đen ngay bên phải F). *Dấu giáng ♭* hạ nửa cung
     (B♭ = phím đen ngay bên trái B). Một phím đen có hai tên: F♯ cũng là G♭. Tên nào dùng là tuỳ
     giọng (Phần 4).
  3. *Dấu đứng trước nốt, có hiệu lực cho nốt ở đúng vị trí đó đến hết ô nhịp.* F♯4 không làm F5 thăng.
     Dấu bình ♮ huỷ ♯/♭ trước đó. Qua vạch nhịp, dấu tự hết.
- **Ví dụ (cố định):** `F4 q F♯4 q G4 h | B4 q B♭4 q A4 h | F♯4 q G4 q F♮4 q E4 q`, with the note
  "Dấu ♮ ở ô 3 là bắt buộc: F♯ ở phách 1 còn hiệu lực đến hết ô, không có ♮ thì nốt này vẫn là F♯."
- **Thử:** B♭4 → tap the key.
- **Thực hành:** **ACCIDENTALS**.
- **Cần trước:** 1.1, 1.3. **Liên kết:** 3.1 (quãng đếm bằng nửa cung), 4.3.

---

## P2 · Nhịp & phách · Rhythm and meter

Goal of the part: count and tap any bar of quarters, halves, eighths, rests, dots, ties and simple
syncopation in 4/4 and 3/4, then read pitch and rhythm together. Can be done alongside P1.

### 2.1 Phách, ô nhịp, số chỉ nhịp · Beat, bar and time signature
- **Làm được:** giữ phách đều và gõ đúng nốt tròn, trắng, đen trong 4/4.
- **Lý thuyết:**
  1. *Phách là nhịp tim của bài.* Khi bạn nhún chân theo nhạc, mỗi cái nhún là một **phách**. Phách
     đều, không nhanh dần, không chậm dần.
  2. *Ô nhịp gom phách thành nhóm.* Vạch dọc trên khuông là **vạch nhịp**; giữa hai vạch là một **ô
     nhịp**. **4/4** ở đầu bài: số trên = 4 phách mỗi ô, số dưới = nốt đen là một phách.
  3. *Ba trường độ đầu tiên.* **Nốt đen** = 1 phách. **Nốt trắng** (đầu rỗng, có đuôi) = 2 phách.
     **Nốt tròn** (đầu rỗng, không đuôi) = 4 phách, cả ô. Đếm to "1 2 3 4" và gõ khi nốt bắt đầu,
     giữ cho đến hết.
- **Ví dụ (cố định):** `4/4 q q q q | h h | q q h | w`, counts `1 2 3 4` under bar 1, metronome on.
- **Thử:** tap bar 3 once.
- **Thực hành:** `TAP_LONG`.
- **Cần trước:** none. **Liên kết:** 2.2.

### 2.2 Móc đơn: chia đôi phách · Eighth notes
- **Làm được:** gõ đúng cặp móc đơn và đếm "1 và 2 và".
- **Lý thuyết:**
  1. *Chia đôi.* Một phách chia làm hai được hai **nốt móc đơn**, mỗi nốt nửa phách. Hai móc đơn đứng
     cạnh nhau được nối bằng một **gạch nối** cho dễ nhìn.
  2. *Đếm "và".* Đếm "**1** và **2** và **3** và **4** và". Phách rơi vào số, nửa sau rơi vào "và".
     Gạch nối không vắt qua giữa phách 2 và 3 trong 4/4, để mắt luôn thấy giữa ô.
- **Ví dụ (cố định):** `q e e q e e | e e e e h` counted `1 | 2 và | 3 | 4 và || 1 và 2 và | 3 4`.
- **Thực hành:** `TAP_EIGHTHS`.
- **Cần trước:** 2.1. **Liên kết:** 2.6.

### 2.3 Dấu lặng · Rests
- **Làm được:** nghỉ đúng độ dài, không gõ, và vẫn giữ phách.
- **Lý thuyết:**
  1. *Im lặng cũng có trường độ.* Mỗi trường độ có một **dấu lặng** dài bằng nó: lặng tròn (khối treo
     dưới dòng 4), lặng trắng (khối đặt trên dòng 3), lặng đen (nét gấp khúc), lặng móc đơn (giống
     số 7).
  2. *Vẫn đếm trong đầu.* Lặng không phải là dừng bài: phách vẫn chạy. Đếm thầm phách lặng, gõ lại
     đúng phách sau.
- **Ví dụ (cố định):** `q qr q qr | e e qr h | er e q q qr`.
- **Thực hành:** `TAP_RESTS`.
- **Cần trước:** 2.2. **Liên kết:** 2.6 (bắt đầu ở "và" là bước đầu của đảo phách).

### 2.4 Chấm dôi và dấu nối · Dots and ties
- **Làm được:** gõ nốt đen chấm dôi + móc đơn, nốt trắng chấm dôi, và nốt nối qua phách.
- **Lý thuyết:**
  1. *Chấm dôi cộng thêm một nửa.* Chấm sau nốt = dài thêm nửa chính nó. Trắng chấm dôi = 2 + 1 = 3
     phách. Đen chấm dôi = 1 + ½ = 1½ phách, gần như luôn đi với một móc đơn sau để tròn 2 phách.
  2. *Dấu nối gộp hai nốt cùng cao độ.* Một đường cong nối hai nốt **cùng một nốt** = bấm một lần, giữ
     cho cả hai. (Đường cong nối hai nốt *khác* nhau là luyến, chuyện khác.)
  3. *Hai cách viết, một âm thanh.* `dq e` và `q~e e` nghe giống hệt nhau. Dấu nối dùng khi nốt phải
     vắt qua giữa ô, nơi chấm dôi sẽ che mất phách 3.
- **Ví dụ (cố định):** `dq e q q | q~e e h | dh q`, and bar 1 written both ways side by side, played
  once: "cùng một âm thanh".
- **Thực hành:** `TAP_DOTS_TIES`, then `VALUES` (end-of-values check: all values and rests).
- **Cần trước:** 2.3. **Liên kết:** 2.5, 2.6, 2.7.

### 2.5 Nhịp 3/4 · Three-four time
- **Làm được:** đếm và gõ ô 3 phách, nghe được phách 1 nặng.
- **Lý thuyết:**
  1. *Ba phách một ô.* 3/4 = ba phách đen mỗi ô, đếm "**1** 2 3". Một nốt kín cả ô là **trắng chấm
     dôi**, vì nốt tròn (4 phách) không vừa.
  2. *Cảm giác đung đưa.* Phách 1 nặng, 2 và 3 nhẹ: nhịp của valse, của nhiều bài ballad 3 phách.
- **Ví dụ (cố định):** `3/4 q q q | h q | e e q q | dh` over an "um-pa-pa" left hand (C3 · E3G3 · E3G3).
- **Thực hành:** `TAP_THREE`.
- **Cần trước:** 2.4. **Liên kết:** 5.2.

### 2.6 Phách mạnh, phách yếu, đảo phách · Strong and weak beats, syncopation
- **Làm được:** nói phách nào mạnh trong 4/4, và gõ đúng một nốt "đẩy" (vào trước phách).
- **Lý thuyết:**
  1. *Không phải phách nào cũng bằng nhau.* Trong 4/4: phách **1 mạnh nhất**, phách **3 mạnh vừa**,
     2 và 4 yếu. Các "và" còn yếu hơn. Hợp âm thường đổi trên phách 1 (hay 3), giai điệu đặt nốt
     quan trọng ở đó (Bài 5.4 dùng điều này).
  2. *Đảo phách* là khi nốt bắt đầu ở chỗ yếu rồi **giữ qua** chỗ mạnh. Hay gặp nhất: nốt vào ở "và"
     của phách 4, nối sang phách 1 ô sau. Tai nghe như hợp âm đến sớm nửa phách, gọi là **push**.
  3. *Nhóm 3-3-2.* Tám móc đơn chia 3 + 3 + 2: `dq dq q`. Nhịp nền của rất nhiều bài pop; nó chỉ là
     chấm dôi và đảo phách bạn đã biết.
- **Ví dụ (cố định):** (a) push `q q q e e~ | q q h` (the last eighth of bar 1 tied into beat 1 of
  bar 2; the chord under it, C → F, changes on that eighth); (b) 3-3-2 `dq dq q | dq dq q` (from
  `Patterns`). Both with a click accenting 1 and 3.
- **Thực hành:** **TAP_SYNC**.
- **Cần trước:** 2.4. **Liên kết:** 5.4 (phách mạnh mang nốt hợp âm).

### 2.7 Đọc giai điệu: nốt và nhịp cùng lúc · Reading melodies
- **Làm được:** đọc một câu 2 ô có cả cao độ và trường độ, bấm đúng nốt, rồi nghe lại đúng nhịp.
- **Lý thuyết:**
  1. *Hai việc một lúc.* Mắt đọc **cao độ** (dòng hay khe) và **trường độ** (đầu nốt, đuôi, gạch
     nối). Đọc trước một nốt: khi tay bấm nốt này, mắt đã nhìn nốt sau.
  2. *Bắt đầu chậm.* Ở đây bạn bấm theo thứ tự, không bị tính giờ từng phách; ứng dụng chơi lại câu
     bạn vừa đọc đúng nhịp, để tai nối hình với tiếng.
  3. *Câu hỏi, câu đáp.* Nhiều câu nhạc đi thành cặp: câu đầu dừng lửng, câu sau về nhà. Nghe ví dụ:
     câu đầu dừng ở D, câu sau dừng ở C.
- **Ví dụ (cố định):** "Chiều qua ngõ", 4/4, treble, chords heard in playback `C | C G | C F | G C`:
  `E4 q D4 q C4 q E4 q | G4 e F4 e E4 q D4 h | E4 q G4 q A4 q C5 q | D5 e C5 e B4 q C5 h`.
- **Thực hành:** `TREBLE_MELODY`, `BASS_MELODY`.
- **Cần trước:** 2.4, 1.6. **Liên kết:** 4.2 (cùng câu, đổi giọng), 4.6, 5.4.

---

## P3 · Quãng & hợp âm · Intervals and chords

Goal of the part: build and recognise triads, 7th chords and inversions, on the keys and on the staff.

### 3.1 Quãng · Intervals
- **Làm được:** gọi tên quãng 3 thứ, 3 trưởng, 4 đúng, 5 đúng trên phím và trên khuông.
- **Lý thuyết:**
  1. *Quãng là khoảng cách giữa hai nốt.* Tên quãng = đếm chữ cái, tính cả hai đầu: C → E là C, D, E
     = 3 chữ → **quãng 3**. C → G = 5 chữ → **quãng 5**.
  2. *Cùng là quãng 3, có hai cỡ.* Đếm nửa cung, tính cả phím đen: C → E = 4 nửa cung = **3 trưởng**.
     C → E♭ = 3 nửa cung = **3 thứ**. Tên chữ cái giống nhau, số nửa cung khác nhau.
  3. *Quãng 4 và 5 "đúng".* C → F = 5 nửa cung (**4 đúng**), C → G = 7 nửa cung (**5 đúng**). Quãng 5
     nghe rỗng và vững: đó là khung của hầu hết hợp âm. Ở giữa, 6 nửa cung (như F → B) gọi là
     **tritone**, nghe căng; nó quay lại trong hợp âm giảm (3.2) và hợp âm 7 át (5.6).
  4. *Trên khuông.* Dòng → dòng ngay trên (hay khe → khe) là quãng 3. Dòng → khe ngay trên là quãng 2.
     Bỏ qua thêm một dòng hay khe là quãng 4, rồi 5.
- **Ví dụ (cố định):** C4–E4 (3 trưởng) then C4–E♭4 (3 thứ), each played together then one after
  the other; D4–A4 (5 đúng); F4–B4 (tritone), heard only.
- **Thử:** keys E4 + G4 marked → "3 thứ hay 3 trưởng?"
- **Thực hành:** `INTERVALS`, then **INTERVALS_STAFF**.
- **Cần trước:** 1.7. **Liên kết:** 3.2, 4.1.

### 3.2 Hợp âm ba · Triads: major, minor, diminished
- **Làm được:** xây hợp âm trưởng, thứ, giảm từ bất kỳ nốt gốc nào.
- **Lý thuyết:**
  1. *Hợp âm là quãng 3 chồng lên nhau.* Lấy một **nốt gốc**, thêm một quãng 3, thêm một quãng 3 nữa:
     C – E – G. Ba nốt, gọi là **hợp âm ba**. Đánh số theo nốt gốc: 1, 3, 5.
  2. *Thứ chỉ khác trưởng đúng một nốt: nốt 3.* Hợp âm **trưởng** = quãng 3 trưởng ở dưới (4 nửa
     cung), 3 thứ ở trên (3 nửa cung): C E G = **C**. Hợp âm **thứ** đổi chỗ hai quãng: 3 thứ ở dưới,
     3 trưởng ở trên: C E♭ G = **Cm**. Trên phím: hạ nốt giữa nửa cung.
  3. *Giảm = hai quãng 3 thứ.* B D F = **Bdim**. Từ nốt gốc lên nốt 5 chỉ có 6 nửa cung, tức tritone,
     nên hợp âm giảm nghe căng, không đứng yên được.
  4. *Cách đếm nhanh.* Trưởng = gốc, +4, +3. Thứ = gốc, +3, +4. A trưởng: A, +4 = C♯, +3 = E. Hợp âm
     trưởng có thể cần phím đen, tuỳ nốt gốc.
- **Ví dụ (cố định):** C (C4 E4 G4) → Cm (C4 E♭4 G4), A/B played, E♭ in persimmon on staff and keys;
  then A (A3 C♯4 E4). Mockup V2-3 is step 2.
- **Thử:** "Am có những nốt nào?" A C E / A C♯ E (mockup V2-4).
- **Thực hành:** `QUALITIES`, then `FIND_TRIADS`.
- **Cần trước:** 3.1. **Liên kết:** 3.3, 5.1 (mỗi bậc cho một loại hợp âm).

### 3.3 Hợp âm trên khuông · Chords on the staff
- **Làm được:** nhìn một hợp âm ba ở thế gốc trên khuông và bấm đúng.
- **Lý thuyết:**
  1. *Người tuyết.* Hợp âm ba ở thế gốc trên khuông là ba nốt chồng sát nhau, cùng nằm trên dòng
     (dòng – dòng – dòng) hoặc cùng trong khe.
  2. *Chỉ đọc nốt dưới cùng.* Nốt dưới cùng là nốt gốc. Hai nốt trên chỉ là "nhảy quãng 3, nhảy
     quãng 3": bạn không cần đọc từng nốt.
  3. *Ký hiệu hợp âm.* Phía trên khuông thường có chữ như C, Am, G7: nói cùng một điều, cho người đệm.
     Trưởng không có chữ kèm (C), thứ thêm "m" (Am), giảm thêm "dim".
- **Ví dụ (cố định):** C4 E4 G4 (all on lines: ledger, line 1, line 2), F4 A4 C5 (spaces 1, 2, 3),
  G4 B4 D5 (lines 2, 3, 4).
- **Thực hành:** **CHORD_READ**.
- **Cần trước:** 3.2, 1.6. **Liên kết:** 5.4.

### 3.4 Hợp âm 7 · Seventh chords
- **Làm được:** xây Cmaj7, C7, Cm7 và nói chúng khác nhau ở đâu.
- **Lý thuyết:**
  1. *Thêm một quãng 3 nữa.* Chồng thêm một quãng 3 lên hợp âm ba: nốt thứ tư cách nốt gốc một
     **quãng 7**. Hợp âm 7 có bốn nốt: 1, 3, 5, 7.
  2. *Ba loại hay gặp nhất.* **maj7** = hợp âm trưởng + 7 trưởng (11 nửa cung, ngay dưới nốt gốc cao):
     Cmaj7 = C E G B. **7** (gọi là 7 át) = hợp âm trưởng + 7 thứ (10 nửa cung): C7 = C E G B♭.
     **m7** = hợp âm thứ + 7 thứ: Cm7 = C E♭ G B♭.
  3. *Nghe.* maj7 êm và mở; 7 nghe như muốn đi tiếp; m7 là hợp âm thứ dịu hơn. Vì sao 7 "muốn đi":
     Bài 5.6.
  4. *Loại thứ tư, chỉ gọi tên.* **m7♭5** (nửa giảm) = hợp âm giảm + 7 thứ: Bm7♭5 = B D F A. Gặp lại ở
     Bài 5.1.
- **Ví dụ (cố định):** Cmaj7 → C7 → Cm7 played in a row, the note that changes marked each time
  (B → B♭, then E → E♭).
- **Thực hành:** `FIND_SEVENTHS`.
- **Cần trước:** 3.2. **Liên kết:** 3.6, 5.1, 7.1.

### 3.5 Arpeggio · Arpeggios
- **Làm được:** bấm 1-3-5-8 lên rồi xuống của bất kỳ hợp âm ba nào.
- **Lý thuyết:**
  1. *Hợp âm chơi từng nốt một.* Arpeggio = các nốt của hợp âm lần lượt từ dưới lên: 1 – 3 – 5 – 8
     (8 = nốt gốc cao hơn một quãng tám), rồi xuống 8 – 5 – 3 – 1.
  2. *Tay nhớ hình.* Người chơi bằng tai thường đã có sẵn những hình này; arpeggio chỉ cho nó một cái
     tên và một chỗ trên khuông: hai lần nhảy quãng 3, rồi một quãng 4 (từ 5 lên 8).
  3. *Trên đàn thật (không tính vào bài).* Tay phải ngón 1-2-3-5 khi lên, 5-3-2-1 khi xuống.
- **Ví dụ (cố định):** Am `A3 e C4 e E4 e A4 e A4 e E4 e C4 e A3 e`.
- **Thực hành:** `ARPEGGIOS`; "Xem thêm": the explore page "Từ hợp âm sang gam".
- **Cần trước:** 3.2. **Liên kết:** 4.1 (hợp âm + nốt lấp chỗ trống = gam).

### 3.6 Thế đảo · Inversions
- **Làm được:** nói nốt thấp nhất của hợp âm là 1, 3, 5 hay 7, và đọc ký hiệu C/E.
- **Lý thuyết:**
  1. *Cùng nốt, đổi nốt dưới cùng.* C E G với C dưới cùng = **thế gốc**. E dưới cùng = **thế đảo 1**.
     G dưới cùng = **thế đảo 2**. Hợp âm 7 có thêm **thế đảo 3** (nốt 7 dưới cùng).
  2. *Nốt bass đổi cảm giác.* Tên hợp âm không đổi, nhưng nốt dưới cùng đổi cảm giác nhiều hơn nốt
     trên cùng: C/E nghe nhẹ, chưa đứng hẳn; C/G nghe như đang chờ.
  3. *Ký hiệu gạch chéo.* C/E = hợp âm C, nốt bass E. Trước dấu gạch là hợp âm, sau là nốt tay trái.
  4. *Trên khuông.* Thế đảo không còn là "người tuyết": trong chồng nốt có một quãng 4. Nốt nằm ở trên
     quãng 4 đó là nốt gốc.
- **Ví dụ (cố định):** C → C/E → C/G: bass `C3 | E3 | G3` (bass clef) under the same right hand
  E4 G4 C5.
- **Thực hành:** **INVERSIONS**.
- **Cần trước:** 3.4, 1.5. **Liên kết:** 5.5, 7.1.

---

## P4 · Gam & giọng · Scales and keys

Goal of the part: build major and minor scales, think in degrees, read in a key signature.

### 4.1 Gam trưởng · The major scale
- **Làm được:** xây gam trưởng từ bất kỳ nốt nào bằng công thức cung – cung – nửa – cung – cung – cung – nửa.
- **Lý thuyết:**
  1. *Gam là các nốt của một giọng xếp theo thứ tự*, từ nốt chủ lên nốt chủ cao hơn. Gam Đô trưởng =
     các phím trắng từ C đến C.
  2. *Khoảng cách làm nên "trưởng".* Nhìn từng cặp nốt kề nhau: cung, cung, **nửa**, cung, cung, cung,
     **nửa**. Hai chỗ nửa cung là E–F và B–C.
  3. *Đổi nốt bắt đầu, giữ công thức.* Sol trưởng = G A B C D E **F♯** G. Phải là F♯: từ E lên nốt kế
     cần một cung, rồi từ đó lên G chỉ nửa cung.
  4. *Từ arpeggio đến gam.* Arpeggio 1-3-5-8 (Bài 3.5) cộng các nốt lấp chỗ trống 2, 4, 6, 7 chính là
     gam.
- **Ví dụ (cố định):** C major up on the staff with ∨ marks at E–F and B–C; then G major with F♯
  marked "chỗ công thức cần".
- **Thực hành:** **FIND_SCALE** (keyboard window starts on the root).
- **Cần trước:** 3.1. **Liên kết:** 3.5, 4.2, 6.1.

### 4.2 Bậc 1–7 · Scale degrees
- **Làm được:** nói một nốt là bậc mấy trong giọng (E là bậc 3 của C, bậc 6 của G).
- **Lý thuyết:**
  1. *Đánh số các nốt của gam.* Nốt chủ là **bậc 1**, rồi 2, 3 … 7. Trong Đô trưởng E là bậc 3; trong
     Sol trưởng E là bậc 6.
  2. *Đổi giọng, giữ số.* Một giai điệu chuyển sang giọng khác thì đổi tên nốt nhưng giữ nguyên số
     bậc. Người chơi bằng tai vẫn nghĩ như vậy: "câu này bắt đầu từ nốt 3".
  3. *Bậc 1 là nhà.* Câu nhạc dừng ở bậc 1 nghe xong hẳn. Bậc 7 nằm ngay dưới bậc 1 và muốn đi lên
     về nhà.
  4. *Đô–Rê–Mi trong ứng dụng là cố định:* Đô luôn là C. Để nói vị trí trong giọng, dùng số bậc.
- **Ví dụ (cố định):** "Chiều qua ngõ" bars 1–2 in C with degrees `3 2 1 3 | 5 4 3 2`, then in G
  (`G | G D`): `B4 q A4 q G4 q B4 q | D5 e C5 e B4 q A4 h`. Same numbers, same tune.
- **Thực hành:** **NAME_DEGREE**.
- **Cần trước:** 4.1. **Liên kết:** 4.3, 5.1, 6.2.

### 4.3 Hoá biểu · Key signatures
- **Làm được:** đọc nốt trong giọng G, D, F, B♭ mà không cần dấu trước từng nốt.
- **Lý thuyết:**
  1. *Viết một lần cho cả bài.* Giọng Sol trưởng luôn cần F♯ (bậc 7). Thay vì viết ♯ trước mọi nốt F,
     người ta đặt một dấu ♯ trên dòng F ở đầu mỗi dòng nhạc, ngay sau khoá: đó là **hoá biểu**.
  2. *Áp dụng cho mọi F.* Dấu ♯ trong hoá biểu áp dụng cho mọi nốt F, ở mọi quãng tám, suốt bài, trừ
     khi có dấu ♮ đứng trước nốt (dấu ♮ đó cũng chỉ có hiệu lực đến hết ô).
  3. *Đọc trong giọng.* Đọc tên nốt như bình thường (F), rồi nhớ "giọng này F là F♯". Nốt cần để ý
     là nốt hoá biểu đổi.
  4. *Bốn hoá biểu đầu tiên.* G: 1♯ (F♯). D: 2♯ (F♯ C♯). F: 1♭ (B♭). B♭: 2♭ (B♭ E♭).
- **Ví dụ (cố định):** a G-major line written twice, first with an F♯ accidental, then with the
  signature, played once: "cùng một bài". Line over `G | D G`: `B4 q A4 q G4 q B4 q | A4 q F♯4 q G4 h`.
- **Thực hành:** **KEY_READING**.
- **Cần trước:** 4.2, 1.7. **Liên kết:** 4.4, 4.6, 6.3.

### 4.4 Nhận giọng từ hoá biểu · Telling the key from the signature
- **Làm được:** nhìn hoá biểu (đến 3♯ / 3♭) và nói giọng trưởng của nó.
- **Lý thuyết:**
  1. *Thứ tự cố định.* Dấu thăng luôn thêm theo thứ tự F C G D A E B; dấu giáng theo thứ tự ngược lại
     B E A D G C F. Hoá biểu 2♯ luôn là F♯ C♯.
  2. *Với dấu thăng:* dấu ♯ cuối cùng là bậc 7, nốt chủ cao hơn nó nửa cung. F♯ C♯ → C♯ là bậc 7 →
     giọng D.
  3. *Với dấu giáng:* dấu ♭ áp chót là nốt chủ. B♭ E♭ → giọng B♭. Riêng 1♭ (chỉ B♭) là giọng F:
     nhớ thuộc.
  4. *Không có dấu nào:* Đô trưởng (hoặc La thứ, Bài 4.5).
- **Ví dụ:** signatures 1♯ G, 2♯ D, 3♯ A, 1♭ F, 2♭ B♭, 3♭ E♭; the circle of fifths shown as a
  picture, not drilled.
- **Thực hành:** **NAME_KEY**.
- **Cần trước:** 4.3. **Liên kết:** 4.5.

### 4.5 Giọng thứ và giọng song song · Minor keys and the relative minor
- **Làm được:** xây gam thứ tự nhiên, và biết Am dùng chung hoá biểu với C.
- **Lý thuyết:**
  1. *Công thức thứ.* Gam thứ tự nhiên: 1 2 ♭3 4 5 ♭6 ♭7. La thứ = các phím trắng từ A: A B C D E F G A.
  2. *Giọng song song.* La thứ dùng chung các nốt và chung hoá biểu (không dấu) với Đô trưởng. Giọng
     thứ song song nằm ở bậc 6 của giọng trưởng: Sol trưởng ↔ Mi thứ, Fa trưởng ↔ Rê thứ.
  3. *Cùng hoá biểu, sao biết trưởng hay thứ?* Nghe nốt nhà: câu dừng ở đâu, hợp âm đầu và cuối là
     gì. Dừng ở A, hợp âm Am → La thứ.
  4. *Gam này cũng là một mode tên Aeolian.* Phần 6 gặp lại.
- **Ví dụ (cố định):** "Chiều qua ngõ" bars 1–2 in C, then the same shape in A minor over
  `Am | Am Em`: `C5 q B4 q A4 q C5 q | E5 e D5 e C5 q B4 h` (cùng hoá biểu, nhà A, nghe buồn hơn).
- **Thực hành:** **FIND_SCALE** (minor items), **MAJOR_MINOR**.
- **Cần trước:** 4.2. **Liên kết:** 4.4, 5.7, 6.1.

### 4.6 Giai điệu có hoá biểu · Melodies in a key
- **Làm được:** đọc câu 2 ô trong giọng G hoặc F.
- **Lý thuyết:**
  1. *Thói quen trước khi đọc.* Nhìn hoá biểu, nói tên giọng, nhớ nốt bị đổi: giọng G, mọi F là F♯;
     giọng F, mọi B là B♭.
  2. *Rồi đọc như Bài 2.7.* Mắt đi trước tay một nốt. Khi gặp dòng hay khe của nốt bị đổi, tay tự sang
     phím đen.
- **Ví dụ:** the 4.3 line first (fixed), then generated items.
- **Thực hành:** **KEY_MELODY**.
- **Cần trước:** 4.3, 2.7. **Liên kết:** 5.4, 5.8.

---

## P5 · Hợp âm trong giọng · Harmony in a key

Goal of the part: name every chord of a key, play the common progressions, hear cadences, read a
lead sheet.

### 5.1 Hợp âm trên từng bậc · Diatonic chords and Roman numerals
- **Làm được:** nói hợp âm của bất kỳ bậc nào trong giọng trưởng, bản ba nốt và bản 7.
- **Lý thuyết:**
  1. *Chỉ dùng nốt của gam.* Dựng hợp âm ba trên mỗi bậc của Đô trưởng: C E G, D F A, E G B, F A C,
     G B D, A C E, B D F.
  2. *Loại hợp âm tự hiện ra.* Trưởng ở bậc 1, 4, 5; thứ ở bậc 2, 3, 6; giảm ở bậc 7. Đúng cho mọi
     giọng trưởng.
  3. *Số La Mã.* Gọi hợp âm theo bậc: chữ hoa = trưởng (I IV V), chữ thường = thứ (ii iii vi), vii° =
     giảm. Người chơi bằng tai nói "hợp âm 4": đó là IV.
  4. *Bản 7.* Thêm nốt 7, vẫn trong gam: Imaj7 ii7 iii7 IVmaj7 V7 vi7 viiø7 (ø = m7♭5). Trong Đô:
     Cmaj7 Dm7 Em7 Fmaj7 G7 Am7 Bm7♭5. Chỉ bậc 5 cho hợp âm 7 át.
- **Ví dụ (cố định):** the 7 triads of C on the staff, numerals under; tap each to hear.
- **Thực hành:** **FIND_NUMERAL** (triads first, then 7ths; viiø7 needs the new `HALF_DIM7` quality).
- **Cần trước:** 4.2, 3.4. **Liên kết:** 5.2, 6.1.

### 5.2 Vòng I–V–vi–IV · The I–V–vi–IV progression
- **Làm được:** chơi I–V–vi–IV và I–vi–IV–V ở C, G, F và gọi tên từng hợp âm.
- **Lý thuyết:**
  1. *Vòng hợp âm* là các hợp âm nối nhau theo thứ tự, thường mỗi hợp âm một ô, lặp lại.
  2. *Vòng hay gặp nhất trong pop:* I–V–vi–IV (ở C: C G Am F). Họ hàng của nó: I–vi–IV–V (C Am F G).
  3. *Mỗi hợp âm có một việc.* I và vi là nhà (chủ). IV và ii là rời nhà (hạ át). V là muốn quay về (át).
  4. *Vì dùng số, vòng chơi được ở mọi giọng.* Ở G: G D Em C.
- **Ví dụ (cố định):** "Bến nước", a 4-bar loop in C, `C | G | Am | F`:
  `E4 q G4 q C5 h | D5 q C5 q B4 h | C5 q B4 q A4 h | A4 q G4 q F4 h`; then the same in G.
- **Thực hành:** **PROG_PLAY**.
- **Cần trước:** 5.1. **Liên kết:** 5.3, 5.4, 5.5.

### 5.3 Câu kết (cadence) · Cadences
- **Làm được:** nghe một câu kết và nói: về nhà, kết nhẹ, lơ lửng, hay bất ngờ.
- **Lý thuyết:**
  1. *Hai hợp âm cuối quyết định.* Cadence (câu kết) là hai hợp âm cuối của một câu: chúng làm câu
     nghe xong hẳn hay còn tiếp.
  2. *Về nhà.* V → I: xong hẳn (authentic). IV → I: kết nhẹ, như thở ra (plagal).
  3. *Chưa về.* Dừng ở V: lơ lửng, câu còn tiếp (half). V → vi: tưởng về mà không, bất ngờ (deceptive).
  4. *Nghe bass.* V → I: bass xuống quãng 5 (G → C). V → vi: bass lên một bước (G → A).
- **Ví dụ (cố định):** one base phrase `C | Am | ? | ?` with four endings, one chord per bar, top
  voice in whole notes: authentic `G | C` (top `E5 | E5 | D5 | C5`), plagal `F | C` (`E5 | E5 | F5 | E5`),
  half `F | G` (`E5 | E5 | F5 | D5`), deceptive `G | Am` (`E5 | E5 | D5 | C5`, same top as authentic:
  only the bass tells them apart).
- **Thực hành:** **EAR_CADENCE**.
- **Cần trước:** 5.2. **Liên kết:** 5.6, 7.6.

### 5.4 Giai điệu và hợp âm · Melody over chords
- **Làm được:** nói một ô giai điệu hợp với hợp âm nào, nhìn nốt ở phách mạnh.
- **Lý thuyết:**
  1. *Phách mạnh mang nốt hợp âm.* Ở phách 1 và 3, giai điệu gần như luôn đặt nốt của hợp âm đang vang
     (Bài 2.6).
  2. *Nốt giữa.* Nốt ở phách yếu có thể là nốt hợp âm, **nốt lướt** (đi bước giữa hai nốt hợp âm, cùng
     hướng) hay **nốt thêu** (bước ra rồi bước về đúng nốt cũ).
  3. *Cách nhận.* Muốn biết một ô hợp với hợp âm nào: nhìn nốt ở phách 1 và 3, chúng gần như đánh vần
     hợp âm.
- **Ví dụ (cố định):** `E4 q F4 q G4 q E4 q` over C (E, G on beats 1, 3 = nốt hợp âm, F = nốt lướt);
  same rhythm `F4 q G4 q A4 q C5 q` over F.
- **Thực hành:** **CHORD_FOR_MELODY**.
- **Cần trước:** 5.2, 2.6. **Liên kết:** 5.8, Melody generation.

### 5.5 Nối hợp âm mượt (voice leading) · Voice leading
- **Làm được:** chuyển C → Am → F → G mà tay dời ít nhất.
- **Lý thuyết:**
  1. *Tay không cần nhảy.* Khi đổi hợp âm: giữ lại nốt chung, các nốt khác đi tới nốt gần nhất. Cách
     nối như vậy gọi là voice leading.
  2. *Từng bước.* C (C E G) → Am (C E A): giữ C và E, chỉ G lên A. Am → F (C F A): giữ C và A, E lên F.
     F → G: không có nốt chung, mỗi nốt đi tới nốt gần nhất: B D G.
  3. *Thế đảo làm việc này.* Các hợp âm sau không còn ở thế gốc (Bài 3.6) nhưng nghe liền mạch.
  4. *Bass cũng đi liền.* C | G/B | Am | F: bass đi bước C B A, rồi xuống quãng 3 tới F.
- **Ví dụ (cố định):** right hand C `C4 E4 G4` → Am `C4 E4 A4` → F `C4 F4 A4` → G `B3 D4 G4`; notes
  that stay drawn grey, moving ones persimmon. Bass version `C3 | B2 | A2 | F2`.
- **Thực hành:** **NEAREST_VOICING**.
- **Cần trước:** 5.2, 3.6. **Liên kết:** 5.6, 7.7.

### 5.6 ii–V–I · The ii–V–I
- **Làm được:** chơi Dm7 – G7 – Cmaj7 ở C, F, B♭, G và chỉ ra nốt 3, 7 dịch nửa cung.
- **Lý thuyết:**
  1. *Câu kết của jazz.* ii7 → V7 → Imaj7 (Dm7 → G7 → Cmaj7): rời nhà, muốn về, về nhà.
  2. *Guide tones.* Nốt 3 và 7 của mỗi hợp âm nói lên loại hợp âm. Nghe chúng nối nhau: 7 của Dm7 (C)
     xuống nửa cung thành 3 của G7 (B); 7 của G7 (F) xuống nửa cung thành 3 của Cmaj7 (E).
  3. *Vì sao V7 muốn về.* B và F trong G7 cách nhau một tritone (Bài 3.1). Tritone này tan ra khi B lên
     C và F xuống E.
  4. *Bấm gọn (shell).* Tay trái nốt gốc, tay phải chỉ 3 và 7.
- **Ví dụ (cố định):** `Dm7 | G7 | Cmaj7 | Cmaj7`, right hand `F4 C5 | F4 B4 | E4 B4 | E4 B4`, bass
  `D3 | G2 | C3 | C3`, guide tones marked.
- **Thực hành:** **PROG_PLAY** (ii–V–I items); link "nghe ba loại 7" → `EAR_SEVENTHS`.
- **Cần trước:** 5.5. **Liên kết:** 6.7, 7.6, 7.7.

### 5.7 Vòng giọng thứ · Minor-key progressions
- **Làm được:** chơi i–♭VI–♭VII–i và iiø7–V7–i ở La thứ và Rê thứ.
- **Lý thuyết:**
  1. *Hợp âm của gam thứ.* Trên La thứ tự nhiên: i ii° ♭III iv v ♭VI ♭VII (Am Bdim C Dm Em F G). Bản 7:
     i7 iiø7 ♭IIImaj7 iv7 v7 ♭VImaj7 ♭VII7.
  2. *Vòng thứ hay gặp:* i–♭VI–♭VII–i (Am F G Am).
  3. *Mượn V7.* Hợp âm v (Em) yếu, không kéo về nhà. Người ta nâng bậc 7 (G thành G♯) để có V7 = E7:
     iiø7–V7–i (Bm7♭5 E7 Am) là ii–V–I của giọng thứ. Gam có bậc 7 nâng gọi là **thứ hoà âm**
     (harmonic minor); ở đây chỉ cần biết nó tồn tại.
  4. *Liên kết với tension.* ♭9 và ♭13 của G7 (A♭, E♭) là nốt của Đô thứ, nên G7♭9 về Cm rất tự
     nhiên; về C trưởng cũng được (Bài 7.6).
- **Ví dụ (cố định):** `Am | F | G | Am` and `Bm7♭5 | E7 | Am | Am`.
- **Thực hành:** **FIND_NUMERAL** (minor items), **PROG_PLAY** (minor items).
- **Cần trước:** 5.6, 4.5. **Liên kết:** 6.6, 7.6.

### 5.8 Đọc lead sheet · Reading a lead sheet
- **Làm được:** đọc một câu 4 ô có ký hiệu hợp âm: bấm giai điệu và nốt gốc của từng hợp âm.
- **Lý thuyết:**
  1. *Lead sheet* = một dòng giai điệu + ký hiệu hợp âm phía trên. Đây là thứ người chơi thật hay đọc
     nhất.
  2. *Thứ tự đọc.* Hoá biểu → giọng. Nhìn hợp âm từng ô. Đọc giai điệu, nhớ nốt ở phách mạnh là nốt
     hợp âm.
  3. *Hai tay.* Tay trái chỉ cần nốt gốc mỗi khi hợp âm đổi; tay phải đọc giai điệu.
- **Ví dụ (cố định):** F major, `F | Dm | B♭ | C F`:
  `A4 q G4 q F4 q A4 q | A4 q B♭4 q A4 h | D5 q C5 q B♭4 q D5 q | C5 q B♭4 q A4 h`.
- **Thực hành:** **LEAD_SHEET**.
- **Cần trước:** 5.4, 4.6. **Liên kết:** 5.2.

---

## P6 · Modes

The aim (owner): a *feeling* that modes exist and what they're for, not every scale. Mode mới
lessons stay hear-first (Nghe → Đổi nốt → Đặt tên, F-5): the theory screens below come **after**
"Đặt tên", never before. A Mode mới lesson is done when "Đặt tên" is reached (the mode is in
`modesMet`, already saved). 6.1, 6.2 and 6.7 are done by their drill goals.

### 6.1 Mode là gì · What a mode is
- **Làm được:** nói tên mode khi biết nốt nhà và chỉ dùng phím trắng.
- **Lý thuyết:**
  1. *Cùng bảy nốt, nhà khác.* Lấy bảy phím trắng của Đô trưởng nhưng đặt nhà ở D: tay trái giữ D,
     tay phải đi D E F G A B C D. Nghe khác hẳn Đô trưởng, dù không có nốt nào mới.
  2. *Mode là gam nhìn từ một nhà khác.* Bảy nốt của Đô trưởng cho bảy mode, mỗi mode bắt đầu từ một
     phím trắng: C Ionian, D Dorian, E Phrygian, F Lydian, G Mixolydian, A Aeolian, B Locrian.
  3. *Nhà do bass quyết định.* Nhà được quyết định bởi nốt bass và hợp âm lặp lại (vamp), không phải
     bởi danh sách nốt.
  4. *Bạn đã biết hai mode.* Ionian = gam trưởng (4.1). Aeolian = gam thứ tự nhiên (4.5).
- **Ví dụ (cố định):** the white keys up over a C drone, then over a D drone.
- **Thực hành:** ladder "Cùng họ" (view) + **MODE_FROM_HOME**.
- **Cần trước:** 4.5, 5.1. **Liên kết:** 6.2.

### 6.2 Thang mode: hạ từng nốt một · The mode ladder
- **Làm được:** xếp 7 mode trên cùng một nốt nhà, mỗi hàng hạ một nốt, và chỉ ra nốt đặc trưng.
- **Lý thuyết:**
  1. *Giữ nhà cố định.* Giờ giữ nhà ở C và so bảy mode. Xếp chúng sao cho mỗi hàng xuống, đúng một nốt
     hạ nửa cung.
  2. *Thứ tự:* Lydian (♯4) → Ionian (hạ 4) → Mixolydian (hạ 7) → Dorian (hạ 3) → Aeolian (hạ 6) →
     Phrygian (hạ 2) → Locrian (hạ 5).
  3. *Nốt đặc trưng.* Mỗi mode có một nốt làm nó khác mode gần nhất cùng loại (trưởng hay thứ):
     Mixolydian ♭7, Dorian 6 (không giáng), Lydian ♯4, Phrygian ♭2.
  4. *Locrian* có bậc 5 giáng; hợp âm nhà là m7♭5. Hiếm khi làm nhà, ứng dụng để sau.
- **Ví dụ:** the ladder on C (existing F-6 screen).
- **Thực hành:** ladder "Cùng gốc" + **NAME_MODE**.
- **Cần trước:** 6.1. **Liên kết:** 6.3–6.6.

### 6.3 Mixolydian
- **Làm được:** nghe ♭7 và vòng I–♭VII, và biết Mixolydian là gam của hợp âm 7 át.
- **Lý thuyết** (after Đặt tên):
  1. Mixolydian = gam trưởng với bậc 7 hạ (♭7). Trên G: G A B C D E F G, chỉ phím trắng, nhà G.
  2. Nốt ♭7 cho hợp âm ♭VII trưởng: vamp I–♭VII (G – F) là âm thanh của rock và blues-rock.
  3. G7 = G B D F: cả bốn nốt nằm trong G Mixolydian. Vì thế Mixolydian là gam của hợp âm 7 át.
- **Ví dụ:** vamp `G | F | G | F` (existing `ModeUses`).
- **Thực hành:** Mode mới Mixolydian; link Phòng mode.
- **Cần trước:** 6.2. **Liên kết:** 7.3 (13 trên 7 át).

### 6.4 Dorian
- **Làm được:** nghe bậc 6 không giáng trong một nhà thứ, và vòng i–IV.
- **Lý thuyết:**
  1. Dorian = gam thứ với bậc 6 không giáng. Trên D: D E F G A B C D.
  2. Bậc 6 (B) làm hợp âm IV thành trưởng: vamp i–IV (Dm7 – G7) nghe thứ nhưng bớt buồn hơn Aeolian.
     Hay gặp trong soul, funk, R&B.
  3. Dorian là gam của ii7 trong giọng trưởng: Dm7 trong Đô trưởng.
- **Ví dụ:** vamp `Dm7 | G7`.
- **Thực hành:** Mode mới Dorian; link Phòng mode.
- **Cần trước:** 6.3. **Liên kết:** 7.5 (11 trên m7).

### 6.5 Lydian
- **Làm được:** nghe ♯4 và vòng I–II.
- **Lý thuyết:**
  1. Lydian = gam trưởng với bậc 4 nâng (♯4). Trên F: F G A B C D E F.
  2. ♯4 (B) làm hợp âm II thành trưởng: vamp I–II (Fmaj7 – G/F) nghe lơ lửng, hay dùng trong nhạc phim.
  3. Lydian là gam của IVmaj7: Fmaj7 trong Đô trưởng.
- **Ví dụ:** vamp `Fmaj7 | G/F`.
- **Thực hành:** Mode mới Lydian; link Phòng mode.
- **Cần trước:** 6.4. **Liên kết:** 7.4 (♯11).

### 6.6 Phrygian
- **Làm được:** nghe ♭2 ngay trên nốt nhà, và vòng i–♭II.
- **Lý thuyết:**
  1. Phrygian = gam thứ với bậc 2 hạ (♭2). Trên E: E F G A B C D E.
  2. ♭2 nằm sát trên nốt nhà; vamp i–♭II (Em – F/E) là âm thanh của flamenco và metal.
  3. ♭9 trên hợp âm 7 át cũng là nốt này nhìn từ V (Bài 7.6).
- **Ví dụ:** vamp `Em | F/E`.
- **Thực hành:** Mode mới Phrygian; link Phòng mode.
- **Cần trước:** 6.5. **Liên kết:** 5.7, 7.6.

### 6.7 Mode cho hợp âm · Which mode over which chord
- **Làm được:** chọn mode cho Imaj7, ii7, IVmaj7, V7 trong một giọng trưởng.
- **Lý thuyết:**
  1. *Mỗi hợp âm mượn mode bắt đầu từ bậc của nó.* Trong Đô trưởng: Cmaj7 (I) → C Ionian, Dm7 (ii) →
     D Dorian, Fmaj7 (IV) → F Lydian, G7 (V) → G Mixolydian.
  2. *Không đổi nốt, đổi nhà.* Cả bốn mode dùng chung các phím trắng; bạn chỉ đổi nốt nhà theo hợp âm.
  3. *Tension sinh ra ở đây.* 11 trên m7 đến từ Dorian, 13 trên 7 át từ Mixolydian, ♯11 trên maj7 từ
     Lydian. Trên Imaj7 (Ionian), bậc 4 (11) va với nốt 3 nên thường tránh: dùng ♯11, hoặc không thêm.
- **Ví dụ (cố định):** `Dm7 | G7 | Cmaj7 | Fmaj7`, each chord's mode shown on the keyboard (window
  on the chord root).
- **Thực hành:** **MODE_FOR_CHORD**; "Xem thêm" the explore page "Từ hợp âm sang gam".
- **Cần trước:** 6.6, 5.6. **Liên kết:** 7.2.

---

## P7 · Tension & tai nghe · Tensions and the ear

All voicings come from `Tensions.voicing` (LH root + 7th, RH 3rd, 5th, tension on top; 13/♭13 drop
the 5th), so the lesson sounds like its chapter. Categories before names (owner plan).
7.1–7.5 need only Part 3.

### 7.1 Nghe ba loại hợp âm 7 · Hearing 7th chords (+ ii–V–I in two screens)
- **Làm được:** nghe và gọi tên maj7 / 7 / m7, ở bất kỳ thế đảo nào.
- **Lý thuyết:**
  1. *Ôn ba loại.* maj7 (C E G B), 7 (C E G B♭), m7 (C E♭ G B♭). Nghe: maj7 êm, 7 muốn đi tiếp, m7 dịu.
  2. *Đảo không đổi tên.* Chương này chơi cả bốn thế đảo (Bài 3.6): tai phải nhận ra loại hợp âm,
     không phải nốt bass.
  3. *ii–V–I trong một màn.* Dm7 → G7 → Cmaj7: rời nhà → muốn về → về nhà. Mọi chương tension sau đặt
     tension lên hợp âm 7 át ở giữa và nghe nó đi về. Chi tiết ở Bài 5.6, không bắt buộc trước.
- **Ví dụ (cố định):** Cmaj7, C7, Cm7, each in root position and 1st inversion; ii–V–I in C with
  `voicing()`: Dm7 `D2 C3 | F4 A4`, G7 `G2 F3 | B4 D5`, Cmaj7 `C2 B2 | E4 G4`.
- **Thực hành:** `EAR_SEVENTHS`.
- **Cần trước:** 3.4, 3.6. **Liên kết:** 5.6.

### 7.2 Tension là gì: 9 · What a tension is: the 9
- **Làm được:** nghe một hợp âm 7 có hay không có 9.
- **Lý thuyết:**
  1. *Tension là nốt của gam thêm lên trên hợp âm 7*, cao hơn một quãng tám: 9 = bậc 2, 11 = bậc 4,
     13 = bậc 6. Hợp âm giữ tên và việc của nó; tension chỉ thêm một lớp.
  2. *Lúc đầu, tension nằm trên cùng*, vì tai nghe nốt trên cùng rõ nhất. Sau đó nó sẽ nằm lẫn bên
     trong.
  3. *9 là tension êm nhất.* Cmaj7 thêm D: không cần đi đâu.
- **Ví dụ (cố định):** Cmaj7 `C2 B2 | E4 G4` vs Cmaj7(9) `C2 B2 | E4 G4 D5`, A/B.
- **Thực hành:** `EAR_NINTH`.
- **Cần trước:** 7.1. **Liên kết:** 6.7.

### 7.3 13 trên hợp âm 7 át · The 13
- **Làm được:** nghe một hợp âm 7 át có hay không có 13.
- **Lý thuyết:**
  1. *13 = bậc 6, cao một quãng tám.* Trên G7 là E: G7(13) bỏ nốt 5 để 13 nghe rõ.
  2. *13 đến từ Mixolydian* (Bài 6.3): G Mixolydian có E.
  3. *Trong ii–V–I*, 13 (E) đứng yên và thành nốt 3 của Cmaj7: êm.
- **Ví dụ (cố định):** G7 `G2 F3 | B4 D5` vs G7(13) `G2 F3 | B4 E5`.
- **Thực hành:** `EAR_THIRTEENTH`.
- **Cần trước:** 7.2. **Liên kết:** 6.3.

### 7.4 ♯11 · The ♯11 (Lydian)
- **Làm được:** nghe một hợp âm maj7 có hay không có ♯11.
- **Lý thuyết:**
  1. *Vì sao không phải 11.* Trên hợp âm trưởng, 11 thường (F trên Cmaj7) đứng ngay trên nốt 3 (E)
     nửa cung và va với nó. Người ta nâng nó lên: ♯11.
  2. *♯11 là nốt đặc trưng của Lydian* (Bài 6.5). Fmaj7♯11: ♯11 = B.
  3. *Nghe:* lơ lửng, không muốn đi đâu.
- **Ví dụ (cố định):** Fmaj7 `F2 E3 | A4 C5` vs Fmaj7♯11 `F2 E3 | A4 C5 B5`.
- **Thực hành:** `EAR_SHARP_ELEVEN`.
- **Cần trước:** 7.3. **Liên kết:** 6.5.

### 7.5 11 trên m7 · The 11 on a minor 7th
- **Làm được:** nghe một hợp âm m7 có hay không có 11.
- **Lý thuyết:**
  1. *Trên hợp âm thứ, 11 không va.* Nốt 3 là ♭3, cách 11 một cung. Dm7 thêm G = Dm7(11).
  2. *11 trên m7 đến từ Dorian* (Bài 6.4).
  3. *Âm thanh "mở"* của nhiều vamp soul/funk.
- **Ví dụ (cố định):** Dm7 `D2 C3 | F4 A4` vs Dm7(11) `D2 C3 | F4 A4 G5`.
- **Thực hành:** `EAR_ELEVEN`.
- **Cần trước:** 7.4. **Liên kết:** 6.4.

### 7.6 Tension kéo · Pulling tensions
- **Làm được:** nghe tension trên hợp âm 7 át và nói: êm hay kéo.
- **Lý thuyết:**
  1. *Hai nhóm.* **Êm**: 9, 13 (nốt của gam, không cần đi đâu). **Kéo**: ♭9, ♯9, ♭13 (nốt ngoài gam,
     đứng cách một nốt của hợp âm sau nửa cung).
  2. *Chỉ trên 7 át.* Tension kéo hay gặp trên V7 ngay trước khi về I: chúng làm V muốn về hơn nữa.
  3. *Nghe nốt trên cùng.* Tension êm đi một cung hoặc đứng yên; tension kéo trượt nửa cung vào hợp
     âm sau.
  4. *Về trưởng hay thứ đều được.* ♭9 và ♭13 cũng là nốt của giọng thứ (Bài 5.7), nên chúng về i rất
     tự nhiên; ứng dụng cho chúng về Imaj7.
- **Ví dụ (cố định):** `Dm7 | G7(9) | Cmaj7` vs `Dm7 | G7(♭9) | Cmaj7`; top voice A5 → G5 vs A♭5 → G5.
- **Thực hành:** `EAR_SMOOTH_PULL`.
- **Cần trước:** 7.5, 5.3, 5.6. **Liên kết:** 5.7, 6.6.

### 7.7 Gọi tên tension trong ii–V–I · Naming tensions in a ii–V–I
- **Làm được:** gọi tên 9 / 13 / ♭9 / ♯9 / ♭13 trên hợp âm V.
- **Lý thuyết:**
  1. *Bước 1: êm hay kéo* (Bài 7.6).
  2. *Nếu êm:* 13 đứng yên và thành nốt 3 của I. 9 xuống một cung, về nốt 5 của I.
  3. *Nếu kéo, nghe nó rơi vào đâu trong I.* ♭9 rơi vào **nốt 5** (nghe yên, về nhà). ♯9 rơi vào **nốt 6**
     (13 của I). ♭13 rơi vào **nốt 9** của I (nghe vẫn còn mở).
  4. *Hai cặp hay lẫn* có màn A/B riêng: ♭9 vs ♯9, rồi ♯9 vs ♭13. Nốt đến được tô đậm trên phím.
- **Ví dụ (cố định):** the five versions of `Gm7 | C7(x) | Fmaj7` (key F): 9 D → C, 13 A → A, ♭9 D♭ → C,
  ♯9 D♯ → D, ♭13 A♭ → G (top voice; landing note marked in Fmaj7).
- **Thực hành:** `EAR_NAME_DOMINANT`.
- **Cần trước:** 7.6. **Liên kết:** 5.5.

Later, not a lesson yet: the same questions inside a mix (bass, pad, drums with mutable layers),
then dictation (owner plan).

---

## New drills

Sizes: **S** = data on an existing screen; **M** = a variant of a screen or the generator;
**L** = new grading or a new question type.

| Id | Lesson | Screen | Size | What changes |
|---|---|---|---|---|
| KEY_NAMES | 1.1 | FindChord (one key) | S | no staff, prompt "Bấm F" |
| ACCIDENTALS | 1.7 | Reading ChapterScreen | S | `ReadingChapter` notes with ♯/♭, treble C4–C5, no E♯/B♯/C♭/F♭; goal 20 ≥ 90 %, < 3 s |
| TAP_SYNC | 2.6 | TapScreen | M | 2-bar items (a tie across the barline): two bars on one line or a line break; `TapTimeline` over 8 beats |
| INTERVALS_STAFF, CHORD_READ, NAME_KEY, CHORD_FOR_MELODY | 3.1, 3.3, 4.4, 5.4 | NameIt / FindChord | M once, then S | prompt = a `Score` on a staff instead of lit keys |
| INVERSIONS, NAME_DEGREE, MODE_FROM_HOME, NAME_MODE, MODE_FOR_CHORD | 3.6, 4.2, 6.1, 6.2, 6.7 | NameIt | S | answer chips: 1/3/5/7; 1–7; mode names |
| FIND_SCALE | 4.1, 4.5 | FindChord (7 keys) | S | keyboard window starts on the root (`lowMidi` = root, 8 white keys) |
| KEY_READING | 4.3 | Reading ChapterScreen | S | `Score.key` set; graded by spelled pitch class |
| KEY_MELODY | 4.6 | Reading (melody) | M | melody generator v2 (keys + chords) |
| FIND_NUMERAL | 5.1, 5.7 | FindChord | S + S | prompt = key + numeral; needs `ChordQuality.HALF_DIM7` (0 3 6 10, "m7♭5", "7 nửa giảm") before viiø7/iiø7 items |
| PROG_PLAY | 5.2, 5.6, 5.7 | FindChord | M | 4 prompts in a row, then the loop played |
| LEAD_SHEET | 5.8 | Reading (melody) + PROG_PLAY | M | KEY_MELODY with chord symbols; after reading, tap each chord's root |
| EAR_CADENCE, MAJOR_MINOR | 5.3, 4.5 | EarChapterScreen | L | a phrase-based question type beside `EarQuestion` (chord + tension): plays a phrase, 4 or 2 name chips |
| NEAREST_VOICING | 5.5 | FindChord | L | exact pitches; previous chord ghosted; **graded right when total movement ≤ the smallest possible + 2 half steps** (so F→G accepts `B3 D4 G4` and `D4 G4 B4`, both 6); each item carries its keyboard window (e.g. B3–C5 via `PianoKeyboard(lowMidi, whiteCount)`) |

Plus: `PianoKeyboard` takes an optional spelling per key (`Map<Int, Pitch>`) so a lesson figure's
content description says "Mi giáng, E♭4", not "Rê thăng" (review, Must 10).

---

## Melody generation (deterministic, for unlimited fresh examples)

**Is "write a melody that fits the chords" a blocker for a model?** No. Fitting chords is a
mechanical constraint (which pitches go on which beats), so a rule-based generator gets it right by
construction and a test checks every output. Hand-written lines are a different story: the first
draft of this curriculum had 3 of about 8 fixed examples breaking these rules (found by review).
So **every fixed example goes through the same validator in a unit test before the owner hears
it**; the owner then judges musicality, which no rule checks.

### Inputs
`key` (spelled, major or natural minor), `progression` (one chord per bar, or two per bar from P5),
`time` (4/4 or 3/4), `bars` (2 or 4), `level` (range and rhythm cells), `seed` (same seed = same
melody, for tests and "Nghe lại").

### Rhythm (first, independent of pitch)
1. Cells per level = the cells of the rhythm chapters already done: L1 `q q h`; L2 + `e e`;
   L3 + rests `qr`, `er e`; L4 + `dq e`, `q~e e`; L5 + `e q e` and a push into the next bar.
2. **Motif:** in 4 bars, bar 3 repeats bar 1's rhythm (shape A B A C); in 2 bars, bar 2 may repeat
   bar 1's rhythm with the last cell lengthened.
3. **Last bar** ends with a note of ≥ 2 beats (`h`, `w`, `dh` in 3/4) starting on beat 1 or 3.
4. No rest on beat 1 of bar 1 below L3; never two rests in a row.

### Pitch
5. **Strong beats** (4/4: beats 1 and 3; 3/4: beat 1) and every note **longer than one beat**: a
   **chord tone** of the chord sounding at that moment.
6. **Weak beats / off-beats:** a chord tone, a **passing tone** (a step from the note before and a
   step to the note after, same direction) or a **neighbour tone** (step away, then back to the
   same note). Nothing else.
7. **Motion:** mostly steps; skips of a 3rd or 4th only **between chord tones**; at most one leap
   ≥ 5th per phrase, followed by a step the other way. No tritone leap, no more than 2 skips in a
   row, no note more than twice in a row.
8. **Range per level** (inside the reading range already learned): L1 C4–G4 (G2–D3 in bass),
   L2 C4–C5, L3 C4–E5, L4 B3–G5, L5 A3–A5. Span of one phrase ≤ a 9th.
9. **Phrase endings:** a phrase ending on I ends on **degree 1 or 3** on a strong beat; a phrase
   ending on V (half cadence) ends on **2, 5 or 7**; a loop ends on a chord tone of its last chord.
   The note before the last moves by step. Bar 2 of a 4-bar phrase ends on a long chord tone that
   isn't 1 (a comma, not a full stop).
10. **Start** on 1, 3 or 5 of the first chord.
11. **Spelling:** scale notes from the key (F♯ in G, B♭ in F), **chord tones from the chord**. In
    minor, the raised 7th (G♯ in A minor) is allowed over V/V7 only. Never `Pitch.sharpOf`.
12. **Search:** left to right with a small backtrack (no legal note → redo the last 2 notes); reseed
    after 50 failures.
13. **Backing:** left hand plays the chord root (C2–B2 as `Sounds.voicing`) on each chord change,
    the triad above it (or comping per level), so the fit is heard.
14. **CHORD_FOR_MELODY items:** a bar is kept only if its strong-beat notes fit **exactly one** of
    the offered chords (C / F / G). Example rejected: strong beats G and G (fits C and G). Example
    kept: strong beats E and G (only C holds both).

`MelodyRules.validate(melody, chords, key)` checks 3 and 5–11 and runs over 10 000 seeds per level
in a unit test, and over every fixed example.

Progressions the generator draws from: I–IV–V–I, I–V–vi–IV, I–vi–IV–V, vi–IV–I–V, ii–V–I–I, and in
minor i–♭VI–♭VII–i, i–iv–v–i, iiø–V–i–i. 3/4 uses the same, one chord per bar.

### Checked examples

All hand-written melodies were run through `docs/design/v2/validate_examples.py` (a Python
version of rules 3, 5–11, 2026-12-20). All pass:

| Example | Lesson | Result |
|---|---|---|
| "Chiều qua ngõ", 4 bars, C, `C | C G | C F | G C` | 2.7 | OK (ends 7→1 on beat 3; call ends on 2 over G) |
| "Chiều qua ngõ" bars 1–2 in G, `G | G D` | 4.2 | OK (half cadence on 2) |
| Same shape in A minor, `Am | Am Em` | 4.5 | OK (ends on 2 over v) |
| G-major line, `G | D G` | 4.3, 4.6 | OK |
| "Bến nước" loop, `C | G | Am | F` | 5.2 | OK (loop ends on F's root, steps back to the start) |
| 5.4 bars over C and over F (each closed with a 2-bar cadence for the check) | 5.4 | OK; each bar fits only its own chord of C / F / G |
| Lead sheet in F, `F | Dm | B♭ | C F` | 5.8 | OK (ends 3 on beat 3) |

The same script confirms that the first draft's 2.7, 4.5 and 5.2 fail (strong-beat non-chord tone,
a weak non-chord tone left by a skip, three skips in a row).

Not melodies, so exempt from the rules (and said so in the test): reading figures without chords
(1.3, 1.4, 1.6 groups, 1.7 chromatic line), the root bass line (1.5), rhythm-only bars (P2), chord
and interval figures (P3), scales (4.1), cadence top voices (5.3, chord tones by construction),
voicings (5.5, 5.6, P7), mode vamps (`ModeUses`).

### Hand-written (fixed) vs generated

| Fixed (hand-written, validated, owner-approved) | Generated |
|---|---|
| The first example of every lesson: the one the text talks about ("Chiều qua ngõ", "Bến nước", the 2.4 "two ways, one sound" bar) | All drill items (TREBLE/BASS/KEY_MELODY, CHORD_FOR_MELODY, MAJOR_MINOR, LEAD_SHEET after the first) |
| The four cadence endings in 5.3 | EAR_CADENCE items after the first four (same endings, other keys) |
| Mode vamps and colour-note examples (already in `ModeUses` / `ColourLesson`) | "Ví dụ khác" on lesson screens whose example kind is generatable |
| Tension examples in P7 (`Tensions.voicing`) | PROG_PLAY / FIND_NUMERAL prompts |
| Syncopation and 3-3-2 bars in 2.6 (`Patterns`) | Tapping bars (already generated) |

"Chiều qua ngõ" comes back in 4.2 (degrees) and 4.5 (minor), and its rule (chord tones on strong
beats) is what 5.4 teaches, so one tune the learner knows carries several ideas: the made-up-example
advantage the owner pointed out. (Renamed from "Đường về nhà", too close to the dropped piece
"Đường về".)
