# Dead letter queues

**A dead letter queue is a table on the side for messages that cannot be handled, so that one bad message does not stop all the others and does not get lost either.**

## The story

Children send their broken toys to a toy hospital. Most repairs are easy. Sometimes the glue is empty, and one has to wait a little. And one parcel, with a robot in it, has no address at all.

| In the story | What it shows |
| --- | --- |
| One parcel stops everything | a poison message |
| Come back later | trying again with growing pauses |
| A table on the side | the dead letter queue, with a reason on every item |
| Some things never get better | telling short troubles from lasting ones |
| Solved, and back in the line | sending again |
| Nobody looks at the table | why it needs an alarm |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

When a message waits for its next try, others overtake it. If the order matters, for example for all changes of one account, then the following messages of that account have to wait with it.

A message may be handled twice: once before the failure, and once after it was sent again. So handling has to be [idempotent](../idempotency/).

Add a little chance to the pauses in real life, so that a thousand programs do not all come back in the same second. [RabbitMQ](../../messaging/rabbitmq/), [Amazon SQS](../../messaging/sqs-sns/), [Pulsar](../../messaging/pulsar/) and [ActiveMQ Artemis](../../messaging/activemq-artemis/) have such a table built in. With [Kafka](../../messaging/kafka/), you write to a second topic yourself.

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
