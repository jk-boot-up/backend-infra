# Resilience4j

**Resilience4j helps a program stay useful while another service is slow, broken or overloaded.**

## The story

A radio station phones the weather office before every bulletin. Sometimes nobody answers, sometimes the office takes for ever, and sometimes it is closed for the day. The show must go on, and the station learns how to behave, one bad morning after the other.

| In the story | What it shows |
| --- | --- |
| Nobody answers | what one small failure does without protection |
| Call again | retry, with a limit |
| Wait longer each time | exponential backoff, and a little chance (jitter) |
| Hang up in time | a time limit |
| Stop calling | a circuit breaker that is open |
| One careful call | half open, then closed again |
| Not all lines at once | a bulkhead: one slow partner cannot use up everything |
| Say something useful | a fallback |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Repeat only what is safe to repeat: see [idempotency](../../concepts/idempotency/). A retry on every level of a system multiplies: three tries on each of three levels are twenty-seven calls. Retry in one place.

These tools protect the caller. To protect the service that is being called, use [rate limiting](../../concepts/rate-limiting/). Resilience4j is a library inside your Java program; a service mesh or a gateway such as [Envoy](../../api-gateways/envoy/) can do similar things outside of it.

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
