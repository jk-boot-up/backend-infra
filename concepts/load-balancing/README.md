# Load balancing

**Load balancing decides which of several equal servers answers the next request, so that nobody waits while a server has nothing to do.**

## The story

A passport office has several counters, and a doorman at the entrance who tells everybody where to go. At first he simply counts along. Then one visitor needs much longer than the others, a clerk goes home, and one day there are many doors.

| In the story | What it shows |
| --- | --- |
| One after the other | round robin |
| Some visitors take longer | least connections |
| A faster clerk | weights |
| A clerk goes home | health checks |
| Back to the same clerk | sticky sessions, and what they cost |
| Many doors, one old board | why many balancers should pick the better of two |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Taking turns is fine when all requests are about equally heavy. When they are not, the number of open requests is a better sign. Neither knows how long a request will really take.

Try not to need the same server twice. When the papers of a visitor (the session) lie in a shared place such as [Redis](../../caching/redis/), any server will do, and losing one is no drama.

The minutes in this project are counted, not measured, so the result is always the same. See the real thing in [HAProxy](../../api-gateways/haproxy/), [Nginx](../../api-gateways/nginx/) and [Envoy](../../api-gateways/envoy/). To keep the same key on the same server while servers come and go, see [consistent hashing](../consistent-hashing/).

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
