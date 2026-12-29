# HikariCP

**HikariCP keeps a few database connections ready inside a Java program and lends them out, because making a new one takes longer than most questions.**

## The story

A rowing club on a lake once built a new boat for every guest, and broke it up after the trip. Then it built a boathouse with a few good boats. Since then, the only trouble is with guests who do not bring them back.

| In the story | What it shows |
| --- | --- |
| A new boat for every guest | connections without a pool |
| A boathouse | reusing a few connections |
| All boats are out | waiting, and giving up in time |
| Somebody forgets to come back | a connection leak |
| Clean it before the next guest | resetting a connection |
| More boats are not faster | why a small pool is usually the best |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Spring Boot uses HikariCP without being asked, so you may already have it. The two settings to know are `maximumPoolSize` and `connectionTimeout`. To find a leak, switch on `leakDetectionThreshold` for a while: it writes down who took a connection and did not bring it back.

The last part is a small calculation and not a measurement: it assumes four landing places and a little trouble for every boat too many. The numbers of your database will be different, but the shape is the same. Begin with a pool of about ten, and measure.

HikariCP lives inside one program. When hundreds of programs share one PostgreSQL, put [PgBouncer](../pgbouncer/) in between as well.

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
