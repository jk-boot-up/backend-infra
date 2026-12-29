# Jaeger

**Jaeger shows the way of one request through many programs, with a clock on every step, so you can see where the time went.**

## The story

Someone orders flowers. The order goes to the shop, the shop asks the stock room, the payment desk and the delivery planner. Some orders take far too long, and every team says: "It isn't us."

| In the story | What it shows |
| --- | --- |
| One order, one picture | a trace made of steps inside steps |
| Where did the time go? | the slow step stands out |
| Only the slow ones | finding traces by how long they took |
| Something went wrong | finding traces with an error, and reading why |
| Who talks to whom? | the list of programs, learned from the traces |

The program records the steps with OpenTelemetry, the common way to do it, and sends them to Jaeger. The steps have made-up times, so the story is the same every day. While it runs in your own project, Jaeger also has a web page that draws the pictures.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Keeping every trace of a busy website is expensive. Most teams keep a small share of the normal ones and all of the slow or broken ones. A trace may contain names or addresses, so decide what is recorded.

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
