# Milvus

**Milvus is a vector database built for very large collections, with separate parts for storing, indexing and searching.**

## The story

A shoe shop lets customers search with a photo. A model has already turned each photo into numbers; here there are four, for colour, height, sportiness and shine. The shop also wants to search only in the summer collection, and only in sizes it has.

| In the story | What it shows |
| --- | --- |
| Shoes become numbers | a collection with a schema and an index |
| "Something like this" | a search with a photo that is not in the shop |
| In my size, below 100 | a condition on ordinary fields |
| Two photos at once | several searches in one request |
| Only the summer shelf | partitions: search a part, not everything |
| Sold out | deleting, and seeing it gone at once with strong consistency |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

A large Milvus installation is a set of services with its own storage and message log. This project uses the "standalone" mode with everything in one container, for learning only. For a few hundred thousand vectors, [pgvector](../pgvector/) or [Qdrant](../qdrant/) is easier to run.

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
