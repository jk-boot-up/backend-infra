# Backpressure

**Backpressure lets a slow part of a system tell a fast one to slow down, so that nothing piles up in between until it breaks.**

## The story

In an apple orchard, the pickers fill five baskets a minute, and the juice press can only empty three. The baskets in between pile up. A bigger yard does not help. The press has to be able to say: not so fast.

| In the story | What it shows |
| --- | --- |
| Two speeds | a queue without a limit |
| A full pile means stop | a bounded queue that blocks |
| Not one basket less | slowing down costs no throughput |
| Or throw the oldest away | dropping, when the source cannot stop |
| The press says how many | asking for work: Reactive Streams |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A queue helps with short peaks. It never helps when one side is always faster: it only hides the problem, until the memory is full or everything in it is too old to be useful. So every queue should have a limit, and somebody should have thought about what happens when it is reached.

Slowing down only works when it reaches the beginning. If the pickers cannot stop, because they are visitors of a website, then say no early, as in [rate limiting](../rate-limiting/).

The last part uses `java.util.concurrent.Flow`, the interfaces that Reactor and RxJava also speak. In [Kafka](../../messaging/kafka/), readers fetch at their own speed, which is the same idea.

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
