# TimescaleDB

**TimescaleDB is PostgreSQL with special tables for measurements that never stop coming.**

## The story

A greenhouse measures its temperature every minute, in four rooms. After a month that is a long table. The gardener wants an average for each hour, an answer for "when was it too hot?", and no worry about a full disk.

| In the story | What it shows |
| --- | --- |
| A month of measurements | a hypertable: one table to you, daily pieces inside |
| An average for each day | `time_bucket` groups rows by time |
| One day only | the plan opens one piece and leaves the others closed |
| Averages that are always ready | a continuous aggregate, kept up to date in small steps |
| Packing old days away | compression, with the size before and after |
| Forgetting on purpose | old pieces are dropped at once instead of deleting rows |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Everything from [PostgreSQL](../postgres/) still works here, including joins with normal tables. Deleting old rows one by one is slow in any database; dropping a whole piece is almost free, and that is the main reason to cut the table by time.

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
