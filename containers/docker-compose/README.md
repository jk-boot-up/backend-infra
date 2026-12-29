# Docker Compose

**Docker Compose describes several containers that belong together in one file, and starts, changes and stops them with one command.**

## The story

A corner cafe has a kitchen, waiters and a till. Every morning somebody had to remember what to switch on, and in which order. Now it is all written on one sheet of paper. At lunch time more waiters come, the menu changes, one waiter faints, and in the evening one command closes everything.

| In the story | What it shows |
| --- | --- |
| One file, one command | [`compose.yaml`](compose.yaml), `docker compose up` |
| Who waits for whom? | health checks, and a start order that waits until a service is really ready |
| Calling by name | every service is found under its own name |
| Only one door to the street | only published ports can be reached from outside |
| Lunch time | several copies of one service |
| A new menu | only what changed is replaced |
| A waiter faints | a restart policy |
| Closing time | `docker compose down` removes the containers and keeps the volume |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Compose works on one computer. If that computer fails, everything is gone, and a new version means a short break. When you need more than one computer, look at [Kubernetes](../kubernetes/). Add `--volumes` to `down` only when you really want to delete the data.

## Run

Docker must be running, with the `docker compose` command installed. Everything the story starts has the project name `infra-cafe`, and is removed when it ends.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
