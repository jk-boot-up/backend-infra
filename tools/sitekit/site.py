#!/usr/bin/env python3
"""Builds the website's front page, index.html, from README.md, LEARNING-PATH.md and the projects' own READMEs.

    python3 tools/sitekit/site.py            write index.html
    python3 tools/sitekit/site.py check      only say whether index.html is up to date, and whether something is missing
"""
import html
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parents[2]
GITHUB = "https://github.com/jk-boot-up/backend-infra"
LINK = re.compile(r"\[([^\]]+)\]\(([a-z-]+/[a-z0-9-]+)/\)")


def project(path):
    """What a card needs to know about one project."""
    readme = re.sub(r"<!--.*?-->", "", (ROOT / path / "README.md").read_text(), flags=re.S).strip()
    idea = next(l for l in readme.splitlines()[1:] if l.strip() and not l.startswith(("#", "!", "|", "-")))
    story = ROOT / path / "docs/animation.story"
    scene = re.search(r"^sub (.+)$", story.read_text(), re.M) if story.exists() else None
    page = ROOT / path / "docs/animation.html"
    if not scene and page.exists():
        scene = re.search(r'<p class="[^"]*">([^<]+)</p>', page.read_text())
    return {"title": readme.splitlines()[0].lstrip("# ").strip(), "idea": re.sub(r"\*\*|`", "", idea).strip(),
            "scene": scene.group(1) if scene else "", "watch": page.exists()}


def catalogue():
    """The categories of README.md, each with its groups and projects."""
    result = []
    for part in re.split(r"^## ", (ROOT / "README.md").read_text(), flags=re.M)[1:]:
        title, _, body = part.partition("\n")
        if "Folder: [`" not in body:
            continue
        groups = []
        for group in re.split(r"^### ", body, flags=re.M):
            paths = [m.group(2) for m in LINK.finditer(group)]
            if paths:
                name = group.partition("\n")[0] if groups or "### " + group.partition("\n")[0] in body else ""
                groups.append((name, paths))
        result.append((title.strip(), groups))
    return result


def paths_of_learning():
    """The sections of LEARNING-PATH.md: title, text, and lines that link to projects."""
    result = []
    for part in re.split(r"^## ", (ROOT / "LEARNING-PATH.md").read_text(), flags=re.M)[1:]:
        title, _, body = part.partition("\n")
        lines = [l[2:] for l in body.splitlines() if l.startswith("- ")]
        text = " ".join(l for l in body.splitlines() if l.strip() and not l.startswith("- "))
        result.append((title.strip(), text, lines))
    return result


def target(path, projects):
    return path + "/docs/animation.html" if projects[path]["watch"] else GITHUB + "/tree/main/" + path


def build():
    groups = catalogue()
    projects = {p: project(p) for _, gs in groups for _, ps in gs for p in ps}
    e = html.escape

    def linked(line):
        spots, last = [], 0
        for m in LINK.finditer(line):
            spots += [e(line[last:m.start()]), '<a href="%s">%s</a>' % (e(target(m.group(2), projects)), e(m.group(1)))]
            last = m.end()
        return "".join(spots) + e(line[last:])

    learn = "\n".join(
        '<details%s><summary>%s</summary>%s<ul>%s</ul></details>' % (
            " open" if i == 0 else "", e(t), "<p>%s</p>" % e(x) if x else "", "".join("<li>%s</li>" % linked(l) for l in ls))
        for i, (t, x, ls) in enumerate(paths_of_learning()))
    cards = []
    for title, gs in groups:
        anchor = re.sub(r"[^a-z]+", "-", title.lower()).strip("-")
        cards.append('<section class="cat" id="%s"><h2>%s</h2>' % (anchor, e(title)))
        for name, ps in gs:
            cards.append('<div class="group">%s<div class="cards">' % ("<h3>%s</h3>" % e(name) if name else ""))
            for p in ps:
                x = projects[p]
                watch = '<a class="go" href="%s/docs/animation.html">▶ Watch the story</a>' % p if x["watch"] else ""
                cards.append('<article class="card"><h4>%s</h4><p>%s</p>%s<div class="links">%s<a href="%s/tree/main/%s">%s</a></div></article>' % (
                    e(x["title"]), e(x["idea"]), '<p class="scene">%s</p>' % e(x["scene"]) if x["scene"] else "",
                    watch, GITHUB, p, "Code" if x["watch"] else "Read"))
            cards.append("</div></div>")
        cards.append("</section>")
    chips = "".join('<a href="#%s">%s</a>' % (re.sub(r"[^a-z]+", "-", t.lower()).strip("-"), e(t)) for t, _ in groups)
    page = (pathlib.Path(__file__).parent / "template.html").read_text()
    for key, value in {"__COUNT__": str(sum(x["watch"] for x in projects.values())), "__GITHUB__": GITHUB, "__CHIPS__": chips,
                       "__LEARN__": learn, "__CARDS__": "\n".join(cards)}.items():
        page = page.replace(key, value)
    return page, projects


def main():
    page, projects = build()
    listed = set(projects)
    there = {str(p.parent.relative_to(ROOT)) for p in ROOT.glob("*/*/README.md") if p.parts[-3] != "tools"}
    problems = ["not in README.md: " + p for p in sorted(there - listed)]
    problems += ["in LEARNING-PATH.md, but not in README.md: " + m.group(2)
                 for m in LINK.finditer((ROOT / "LEARNING-PATH.md").read_text()) if m.group(2) not in listed]
    out = ROOT / "index.html"
    if sys.argv[1:] == ["check"]:
        if not out.exists() or out.read_text() != page:
            problems.append("index.html is old: run python3 tools/sitekit/site.py")
    else:
        out.write_text(page)
    print("\n".join(problems) or "%d projects, all listed" % len(projects))
    sys.exit(1 if problems else 0)


if __name__ == "__main__":
    main()
