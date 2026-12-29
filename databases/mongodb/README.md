# MongoDB

**MongoDB stores documents: each one can have its own shape, and things that belong together are kept together.**

## The story

A museum lists everything it owns. A painting has a painter and a size, a dinosaur has bones and an age, a coin has a weight. Forcing them all into one table would leave most of it empty. The museum also lends objects out, and that must never be half recorded.

| In the story | What it shows |
| --- | --- |
| Everything in one collection | documents with different fields, side by side |
| Finding things | a filter on fields inside a document, and on lists |
| A visitor leaves a comment | adding to a list inside a document in one step |
| The catalogue grows | what an index changes: documents looked at before and after |
| How much is in each hall | an aggregation pipeline |
| A rule for new objects | the collection itself refuses a document without a name |
| Lending a painting | a transaction over two collections |
| The guard is told | a change stream reports each change as it happens |

The server runs as a replica set with a single member, because transactions and change streams need one. A real system has three.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

"No fixed shape" does not mean "no planning". Decide what is read together and store it together. Data that grows without end, such as every visit ever, belongs in its own collection.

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
