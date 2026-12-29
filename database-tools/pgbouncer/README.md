# PgBouncer

**PgBouncer lets many programs share a few PostgreSQL connections.**

## The story

A public workshop has twenty benches. A hundred visitors come, each needs a bench for a moment, and most of the time they only stand around. A porter at the door hands out a bench when somebody really works, and takes it back at once.

| In the story | What it shows |
| --- | --- |
| A bench for every visitor | PostgreSQL connections are few and expensive |
| A porter at the door | a hundred clients share five connections |
| What you leave on the bench | session settings leak in transaction mode |
| Only for this job | `set local` inside a transaction |
| Somebody falls asleep | an open transaction blocks a connection, and waiting has a limit |
| Ask the porter | the statistics that PgBouncer offers |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The story uses transaction mode: a connection belongs to you only from the beginning to the end of a transaction. It saves the most, and everything that lives longer than a transaction needs care, such as settings, `LISTEN`, and temporary tables. Session mode has no such surprises, and saves less.

A Java program usually has its own pool already, for example HikariCP. PgBouncer pays off when many programs, or many copies of one program, use the same database. The password in this project is for this local lab only.

## Run

Docker must be running. The two servers need about 200 MB together, and are removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
