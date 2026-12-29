# MQTT and Mosquitto

**MQTT is a very light way to send messages between many small devices, and Mosquitto is a small broker that speaks it.**

## The story

In a vineyard, small thermometers stand between the vines. On a cold night in April, frost can destroy the whole harvest in an hour. The thermometers run on small batteries, the line is weak, and the grower must not oversleep.

| In the story | What it shows |
| --- | --- |
| One short line | publish and subscribe |
| A tree of names | topics, with `+` and `#` |
| The last word stays | retained messages |
| The grower is asleep | a session that is remembered, and QoS 1 |
| Last words | the will of a device that disappears |
| The lamps go on | orders, and the state that comes back |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

MQTT was made for thin lines and small devices: the fixed part of a message can be as short as two bytes. Smart homes, cars and factories use it.

A message can be sent in three ways: at most once, at least once, and exactly once. This story uses "at least once", so an important message may come twice. Handling it twice should do no harm, see [Idempotency](../../concepts/idempotency/).

When a battery is really empty, the broker notices it only after a while: it waits one and a half times the agreed keep-alive time. To save you the waiting, the thermometer in this story asks the broker to send its last words at once.

The broker keeps waiting messages, but it is not a store: nobody can read last week's temperatures there again. For that, send them on to [Kafka](../kafka/) or into [TimescaleDB](../../databases/timescaledb/). This lab broker lets everybody in, because only this computer can reach it. A real one needs logins and [TLS](../../security/mutual-tls/). [NATS](../nats/) also has a tree of names, and is made more for programs than for devices.

## Run

Docker must be running. Mosquitto gets 32 MB at most, and is removed at the end.

```bash
./gradlew run
```

## Test

```bash
./gradlew test              # quick, no Docker
./gradlew integrationTest   # the whole story, needs Docker
```

The whole story is compared with [`docs/expected-output.txt`](docs/expected-output.txt), so what you read there is what the program really prints.
