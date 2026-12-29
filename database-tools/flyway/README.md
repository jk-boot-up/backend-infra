# Flyway

**Flyway changes a database step by step, with numbered notes, and remembers which ones have been carried out.**

## The story

A small swimming club keeps its members in a table, on the office computer and on the one at the pool. The table keeps changing. As long as somebody does it by hand, the two computers drift apart. So every change is written on a note, and each computer works through the notes in the same order.

| In the story | What it shows |
| --- | --- |
| Changed by hand | why databases drift apart |
| Change notes | versioned migrations |
| A new computer | an empty database ends up exactly the same |
| Nothing to do | running it again is harmless |
| Somebody rewrites a note | checksums protect what has been carried out |
| A note with a mistake | stop, repair, carry on |
| Without closing the club | add first, remove later, so old and new programs both work |
| A table without notes | starting with a database that already exists (baseline) |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The notes are in [`src/main/resources`](src/main/resources). Usually the program carries them out when it starts. The database here is H2, inside the program. On PostgreSQL, a note with a mistake is undone completely; on many other databases, the first half of it stays.

Flyway notes are plain SQL for one kind of database, and going back means writing a new note. If you need the same changes for several kinds of databases, or a way back, look at [Liquibase](../liquibase/).

## Run

No server and no Docker needed: everything runs inside the program.

```bash
./gradlew run
```

## Test

```bash
./gradlew test
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
