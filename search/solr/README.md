# Apache Solr

**Solr is a search server with a long history in libraries, shops and archives. You describe your fields, and it does the finding, counting and marking.**

## The story

A town library puts its catalogue online. Readers want to search by any word, narrow the list by clicking, and see why a book was found. When a book is lent, only that one small fact should change.

| In the story | What it shows |
| --- | --- |
| Describing the books | a schema: which field is text, which is a number |
| Searching by any word | full-text search over several fields, the title first |
| Narrow it down | facets: how many results in each group |
| Show me why | highlighting the words that matched |
| One book is lent | changing a single field of a document |
| Not yet published | changes are visible after a commit |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Solr runs alone, as here, or as a cluster called SolrCloud that spreads an index over several servers with the help of [ZooKeeper](../../coordination/zookeeper/). Like other search engines, it should not hold the only copy of your data.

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
