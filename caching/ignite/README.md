# Apache Ignite

**Apache Ignite is a database that keeps its data in memory across several servers, and lets you reach the same rows with SQL or as simple names and values.**

## The story

An airline sells seats on a flight. The website wants to look up one seat very quickly, the office wants reports, and two passengers want the same seat.

| In the story | What it shows |
| --- | --- |
| The seat map | tables made and filled with ordinary SQL |
| One row, two doors | the same row read by SQL and as a key and a value |
| A report for the office | a join and a sum over two tables |
| Two passengers, one seat | a transaction that looks and books; the second one sees the seat is gone |
| The card is declined | a rollback: both changes disappear together |

This project uses one server so it runs on a laptop. With more servers, Ignite spreads the rows over them by their key.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

This is Ignite 3, which was redesigned around SQL and transactions. Ignite 2 examples found on the web use a different API and will not work here.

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
