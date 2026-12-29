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

## Animations without a video

`animkit` turns a short text file, `docs/animation.story`, into a narrated moving picture, `docs/animation.html`. It is the lighter way: no video, no diagrams, about half a minute of work for each project.

```bash
tools/animkit/animkit.sh check messaging/kafka     # is the story file right?
tools/animkit/animkit.sh build messaging/kafka     # voice it and write the page
tools/animkit/animkit.sh build all                 # every project that has a story file
```

- Every sentence is voiced on its own, so the picture moves exactly with the words.
- The page has a sound button, light, medium and dark colours, and keys for everything.
- The output on the page is copied from `docs/expected-output.txt`, and the build stops if the steps of the story and the output do not match.
- The sound files in `docs/audio/` are in git, so the narrator can be heard right after a download. Without them the page still plays, silently.
- The format of the story file is explained at the top of `tools/animkit/animkit/story.py`.

## The website

[jk-boot-up.github.io/backend-infra](https://jk-boot-up.github.io/backend-infra/) shows the files of the `main` branch. Its front page, `index.html`, is built from `README.md`, `LEARNING-PATH.md` and the READMEs of the projects:

```bash
python3 tools/sitekit/site.py          # after adding a project or changing its README
python3 tools/sitekit/site.py check    # is it up to date, and is every project listed?
```
