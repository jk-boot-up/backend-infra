# MariaDB

**MariaDB grew out of MySQL and adds ideas of its own. One of the best: a table that remembers what every row looked like in the past.**

## The story

An office rents out flats. Rents change, and months later somebody always asks: "What was the rent back then, and who changed it?" With ordinary tables the old value is simply gone.

| In the story | What it shows |
| --- | --- |
| The rent goes up | a system-versioned table keeps the old row by itself |
| "What was it before?" | asking for the table as it was at an earlier moment |
| A flat is deleted by mistake | the deleted row can still be read, and brought back |
| The history of one flat | every version of a row, in order |
| Numbering the contracts | a sequence shared by two tables, so no number is used twice |
| Asking while writing | `RETURNING` gives the new row back in the same step |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

History grows with every change. In a real system, keep old versions in their own partition and delete them after a while. MariaDB and MySQL still share much of their SQL, but they are now separate databases, so test before you swap one for the other.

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
