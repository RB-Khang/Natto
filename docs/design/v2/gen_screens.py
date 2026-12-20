#!/usr/bin/env python3
"""Generates the Natto v2 canvas screens (.dc.html) and mockups.html."""
import os, re, sys

OUT = sys.argv[1]
CANVAS = os.path.join(OUT, "canvas")
os.makedirs(CANVAS, exist_ok=True)

INK, MUTED, GROUND, GROUND2 = "#1d1f24", "#545862", "#fbfaf7", "#f3f0ea"
HAIR, HAIR2, ACC, ACCD, TINT, GREEN = "#e3dfd6", "#d9d4c9", "#a8401a", "#7a2e10", "#fbe6dc", "#1f5a3c"
GREENT = "#e3f1e8"
FONTS = '<link href="https://fonts.googleapis.com/css2?family=Be+Vietnam+Pro:wght@400;500;600;700&family=Literata:opsz,wght@7..72,500;7..72,600&display=swap" rel="stylesheet">'
SERIF = "font-family: 'Literata', serif"

def doc(title, body, h=844):
    return f"""<!doctype html>
<html lang="vi">
<head>
<meta charset="utf-8">
<title>{title}</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
{FONTS}
<style>
body{{margin:0}}
a{{color:#3a5a8c}}a:hover{{color:#26406a}}
</style>
</helmet>
<div style="width: 390px; height: {h}px; box-sizing: border-box; overflow: hidden; display: flex; flex-direction: column; font-family: 'Be Vietnam Pro', system-ui, sans-serif; background: {GROUND}; color: {INK}">
{body}
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{{"$preview":{{"width":390,"height":{h}}}}}'>
class Component extends DCLogic {{
renderVals() {{
return {{}};
}}
}}
</script>
</body>
</html>
"""

def icon(d, size=24, sw=2, fill="none"):
    f = 'fill="currentColor"' if fill == "fill" else 'fill="none" stroke="currentColor" stroke-width="%s" stroke-linecap="round" stroke-linejoin="round"' % sw
    return f'<svg width="{size}" height="{size}" viewBox="0 0 24 24" {f} aria-hidden="true"><path d="{d}"></path></svg>'

I_BACK = "M15 5l-7 7 7 7"
I_CHEV = "M9 5l7 7-7 7"
I_CLOSE = "M6 6l12 12M18 6L6 18"
I_CHECK = "M5 12.5l4.5 4.5L19 7.5"
I_PLAY = "M8 5.5v13l11-6.5z"
I_BOOK = "M4 5.5C6.5 4.5 9.5 4.5 12 6c2.5-1.5 5.5-1.5 8-.5V19c-2.5-1-5.5-1-8 .5-2.5-1.5-5.5-1.5-8-.5zM12 6v13.5"
I_TARGET = "M12 3a9 9 0 1 0 0 18 9 9 0 1 0 0-18zM12 8a4 4 0 1 0 0 8 4 4 0 1 0 0-8z"
I_SEARCH = "M10.5 4a6.5 6.5 0 1 0 0 13 6.5 6.5 0 1 0 0-13zM15.5 15.5L20 20"
I_AB = "M4 10v4h4l5 4V6L8 10zM16.5 8.5a5 5 0 0 1 0 7"

def topbar(title="Natto"):
    return f"""  <header style="height: 56px; flex: none; display: flex; align-items: center; justify-content: space-between; padding: 0 12px 0 20px">
    <span style="{SERIF}; font-size: 20px; font-weight: 600">{title}</span>
    <button type="button" aria-label="Đổi ngôn ngữ" style="height: 44px; padding: 0 14px; border-radius: 22px; border: 1px solid {HAIR2}; background: #fff; font: inherit; font-size: 13px; font-weight: 600; color: {INK}">VI · EN</button>
  </header>"""

def backbar(kicker, title, right=""):
    return f"""  <header style="flex: none; display: flex; align-items: center; gap: 4px; padding: 8px 16px 4px 4px">
    <button type="button" aria-label="Quay lại" style="width: 48px; height: 48px; flex: none; border: 0; background: transparent; display: flex; align-items: center; justify-content: center; color: {INK}">{icon(I_BACK)}</button>
    <div style="flex: 1; display: flex; flex-direction: column; gap: 2px">
      <span style="font-size: 13px; color: {MUTED}; font-weight: 600">{kicker}</span>
      <span style="{SERIF}; font-size: 21px; font-weight: 600; line-height: 1.25">{title}</span>
    </div>{right}
  </header>"""

def nav(active):
    items = [("Học", I_BOOK), ("Luyện", I_TARGET), ("Tra cứu", I_SEARCH)]
    out = []
    for name, d in items:
        on = name == active
        pill = f"background: {TINT}; color: {ACCD}" if on else f"background: transparent; color: {MUTED}"
        cur = ' aria-current="page"' if on else ""
        out.append(f"""    <a href="#"{cur} style="flex: 1; min-height: 56px; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px; text-decoration: none; color: {ACCD if on else MUTED}">
      <span style="width: 60px; height: 30px; border-radius: 15px; display: flex; align-items: center; justify-content: center; {pill}">{icon(d, 22)}</span>
      <span style="font-size: 12px; font-weight: {700 if on else 600}">{name}</span>
    </a>""")
    return f"""  <nav aria-label="Điều hướng chính" style="flex: none; display: flex; border-top: 1px solid {HAIR}; background: {GROUND}; padding: 4px 8px 10px">
{chr(10).join(out)}
  </nav>"""

def btn(label, primary=False, ic=None, flex="none", h=48, extra=""):
    if primary:
        st = f"border: 0; background: {ACC}; color: #fff"
    else:
        st = f"border: 1px solid {HAIR2}; background: #fff; color: {ACCD}"
    i = icon(ic, 18, fill="fill" if ic == I_PLAY else "none") if ic else ""
    return f"""<button type="button" style="flex: {flex}; height: {h}px; padding: 0 18px; border-radius: {h//2}px; {st}; font: inherit; font-size: 15px; font-weight: 600; display: flex; align-items: center; justify-content: center; gap: 8px{extra}">{i}{label}</button>"""

def chip(label, done=False, current=False):
    if done:
        st = f"background: {GREENT}; color: {GREEN}; border: 0"
        ic = icon(I_CHECK, 16, 2.4)
    elif current:
        st = f"background: {TINT}; color: {ACCD}; border: 1px solid {ACC}"
        ic = ""
    else:
        st = f"background: #fff; color: {INK}; border: 1px solid {HAIR2}"
        ic = ""
    return f"""<a href="#" style="min-height: 44px; display: inline-flex; align-items: center; text-decoration: none"><span style="min-height: 36px; padding: 0 12px; border-radius: 18px; {st}; display: inline-flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 600">{ic}{label}</span></a>"""

# ---------- keyboard ----------
WHITE = ["C", "D", "E", "F", "G", "A", "B", "C"]
SOLF = {"C": "Đô", "D": "Rê", "E": "Mi", "F": "Fa", "G": "Sol", "A": "La", "B": "Si"}
BLACK = [("C#", "Đô thăng", 0), ("D#", "Rê thăng", 1), ("F#", "Fa thăng", 3), ("G#", "Sol thăng", 4), ("A#", "La thăng", 5)]

def keyboard(lit=None, dots=None, black_lit=None, black_dots=None, width=358, height=150, octave=4, ghost=None, spell=None):
    """lit: set of white key indexes (0-7); dots: {index: label}; black_lit: set of black names."""
    lit, dots, black_lit, black_dots, ghost = lit or set(), dots or {}, black_lit or set(), black_dots or {}, ghost or set()
    w = width / 8
    bh = int(height * 0.6)
    keys = []
    for i, n in enumerate(WHITE):
        o = octave + (1 if i == 7 else 0)
        on = i in lit
        bg = TINT if on else "#fff"
        bd = f"2px solid {ACC}" if on else f"1px solid {HAIR2}"
        col = ACCD if on else INK
        dot = ""
        if i in dots:
            dot = f'<span style="width: 26px; height: 26px; border-radius: 13px; background: {ACC}; color: #fff; font-size: 12px; font-weight: 700; display: flex; align-items: center; justify-content: center">{dots[i]}</span>'
        elif i in ghost:
            dot = f'<span style="width: 26px; height: 26px; border-radius: 13px; border: 1.5px dashed {MUTED}; color: {MUTED}; font-size: 12px; font-weight: 700; display: flex; align-items: center; justify-content: center; box-sizing: border-box">1</span>'
        keys.append(f"""      <button type="button" aria-label="{SOLF[n]}, {n}{o}" style="flex: 1; height: {height}px; border: {bd}; border-radius: 0 0 6px 6px; background: {bg}; font: inherit; color: {col}; display: flex; flex-direction: column; align-items: center; justify-content: flex-end; gap: 2px; padding: 0 0 8px; box-sizing: border-box">{dot}<span style="font-size: 15px; font-weight: 700">{n}</span><span style="font-size: 12px; color: {col if on else MUTED}">{SOLF[n]}</span></button>""")
    blacks = []
    for name, vi, after in BLACK:
        left = w * (after + 1) - 13
        on = name in black_lit
        bg = ACC if on else "#24262b"
        lab = black_dots.get(name, "")
        inner = f'<span style="position: absolute; bottom: 8px; left: 0; right: 0; text-align: center; color: #fff; font-size: 12px; font-weight: 700">{lab}</span>' if lab else ""
        blacks.append(f"""      <button type="button" aria-label="{(spell or {}).get(name, vi + ', ' + name.replace('#', '♯') + str(octave))}" style="position: absolute; top: 0; left: {left:.2f}px; width: 26px; height: {bh}px; border: 0; border-radius: 0 0 5px 5px; background: {bg}">{inner}</button>""")
    return f"""    <div role="group" aria-label="Bàn phím từ C{octave} đến C{octave+1}" style="position: relative; width: {width}px; height: {height}px; flex: none; display: flex">
{chr(10).join(keys)}
{chr(10).join(blacks)}
    </div>"""

# ---------- staff ----------
CLEF = '''<g transform="translate(10 40)" fill="none" stroke="#1d1f24" stroke-width="2.4" stroke-linecap="round"><path d="M11 48 L14 -8 C15 -16 23 -13 21 -4 C19 6 3 14 3 29 C3 39 11 43 17 41 C25 38 25 27 17 25 C10 24 8 32 13 34"></path><circle cx="9" cy="48" r="3" fill="#1d1f24" stroke="none"></circle></g>'''
STEP = {"C4": 90, "D4": 85, "E4": 80, "F4": 75, "G4": 70, "A4": 65, "B4": 60, "C5": 55, "D5": 50, "E5": 45, "F5": 40}

def whole(x, y, color=INK):
    return f'<ellipse cx="{x}" cy="{y}" rx="7" ry="4.6" fill="#fff" stroke="{color}" stroke-width="2.2" transform="rotate(-20 {x} {y})"></ellipse>'

def flat(x, y, color=INK):
    return f'<path d="M{x} {y-15} V{y+4} C{x+8} {y-1} {x+8} {y-7} {x} {y-3}" fill="none" stroke="{color}" stroke-width="1.8" stroke-linecap="round"></path>'

def ledger(x, y):
    return f'<path d="M{x-12} {y}H{x+12}" stroke="#2a2d33" stroke-width="1.1"></path>'

def staff_triads(aria):
    """C (C4 E4 G4) and Cm (C4 Eb4 G4) as whole-note chords, Eb persimmon."""
    parts = [f'<svg width="326" height="124" viewBox="0 0 326 124" role="img" aria-label="{aria}">',
             '<g stroke="#2a2d33" stroke-width="1.1"><path d="M6 40H320M6 50H320M6 60H320M6 70H320M6 80H320"></path><path d="M190 40V80"></path><path d="M315 40V80" stroke-width="3"></path></g>',
             CLEF]
    # chord C at x=110
    parts += [ledger(110, 90), whole(110, 90), whole(110, 80), whole(110, 70)]
    # chord Cm at x=250
    parts += [ledger(250, 90), whole(250, 90), flat(232, 80, ACC), whole(250, 80, ACC), whole(250, 70)]
    parts += [f'<g font-family="Be Vietnam Pro, sans-serif" font-size="15" font-weight="700" fill="{INK}" text-anchor="middle"><text x="110" y="24">C</text><text x="250" y="24">Cm</text></g>',
              f'<g font-family="Be Vietnam Pro, sans-serif" font-size="12" font-weight="600" text-anchor="start"><text x="132" y="69" fill="{MUTED}">5</text><text x="132" y="84" fill="{MUTED}">3</text><text x="132" y="99" fill="{MUTED}">1</text><text x="272" y="69" fill="{MUTED}">5</text><text x="272" y="84" fill="{ACC}">♭3</text><text x="272" y="99" fill="{MUTED}">1</text></g>',
              '</svg>']
    return "".join(parts)

def figure(inner, pad="10px 0 6px"):
    return f"""    <figure style="margin: 0; background: #fff; border: 1px solid {HAIR}; border-radius: 20px; padding: {pad}; display: flex; justify-content: center">
      {inner}
    </figure>"""

def goalbox(text, progress_pct, stat):
    return f"""    <div style="flex: none; background: {GROUND2}; border-radius: 16px; padding: 12px 14px; display: flex; flex-direction: column; gap: 8px">
      <span style="font-size: 14px; font-weight: 600; color: #3d414a; line-height: 1.4">{text}</span>
      <div role="progressbar" aria-label="Tiến độ chương" aria-valuenow="{progress_pct}" aria-valuemin="0" aria-valuemax="100" style="height: 6px; border-radius: 3px; background: {HAIR}; overflow: hidden"><div style="width: {progress_pct}%; height: 100%; background: {ACC}; border-radius: 3px"></div></div>
      <span style="font-size: 13px; color: {MUTED}">{stat}</span>
    </div>"""

screens = []

# ---------- V2-1 map ----------
def part_row(n, title, promise, done, total, state, note="", start=""):
    if state == "done":
        badge = f'<span style="width: 40px; height: 40px; flex: none; border-radius: 20px; background: {GREENT}; color: {GREEN}; display: flex; align-items: center; justify-content: center">{icon(I_CHECK, 22, 2.4)}</span>'
        box = f"border: 1px solid {HAIR}; background: #fff"
    elif state == "current":
        badge = f'<span style="width: 40px; height: 40px; flex: none; border-radius: 20px; background: {ACC}; color: #fff; font-weight: 700; font-size: 16px; display: flex; align-items: center; justify-content: center">{n}</span>'
        box = f"border: 2px solid {ACC}; background: #fff"
    else:
        badge = f'<span style="width: 40px; height: 40px; flex: none; border-radius: 20px; background: {GROUND2}; color: {INK}; font-weight: 700; font-size: 16px; display: flex; align-items: center; justify-content: center">{n}</span>'
        box = f"border: 1px solid {HAIR}; background: #fff"
    pct = int(100 * done / total)
    bar_col = GREEN if state == "done" else ACC
    note_html = f'<span style="font-size: 12px; color: {MUTED}">{note}</span>' if note else ""
    if start:
        note_html = f'<span style="align-self: flex-start; font-size: 12px; font-weight: 700; color: {GREEN}; background: {GREENT}; border-radius: 10px; padding: 3px 8px">{start}</span>'
    return f"""      <a href="#" style="display: flex; align-items: center; gap: 12px; padding: 10px 12px; border-radius: 16px; {box}; text-decoration: none; color: {INK}">
        {badge}
        <span style="flex: 1; display: flex; flex-direction: column; gap: 3px">
          <span style="font-size: 16px; font-weight: 700">Phần {n} · {title}</span>
          <span style="font-size: 13px; color: {MUTED}; line-height: 1.35">{promise}</span>
          <span style="display: flex; align-items: center; gap: 8px"><span style="flex: 1; height: 4px; border-radius: 2px; background: {HAIR}; overflow: hidden"><span style="display: block; width: {pct}%; height: 100%; background: {bar_col}"></span></span><span style="font-size: 12px; color: {MUTED}; font-weight: 600">{done}/{total} bài</span></span>
          {note_html}
        </span>
        <span style="color: {MUTED}">{icon(I_CHEV, 20)}</span>
      </a>"""

def band(label):
    return f'      <h2 style="margin: 8px 0 0; font-size: 12px; font-weight: 700; letter-spacing: 0.08em; text-transform: uppercase; color: {MUTED}">{label}</h2>'

body = f"""{topbar()}
  <main style="flex: 1; overflow: hidden; padding: 0 16px 28px; display: flex; flex-direction: column; gap: 10px">
    <section aria-label="Tiếp tục" style="background: {TINT}; border-radius: 20px; padding: 14px 16px; display: flex; flex-direction: column; gap: 8px">
      <span style="font-size: 13px; font-weight: 700; color: {ACCD}">Tiếp tục · Phần 3</span>
      <span style="{SERIF}; font-size: 19px; font-weight: 600; line-height: 1.3">3.2 Hợp âm ba: trưởng, thứ, giảm</span>
      <span style="font-size: 14px; color: #3d414a">Lý thuyết bước 2 / 4, rồi 2 chương thực hành</span>
      <div style="display: flex">{btn("Học tiếp", True, flex="1")}</div>
    </section>
{band("Đọc nhạc")}
{part_row(1, "Nốt & khuông", "Đọc mọi nốt ở khoá Sol và khoá Fa, cả thăng giáng", 7, 7, "done")}
{part_row(2, "Nhịp & phách", "Đếm và gõ mọi ô nhịp 4/4, 3/4, rồi đọc giai điệu", 7, 7, "done")}
{band("Hoà âm")}
{part_row(3, "Quãng & hợp âm", "Xây và nhận hợp âm ba, hợp âm 7, thế đảo", 1, 6, "current")}
{part_row(4, "Gam & giọng", "Gam trưởng, thứ, hoá biểu, bậc 1–7", 0, 6, "todo", "Nên học trước: Phần 3")}
{part_row(5, "Hợp âm trong giọng", "I–V–vi–IV, cadence, ii–V–I, voice leading", 0, 7, "todo", "Nên học trước: Phần 4")}
{part_row(6, "Modes", "Cùng bảy nốt, nhà khác nhau, và chúng dùng để làm gì", 0, 7, "todo", "Nên học trước: Phần 4, 5")}
{band("Tai")}
{part_row(7, "Tension & tai nghe", "Nghe 9, 11, 13 và tension kéo trong ii–V–I", 0, 7, "todo", "", "Có thể bắt đầu sau Phần 3")}
  </main>
{nav("Học")}"""
screens.append(("V2-1-hoc-ban-do", "V2-1 Học: bản đồ các phần", body, 1210))

# ---------- V2-2 part page ----------
def lesson_row(lid, title, cando, chips, state):
    if state == "done":
        mark = f'<span style="width: 32px; height: 32px; flex: none; border-radius: 16px; background: {GREENT}; color: {GREEN}; display: flex; align-items: center; justify-content: center" aria-label="Xong">{icon(I_CHECK, 18, 2.4)}</span>'
        box = f"border: 1px solid {HAIR}"
    elif state == "half":
        mark = f'<svg width="32" height="32" viewBox="0 0 32 32" role="img" aria-label="Đang học" style="flex: none"><circle cx="16" cy="16" r="13" fill="#fff" stroke="{ACC}" stroke-width="2"></circle><path d="M16 3 A13 13 0 0 1 16 29 Z" fill="{ACC}"></path></svg>'
        box = f"border: 2px solid {ACC}"
    else:
        mark = f'<svg width="32" height="32" viewBox="0 0 32 32" role="img" aria-label="Chưa học" style="flex: none"><circle cx="16" cy="16" r="13" fill="#fff" stroke="{HAIR2}" stroke-width="2"></circle></svg>'
        box = f"border: 1px solid {HAIR}"
    chips_html = " ".join(chip(*c) for c in chips)
    return f"""    <div style="background: #fff; border-radius: 16px; {box}; padding: 12px; display: flex; gap: 12px">
      {mark}
      <div style="flex: 1; display: flex; flex-direction: column; gap: 6px">
        <a href="#" style="text-decoration: none; color: {INK}; display: flex; flex-direction: column; gap: 3px; min-height: 44px; justify-content: center">
          <span style="font-size: 16px; font-weight: 700">{lid} {title}</span>
          <span style="font-size: 13px; color: {MUTED}; line-height: 1.4">Làm được: {cando}</span>
        </a>
        <div style="display: flex; flex-wrap: wrap; gap: 6px">{chips_html}</div>
      </div>
    </div>"""

body = f"""{backbar("Phần 3 · 1 / 6 bài xong", "Quãng & hợp âm")}
  <main style="flex: 1; overflow: hidden; padding: 4px 16px 12px; display: flex; flex-direction: column; gap: 10px">
    <p style="margin: 0 0 2px; font-size: 15px; line-height: 1.5; color: #3d414a">Từ khoảng cách giữa hai nốt đến hợp âm 7 và thế đảo. Mỗi bài: vài màn lý thuyết, rồi chương thực hành.</p>
{lesson_row("3.1", "Quãng", "gọi tên quãng 3, 4, 5 trên phím và trên khuông", [("Quãng", True), ("Quãng trên khuông", True)], "done")}
{lesson_row("3.2", "Hợp âm ba: trưởng, thứ, giảm", "xây hợp âm ba từ bất kỳ nốt gốc nào", [("Trưởng, thứ, giảm", False, True), ("Tìm hợp âm ba",)], "half")}
{lesson_row("3.3", "Hợp âm trên khuông", "nhìn hợp âm trên khuông và bấm đúng", [("Đọc hợp âm",)], "todo")}
{lesson_row("3.4", "Hợp âm 7", "xây Cmaj7, C7, Cm7 và nghe chúng khác nhau", [("Tìm hợp âm 7",)], "todo")}
{lesson_row("3.5", "Arpeggio", "bấm 1-3-5-8 lên rồi xuống của bất kỳ hợp âm ba nào", [("Arpeggio",)], "todo")}
{lesson_row("3.6", "Thế đảo", "biết nốt thấp nhất là 1, 3, 5 hay 7; đọc C/E", [("Thế đảo",)], "todo")}
    <section aria-label="Phần này dẫn tới" style="border-top: 1px solid {HAIR}; padding-top: 10px; display: flex; flex-direction: column; gap: 8px">
      <span style="font-size: 13px; font-weight: 700; color: {MUTED}">Phần này dẫn tới</span>
      <div style="display: flex; flex-wrap: wrap; gap: 6px">{chip("Phần 4 · Gam & giọng")} {chip("Phần 5 · Hợp âm trong giọng")} {chip("Phần 7 · Tension")}</div>
    </section>
  </main>
{nav("Học")}"""
screens.append(("V2-2-phan-bai-hoc", "V2-2 Phần 3: danh sách bài", body, 1270))

# ---------- V2-3 lesson step ----------
def lesson_header(step, total, title):
    dots = "".join(f'<span style="width: {22 if i == step else 8}px; height: 8px; border-radius: 4px; background: {ACC if i <= step else HAIR2}"></span>' for i in range(1, total + 1))
    return f"""  <header style="flex: none; display: flex; align-items: center; gap: 4px; padding: 8px 16px 0 4px">
    <button type="button" aria-label="Đóng bài học" style="width: 48px; height: 48px; flex: none; border: 0; background: transparent; display: flex; align-items: center; justify-content: center; color: {INK}">{icon(I_CLOSE)}</button>
    <div style="flex: 1; display: flex; flex-direction: column; gap: 6px">
      <span style="font-size: 13px; font-weight: 600">{title}</span>
      <div role="img" aria-label="Bước {step} trên {total}" style="display: flex; gap: 6px; align-items: center">{dots}</div>
    </div>
    <span style="font-size: 13px; color: {MUTED}; font-weight: 600; padding-left: 8px">{step} / {total}</span>
  </header>"""

kb_cm = keyboard(lit={0, 4}, dots={0: "1", 4: "5"}, black_lit={"D#"}, black_dots={"D#": "♭3"}, spell={"D#": "Mi giáng, E♭4"})
body = f"""{lesson_header(2, 4, "Bài 3.2 · Hợp âm ba")}
  <main style="flex: 1; overflow: hidden; padding: 14px 16px 0; display: flex; flex-direction: column; gap: 14px">
    <div>
      <h1 style="margin: 0; {SERIF}; font-size: 22px; font-weight: 600; line-height: 1.3">Thứ chỉ khác trưởng đúng một nốt: nốt 3.</h1>
      <p style="margin: 8px 0 0; font-size: 15px; line-height: 1.55; color: #3d414a">Hợp âm <b>trưởng</b> = quãng 3 trưởng ở dưới (4 nửa cung), 3 thứ ở trên (3 nửa cung). Hợp âm <b>thứ</b> <span style="color: {MUTED}">· minor</span> đổi chỗ hai quãng: 3 thứ ở dưới, 3 trưởng ở trên. Trên phím: hạ nốt giữa nửa cung.</p>
    </div>
{figure(staff_triads("Khoá Sol. Hợp âm C: Đô, Mi, Sol. Hợp âm Cm: Đô, Mi giáng tô màu, Sol. Số dưới lên: 1, 3, 5 và 1, giáng 3, 5."))}
    <div style="display: flex; gap: 8px">
      {btn("C rồi Cm", ic=I_PLAY, flex="0.8")}
      {btn("Nghe riêng nốt 3", ic=I_AB, flex="1.2")}
    </div>
{kb_cm}
    <p style="margin: 0; font-size: 13px; color: {MUTED}; line-height: 1.45">Phím tô đậm là Cm. Bấm phím E để đổi về C trưởng.</p>
  </main>
  <footer style="flex: none; display: flex; gap: 10px; padding: 12px 16px 20px">
    {btn("Bước trước", flex="1", h=52)}
    {btn("Tiếp", True, flex="1.4", h=52)}
  </footer>"""
screens.append(("V2-3-bai-ly-thuyet", "V2-3 Bài 3.2: màn lý thuyết", body, 844))

# ---------- V2-4 practice step ----------
def practice_card(kicker, name, goal, primary, sub=""):
    if primary:
        box = f"border: 2px solid {ACC}; background: #fff"
        b = f'<div style="display: flex">{btn("Bắt đầu", True, flex="1")}</div>'
    else:
        box = f"border: 1px solid {HAIR}; background: #fff"
        b = ""
    return f"""    <section style="border-radius: 18px; {box}; padding: 14px; display: flex; flex-direction: column; gap: 6px">
      <span style="font-size: 12px; font-weight: 700; color: {MUTED}; letter-spacing: 0.04em">{kicker}</span>
      <span style="font-size: 17px; font-weight: 700">{name}</span>
      <span style="font-size: 14px; color: #3d414a; line-height: 1.45">{goal}</span>{sub}
      {b}
    </section>"""

body = f"""{lesson_header(4, 4, "Bài 3.2 · Hợp âm ba")}
  <main style="flex: 1; overflow: hidden; padding: 14px 16px 0; display: flex; flex-direction: column; gap: 12px">
    <div>
      <h1 style="margin: 0; {SERIF}; font-size: 22px; font-weight: 600; line-height: 1.3">Thực hành</h1>
      <p style="margin: 6px 0 0; font-size: 15px; line-height: 1.5; color: #3d414a">Giờ bạn xây được hợp âm trưởng, thứ, giảm từ bất kỳ nốt gốc nào. Chương sau cho bạn làm thế đến khi nhanh và chắc.</p>
    </div>
    <section aria-label="Thử" style="background: {GROUND2}; border-radius: 16px; padding: 12px 14px; display: flex; flex-direction: column; gap: 8px">
      <span style="font-size: 13px; font-weight: 700; color: {MUTED}">Thử · Am có những nốt nào?</span>
      <div style="display: flex; gap: 8px">
        <span style="flex: 1; height: 44px; border-radius: 22px; background: {GREENT}; color: {GREEN}; font-weight: 700; font-size: 15px; display: flex; align-items: center; justify-content: center; gap: 6px">{icon(I_CHECK, 18, 2.4)}A C E</span>
        <span style="flex: 1; height: 44px; border-radius: 22px; border: 1px solid {HAIR2}; background: #fff; color: {MUTED}; font-weight: 600; font-size: 15px; display: flex; align-items: center; justify-content: center">A C♯ E</span>
      </div>
      <span style="font-size: 13px; color: #3d414a; line-height: 1.45">Đúng: A → C là 3 thứ, C → E là 3 trưởng.</span>
    </section>
{practice_card("THỰC HÀNH · BÀI 3.2", "Trưởng, thứ, giảm", "Phím tô đậm và tiếng: gọi tên chất hợp âm. Xong khi: 12 câu gần nhất đúng ≥ 90 %, dưới 4 giây/câu.", True)}
{practice_card("SAU ĐÓ · BÀI 3.2", "Tìm hợp âm ba trên phím", "Thấy tên, bấm đủ ba nốt. Xong khi: 10 câu gần nhất đúng ≥ 90 %, dưới 8 giây/câu.", False)}
    <a href="#" style="min-height: 48px; display: flex; align-items: center; justify-content: space-between; text-decoration: none; color: {INK}; border-top: 1px solid {HAIR}; padding-top: 4px">
      <span style="display: flex; flex-direction: column"><span style="font-size: 12px; color: {MUTED}; font-weight: 600">Bài tiếp</span><span style="font-size: 15px; font-weight: 700">3.3 Hợp âm trên khuông</span></span>
      <span style="color: {MUTED}">{icon(I_CHEV, 20)}</span>
    </a>
  </main>"""
screens.append(("V2-4-thuc-hanh", "V2-4 Bài 3.2: bước Thực hành", body, 844))

# ---------- V2-5 chapter with theory link ----------
def theory_chip(label):
    return f"""<a href="#" style="align-self: flex-start; min-height: 44px; display: inline-flex; align-items: center; text-decoration: none; color: {ACCD}"><span style="min-height: 36px; padding: 0 12px; border-radius: 18px; border: 1px solid {HAIR2}; background: #fff; display: inline-flex; align-items: center; gap: 6px; font-size: 13px; font-weight: 600">{icon(I_BOOK, 16)}{label}</span></a>"""

kb_dm = keyboard(lit={1, 3, 5}, dots={1: "1"})
def answer(label, state):
    if state == "wrong":
        st = f"background: {TINT}; color: {ACCD}; border: 1px solid {ACC}"
    elif state == "right":
        st = f"background: {GREENT}; color: {GREEN}; border: 0"
    else:
        st = f"background: #fff; color: {INK}; border: 1px solid {HAIR2}"
    ic = icon(I_CHECK, 18, 2.4) if state == "right" else ""
    return f'<button type="button" style="flex: 1; height: 52px; border-radius: 26px; {st}; font: inherit; font-size: 16px; font-weight: 600; display: flex; align-items: center; justify-content: center; gap: 6px">{ic}{label}</button>'

chapter_head = f"""{backbar("Bài 3.2 · Hợp âm", "Trưởng, thứ, giảm")}
  <div style="flex: none; padding: 0 16px 0 56px">{theory_chip("Lý thuyết · Bài 3.2")}</div>"""

body = f"""{chapter_head}
  <main style="flex: 1; overflow: hidden; padding: 12px 16px 0; display: flex; flex-direction: column; gap: 12px">
{goalbox("Xong khi: 12 câu gần nhất đúng ≥ 90 %, dưới 4,0 giây/câu", 42, "5/12 câu · đúng 80 % · 3,1 giây/câu")}
    <p style="margin: 0; font-size: 15px; line-height: 1.5; color: #3d414a">Ba phím tô đậm là một hợp âm, phím 1 là nốt gốc. Trưởng, thứ hay giảm?</p>
{kb_dm}
    <div style="display: flex; gap: 8px">{answer("trưởng", "wrong")}{answer("thứ", "right")}{answer("giảm", "")}</div>
    <div style="display: flex; flex-direction: column; gap: 6px">
      <span style="font-size: 16px; font-weight: 700; color: {ACCD}">Chưa đúng: Rê thứ (Dm)</span>
      <span style="font-size: 14px; line-height: 1.5; color: #3d414a">D → F là 3 thứ (3 nửa cung), F → A là 3 trưởng. 3 thứ ở dưới thì là hợp âm thứ.</span>
      <a href="#" style="min-height: 44px; display: flex; align-items: center; gap: 6px; font-size: 14px; font-weight: 700; color: {ACCD}; text-decoration: underline; text-underline-offset: 3px">Xem lại bước 2: thứ = 3 thứ + 3 trưởng</a>
    </div>
  </main>
  <footer style="flex: none; display: flex; padding: 8px 16px 20px">
    {btn("Câu tiếp", True, flex="1", h=52)}
  </footer>"""
screens.append(("V2-5-chuong-lien-ket", "V2-5 Chương hợp âm: liên kết về lý thuyết", body, 844))

# ---------- V2-6 sheet over chapter ----------
kb_cm_small = keyboard(lit={0, 4}, dots={0: "1", 4: "5"}, black_lit={"D#"}, black_dots={"D#": "♭3"}, height=120, spell={"D#": "Mi giáng, E♭4"})
body = f"""  <div aria-hidden="true" style="position: absolute; inset: 0; display: flex; flex-direction: column; filter: saturate(0.6)">
    <div style="padding: 12px 20px 0 60px; display: flex; flex-direction: column; gap: 4px">
      <span style="font-size: 13px; color: {MUTED}; font-weight: 600">Bài 3.2 · Hợp âm</span>
      <span style="{SERIF}; font-size: 21px; font-weight: 600">Trưởng, thứ, giảm</span>
    </div>
    <div style="margin: 16px; height: 86px; border-radius: 16px; background: {GROUND2}"></div>
  </div>
  <div aria-hidden="true" style="position: absolute; inset: 0; background: rgba(29, 31, 36, 0.42)"></div>
  <section role="dialog" aria-label="Lý thuyết bài 3.2, bước 2" style="position: absolute; left: 0; right: 0; bottom: 0; height: 700px; box-sizing: border-box; background: {GROUND}; border-radius: 24px 24px 0 0; padding: 8px 16px 20px; display: flex; flex-direction: column; gap: 12px">
    <span aria-hidden="true" style="align-self: center; width: 40px; height: 5px; border-radius: 3px; background: {HAIR2}"></span>
    <div style="display: flex; align-items: center; justify-content: space-between">
      <span style="font-size: 13px; font-weight: 700; color: {ACCD}">Lý thuyết · Bài 3.2 · Bước 2 / 4</span>
      <button type="button" aria-label="Đóng lý thuyết" style="width: 44px; height: 44px; border: 0; background: transparent; display: flex; align-items: center; justify-content: center; color: {INK}">{icon(I_CLOSE)}</button>
    </div>
    <h2 style="margin: 0; {SERIF}; font-size: 21px; font-weight: 600; line-height: 1.3">Thứ chỉ khác trưởng đúng một nốt: nốt 3.</h2>
    <p style="margin: 0; font-size: 15px; line-height: 1.55; color: #3d414a">Hợp âm <b>trưởng</b> = quãng 3 trưởng ở dưới (4 nửa cung), 3 thứ ở trên (3 nửa cung). Hợp âm <b>thứ</b> đổi chỗ hai quãng: 3 thứ ở dưới, 3 trưởng ở trên. Trên phím: hạ nốt giữa nửa cung.</p>
{figure(staff_triads("Khoá Sol. Hợp âm C và hợp âm Cm, nốt Mi giáng tô màu."), "6px 0 2px")}
{kb_cm_small}
    <div style="display: flex; gap: 8px; margin-top: auto">
      {btn("Nghe C rồi Cm", ic=I_PLAY, flex="1")}
      {btn("Mở cả bài", flex="1")}
    </div>
    {btn("Quay lại câu hỏi", True, h=52)}
  </section>"""
# root must be relative for the absolute children
body6 = body
screens.append(("V2-6-sheet-ly-thuyet", "V2-6 Chương: lý thuyết mở dạng sheet", body6, 844))

# ---------- V2-7 Luyện tab ----------
def prac_row(num, name, goal, done=False, nxt=False):
    if done:
        badge = f'<span style="width: 36px; height: 36px; flex: none; border-radius: 18px; background: {GREENT}; color: {GREEN}; display: flex; align-items: center; justify-content: center">{icon(I_CHECK, 18, 2.4)}</span>'
    elif nxt:
        badge = f'<span style="width: 36px; height: 36px; flex: none; border-radius: 18px; background: {ACC}; color: #fff; font-weight: 700; font-size: 13px; display: flex; align-items: center; justify-content: center">{num}</span>'
    else:
        badge = f'<span style="width: 36px; height: 36px; flex: none; border-radius: 18px; background: {GROUND2}; font-weight: 700; font-size: 13px; display: flex; align-items: center; justify-content: center">{num}</span>'
    box = f"border: 2px solid {ACC}" if nxt else f"border: 1px solid {HAIR}"
    return f"""      <a href="#" style="display: flex; align-items: center; gap: 12px; min-height: 56px; padding: 6px 12px; border-radius: 14px; background: #fff; {box}; text-decoration: none; color: {INK}">
        {badge}
        <span style="flex: 1; display: flex; flex-direction: column; gap: 1px"><span style="font-size: 15px; font-weight: 700">{name}</span><span style="font-size: 12px; color: {MUTED}">{goal}</span></span>
        <span style="color: {MUTED}">{icon(I_CHEV, 20)}</span>
      </a>"""

def group(title, count, expanded_rows=None):
    head = f"""    <button type="button" aria-expanded="{'true' if expanded_rows else 'false'}" style="min-height: 52px; display: flex; align-items: center; justify-content: space-between; border: 0; border-bottom: 1px solid {HAIR}; background: transparent; padding: 0 4px; font: inherit; color: {INK}">
      <span style="display: flex; flex-direction: column; align-items: flex-start; gap: 2px"><span style="font-size: 16px; font-weight: 700">{title}</span><span style="font-size: 13px; color: {MUTED}">{count}</span></span>
      <span style="color: {MUTED}; transform: rotate({90 if expanded_rows else 0}deg); display: flex">{icon(I_CHEV, 20)}</span>
    </button>"""
    rows = ""
    if expanded_rows:
        rows = f'    <div style="display: flex; flex-direction: column; gap: 8px; padding: 4px 0 6px">\n' + "\n".join(expanded_rows) + "\n    </div>"
    return head + "\n" + rows

body = f"""{topbar("Luyện")}
  <main style="flex: 1; overflow: hidden; padding: 0 16px 12px; display: flex; flex-direction: column; gap: 6px">
    <p style="margin: 0 0 4px; font-size: 15px; line-height: 1.5; color: #3d414a">Mọi chương, xếp theo việc luyện. Mỗi chương ghi bài lý thuyết của nó; nốt bạn hay sai sẽ hiện nhiều hơn.</p>
{group("Đọc nốt", "16 chương · 12 xong")}
{group("Nhịp", "7 chương · 7 xong")}
{group("Hợp âm", "14 chương · 2 xong", [prac_row("3.1", "Quãng · Bài 3.1", "Xong", True), prac_row("3.2", "Trưởng, thứ, giảm · Bài 3.2", "Xong khi: 12 câu ≥ 90 %, dưới 4 giây", nxt=True), prac_row("3.2", "Tìm hợp âm ba · Bài 3.2", "Xong khi: 10 câu ≥ 90 %, dưới 8 giây"), prac_row("3.3", "Đọc hợp âm · Bài 3.3", "Xong khi: 10 câu ≥ 90 %, dưới 8 giây")])}
{group("Modes", "7 chương · 0 xong")}
{group("Tai", "9 chương · 0 xong")}
  </main>
{nav("Luyện")}"""
screens.append(("V2-7-luyen", "V2-7 Luyện: mọi chương theo nhóm", body, 844))

# ---------- write ----------
notes = ["# Natto v2 canvas screens", "", "One Design Component per screen, 390 wide. File · frame title (VI) · size.", ""]
frames = []
for fname, title, b, h in screens:
    root_extra = ""
    html = doc(title, b, h)
    if fname.startswith("V2-6"):
        html = html.replace("display: flex; flex-direction: column; font-family", "position: relative; display: flex; flex-direction: column; font-family", 1)
    open(os.path.join(CANVAS, fname + ".dc.html"), "w").write(html)
    notes.append(f"- `{fname}.dc.html` · {title.split(' ', 1)[1]} · 390×{h}")
    m = re.search(r"<x-dc>.*?</helmet>\n(.*)\n</x-dc>", html, re.S)
    frames.append((title, m.group(1), h))
open(os.path.join(CANVAS, "NOTES.md"), "w").write("\n".join(notes) + "\n")

cells = "\n".join(f'<figure style="margin: 0; display: flex; flex-direction: column; gap: 10px"><figcaption style="font: 600 14px \'Be Vietnam Pro\', sans-serif; color: {MUTED}">{t}</figcaption><div style="border-radius: 28px; overflow: hidden; box-shadow: 0 0 0 1px {HAIR2}, 0 12px 32px rgba(29,31,36,.10); width: 390px; height: {h}px">{inner}</div></figure>' for t, inner, h in frames)
mock = f"""<!doctype html>
<html lang="vi">
<head>
<meta charset="utf-8">
<title>Natto v2 · mockups</title>
{FONTS}
<style>
body{{margin:0; background:#ece8df; font-family:'Be Vietnam Pro', system-ui, sans-serif; color:{INK}}}
a{{color:#3a5a8c}}
</style>
</head>
<body>
<header style="padding: 32px 40px 8px"><h1 style="margin: 0; {SERIF}; font-size: 28px; font-weight: 600">Natto v2: bài học + thực hành</h1><p style="margin: 6px 0 0; color: {MUTED}; font-size: 15px">Học (bản đồ) → Phần → Bài lý thuyết → Thực hành → Chương, và chương quay về lý thuyết. Xem LAYOUT.md.</p></header>
<main style="display: flex; flex-wrap: wrap; gap: 40px; padding: 24px 40px 60px; align-items: flex-start">
{cells}
</main>
</body>
</html>
"""
open(os.path.join(OUT, "mockups.html"), "w").write(mock)
print("ok", len(screens))
