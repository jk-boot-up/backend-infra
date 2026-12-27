"""Pictures for the Redis video, drawn by the `figure` slide kind.

A picture builds up while it is explained: cfg["stage"] says how much of it is shown.
Values come from docs/expected-output.txt, which the program prints and the tests
check, so a picture can never disagree with the code.
"""

import re
from pathlib import Path

from videokit.slides import draw
from videokit.slides.theme import (AMBER, CLIENT, CONSOLE, CYAN, GREEN, LINE, MONO_B, MUTED, PANEL, ROSE, SANS,
                                   SANS_B, TEXT, W, font)

OUT = (Path(__file__).resolve().parent.parent / "docs" / "expected-output.txt").read_text()
CELL = (22, 32, 54)
PAPER = (253, 246, 227)
INK = (40, 44, 60)


def found(pattern):
    """The first group of a pattern in the program's output; fails when the output changes."""
    return re.search(pattern, OUT).group(1)


# ---------------------------------------------------------------- small parts

def text(d, x, y, s, colour=TEXT, size=32, bold=False, anchor="la", mono=False):
    d.text((x, y), s, font=font(MONO_B if mono else SANS_B if bold else SANS, size), fill=colour, anchor=anchor)


def pill(d, x, y, s, colour, w=None, size=28):
    f = font(SANS_B, size)
    w = w or int(f.getlength(s)) + 48
    d.rounded_rectangle([x, y, x + w, y + 50], radius=25, fill=colour)
    d.text((x + w // 2, y + 25), s, font=f, fill=CONSOLE, anchor="mm")
    return x + w


def caption(d, s, colour=AMBER, y=905):
    f = draw.fitted_font(SANS_B, s, W - 200, 38, 26)
    d.text((W // 2, y), s, font=f, fill=colour, anchor="ma")


def card(d, x, y, w, h, colour, fill=PANEL, width=4):
    d.rounded_rectangle([x, y, x + w, y + h], radius=18, fill=fill, outline=colour, width=width)


def row(d, x, y, w, name, value, colour, h=62, size=30, value_colour=None):
    d.rounded_rectangle([x, y, x + w, y + h], radius=10, fill=CELL, outline=colour, width=3)
    text(d, x + 22, y + h // 2, name, TEXT, size, True, "lm", True)
    text(d, x + w - 22, y + h // 2, value, value_colour or colour, size, True, "rm", True)


def person(d, x, y, name, colour, s=1.0):
    r = int(28 * s)
    d.ellipse([x - r, y, x + r, y + 2 * r], fill=colour)
    d.rounded_rectangle([x - int(46 * s), y + int(64 * s), x + int(46 * s), y + int(130 * s)], radius=int(24 * s), fill=colour)
    if name:
        text(d, x, y + int(140 * s), name, TEXT, 28, True, "ma")


def crowd(d, x, y, n, colour, cols=10, gap=34):
    for i in range(n):
        cx, cy = x + (i % cols) * gap, y + (i // cols) * gap
        d.ellipse([cx, cy, cx + 22, cy + 22], fill=colour)


def notepad(d, x, y, w, h, title="REDIS"):
    d.rounded_rectangle([x, y, x + w, y + h], radius=14, fill=PAPER, outline=AMBER, width=5)
    d.rectangle([x + 5, y + 14, x + w - 5, y + 66], fill=AMBER)
    for i in range(int(w // 60)):
        cx = x + 34 + i * (w - 68) / max(1, int(w // 60) - 1)
        d.ellipse([cx - 7, y - 9, cx + 7, y + 13], fill=CONSOLE, outline=AMBER, width=3)
    text(d, x + w // 2, y + 40, title, INK, 30, True, "mm")


def note(d, x, y, w, name, value, colour=INK, size=30):
    text(d, x + 24, y, name, INK, size, True, "la", True)
    text(d, x + w - 24, y, value, colour, size, True, "ra", True)
    d.line([(x + 20, y + size + 14), (x + w - 20, y + size + 14)], fill=(214, 202, 170), width=2)


def drum(d, x, y, w, h, title, sub="", colour=CLIENT):
    e = 50
    d.rectangle([x, y + e // 2, x + w, y + h - e // 2], fill=PANEL)
    d.ellipse([x, y + h - e, x + w, y + h], fill=PANEL, outline=colour, width=4)
    d.rectangle([x + 4, y + e // 2, x + w - 4, y + h - e // 2], fill=PANEL)
    d.line([(x + 2, y + e // 2), (x + 2, y + h - e // 2)], fill=colour, width=4)
    d.line([(x + w - 2, y + e // 2), (x + w - 2, y + h - e // 2)], fill=colour, width=4)
    d.ellipse([x, y, x + w, y + e], fill=PANEL, outline=colour, width=4)
    text(d, x + w // 2, y + h // 2 + (0 if sub else 10), title, colour, 34, True, "mm")
    if sub:
        text(d, x + w // 2, y + h // 2 + 44, sub, MUTED, 26, False, "mm")


def server(d, x, y, w, h, title, colour, sub="", dead=False):
    card(d, x, y, w, h, ROSE if dead else colour)
    for i in range(3):
        d.ellipse([x + 22 + i * 26, y + 20, x + 36 + i * 26, y + 34], fill=ROSE if dead else colour)
    text(d, x + w // 2, y + 74, title, ROSE if dead else colour, 34, True, "mm")
    if sub:
        text(d, x + w // 2, y + 116, sub, MUTED, 25, False, "mm")
    if dead:
        text(d, x + w // 2, y + h - 62, "✗", ROSE, 72, True, "mm")


def big(d, x, y, number, what, colour):
    text(d, x, y, number, colour, 110, True, "ma")
    text(d, x, y + 130, what, MUTED, 30, False, "ma")


def right(d, x1, y, x2, colour=MUTED, width=5):
    draw.arrow_right(d, x1, y, x2, colour, width)


def left(d, x1, y, x2, colour=MUTED, width=5):
    draw.arrow_left(d, x1, y, x2, colour, width)


# ---------------------------------------------------------------- the pictures

def shop(img, d, cfg):
    n = cfg["stage"]
    person(d, 190, 380, "a shopper", GREEN)
    card(d, 420, 350, 330, 210, CYAN)
    text(d, 585, 425, "MAYA'S SHOP", CYAN, 36, True, "mm")
    text(d, 585, 480, "the web page", MUTED, 28, False, "mm")
    right(d, 270, 455, 410, GREEN)
    drum(d, 1500, 300, 300, 310, "DATABASE", "the back room")
    if n == 1:
        right(d, 765, 430, 1485, CLIENT)
        left(d, 1485, 490, 765, CLIENT)
        text(d, 1125, 380, "“How much is the kettle?”", TEXT, 32, True, "mm")
        text(d, 1125, 540, "a long walk, for every visitor", MUTED, 30, False, "mm")
        caption(d, "Safe and complete, but far away and slow")
    if n >= 2:
        notepad(d, 860, 280, 400, 340)
        note(d, 860, 380, 400, "kettle", "25")
        note(d, 860, 450, 400, "mug", "8")
        note(d, 860, 520, 400, "lamp", "40")
        right(d, 765, 430, 850, AMBER)
        left(d, 850, 490, 765, AMBER)
        right(d, 1275, 455, 1485, MUTED)
        text(d, 1380, 415, "only if needed", MUTED, 24, False, "mm")
        caption(d, "The notepad by the till: small, close, and very fast", y=700)
    if n >= 3:
        for i, (word, what, c) in enumerate((("IN MEMORY", "kept in the computer's fast memory", GREEN),
                                             ("NAMES AND VALUES", "ask by name, get the value", AMBER),
                                             ("SHARED", "every part of the shop can use it", CYAN))):
            x = 110 + i * 580
            card(d, x, 790, 540, 140, c)
            text(d, x + 270, 835, word, c, 34, True, "mm")
            text(d, x + 270, 888, what, TEXT, 26, False, "mm")


def one_note(img, d, cfg):
    n = cfg["stage"]
    notepad(d, 130, 240, 700, 420)
    if n < 3:
        note(d, 130, 350, 700, "price:kettle", found(r"GET price:kettle +-> (\d+)"), size=46)
        text(d, 300, 450, "THE NAME", ROSE, 32, True, "ma")
        text(d, 806, 450, "THE VALUE", (20, 130, 90), 32, True, "ra")
        text(d, 300, 495, "called the key", INK, 28, False, "ma")
    else:
        text(d, 480, 440, "(empty)", (150, 140, 110), 46, True, "mm")
    if n == 1:
        card(d, 930, 300, 860, 300, CYAN)
        text(d, 1360, 370, "price : kettle", CYAN, 56, True, "mm", True)
        text(d, 1360, 450, "what it is : which one", TEXT, 36, False, "mm")
        text(d, 1360, 520, "a naming habit that keeps notes tidy", MUTED, 30, False, "mm")
        caption(d, "Redis stores a value under a name", y=760)
    if n >= 2:
        rows = [("SET", "write the note", "price:kettle 25", GREEN), ("GET", "read the note", "price:kettle", CYAN)]
        if n >= 3:
            rows += [("DEL", "tear it off", "price:kettle", ROSE), ("GET", "nothing there", "(nil)", MUTED)]
        for i, (cmd, what, arg, c) in enumerate(rows):
            y = 240 + i * 130
            card(d, 930, y, 860, 108, c)
            text(d, 965, y + 54, cmd, c, 46, True, "lm", True)
            text(d, 1090, y + 34, arg, TEXT, 32, True, "lm", True)
            text(d, 1090, y + 78, what, MUTED, 27, False, "lm")
        caption(d, "Set, get, delete: most of Redis is as simple as this" if n == 2 else "Nil means: there is no note with that name", y=820)


def cache(img, d, cfg):
    n = cfg["stage"]
    without = found(r"WITHOUT REDIS:\n +5 visits, trips to the database: (\d+)")
    with_ = found(r"WITH REDIS:\n(?:.*\n){5} +5 visits, trips to the database: (\d+)")
    for i in range(5):
        y = 250 + i * 112
        c = GREEN if n == 1 or (n >= 3 or i == 0) else LINE
        d.ellipse([110, y, 160, y + 50], fill=c)
        text(d, 180, y + 25, "visit %d" % (i + 1), TEXT if c == GREEN else MUTED, 30, True, "lm")
        if n == 1:
            right(d, 330, y + 25, 1340, CLIENT, 4)
        elif i == 0:
            right(d, 330, y + 25, 640, AMBER, 4)
            right(d, 1050, y + 25, 1340, CLIENT, 4)
            text(d, 1195, y + 58, "MISS", ROSE, 30, True, "mm")
        elif n >= 3:
            right(d, 330, y + 25, 640, GREEN, 4)
            text(d, 485, y - 2, "HIT", GREEN, 26, True, "mm")
    if n >= 2:
        notepad(d, 655, 240, 380, 560)
        note(d, 655, 350, 380, "price:kettle", "25", size=28)
        text(d, 845, 460, "look here first", INK, 32, True, "ma")
        if n >= 3:
            text(d, 845, 560, "copy kept,", INK, 30, False, "ma")
            text(d, 845, 602, "used again", INK, 30, False, "ma")
    drum(d, 1355, 260, 280, 420, "DATABASE")
    text(d, 1740, 380, without if n == 1 else with_, ROSE if n == 1 else GREEN, 160, True, "ma")
    text(d, 1740, 570, "trips" if (without if n == 1 else with_) != "1" else "trip", MUTED, 34, False, "ma")
    caption(d, "Five visits, five long walks" if n == 1 else "The first visitor pays for the walk" if n == 2
            else "This is called caching: keep a copy close, and use it again")


def stale(img, d, cfg):
    n = cfg["stage"]
    old, new = found(r"the page still shows: (\d+)"), found(r"the page now shows: (\d+)")
    drum(d, 130, 290, 380, 300, "DATABASE")
    text(d, 320, 525, "kettle = " + new, GREEN, 38, True, "mm")
    notepad(d, 740, 290, 440, 300)
    card(d, 1410, 290, 380, 300, CYAN)
    text(d, 1600, 340, "THE PAGE", CYAN, 32, True, "mm")
    if n == 1:
        note(d, 740, 420, 440, "price:kettle", old, (200, 40, 70), 32)
        text(d, 1600, 460, old, ROSE, 130, True, "mm")
        right(d, 1190, 440, 1400, ROSE)
        caption(d, "The database says %s. The note still says %s." % (new, old), ROSE, 690)
    if n >= 2:
        steps = ("1. change the database", "2. tear off the old note", "3. the next visit writes a fresh one")
        note(d, 740, 420, 440, "price:kettle", new, (20, 130, 90), 32)
        right(d, 525, 440, 730, GREEN)
        right(d, 1190, 440, 1400, GREEN)
        text(d, 1600, 460, new, GREEN, 130, True, "mm")
        for i, s in enumerate(steps):
            text(d, (130, 660, 1225)[i], 665, s, TEXT, 28, True)
    if n >= 3:
        card(d, 330, 750, 1260, 140, AMBER)
        text(d, 380, 820, found(r"seconds this copy may live: (\d+)"), AMBER, 84, True, "lm")
        text(d, 540, 797, "seconds to live", AMBER, 34, True, "lm")
        text(d, 540, 845, "after that Redis removes the note by itself", TEXT, 30, False, "lm")
        caption(d, "A copy always needs an end: delete it, and give it a time limit", y=925)


def basket(img, d, cfg):
    n = cfg["stage"]
    person(d, 190, 330, "Ana", GREEN, 1.3)
    card(d, 380, 240, 640, 380, GREEN)
    text(d, 410, 285, "basket:ana", GREEN, 38, True, "lm", True)
    text(d, 990, 285, "a hash", MUTED, 30, False, "rm")
    row(d, 410, 340, 580, "kettle", found(r"kettle = (\d+)"), CYAN, 80, 38)
    row(d, 410, 440, 580, "mug", "2" if n == 1 else found(r"mug = (\d+)"), CYAN if n == 1 else AMBER, 80, 38)
    if n == 1:
        text(d, 700, 565, "one name, with small fields inside", MUTED, 28, False, "mm")
    if n == 2:
        text(d, 700, 565, "add 1 to one field, leave the rest", AMBER, 30, True, "mm")
    if n >= 2:
        text(d, 380, 660, "Without a hash: read the whole basket, change it, write it all back.", MUTED, 28)
    if n >= 3:
        card(d, 1110, 240, 680, 380, AMBER)
        text(d, 1140, 285, "recent:ana", AMBER, 38, True, "lm", True)
        text(d, 1760, 285, "a list", MUTED, 30, False, "rm")
        for i, p in enumerate(found(r"kept: +(.+)").split(", ")):
            x = 1140 + i * 210
            d.rounded_rectangle([x, 370, x + 195, 460], radius=12, fill=CELL, outline=AMBER, width=3)
            text(d, x + 97, 415, p, TEXT, 32, True, "mm")
        text(d, 1140, 500, "newest", GREEN, 28, True)
        text(d, 1755, 500, "oldest", MUTED, 28, True, "ra")
        text(d, 1450, 575, "lamp fell off the end", ROSE, 28, True, "mm")
        caption(d, "Pick the shape that fits the job, and Redis does the work", y=800)


def front_page(img, d, cfg):
    n = cfg["stage"]
    card(d, 110, 230, 700, 560, CYAN)
    text(d, 140, 275, "visitors:today", CYAN, 36, True, "lm", True)
    text(d, 780, 275, "a set", MUTED, 30, False, "rm")
    text(d, 140, 335, "arriving:  ana  ben  ana  cara  ana", MUTED, 30)
    for i, (p, c) in enumerate((("ana", GREEN), ("ben", AMBER), ("cara", CLIENT))):
        x = 220 + i * 240
        d.ellipse([x - 85, 430, x + 85, 600], fill=CELL, outline=c, width=5)
        text(d, x, 515, p, c, 38, True, "mm")
    text(d, 460, 680, found(r"different visitors: (\d+)") + " different visitors", GREEN, 40, True, "mm")
    text(d, 460, 740, "each name is kept only once", MUTED, 28, False, "mm")
    if n >= 2:
        tops = re.findall(r"top 3: (.+)", OUT)
        top = [t.split() for t in tops[0 if n == 2 else 1].split(", ")]
        card(d, 900, 230, 910, 560, AMBER)
        text(d, 930, 275, "bestsellers", AMBER, 36, True, "lm", True)
        text(d, 1780, 275, "a sorted set", MUTED, 30, False, "rm")
        for i, (p, score) in enumerate(top):
            y = 340 + i * 125
            c = (AMBER, CYAN, CLIENT)[i]
            text(d, 940, y + 45, "%d" % (i + 1), c, 52, True, "lm")
            d.rounded_rectangle([1010, y, 1010 + 90 * int(score), y + 90], radius=12, fill=c)
            text(d, 1030 + 90 * int(score), y + 45, "%s  %s" % (p, score) if int(score) < 7 else score, TEXT, 34, True, "lm")
            if int(score) >= 7:
                text(d, 1040, y + 45, p, CONSOLE, 36, True, "lm")
        text(d, 1355, 745, "always in order, best first" if n == 2 else "4 kettles sold: the kettle climbs to the top",
             MUTED if n == 2 else GREEN, 29, n > 2, "mm")
        caption(d, "No sorting on our side: Redis keeps the ranking ready", y=850)


def last_lamp(img, d, cfg):
    n = cfg["stage"]
    fix = n >= 3
    person(d, 230, 260, "Ana", GREEN, 1.2)
    person(d, 230, 580, "Ben", AMBER, 1.2)
    card(d, 1330, 330, 440, 330, CYAN)
    text(d, 1550, 385, "stock:lamp", CYAN, 36, True, "mm", True)
    if not fix:
        text(d, 1550, 520, "1" if n == 1 else "0", TEXT, 150, True, "mm")
        for y in (290, 610):
            right(d, 360, y, 1310, GREEN if y < 400 else AMBER, 4)
            text(d, 830, y - 30, "looks:  1 left", TEXT, 34, True, "mm")
        if n >= 2:
            for y in (400, 720):
                right(d, 360, y, 1310, ROSE, 4)
                text(d, 830, y - 30, "buys, and writes:  0", ROSE, 34, True, "mm")
            caption(d, "One lamp in the shop. Two lamps sold.", ROSE, 850)
        else:
            caption(d, "Both looked at the same moment. Both saw one lamp.", y=850)
    else:
        a = re.search(r"Ana takes one -> (-?\d+)", OUT).group(1)
        b = re.search(r"Ben takes one -> (-?\d+)", OUT).group(1)
        text(d, 1550, 520, "DECR", GREEN, 90, True, "mm")
        text(d, 1550, 605, "take one, tell me what is left", MUTED, 26, False, "mm")
        for y, got, ok, c in ((330, a, True, GREEN), (650, b, False, AMBER)):
            right(d, 360, y - 20, 1310, c, 4)
            left(d, 1310, y + 40, 360, c, 4)
            text(d, 830, y - 52, "take one", TEXT, 32, True, "mm")
            text(d, 830, y + 84, "%s   →   %s" % (got, "SOLD" if ok else "SORRY, SOLD OUT"), GREEN if ok else ROSE, 36, True, "mm")
        caption(d, "Redis does one thing at a time, so nobody can slip in between", y=850)


def sale(img, d, cfg):
    n = cfg["stage"]
    crowd(d, 120, 290, 100, GREEN)
    text(d, 280, 650, "100 shoppers", TEXT, 34, True, "ma")
    if n == 1:
        card(d, 640, 300, 480, 330, ROSE)
        text(d, 880, 365, "“Enough left?”", TEXT, 38, True, "mm")
        text(d, 880, 430, "yes, yes, yes, yes ...", ROSE, 36, True, "mm")
        text(d, 880, 510, "“Then take one.”", TEXT, 38, True, "mm")
        text(d, 880, 580, "two separate steps", MUTED, 28, False, "mm")
        right(d, 480, 460, 625, GREEN)
        right(d, 1135, 460, 1270, ROSE)
        big(d, 1420, 330, found(r"sold: (\d+), left in stock"), "sold", ROSE)
        big(d, 1680, 330, found(r"left in stock: (-\d+)"), "left in stock", ROSE)
        caption(d, "Ten kettles. A hundred sold. Ninety angry customers.", ROSE, 790)
    if n >= 2:
        card(d, 640, 250, 620, 440, GREEN)
        text(d, 950, 295, "ONE SCRIPT, RUN AS ONE STEP", GREEN, 30, True, "mm")
        for i, s in enumerate(("how many are left?", "not enough: stop, say no", "enough: take them, say yes")):
            d.rounded_rectangle([680, 345 + i * 105, 1220, 430 + i * 105], radius=12, fill=CELL, outline=LINE, width=3)
            text(d, 710, 387 + i * 105, s, (TEXT, ROSE, GREEN)[i], 32, True, "lm")
        right(d, 480, 460, 625, GREEN)
        caption(d, "Nobody else gets a turn until the whole script is finished", y=790)
    if n >= 3:
        right(d, 1275, 460, 1370, GREEN)
        big(d, 1500, 230, found(r"sold: (\d+), refused"), "sold", GREEN)
        big(d, 1720, 230, found(r"refused: (\d+)"), "refused", AMBER)
        big(d, 1610, 460, found(r"refused: \d+, left in stock: (\d+)"), "left in stock", CYAN)


def trips(img, d, cfg):
    n = cfg["stage"]
    one, together = re.findall(r"messages Redis received: (\d+)", OUT)
    pill(d, 110, 225, "ONE BY ONE", ROSE)
    card(d, 110, 300, 260, 220, CYAN)
    text(d, 240, 410, "THE PAGE", CYAN, 34, True, "mm")
    server(d, 1160, 300, 260, 220, "REDIS", AMBER)
    for i in range(9):
        y = 312 + i * 24
        (right if i % 2 == 0 else left)(d, 385 if i % 2 == 0 else 1145, y, 1145 if i % 2 == 0 else 385, ROSE if i % 2 == 0 else LINE, 3)
    big(d, 1640, 310, one, "messages", ROSE)
    if n >= 2:
        pill(d, 110, 575, "ALL IN ONE ENVELOPE (a pipeline)", GREEN)
        card(d, 110, 650, 260, 180, CYAN)
        text(d, 240, 740, "THE PAGE", CYAN, 34, True, "mm")
        server(d, 1160, 650, 260, 180, "REDIS", AMBER)
        right(d, 385, 700, 1145, GREEN, 8)
        left(d, 1145, 785, 385, GREEN, 8)
        d.rounded_rectangle([640, 655, 890, 745], radius=8, fill=PAPER, outline=GREEN, width=4)
        text(d, 765, 700, "100 questions", INK, 28, True, "mm")
        big(d, 1640, 645, together, "message", GREEN)
        caption(d, "The travelling was the slow part, not the answering")


def packers(img, d, cfg):
    n = cfg["stage"]
    if n <= 2:
        pill(d, 110, 225, "A LOUDSPEAKER: publish and subscribe", AMBER)
        card(d, 130, 380, 330, 230, CYAN)
        text(d, 295, 495, "THE SHOP", CYAN, 38, True, "mm")
        d.polygon([(620, 450), (760, 370), (760, 620), (620, 540)], fill=AMBER)
        for r in (60, 110, 160):
            d.arc([780 - r, 495 - r, 780 + r, 495 + r], -40, 40, fill=AMBER, width=8)
        right(d, 475, 495, 605, CYAN)
        if n == 1:
            person(d, 1330, 400, "packer listening", GREEN, 1.4)
            text(d, 1000, 340, "“order 101!”", TEXT, 40, True)
            text(d, 1560, 480, "heard", GREEN, 44, True, "lm")
            caption(d, "Everyone who is listening right now hears it", y=780)
        else:
            d.ellipse([1290, 400, 1370, 480], outline=MUTED, width=4)
            d.rounded_rectangle([1266, 490, 1394, 582], radius=30, outline=MUTED, width=4)
            text(d, 1330, 600, "packer at lunch", MUTED, 28, True, "ma")
            text(d, 1000, 340, "“order 102!”", TEXT, 40, True)
            text(d, 1560, 480, "lost", ROSE, 44, True, "lm")
            caption(d, "Redis does not keep the message. Nobody heard it, so it is gone.", ROSE, 780)
        return
    pill(d, 110, 225, "A LINE OF ORDERS: a stream", GREEN)
    done = n >= 4
    for i, (o, c, s) in enumerate((("201", AMBER if not done else GREEN, "with Sam" if not done else "packed by Rita"),
                                   ("202", CYAN if not done else GREEN, "with Rita" if not done else "packed by Rita"),
                                   ("203", LINE, "waiting"), ("204", LINE, "waiting"))):
        x = 130 + i * 420
        card(d, x, 330, 360, 170, c)
        text(d, x + 180, 390, "order " + o, TEXT, 42, True, "mm")
        text(d, x + 180, 450, s, c if c != LINE else MUTED, 30, True, "mm")
        if i < 3:
            right(d, x + 365, 415, x + 415, MUTED, 4)
    person(d, 310, 580, "Sam", AMBER if not done else ROSE, 1.2)
    person(d, 730, 580, "Rita", CYAN, 1.2)
    if not done:
        text(d, 900, 640, "Each order stays in the line until", TEXT, 34, True)
        text(d, 900, 690, "a packer says: finished.", TEXT, 34, True)
        caption(d, "Nobody there? The orders simply wait.", y=870)
    else:
        text(d, 310, 545, "computer stopped", ROSE, 28, True, "mm")
        left(d, 660, 660, 400, GREEN)
        text(d, 900, 640, "Sam took it but never said finished,", TEXT, 34, True)
        text(d, 900, 690, "so Redis still remembers it. Rita takes over.", GREEN, 34, True)
        caption(d, "No order is forgotten, even when a computer stops", y=870)


def rush(img, d, cfg):
    n = cfg["stage"]
    crowd(d, 120, 330, 50, GREEN)
    text(d, 280, 530, "50 shoppers", TEXT, 34, True, "ma")
    notepad(d, 640, 290, 420, 300)
    drum(d, 1290, 290, 280, 300, "DATABASE")
    before, after = re.findall(r"50 shoppers ask\n +trips to the database: (\d+)", OUT)
    if n == 1:
        text(d, 850, 440, "just expired", (200, 40, 70), 36, True, "mm")
        for i in range(7):
            right(d, 480, 340 + i * 34, 625, GREEN, 3)
            right(d, 1075, 340 + i * 34, 1280, ROSE, 3)
        big(d, 1725, 330, before, "trips", ROSE)
        caption(d, "The note runs out at the busiest moment, and everyone runs to the back room", ROSE, 740)
    if n >= 2:
        right(d, 480, 440, 625, GREEN)
        right(d, 1075, 440, 1280, GREEN)
        text(d, 850, 400, "lock:kettle", INK, 34, True, "mm", True)
        text(d, 850, 450, "“I am fetching it”", (20, 130, 90), 32, True, "mm")
        big(d, 1725, 330, after, "trip", GREEN)
        for i, (s, c) in enumerate((("one shopper gets the lock and goes", GREEN), ("the others wait a moment and look again", AMBER))):
            card(d, 130 + i * 850, 660, 800, 100, c)
            text(d, 530 + i * 850, 710, s, c, 32, True, "mm")
        if n == 2:
            caption(d, "One person goes. Everyone else waits by the till.", y=830)
    if n >= 3:
        text(d, 850, 520, "gone after 10 s", (200, 40, 70), 30, True, "mm")
        caption(d, "The lock has a time limit too, in case its owner never comes back", y=830)


def full(img, d, cfg):
    n = cfg["stage"]
    lru = n >= 2
    card(d, 110, 240, 1180, 440, ROSE if not lru else GREEN)
    text(d, 140, 285, "REDIS MEMORY", MUTED, 30, True, "lm")
    text(d, 1260, 285, "100% FULL" if not lru else "room again", ROSE if not lru else GREEN, 30, True, "rm")
    for i in range(12):
        x, y = 145 + (i % 6) * 188, 330 + (i // 6) * 165
        out = lru and i in (1, 2, 3)
        c = AMBER if i == 0 else LINE if not out else GREEN
        d.rounded_rectangle([x, y, x + 170, y + 145], radius=12, fill=CELL, outline=c, width=4)
        text(d, x + 85, y + 55, "photo %d" % (i + 1) if not out else "new %d" % i, TEXT if not out else GREEN, 30, True, "mm")
        text(d, x + 85, y + 102, "looked at now" if i == 0 and lru else "stored" if out else "", AMBER if i == 0 else GREEN, 20, True, "mm")
    card(d, 1420, 330, 370, 250, ROSE if not lru else GREEN)
    text(d, 1605, 400, "a new photo", TEXT, 36, True, "mm")
    text(d, 1605, 480, "REFUSED" if not lru else "STORED", ROSE if not lru else GREEN, 50, True, "mm")
    left(d, 1410, 455, 1300, ROSE if not lru else GREEN, 6)
    text(d, W // 2, 740, "rule:  " + ("noeviction" if not lru else "allkeys-lru"), CYAN, 42, True, "ma", True)
    caption(d, "Never throw anything away: safe, but new notes are turned down" if not lru
            else "Throw out what nobody has used for the longest time", y=830)


def power(img, d, cfg):
    n = cfg["stage"]
    pill(d, 110, 225, "MEMORY ONLY", ROSE)
    notepad(d, 110, 310, 430, 220)
    note(d, 110, 415, 430, "basket:ana", "3 mugs", size=30)
    d.polygon([(760, 300), (690, 430), (745, 430), (715, 550), (815, 400), (755, 400), (800, 300)], fill=AMBER)
    text(d, 755, 565, "power cut", AMBER, 30, True, "ma")
    right(d, 555, 420, 675, MUTED)
    right(d, 830, 420, 950, MUTED)
    notepad(d, 965, 310, 430, 220)
    text(d, 1180, 450, "(empty)", (200, 40, 70), 40, True, "mm")
    text(d, 1450, 420, "GONE", ROSE, 60, True, "lm")
    if n >= 2:
        pill(d, 110, 615, "ALSO A DIARY ON DISK", GREEN)
        card(d, 110, 690, 430, 150, GREEN)
        text(d, 325, 735, "diary: append-only file", GREEN, 28, True, "mm")
        text(d, 325, 790, "add 3 mugs for Ana", TEXT, 28, True, "mm")
        right(d, 555, 765, 950, GREEN)
        text(d, 750, 730, "read it back after restart", MUTED, 26, False, "mm")
        notepad(d, 965, 670, 430, 180)
        note(d, 965, 760, 430, "basket:ana", "3 mugs", (20, 130, 90), 30)
        text(d, 1450, 760, "SAFE", GREEN, 60, True, "lm")
        if n == 2:
            caption(d, "Every change is also written down, one after another")
    if n >= 3:
        caption(d, "Diary: loses very little.   Snapshot: a photograph every few minutes.   Many shops use both.")


def second(img, d, cfg):
    n = cfg["stage"]
    dead, promoted = n >= 2, n >= 3
    server(d, 330, 300, 460, 260, "MAIN SERVER", GREEN, "not answering" if dead else "reads and writes", dead)
    server(d, 1130, 300, 460, 260, "NEW MAIN SERVER" if promoted else "COPY", GREEN if promoted else CYAN,
           "reads and writes" if promoted else "read only")
    text(d, 1360, 490, "price:kettle = " + found(r"read from the copy: +price:kettle = (\d+)"), TEXT, 30, True, "mm", True)
    if not dead:
        text(d, 560, 490, "price:kettle = 20", TEXT, 30, True, "mm", True)
        right(d, 805, 430, 1115, GREEN, 6)
        text(d, 960, 390, "every change", MUTED, 28, False, "mm")
        caption(d, "The copy follows along, and can answer questions too", y=700)
    elif not promoted:
        caption(d, "The main server is dead. The copy still knows every price.", y=700)
    else:
        for i in range(3):
            x = 760 + i * 200
            d.ellipse([x - 34, 650, x + 34, 718], outline=AMBER, width=5)
            d.ellipse([x - 12, 672, x + 12, 696], fill=AMBER)
        text(d, 960, 745, "Redis Sentinel: watchers who agree, then promote the copy", AMBER, 32, True, "ma")
        caption(d, "The shop stays open", GREEN, 840)


def cluster(img, d, cfg):
    n = cfg["stage"]
    x0, x1 = 160, 1760
    unit = (x1 - x0) / 16384
    parts = ((0, 5460, "SERVER ONE", GREEN), (5461, 10922, "SERVER TWO", AMBER), (10923, 16383, "SERVER THREE", CYAN))
    for a, b, name, c in parts:
        xa, xb = x0 + a * unit, x0 + b * unit
        server(d, int(xa) + 30, 225, int(xb - xa) - 60, 150, name, c)
        d.rectangle([xa + 2, 410, xb - 2, 490], fill=CELL, outline=c, width=4)
        text(d, (xa + xb) // 2, 450, "%d – %d" % (a, b), c, 30, True, "mm")
    if n == 1:
        caption(d, "16,384 numbered drawers, shared out between three servers", y=590)
        return
    slots = re.findall(r"(price:\w+) +checksum +(\d+) -> slot +(\d+)", OUT)
    kettle, lamp = slots[0], slots[2]
    if n in (2, 3):
        for i, ((key, total, slot), c) in enumerate(((kettle, GREEN), (lamp, AMBER))):
            y = 590 + i * 100
            card(d, 160, y, 1600, 80, c)
            text(d, 190, y + 40, key, c, 34, True, "lm", True)
            text(d, 620, y + 40, "checksum %s" % total, TEXT, 32, True, "lm")
            text(d, 1010, y + 40, "÷ 16384, remainder", MUTED, 30, False, "lm")
            text(d, 1730, y + 40, "drawer %s" % slot, c, 36, True, "rm")
            sx = x0 + int(slot) * unit
            d.polygon([(sx - 14, 520), (sx + 14, 520), (sx, 494)], fill=c)
            text(d, sx, 524, key.split(":")[1], c, 26, True, "ma")
        caption(d, "The name alone decides the drawer. No list to look up." if n == 2
                else "Ask the wrong server, and it points you to the right one: MOVED " + lamp[2], y=830)
    if n >= 4:
        slot = found(r"basket:\{ana\} +slot (\d+)")
        sx = x0 + int(slot) * unit
        d.polygon([(sx - 14, 520), (sx + 14, 520), (sx, 494)], fill=CYAN)
        for i, key in enumerate(("basket:{ana}", "recent:{ana}")):
            card(d, 160 + i * 820, 600, 780, 100, CYAN)
            text(d, 190 + i * 820, 650, key, CYAN, 36, True, "lm", True)
            text(d, 910 + i * 820, 650, "drawer " + slot, TEXT, 32, True, "rm")
        caption(d, "Only the part in braces is counted, so Ana's things stay together", y=790)


def recap(img, d, cfg):
    n = cfg["stage"]
    rows = [("the page is slow", "keep a copy close", 1), ("the price changed", "delete it, add a time limit", 1),
            ("baskets, rankings", "hash, list, set, sorted set", 1), ("the last lamp, twice", "one step: DECR", 2),
            ("the big sale", "one script", 2), ("a hundred questions", "one pipeline", 2),
            ("orders to pack", "a stream", 2), ("everyone at once", "a lock with a time limit", 3),
            ("memory is full", "drop the least used", 3), ("a power cut", "a diary on disk", 3),
            ("a dead server", "a second copy", 3), ("too big for one", "a cluster", 3)]
    pill(d, 110, 215, "THE PROBLEM", ROSE)
    pill(d, 480, 215, "WHAT REDIS GIVES", GREEN)
    if n >= 2:
        pill(d, 1000, 215, "THE PROBLEM", ROSE)
        pill(d, 1370, 215, "WHAT REDIS GIVES", GREEN)
    for i, (p, s, stage) in enumerate(rows):
        if n < stage:
            continue
        x, y = 110 + (i // 6) * 890, 290 + (i % 6) * 105
        now = stage == n
        d.rounded_rectangle([x, y, x + 820, y + 86], radius=12, fill=CELL, outline=AMBER if now else LINE, width=4 if now else 2)
        text(d, x + 22, y + 43, p, TEXT, 27, True, "lm")
        text(d, x + 370, y + 43, "→", MUTED, 30, True, "lm")
        text(d, x + 415, y + 43, s, GREEN, 27, True, "lm")
