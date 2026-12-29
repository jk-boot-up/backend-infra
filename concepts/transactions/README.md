# Transactions

**A transaction makes several changes happen together or not at all, and decides how much people who work at the same time may notice of each other.**

## The story

A beekeeper has a little shop with honey, candles, a cash box, and two sellers, Rosa and Tom. As long as one of them works alone, everything is easy. The trouble begins when both work at the same moment.

| In the story | What it shows |
| --- | --- |
| Both or neither | commit and rollback |
| Half-done work | dirty reads |
| The same question, two answers | read committed, and repeatable read |
| The last one writes over it | lost updates, and optimistic locking |
| One dog must stay awake | write skew, and `select ... for update` |
| Each waits for the other | a deadlock, and trying again |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Everything here runs against a real database, H2, inside the program. Databases have the same names for their levels, but not always the same behaviour: in [PostgreSQL](../../databases/postgres/), for example, nobody can ever see half-done work. Read the page of your own database once.

The strictest level is called serializable: the result is always as if everybody had worked one after the other. It is the easiest to think about. The price is that the database sometimes says "please begin again", and your program has to do that.

Keep transactions short, and never wait for a person or another service in the middle of one. For work at several places, where one database cannot help, see [Saga](../saga/) and [Outbox](../outbox/).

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
