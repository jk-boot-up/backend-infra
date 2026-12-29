# Consistency

**When the same data is kept in two places and the line between them breaks, you can have the right answer or an answer at once, but not both.**

## The story

One choir has singers from two villages, and each village has a notice board that says when the choir meets. A road connects them. In winter, the road is full of snow, and then somebody has to decide what a board may say.

| In the story | What it shows |
| --- | --- |
| One choir, two boards | every change goes to both |
| Better no answer | choosing consistency (CP) |
| Better an old answer | choosing availability (AP) |
| The snow melts | conflicts: the last one wins, or both are kept |
| Read what you wrote | a promise to a single reader |
| Ask more than half | quorums |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

This is the CAP theorem in a few sentences. The choice only matters while the line is broken, but it has to be made before that. And it is not one choice for a whole system: the number of free seats may need the first way, and the number of likes the second.

"The last one wins" is simple, and it silently throws something away. It also needs clocks that agree. Where data can be put together, as with the list of singers, nothing is lost.

[CockroachDB](../../databases/cockroachdb/), [etcd](../../coordination/etcd/) and [ZooKeeper](../../coordination/zookeeper/) rather say nothing than something wrong. [Cassandra](../../databases/cassandra/) and [DynamoDB](../../databases/dynamodb/) let you choose for each question. See also [replication](../replication/).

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
