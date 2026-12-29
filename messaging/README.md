# Messaging

Passing messages and events between services.

- [Kafka](kafka/): Kafka is a shared diary: programs write events at the end, other programs read them in order, and nothing is torn out after reading.
- [Apache Pulsar](pulsar/): Pulsar keeps messages like a log and hands them out like a queue: each group of readers chooses how it wants to share them.
- [RabbitMQ](rabbitmq/): RabbitMQ is a post office for programs: it looks at the address on a message and puts it in the right boxes, where it waits until somebody has dealt with it.
- [ActiveMQ Artemis](activemq-artemis/): Artemis is a message broker that speaks Jakarta Messaging (JMS), the standard way for Java programs to send each other messages.
- [NATS](nats/): NATS is a very small, very fast messenger. Programs talk about subjects, and anyone who is interested listens.
- [Amazon SQS/SNS](sqs-sns/): SQS is a waiting line for messages, SNS is a loudspeaker. Amazon runs both, so there is no server to look after.
- [Avro and schemas](avro/): Avro packs messages tightly with the help of a form that both sides know, and keeps old and new programs able to read each other while the form changes.
- [MQTT and Mosquitto](mosquitto/): MQTT is a very light way to send messages between many small devices, and Mosquitto is a small broker that speaks it.
