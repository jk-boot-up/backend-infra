# Event sourcing and CQRS

**Event sourcing keeps everything that happened and works out the present from it. CQRS keeps separate views for reading, one for each question.**

## The story

A village chess club used to wipe its points onto a slate. Then somebody asked why Ida has two points, and nobody knew. Now the club writes every game into a notebook, and the boards on the wall are only made from it.

| In the story | What it shows |
| --- | --- |
| Only the result | what a normal table forgets |
| Write down what happened | events, and checking before writing |
| Count it again | replaying the events |
| A new question | a new view from old events |
| The board is a little late | eventual consistency between writing and reading |
| A mistake stays in the book | corrections, not deletions |
| A photo saves time | snapshots |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Event sourcing and CQRS are two ideas that go well together, but you can have either one alone. Many systems only separate reading from writing, for example with a search index next to the database.

It is not for everything. An address book does not need its whole history. Think twice when people have a right to be forgotten: a notebook that never loses anything makes this hard, so keep personal data somewhere else and only a reference in the notebook. And events live for ever, so your program must still understand the ones from years ago.

[Kafka](../../messaging/kafka/) is often used to carry events to other programs. [Outbox](../outbox/) shows how to save and tell in one step.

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
