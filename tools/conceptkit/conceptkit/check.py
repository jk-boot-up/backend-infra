"""Local checks against tools/README.md, so a reviewer reads a short report and a few
contact sheets instead of every slide.

    tools/conceptkit/conceptkit.sh check <project> [--no-render]

Runs the unit tests, conceptkit docs and videokit slides, then prints only problems:
long or too many console lines, console lines the program never printed, numbered parts, version numbers,
slides that talk too long, and moments without a picture.
Writes contact sheets (12 slides each) to <project>/build/sheets/sheet-N.png (not committed).
"""

import re
import subprocess
import sys
import tomllib
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]


def sh(*cmd, cwd=REPO):
    r = subprocess.run([str(c) for c in cmd], cwd=cwd, capture_output=True, text=True)
    return r.returncode, (r.stdout + r.stderr)[-1500:]


def check(slug, render=True):
    pdir = next(REPO.glob("*/%s/concept.toml" % slug)).parent
    problems = []
    if render:
        for cmd, cwd in ((["./gradlew", "-q", "test"], pdir),
                         (["tools/conceptkit/conceptkit.sh", "docs", slug], REPO),
                         (["tools/videokit/videokit.sh", "slides", slug], REPO)):
            for old in (pdir / "video" / "build").glob("*.png") if cmd[0].endswith("videokit.sh") else ():
                old.unlink()
            code, out = sh(*cmd, cwd=cwd)
            if code:
                print("FAILED: %s\n%s" % (" ".join(cmd), out))
                return 1
    d = tomllib.loads((pdir / "concept.toml").read_text())
    kinds = [s["kind"] for s in d["scene"]]
    for k in ("classes", "acts"):
        if k not in kinds:
            problems.append("no scene of kind %r" % k)
    for i, a in enumerate(d["act"], 1):
        if not a.get("figure"):
            problems.append("act %d has no figure (fine only if its output alone shows the example)" % i)
        page = 0
        for c in a.get("console", []):
            if c[0] == "---":
                page = 0
                continue
            page += 1
            if len(c[0]) > 68:
                problems.append("act %d: console line over 68 chars: %s" % (i, c[0][:50]))
        if page > 14 or len(a.get("console", [])) > 14 and not any(c[0] == "---" for c in a["console"]):
            problems.append("act %d: more than 14 console lines on one slide; split with [\"---\", \"\"] + [[page]]" % i)
    ns = {}
    exec((pdir / "video" / "scenes.py").read_text(), ns)
    # The author's rules for what is said and shown.
    for sc in ns["SCENES"]:
        text = "%s %s %s" % (sc["title"], "" if sc["kind"] in ("code", "figure") else sc.get("body"), sc["narration"])
        for what, pattern in (("numbered part", r"(?i)\b(?:first|second|third|next|last|\d+(?:st|nd|rd|th)) (?:demo|act|chapter)\b"
                                                r"|\b(?:act|chapter|demo) (?:one|two|three|\d)"),
                              ("version number", r"(?i)\b(?:redis|java|junit|gradle|jedis|docker) \d|(?<![\d.])\d+\.\d+\.\d+(?![\d.])|\bversion\b"),
                              ("line number", r"(?i)\bline (?:number )?\d+")):
            m = re.search(pattern, text)
            if m:
                problems.append("%s: %s in %r" % (sc["key"], what, m.group(0)))
        said = re.sub(r"\[\[slnc \d+\]\]", " ", sc["narration"])
        if len(said.split()) > 130:
            problems.append("%s: %d words on one slide; split it with [[page]]" % (sc["key"], len(said.split())))
    # Every answer shown on a slide must be a line the program really printed.
    golden = {" ".join(ln.split()) for ln in (pdir / "docs" / "expected-output.txt").read_text().splitlines()}
    for a in d["act"]:
        for c in a.get("console", []):
            if " ".join(c[0].split()) not in golden:
                problems.append("%s: not in the golden output: %s" % (a["title"], c[0]))
    anim = (pdir / "docs" / "animation.html").read_text()
    labels = re.findall(r'"label": "([^"]+)"', anim)
    print("scenes: %d   animation steps: %d   figures: %s" % (
        len(list((pdir / "video" / "build").glob("*.png"))), len(labels),
        ", ".join(a["figure"] for a in d["act"] if a.get("figure"))))
    print("animation: " + " | ".join(l[:40] for l in labels))
    # contact sheets
    from PIL import Image, ImageDraw
    out = pdir / "build" / "sheets"
    out.mkdir(parents=True, exist_ok=True)
    pngs = sorted((pdir / "video" / "build").glob("*.png"))
    for k in range(0, len(pngs), 12):
        sheet = Image.new("RGB", (3 * 640, 4 * 360), "black")
        dr = ImageDraw.Draw(sheet)
        for j, p in enumerate(pngs[k:k + 12]):
            x, y = (j % 3) * 640, (j // 3) * 360
            sheet.paste(Image.open(p).resize((640, 360)), (x, y))
            dr.text((x + 6, y + 340), p.stem, fill="yellow")
        sheet.save(out / ("sheet-%d.png" % (k // 12 + 1)))
    print("sheets: " + ", ".join(str(p) for p in sorted(out.glob("sheet-*.png"))))
    print("PROBLEMS:\n  " + "\n  ".join(problems) if problems else "no problems found")
    return 0



