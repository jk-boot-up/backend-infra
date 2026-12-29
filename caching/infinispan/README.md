# Infinispan

**Infinispan spreads a cache over several Java programs, and lets you choose for each cache whether every program holds everything or only a share.**

## The story

A small hotel chain has three front desks. Room prices are few and every desk needs them all the time. Guest cards are many, so no desk should have to hold all of them. Bookings need care, because half a booking is worse than none.

| In the story | What it shows |
| --- | --- |
| Prices at every desk | a replicated cache: every member has every entry |
| Guest cards shared out | a distributed cache: two members hold each entry |
| The last room | `putIfAbsent`: only the first desk gets it |
| All or nothing | a transaction over two entries that is undone when something fails |
| A door key that stops working | an entry with its own time limit |
| A desk closes | the copies move, and no guest card is lost |

The three desks are three real Infinispan members inside one program, connected through 127.0.0.1.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Replicated caches make reads fast everywhere, but every write goes to every member. Distributed caches grow with the number of members. That choice matters more than any other setting.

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
