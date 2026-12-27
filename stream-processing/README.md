# Stream processing

Working on events while they happen.

- [Kafka Streams](kafka-streams/): Kafka Streams is a Java library that turns a flow of events into answers that are always up to date. There is no extra server: it runs inside your own program.
- [Apache Flink](flink/): Flink watches events that never stop, remembers what it needs about each of them, and does not lose count when a machine breaks.
- [Spark Structured Streaming](spark-structured-streaming/): Spark treats a stream as a table that keeps growing. You write an ordinary question about a table, and Spark keeps the answer up to date in small batches.
- [Debezium](debezium/): Debezium reads a database's own diary and tells other programs about every change, without touching the program that made it.
