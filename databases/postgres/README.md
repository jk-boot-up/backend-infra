# PostgreSQL

**PostgreSQL stores data in tables, keeps promises about it, and never leaves a change half done.**

## The story

A small bank keeps its accounts in PostgreSQL. Money moves between people, two cash machines work on one account in the same second, the list of payments grows long, and in the evening several clerks share a pile of letters.

| In the story | What it shows |
| --- | --- |
| Two accounts | tables, and a rule the database itself enforces |
| Money moves | a transaction: both steps happen, or neither |
| Two cash machines | a lost update, and a row lock that prevents it |
| Finding one payment | what an index changes, seen in the query plan |
| A bank statement | a running balance with a window function |
| Notes of any shape | JSON inside a normal table, and how to search it |
| Clerks share the letters | `SKIP LOCKED`: a safe work queue in a plain table |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

An index makes reading faster and writing a little slower, so add one for the questions you really ask. PostgreSQL uses one main server for writing; copies can help with reading.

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
