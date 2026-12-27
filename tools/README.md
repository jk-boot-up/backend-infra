# Tools

Local tools that turn one `concept.toml` into a project's documents, diagrams, animation and narrated 4K video. Nothing here uploads anything.

```bash
tools/conceptkit/conceptkit.sh check redis              # tests, slides, rule checks, contact sheets
tools/conceptkit/conceptkit.sh build redis --no-media   # everything except the video
tools/conceptkit/conceptkit.sh build redis              # everything
tools/videokit/videokit.sh all redis                    # only the video
```

They need Python 3, `ffmpeg`, Node and a JDK, plus Docker for projects that use it. The Python packages and the voice are kept in `~/.cache/videokit`.

## How a video teaches

- **One connected story** around a real-world example. Each fix leads to the next problem. No numbered parts.
- **The problem comes before the answer**, often with a short pause to think.
- **Pictures build up** as they are explained: `[[page]]` in a speech reveals the next stage, `[[ask]]` stops for a question.
- **New words appear when they are needed**, always next to the everyday idea.
- **Every result is real.** Slides may only show lines from `docs/expected-output.txt`; the checker enforces it.
- **It works by ear.** The narration describes what the picture shows.
- **No version numbers and no line numbers**, spoken or shown.
- **A recap and a short self-check** close the story.
