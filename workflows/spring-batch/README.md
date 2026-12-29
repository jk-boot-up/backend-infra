# Spring Batch

**Spring Batch works through large amounts of data in small piles, and carries on after a failure without doing anything twice.**

## The story

Once a month, a village waterworks turns a thousand meter readings into a thousand bills. It happens at night, when nobody is watching. The power may fail, some lines are smudged, and in the morning, every house must have exactly one bill.

| In the story | What it shows |
| --- | --- |
| Pile by pile | chunks: one transaction for each hundred bills |
| Never twice | a finished job cannot be started again by mistake |
| The power fails | only the unfinished pile is lost |
| Carry on after breakfast | a restart continues after the last full pile |
| Lines nobody can read | skipping a few bad lines, and stopping when there are too many |
| An empty pen | trying again after a short failure |
| The log book | every run is written down |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The log book is a set of tables in the same database as the bills, here H2 inside the program. That is why bills and progress are saved together, or not at all. The month is the identity of the job: January exists once.

Spring Batch does not decide when to start; a clock such as [Quartz](../quartz/) or [Kubernetes](../../containers/kubernetes/) does that. It is made for data that has an end. For data that never stops arriving, look at [Kafka Streams](../../stream-processing/kafka-streams/).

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
