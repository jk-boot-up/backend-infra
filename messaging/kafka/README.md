# Kafka

**Kafka is a shared diary: programs write events at the end, other programs read them in order, and nothing is torn out after reading.**

## The story

A food delivery app writes down everything that happens to an order: placed, cooked, picked up, delivered. The kitchen screen, the customer's phone and the accountant all read the same events, each at their own speed. Then a program crashes, and a new team wants to read everything from the first day.

| In the story | What it shows |
| --- | --- |
| Writing it down | a topic with three partitions, and events with a key |
| The order of things | events of one order stay in order, because they share a partition |
| Everyone reads everything | two consumer groups each get every event |
| Sharing the work | two members of one group split the partitions |
| The crash | the program stops before saving its place, so some events come again |
| Doing it once anyway | remembering what was handled makes a repeat harmless |
| All or nothing | a transaction: a careful reader never sees events that were taken back |
| The new team | reading from the very beginning, long after the fact |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Order is only promised inside one partition, so choose the key with care: here it is the order number. A group can have no more working members than the topic has partitions. Events are kept for a set time or size, not forever, unless you say so.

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
