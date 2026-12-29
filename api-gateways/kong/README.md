# Kong

**Kong stands in front of your service and does the chores every public API needs: who are you, may you do this, and how often.**

## The story

A small company sells weather data. The program that knows the weather is simple and trusts everybody. Kong checks the customers at the door: each has a key, some pay for more, and one tries to be clever.

| In the story | What it shows |
| --- | --- |
| No key, no weather | a key for every customer |
| Who is asking? | the service behind is told the customer's name, not the key |
| Free and paid | a different limit for each customer |
| Only for the airport | a group that may see more than the others |
| The same question again | answers kept for a while |
| A small repair on the way | adding a header without changing the program |

The weather program is a small web server inside the project; only Kong runs in Docker. All rules are in one file, [`weather.yaml`](src/main/resources/weather.yaml), and Kong needs no database.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The keys in the file are made up for this story. Real keys never belong in a file next to the code. Counting requests inside one Kong is quick, but with several Kongs each counts for itself unless they share a store such as [Redis](../../caching/redis/).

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
