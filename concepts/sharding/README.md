# Sharding

**Sharding divides one large set of data over several servers, so that each server holds only a part of it.**

## The story

A town has outgrown its post office. There is no room for more families, so the town opens several offices, and needs a rule: which family belongs to which office? The first rule is easy to understand and unfair. The next one is fair, until somebody wants to open one more office.

| In the story | What it shows |
| --- | --- |
| One office is too small | why data gets divided at all |
| Divided by the alphabet | sharding by range: simple, and uneven when the data is uneven |
| Divided by a mixed-up number | sharding by hash: even |
| Where is my parcel | a question with the shard key goes to one server |
| A question about everybody | a question without it goes to every server, and the answers are added up |
| The famous family | a hot key: one key that is too popular for one server |
| A fifth office opens | why most systems use a fixed number of slots, and move slots instead of keys |
| Two parcels, one number | unique numbers without a common counter |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## How each technology does it

| Technology | Its form of sharding | Where |
| --- | --- | --- |
| Redis | Redis Cluster, 16384 hash slots | [caching/redis](../../caching/redis/) (covered in its story) |
| PostgreSQL | table partitioning on one server; the Citus extension across servers | [databases/postgres](../../databases/postgres/) (runs on one server, without shards) |
| MongoDB | built-in sharded clusters | [databases/mongodb](../../databases/mongodb/) (runs on one server, without shards) |
| Kafka | topic partitions | [messaging/kafka](../../messaging/kafka/) (partitions are part of its story) |

## Good to know

Sharding is a technique, not a product, and it makes everything else harder: questions across servers, changes on two servers at once, backups, moving data. First try what is simpler: a better index, a bigger machine, a cache, or copies for reading ([replication](../replication/)).

Sharding divides the data, replication copies it. Large systems do both: every part has its own copies. A close relative that also moves few keys is [consistent hashing](../consistent-hashing/).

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
