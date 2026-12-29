# Consistent hashing

**Consistent hashing gives every key a home on one of several servers, and moves only a few keys when a server comes or goes.**

## The story

Four food trucks stand at a lake. Every guest always goes to the same truck, because it already knows their order. Counting guests off by the number of trucks works well, until one truck leaves and nearly everybody has to change. A path round the lake solves it.

| In the story | What it shows |
| --- | --- |
| Counting off | key modulo number of servers: one server leaves, and three of four keys move |
| A path round the lake | the hash ring: walk on to the next server |
| Unequal shares | one place for each server is unfair |
| Many flags | virtual nodes make the shares nearly equal |
| A truck leaves | only the keys of that server move |
| A new truck | it takes a few keys from everybody |
| A bigger truck | weights: more flags, more keys |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

You meet this idea in Cassandra and DynamoDB, in clients of [Memcached](../../caching/memcached/), and in load balancers. Redis Cluster uses a fixed number of slots instead, which [sharding](../sharding/) explains.

It spreads keys, not work: one very popular key still lands on one server. And when a server leaves, its keys are missing until somebody loads them again, unless there are copies ([replication](../replication/)).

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
