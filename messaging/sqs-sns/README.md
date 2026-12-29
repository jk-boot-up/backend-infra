# Amazon SQS and SNS

**SQS is a waiting line for messages, SNS is a loudspeaker. Amazon runs both, so there is no server to look after.**

## The story

A bakery takes orders on its website. The oven takes them from a line, one after another. When a cake is ready, the shop, the driver and the customer should all hear about it, but the driver only cares about deliveries.

| In the story | What it shows |
| --- | --- |
| An order waits in line | sending, receiving, and deleting when the work is done |
| The baker faints | an order that was taken but not finished comes back by itself |
| A cake that never works | after two tries it moves to a dead-letter queue |
| Click, click, click | a FIFO queue drops the same order sent twice |
| "The cake is ready!" | SNS sends one message to several queues |
| Only deliveries, please | a filter decides which queue gets what |

It runs against [Moto](https://github.com/getmoto/moto), a free stand-in for Amazon's services on your own computer. No Amazon account is needed, nothing leaves this computer, and nothing costs money.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A normal queue may now and then deliver a message twice or out of order, so handling one twice must do no harm. The time a message stays hidden has to be longer than the work takes. A stand-in is good for learning and tests, but check limits and permissions against the real service.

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
