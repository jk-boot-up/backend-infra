# Debezium

**Debezium reads a database's own diary and tells other programs about every change, without touching the program that made it.**

## The story

A second-hand shop has an old till program that nobody dares to change. It writes to a database. The website should show what is for sale, the moment it changes. Asking the database "anything new?" every minute is slow, and it never notices what was deleted.

| In the story | What it shows |
| --- | --- |
| What is already there | a first snapshot of the table |
| Something is sold | each change arrives with the old and the new values |
| Something is thrown away | deletions are seen too |
| "Never mind" | a transaction that is undone is never reported |
| The website takes a nap | after a restart it carries on where it stopped, and misses nothing |

Debezium runs here inside the program. Most teams run it as a Kafka connector, so that many programs can read the changes from [Kafka](../../messaging/kafka/).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The database keeps its diary until Debezium has read it. If Debezium is switched off for good, remove its replication slot, or the disk will slowly fill up. After a crash a change may arrive twice.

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
