# WireMock

**WireMock plays another service in your tests: it gives the answers you have prepared, including the bad ones, and remembers what it was asked.**

## The story

A sailing school may only go out at high water, so its program asks the harbour office for the time. But the real office is closed at night, does not like practice calls, and never breaks when you want to see what happens. So somebody else plays the office.

| In the story | What it shows |
| --- | --- |
| Somebody plays the office | a stub: a prepared answer to a question |
| What did we ask | verifying requests |
| A question nobody practised | unmatched requests |
| A bad day on purpose | errors, delays, broken connections, nonsense |
| First no, then yes | scenarios with a state |
| The stand-in does not know the news | the limit of every stand-in |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

WireMock runs inside the program here. In a test, the JUnit extension starts and stops it for you, as in [`TideOfficeTest`](src/test/java/com/jk/explore/infra/wiremock/TideOfficeTest.java). It can also run as a server of its own for a whole team.

Use it for services that belong to others. For a database or a message broker, better start the real one in a container, as many projects in this repository do.

A stand-in only knows what you told it. [Pact](../pact/) closes that gap: there, the other side checks the same prepared answers. For a bad network rather than a bad answer, see [Toxiproxy](../toxiproxy/). What a program should do on such a bad day is the story of [Resilience4j](../../resilience/resilience4j/).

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
