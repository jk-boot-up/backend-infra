# RabbitMQ

**RabbitMQ is a post office for programs: it looks at the address on a message and puts it in the right boxes, where it waits until somebody has dealt with it.**

## The story

A city has one emergency number. Calls must reach the fire brigade, the police or the ambulance, sometimes all three. No call may be lost when a computer stops, and a call nobody can handle must land on a supervisor's desk instead of going round in circles.

| In the story | What it shows |
| --- | --- |
| The right box | a topic exchange: the address decides who gets the message |
| Everybody listen | a fanout exchange: one message, every box |
| Two crews, one queue | work is shared, and nobody gets a second job before finishing the first |
| The computer stops | an unfinished message goes back and another crew gets it |
| A call nobody can handle | after three tries the desk gives up, and it moves to a dead-letter queue |
| Is it safe? | the broker confirms that it has the message |
| The wrong address | a message that fits no box comes back to the sender |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

RabbitMQ removes a message once it has been dealt with. If you want to read old messages again, use a log such as [Kafka](../kafka/) or a RabbitMQ stream. Messages can arrive twice after a failure, so handling one twice must do no harm. Always limit the number of tries: a message that is handed back without end keeps every worker busy.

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
