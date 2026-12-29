# Ehcache

**Ehcache is a cache inside a Java program that can spill over from fast memory to a file on disk, and find the file again after a restart.**

## The story

A travel money desk at a train station needs exchange rates. Head office sends them slowly, so the desk keeps them. The desk drawer is small, so there is also a cabinet, and the cabinet is still full the next morning.

| In the story | What it shows |
| --- | --- |
| The first customer | cache-aside: look in the cache, then ask head office |
| A rate runs out | a time limit on every entry, shown with a clock the program controls |
| Head office sends a new rate | write-through: the cache updates head office and itself in one step |
| The drawer is small | an entry limit in memory, and listeners that tell what was dropped |
| Closing time | a disk tier that survives a restart, next to a memory-only cache that does not |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The disk tier is a cache, not a database. After a crash (instead of a normal close) Ehcache may throw the file away and start empty, so the real data must live somewhere else. Values on disk must be serializable.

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
