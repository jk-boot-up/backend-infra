# Qdrant

**Qdrant is a database made only for similarity: it stores points with a few facts attached and finds the closest ones that match your conditions.**

## The story

A music app wants an endless radio. Every song gets three numbers: how fast, how sad and how loud it is. Listeners say "more like this" and "please, not like that", and nobody wants to hear explicit songs in the kitchen.

| In the story | What it shows |
| --- | --- |
| Songs on the map | points with a vector and facts (the payload) |
| More like this | the nearest points to a song |
| Family mode | a condition that is checked during the search, not after it |
| Like this, not like that | a recommendation from good and bad examples |
| Close enough? | a minimum score, so a bad match is not shown at all |
| The song changes | updating facts without touching the vector |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Filtering after a search can leave you with nothing: the ten closest songs may all be forbidden. Qdrant looks at the condition while it searches. Real apps get their numbers from a model that has listened to the song.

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
