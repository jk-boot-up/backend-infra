# Docker

**Docker packs a program together with everything it needs into one trunk, and opens it in exactly the same way on every computer.**

## The story

A puppet theatre travels from town to town. Building the stage from memory never worked: something was always missing. So they pack the whole stage into a trunk. Every town gets the same show, a broken stage is simply replaced, and only the guest book must never be lost.

| In the story | What it shows |
| --- | --- |
| Packing the trunk | building an image from a [`Dockerfile`](stage/Dockerfile) |
| Two towns, one show | two containers from one image, each with its own free port |
| One new line | layers: only what changed is built again |
| Scribbles on the stage | files written in a container disappear with it |
| The guest book | a volume keeps data when containers come and go |
| The ticket booth | containers in one network find each other by name, others do not |
| A greedy puppet | a memory limit protects the neighbours |
| Who is in charge here? | running as an ordinary user instead of root |
| The curtain falls | stopping politely, so the program can finish its work |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A container is not a small computer. It is an ordinary program, fenced in, and it shares the kernel of its host. So keep images small, never put passwords into them, pin the version of the base image, and do not run as root.

## Run

Docker must be running, with the `docker` command installed. The program types the same commands you would type. It removes everything it made when it ends, and touches nothing else.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
