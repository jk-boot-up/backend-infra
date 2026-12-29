# Indexes

**An index is a sorted list next to a table that says where to look, so that a database reads three pages where it would have read all of them.**

## The story

At the lost property office of a big railway station, ten thousand cards stand in a cabinet, in the order in which the things came in. People are in a hurry. So the office makes sorted lists on the side, and learns when a list helps, and when it does not.

| In the story | What it shows |
| --- | --- |
| Look at every card | a full scan |
| A sorted list on the side | an index lookup |
| Two words in the right order | an index on two columns, and why their order matters |
| The answer is already there | a covering index |
| Almost everything is an umbrella | why a database sometimes ignores an index |
| Every list has its price | slower writes, more space |

## Watch

[The animated story](docs/animation.html) tells all of this in moving pictures, with a narrator you can switch on and off, in light, medium or dark colours. Download the project and open the file in a browser.

## Good to know

The unit that counts is the page: a database never reads one row, it always reads a whole page. This project counts pages, because that number is the same on every computer.

Real databases use a B-tree, which works like the list here: signposts above, sorted lines below. New lines are put into the right place without sorting everything again. Ask your database what it really does: `EXPLAIN` in [PostgreSQL](../../databases/postgres/) and [MySQL](../../databases/mysql/).

A good habit: look at the questions that are asked often, make lists for those, and throw away lists that nobody uses.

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
