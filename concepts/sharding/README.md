# Sharding

Splitting one large set of data over several servers, so that each server holds only a part of it.

Sharding is a technique, not a product. Many databases, caches and message brokers have their own form of it.

**Status: planned.** This page is the outline. Nothing is implemented yet.

## Planned contents

| Part | What it will cover |
|---|---|
| Why shard | when one server is too small, and what to try first |
| Choosing the shard key | even spread, hot spots, keeping related data together |
| Ways to divide | by range, by hash, by lookup table, consistent hashing |
| Finding the right server | in the client, through a proxy, or by redirection |
| Adding a server | moving data while the system keeps running |
| What gets harder | queries and transactions across shards, unique numbers |
| Sharding and replication | dividing the data compared with copying it |

## How each technology does it

| Technology | Its form of sharding | Where |
|---|---|---|
| Redis | Redis Cluster, 16384 hash slots | [caching/redis](../../caching/redis/) (covered in its story) |
| PostgreSQL | table partitioning on one server; the Citus extension across servers | [databases/postgres](../../databases/postgres/) (runs on one server, without shards) |
| MongoDB | built-in sharded clusters | [databases/mongodb](../../databases/mongodb/) (runs on one server, without shards) |
| Kafka | topic partitions | [messaging/kafka](../../messaging/kafka/) (partitions are part of its story) |
