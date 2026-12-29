# Idempotency

**An idempotent request can be sent again and again, and still has its effect only once.**

## The story

Grandma sends Leo ten coins of pocket money through a connection that keeps breaking. When she hears nothing, she cannot know what happened: maybe the question was lost, maybe only the answer. Trying again is the only sensible thing to do, so the bank has to make it harmless.

| In the story | What it shows |
| --- | --- |
| The line goes dead | silence can mean two different things |
| She tries again | a repeated request that counts twice |
| A number on the slip | the idempotency key |
| Two clicks at once | the check and the change have to be one step |
| An old number, a new wish | the same key with other contents is a mistake, and is refused |
| Some wishes are safe anyway | "set to" can be repeated, "add" cannot |
| How long to remember | keys are kept for a limited time |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The caller chooses the number once for each wish, and keeps it for every retry. A new number for each attempt would help nobody. Payment companies use exactly this, usually as a header called `Idempotency-Key`.

In a real system, the number must be saved in the same database transaction as the change. Message brokers deliver some messages twice, so receivers need the same trick: see [outbox](../outbox/).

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
