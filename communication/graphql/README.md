# GraphQL

**With GraphQL, the client says exactly which pieces of data it wants, and gets them in one answer.**

## The story

A nature park has a guide app. A small phone on a hill wants a name and a length. The big screen at the entrance wants trails, rangers and animals. With fixed answers, one gets too much and the other has to ask again and again.

| In the story | What it shows |
| --- | --- |
| Too much, and still not enough | over-fetching and under-fetching |
| Ask for exactly that | a query picks its fields |
| Everything in one question | following connections |
| A question that makes no sense | the schema refuses it before anything is fetched |
| Tell the park something | a mutation |
| One part is missing | partial answers with a list of errors |
| Ten trips to the cabinet | the N+1 problem, solved with a data loader |
| A question without end | a limit for the depth of a question |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The schema is in [`src/main/resources/park.graphqls`](src/main/resources/park.graphqls). The program calls the GraphQL engine directly; usually it sits behind one web address that takes all questions.

GraphQL moves work from the client to the server. The server has to protect itself against expensive questions, and ordinary web caches help less, because every question is different. For one simple client, [REST](../rest/) is less effort.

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
