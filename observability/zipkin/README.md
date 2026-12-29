# Zipkin

**Zipkin follows a request from program to program. Each program puts a stamp on it, and Zipkin puts the stamps together.**

## The story

A parcel goes over the counter, through the sorting hall, onto a van. Every place puts a stamp with the same parcel number on it. Later anybody can see where the parcel was, and which place talks to which.

| In the story | What it shows |
| --- | --- |
| The same number everywhere | passing the trace number along in the request |
| The parcel's journey | the steps, put together again |
| One in ten | recording only a share of all requests, decided at the start |
| The van breaks down | finding the journeys that went wrong |
| Who works with whom? | a map of all programs, drawn from the stamps |

The three places are real web servers inside the program and really call each other. They use Brave, Zipkin's own Java library.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Everybody must pass the number on. One program that forgets it cuts the journey in two. Zipkin is small and simple; for new projects many teams record with [OpenTelemetry](../opentelemetry/), which can send to Zipkin too.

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
