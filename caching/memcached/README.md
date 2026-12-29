# Memcached

**Memcached does one thing: it keeps values in memory under a name, shares them over the network, and forgets them when it must.**

## The story

A recipe website has one page that everyone wants: the pancake recipe. Building the page takes many database queries. The site keeps finished pages in Memcached, first on one server and then on three.

| In the story | What it shows |
| --- | --- |
| The pancake page | get, miss, set, hit |
| Many pages in one question | fetching several values in one round trip |
| Counting readers | an increment that never loses a count, even with many threads |
| Two editors, one recipe | compare-and-swap: a change is refused if someone else was faster |
| Yesterday's special | a value with a time limit |
| Three servers | the client spreads the names over the servers |
| One server stops | its pages are lost, the others stay, and the site only has to rebuild |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Memcached never writes to disk, has no copies and no data types beyond simple values. That is its strength: there is very little to go wrong. If you need more, look at [Redis](../redis/) or [Valkey](../valkey/).

## Run

Docker must be running. The program starts its own throwaway servers, reachable only from this computer, and removes them when it ends.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # against real servers, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
