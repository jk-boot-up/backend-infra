# OpenTelemetry

**OpenTelemetry is one common language for everything a program can report about itself. You write it once, and choose later who listens.**

## The story

A small clinic has a program for appointments. The people who run it want to see how it is doing. The law says that no patient's name may leave the building. And next year they may want to use a different screen, without touching the program again.

| In the story | What it shows |
| --- | --- |
| One program, three kinds of news | traces, metrics and logs in one language |
| They belong together | a log line knows which visit it is about |
| No names leave the building | the Collector removes private fields on the way |
| Nobody cares about the heartbeat | boring messages are dropped early |
| Two listeners | the same news goes to two places, and the program does not know |

The clinic's program and the two listeners run here; only the Collector runs in Docker. Its rules are in [`collector.yaml`](src/main/resources/collector.yaml). Real listeners would be [Jaeger](../jaeger/), [Prometheus](../prometheus/) or [Loki](../loki/).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Best of all is not to record private data in the first place; the Collector is the second lock on the door. If the Collector is away, the program keeps working and only the news is lost.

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
