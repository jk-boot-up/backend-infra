# Saga

**A saga is a job in several steps at different places, where every step knows how to undo itself.**

## The story

A school trip needs a bus, a museum and a lunch. Three companies have three phones, and nobody can book all three in one moment. When the restaurant says no, the bus and the museum are already booked. The planner has to put everything back in order, and also survive a busy line and a day in bed.

| In the story | What it shows |
| --- | --- |
| A trip in three calls | one job made of separate steps |
| No room for lunch | what is left behind when a later step fails |
| Undo, last one first | compensation: every step has a matching cancellation |
| Nobody picks up | a cancellation is repeated until it works |
| The planner falls ill | the diary makes it possible to carry on after a crash |
| What others can see | a saga is not hidden from others while it runs |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Here one planner leads the whole job. That is called orchestration. In the other style, choreography, each company reacts to the message of the one before; there is no planner, and also nobody who sees the whole trip.

A saga is not a database transaction. If everything is in one database, use a transaction: it is simpler and safer. The planner can also crash after a booking and before writing it in the diary, so each step should allow itself to be repeated ([idempotency](../idempotency/)). Tools such as [Temporal](../../workflows/temporal/) keep the diary for you.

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
