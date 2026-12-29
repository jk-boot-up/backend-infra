# OpenSearch

**OpenSearch is an open-source search engine that began as a copy of Elasticsearch. It is good at text, at places on a map, and at counting.**

## The story

A website offers holiday homes. Guests want something near the beach, with a pool, for the right price. Later the owners want to change how the index is built, without a single minute of "sorry, we are closed".

| In the story | What it shows |
| --- | --- |
| Homes near me | sorting by distance from a point on the map |
| Within five kilometres | a circle on the map as a filter |
| With a pool, and quiet | free text and exact filters together |
| Why is this one first? | promoting homes with good ratings |
| Prices at a glance | averages for each town |
| Rebuilding without closing | a second index, and a name that is moved in one step |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

OpenSearch and [Elasticsearch](../elasticsearch/) still look alike, but they are separate projects with separate client libraries. Never let programs use an index by its real name: an alias makes later changes painless.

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
