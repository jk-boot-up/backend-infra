# Quartz

**Quartz starts work at the right time inside a Java program, by simple intervals or by calendar rules.**

## The story

A village has a bell tower. The bell must ring every Sunday at nine, but not on holidays. The bell-ringer oversleeps now and then, the rope gets stuck, and one day there are two ringers who must not both ring.

| In the story | What it shows |
| --- | --- |
| Three times, then stop | a simple trigger |
| A rule for the whole year | a cron expression |
| Not on holidays | calendars that exclude days |
| One at a time | no two runs of the same job at once |
| The rope is stuck | trying again after a failure |
| The bell-ringer overslept | misfires: what to do when a time was missed |
| Written in a book | jobs in a database survive a restart |
| Two ringers, one bell | a cluster: each ring happens once |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The database is H2, inside the program. In a real cluster, the ringers are programs on different computers that use one shared database, and their clocks must agree.

Quartz decides when something starts, not how a long job continues after a crash. For long jobs with many steps, look at [Temporal](../temporal/). For huge files, at [Spring Batch](../spring-batch/), which is often started by Quartz. If one program needs one simple interval, Java's own `ScheduledExecutorService` is enough.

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
