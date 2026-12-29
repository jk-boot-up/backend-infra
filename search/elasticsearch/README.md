# Elasticsearch

**Elasticsearch finds text the way people type it: with other word forms, with typing mistakes, and with the best answer first.**

## The story

An online bookshop has a search box. Customers type "gardn", they type "cooking" when the book says "cook", and they expect the right book at the top. A normal database query would answer most of them with "nothing found".

| In the story | What it shows |
| --- | --- |
| Putting books on the shelf | an index, and a language that understands word forms |
| "cooking" finds "cook" | full-text search |
| "gardn" | forgiving a typing mistake |
| The best answer first | a match in the title counts more than one in the description |
| Under 20, please | exact filters next to free text |
| How many of each kind? | counting results by category, for the menu at the side |
| While you type | suggestions after the first letters |
| Where is my new book? | a new document appears after a short refresh, not at once |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

Elasticsearch is a search index, not the place to keep the only copy of your data. Keep the books in a database and copy them here. The server runs without a password because only this computer can reach it.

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
