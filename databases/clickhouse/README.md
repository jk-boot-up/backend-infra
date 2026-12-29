# ClickHouse

**ClickHouse answers questions about millions of rows quickly, because it stores each column separately and reads only the columns a question needs.**

## The story

A city lends out bicycles. Every ride is one row, and there are two million of them. The planners never look at one single ride. They ask about all of them: which station is busiest, how long do people ride, what happened in one month?

| In the story | What it shows |
| --- | --- |
| Two million rides | filling a table in one large step, the way ClickHouse likes it |
| The busiest stations | a question over every row |
| Reading only what is needed | how much each column weighs on disk, and which one the question touches |
| One month only | data cut into monthly parts, so other months are never opened |
| A total that is always ready | a materialized view adds up new rides as they arrive |
| One ride at a time | why many tiny inserts are a bad fit, and what they leave behind |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

ClickHouse is made for adding and counting, not for changing single rows or for strict transactions. Many teams keep the daily work in [PostgreSQL](../postgres/) and copy it here for the questions.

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
