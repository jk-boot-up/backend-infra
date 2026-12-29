"""Prints the projects to test as a line for GitHub: projects=["caching/redis", ...]

BEFORE is the commit that the changes are compared with. Without a usable one, all projects are chosen.
Changes to documents, pages and sound files do not need a test, except the expected output.
"""
import json
import os
import pathlib
import subprocess


def git(*args):
    return subprocess.run(["git", *args], capture_output=True, text=True)


everything = sorted(str(p.parent) for p in pathlib.Path(".").glob("*/*/build.gradle"))
before = os.environ.get("BEFORE", "")
known = before and git("cat-file", "-e", before + "^{commit}").returncode == 0
if known:
    changed = set()
    for name in git("diff", "--name-only", before, "HEAD").stdout.splitlines():
        folder = "/".join(name.split("/")[:2])
        only_text = name.endswith((".md", ".html", ".story", ".m4a", ".png"))
        if folder in everything and not only_text:
            changed.add(folder)
    chosen = sorted(changed)
else:
    chosen = everything
print("projects=" + json.dumps(chosen))
