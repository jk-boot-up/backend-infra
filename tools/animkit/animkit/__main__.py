import sys

from . import build

if len(sys.argv) < 3 or sys.argv[1] not in ("build", "check"):
    raise SystemExit("usage: animkit.sh build|check all|<project> ...")
targets = sys.argv[2:]
if targets == ["all"]:
    targets = sorted(str(p.parent.parent.relative_to(build.REPO))
                     for p in build.REPO.glob("*/*/docs/animation.story"))
failed = 0
for target in targets:
    try:
        print("%-45s %s" % (target, build.run(target, voice=sys.argv[1] == "build")), flush=True)
    except build.StoryError as e:
        failed += 1
        print("%-45s PROBLEM: %s" % (target, e), flush=True)
raise SystemExit(1 if failed else 0)
