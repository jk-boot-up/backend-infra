# Grafana

**Grafana draws numbers from many places on one screen, so that everybody can see how things are going.**

## The story

A big aquarium has a tank full of tropical fish. The keepers want one screen in the hall that shows the water. The screen should come back by itself if the computer is replaced, visitors may look but not touch, and nobody should have to stare at it at night.

| In the story | What it shows |
| --- | --- |
| The screen is already there | data sources and dashboards from files |
| What the screen shows | a panel is a question to a data source |
| Look, but do not touch | visitors may see, only keepers may change |
| Who moved the picture? | every saved version is kept, and can be brought back |
| Nobody has to stare | an alarm rule on the same numbers |

The water numbers come from Grafana's built-in test source, so nothing else is needed. In real use the source would be [Prometheus](../prometheus/), [Loki](../loki/) or a database.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A screen that lives in a file next to the code can be reviewed and repeated. One that was only clicked together is lost with the computer. A good screen answers one question; forty panels answer none.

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
