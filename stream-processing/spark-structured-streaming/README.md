# Spark Structured Streaming

**Spark treats a stream as a table that keeps growing. You write an ordinary question about a table, and Spark keeps the answer up to date in small batches.**

## The story

Every till in a supermarket drops a small file with its latest receipts into a folder. The manager wants the takings so far, the takings by hour, and names instead of product numbers. Nobody wants to count yesterday's files again.

| In the story | What it shows |
| --- | --- |
| The first files arrive | a folder read as a stream, with a running total |
| Only the new file | the next run reads only what it has not seen |
| Names instead of numbers | joining the stream with an ordinary table |
| The till that was offline | totals by hour, and a limit on how late a receipt may be |

Spark runs here inside the program, with two workers as threads. On a cluster the same questions run on many machines.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Spark works in small batches, so answers are usually seconds old, not milliseconds. If every event must be handled at once, look at [Flink](../flink/). The checkpoint folder is what makes a restart safe: never delete it while you still need the totals.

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
