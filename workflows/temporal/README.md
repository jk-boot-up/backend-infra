# Temporal

**Temporal lets a long job carry on exactly where it was, even when the program that does it is gone.**

## The story

Repairing an old violin takes weeks. The strings have to be ordered, the customer has to agree, the glue has to dry for thirty days. In that time, people go home, fall ill or change jobs. The repair itself must never forget where it was.

| In the story | What it shows |
| --- | --- |
| A job that takes weeks | a workflow made of steps (activities) |
| How far is it | a query |
| The workshop closes | the program stops, and a message (a signal) still arrives |
| Somebody else carries on | another worker continues, and nothing is done twice |
| Thirty days of patience | a timer that costs nothing while it waits |
| The glue shop is closed | a failed step is tried again |
| Nobody answers | a time limit, and undoing an earlier step |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The first half of the story runs against Temporal's small server for developers, in Docker. The second half uses a test server inside the program that can jump over waiting time, so thirty days take a moment.

The workflow code, [`RepairByTheBook`](src/main/java/com/jk/explore/infra/temporal/RepairByTheBook.java), is ordinary Java, but it must always do the same when it is read again: no random numbers, no clock, no calls to the outside. Those belong in activities, and an activity may run more than once, so make it [idempotent](../../concepts/idempotency/). For one short job in one program, all this is too much; [Quartz](../quartz/) or a plain transaction is enough.

## Run

Docker must be running. The server gets 256 MB at most, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
