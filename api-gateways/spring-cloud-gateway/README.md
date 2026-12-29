# Spring Cloud Gateway

**Spring Cloud Gateway is a front door you write in Java, so its rules can be as clever as your own code.**

## The story

A music school has an app. Behind it are three programs: lessons, teachers and payments. The app should know only one address. The payments program breaks from time to time, and the app must stay friendly when it does.

| In the story | What it shows |
| --- | --- |
| One address for everything | routes that choose a program by the path |
| Old addresses still work | rewriting a path |
| Everyone gets a number | a filter of our own that marks each request |
| A hiccup | trying again, but only for reading |
| Payments are down | a circuit breaker with a friendly answer |
| Leaving it alone | while the breaker is open, the broken program is not bothered |

Everything runs inside the program: the gateway is a Spring Boot application, and the three programs are small web servers.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A gateway like this fits teams that already use Spring and need rules in code. For plain routing and speed, a ready-made proxy such as [Nginx](../nginx/) or [Envoy](../envoy/) is less work. Never do slow work in a filter: it holds up every request.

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
