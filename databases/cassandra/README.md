# Cassandra

**Cassandra spreads very large tables over many equal servers. It is quick and hard to stop, as long as you plan each table around one question.**

## The story

A parcel company scans every parcel again and again on its way. Millions of scans arrive each day, and customers keep asking one thing: "Where is my parcel now?"

| In the story | What it shows |
| --- | --- |
| Every scan is a row | rows of one parcel live together, newest first |
| "Where is my parcel?" | a question that fits the table is answered from one place |
| The wrong question | Cassandra refuses to search every server for you |
| A second table for a second question | storing the same fact twice, on purpose |
| Two drivers, one parcel | "only if nobody has it": a lightweight transaction |
| A code that expires | a value with a time limit |
| Counting scans | a counter column |

This project uses one server so it runs on a laptop. A real cluster keeps three copies of each row and has no main server.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

In a relational database you design tables first and ask later. In Cassandra you write down the questions first, then make one table for each.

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
