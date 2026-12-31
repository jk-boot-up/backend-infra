# Specification

The rules every project in this repository follows. Read this before adding or changing one.

## Who it is for

Somebody who knows nothing about the topic yet. They should understand it easily by watching, by listening, or by reading.

## How a topic is explained

- **One connected story.** Each project explains its topic as a whole, from the basics to the advanced parts. Each solution leads to the next problem.
- **A real-world example.** Every project has the everyday situation that suits its topic best: an airport desk, a bakery, a coast with lighthouses. Every project has its own story.
- **No numbered parts, anywhere.** Never "first demo, second demo, third demo", and no numbered acts, scenes, examples or lessons. This holds for videos, narration, pages, READMEs, code comments, program output and file names. A part is named after what happens in it.
- **Plain words.** Short sentences, and every new term explained when it first appears.
- **No version numbers in anything spoken.** Versions belong in the build files.
- **Honest.** Each README says what the technology is not good at, and when to choose something else.

## What a project contains

| Path | What it is |
| --- | --- |
| `README.md` | the idea in one sentence, the story, what each part shows, how to run and test it |
| `src/main/java` | the program that tells the story |
| `src/test/java` | tests of the parts, and one test of the whole story |
| `docs/expected-output.txt` | exactly what the program prints |
| `docs/animation.story` | the text of the animation |
| `docs/animation.html` | the narrated animation |
| `docs/audio/` | the narrator's voice, one file for each part |

A technology that is too heavy for the computer described below gets a page to read instead of a program, and the page says why.

## Code

- Java, built with Gradle through the wrapper, so nothing has to be installed first.
- Stable releases only, as close to the latest as possible. No previews or release candidates.
- Industry-standard practice: small classes with clear names, no deprecated calls, and compiler warnings about them fail the build.
- The output is the same on every run. Ports, random ids and times of day are never printed.
- `./gradlew test` is quick and needs no Docker. When a project needs a server, `./gradlew integrationTest` starts it in Docker and runs the whole story.
- Everything runs on your own computer. No cloud account, no real passwords or keys.

## Memory

Everything must work on a computer with 8 GB of memory.

- Programs and tests have a heap of at most 128 MB, unless the technology cannot run with that.
- Every container has a firm memory limit, as low as the server allows.
- One project runs at a time.

## Animations

- Every project has one, with a narrator. The picture moves together with the words.
- **Sound on and off:** a button switches the narrator on or off at any moment, without losing the place.
- **Themes:** light, medium and dark, at least.
- Buttons to play, pause, replay a part and jump to any part. The keyboard works too.
- **One player bar, the same on all websites** (`https://jk-boot-up.github.io/player/player.js`), stays at the bottom: Back, Play, Next, a line to move along, the list of steps and the sound.
  Everything else is in its Settings. The page keeps its own buttons for when it is opened without the internet.
- The page shows the program's real output, and each part of the animation has the same name as the matching part of the output.
- The page opens straight from the disk and needs no internet connection.
- Without its sound files, the page still plays, silently.

How to build them: [`tools/README.md`](tools/README.md).

## Videos

Made later, and only when asked for.

- 4K, narrated, with subtitles, made for YouTube. They follow the same teaching rules as everything above.
- Built one at a time.
- Nothing is uploaded or scheduled before the author has watched it and said so.

## Layout

- A folder for each category, and in it a folder for each technology: `caching/redis`, `databases/postgres`.
- The main `README.md` groups each category further where that helps, for example SQL and NoSQL databases.
- A technology that fits several categories is listed under its most common use.
- Ideas that many tools share, such as sharding, are not products. They live in `concepts/`.
- `LEARNING-PATH.md` says where to start and what to open next. Its sections have names, not numbers.
- Something planned but not started is marked "Planned".

## What goes into git

- **Yes:** code, tests, documents, animation pages and their sound files.
- **No:** videos, build output, secrets.
- Commits and pushes happen only when the author asks. The author is the only name on a commit, and the message says what changed and nothing else.

## When a project is finished

- All its tests pass, and the output matches `docs/expected-output.txt` in repeated runs.
- The memory limits hold.
- The animation opens, plays, can be muted, and is readable in every theme. Each sound file is as long as its part of the picture.
- What the narrator says is what the code really does.
- No numbered parts are left, and every link in the documents works.
- After a push, GitHub runs the quick tests of every changed project (`.github/workflows/tests.yml`). They have to be green.
- The project is listed in the main `README.md` and in the `README.md` of its category, and the website is rebuilt (`python3 tools/sitekit/site.py`).
