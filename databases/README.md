# Databases

Storing and querying durable data.

- [PostgreSQL](postgres/): PostgreSQL stores data in tables, keeps promises about it, and never leaves a change half done.
- [MySQL](mysql/): MySQL is one of the most widely used databases for websites: tables, transactions and fast lookups, with little to set up.
- [MariaDB](mariadb/): MariaDB grew out of MySQL and adds ideas of its own. One of the best: a table that remembers what every row looked like in the past.
- [CockroachDB](cockroachdb/): CockroachDB looks like one ordinary SQL database, but it is several servers that keep copies of everything and agree on every change.
- [ClickHouse](clickhouse/): ClickHouse answers questions about millions of rows quickly, because it stores each column separately and reads only the columns a question needs.
- [MongoDB](mongodb/): MongoDB stores documents: each one can have its own shape, and things that belong together are kept together.
- [Cassandra](cassandra/): Cassandra spreads very large tables over many equal servers. It is quick and hard to stop, as long as you plan each table around one question.
- [DynamoDB](dynamodb/): DynamoDB is Amazon's key-value database: you give it a key, it gives you an item, and it does that equally fast for ten items or ten billion.
- [Neo4j](neo4j/): Neo4j stores things and the connections between them, so a question such as "how do I get from here to there?" is one short sentence.
- [TimescaleDB](timescaledb/): TimescaleDB is PostgreSQL with special tables for measurements that never stop coming.
- [InfluxDB](influxdb/): InfluxDB is built for one kind of data: a value, a time, and a few labels that say where it came from.
