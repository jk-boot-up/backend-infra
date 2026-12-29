# Apache Flink

**Flink watches events that never stop, remembers what it needs about each of them, and does not lose count when a machine breaks.**

## The story

A bank wants to stop card thieves while they are shopping, not a day later. Thieves often test a stolen card with a tiny payment and then try a big one right away. The bank has millions of cards, payments arrive late or in the wrong order, and computers fail.

| In the story | What it shows |
| --- | --- |
| A tiny payment, then a big one | memory for each card (keyed state) |
| Forgetting after a minute | a timer that clears the memory |
| Payments for each hour | windows that go by the time of the payment, not of its arrival |
| A payment that comes far too late | it is put aside instead of silently changing a finished hour |
| The computer breaks | a checkpoint: the work starts again and the total is still exact |

Flink runs here as a small cluster inside the program. In real use the same code is sent to a cluster of many machines.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

"By the time of the payment" needs a rule for how long to wait for stragglers. Waiting longer means more complete answers, but later ones. That trade-off is yours to choose.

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
