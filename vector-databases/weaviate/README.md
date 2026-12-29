# Weaviate

**Weaviate searches by meaning and by exact words at the same time, and lets you decide how much each should count.**

## The story

A phone company has a help page. One customer writes "my screen is black", and the answer is called "Phone does not start". Another types the error code E42, where only the exact word helps. Each article has three numbers for its meaning: power, network and billing.

| In the story | What it shows |
| --- | --- |
| Articles with a meaning | objects with properties and a vector |
| "My screen is black" | a search by meaning finds an article that shares no word with the question |
| "E42" | a search by exact word |
| Both together | hybrid search, with a dial between words and meaning |
| Only for new phones | a filter on a property |
| Two companies, one server | tenants: each sees only its own articles |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Weaviate can call a model to make the numbers for you. Here they are written by hand, so nothing is sent anywhere and you can see how the search decides.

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
