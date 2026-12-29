# Caching patterns

**Caching patterns are the few well-known ways to keep a fast copy next to slow data, and to keep the two in agreement.**

## The story

A toy shop has its price list in a storeroom at the end of a long corridor. The till keeps price tags on a small shelf, so that nobody has to walk for every customer. The shelf is quick, but every shortcut has its own way of going wrong.

| In the story | What it shows |
| --- | --- |
| Look at the shelf first | cache-aside: read the cache, then the database |
| The price changes | stale data, and removing the old entry |
| Change both together | write-through: safe, one walk for each change |
| Write now, walk later | write-behind: fast, and the newest change can be lost |
| A hundred people, no tag | a cache stampede, and letting only one caller load the value |
| A toy that does not exist | remembering "there is no such thing" |
| All tags too old at once | spreading expiry times |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

When in doubt, use cache-aside, remove the entry when the data changes, and give every entry an expiry time anyway. The expiry time is the safety net for the change somebody forgot.

Do not cache what must be right at every moment, such as the balance while money is being moved. The tools for this are [Caffeine](../../caching/caffeine/) and [Ehcache](../../caching/ehcache/) inside a program, and [Redis](../../caching/redis/) between several programs.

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
