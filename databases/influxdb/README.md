# InfluxDB

**InfluxDB is built for one kind of data: a value, a time, and a few labels that say where it came from.**

## The story

A family wants to know where its electricity goes. Small meters on the oven, the fridge and the heating report every minute. Nobody wants to design tables for that. They just want to send numbers and ask questions.

| In the story | What it shows |
| --- | --- |
| The meters start sending | writing without making a table first |
| What a point looks like | labels (tags), values (fields) and a time |
| Who uses the most | an ordinary SQL question |
| Hour by hour | grouping by time |
| A meter sends twice | the same labels and time overwrite, so nothing is counted twice |
| A new kind of meter | a new value appears, and no old data has to change |

This is InfluxDB 3 Core, which is asked in SQL. It keeps its data in memory here, and runs without a password because only this computer can reach it.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Labels are for things with few different values, such as the room or the machine. InfluxDB is for measurements: when you need joins, changes and transactions, use a relational database next to it, or [TimescaleDB](../timescaledb/) for both in one.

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
