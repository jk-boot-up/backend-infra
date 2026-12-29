# Neo4j

**Neo4j stores things and the connections between them, so a question such as "how do I get from here to there?" is one short sentence.**

## The story

A city's metro network is a graph already: stations are the dots, tracks are the lines between them. Travellers want the shortest way, some stations close for repairs, and the city wants to know which station matters most.

| In the story | What it shows |
| --- | --- |
| Drawing the network | nodes and relationships, with values on both |
| From the harbour to the zoo | the path with the fewest stops |
| The quickest way | adding up minutes: fewer stops is not always faster |
| A station is closed | the same question, with one station left out |
| Drawing it twice | `MERGE` and a uniqueness rule: no station appears a second time |
| The busiest crossing | counting connections |
| "People who went here also went there" | a recommendation in one question |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Relational databases can answer these questions too, with joins on joins. A graph database is worth it when the connections are what you ask about, and when you do not know beforehand how many steps the answer needs.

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
