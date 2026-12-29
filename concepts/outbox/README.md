# Outbox

**The outbox pattern saves a change and the message about it in one database transaction, so that neither can exist without the other.**

## The story

An animal shelter does two things for every adoption: it writes the adoption in its book, and it sends a letter to the vet. When the power fails between the two, the book and the vet no longer agree. A simple tray next to the book solves it.

| In the story | What it shows |
| --- | --- |
| Book first, then the letter | the message gets lost |
| Letter first, then the book | a message about something that never happened |
| A tray next to the book | change and message in one transaction |
| The courier comes | a relay sends what is waiting, in order |
| The courier falls | a message can be delivered twice, but is never lost |
| The vet checks the number | the receiver ignores what it already knows |
| Keeping the tray small | removing what has been sent |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The program uses a real database, H2, in memory, so the transaction in the story is a real one. The vet and the courier are plain objects. In a real system, the vet is reached through a broker such as [Kafka](../../messaging/kafka/) or [RabbitMQ](../../messaging/rabbitmq/).

The courier can also be a ready-made tool: [Debezium](../../stream-processing/debezium/) reads the database's own diary and sends every new letter. Messages arrive a little later than the change, and some arrive twice, so receivers need [idempotency](../idempotency/).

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
