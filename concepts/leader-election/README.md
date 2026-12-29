# Leader election

**Leader election lets a group of equal computers agree on one that decides, and choose a new one when it is gone, without ever having two that count.**

## The story

Five climbers of a mountain rescue team are on their way. One of them has to lead. But batteries run empty, a storm swallows voices, and a bridge breaks. The team needs a rule that works even then: whoever has the votes of more than half of the whole team may lead.

| In the story | What it shows |
| --- | --- |
| No guide yet | one vote each, and more than half needed |
| The guide is silent | a timeout, and a new round |
| Two hands at once | a split vote, and waiting by chance |
| The bridge breaks | a network split: the small side cannot elect |
| The old guide comes back | the higher round wins |
| Why five and not four | an even number does not help |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

This is the heart of a method called Raft, which [etcd](../../coordination/etcd/), [Consul](../../coordination/consul/) and [CockroachDB](../../databases/cockroachdb/) use. The real one does more: climbers only vote for somebody whose notes are at least as complete as their own, so that no decision gets lost.

For a short time, an old guide can still believe that it leads. That is why every order carries the number of its round, and everybody refuses an older one. It is the same idea as the numbered keys in [distributed locks](../distributed-locks/).

Do not write this yourself for real work. Use a tool that has done it for years, such as [ZooKeeper](../../coordination/zookeeper/) or etcd.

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
