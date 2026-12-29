# etcd

**etcd is a small notebook that several computers keep together. Every line has a history, and everyone is told when a line changes. Kubernetes keeps its whole memory in it.**

## The story

Robots carry boxes in a warehouse. They read their orders from a shared notebook. A robot whose battery is empty must disappear from the list, two robots must never take the same box, and the boss wants to know what a line said an hour ago.

| In the story | What it shows |
| --- | --- |
| Writing a line | keys that look like folders, read together by their first part |
| What did it say before? | every change has a number, and old values can still be read |
| "Robots, listen!" | watching for changes, starting from any point in the past |
| An empty battery | a lease: the line vanishes when nobody renews it |
| Two robots, one box | a transaction that checks and writes in one step |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

etcd is for settings and agreements, a few gigabytes at most, and not for your business data. Old values are thrown away regularly, so do not use the history as an archive. A real installation has three or five servers.

## Run

Docker must be running. The program starts its own throwaway servers, reachable only from this computer, and removes them when it ends.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # against real servers, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
