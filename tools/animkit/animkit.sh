#!/usr/bin/env bash
#
# animkit -- builds a project's narrated animation, docs/animation.html.
#
#   tools/animkit/animkit.sh build messaging/kafka     one or more projects
#   tools/animkit/animkit.sh check messaging/kafka     check the story file only, no voice
#   tools/animkit/animkit.sh build all                 every project with a docs/animation.story
#
# Uses the same voice and Python environment as tools/videokit. Builds one project at a time.
#
set -euo pipefail
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
export VIDEOKIT_HOME="${VIDEOKIT_HOME:-$HOME/.cache/videokit}"
PY="$VIDEOKIT_HOME/venv/bin/python"
[ -x "$PY" ] || "$HERE/../videokit/videokit.sh" help > /dev/null    # sets the environment up
PYTHONPATH="$HERE:$HERE/../videokit" exec "$PY" -m animkit "$@"
