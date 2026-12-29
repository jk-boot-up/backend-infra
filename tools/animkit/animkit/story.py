"""Reads docs/animation.story, the source of a project's animation.

    title Kafka
    sub One line under the title.
    node app 0 1 📱 Order app        id, column, row, picture, name

    # Writing It Down                a step; the title names a section of expected-output.txt
    The app writes down each event.  spoken sentence(s); the lines below it happen meanwhile
    > app diary : placed : ok        something travels from app to diary (tone: ok, bad, amber)
    + app copy : placed              the same, at the same moment as the line before
    x app diary : placed             it sets off but never arrives
    = diary : 24 events : ok         a note on a box
    ! diary                          the box stops working        ^ diary   it works again
    * app diary                      boxes appear                 - diary   a box goes away
    $                                the real output appears now (otherwise with the last sentence)

    # Before We Start ~              the ~ marks a step without program output

A box appears the first time a step mentions it. Notes are cleared when a new step begins.
"""

import re

TONES = ("ok", "bad", "amber", "")


class StoryError(Exception):
    pass


def sections(expected):
    """expected-output.txt -> {"WRITING IT DOWN": [lines]}, in order."""
    out, name = {}, None
    for line in expected.splitlines():
        m = re.match(r"== (.*) ==$", line)
        if m:
            name = m.group(1)
            out[name] = []
        elif name is not None:
            out[name].append(line)
    return {k: "\n".join(v).rstrip().split("\n") for k, v in out.items()}


def parse(text, expected):
    story = {"title": "", "sub": "", "nodes": [], "steps": []}
    ids, step, chunk = set(), None, None

    def known(node, n):
        if node not in ids:
            raise StoryError("line %d: no box called %r" % (n, node))
        return node

    for n, raw in enumerate(text.splitlines(), 1):
        line = raw.strip()
        if not line:
            continue
        word, _, rest = line.partition(" ")
        rest = rest.strip()
        if step is None and word in ("title", "sub"):
            story[word] = rest
        elif step is None and word == "node":
            i, col, row, icon, name = rest.split(" ", 4)
            ids.add(i)
            story["nodes"].append({"id": i, "col": float(col), "row": float(row), "icon": icon, "name": name})
        elif word == "#":
            plain = rest.endswith("~")
            step = {"title": rest.rstrip("~ "), "chunks": [], "plain": plain}
            story["steps"].append(step)
            chunk = None
        elif word in (">", "+", "x", "=", "!", "^", "*", "-", "$"):
            if chunk is None:
                raise StoryError("line %d: an action needs a sentence before it" % n)
            parts = [p.strip() for p in rest.split(" : ")]
            tone = parts.pop() if len(parts) > 1 and parts[-1] in TONES else ""
            who = parts[0].split()
            label = " : ".join(parts[1:])
            for w in who:
                known(w, n)
            if word in (">", "+", "x") and (len(who) != 2 or not label):
                raise StoryError("line %d: a move needs two boxes and a label" % n)
            if word == "=" and (len(who) != 1 or not label):
                raise StoryError("line %d: a note needs one box and a text" % n)
            if len(label) > 34:
                raise StoryError("line %d: label is too long for the picture (%d)" % (n, len(label)))
            chunk["do"].append({"k": word, "who": who, "label": label, "tone": tone})
        else:
            if step is None:
                raise StoryError("line %d: text before the first step" % n)
            chunk = {"text": line, "do": []}
            step["chunks"].append(chunk)

    real = sections(expected)
    titles = [s["title"].upper() for s in story["steps"] if not s["plain"]]
    if titles != list(real):
        raise StoryError("steps and program output differ:\n  story  %s\n  output %s" % (titles, list(real)))
    for s in story["steps"]:
        s["out"] = [] if s["plain"] else real[s["title"].upper()]
        if not s["chunks"]:
            raise StoryError("step %r says nothing" % s["title"])
    used = {w for s in story["steps"] for c in s["chunks"] for a in c["do"] for w in a["who"]}
    if ids - used:
        raise StoryError("boxes never used: %s" % ", ".join(sorted(ids - used)))
    spots = [(b["col"], b["row"]) for b in story["nodes"]]
    if len(set(spots)) != len(spots):
        raise StoryError("two boxes in the same place")
    return story
