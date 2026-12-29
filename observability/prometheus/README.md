# Prometheus

**Prometheus asks your programs for their numbers every few seconds, remembers them, and raises an alarm when something looks wrong.**

## The story

A laundry shop has many washing machines and one owner, who cannot stand next to all of them. A small meter counts every wash. Prometheus reads the meter again and again, so the owner can ask questions about it and is woken up only when it matters.

| In the story | What it shows |
| --- | --- |
| The meter | counters, gauges and histograms, in plain text |
| Questions about washing | asking with labels, sums and groups |
| How long does a wash take? | reading a percentile from a histogram |
| The alarm | a rule that must be true for a while before it rings |
| Silence is a sign too | a program that stops answering is noticed |

The shop's program runs here and publishes its numbers; only Prometheus runs in Docker. Its rules are in [`rules.yaml`](src/main/resources/rules.yaml).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Labels should have few different values. A label with every customer's name creates a new series for each of them and fills the memory. An alarm should tell about something people feel, such as "washes fail", not about every small number.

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
