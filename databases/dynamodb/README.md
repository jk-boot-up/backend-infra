# DynamoDB

**DynamoDB is Amazon's key-value database: you give it a key, it gives you an item, and it does that equally fast for ten items or ten billion.**

## The story

A small online game keeps its players in DynamoDB. Each player has a profile and a list of matches, coins must never be spent twice, and everyone wants to see the best scores.

| In the story | What it shows |
| --- | --- |
| A player signs up | writing and reading one item by its key |
| All matches of one player | a partition key and a sort key: one query, already in order |
| Spending coins | a conditional write that never goes below zero |
| The best scores | a second index, so the same items can be read in another order |
| Looking everywhere | why a scan reads far more than a query |
| Trading a sword | a transaction over two players |

It runs against DynamoDB Local, Amazon's own version for a developer's computer. No Amazon account is needed, nothing leaves this computer, and nothing costs money.

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

DynamoDB Local behaves like the real service for these commands, but not for speed, limits or price. In the real service you pay for what you read, so the difference between a query and a scan ends up on the bill.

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
