# Toxiproxy

**Toxiproxy stands between two programs and makes the network bad on purpose: slow, silent, or cut in the middle.**

## The story

A station in the ice reports the temperature to an institute at home, over a line that is rarely good. At the desk where the program was written, the line was always perfect. So before the ship leaves, somebody makes the line bad on purpose.

| In the story | What it shows |
| --- | --- |
| A perfect line | what every developer sees |
| A slow line | latency |
| Nobody hangs up | no answer and no error, and why you need a timeout |
| The line is cut | keeping reports, and sending them later |
| Heard, but no thank you | the request arrived, the answer did not |
| Look at the number | idempotent reports |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Your program connects to Toxiproxy, and Toxiproxy connects to the real server. A test tells it over a small web address what should go wrong, and for how long. It works for everything that uses TCP: databases, caches, brokers.

The most important part is "Heard, but no thank you". When an answer is missing, a program can never know whether the work was done. So either the work can safely be repeated, or somebody has to ask. See [Idempotency](../../concepts/idempotency/).

Use it in tests, and only on your own systems. [WireMock](../wiremock/) is the better tool when the answers themselves should be wrong. [Resilience4j](../../resilience/resilience4j/) has the usual remedies.

## Run

Docker must be running. Toxiproxy gets 48 MB at most, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
