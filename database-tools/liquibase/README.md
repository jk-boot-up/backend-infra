# Liquibase

**Liquibase keeps the changes to a database in one list that works for many kinds of databases, and knows the way back.**

## The story

A railway museum has several branches, and each has its own database, not all from the same maker. Nora and Tom keep one list of changes for all of them. They want to look at the plan before anything happens, and they want to be able to go back.

| In the story | What it shows |
| --- | --- |
| Look before you leap | a preview of the SQL |
| One list of changes | change sets with a name and an author |
| Go back | automatic and hand-written rollbacks |
| One list, many databases | the same change in different SQL dialects |
| Only for practice | contexts |
| Somebody was here before | preconditions |
| Two at the same time | a lock |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The list is in [`src/main/resources/museum.xml`](src/main/resources/museum.xml). It can also be written as YAML, JSON or SQL. The lock and the book of changes are tables in your database. If two programs start on a completely empty database in the very same moment, one of them can fail while these tables are being made; starting it again is enough.

Going back is made for mistakes that are noticed quickly. A column that is removed and added again comes back empty. Read the licence of the version you use before you put it into a product. If plain SQL notes are enough for you, [Flyway](../flyway/) is simpler.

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
