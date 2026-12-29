# ActiveMQ Artemis

**Artemis is a message broker that speaks Jakarta Messaging (JMS), the standard way for Java programs to send each other messages.**

## The story

A cinema sells tickets online. The ticket printer, the snack bar and the newsletter all need to hear about it, though not all of them are always switched on. The film also has to be announced ten minutes before it starts, not now.

| In the story | What it shows |
| --- | --- |
| A ticket for the printer | a queue: one message, one receiver |
| The printer jams | a session that is rolled back, so the message comes again |
| Only what matters to me | a selector: the snack bar hears only about orders with popcorn |
| The newsletter was asleep | a durable subscription keeps messages for a receiver that is away |
| Not now, later | a message with a delivery delay |
| VIPs first | message priority |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

JMS is a set of Java interfaces, so the same code runs with other brokers by changing the connection factory. Programs in other languages can reach Artemis through AMQP, MQTT or STOMP.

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
