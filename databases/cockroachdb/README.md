# CockroachDB

**CockroachDB looks like one ordinary SQL database, but it is several servers that keep copies of everything and agree on every change.**

## The story

A hospital must always have at least one doctor on duty at night. The duty list lives in a database that has to keep working when a server breaks, and it must not be fooled when two doctors go home in the same second.

| In the story | What it shows |
| --- | --- |
| Three servers, one list | written through one server, read through another |
| Two doctors go home | each looks, sees two on duty and leaves. CockroachDB refuses one of them, because together the changes break the rule |
| Trying again | the refused change is repeated, now sees the truth, and stays |
| A server breaks | one of three is stopped at once, and reading and writing go on |

The program starts three real servers in Docker. They talk to each other inside a private Docker network, without passwords, which is fine for a short story on one computer and never for a real system.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Every change needs an answer from most of the servers, so writing takes longer than on a single machine. With three servers one may fail, with five servers two. Programs should always be ready to repeat a refused transaction.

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
