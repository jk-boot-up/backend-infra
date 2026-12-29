# Replication

**Replication keeps full copies of the same data on several servers, so that losing one server loses nothing.**

## The story

Three mountain huts keep a weather book for hikers. When there is only one book and its hut is snowed in, nobody can read it. So each hut gets a copy. Now the huts have to agree: who may write, when is a line safe, and who is in charge when the leader disappears?

| In the story | What it shows |
| --- | --- |
| One book, one hut | why one copy is not enough |
| Three books | one leader writes, followers copy, everybody can read |
| A copy that is late | replication lag: a follower may show old data |
| Lost with the leader | asynchronous copying: the newest line can be lost |
| Wait for a second book | a majority must have the line before it counts |
| Not enough huts | without a majority, refuse to write instead of being wrong |
| Two leaders | split brain, and how a leader number (a term) stops the old leader |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

This is the idea in its simplest form. Real systems elect a leader with a careful protocol such as Raft, which also compares who wrote last, and not only how long the books are. [etcd](../../coordination/etcd/) and [ZooKeeper](../../coordination/zookeeper/) do that for you.

Copies are no backup: a line deleted by mistake is deleted in every copy. And copies do not make room for more data, because each server holds everything. For that, see [sharding](../sharding/).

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
