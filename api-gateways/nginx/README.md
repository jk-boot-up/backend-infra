# Nginx

**Nginx stands at the front door of a website. It hands out simple pages itself and passes the rest to the programs behind it.**

## The story

A village bakery's website becomes famous overnight. One computer is no longer enough, so there are two. Visitors must not notice, not even when one of them stops working. And somebody has written a robot that votes for the best bread, again and again.

| In the story | What it shows |
| --- | --- |
| The front page | serving a file without any program behind it |
| Two computers, one address | sharing requests in turn (load balancing) |
| One computer stops | the visitor's request is quietly sent to the other one |
| The same menu, a thousand times | keeping a finished answer for a while (caching) |
| The robot that votes | a limit on how often one visitor may ask |
| Who is really asking? | passing the visitor's address on to the program behind |

The two computers are small web servers inside the program; only Nginx runs in Docker. The whole configuration is in [`bakery.conf`](src/main/resources/bakery.conf).

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Sending a failed request again is only safe when doing something twice does no harm. Nginx does not repeat orders (POST) by itself, and that is good.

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
