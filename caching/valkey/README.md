# Valkey

**Valkey is a fast, shared, in-memory data store. It began as an open-source copy of Redis, speaks the same language, and is run by the Linux Foundation.**

## The story

Tickets for a big concert go on sale at noon. Thousands of fans arrive in the same minute, there are only a few seats, and some visitors are robots. The ticket shop needs a fair queue, seats that are held but not forgotten, and a limit on how fast anyone may click.

| In the story | What it shows |
| --- | --- |
| The queue outside | a sorted set as a fair waiting line, ordered by arrival |
| Letting people in | taking the first few out of the line in one step |
| Holding a seat | `SET` with "only if nobody has it" and a time limit |
| Paying for the seat | a script that checks the owner and sells in one step |
| Someone clicks too fast | a counter with a time limit, used as a rate limit |
| Speaking Redis | the server answers the same commands as [Redis](../redis/) |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Most programs written for Redis work with Valkey without changes, but the two projects now add features separately. Check any newer command before you rely on it in both.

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
