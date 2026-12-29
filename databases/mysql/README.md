# MySQL

**MySQL is one of the most widely used databases for websites: tables, transactions and fast lookups, with little to set up.**

## The story

A pizza place takes orders online. Orders must belong to a real customer, ingredients must be counted properly, two cooks sometimes wait for each other forever, and guests search the menu with their own words.

| In the story | What it shows |
| --- | --- |
| The first orders | tables, and a foreign key that refuses an order without a customer |
| A delivery of tomatoes | insert or add in one statement (`ON DUPLICATE KEY UPDATE`) |
| Two cooks wait for each other | a deadlock: MySQL notices, stops one of them, and the retry works |
| Searching the menu | full-text search on ordinary words |
| Pizza of the week | ranking with a window function |
| Finding one order | what an index changes, seen in the query plan |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A deadlock is not a bug in the database. Programs that lock more than one row should always take them in the same order, and be ready to try again.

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
