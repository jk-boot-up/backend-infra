# pgvector

**pgvector teaches PostgreSQL to answer "what is similar to this?", right next to your ordinary tables.**

## The story

A restaurant guide wants to say: "You liked this dish, so try that one." Every dish gets three numbers from 0 to 10: how sweet, how spicy and how crunchy it is. Those three numbers are a point in space, and dishes that taste alike are points that lie close together.

| In the story | What it shows |
| --- | --- |
| A taste in three numbers | a vector column in a normal table |
| "I liked the curry" | the nearest neighbours of one row |
| Similar, but no meat | similarity and an ordinary `WHERE` in one question |
| Far away or another direction? | two ways to measure: distance and angle |
| Fifty thousand dishes | an HNSW index: the plan changes, and most of the true answers are still found |
| A guest's own taste | the average of the dishes someone liked |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Real systems do not write such numbers by hand. A language or image model turns a text or a picture into hundreds of numbers, called an embedding. The search works in exactly the same way. An index of this kind is fast because it may miss a neighbour now and then.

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
