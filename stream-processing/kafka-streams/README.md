# Kafka Streams

**Kafka Streams is a Java library that turns a flow of events into answers that are always up to date. There is no extra server: it runs inside your own program.**

## The story

A city has several car parks. Each barrier reports "in" or "out" to [Kafka](../../messaging/kafka/). The signs on the road must show how many spaces are free, at every moment, and still be right after the computer behind them is replaced.

| In the story | What it shows |
| --- | --- |
| The sign on the road | a running total for each car park, made from single events |
| Asking for one number | reading the program's own state directly |
| When is it busy? | counting in time windows, by the time the car arrived |
| Season tickets | joining each event with a table of facts |
| The computer is replaced | the state is rebuilt from Kafka, and no car is counted twice |

The windows use the time written in each event, so the story gives the same result at any speed.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The totals live in a small store next to the program, and every change is also written to Kafka. That is why a new computer can take over. To handle more events, start the same program again: Kafka shares the partitions between the copies.

## Run

Docker must be running. The program starts its own throwaway servers, reachable only from this computer, and removes them when it ends.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # against real servers, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
