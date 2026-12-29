# Rate limiting

**Rate limiting decides how often somebody may do something, so that a rush cannot break the thing everybody wants.**

## The story

A water slide is safe for ten people a minute. On a hot afternoon, a whole school class arrives at once. The guard at the stairs needs a rule. Each rule in this story has a weakness, and the next one repairs it.

| In the story | What it shows |
| --- | --- |
| Nobody at the stairs | what happens without a limit |
| Count to ten every minute | fixed window, and the double burst at the edge |
| Look back one minute | sliding window: exact, but it has to remember every time |
| A basket of swim rings | token bucket: short bursts are fine, the average is limited |
| Wait on the stairs | leaky bucket: a steady pace and a short queue |
| One wild visitor | a limit for each caller |
| Tell them when to come back | an honest "no" saves useless questions |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

For most APIs the token bucket is a good first choice: it needs two numbers for each caller, and it forgives a short burst. A web API says "no" with status 429 and the header `Retry-After`.

With several servers, each guard would count for itself. Then the count has to live in one shared place, often [Redis](../../caching/redis/). Gateways such as [nginx](../../api-gateways/nginx/) and [Kong](../../api-gateways/kong/) have rate limiting built in. It protects against a rush, but it does not replace a login or protection against a large attack.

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
