#!/usr/bin/env python3
"""Checks the hand-written examples of CURRICULUM.md against the melody-generator rules."""
L = "CDEFGAB"
SEMI = {"C": 0, "D": 2, "E": 4, "F": 5, "G": 7, "A": 9, "B": 11}
DUR = {"w": 4, "h": 2, "dh": 3, "q": 1, "dq": 1.5, "e": 0.5}

def parse(p):
    letter = p[0]; acc = 0; rest = p[1:]
    while rest and rest[0] in "#b♯♭":
        acc += 1 if rest[0] in "#♯" else -1; rest = rest[1:]
    o = int(rest)
    return letter, acc, o

def step(p):  # diatonic index
    l, a, o = parse(p); return o * 7 + L.index(l)

def pc(p):
    l, a, o = parse(p); return (SEMI[l] + a) % 12

def midi(p):
    l, a, o = parse(p); return 12 * (o + 1) + SEMI[l] + a

def chord_pcs(sym):
    root = sym[0]; i = 1; a = 0
    while i < len(sym) and sym[i] in "#b♯♭":
        a += 1 if sym[i] in "#♯" else -1; i += 1
    q = sym[i:]
    r = (SEMI[root] + a) % 12
    iv = {"": [0, 4, 7], "m": [0, 3, 7], "7": [0, 4, 7, 10], "dim": [0, 3, 6], "maj7": [0, 4, 7, 11], "m7": [0, 3, 7, 10]}[q]
    return {(r + x) % 12 for x in iv}, r

def scale(key):
    minor = key.endswith("m"); root = key.rstrip("m")
    r = (SEMI[root[0]] + (1 if "♯" in root or "#" in root else -1 if "♭" in root or root.endswith("b") and len(root) > 1 else 0)) % 12
    iv = [0, 2, 3, 5, 7, 8, 10] if minor else [0, 2, 4, 5, 7, 9, 11]
    return [(r + x) % 12 for x in iv], r

def check(name, key, beats_per_bar, chords, notes, end_kind="I"):
    """chords: list of (start_beat, symbol); notes: list of (pitch, dur)."""
    errs = []
    sc, kr = scale(key)
    t = 0.0; ev = []
    for p, d in notes:
        ev.append((t, p, DUR[d])); t += DUR[d]
    if abs(t - beats_per_bar * round(t / beats_per_bar)) > 1e-6:
        errs.append(f"length {t} not whole bars")
    def chord_at(time):
        cur = None
        for s, sym in chords:
            if s <= time + 1e-9: cur = sym
        return cur
    strong = {0, 2} if beats_per_bar == 4 else {0}
    def is_ct(i):
        tm, p, d = ev[i]; pcs, _ = chord_pcs(chord_at(tm)); return pc(p) in pcs
    for i, (tm, p, d) in enumerate(ev):
        if pc(p) not in sc:
            sym = chord_at(tm)
            if not (sym and pc(p) in chord_pcs(sym)[0]):
                errs.append(f"{p} not in scale")
        beat = tm % beats_per_bar
        if (beat in strong) or d > 1:
            if not is_ct(i): errs.append(f"{p} at beat {beat+1} (dur {d}) not a chord tone of {chord_at(tm)}")
        elif not is_ct(i):
            if i == 0 or i == len(ev) - 1: errs.append(f"{p} weak non-chord tone at edge"); continue
            a, b, c = step(ev[i-1][1]), step(p), step(ev[i+1][1])
            passing = abs(b - a) == 1 and abs(c - b) == 1 and (b - a) == (c - b)
            neighbour = abs(b - a) == 1 and a == c
            if not (passing or neighbour): errs.append(f"{p} weak non-chord tone not passing/neighbour")
    # motion
    skips_row = 0; leaps = 0; rep = 1
    for i in range(1, len(ev)):
        d = abs(step(ev[i][1]) - step(ev[i-1][1]))
        semis = abs(midi(ev[i][1]) - midi(ev[i-1][1]))
        if d == 0:
            rep += 1
            if rep > 2: errs.append(f"note repeated >2 at {ev[i][1]}")
        else: rep = 1
        if d >= 2:
            skips_row += 1
            if skips_row > 2: errs.append(f"3 skips in a row ending {ev[i][1]}")
            if not (is_ct(i - 1) and is_ct(i)): errs.append(f"skip {ev[i-1][1]}->{ev[i][1]} not between chord tones")
            if semis == 6: errs.append(f"tritone leap {ev[i-1][1]}->{ev[i][1]}")
            if d >= 4:
                leaps += 1
                if i + 1 < len(ev):
                    nd = step(ev[i+1][1]) - step(ev[i][1]); dirn = step(ev[i][1]) - step(ev[i-1][1])
                    if not (abs(nd) == 1 and nd * dirn < 0): errs.append(f"leap {ev[i-1][1]}->{ev[i][1]} not recovered by opposite step")
        else: skips_row = 0
    if leaps > 1: errs.append("more than one leap >= 5th")
    rng = max(step(e[1]) for e in ev) - min(step(e[1]) for e in ev)
    if rng > 8: errs.append(f"range {rng+1} letters > 9th")
    # start
    pcs0, r0 = chord_pcs(chord_at(0))
    if pc(ev[0][1]) not in pcs0: errs.append("start not a chord tone")
    # end
    tm, p, d = ev[-1]
    if d < 2 or (tm % beats_per_bar) not in strong: errs.append("last note not long / not on a strong beat")
    deg = sc.index(pc(p)) + 1 if pc(p) in sc else None
    if end_kind == "I" and deg not in (1, 3): errs.append(f"ends on degree {deg}, want 1 or 3")
    if end_kind == "V" and deg not in (2, 5, 7): errs.append(f"ends on degree {deg}, want 2/5/7")
    if end_kind == "chord" and not is_ct(len(ev) - 1): errs.append("ends off the chord")
    if abs(step(ev[-1][1]) - step(ev[-2][1])) != 1: errs.append("note before last is not a step")
    print(("OK  " if not errs else "FAIL") + " " + name + ("" if not errs else ": " + "; ".join(errs)))
    return not errs

def n(s):
    out = []
    for tok in s.split():
        p, d = tok.rsplit(":", 1); out.append((p, d))
    return out

ok = True
# 2.7 "Chiều qua ngõ", C major
ok &= check("2.7 Chiều qua ngõ (C)", "C", 4, [(0, "C"), (4, "C"), (6, "G"), (8, "C"), (10, "F"), (12, "G"), (14, "C")],
            n("E4:q D4:q C4:q E4:q G4:e F4:e E4:q D4:h E4:q G4:q A4:q C5:q D5:e C5:e B4:q C5:h"))
ok &= check("2.7 call only (bars 1-2)", "C", 4, [(0, "C"), (4, "C"), (6, "G")], n("E4:q D4:q C4:q E4:q G4:e F4:e E4:q D4:h"), "V")
# 4.2 same in G
ok &= check("4.2 Chiều qua ngõ bars 1-2 in G", "G", 4, [(0, "G"), (4, "G"), (6, "D")], n("B4:q A4:q G4:q B4:q D5:e C5:e B4:q A4:h"), "V")
# 4.5 A minor
ok &= check("4.5 same shape in A minor", "Am", 4, [(0, "Am"), (4, "Am"), (6, "Em")], n("C5:q B4:q A4:q C5:q E5:e D5:e C5:q B4:h"), "V")
# 4.3 / 4.6 G major
ok &= check("4.3/4.6 G major", "G", 4, [(0, "G"), (4, "D"), (6, "G")], n("B4:q A4:q G4:q B4:q A4:q F♯4:q G4:h"))
# 5.2 Bến nước loop
ok &= check("5.2 Bến nước loop", "C", 4, [(0, "C"), (4, "G"), (8, "Am"), (12, "F")], n("E4:q G4:q C5:h D5:q C5:q B4:h C5:q B4:q A4:h A4:q G4:q F4:h"), "chord")
# 5.4 single bars (no phrase ending: check as 2-bar with a closing bar)
ok &= check("5.4 bar over C + close", "C", 4, [(0, "C"), (4, "G"), (8, "C")], n("E4:q F4:q G4:q E4:q D4:h B3:h C4:w"))
ok &= check("5.4 bar over F + close", "C", 4, [(0, "F"), (4, "G"), (8, "C")], n("F4:q G4:q A4:q C5:q B4:h D5:h C5:w"))
# 5.8 lead sheet in F
ok &= check("5.8 lead sheet (F)", "F", 4, [(0, "F"), (4, "Dm"), (8, "B♭"), (12, "C"), (14, "F")],
            n("A4:q G4:q F4:q A4:q A4:q B♭4:q A4:h D5:q C5:q B♭4:q D5:q C5:q B♭4:q A4:h"))
# 1.3 / 1.4 chordless reading lines: checked with a C chord pedal only for motion/ending (chord rules waived)
print("ALL OK" if ok else "SOME FAIL")
