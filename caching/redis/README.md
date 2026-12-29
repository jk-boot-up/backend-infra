# Redis

```
src/main/java/com/jk/explore/infra/redis/
├── Basket.java       One shopper's basket (a hash) and recently viewed products (a list)
├── FlashSale.java    Takes items out of stock, without ever selling more than there are
├── GuardedPage.java  A product page where only one shopper's request may refill a missing price
├── OrderLine.java    A line of orders waiting to be packed (a stream), shared by a team of packers
├── Popularity.java   Counts different visitors (a set) and ranks best sellers (a sorted set)
├── ProductPage.java  Shows a price: looks in Redis first, and goes to the database only when it must
├── RedisServer.java  A real Redis in a throwaway Docker container, on a free local port, removed on close
├── ShopCluster.java  Three Redis servers sharing one shop's data, in one container, joined as a cluster
├── ShopDay.java      One day at a small online shop, played against real Redis servers: every moment prints what happened
├── Slots.java        Works out, by hand, which of a cluster's 16384 slots a key belongs to
└── Warehouse.java    Stands in for the shop's slow database, and counts every trip made to it
```

**Redis keeps small, named pieces of data in fast memory and changes them one step at a time, so a busy shop can answer quickly, never sell the last item twice, survive a power cut, and grow over many servers.**

**Redis** is a program that keeps small pieces of data in a computer's fast memory, each under a name, and shares them with every part of an application.
Asking it for a value by name usually takes well under a millisecond.

This project follows one busy sale day at a small online shop, from the first slow page to a shop that needs several servers. Each solution leads to the next
problem, so the ideas arrive in the order a real shop would need them. The program plays the whole day against real Redis servers in Docker.

## The idea in everyday terms

Think of a shop with a stock book in the back room and a notepad by the till. The stock book is the database: complete and safe, but a walk away. The notepad is Redis:
small, close and very fast. Prices people ask about all day are copied onto the notepad. The rest of the story is about using that notepad well: keeping it correct, sharing it between
many hands, not losing it, and having more than one.

## The scenario

Maya runs a small online shop that sells kettles, mugs and lamps. Today is the big sale. Ana and Ben are shopping, and in the back room Sam and Rita pack the orders.
By the evening the shop has met almost every problem that Redis is used to solve.

## Run

Docker must be running. The program starts its own Redis containers on free local ports and removes them when it ends. It never touches other Redis servers.

```bash
./gradlew run
```

The program plays the shop's whole day against real Redis servers. Every line it prints is checked by the tests:

| In the story | What it shows |
| --- | --- |
| A Note by the Till | Redis stores a value under a name: SET writes it, GET reads it, DEL removes it, and a missing name gives nil. |
| Look at the Notes First | Five visits cost five database trips without Redis, and one with it: the first visit misses, the other four hit. |
| The Price Changes | A changed price leaves an old copy behind; deleting the copy fixes it, and a time limit removes any copy that is forgotten. |
| Ana Goes Shopping | A hash holds Ana's basket so one quantity can change alone; a list keeps her three most recently viewed products. |
| The Front Page | A set counts 3 different visitors out of 5 visits; a sorted set keeps the best sellers in order as sales arrive. |
| The Last Lamp | Look-then-write sells one lamp to two people; DECR looks and takes in one step, so the second shopper is told it is sold out. |
| The Sale Opens | With check-then-take, 100 shoppers buy 100 of 10 kettles; with one script, exactly 10 are sold and 90 refused. |
| Fewer Trips | Asking for 100 prices one by one sends 100 messages; a pipeline sends 1. |
| Telling the Packers | Publish and subscribe loses a message when nobody listens; a stream keeps orders until a packer says they are finished. |
| Everyone Asks at Once | When a popular copy expires, 50 shoppers cause 50 database trips; with a lock, one shopper fetches it and the trip count is 1. |
| The Notepad Is Full | With noeviction a full Redis refuses new data; with allkeys-lru it drops what has not been used for longest and keeps the popular photo. |
| The Power Goes Out | Kept in memory only, Ana's basket is gone after a crash; with the append-only file it comes back. |
| A Second Server | A replica follows the main server and answers reads; when the main server dies, the replica is promoted and the shop stays open. |
| The Shop Outgrows One Server | A cluster shares 16384 slots between three servers; a key's checksum decides its slot, and a wrong server answers MOVED. |

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # against real Redis servers, needs Docker
```

13 test methods in `ShopDayRunsTest`, `ShopOnRedisTest`, `SlotsTest`, `WarehouseTest`. The quick tests check the cluster's slot sum against the published check value and the client library. The integration tests run every piece of the shop against real Redis servers, and compare the whole day with `docs/expected-output.txt`. Ports, ids and times are never printed, so every run gives the same text.

## What the simulation got right, and what it left out

The database is a small Java class that counts how often it is asked, because the number of trips is the point. Everything else is real: the servers, the crash (the process is killed), the replica and the cluster.
The three cluster servers share one container and listen only inside it. The port they use to talk to each other has no password there, which is acceptable only because nothing outside the container can reach it.
A real cluster should use `tls-cluster yes`, or a firewall that lets only its own servers in.

## Technologies and versions

Every version below is pinned in the project and was the latest stable release when the project was built.

| Technology | Version | Used for |
| --- | --- | --- |
| Java | 25 | the language and runtime; a Gradle toolchain finds or downloads the JDK |
| Gradle | 9.9.4 (wrapper) | build and run; nothing to install, the wrapper downloads it |
| redis.clients:jedis | 8.1.0 | Jedis: the Java client that talks to Redis |
| org.slf4j:slf4j-nop | 2.0.20 | silences the client's log messages |
| org.junit.jupiter:junit-jupiter | 6.1.3, set by junit-bom | JUnit: the tests (tests only) |
| org.junit.platform:junit-platform-launcher | 6.1.3, set by junit-bom | JUnit platform launcher, which Gradle needs to run the tests (tests only) |
| Redis (`redis:8.12.2-alpine`) | 8.12.2 | the server, in Docker |
| Docker | any recent version | starts and removes the Redis servers |
| videokit | repository tool (`tools/videokit`) | the narrated video and animation: Piper `en_US-amy-medium`, speed 0.8, longer pauses (the amy-slow voice) |

## Learning Material

| Document | What it is for |
| --- | --- |
| [Problem statement](docs/problem-statement.md) | the situation and what the project must show |
| [Prerequisites](docs/prerequisites.md) | what you need to know first |
| [Redis, explained](docs/redis-explained.md) | the whole story in prose |
| [Session guide](docs/session.md) | a one-hour lesson with exercises |
| [Animated walkthrough](docs/animation.html) | the story step by step, narrated |
| [Spec](docs/spec.md) | what this project must be true of |
| [Expected output](docs/expected-output.txt) | the golden demo output every test and every port checks against |

### The idea in one picture

The page looks in Redis first and goes to the database only when it must. Packers take orders from a stream.

![The shop with Redis](docs/images/architecture-diagram.png)

### Where each piece sits

Each class covers one part of the shop. RedisServer starts the real servers they talk to.

![The classes and what they do](docs/images/class-diagram.png)

### How the data moves

A hit ends at Redis. A miss goes on to the database and leaves a copy behind.

![How a price reaches the page](docs/images/data-flow-diagram.png)

### Who calls whom, in order



![An order that a packer never finished](docs/images/sequence-diagram.png)

### Video

`video/redis-explained.mp4` (with `.m4a` audio and `.srt` subtitles) is built by `video/build_video.sh`. The rendered video is not committed; the sound files of the animation, in `docs/audio/`, are.

## What it costs

- **A copy can be wrong.** Delete it when the original changes, and give it a time limit in case that fails.
- **Memory is limited and costs more than disk.** Decide what is thrown out when it is full, before it is full.
- **Fast is not the same as safe.** With the usual once-a-second diary, a crash can lose about the last second of changes.
- **A copy on a second server is slightly behind.** If the main server dies, the last few changes may never have reached it.
- **A pipeline is not all-or-nothing.** It only saves travelling. Use a script or a transaction when steps belong together.
- **A lock with a time limit can run out while its owner is still working.** It is good for saving work. For money, let the database have the last word.

## When this is too much

A small site whose database answers quickly does not need Redis: it is one more thing to run, watch and secure. If only one server needs the copy, a cache inside the application, such as Caffeine or
Ehcache, is simpler and faster still. Do not make Redis the only home of data you cannot afford to lose unless persistence, copies and backups have been planned and tested.

## Where you have already met this

- Shopping sites that remember a basket between visits.
- Game leaderboards and "most popular" lists.
- Websites that say "too many attempts, try again in a minute".
- Staying signed in while moving between a site's many servers.

## Where this sits

This is the first project in [caching](..), inside [backend-infra](../..).
