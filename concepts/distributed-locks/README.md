# Distributed locks

**A distributed lock lets only one of several programs do something at a time, even though each of them runs on its own computer and may stop at any moment.**

## The story

On a mountain, there is one telescope, and there are several astronomers who all want to use it in the same clear night. They hang a key on a hook. Then somebody loses the key in the snow, and somebody else falls asleep with it.

| In the story | What it shows |
| --- | --- |
| Nobody asks | what goes wrong without a lock |
| One key on the hook | taking and giving back |
| The key is in the snow | a lease: the lock ends by itself |
| Ada falls asleep | why a lease alone is not safe |
| A number on every key | fencing tokens |
| Not your key | only the owner may release a lock |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A pause can hit any program: a slow network, a garbage collection, a laptop lid that is closed. So a program can never be sure that it still holds the lock. The only one who can be sure is the thing that is protected, and that is why it has to check the number.

Ask first whether you need a lock at all. If two programs doing the same work is only wasteful, a simple lock in [Redis](../../caching/redis/) is fine. If it would be wrong, use numbers, or let the database decide with a [transaction](../transactions/). [ZooKeeper](../../coordination/zookeeper/) and [etcd](../../coordination/etcd/) give out such growing numbers.

The clock in this project is only a number that is passed in, so every run is the same.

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
